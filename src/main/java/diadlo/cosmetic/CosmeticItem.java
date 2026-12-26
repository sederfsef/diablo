package diadlo.cosmetic;

import diadlo.cosmetic.animation.ModelAnimation;
import diadlo.cosmetic.animation.ModelBone;
import diadlo.cosmetic.pulse.model.PulseCosmeticModel;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CosmeticItem {
    private final String id;
    private final String label;
    private final CosmeticCategory category;
    private final List<CosmeticCube> cubes;
    private final List<CosmeticPolygon> polygons;
    private final BufferedImage texture;
    private final String parentBone;
    private final List<ModelAnimation> animations = new ArrayList<>();
    private final Map<String, ModelBone> bones = new HashMap<>();
    private PulseCosmeticModel pulseModel;

    public void setPulseModel(PulseCosmeticModel pulseModel) {
        this.pulseModel = pulseModel;
    }

    public PulseCosmeticModel getPulseModel() {
        return this.pulseModel;
    }

    public CosmeticItem(
            String id,
            String label,
            CosmeticCategory category,
            List<CosmeticCube> cubes,
            List<CosmeticPolygon> polygons,
            BufferedImage texture,
            String parentBone) {
        this.id = id;
        this.label = label;
        this.category = category;
        this.cubes = (List<CosmeticCube>) (cubes != null ? cubes : new ArrayList<>());
        this.polygons = (List<CosmeticPolygon>) (polygons != null ? polygons : new ArrayList<>());
        this.texture = texture;
        this.parentBone = parentBone;
    }

    public CosmeticItem(
            String id,
            String label,
            CosmeticCategory category,
            List<CosmeticCube> cubes,
            BufferedImage texture,
            String parentBone) {
        this(id, label, category, cubes, new ArrayList<>(), texture, parentBone);
    }

    public void addAnimation(ModelAnimation animation) {
        this.animations.add(animation);
    }

    public void addBone(ModelBone bone) {
        if (bone.uuid != null) {
            this.bones.put(bone.uuid, bone);
        }

        if (bone.name != null) {
            this.bones.put(bone.name, bone);
        }
    }

    public String getId() {
        return this.id;
    }

    public String getLabel() {
        return this.label;
    }

    public CosmeticCategory getCategory() {
        return this.category;
    }

    public List<CosmeticCube> getCubes() {
        return this.cubes;
    }

    public List<CosmeticPolygon> getPolygons() {
        return this.polygons;
    }

    public BufferedImage getTexture() {
        if (this.texture != null) {
            return this.texture;
        } else {
            return this.pulseModel != null ? this.pulseModel.getBufferedTexture() : null;
        }
    }

    public String getParentBone() {
        return this.parentBone;
    }

    public List<ModelAnimation> getAnimations() {
        return this.animations;
    }

    public Map<String, ModelBone> getBones() {
        return this.bones;
    }

    public ModelBone getBone(String key) {
        return this.bones.get(key);
    }

    public ModelAnimation getAnimation(String... names) {
        for (String name : names) {
            String lowerName = name.toLowerCase();

            for (ModelAnimation a : this.animations) {
                String an = a.getName().toLowerCase();
                if (an.equals(lowerName)
                        || an.endsWith("." + lowerName)
                        || an.contains(lowerName)) {
                    return a;
                }
            }
        }

        return null;
    }

    public boolean hasAnimations() {
        return !this.animations.isEmpty();
    }
}
