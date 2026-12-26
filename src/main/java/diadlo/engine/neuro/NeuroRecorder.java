package diadlo.engine.neuro;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

import org.apache.commons.io.FilenameUtils;

import diadlo.event.EventInit;
import diadlo.event.EventManager;
import diadlo.event.lifecycle.ClientTickEvent;
import diadlo.module.impl.combat.auraComponent.GCDUtil;
import diadlo.ui.NeuroHud;
import diadlo.utils.misc.ChatUtil;
import diadlo.utils.other.IMinecraft;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

@Environment(EnvType.CLIENT)
public final class NeuroRecorder implements IMinecraft {
    private static final NeuroRecorder INSTANCE = new NeuroRecorder();
    private static boolean registered = false;
    private static boolean recording = false;
    private static String currentRecordName = "";
    private static final List<String> recordedRows = new ArrayList<>(20000);
    private static float lastYaw = 0.0F;
    private static float lastPitch = 0.0F;
    private static float lastDeltaYaw = 0.0F;
    private static float lastDeltaPitch = 0.0F;
    private static float lastAccelYaw = 0.0F;
    private static float lastAccelPitch = 0.0F;
    private static boolean firstTick = true;

    private NeuroRecorder() {}

    public static void ensureRegistered() {
        if (!registered) {
            try {
                EventManager.register(INSTANCE);
                registered = true;
            } catch (Exception var1) {
            }
        }

        NeuroHud.ensureRegistered();
    }

    public static File getRecordsDirectory() {
        File dir = new File(NeuroModelManager.getModelsDirectory(), "records");
        if (!dir.exists()) {
            dir.mkdirs();
        }

        return dir;
    }

    public static List<String> getRecordNames() {
        List<String> list = new ArrayList<>();
        File dir = getRecordsDirectory();
        if (dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles((d, name) -> name.endsWith(".csv"));
            if (files != null) {
                for (File f : files) {
                    list.add(FilenameUtils.removeExtension(f.getName()));
                }
            }
        }

        Collections.sort(list, String.CASE_INSENSITIVE_ORDER);
        return list;
    }

    public static boolean isRecording() {
        return recording;
    }

    public static int getSampleCount() {
        synchronized (recordedRows) {
            return recordedRows.size();
        }
    }

    public static String getCurrentRecordName() {
        return currentRecordName;
    }

    public static boolean startRecording(String name) {
        ensureRegistered();
        if (recording) {
            return false;
        } else {
            if (name != null && !name.trim().isEmpty()) {
                currentRecordName = name.trim().replaceAll("[^a-zA-Z0-9_-]", "_");
            } else {
                String time = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
                currentRecordName = "record_" + time;
            }

            synchronized (recordedRows) {
                recordedRows.clear();
            }

            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc != null && mc.player != null) {
                lastYaw = mc.player.getYaw();
                lastPitch = mc.player.getPitch();
            }

            lastDeltaYaw = 0.0F;
            lastDeltaPitch = 0.0F;
            lastAccelYaw = 0.0F;
            lastAccelPitch = 0.0F;
            firstTick = true;
            recording = true;
            ChatUtil.addText("§a[Neuro] §fЗапись начата: §e" + currentRecordName);
            return true;
        }
    }

    public static boolean stopRecording() {
        if (!recording) {
            return false;
        } else {
            recording = false;
            List<String> toSave;
            synchronized (recordedRows) {
                toSave = new ArrayList<>(recordedRows);
                recordedRows.clear();
            }

            int count = toSave.size();
            if (count == 0) {
                ChatUtil.addText("§c[Neuro] §fЗапись остановлена: нет записанных данных");
                return true;
            } else {
                File targetFile = new File(getRecordsDirectory(), currentRecordName + ".csv");

                try {
                    boolean var11;
                    try (BufferedWriter writer =
                            new BufferedWriter(
                                    new FileWriter(targetFile, StandardCharsets.UTF_8))) {
                        writer.write(
                                "is_cheating,delta_yaw,delta_pitch,accel_yaw,accel_pitch,jerk_yaw,jerk_pitch,gcd_error_yaw,gcd_error_pitch");
                        writer.newLine();

                        for (String row : toSave) {
                            writer.write(row);
                            writer.newLine();
                        }

                        writer.flush();
                        ChatUtil.addText(
                                "§a[Neuro] §fЗапись сохранена: §e"
                                        + targetFile.getName()
                                        + " §7("
                                        + count
                                        + " семплов)");
                        var11 = true;
                    }

                    return var11;
                } catch (Exception var9) {
                    ChatUtil.addText("§c[Neuro] §fОшибка сохранения записи: " + var9.getMessage());
                    return false;
                }
            }
        }
    }

    public static void toggleRecording(String preferredName) {
        if (recording) {
            stopRecording();
        } else {
            startRecording(preferredName);
        }
    }

    @EventInit
    public void onTick(ClientTickEvent event) {
        if (recording) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc != null && mc.player != null) {
                float curYaw = mc.player.getYaw();
                float curPitch = mc.player.getPitch();
                if (firstTick) {
                    lastYaw = curYaw;
                    lastPitch = curPitch;
                    firstTick = false;
                } else {
                    float deltaYaw = MathHelper.wrapDegrees(curYaw - lastYaw);
                    float deltaPitch = curPitch - lastPitch;
                    float accelYaw = deltaYaw - lastDeltaYaw;
                    float accelPitch = deltaPitch - lastDeltaPitch;
                    float jerkYaw = accelYaw - lastAccelYaw;
                    float jerkPitch = accelPitch - lastAccelPitch;
                    float gcdYaw = GCDUtil.getSensitivity(deltaYaw);
                    float gcdPitch = GCDUtil.getSensitivity(deltaPitch);
                    float gcdErrorYaw = Math.abs(deltaYaw - gcdYaw);
                    float gcdErrorPitch = Math.abs(deltaPitch - gcdPitch);
                    if (Math.abs(deltaYaw) > 1.0E-4F || Math.abs(deltaPitch) > 1.0E-4F) {
                        String row =
                                String.format(
                                        Locale.US,
                                        "0,%.6f,%.6f,%.6f,%.6f,%.6f,%.6f,%.6f,%.6f",
                                        deltaYaw,
                                        deltaPitch,
                                        accelYaw,
                                        accelPitch,
                                        jerkYaw,
                                        jerkPitch,
                                        gcdErrorYaw,
                                        gcdErrorPitch);
                        synchronized (recordedRows) {
                            if (recordedRows.size() < 100000) {
                                recordedRows.add(row);
                            }
                        }
                    }

                    lastYaw = curYaw;
                    lastPitch = curPitch;
                    lastDeltaYaw = deltaYaw;
                    lastDeltaPitch = deltaPitch;
                    lastAccelYaw = accelYaw;
                    lastAccelPitch = accelPitch;
                }
            }
        }
    }
}
