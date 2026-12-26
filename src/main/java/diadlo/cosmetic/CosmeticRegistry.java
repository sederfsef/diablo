package diadlo.cosmetic;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import diadlo.cosmetic.animation.CosmeticAnimationEngine;
import diadlo.cosmetic.animation.ModelAnimation;
import diadlo.cosmetic.animation.ModelBone;
import diadlo.cosmetic.pulse.loader.PulseCosmeticLoader;
import diadlo.cosmetic.pulse.model.PulseCosmeticModel;
import diadlo.module.impl.visuals.Cosmetics;

public class CosmeticRegistry {
   private static final CosmeticRegistry INSTANCE = new CosmeticRegistry();
   private final Map<CosmeticCategory, List<CosmeticItem>> items = new EnumMap<>(CosmeticCategory.class);
   private final Map<CosmeticCategory, Integer> selected = new EnumMap<>(CosmeticCategory.class);
   private volatile boolean loaded = false;
   private static final Map<String, CosmeticCategory> CATEGORY_MAP = Map.ofEntries(
      Map.entry("simplewings", CosmeticCategory.WINGS),
      Map.entry("Bunny-Asset", CosmeticCategory.BACK),
      Map.entry("MouseEars", CosmeticCategory.HEAD),
      Map.entry("Beret", CosmeticCategory.HEAD),
      Map.entry("Mushroom Cap", CosmeticCategory.HEAD),
      Map.entry("Mushroom Cap (Crimson)", CosmeticCategory.HEAD),
      Map.entry("Pumpkin Hat", CosmeticCategory.HEAD)
   );

   private CosmeticRegistry() {
      for (CosmeticCategory cat : CosmeticCategory.values()) {
         this.items.put(cat, new ArrayList<>());
         this.selected.put(cat, -1);
      }
   }

   public static CosmeticRegistry getInstance() {
      return INSTANCE;
   }

