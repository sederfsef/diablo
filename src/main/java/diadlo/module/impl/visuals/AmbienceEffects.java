package diadlo.module.impl.visuals;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RotationAxis;
import diadlo.event.EventInit;
import diadlo.event.impl.EventChangeWorld;
import diadlo.event.impl.EventUpdate;
import diadlo.event.render.EventRender3D;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.impl.visuals.particle.ParticleRenderer;

@IModule(name = "Ambience", description = "Атмосферные эффекты вокруг игрока",
        category = Category.VISUALS, bind = -1)
public final class AmbienceEffects extends Module {
    private enum Theme {
        SNOW("Снег", "images/world/pt/snowflake", 0xD6EEFF, .16f, -.055, .016),
        SAKURA("Сакура", "images/world/pt/sakura", 0xFF9DCB, .22f, -.042, .036),
        OCEAN("Океан", "icons/particles/bubble", 0x50E1FF, .23f, .046, .013),
        HALLOWEEN("Хеллоуин", "icons/world_render/pumpkin", 0xFFAA56, .32f, .022, .018),
        STARS("Звёзды", "images/world/pt/star", 0xFFE7AC, .19f, .005, .004),
        RAIN("Дождь", "images/world/pt/bloom", 0x8ACBFF, .75f, -.66, .016);

        final String label;
        final Identifier texture;
        final int color;
        final float size;
        final double speed, drift;

        Theme(String label, String path, int color, float size, double speed, double drift) {
            this.label = label;
            this.texture = Identifier.of("diadlo", path + ".png");
            this.color = color;
            this.size = size;
            this.speed = speed;
            this.drift = drift;
        }
    }

    private final ModeSetting mode = new ModeSetting("Режим", Theme.SNOW.label,
            java.util.Arrays.stream(Theme.values()).map(t -> t.label).toArray(String[]::new));
    private final SliderSetting density = new SliderSetting("Количество", 180, 40, 400, 10);
    private final List<Mote> motes = new ArrayList<>();
    private final Random random = new Random();
    private Theme active;
    private BufferAllocator allocator;
    private VertexConsumerProvider.Immediate buffers;

    public AmbienceEffects() {
        addSettings(mode, density);
    }

    private static final class Mote {
        double x, y, z, dx, dy, dz, phase;
        int age, lifetime;
        float size;
    }

    @EventInit
    public void onWorld(EventChangeWorld event) {
        motes.clear();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        motes.clear();
        if (allocator != null) {
            allocator.close();
            allocator = null;
            buffers = null;
        }
    }

    @EventInit
    public void update(EventUpdate event) {
        if (mc.world == null || mc.player == null) {
            motes.clear();
            return;
        }
        if (active == null || !mode.is(active.label)) {
            motes.clear();
            for (Theme theme : Theme.values()) {
                if (mode.is(theme.label)) active = theme;
            }
            if (active == null) return;
        }
        int count = density.get().intValue();
        if (motes.size() > count) motes.subList(count, motes.size()).clear();
        double x = mc.player.getX(), y = mc.player.getY(), z = mc.player.getZ();
        boolean rain = active == Theme.RAIN;
        for (var it = motes.iterator(); it.hasNext();) {
            Mote p = it.next();
            p.x += p.dx;
            p.y += p.dy;
            p.z += p.dz;
            if (++p.age >= p.lifetime || p.y < y - 3 || p.y > y + 11
                    || Math.hypot(p.x - x, p.z - z) > 13
                    || !mc.world.isAir(BlockPos.ofFloored(p.x, p.y, p.z))) {
                it.remove();
                continue;
            }
            if (!rain) {
                p.dx = Math.sin(p.phase + p.age * .075) * active.drift;
                p.dz = Math.cos(p.phase + p.age * .052) * active.drift;
            }
        }
        int attempts = count - motes.size();
        for (int i = 0; i < attempts; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double radius = Math.sqrt(1 + random.nextDouble() * 99);
            double px = x + radius * Math.cos(angle), pz = z + radius * Math.sin(angle);
            double py = y + (active.speed < 0 ? 2 + random.nextDouble() * 8 : random.nextDouble() * 5);
            BlockPos pos = BlockPos.ofFloored(px, py, pz);
            if (!mc.world.isAir(pos) || ((rain || active == Theme.SNOW) && !mc.world.isSkyVisible(pos))) continue;
            Mote p = new Mote();
            p.x = px;
            p.y = py;
            p.z = pz;
            p.phase = random.nextDouble() * Math.PI * 2;
            p.size = active.size * (.65f + random.nextFloat() * .7f);
            p.dy = active.speed * (.8 + random.nextDouble() * .4);
            p.dx = rain ? active.drift : 0;
            p.lifetime = rain ? 25 : 85 + random.nextInt(95);
            motes.add(p);
        }
    }

    @EventInit
    public void render(EventRender3D event) {
        if (motes.isEmpty() || mc.world == null || mc.player == null) return;
        if (allocator == null) {
            allocator = new BufferAllocator(131072);
            buffers = VertexConsumerProvider.immediate(allocator);
        }
        var camera = mc.gameRenderer.getCamera();
        var eye = camera.getCameraPos();
        var stack = event.getMatrixStack();
        var vertices = buffers.getBuffer(ParticleRenderer.getParticleLayer(active.texture));
        float dt = event.getTickDelta();
        for (Mote p : motes) {
            float age = p.age + dt;
            float fade = Math.min(1f, Math.min(age, p.lifetime - age) / (active == Theme.RAIN ? 2f : 12f));
            if (active == Theme.STARS) fade *= .65f + .35f * (float) Math.sin(p.phase + age * .14);
            if (fade <= 0) continue;
            stack.push();
            stack.translate(p.x + dt * p.dx - eye.x, p.y + dt * p.dy - eye.y, p.z + dt * p.dz - eye.z);
            stack.multiply(camera.getRotation());
            if (active == Theme.RAIN) {
                stack.scale(.055f, 1, 1);
            } else if (active == Theme.SAKURA || active == Theme.SNOW) {
                stack.multiply(RotationAxis.POSITIVE_Z.rotation((float) p.phase + age * .035f));
            }
            ParticleRenderer.drawQuad(vertices, stack.peek().getPositionMatrix(), p.size,
                    ((int) (fade * 220) << 24) | active.color);
            stack.pop();
        }
        buffers.draw();
    }
}