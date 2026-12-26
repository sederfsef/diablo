package diadlo.module.impl.combat.nightix.rotation;
import net.minecraft.entity.Entity;
import net.minecraft.client.MinecraftClient;


import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;
import diadlo.module.impl.combat.nightix.recovery.Concatenation;

public final class NeuroRotationService {
    public static final Path ROOT_DIRECTORY;
    public static final Path DATA_DIRECTORY;
    public static final Path MODELS_DIRECTORY;
    private static final Object ACTIVE_MODEL_FILE;
    private static final Object PENDING_MODEL_FILE;
    private static final String MODEL_EXTENSION = ".nrm";
    private static final String DATA_EXTENSION = ".csv";
    private static Object instance;
    private final NeuroRotationRecorder recorder;
    private volatile Object currentModel;
    private volatile Object currentModelName;
    private volatile Object trainingModelName;
    private volatile boolean training;
    private volatile Thread trainingThread;
    private boolean initialized;
    private Object pendingRecordingName;

    public static synchronized NeuroRotationService get() {
        return (NeuroRotationService) getBody();
    }

    private NeuroRotationService() {
        ClassInitialization.ensureInitialized(NeuroRotationRecorder.class);

        this.recorder = new NeuroRotationRecorder();
    }

    static void say(String message, boolean error) {
        sayBody(message, error);
    }

    public static boolean isValidName(String name) {
        return isValidNameBody(name);
    }

    public boolean isRecording() {
        return isRecordingBody(this);
    }

    public boolean isTraining() { return this.training; }
    public String currentModelName() { return this.currentModelName == null ? "нет" : (String) this.currentModelName; }
    public String recordingName() { return (String) NeuroRotationRecorder.nameBody(this.recorder); }
    public int recordingRows() { return NeuroRotationRecorder.sessionRowsBody(this.recorder); }

    public NeuroRotationModel current() {
        return (NeuroRotationModel) currentBody(this);
    }

    public void onAttack(Entity target) {
        onAttackBody(this, target);
    }

    public void tick(MinecraftClient minecraft) {
        tickBody(this, minecraft);
    }

    public synchronized void record(String name) {
        recordBody(this, name);
    }

    public synchronized void stop(String name) {
        stopBody(this, name);
    }

    public synchronized void save() {
        saveBody(this);
    }

    public synchronized void train(String name) {
        $vm$3b0b14a832cf67ce(this);
        if (!isValidName(name)) {
            sayBody("Neuro: плохое имя записи", true);
            return;
        }
        if (isRecording() || training) {
            saveBody(this);
            return;
        }
        if (!Files.isRegularFile(DATA_DIRECTORY.resolve(name + DATA_EXTENSION))) {
            sayBody("Neuro: запись «" + name + "» не найдена", true);
            return;
        }
        this.pendingRecordingName = name;
        saveBody(this);
    }

    public synchronized void cancelTraining() {
        Thread thread = this.trainingThread;
        if (thread != null && thread.isAlive()) thread.interrupt();
    }

    public synchronized void load(String name) {
        loadBody(this, name);
    }

    public List modelNames() {
        return (List) modelNamesBody(this);
    }

    public synchronized void delete(String name) {
        deleteBody(this, name);
    }

    public void openDirectory() {
        openDirectoryBody(this);
    }

    public void list() {
        listBody(this);
    }

    public void info() {
        infoBody(this);
    }

    // $VF: synthetic method
    private static String lambda$modelNames$2(String var0) {
        return (String) $vm$41376363cf510de0(var0);
    }

    // $VF: synthetic method
    private static boolean lambda$modelNames$1(String var0) {
        return $vm$0a7b550a4e1bbb24(var0);
    }

    // $VF: synthetic method
    private static String lambda$modelNames$0(Path var0) {
        return (String) $vm$d3d63ff19d78bb1c(var0);
    }

    // $VF: synthetic method
    private void lambda$runTraining$4(String var1, NeuroRotationModel var2, String var3) {
        $vm$6572d3f87f870a4d(this, var1, var2, var3);
    }

    // $VF: synthetic method
    private static void lambda$runTraining$2(MinecraftClient var0, String var1) {
        $vm$eb4ebdc17d82ca96(var0, var1);
    }

    // $VF: synthetic method
    private static void lambda$runTraining$3(String var0) {
        $vm$78470211a0338e4f(var0);
    }

    // $VF: synthetic method
    private static boolean lambda$runTraining$1() {
        return $vm$c2c7658680092f80();
    }

    // $VF: synthetic method
    private static void lambda$runTraining$0(List var0, int var1) {
        $vm$6c034cbbba5e06bb(var0, var1);
    }

    // $VF: synthetic method
    private void lambda$save$0(MinecraftClient var1, String var2, int var3) {
        $vm$34235fae128b8869(this, var1, var2, var3);
    }

    // $VF: synthetic method
    private static Runnable trainingTask(
            NeuroRotationService service, MinecraftClient minecraft, String name, int workers) {
        return $vm$lambdaFactory$1994(service, minecraft, name, workers);
    }

    // $VF: synthetic method
    private static Runnable datasetSummaryTask(List sequences, int rowCount) {
        return $vm$lambdaFactory$1995(sequences, rowCount);
    }

    // $VF: synthetic method
    private static BooleanSupplier cancellationSupplier() {
        return $vm$lambdaFactory$1996();
    }

    // $VF: synthetic method
    private static Consumer<String> trainingProgressConsumer(MinecraftClient minecraft) {
        return $vm$lambdaFactory$1997(minecraft);
    }

    // $VF: synthetic method
    private static Runnable trainingResultTask(
            NeuroRotationService service, String name, NeuroRotationModel model, String message) {
        return $vm$lambdaFactory$1998(service, name, model, message);
    }

    // $VF: synthetic method
    private static Function<Path, String> filenameFunction() {
        return $vm$lambdaFactory$1999();
    }