   public void loadFromDirectory(Path assetsDir) {
      for (CosmeticCategory cat : CosmeticCategory.values()) {
         this.items.get(cat).clear();
         this.selected.put(cat, -1);
      }

      int totalLoaded = 0;
      if (assetsDir != null && Files.exists(assetsDir) && Files.isDirectory(assetsDir)) {
         Iterator var49 = CATEGORY_MAP.entrySet().iterator();

         label405:
         while (true) {
            String folderName;
            CosmeticCategory category;
            Path subDir;
            while (true) {
               if (!var49.hasNext()) {
                  break label405;
               }

               Entry<String, CosmeticCategory> entry = (Entry<String, CosmeticCategory>)var49.next();
               folderName = entry.getKey();
               category = entry.getValue();
               subDir = assetsDir.resolve(folderName);
               if (Files.exists(subDir) && Files.isDirectory(subDir)) {
                  break;
               }

               Path altDir = assetsDir.getParent() != null ? assetsDir.getParent().resolve("Новая папка").resolve(folderName) : null;
               if (altDir != null && Files.exists(altDir) && Files.isDirectory(altDir)) {
                  subDir = altDir;
                  break;
               }

               Path directNewFolder = Paths.get("C:\\Users\\toppc\\OneDrive\\Desktop\\diadlo\\Новая папка");
               if (folderName.equals("MouseEars") && Files.exists(directNewFolder) && Files.isDirectory(directNewFolder)) {
                  subDir = directNewFolder;
                  break;
               }

               Path rootDir = Paths.get("C:\\Users\\toppc\\OneDrive\\Desktop\\diadlo").resolve(folderName);
               if (Files.exists(rootDir) && Files.isDirectory(rootDir)) {
                  subDir = rootDir;
                  break;
               }
            }

            try (Stream<Path> stream = Files.list(subDir)) {
               Optional<Path> bbmodelOpt = stream.filter(p -> p.toString().endsWith(".bbmodel")).findFirst();
               if (bbmodelOpt.isPresent()) {
                  Path bbmodelPath = bbmodelOpt.get();

                  try {
                     BbmodelParser.ParseResult result = BbmodelParser.parse(bbmodelPath, category);
                     if (result != null && (!result.cubes.isEmpty() || !result.polygons.isEmpty())) {
                        String label = folderName.equals("MouseEars") ? "Mouse Ears" : folderName;
                        CosmeticItem item = new CosmeticItem(folderName, label, category, result.cubes, result.polygons, result.texture, result.parentBone);

                        for (ModelAnimation anim : result.animations) {
                           item.addAnimation(anim);
                        }

                        for (ModelBone bone : result.bones.values()) {
                           item.addBone(bone);
                        }

                        CosmeticAnimationEngine.ensureDefaultAnimations(item);
                        this.items.get(category).add(item);
                        totalLoaded++;
                     }
                  } catch (Exception var45) {
                     System.err.println("[Diadlo client] Warning: Failed to parse bbmodel: " + bbmodelPath);
                     var45.printStackTrace();
                  }
               }
            } catch (Exception var47) {
               System.err.println("[Diadlo client] Warning: Failed to list directory: " + subDir);
            }
         }
      } else {
         System.err.println("[Diadlo client] Warning: Cosmetic assets directory does not exist: " + assetsDir);
      }

      Path megaPackDir = Paths.get("C:\\Users\\toppc\\OneDrive\\Desktop\\diadlo\\Mystic's_DynamicDragonborns_MegaPack");
      if (Files.exists(megaPackDir) && Files.isDirectory(megaPackDir)) {
         try {
            Map<String, String> allowedDragons = new LinkedHashMap<>();
            allowedDragons.put("AmericanDragon_JakeLong", "American Dragon");
            allowedDragons.put("Charizard_Y_Shiny", "Shiny Charizard Y");
            allowedDragons.put("Charizard_Shiny", "Shiny Charizard");
            allowedDragons.put("EnderDragon", "Ender Dragon");
            allowedDragons.put("Lightfury", "LightFury");
            List<Path> dragonFolders = new ArrayList<>();

            try (Stream<Path> walk = Files.walk(megaPackDir)) {
               walk.filter(x$0 -> Files.isDirectory(x$0)).filter(dir -> allowedDragons.containsKey(dir.getFileName().toString())).forEach(dragonFolders::add);
            }

            dragonFolders.sort(Comparator.comparingInt(dir -> {
               int idx = 0;

               for (String key : allowedDragons.keySet()) {
                  if (dir.getFileName().toString().equals(key)) {
                     return idx;
                  }

                  idx++;
               }

               return 999;
            }));

            for (Path dir : dragonFolders) {
               String folderNamex = dir.getFileName().toString();
               if (allowedDragons.containsKey(folderNamex)) {
                  Path bbmodel = dir.resolve("model.bbmodel");
                  if (!Files.exists(bbmodel)) {
                     try (Stream<Path> l = Files.list(dir)) {
                        bbmodel = l.filter(p -> p.toString().endsWith(".bbmodel")).findFirst().orElse(null);
                     } catch (Exception var41) {
                     }
                  }

                  if (bbmodel != null) {
                     String displayName = allowedDragons.get(folderNamex);

                     try {
                        BbmodelParser.ParseResult result = BbmodelParser.parse(bbmodel, CosmeticCategory.WINGS);
                        if (result != null && (!result.cubes.isEmpty() || !result.polygons.isEmpty())) {
                           String id = "dragon_" + folderNamex;
                           CosmeticItem item = new CosmeticItem(
                              id, displayName, CosmeticCategory.WINGS, result.cubes, result.polygons, result.texture, result.parentBone
                           );

                           for (ModelAnimation anim : result.animations) {
                              item.addAnimation(anim);
                           }

                           for (ModelBone bone : result.bones.values()) {
                              item.addBone(bone);
                           }

                           float strength = 15.0F;
                           float speed = 0.3F;
                           float rotOffset = 10.0F;
                           float curve = 0.4F;
                           float groundRot = 40.0F;
                           boolean invert = false;
                           Path scriptPath = dir.resolve("script.lua");
                           if (Files.exists(scriptPath)) {
                              try {
                                 List<String> lines = Files.readAllLines(scriptPath);

                                 for (int i = 0; i < Math.min(25, lines.size()); i++) {
                                    String line = lines.get(i).trim();
                                    if (line.startsWith("local strength =")) {
                                       strength = Float.parseFloat(line.split("=")[1].split("--")[0].trim());
                                    }

                                    if (line.startsWith("local speed =")) {
                                       speed = Float.parseFloat(line.split("=")[1].split("--")[0].trim());
                                    }

                                    if (line.startsWith("local rotation_offset =")) {
                                       rotOffset = Float.parseFloat(line.split("=")[1].split("--")[0].trim());
                                    }

                                    if (line.startsWith("local curve =")) {
                                       curve = Float.parseFloat(line.split("=")[1].split("--")[0].trim());
                                    }

                                    if (line.startsWith("local ground_rot =")) {
                                       groundRot = Float.parseFloat(line.split("=")[1].split("--")[0].trim());
                                    }

                                    if (line.startsWith("local invertRotation =")) {
                                       invert = Boolean.parseBoolean(line.split("=")[1].split("--")[0].trim());
                                    }
                                 }
                              } catch (Exception var42) {
                              }
                           }

                           if (CosmeticAnimationEngine.isDragonModel(item)) {
                              CosmeticAnimationEngine.generateDragonWingAnimations(item, strength, speed, rotOffset, curve, groundRot, invert);
                           } else {
                              CosmeticAnimationEngine.ensureDefaultAnimations(item);
                           }

                           this.items.get(CosmeticCategory.WINGS).add(item);
                           totalLoaded++;
                        }
                     } catch (Exception var43) {
                        System.err.println("[Diadlo client] Warning: Failed to parse dragon bbmodel: " + bbmodel);
                     }
                  }
               }
            }
         } catch (Exception var44) {
            System.err.println("[Diadlo client] Warning: Failed to load MegaPack dragons: " + var44.getMessage());
         }
      }

      List<String> pulseJsons = new ArrayList<>();
      List<Integer> pulseIndices = new ArrayList<>();
      Path pulseModelsDir = Paths.get("src/main/resources/assets/diadlo/cosmetics/models");
      if (Files.exists(pulseModelsDir)) {
         try {
            List<Path> jsonFiles = new ArrayList<>();

            try (Stream<Path> streamx = Files.list(pulseModelsDir)) {
               streamx.filter(p -> p.toString().endsWith(".json")).forEach(jsonFiles::add);
            }

            jsonFiles.sort(Comparator.comparingInt(p -> {
               String name = p.getFileName().toString().replace("cosmetic_", "").replace(".json", "");

               try {
                  return Integer.parseInt(name);
               } catch (Exception var3) {
                  return 999;
               }
            }));

            for (Path jf : jsonFiles) {
               try {
                  String content = Files.readString(jf, StandardCharsets.UTF_8);
                  String defId = jf.getFileName().toString().replace(".json", "");
                  int resIndex = -1;

                  try {
                     resIndex = Integer.parseInt(defId.replace("cosmetic_", ""));
                  } catch (Exception var30) {
                  }

                  pulseJsons.add(content);
                  pulseIndices.add(resIndex);
               } catch (Exception var31) {
               }
            }
         } catch (Exception var38) {
            System.err.println("[Diadlo client] Warning: Failed loading Pulse cosmetics from dir: " + var38.getMessage());
         }
      }

      if (pulseJsons.isEmpty()) {
         for (int i = 0; i <= 62; i++) {
            String resPath = "assets/diadlo/cosmetics/models/cosmetic_" + i + ".json";

            try (InputStream is = CosmeticRegistry.class.getClassLoader().getResourceAsStream(resPath)) {
               if (is != null) {
                  String content = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                  pulseJsons.add(content);
                  pulseIndices.add(i);
               }
            } catch (Exception var36) {
            }
         }
      }

      for (int i = 0; i < pulseJsons.size(); i++) {
         try {
            String content = pulseJsons.get(i);
            int resIndex = pulseIndices.get(i);
            String defId = "cosmetic_" + resIndex;
            CosmeticItem pItem = PulseCosmeticParser.parse(content, defId);
            if (pItem != null) {
               try {
                  PulseCosmeticModel pModel = PulseCosmeticLoader.getInstance().loadFromJson(content, null, resIndex);
                  if (pModel != null) {
                     pItem.setPulseModel(pModel);
                  }
               } catch (Throwable var26) {
               }

               this.items.get(pItem.getCategory()).add(pItem);
               totalLoaded++;
            }
         } catch (Exception var27) {
         }
      }

      this.loaded = true;
      System.out.println("[Diadlo client] Loaded " + totalLoaded + " cosmetic items");

      try {
         if (Cosmetics.getInstance() != null) {
            Cosmetics.getInstance().applySavedCosmetics();
         }
      } catch (Throwable var25) {
      }
   }

