package diadlo.engine.neuro;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

import diadlo.ui.gui.util.ClientSounds;
import diadlo.utils.misc.ChatUtil;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

@Environment(EnvType.CLIENT)
public final class NeuroTrainer {
    private static volatile boolean training = false;
    private static volatile boolean stopRequested = false;
    private static volatile float progress = 0.0F;
    private static volatile int currentEpoch = 0;
    private static volatile int totalEpochs = 100;
    private static volatile double currentLoss = 0.0;
    private static volatile String statusMessage = "Ожидание";
    private static Thread trainingThread = null;

    private NeuroTrainer() {}

    public static boolean isTraining() {
        return training;
    }

    public static float getProgress() {
        return progress;
    }

    public static int getCurrentEpoch() {
        return currentEpoch;
    }

    public static int getTotalEpochs() {
        return totalEpochs;
    }

    public static double getCurrentLoss() {
        return currentLoss;
    }

    public static String getStatusMessage() {
        return statusMessage;
    }

    public static List<File> locateDatasetDirectories() {
        List<File> dirs = new ArrayList<>();

        try {
            for (File md : NeuroModelManager.getAllModelDirectories()) {
                File rec = new File(md, "records");
                if (rec.exists() && rec.isDirectory() && !dirs.contains(rec)) {
                    dirs.add(rec);
                }
            }
        } catch (Exception var7) {
        }

        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc != null && mc.runDirectory != null) {
                File runRec =
                        new File(
                                mc.runDirectory,
                                ".diadlo" + File.separator + "neuro" + File.separator + "records");
                if (runRec.exists() && runRec.isDirectory() && !dirs.contains(runRec)) {
                    dirs.add(runRec);
                }
            }
        } catch (Exception var6) {
        }

        try {
            String desktop =
                    System.getProperty("user.home")
                            + File.separator
                            + "OneDrive"
                            + File.separator
                            + "Desktop";
            File d1 =
                    new File(
                            desktop,
                            "Diadlo client"
                                    + File.separator
                                    + "Новая папка"
                                    + File.separator
                                    + "Walrus"
                                    + File.separator
                                    + "mls"
                                    + File.separator
                                    + "data");
            if (d1.exists() && d1.isDirectory() && !dirs.contains(d1)) {
                dirs.add(d1);
            }

            File d2 = new File(desktop, "Diadlo client" + File.separator + "Новая папка");
            if (d2.exists() && d2.isDirectory() && !dirs.contains(d2)) {
                dirs.add(d2);
            }

            File localProject =
                    new File(
                            "Новая папка"
                                    + File.separator
                                    + "Walrus"
                                    + File.separator
                                    + "mls"
                                    + File.separator
                                    + "data");
            if (localProject.exists()
                    && localProject.isDirectory()
                    && !dirs.contains(localProject)) {
                dirs.add(localProject);
            }
        } catch (Exception var5) {
        }

        return dirs;
    }

    public static List<File> findDatasetFiles(String filter) {
        List<File> files = new ArrayList<>();
        List<File> dirs = locateDatasetDirectories();
        String normFilter = filter != null ? filter.trim().toLowerCase() : "";

        for (File dir : dirs) {
            collectCsvs(dir, files, normFilter);
        }

        return files;
    }

    private static void collectCsvs(File dir, List<File> result, String filter) {
        if (dir != null && dir.exists()) {
            if (!dir.isFile() || !dir.getName().endsWith(".csv")) {
                File[] list = dir.listFiles();
                if (list != null) {
                    for (File f : list) {
                        if (f.isDirectory()) {
                            collectCsvs(f, result, filter);
                        } else if (f.isFile()
                                && f.getName().toLowerCase().endsWith(".csv")
                                && (filter.isEmpty() || f.getName().toLowerCase().contains(filter))
                                && !result.contains(f)) {
                            result.add(f);
                        }
                    }
                }
            } else if ((filter.isEmpty() || dir.getName().toLowerCase().contains(filter))
                    && !result.contains(dir)) {
                result.add(dir);
            }
        }
    }

    public static synchronized boolean startTraining(
            String datasetFilter, String modelName, int epochs, Runnable onComplete) {
        if (training) {
            return false;
        } else {
            String finalModelName =
                    modelName != null && !modelName.trim().isEmpty()
                            ? modelName.trim()
                            : "NeuroModel_" + System.currentTimeMillis() % 10000L;
            int finalEpochs = Math.max(10, Math.min(2000, epochs <= 0 ? 100 : epochs));
            String finalFilter = datasetFilter != null ? datasetFilter.trim() : "";
            stopRequested = false;
            training = true;
            progress = 0.0F;
            currentEpoch = 0;
            totalEpochs = finalEpochs;
            currentLoss = 0.0;
            statusMessage = "Поиск датасета...";
            trainingThread =
                    new Thread(
                            () -> {
                                try {
                                    ChatUtil.addText(
                                            "§b[Neuro] §fЗапуск обучения модели §e"
                                                    + finalModelName
                                                    + " §f("
                                                    + finalEpochs
                                                    + " эпох)...");
                                    List<File> csvFiles = findDatasetFiles(finalFilter);
                                    if (csvFiles.isEmpty()) {
                                        csvFiles = findDatasetFiles("");
                                    }

                                    if (csvFiles.isEmpty()) {
                                        statusMessage = "Датасет не найден!";
                                        ChatUtil.addText(
                                                "§c[Neuro] §fДатасет не найден! Запишите движения"
                                                    + " во вкладке 'Запись' или поместите CSV в"
                                                    + " records.");
                                        training = false;
                                        return;
                                    }

                                    statusMessage = "Чтение " + csvFiles.size() + " файлов...";
                                    List<float[]> samplesIn = new ArrayList<>(35000);
                                    List<float[]> samplesOut = new ArrayList<>(35000);
                                    int maxFiles = Math.min(csvFiles.size(), 80);
                                    Collections.shuffle(csvFiles);

                                    for (int fIdx = 0; fIdx < maxFiles && !stopRequested; fIdx++) {
                                        File file = csvFiles.get(fIdx);
                                        List<NeuroTrainer.MovementRow> sequence =
                                                new ArrayList<>(4000);

                                        try (BufferedReader reader =
                                                new BufferedReader(
                                                        new FileReader(
                                                                file, StandardCharsets.UTF_8))) {
                                            String line = reader.readLine();
                                            float lastDy = 0.0F;
                                            float lastDp = 0.0F;

                                            while ((line = reader.readLine()) != null
                                                    && !stopRequested) {
                                                if (!line.trim().isEmpty()) {
                                                    String[] p = line.split(",");
                                                    if (p.length >= 3) {
                                                        int isCheating = 0;

                                                        try {
                                                            isCheating =
                                                                    Integer.parseInt(p[0].trim());
                                                        } catch (Exception var38) {
                                                        }

                                                        if (isCheating == 0) {
                                                            float deltaYaw =
                                                                    Float.parseFloat(p[1].trim());
                                                            float deltaPitch =
                                                                    Float.parseFloat(p[2].trim());
                                                            float accelYaw =
                                                                    p.length > 3
                                                                            ? Float.parseFloat(
                                                                                    p[3].trim())
                                                                            : deltaYaw - lastDy;
                                                            float accelPitch =
                                                                    p.length > 4
                                                                            ? Float.parseFloat(
                                                                                    p[4].trim())
                                                                            : deltaPitch - lastDp;
                                                            sequence.add(
                                                                    new NeuroTrainer.MovementRow(
                                                                            deltaYaw,
                                                                            deltaPitch,
                                                                            accelYaw,
                                                                            accelPitch));
                                                            lastDy = deltaYaw;
                                                            lastDp = deltaPitch;
                                                        }
                                                    }
                                                }
                                            }
                                        } catch (Exception var40) {
                                        }

                                        int seqLen = sequence.size();
                                        int window = 18;
                                        ThreadLocalRandom rng = ThreadLocalRandom.current();

                                        for (int i = 0; i < seqLen - 1; i++) {
                                            NeuroTrainer.MovementRow cur = sequence.get(i);
                                            if (!(Math.abs(cur.deltaYaw) < 1.0E-4F)
                                                    || !(Math.abs(cur.deltaPitch) < 1.0E-4F)) {
                                                float remainingYaw = 0.0F;
                                                float remainingPitch = 0.0F;
                                                int lookAhead = Math.min(seqLen - 1, i + window);

                                                for (int k = i; k <= lookAhead; k++) {
                                                    remainingYaw += sequence.get(k).deltaYaw;
                                                    remainingPitch += sequence.get(k).deltaPitch;
                                                }

                                                float yawError =
                                                        remainingYaw
                                                                + (float) rng.nextGaussian()
                                                                        * 0.15F;
                                                float pitchError =
                                                        remainingPitch
                                                                + (float) rng.nextGaussian() * 0.1F;
                                                float dist = 2.0F + rng.nextFloat() * 3.5F;
                                                NeuroTrainer.MovementRow prev =
                                                        i > 0 ? sequence.get(i - 1) : cur;
                                                float[] in =
                                                        new float[] {
                                                            (float)
                                                                    Math.max(
                                                                            -1.0,
                                                                            Math.min(
                                                                                    1.0,
                                                                                    yawError
                                                                                            / 180.0)),
                                                            (float)
                                                                    Math.max(
                                                                            -1.0,
                                                                            Math.min(
                                                                                    1.0,
                                                                                    pitchError
                                                                                            / 90.0)),
                                                            (float)
                                                                    Math.max(
                                                                            0.0,
                                                                            Math.min(
                                                                                    1.0,
                                                                                    dist / 6.0)),
                                                            1.0F,
                                                            (float) (rng.nextGaussian() * 0.05),
                                                            (float) (rng.nextGaussian() * 0.05),
                                                            (float)
                                                                    Math.max(
                                                                            -1.0,
                                                                            Math.min(
                                                                                    1.0,
                                                                                    prev.deltaYaw
                                                                                            / 30.0)),
                                                            (float)
                                                                    Math.max(
                                                                            -1.0,
                                                                            Math.min(
                                                                                    1.0,
                                                                                    prev.deltaPitch
                                                                                            / 30.0)),
                                                            (float)
                                                                    Math.max(
                                                                            -1.0,
                                                                            Math.min(
                                                                                    1.0,
                                                                                    prev.accelYaw
                                                                                            / 20.0)),
                                                            (float)
                                                                    Math.max(
                                                                            -1.0,
                                                                            Math.min(
                                                                                    1.0,
                                                                                    prev.accelPitch
                                                                                            / 20.0))
                                                        };
                                                float[] out =
                                                        new float[] {cur.deltaYaw, cur.deltaPitch};
                                                samplesIn.add(in);
                                                samplesOut.add(out);
                                                if (samplesIn.size() >= 35000) {
                                                    break;
                                                }
                                            }
                                        }

                                        if (samplesIn.size() >= 35000) {
                                            break;
                                        }
                                    }

                                    int sampleCount = samplesIn.size();
                                    if (sampleCount < 40) {
                                        statusMessage =
                                                "Слишком мало семплов (" + sampleCount + ")";
                                        ChatUtil.addText(
                                                "§c[Neuro] §fНедостаточно данных для обучения: "
                                                        + sampleCount
                                                        + " семплов.");
                                        training = false;
                                        return;
                                    }

                                    float[][] inputs = samplesIn.toArray(new float[0][]);
                                    float[][] targets = samplesOut.toArray(new float[0][]);
                                    NeuroNetwork network = new NeuroNetwork(finalModelName);
                                    int batchSize = Math.min(128, sampleCount);
                                    int batchesPerEpoch = Math.max(1, sampleCount / batchSize);
                                    double lr = 0.005;
                                    double momentum = 0.85;

                                    label325:
                                    for (int ep = 1; ep <= finalEpochs && !stopRequested; ep++) {
                                        currentEpoch = ep;
                                        progress = (float) ep / finalEpochs;
                                        double epochLoss = 0.0;
                                        int b = 0;

                                        while (b < batchesPerEpoch && !stopRequested) {
                                            float[][] bIn = new float[batchSize][10];
                                            float[][] bOut = new float[batchSize][2];

                                            for (int ix = 0; ix < batchSize; ix++) {
                                                int idx =
                                                        ThreadLocalRandom.current()
                                                                .nextInt(sampleCount);
                                                bIn[ix] = inputs[idx];
                                                bOut[ix] = targets[idx];
                                            }

                                            epochLoss +=
                                                    network.trainBatch(bIn, bOut, lr, momentum);
                                            b++;
                                        }

                                        currentLoss = epochLoss / batchesPerEpoch;
                                        statusMessage =
                                                String.format(
                                                        Locale.US,
                                                        "Эпоха %d/%d (Loss: %.4f)",
                                                        ep,
                                                        finalEpochs,
                                                        currentLoss);
                                        if (ep % 100 == 0) {
                                            lr = Math.max(5.0E-4, lr * 0.95);
                                        }

                                        try {
                                            Thread.sleep(6L);
                                            continue label325;
                                        } catch (InterruptedException var41) {
                                            break label325;
                                        }
                                    }

                                    network.setTrainedEpochs(currentEpoch);
                                    network.setLastLoss(currentLoss);
                                    network.setTrainingTimestamp(System.currentTimeMillis());
                                    NeuroModelManager.saveTrainedModel(finalModelName, network);
                                    if (!stopRequested) {
                                        statusMessage =
                                                String.format(
                                                        Locale.US,
                                                        "Обучение завершено (Loss: %.4f)",
                                                        currentLoss);
                                        ChatUtil.addText(
                                                "§a[Neuro] §fМодель §e"
                                                        + finalModelName
                                                        + " §aуспешно обучена! §7(Loss: "
                                                        + String.format(
                                                                Locale.US, "%.4f", currentLoss)
                                                        + ")");

                                        try {
                                            ClientSounds.getInstance().playModePickSound();
                                        } catch (Exception var361) {
                                        }
                                    } else {
                                        statusMessage = "Обучение прервано. Прогресс сохранён.";
                                        ChatUtil.addText(
                                                "§e[Neuro] §fОбучение модели §e"
                                                        + finalModelName
                                                        + " §fостановлено. Модель сохранена.");
                                    }

                                    if (onComplete == null) {
                                        return;
                                    }

                                    try {
                                        MinecraftClient mc = MinecraftClient.getInstance();
                                        if (mc != null) {
                                            mc.execute(onComplete);
                                        } else {
                                            onComplete.run();
                                        }

                                        return;
                                    } catch (Exception var42) {
                                    }
                                } catch (Exception var43) {
                                    statusMessage = "Ошибка: " + var43.getMessage();
                                    ChatUtil.addText(
                                            "§c[Neuro] §fОшибка обучения: " + var43.getMessage());
                                    return;
                                } finally {
                                    training = false;
                                    stopRequested = false;
                                }
                            },
                            "Diadlo-NeuroTrainer");
            trainingThread.setDaemon(true);
            trainingThread.start();
            return true;
        }
    }

    public static synchronized void stopTraining() {
        if (training) {
            stopRequested = true;
            statusMessage = "Остановка обучения...";
        }
    }

    private static class MovementRow {
        float deltaYaw;
        float deltaPitch;
        float accelYaw;
        float accelPitch;

        MovementRow(float dy, float dp, float ay, float ap) {
            this.deltaYaw = dy;
            this.deltaPitch = dp;
            this.accelYaw = ay;
            this.accelPitch = ap;
        }
    }
}
