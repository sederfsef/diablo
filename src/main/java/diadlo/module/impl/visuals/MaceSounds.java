package diadlo.module.impl.visuals;

import java.util.Locale;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import diadlo.event.EventInit;
import diadlo.event.lifecycle.ClientTickEvent;
import diadlo.event.player.AttackEvent;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ClickSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.impl.combat.MaceHelper;

@IModule(name = "MaceSound", description = "Звуковой эффект сильного удара булавой",
        category = Category.VISUALS, bind = -1)
public final class MaceSounds extends Module {
    private static MaceSounds instance;
    public final ModeSetting soundMode = new ModeSetting("Звук", "Падение", "Падение", "Труба", "Бонк", "Пружина");
    public final SliderSetting volume = new SliderSetting("Громкость", 0.8, 0.05, 1.0, 0.05);
    public final BooleanSetting muteVanilla = new BooleanSetting("Отключить звук булавы", false);
    private final ClickSetting preview = new ClickSetting("Прослушать", this::playMaceSound);
    private LivingEntity pendingTarget;
    private float pendingHealth;
    private int pendingHurtTime;
    private int pendingUntilAge;
    private long lastHitTime;

    public MaceSounds() {
        instance = this;
        addSettings(soundMode, volume, muteVanilla, preview);
    }

    public static MaceSounds getInstance() { return instance; }
    public static boolean isMuteVanillaActive() {
        return instance != null && instance.enable && instance.muteVanilla.get();
    }
    public static boolean shouldMuteVanillaSound(SoundInstance sound) {
        if (sound == null || sound.getId() == null) return false;
        String path = sound.getId().getPath().toLowerCase(Locale.ROOT);
        return path.contains("mace") || path.contains("smash");
    }

    @EventInit
    public void onAttack(AttackEvent event) {
        if (!enable || mc.player == null || !(event.getTarget() instanceof LivingEntity target)
                || !isMaceAttack() || mc.player.fallDistance < 1.5F
                || mc.player.getVelocity().y >= 0.0
                || mc.player.getAttackCooldownProgress(0.5F) < 0.9F
                || System.currentTimeMillis() - lastHitTime < 300L) return;
        pendingTarget = target;
        pendingHealth = target.getHealth();
        pendingHurtTime = target.hurtTime;
        pendingUntilAge = mc.player.age + 8;
    }

    @EventInit
    public void onTick(ClientTickEvent event) {
        if (pendingTarget == null) return;
        if (!enable || mc.player == null || mc.world == null || mc.player.age > pendingUntilAge) {
            pendingTarget = null;
            return;
        }
        if (pendingTarget.getHealth() < pendingHealth || pendingTarget.hurtTime > pendingHurtTime) {
            pendingTarget = null;
            lastHitTime = System.currentTimeMillis();
            playMaceSound();
        }
    }

    public void playMaceSound() {
        if (mc.player == null) return;
        String sound = switch (soundMode.get()) {
            case "Труба" -> "metal_pipe";
            case "Бонк" -> "cartoon_bonk";
            case "Пружина" -> "spring_hit";
            default -> "comic_drop";
        };
        diadlo.utils.render.utils.SoundUtil.playUi(sound, volume.get().floatValue(), 120L);
    }

    public static boolean isMaceAttack() {
        if (mc.player == null) return false;
        return isMaceItem(mc.player.getMainHandStack())
                || isMaceItem(mc.player.getOffHandStack()) || MaceHelper.isMaceOnServer();
    }

    public static boolean isMaceItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        if (stack.isOf(Items.MACE)) return true;
        String name = stack.getName().getString().toLowerCase(Locale.ROOT);
        return name.contains("булава") || name.matches(".*\\bmace\\b.*");
    }
}
