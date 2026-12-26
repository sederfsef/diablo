package diadlo.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Portable flower-field animation for a Minecraft/Fabric client menu.
 *
 * No Minecraft classes are required here. Connect the Renderer callbacks to
 * your GUI drawing API (DrawContext, custom shader, or your own renderer).
 *
 * Coordinates are screen pixels. Call tick(...) once per frame, then render(...).
 */
public final class WindFlowerField {
    public interface Renderer {
        void flower(float x, float y, float size, float rotationRadians,
                    int argb, float alpha);
        void petal(float x, float y, float size, float rotationRadians,
                   int argb, float alpha);
    }

    private static final int FLOWER_COUNT = 300;
    private static final int PETAL_COUNT = 65;
    private final Random random = new Random(0xD1AB10L);
    private final List<Flower> flowers = new ArrayList<>();
    private final List<Petal> petals = new ArrayList<>();

    private float time;
    private float wind = 0.18f;
    private float gust = 0.0f;
    private float gustTimer = 2.5f;
    private float gustDirection = 1.0f;
    private int screenWidth;
    private int screenHeight;

    public WindFlowerField(int width, int height) {
        resize(width, height);
    }

    public void resize(int width, int height) {
        screenWidth = Math.max(1, width);
        screenHeight = Math.max(1, height);
        flowers.clear();
        petals.clear();

        for (int i = 0; i < FLOWER_COUNT; i++) {
            // Most flowers sit in the lower half, like a distant meadow.
            float y = screenHeight * (0.28f + (float)Math.pow(random.nextFloat(), 0.72) * 0.78f);
            float x = random.nextFloat() * screenWidth;
            float depth = 0.25f + random.nextFloat() * 0.95f;
            float size = (1.2f + random.nextFloat() * 3.8f) * depth;
            flowers.add(new Flower(x, y, size, depth, random.nextFloat() * 6.28318f,
                    chooseColor()));
        }

        for (int i = 0; i < PETAL_COUNT; i++) {
            petals.add(new Petal(random.nextFloat() * screenWidth,
                    random.nextFloat() * screenHeight,
                    1.0f + random.nextFloat() * 2.5f,
                    random.nextFloat() * 6.28318f,
                    chooseColor()));
        }
    }

    /** Call once per frame. mouseX/mouseY may be -1 when the cursor is outside. */
    public void tick(float deltaSeconds, float mouseX, float mouseY) {
        float dt = Math.min(Math.max(deltaSeconds, 0.0f), 0.05f);
        time += dt;

        // Calm base breeze plus occasional stronger gusts.
        gustTimer -= dt;
        if (gustTimer <= 0.0f) {
            gustTimer = 3.0f + random.nextFloat() * 4.5f;
            gustDirection = random.nextBoolean() ? 1.0f : -1.0f;
            gust = 0.55f + random.nextFloat() * 0.8f;
        }
        gust *= (float)Math.pow(0.985, dt * 60.0);
        float breeze = wind + gust * gustDirection;

        for (Flower f : flowers) {
            float wave = (float)Math.sin(time * 1.35f + f.phase + f.y * 0.012f);
            float wave2 = (float)Math.sin(time * 0.82f + f.phase * 1.7f);

            // Wind bends flowers sideways; each depth layer reacts differently.
            float targetLean = (breeze * 0.34f + wave * 0.10f) * f.depth;
            f.rotation += (targetLean - f.rotation) * Math.min(1.0f, dt * 3.8f);

            f.vx += (breeze * 10.0f + wave2 * 2.0f) * f.depth * dt;
            f.vx *= (float)Math.pow(0.965, dt * 60.0);
            f.x += f.vx * dt;

            // Gentle vertical bob makes the field feel alive.
            f.y += (float)Math.sin(time * 0.9f + f.phase) * 1.5f * f.depth * dt;

            // Mouse creates a soft local clearing; flowers spring back naturally.
            if (mouseX >= 0 && mouseY >= 0) {
                float dx = f.x - mouseX;
                float dy = f.y - mouseY;
                float dist2 = dx * dx + dy * dy;
                float radius = 92.0f + f.size * 5.0f;
                if (dist2 < radius * radius && dist2 > 0.01f) {
                    float dist = (float)Math.sqrt(dist2);
                    float force = (1.0f - dist / radius) * 95.0f * dt;
                    f.x += dx / dist * force;
                    f.y += dy / dist * force;
                }
            }

            if (f.x < -24) f.x = screenWidth + 18;
            if (f.x > screenWidth + 24) f.x = -18;
            if (f.y > screenHeight + 20) f.y = screenHeight * 0.35f;
        }

        for (Petal p : petals) {
            p.x += (breeze * 24.0f + p.drift) * dt;
            p.y += (18.0f + p.fallSpeed) * dt;
            p.rotation += p.spin * dt;

            if (p.x < -12) p.x = screenWidth + 8;
            if (p.x > screenWidth + 12) p.x = -8;
            if (p.y > screenHeight + 10) {
                p.y = -8;
                p.x = random.nextFloat() * screenWidth;
            }
        }
    }

    /** Draw after the black background and before the menu buttons. */
    public void render(Renderer renderer) {
        for (Flower f : flowers) {
            float pulse = 0.82f + 0.18f * (float)Math.sin(time * 1.7f + f.phase);
            float alpha = Math.min(1.0f, (0.42f + 0.58f * f.depth) * pulse);
            renderer.flower(f.x, f.y, f.size, f.rotation, f.color, alpha);
        }

        for (Petal p : petals) {
            float alpha = 0.45f + 0.35f * (float)Math.sin(time + p.rotation);
            renderer.petal(p.x, p.y, p.size, p.rotation, p.color, alpha);
        }
    }

    private int chooseColor() {
        return switch (random.nextInt(10)) {
            case 0, 1 -> 0xFFFFC9E8; // pink
            case 2 -> 0xFFD8E9FF;    // icy blue
            case 3 -> 0xFFD9D1FF;    // lavender
            default -> 0xFFF4F1FA;  // soft white
        };
    }

    private static final class Flower {
        float x, y, size, depth, phase, rotation, vx;
        final int color;
        Flower(float x, float y, float size, float depth, float phase, int color) {
            this.x=x; this.y=y; this.size=size; this.depth=depth;
            this.phase=phase; this.color=color;
        }
    }

    private static final class Petal {
        float x, y, size, rotation;
        final float drift, fallSpeed, spin;
        final int color;
        Petal(float x, float y, float size, float rotation, int color) {
            this.x=x; this.y=y; this.size=size; this.rotation=rotation; this.color=color;
            drift = -8.0f + (float)Math.random() * 16.0f;
            fallSpeed = 8.0f + (float)Math.random() * 18.0f;
            spin = -1.8f + (float)Math.random() * 3.6f;
        }
    }
}
