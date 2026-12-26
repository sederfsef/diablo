package diadlo.cosmetic.pulse.geckolib;

import diadlo.cosmetic.pulse.geo.GeoModel;
import diadlo.cosmetic.pulse.geo.GeoModelParser;
import diadlo.cosmetic.pulse.model.PulseCosmeticModel;

public class GeckolibModelParser {
    public GeoModel parseModel(PulseCosmeticModel cosmetic) {
        try {
            String rawJson = cosmetic.getRawModelJson();
            return rawJson == null ? null : GeoModelParser.parse(rawJson);
        } catch (Exception var3) {
            System.err.println(
                    "[Diadlo client] Error parsing model for "
                            + cosmetic.getName()
                            + ": "
                            + var3.getMessage());
            return null;
        }
    }
}
