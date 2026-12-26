package diadlo.module.api.setting.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;

import org.lwjgl.glfw.GLFW;

import diadlo.module.api.setting.Setting;
import diadlo.utils.render.utils.KeyUtil;

import java.util.function.Supplier;

@Environment(EnvType.CLIENT)
public class BindSettings extends Setting<Integer> {
    public int key;
    public String description;
    public boolean active;

    public BindSettings(String name, int key) {
        this.name = name;
        this.key = key;
    }

    public Integer get() {
        return this.key;
    }

    public void set(int key) {
        this.key = key;
    }

    @Override
    public boolean isVisible() {
        return this.hidden == null || !this.hidden.get();
    }

    public BindSettings hidden(Supplier<Boolean> hidden) {
        this.hidden = hidden;
        return this;
    }

    public boolean isKeyDown(int keyCode) {
        return InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow(), keyCode);
    }

    public String label() {
        return KeyUtil.getKey(this.key);
    }

    public boolean isPressed() {
        return this.key == -1 ? false : this.isDown(this.key);
    }

    private boolean isDown(int k) {
        if (MinecraftClient.getInstance() == null || MinecraftClient.getInstance().getWindow() == null) return false;
        if (k == -1) {
            return false;
        } else if (k <= -100) {
            int button = -k - 100;
            long handle = MinecraftClient.getInstance().getWindow().getHandle();
            return GLFW.glfwGetMouseButton(handle, button) == 1;
        } else {
            return InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow(), k);
        }
    }
}
