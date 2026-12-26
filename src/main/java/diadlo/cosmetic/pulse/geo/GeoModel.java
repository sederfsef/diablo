package diadlo.cosmetic.pulse.geo;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GeoModel {
    public List<GeoBone> topLevelBones = new ArrayList<>();
    public int textureWidth = 64;
    public int textureHeight = 64;

    public Optional<GeoBone> getBone(String name) {
        for (GeoBone b : this.topLevelBones) {
            GeoBone found = this.getBoneRecursively(name, b);
            if (found != null) {
                return Optional.of(found);
            }
        }

        return Optional.empty();
    }

    private GeoBone getBoneRecursively(String name, GeoBone bone) {
        if (bone.name.equals(name)) {
            return bone;
        } else {
            for (GeoBone child : bone.childBones) {
                GeoBone found = this.getBoneRecursively(name, child);
                if (found != null) {
                    return found;
                }
            }

            return null;
        }
    }
}
