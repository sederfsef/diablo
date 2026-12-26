package diadlo.engine.neuro;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

import org.apache.commons.io.FilenameUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Environment(EnvType.CLIENT)
public final class NeuroModelManager {
    private static final Gson PRETTY_GSON = new GsonBuilder().setPrettyPrinting().create();
    private static String activeModelName = "";
    private static NeuroNetwork activeNetwork = null;

    private NeuroModelManager() {}

    public static List<File> getAllModelDirectories() {
        List<File> dirs = new ArrayList<>();

        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc != null && mc.runDirectory != null) {
                File runDir = new File(mc.runDirectory, ".diadlo" + File.separator + "neuro");
                if (!runDir.exists()) {
                    runDir.mkdirs();
                }

                dirs.add(runDir);
            }
        } catch (Exception var5) {
        }

        try {
            String home = System.getProperty("user.home");
            if (home != null && !home.isEmpty()) {
                File homeDir = new File(home, ".diadlo" + File.separator + "neuro");
                if (!homeDir.exists()) {
                    homeDir.mkdirs();
                }

                if (!dirs.contains(homeDir)) {
                    dirs.add(homeDir);
                }
            }
        } catch (Exception var4) {
        }

        try {
            File diadloDir =
                    new File("C:" + File.separator + "Diadlo client" + File.separator + "neuro");
            if (!diadloDir.exists()) {
                diadloDir.mkdirs();
            }

            if (!dirs.contains(diadloDir)) {
                dirs.add(diadloDir);
            }
        } catch (Exception var3) {
        }

        return dirs;
    }

    public static File getModelsDirectory() {
        List<File> dirs = getAllModelDirectories();
        if (!dirs.isEmpty()) {
            return dirs.get(0);
        } else {
            String home = System.getProperty("user.home");
            File fallback = new File(home, ".diadlo" + File.separator + "neuro");
            if (!fallback.exists()) {
                fallback.mkdirs();
            }

            return fallback;
        }
    }

    public static List<String> getSavedModels() {
        Set<String> set = new HashSet<>();

        for (File d : getAllModelDirectories()) {
            if (d != null && d.exists() && d.isDirectory()) {
                File[] files = d.listFiles();
                if (files != null) {
                    for (File f : files) {
                        if (f.isFile()) {
                            String name = f.getName();
                            String ext = FilenameUtils.getExtension(name);
                            if (ext.isEmpty()
                                    || ext.equalsIgnoreCase("json")
                                    || ext.equalsIgnoreCase("model")
                                    || ext.equalsIgnoreCase("bin")
                                    || ext.equalsIgnoreCase("neuro")) {
                                set.add(FilenameUtils.removeExtension(name));
                            }
                        }
                    }
                }
            }
        }

        List<String> list = new ArrayList<>(set);
        Collections.sort(list, String.CASE_INSENSITIVE_ORDER);
        return list;
    }

    public static String getActiveModel() {
        return activeModelName;
    }

    public static void setActiveModel(String name) {
        activeModelName = name != null ? name.trim() : "";
        activeNetwork = null;
    }

    public static File findModelFile(String name) {
        if (name != null && !name.trim().isEmpty()) {
            name = name.trim();
            List<File> searchDirs = getAllModelDirectories();
            String[] exts = new String[] {".json", ".model", ".bin", ".neuro", ""};

            for (File dir : searchDirs) {
                if (dir != null && dir.exists() && dir.isDirectory()) {
                    for (String ext : exts) {
                        File file = new File(dir, name + ext);
                        if (file.exists() && file.isFile()) {
                            return file;
                        }
                    }
                }
            }

            return null;
        } else {
            return null;
        }
    }

    public static NeuroNetwork getActiveNetwork() {
        if (activeNetwork != null) {
            return activeNetwork;
        } else {
            if (!activeModelName.isEmpty()) {
                File file = findModelFile(activeModelName);
                if (file != null) {
                    NeuroNetwork net = NeuroNetwork.loadFromFile(file);
                    if (net != null) {
                        activeNetwork = net;
                        return activeNetwork;
                    }
                }
            }

            List<String> models = getSavedModels();
            if (!models.isEmpty()) {
                File first = findModelFile(models.get(0));
                if (first != null) {
                    NeuroNetwork net = NeuroNetwork.loadFromFile(first);
                    if (net != null) {
                        activeModelName = models.get(0);
                        activeNetwork = net;
                        return activeNetwork;
                    }
                }
            }

            activeNetwork = new NeuroNetwork("DefaultHuman");
            return activeNetwork;
        }
    }

    public static boolean saveTrainedModel(String name, NeuroNetwork network) {
        if (name != null && !name.trim().isEmpty() && network != null) {
            name = name.trim();
            network.setName(name);
            boolean savedAny = false;

            for (File dir : getAllModelDirectories()) {
                try {
                    if (!dir.exists()) {
                        dir.mkdirs();
                    }

                    File file = new File(dir, name + ".json");
                    if (network.saveToFile(file)) {
                        savedAny = true;
                    }
                } catch (Exception var6) {
                }
            }

            if (savedAny) {
                activeModelName = name;
                activeNetwork = network;
            }

            return savedAny;
        } else {
            return false;
        }
    }

    public static boolean saveModel(String name) {
        if (name != null && !name.trim().isEmpty()) {
            name = name.trim();
            NeuroNetwork network = new NeuroNetwork(name);
            return saveTrainedModel(name, network);
        } else {
            return false;
        }
    }

    public static boolean deleteModel(String name) {
        if (name != null && !name.trim().isEmpty()) {
            name = name.trim();
            boolean deletedAny = false;
            List<File> dirs = getAllModelDirectories();
            String[] exts = new String[] {".json", ".model", ".bin", ".neuro", ""};

            for (File dir : dirs) {
                if (dir != null && dir.exists() && dir.isDirectory()) {
                    for (String ext : exts) {
                        File file = new File(dir, name + ext);
                        if (file.exists() && file.isFile() && file.delete()) {
                            deletedAny = true;
                        }
                    }
                }
            }

            if (name.equalsIgnoreCase(activeModelName)) {
                activeModelName = "";
                activeNetwork = null;
            }

            return deletedAny;
        } else {
            return false;
        }
    }
}