   public List<CosmeticItem> getByCategory(CosmeticCategory category) {
      return !this.loaded ? Collections.emptyList() : this.items.getOrDefault(category, Collections.emptyList());
   }

   public int getSelectedIndex(CosmeticCategory category) {
      return this.selected.getOrDefault(category, -1);
   }

   public void setSelectedIndex(CosmeticCategory category, int index) {
      int current = this.selected.getOrDefault(category, -1);
      if (current == index) {
         this.selected.put(category, -1);
      } else {
         this.selected.put(category, index);
      }
   }

   public void setSelected(CosmeticCategory category, int index) {
      this.selected.put(category, index);
   }

   public CosmeticItem getSelected(CosmeticCategory category) {
      int idx = this.getSelectedIndex(category);
      if (idx < 0) {
         return null;
      } else {
         List<CosmeticItem> catItems = this.getByCategory(category);
         return idx < catItems.size() ? catItems.get(idx) : null;
      }
   }

   public void resetAll() {
      for (CosmeticCategory cat : CosmeticCategory.values()) {
         this.selected.put(cat, -1);
      }
   }

   public boolean isLoaded() {
      return this.loaded;
   }

   public void loadAsync(Path assetsDir) {
      CompletableFuture.runAsync(() -> this.loadFromDirectory(assetsDir));
   }
}