    // $VF: synthetic method
    private static Predicate<String> modelExtensionPredicate() {
        return $vm$lambdaFactory$2000();
    }

    // $VF: synthetic method
    private static Function<String, String> stripModelExtensionFunction() {
        return $vm$lambdaFactory$2001();
    }

    // $VF: synthetic method
    private static Predicate<String> validNamePredicate() {
        return $vm$lambdaFactory$2002();
    }

    // $VF: synthetic method
    private static Consumer<String> modelNameConsumer(List names) {
        return $vm$lambdaFactory$2003(names);
    }

    // $VF: synthetic method
    private static Runnable chatMessageTask(String message) {
        return $vm$lambdaFactory$2004(message);
    }

    static {
        String[] var11 = new String[2];

        var11[0] = "neuro";

        var11[1] = "rotation";
        Path rootDirectory = java.nio.file.Path.of(System.getProperty("diadlo.dataDir", "C:\\Diadlo client")).resolve("nightix-aura");
        ROOT_DIRECTORY = rootDirectory;

        Path dataDirectory = ROOT_DIRECTORY.resolve("data");
        DATA_DIRECTORY = dataDirectory;

        Path modelsDirectory = ROOT_DIRECTORY.resolve("models");
        MODELS_DIRECTORY = modelsDirectory;

        Path activeModelFile = ROOT_DIRECTORY.resolve("active.txt");
        ACTIVE_MODEL_FILE = activeModelFile;

        Path pendingModelFile = ROOT_DIRECTORY.resolve("pending.txt");
        PENDING_MODEL_FILE = pendingModelFile;
    }

    public static Object currentBody(Object instance) {
        if (!((NeuroRotationService) instance).initialized) {
            $vm$3b0b14a832cf67ce(instance);
        }

        return ((NeuroRotationService) instance).currentModel;
    }

    public static void deleteBody(Object instance, Object name) {
        try {
            $vm$3b0b14a832cf67ce(instance);

            if (!isValidNameBody(name)) {
                sayBody("Neuro: плохое имя", true);
            } else {
                if (NeuroRotationRecorder.activeBody(((NeuroRotationService) instance).recorder)) {
                    if (((String)
                                    NeuroRotationRecorder.nameBody(
                                            ((NeuroRotationService) instance).recorder))
                            .equalsIgnoreCase((String) name)) {
                        sayBody(
                                Concatenation.join(
                                        "Neuro: «",
                                        name,
                                        "» сейчас пишется. Сначала .neuro stop ",
                                        name),
                                true);
                        return;
                    }
                }

                if (((NeuroRotationService) instance).training) {
                    Object trainingModelName = ((NeuroRotationService) instance).trainingModelName;

                    if (((String) name).equalsIgnoreCase((String) trainingModelName)) {
                        sayBody(
                                Concatenation.join("Neuro: «", name, "» сейчас обучается, подожди"),
                                true);
                        return;
                    }
                }

                ClassInitialization.ensureInitialized(ArrayList.class);
                ArrayList var33 = new ArrayList();
                Object var34 = $vm$c1e9be1c8e25bc51(name);
                Object var35 = $vm$6c2b17d4295587e2(name);
                Path dataDirectory = DATA_DIRECTORY;

                String var38 = Concatenation.join(name, ".prev.csv");
                Path var39 = dataDirectory.resolve(var38);
                List var40 = List.of(var34, var35, var39);
                Iterator var41 = var40.iterator();

                while (true) {
                    if (!var41.hasNext()) {
                        if (var33.isEmpty()) {
                            sayBody(
                                    Concatenation.join(
                                            "Neuro: ни модели, ни записи «",
                                            name,
                                            "» нет. Список: .neuro list"),
                                    true);
                            return;
                        } else {
                            Object currentModelName =
                                    ((NeuroRotationService) instance).currentModelName;

                            if (((String) name).equals(currentModelName)) {
                                ((NeuroRotationService) instance).currentModel = (Object) null;

                                ((NeuroRotationService) instance).currentModelName = (Object) null;

                                try {
                                    Files.deleteIfExists((Path) ACTIVE_MODEL_FILE);
                                } catch (Throwable failure) {
                                    if (failure instanceof IOException) {
                                        java.io.IOException var81 = (java.io.IOException) failure;
                                    } else {
                                        throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(
                                                failure);
                                    }
                                }
                            }

                            Object pendingRecordingName =
                                    ((NeuroRotationService) instance).pendingRecordingName;

                            if (((String) name).equals(pendingRecordingName)) {
                                ((NeuroRotationService) instance).pendingRecordingName =
                                        (Object) null;

                                try {
                                    Files.deleteIfExists((Path) PENDING_MODEL_FILE);
                                } catch (Throwable failure2) {
                                    if (failure2 instanceof IOException) {
                                        java.io.IOException var80 = (java.io.IOException) failure2;
                                    } else {
                                        throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(
                                                failure2);
                                    }
                                }
                            }

                            String var75 = String.join(", ", var33);

                            sayBody(
                                    Concatenation.join("Neuro: «", name, "» удалено: ", var75),
                                    false);
                            return;
                        }
                    }

                    Object var43 = var41.next();
                    Path var44 = (Path) var43;

                    try {
                        if (Files.deleteIfExists(var44)) {
                            String var48 = ROOT_DIRECTORY.relativize(var44).toString();
                            var33.add(var48);
                        }
                    } catch (Throwable failure3) {
                        if (failure3 instanceof IOException) {
                            java.io.IOException var82 = (java.io.IOException) failure3;

                            String var51 = String.valueOf(var44.getFileName());
                            String message = var82.getMessage();

                            sayBody(
                                    Concatenation.join(
                                            "Neuro: не удалось удалить ", var51, ": ", message),
                                    true);
                        } else {
                            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure3);
                        }
                    }
                }
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Object getBody() {
        if (instance == null) {
            ClassInitialization.ensureInitialized(NeuroRotationService.class);
            NeuroRotationService instance2 = new NeuroRotationService();
            instance = instance2;
        }

        return instance;
    }

    public static void infoBody(Object instance) {
        $vm$3b0b14a832cf67ce(instance);

        if (((NeuroRotationService) instance).currentModel == null) {
            sayBody(
                    "Neuro: модель не загружена — Aura в режиме Neuro просто плавно доводит до цели",
                    false);
        } else {
            Object currentModelName = ((NeuroRotationService) instance).currentModelName;

            sayBody(Concatenation.join("Neuro: включена модель «", currentModelName, "»"), false);

            $vm$c8132db2468d4e98(((NeuroRotationService) instance).currentModel);
        }

        if (NeuroRotationRecorder.activeBody(((NeuroRotationService) instance).recorder)) {
            Object nameResult =
                    NeuroRotationRecorder.nameBody(((NeuroRotationService) instance).recorder);

            String var26 =
                    NeuroRotationDataset.formatDuration(
                            NeuroRotationRecorder.sessionRowsBody(
                                    ((NeuroRotationService) instance).recorder));

            int sessionAttacksResult =
                    NeuroRotationRecorder.sessionAttacksBody(
                            ((NeuroRotationService) instance).recorder);

            Object nameResult2 =
                    NeuroRotationRecorder.nameBody(((NeuroRotationService) instance).recorder);

            sayBody(
                    Concatenation.join(
                            "Neuro: идёт запись «",
                            nameResult,
                            "» — ",
                            var26,
                            ", ударов ",
                            sessionAttacksResult,
                            ". Стоп: .neuro stop ",
                            nameResult2),
                    false);
        } else {
            if (((NeuroRotationService) instance).pendingRecordingName != null) {
                Object var39 =
                        $vm$6c2b17d4295587e2(
                                ((NeuroRotationService) instance).pendingRecordingName);

                LinkOption[] var41 = new LinkOption[0];

                if (Files.isRegularFile((Path) var39, var41)) {
                    Object pendingRecordingName =
                            ((NeuroRotationService) instance).pendingRecordingName;

                    String var47 =
                            NeuroRotationDataset.formatDuration(
                                    NeuroRotationDataset.countRows(
                                            (Path)
                                                    $vm$6c2b17d4295587e2(
                                                            ((NeuroRotationService) instance)
                                                                    .pendingRecordingName)));

                    sayBody(
                            Concatenation.join(
                                    "Neuro: запись «",
                                    pendingRecordingName,
                                    "» (",
                                    var47,
                                    ") ждёт обучения: .neuro save"),
                            false);
                }
            }
        }

        if (((NeuroRotationService) instance).training) {
            Object trainingModelName = ((NeuroRotationService) instance).trainingModelName;

            sayBody(Concatenation.join("Neuro: обучается «", trainingModelName, "»"), false);
        }
    }

    public static Object $vm$d3d63ff19d78bb1c(Object var0) {
        return ((Path) var0).getFileName().toString();
    }

    public static boolean $vm$0a7b550a4e1bbb24(Object var0) {
        return ((String) var0).endsWith(".nrm");
    }

    public static Object $vm$41376363cf510de0(Object var0) {
        int var13 = ((String) var0).length();

        int var15 = ".nrm".length();
        int var16 = var13 - var15;
        return ((String) var0).substring((byte) 0, var16);
    }

    public static void $vm$6c034cbbba5e06bb(Object var0, int var1) {
        int var13 = ((List) var0).size();
        String var15 = NeuroRotationDataset.formatDuration(var1);

        sayBody(
                Concatenation.join(
                        "Neuro: боёв ", var13, ", боевых тиков ", var1, " (", var15, ")"),
                false);
    }

    public static boolean $vm$c2c7658680092f80() {
        return Thread.currentThread().isInterrupted();
    }

    public static void $vm$eb4ebdc17d82ca96(Object var0, Object var1) {
        Runnable var13 = chatMessageTask((String) var1);
        ((MinecraftClient) var0).execute(var13);
    }

    public static void $vm$78470211a0338e4f(Object var0) {
        sayBody(Concatenation.join("Neuro: ", var0), false);
    }

    public static void $vm$6572d3f87f870a4d(Object var0, Object var1, Object var2, Object var3) {
        $vm$73e121b5b750bc06(var0, var1, var2, var3);
    }

    public static void $vm$34235fae128b8869(Object var0, Object var1, Object var2, int var3) {
        $vm$ddd9a41046655625(var0, var1, var2, var3);
    }

    public static void listBody(Object instance) {
        try {
            Object var10 = instance;
            $vm$3b0b14a832cf67ce(instance);
            Object modelNamesResult = modelNamesBody(instance);

            if (((List) modelNamesResult).isEmpty()) {
                sayBody(
                        "Neuro: обученных моделей нет. .neuro record <имя> → .neuro stop <имя> → .neuro save",
                        false);
            } else {
                sayBody("Neuro: обученные модели (> — включена)", false);
                Iterator var17 = ((List) modelNamesResult).iterator();

                while (true) {
                    if (!var17.hasNext()) {
                        return;
                    }

                    Object var19 = var17.next();
                    String var20 = (String) var19;

                    String var39;
                    try {
                        Object var24;
                        label33:
                        {
                            Object currentModelName =
                                    ((NeuroRotationService) var10).currentModelName;

                            if (var20.equals(currentModelName)) {
                                if (((NeuroRotationService) var10).currentModel != null) {
                                    var24 = ((NeuroRotationService) var10).currentModel;
                                    break label33;
                                }
                            }

                            var24 = NeuroRotationModel.load((Path) $vm$c1e9be1c8e25bc51(var20));
                        }

                        String var27 =
                                NeuroRotationDataset.formatDuration(
                                        NeuroRotationModel.sampleCountBody(var24));

                        float modelHitboxRateResult = NeuroRotationModel.modelHitboxRateBody(var24);

                        int var31 = Math.round(100.0F * modelHitboxRateResult);

                        float humanHitboxRateResult = NeuroRotationModel.humanHitboxRateBody(var24);

                        int var35 = Math.round(100.0F * humanHitboxRateResult);

                        var39 =
                                Concatenation.join(
                                        var27, " записи, на цели ", var31, "% (рука ", var35, "%)");
                    } catch (Throwable failure) {
                        if (failure instanceof IOException) {
                            String message = ((java.io.IOException) failure).getMessage();

                            var39 = Concatenation.join("не читается: ", message);
                        } else {
                            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                        }
                    }

                    Object currentModelName2 = ((NeuroRotationService) var10).currentModelName;
                    boolean var45 = var20.equals(currentModelName2);
                    String var46;
                    if (var45) {
                        var46 = " > ";
                    } else {
                        var46 = " · ";
                    }

                    sayBody(Concatenation.join(var46, var20, " — ", var39), false);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void loadBody(Object instance, Object name) {
        try {
            Object var11 = instance;
            Object var12 = name;
            $vm$3b0b14a832cf67ce(instance);

            if (isValidNameBody(name)) {
                Object var14 = $vm$c1e9be1c8e25bc51(name);

                LinkOption[] var16 = new LinkOption[0];

                if (Files.isRegularFile((Path) var14, var16)) {
                    try {
                        NeuroRotationModel var24 =
                                NeuroRotationModel.load((Path) $vm$c1e9be1c8e25bc51(var12));
                        $vm$063031be6ab363c3(var11, var12, var24);

                        sayBody(Concatenation.join("Neuro: загружена модель «", var12, "»"), false);

                        $vm$c8132db2468d4e98(((NeuroRotationService) var11).currentModel);
                    } catch (Throwable failure) {
                        if (failure instanceof IOException) {
                            String message = ((java.io.IOException) failure).getMessage();

                            sayBody(
                                    Concatenation.join(
                                            "Neuro: модель «", name, "» не читается: ", message),
                                    true);
                        } else {
                            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                        }
                    }

                    return;
                }
            }

            sayBody(
                    Concatenation.join(
                            "Neuro: обученной модели «", name, "» нет. Список: .neuro list"),
                    true);
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void recordBody(Object instance, Object name) {
        try {
            Object var11 = instance;
            Object var12 = name;
            $vm$3b0b14a832cf67ce(instance);

            if (!isValidNameBody(name)) {
                sayBody("Neuro: имя — 1–32 буквы, цифры, «_», «.» или «-»", true);
            } else {
                if (NeuroRotationRecorder.activeBody(((NeuroRotationService) instance).recorder)) {
                    Object nameResult =
                            NeuroRotationRecorder.nameBody(
                                    ((NeuroRotationService) instance).recorder);

                    Object nameResult2 =
                            NeuroRotationRecorder.nameBody(
                                    ((NeuroRotationService) instance).recorder);

                    sayBody(
                            Concatenation.join(
                                    "Neuro: уже пишется «",
                                    nameResult,
                                    "». Стоп: .neuro stop ",
                                    nameResult2),
                            false);
                } else {
                    if (((NeuroRotationService) instance).training) {
                        Object trainingModelName =
                                ((NeuroRotationService) instance).trainingModelName;

                        if (((String) name).equalsIgnoreCase((String) trainingModelName)) {
                            sayBody(
                                    Concatenation.join(
                                            "Neuro: на «", name, "» сейчас идёт обучение"),
                                    true);
                            return;
                        }
                    }

                    Object var33 = $vm$6c2b17d4295587e2(name);

                    try {
                        LinkOption[] var35 = new LinkOption[0];

                        if (Files.isRegularFile((Path) var33, var35)) {
                            Path dataDirectory = DATA_DIRECTORY;

                            String var39 = Concatenation.join(var12, ".prev.csv");
                            Path var40 = dataDirectory.resolve(var39);

                            CopyOption[] var42 = new CopyOption[1];

                            StandardCopyOption replaceExisting =
                                    StandardCopyOption.REPLACE_EXISTING;
                            var42[0] = replaceExisting;
                            Files.move((Path) var33, var40, var42);
                        }

                        NeuroRotationRecorder.$vm$c5f445b4fbbc85c9(
                                ((NeuroRotationService) var11).recorder, var33, var12);
                    } catch (Throwable failure) {
                        if (failure instanceof IOException) {
                            java.io.IOException var62 = (java.io.IOException) failure;

                            String var48 = String.valueOf(((Path) var33).getFileName());
                            String message = var62.getMessage();

                            sayBody(
                                    Concatenation.join(
                                            "Neuro: не удалось открыть ", var48, ": ", message),
                                    true);
                            return;
                        } else {
                            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                        }
                    }

                    sayBody(
                            Concatenation.join(
                                    "Neuro: пишу «",
                                    name,
                                    "» с нуля. Дерись руками как обычно: пишутся камера, цель и удары, только когда рядом есть цель."),
                            false);

                    sayBody(
                            Concatenation.join(
                                    "Нужно от 5 минут боя, для копии 1 в 1 — 15–25. Потом: .neuro stop ",
                                    name,
                                    " и .neuro save"),
                            false);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void saveBody(Object instance) {
        $vm$3b0b14a832cf67ce(instance);

        if (NeuroRotationRecorder.activeBody(((NeuroRotationService) instance).recorder)) {
            Object nameResult =
                    NeuroRotationRecorder.nameBody(((NeuroRotationService) instance).recorder);

            sayBody(
                    Concatenation.join("Neuro: сначала останови запись: .neuro stop ", nameResult),
                    true);
        } else {
            if (((NeuroRotationService) instance).training) {
                Object trainingModelName = ((NeuroRotationService) instance).trainingModelName;

                sayBody(
                        Concatenation.join(
                                "Neuro: уже обучается «", trainingModelName, "», подожди"),
                        false);
            } else {
                if (((NeuroRotationService) instance).pendingRecordingName != null) {
                    Object var26 =
                            $vm$6c2b17d4295587e2(
                                    ((NeuroRotationService) instance).pendingRecordingName);

                    LinkOption[] var28 = new LinkOption[0];

                    if (Files.isRegularFile((Path) var26, var28)) {
                        Object trainingModelName2 =
                                ((NeuroRotationService) instance).pendingRecordingName;

                        ((NeuroRotationService) instance).training = true;
                        ((NeuroRotationService) instance).trainingModelName = trainingModelName2;

                        int var39 = Runtime.getRuntime().availableProcessors() / 2;
                        int var40 = Math.min((byte) 6, var39);
                        int var41 = Math.max((byte) 1, var40);
                        MinecraftClient minecraft = MinecraftClient.getInstance();

                        sayBody(
                                Concatenation.join(
                                        "Neuro: обучаю «",
                                        trainingModelName2,
                                        "» только на этой записи. Играть можно, это займёт до минуты."),
                                false);
                        ClassInitialization.ensureInitialized(Thread.class);
                        Runnable var47 =
                                trainingTask(
                                        (NeuroRotationService) instance,
                                        minecraft,
                                        (String) trainingModelName2,
                                        var41);

                        Thread thread = new Thread(var47, "Nightix-Neuro-Train");
                        ((NeuroRotationService) instance).trainingThread = thread;

                        thread.setDaemon(true);

                        thread.setPriority((byte) 1);
                        thread.start();
                        return;
                    }
                }

                sayBody(
                        "Neuro: нет остановленной записи. Сначала .neuro record <имя>, потом .neuro stop <имя>",
                        true);
            }
        }
    }

    public static void sayBody(Object message, boolean error) {
        MinecraftClient client = MinecraftClient.getInstance();
        client.execute(() -> { if (client.player != null) client.player.sendMessage(net.minecraft.text.Text.literal((error ? "[Neuro] " : "") + message), false); });
    }

    public static void stopBody(Object instance, Object name) {
        try {
            Object var11 = instance;
            $vm$3b0b14a832cf67ce(instance);

            if (!NeuroRotationRecorder.activeBody(((NeuroRotationService) instance).recorder)) {
                sayBody("Neuro: запись не идёт", false);
            } else {
                if (!((String)
                                NeuroRotationRecorder.nameBody(
                                        ((NeuroRotationService) instance).recorder))
                        .equalsIgnoreCase((String) name)) {
                    Object nameResult =
                            NeuroRotationRecorder.nameBody(
                                    ((NeuroRotationService) instance).recorder);

                    sayBody(
                            Concatenation.join(
                                    "Neuro: сейчас пишется «", nameResult, "», а не «", name, "»"),
                            true);
                } else {
                    Object nameResult2 =
                            NeuroRotationRecorder.nameBody(
                                    ((NeuroRotationService) instance).recorder);

                    int sessionRowsResult =
                            NeuroRotationRecorder.sessionRowsBody(
                                    ((NeuroRotationService) instance).recorder);

                    int sessionAttacksResult =
                            NeuroRotationRecorder.sessionAttacksBody(
                                    ((NeuroRotationService) instance).recorder);

                    try {
                        NeuroRotationRecorder.$vm$a1bb0757d5d65f17(
                                ((NeuroRotationService) var11).recorder);
                    } catch (Throwable failure) {
                        if (failure instanceof IOException) {
                            String message = ((java.io.IOException) failure).getMessage();

                            sayBody(
                                    Concatenation.join("Neuro: при закрытии файла: ", message),
                                    true);
                        } else {
                            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                        }
                    }

                    ((NeuroRotationService) instance).pendingRecordingName = nameResult2;

                    $vm$297fac3667041d18(PENDING_MODEL_FILE, nameResult2);
                    String var40 = NeuroRotationDataset.formatDuration(sessionRowsResult);

                    sayBody(
                            Concatenation.join(
                                    "Neuro: «",
                                    nameResult2,
                                    "» записано: ",
                                    var40,
                                    " боя, ударов ",
                                    sessionAttacksResult),
                            false);

                    if (sessionRowsResult < 6000) {
                        String var48 = NeuroRotationDataset.formatDuration((short) 6000);

                        sayBody(
                                Concatenation.join(
                                        "Этого мало для обучения (нужно от ",
                                        var48,
                                        "). Запиши заново подольше."),
                                true);
                    } else {
                        sayBody("Обучить на этой записи: .neuro save", false);
                    }
                }
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static boolean isRecordingBody(Object var0) {
        return NeuroRotationRecorder.activeBody(((NeuroRotationService) var0).recorder);
    }

    public static boolean isValidNameBody(Object name) {
        return (name != null)
                && ((String) name).matches("[\\p{L}\\p{N}_.-]{1,32}")
                && (!((String) name).equals("."))
                && (!((String) name).equals(".."));
    }

    public static Object modelNamesBody(Object instance) {
        try {
            ClassInitialization.ensureInitialized(ArrayList.class);
            ArrayList var10 = new ArrayList();
            Path modelsDirectory = MODELS_DIRECTORY;

            LinkOption[] var13 = new LinkOption[0];

            if (!Files.isDirectory(modelsDirectory, var13)) {
                return var10;
            } else {
                try {
                    Stream var16 = Files.list(MODELS_DIRECTORY);

                    try {
                        Function var17 = filenameFunction();
                        Stream var18 = var16.map(var17);
                        Predicate var19 = modelExtensionPredicate();
                        Stream var20 = var18.filter(var19);
                        Function var21 = stripModelExtensionFunction();
                        Stream var22 = var20.map(var21);
                        Predicate var23 = validNamePredicate();
                        Stream var24 = var22.filter(var23);
                        Comparator caseInsensitiveOrder = String.CASE_INSENSITIVE_ORDER;
                        Stream var26 = var24.sorted(caseInsensitiveOrder);
                        Objects.requireNonNull(var10);
                        Consumer var28 = modelNameConsumer(var10);
                        var26.forEach(var28);
                    } catch (Throwable failure) {
                        if (var16 != null) {
                            try {
                                var16.close();
                            } catch (Throwable failure2) {
                                failure.addSuppressed(failure2);
                            }
                        }

                        throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                    }

                    if (var16 != null) {
                        var16.close();
                    }
                } catch (Throwable failure3) {
                    if (failure3 instanceof IOException) {
                        java.io.IOException var34 = (java.io.IOException) failure3;
                    } else {
                        throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure3);
                    }
                }

                return var10;
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void onAttackBody(Object var0, Object target) {
        NeuroRotationRecorder.onAttackBody(((NeuroRotationService) var0).recorder, target);
    }

    public static void openDirectoryBody(Object var0) {
        try {
            try {
                Path dataDirectory = DATA_DIRECTORY;

                FileAttribute[] var12 = new FileAttribute[0];
                Files.createDirectories(dataDirectory, var12);
                Path modelsDirectory = MODELS_DIRECTORY;

                FileAttribute[] var15 = new FileAttribute[0];
                Files.createDirectories(modelsDirectory, var15);
            } catch (Throwable failure) {
                if (failure instanceof IOException) {
                    String message = ((java.io.IOException) failure).getMessage();

                    sayBody(Concatenation.join("Neuro: папка не создаётся: ", message), true);
                    return;
                } else {
                    throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                }
            }

            net.minecraft.util.Util.getOperatingSystem().open(ROOT_DIRECTORY.toFile());

            String var23 = String.valueOf(ROOT_DIRECTORY);

            sayBody(
                    Concatenation.join("Neuro: ", var23, " (data — записи, models — модели)"),
                    false);
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void tickBody(Object var0, Object minecraft) {
        Object tickResult =
                NeuroRotationRecorder.tickBody(((NeuroRotationService) var0).recorder, minecraft);
        if (tickResult != null) {
            sayBody(
                    Concatenation.join("Neuro: запись остановлена, файл не пишется: ", tickResult),
                    true);
        }
    }

    public static void $vm$063031be6ab363c3(Object var0, Object var1, Object var2) {
        ((NeuroRotationService) var0).currentModel = var2;
        ((NeuroRotationService) var0).currentModelName = var1;

        ((NeuroRotationService) var0).initialized = true;

        $vm$297fac3667041d18(ACTIVE_MODEL_FILE, var1);
    }

    public static void $vm$297fac3667041d18(Object var0, Object var1) {
        try {
            Object var11 = var0;
            Object var12 = var1;

            try {
                Path rootDirectory = ROOT_DIRECTORY;

                FileAttribute[] var15 = new FileAttribute[0];
                Files.createDirectories(rootDirectory, var15);
                Charset utf8 = StandardCharsets.UTF_8;

                OpenOption[] var18 = new OpenOption[0];
                Files.writeString((Path) var11, (CharSequence) var12, utf8, var18);
            } catch (Throwable failure) {
                if (failure instanceof IOException) {
                    java.io.IOException var27 = (java.io.IOException) failure;

                    String var21 = String.valueOf(((Path) var0).getFileName());
                    String message = var27.getMessage();

                    sayBody(
                            Concatenation.join("Neuro: не удалось записать ", var21, ": ", message),
                            true);
                } else {
                    throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void $vm$3b0b14a832cf67ce(Object var0) {
        try {
            Object var10 = var0;

            if (!((NeuroRotationService) var0).initialized) {
                ((NeuroRotationService) var0).initialized = true;

                Object pendingRecordingName = $vm$90c6752e59b9f579(PENDING_MODEL_FILE);
                ((NeuroRotationService) var0).pendingRecordingName = pendingRecordingName;

                Object currentModelName = $vm$90c6752e59b9f579(ACTIVE_MODEL_FILE);
                if (currentModelName != null) {
                    Object var17 = $vm$c1e9be1c8e25bc51(currentModelName);

                    LinkOption[] var19 = new LinkOption[0];

                    if (Files.isRegularFile((Path) var17, var19)) {
                        try {
                            NeuroRotationModel currentModel =
                                    NeuroRotationModel.load(
                                            (Path) $vm$c1e9be1c8e25bc51(currentModelName));
                            ((NeuroRotationService) var10).currentModel = currentModel;
                            ((NeuroRotationService) var10).currentModelName = currentModelName;
                        } catch (Throwable failure) {
                            if (failure instanceof IOException) {
                                String message = ((java.io.IOException) failure).getMessage();

                                sayBody(
                                        Concatenation.join(
                                                "Neuro: модель «",
                                                currentModelName,
                                                "» не читается: ",
                                                message,
                                                ". Обучи заново: .neuro record / stop / save"),
                                        true);
                            } else {
                                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                            }
                        }

                        return;
                    }
                }
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Object $vm$6c2b17d4295587e2(Object var0) {
        Path dataDirectory = DATA_DIRECTORY;

        String var13 = Concatenation.join(var0, ".csv");
        return dataDirectory.resolve(var13);
    }

    public static void $vm$73e121b5b750bc06(Object var0, Object var1, Object var2, Object var3) {
        Object var16 = var3;

        ((NeuroRotationService) var0).training = false;

        ((NeuroRotationService) var0).trainingModelName = (Object) null;
        if (var3 == null && var2 != null) {
            $vm$063031be6ab363c3(var0, var1, var2);

            sayBody(
                    Concatenation.join("Neuro: модель «", var1, "» обучена, сохранена и включена."),
                    false);
            $vm$c8132db2468d4e98(var2);
        } else {
            if (var3 == null) {
                var16 = "обучение не дало модели";
            }

            sayBody(Concatenation.join("Neuro: ", var16), true);
        }
    }

    public static Object $vm$c1e9be1c8e25bc51(Object var0) {
        Path modelsDirectory = MODELS_DIRECTORY;

        String var13 = Concatenation.join(var0, ".nrm");
        return modelsDirectory.resolve(var13);
    }

    public static void $vm$c8132db2468d4e98(Object var0) {
        Locale root = Locale.ROOT;

        Object[] var14 = new Object[3];

        String var17 =
                NeuroRotationDataset.formatDuration(NeuroRotationModel.sampleCountBody(var0));
        var14[0] = var17;

        float replayFractionResult = NeuroRotationModel.replayFractionBody(var0);

        Float var22 = 100.0F * replayFractionResult;
        var14[1] = var22;

        Float meanReplayRunResult = NeuroRotationModel.meanReplayRunBody(var0);
        var14[2] = meanReplayRunResult;

        sayBody(
                String.format(
                        root,
                        "  обучена на %s боя · копий твоих движений %.0f%%, отрезками по %.1f тика",
                        var14),
                false);
        Locale root2 = Locale.ROOT;

        Object[] var31 = new Object[2];

        float humanHitboxRateResult = NeuroRotationModel.humanHitboxRateBody(var0);

        Float var36 = 100.0F * humanHitboxRateResult;
        var31[0] = var36;

        float modelHitboxRateResult = NeuroRotationModel.modelHitboxRateBody(var0);

        Float var41 = 100.0F * modelHitboxRateResult;
        var31[1] = var41;

        sayBody(
                String.format(root2, "  прицел на хитбоксе: рука %.0f%% · модель %.0f%%", var31),
                false);
        Locale root3 = Locale.ROOT;

        Object[] var47 = new Object[2];

        Float humanMeanStepResult = NeuroRotationModel.humanMeanStepBody(var0);
        var47[0] = humanMeanStepResult;

        Float modelMeanStepResult = NeuroRotationModel.modelMeanStepBody(var0);
        var47[1] = modelMeanStepResult;

        sayBody(
                String.format(root3, "  средний шаг за тик: рука %.2f° · модель %.2f°", var47),
                false);
        Locale root4 = Locale.ROOT;

        Object[] var59 = new Object[2];

        float humanStationaryFractionResult = NeuroRotationModel.humanStationaryFractionBody(var0);

        Float var64 = 100.0F * humanStationaryFractionResult;
        var59[0] = var64;

        float modelStationaryFractionResult = NeuroRotationModel.modelStationaryFractionBody(var0);

        Float var69 = 100.0F * modelStationaryFractionResult;
        var59[1] = var69;

        sayBody(
                String.format(root4, "  тиков без движения: рука %.0f%% · модель %.0f%%", var59),
                false);
    }

    public static void $vm$ddd9a41046655625(Object var0, Object var1, Object var2, int var3) {
        try {
            Object var15 = var1;
            Object var16 = var2;
            int var13 = var3;
            String var17 = null;
            NeuroRotationModel var18 = null;

            try {
                List var22 =
                        NeuroRotationDataset.splitSequences(
                                NeuroRotationDataset.readRows((Path) $vm$6c2b17d4295587e2(var16)),
                                (byte) 20);
                int var23 = NeuroRotationTrainer.countTransitions(var22);

                if (var23 < 6000) {
                    String var25 = NeuroRotationDataset.formatDuration(var23);

                    String var27 = NeuroRotationDataset.formatDuration((short) 6000);

                    var17 =
                            Concatenation.join(
                                    "мало боя: ",
                                    var25,
                                    " годных тиков в записи, нужно от ",
                                    var27,
                                    " (лучше 15–25 мин). Запиши заново: .neuro record ",
                                    var16);
                } else {
                    Runnable var31 = datasetSummaryTask(var22, var23);
                    ((MinecraftClient) var15).execute(var31);

                    long var33 = System.nanoTime();
                    BooleanSupplier var35 = cancellationSupplier();
                    Consumer var36 = trainingProgressConsumer((MinecraftClient) var15);
                    NeuroRotationModel var37 =
                            NeuroRotationTrainer.train(
                                    var22, (byte) 60, var13, var33, var35, var36);
                    var18 = var37;
                    Object var38 = $vm$c1e9be1c8e25bc51(var16);
                    NeuroRotationModel.$vm$9a7fe8ca88e45011(var37, var38);
                }
            } catch (Throwable failure) {
                if (failure instanceof InterruptedException || failure instanceof NeuroRotationTrainer.Cancelled) {
                    Thread.currentThread().interrupt();
                    var17 = "обучение прервано";
                } else if (failure instanceof Exception) {
                    java.lang.Exception var48 = (java.lang.Exception) failure;

                    String simpleName = ((Class) var48.getClass()).getSimpleName();
                    String message = var48.getMessage();

                    var17 = Concatenation.join(simpleName, ": ", message);
                } else {
                    throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                }
            }

            Runnable var46 =
                    trainingResultTask((NeuroRotationService) var0, (String) var2, var18, var17);
            ((MinecraftClient) var1).execute(var46);
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Object $vm$90c6752e59b9f579(Object var0) {
        try {
            Object var10 = var0;

            try {
                LinkOption[] var12 = new LinkOption[0];

                if (!Files.isRegularFile((Path) var10, var12)) {
                    return null;
                } else {
                    Charset utf8 = StandardCharsets.UTF_8;

                    String var17 = Files.readString((Path) var10, utf8).trim();

                    if (!isValidNameBody(var17)) {
                        var17 = null;
                    }

                    return var17;
                }
            } catch (Throwable failure) {
                if (failure instanceof IOException) {
                    java.io.IOException var21 = (java.io.IOException) failure;

                    return null;
                } else {
                    throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Runnable $vm$lambdaFactory$1994(
            NeuroRotationService var0, MinecraftClient var1, String var2, int var3) {
        return new NeuroRotationService.RecoveredLambda1994(var0, var1, var2, var3);
    }

    public static Runnable $vm$lambdaFactory$1995(List var0, int var1) {
        return new NeuroRotationService.RecoveredLambda1995(var0, var1);
    }

    public static BooleanSupplier $vm$lambdaFactory$1996() {
        return NeuroRotationService.RecoveredLambda1996.INSTANCE;
    }

    public static Consumer<String> $vm$lambdaFactory$1997(MinecraftClient var0) {
        return new NeuroRotationService.RecoveredLambda1997(var0);
    }

    public static Runnable $vm$lambdaFactory$1998(
            NeuroRotationService var0, String var1, NeuroRotationModel var2, String var3) {
        return new NeuroRotationService.RecoveredLambda1998(var0, var1, var2, var3);
    }

    public static Function<Path, String> $vm$lambdaFactory$1999() {
        return NeuroRotationService.RecoveredLambda1999.INSTANCE;
    }

    public static Predicate<String> $vm$lambdaFactory$2000() {
        return NeuroRotationService.RecoveredLambda2000.INSTANCE;
    }

    public static Function<String, String> $vm$lambdaFactory$2001() {
        return NeuroRotationService.RecoveredLambda2001.INSTANCE;
    }

    public static Predicate<String> $vm$lambdaFactory$2002() {
        return NeuroRotationService.RecoveredLambda2002.INSTANCE;
    }

    public static Consumer<String> $vm$lambdaFactory$2003(List var0) {
        return new NeuroRotationService.RecoveredLambda2003(var0);
    }

    public static Runnable $vm$lambdaFactory$2004(String var0) {
        return new NeuroRotationService.RecoveredLambda2004(var0);
    }

    public static void $vm$access$2105(
            NeuroRotationService var0, MinecraftClient var1, String var2, int var3) {
        var0.lambda$save$0(var1, var2, var3);
    }

    public static void $vm$access$2106(List var0, int var1) {
        lambda$runTraining$0(var0, var1);
    }

    public static boolean $vm$access$2107() {
        return lambda$runTraining$1();
    }

    public static void $vm$access$2108(MinecraftClient var0, String var1) {
        lambda$runTraining$2(var0, var1);
    }

    public static void $vm$access$2109(
            NeuroRotationService var0, String var1, NeuroRotationModel var2, String var3) {
        var0.lambda$runTraining$4(var1, var2, var3);
    }

    public static String $vm$access$2110(Path var0) {
        return lambda$modelNames$0(var0);
    }

    public static boolean $vm$access$2111(String var0) {
        return lambda$modelNames$1(var0);
    }

    public static String $vm$access$2112(String var0) {
        return lambda$modelNames$2(var0);
    }

    public static void $vm$access$2113(String var0) {
        lambda$runTraining$3(var0);
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1994 implements Runnable {
        private final NeuroRotationService capture0;
        private final MinecraftClient capture1;
        private final String capture2;
        private final int capture3;

        public RecoveredLambda1994(
                NeuroRotationService var1, MinecraftClient var2, String var3, int var4) {
            this.capture0 = var1;
            this.capture1 = var2;
            this.capture2 = var3;
            this.capture3 = var4;
        }

        @Override
        public void run() {
            NeuroRotationService.$vm$access$2105(
                    this.capture0, this.capture1, this.capture2, this.capture3);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1995 implements Runnable {
        private final List capture0;
        private final int capture1;

        public RecoveredLambda1995(List var1, int var2) {
            this.capture0 = var1;
            this.capture1 = var2;
        }

        @Override
        public void run() {
            NeuroRotationService.$vm$access$2106(this.capture0, this.capture1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1996 implements BooleanSupplier {
        public static final NeuroRotationService.RecoveredLambda1996 INSTANCE =
                new NeuroRotationService.RecoveredLambda1996();

        @Override
        public boolean getAsBoolean() {
            return NeuroRotationService.$vm$access$2107();
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1997 implements Consumer {
        private final MinecraftClient capture0;

        public RecoveredLambda1997(MinecraftClient var1) {
            this.capture0 = var1;
        }

        @Override
        public void accept(Object var1) {
            NeuroRotationService.$vm$access$2108(this.capture0, (String) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1998 implements Runnable {
        private final NeuroRotationService capture0;
        private final String capture1;
        private final NeuroRotationModel capture2;
        private final String capture3;

        public RecoveredLambda1998(
                NeuroRotationService var1, String var2, NeuroRotationModel var3, String var4) {
            this.capture0 = var1;
            this.capture1 = var2;
            this.capture2 = var3;
            this.capture3 = var4;
        }

        @Override
        public void run() {
            NeuroRotationService.$vm$access$2109(
                    this.capture0, this.capture1, this.capture2, this.capture3);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1999 implements Function {
        public static final NeuroRotationService.RecoveredLambda1999 INSTANCE =
                new NeuroRotationService.RecoveredLambda1999();

        @Override
        public Object apply(Object var1) {
            return NeuroRotationService.$vm$access$2110((Path) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda2000 implements Predicate {
        public static final NeuroRotationService.RecoveredLambda2000 INSTANCE =
                new NeuroRotationService.RecoveredLambda2000();

        @Override
        public boolean test(Object var1) {
            return NeuroRotationService.$vm$access$2111((String) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda2001 implements Function {
        public static final NeuroRotationService.RecoveredLambda2001 INSTANCE =
                new NeuroRotationService.RecoveredLambda2001();

        @Override
        public Object apply(Object var1) {
            return NeuroRotationService.$vm$access$2112((String) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda2002 implements Predicate {
        public static final NeuroRotationService.RecoveredLambda2002 INSTANCE =
                new NeuroRotationService.RecoveredLambda2002();

        @Override
        public boolean test(Object var1) {
            return NeuroRotationService.isValidName((String) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda2003 implements Consumer {
        private final List capture0;

        public RecoveredLambda2003(List var1) {
            this.capture0 = var1;
        }

        @Override
        public void accept(Object var1) {
            this.capture0.add((String) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda2004 implements Runnable {
        private final String capture0;

        public RecoveredLambda2004(String var1) {
            this.capture0 = var1;
        }

        @Override
        public void run() {
            NeuroRotationService.$vm$access$2113(this.capture0);
        }
    }
}
