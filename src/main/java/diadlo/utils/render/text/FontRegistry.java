package diadlo.utils.render.text;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.renderengine.providers.GlBackend;
import diadlo.renderengine.render.Renderer2D;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Environment(EnvType.CLIENT)
public final class FontRegistry {
    private static final Map<String, MsdfFont> REGISTERED_FONTS = new HashMap<>();
    private static final Map<String, FontObject> FONT_OBJECTS = new HashMap<>();
    private static GlBackend backend;
    private static boolean backendConfigured = false;
    private static boolean rendererFontsInitialized = false;
    public static FontObject SF_MEDIUM = new FontObject("SF_MEDIUM");
    public static FontObject SF_SEMI = new FontObject("SF_SEMI");
    public static FontObject SF_BOLD = new FontObject("SF_BOLD");
    public static FontObject SU_MEDIUM = new FontObject("SU");
    public static FontObject MONTSERRAT = new FontObject("MONTSERRAT");
    public static FontObject ICONS = new FontObject("icons");
    public static FontObject VESENCE = new FontObject("diadlo");
    public static FontObject MON = new FontObject("mon");
    public static FontObject NUC = new FontObject("nuc");
    public static FontObject LOGO = new FontObject("logo");
    public static FontObject DELUXE = new FontObject("deluxe");
    public static FontObject ICON = new FontObject("icon");
    public static FontObject RELAKE = new FontObject("relake");
    public static FontObject TEST = new FontObject("test");
    public static FontObject NOTIFY = new FontObject("notify");
    public static FontObject ICONWATER = new FontObject("iconwater");
    public static FontObject MEINK = new FontObject("meink");
    public static FontObject DELTA_ICONS = new FontObject("delta_icons");
    public static FontObject DELTA_SF_REGULAR = new FontObject("delta_sf_regular");
    public static FontObject DELTA_ONEST_REGULAR = new FontObject("delta_onest_regular");
    public static FontObject DELTA_SF_MEDIUM = new FontObject("delta_sf_medium");
    public static FontObject DELTA_GT_REGULAR = new FontObject("delta_gt_regular");
    public static FontObject ACO = new FontObject("aco");
    public static FontObject GLYPHTER = new FontObject("glyphter");
    public static FontObject ICONSMINCED = new FontObject("iconsminced");
    public static FontObject DIADLO_ICONS = new FontObject("diadlo_icons");
    public static FontObject STAL_ICONS = new FontObject("stal_icons");
    public static FontObject ICONKEY = new FontObject("iconkey");
    public static FontObject GLP = new FontObject("glp");
    public static FontObject IMENI = new FontObject("imeni");
    public static FontObject MACE = new FontObject("mace");
    public static FontObject AUTOBUY = new FontObject("autbuy");
    public static FontObject ABUY = new FontObject("abuy");

    private FontRegistry() {}

    public static synchronized void initialize(GlBackend glBackend, Renderer2D renderer) {
        configureBackend(glBackend);
        Objects.requireNonNull(renderer, "renderer");
        if (!rendererFontsInitialized) {
            renderer.registerTextRenderer(SF_MEDIUM, createTextRenderer(SF_MEDIUM));
            renderer.registerTextRenderer(SF_SEMI, createTextRenderer(SF_SEMI));
            renderer.registerTextRenderer(SF_BOLD, createTextRenderer(SF_BOLD));
            renderer.registerTextRenderer(SU_MEDIUM, createTextRenderer(SU_MEDIUM));
            renderer.registerTextRenderer(MONTSERRAT, createTextRenderer(MONTSERRAT));
            renderer.registerTextRenderer(ICONS, createTextRenderer(ICONS));
            renderer.registerTextRenderer(NOTIFY, createTextRenderer(NOTIFY));
            renderer.registerTextRenderer(TEST, createTextRenderer(TEST));
            renderer.registerTextRenderer(VESENCE, createTextRenderer(VESENCE));
            renderer.registerTextRenderer(LOGO, createTextRenderer(LOGO));
            renderer.registerTextRenderer(ICONWATER, createTextRenderer(ICONWATER));
            renderer.registerTextRenderer(MEINK, createTextRenderer(MEINK));
            renderer.registerTextRenderer(MON, createTextRenderer(MON));
            renderer.registerTextRenderer(NUC, createTextRenderer(NUC));
            renderer.registerTextRenderer(DELUXE, createTextRenderer(DELUXE));
            renderer.registerTextRenderer(RELAKE, createTextRenderer(RELAKE));
            renderer.registerTextRenderer(ICON, createTextRenderer(ICON));
            renderer.registerTextRenderer(DELTA_ICONS, createTextRenderer(DELTA_ICONS));
            renderer.registerTextRenderer(DELTA_SF_REGULAR, createTextRenderer(DELTA_SF_REGULAR));
            renderer.registerTextRenderer(
                    DELTA_ONEST_REGULAR, createTextRenderer(DELTA_ONEST_REGULAR));
            renderer.registerTextRenderer(DELTA_SF_MEDIUM, createTextRenderer(DELTA_SF_MEDIUM));
            renderer.registerTextRenderer(DELTA_GT_REGULAR, createTextRenderer(DELTA_GT_REGULAR));
            renderer.registerTextRenderer(ACO, createTextRenderer(ACO));
            renderer.registerTextRenderer(GLYPHTER, createTextRenderer(GLYPHTER));
            renderer.registerTextRenderer(ICONSMINCED, createTextRenderer(ICONSMINCED));
            renderer.registerTextRenderer(DIADLO_ICONS, createTextRenderer(DIADLO_ICONS));
            renderer.registerTextRenderer(STAL_ICONS, createTextRenderer(STAL_ICONS));
            renderer.registerTextRenderer(ICONKEY, createTextRenderer(ICONKEY));
            renderer.registerTextRenderer(GLP, createTextRenderer(GLP));
            renderer.registerTextRenderer(IMENI, createTextRenderer(IMENI));
            renderer.registerTextRenderer(MACE, createTextRenderer(MACE));
            renderer.registerTextRenderer(AUTOBUY, createTextRenderer(AUTOBUY));
            renderer.registerTextRenderer(ABUY, createTextRenderer(ABUY));
            rendererFontsInitialized = true;
        }
    }

    public static synchronized FontObject register(
            String id, String jsonResourcePath, String textureResourcePath) {
        ensureBackendConfigured();
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(jsonResourcePath, "jsonResourcePath");
        Objects.requireNonNull(textureResourcePath, "textureResourcePath");
        if (REGISTERED_FONTS.containsKey(id)) {
            throw new IllegalStateException("Font already registered: " + id);
        } else {
            MsdfFont font = MsdfFont.load(backend, jsonResourcePath, textureResourcePath);
            REGISTERED_FONTS.put(id, font);
            FontObject fontObject = new FontObject(id);
            FONT_OBJECTS.put(id, fontObject);
            return fontObject;
        }
    }

    public static synchronized TextRenderer createTextRenderer(FontObject fontObject) {
        ensureBackendConfigured();
        MsdfFont msdfFont = resolve(fontObject);
        return new TextRenderer(backend, msdfFont);
    }

    public static synchronized float centeredBaselineOffset(
            FontObject fontObject, int codepoint, float size) {
        ensureBackendConfigured();
        if (fontObject != null && !(size <= 0.0F)) {
            MsdfFont font = resolve(fontObject);
            MsdfFont.Glyph glyph = font.glyph(codepoint);
            if (glyph != null && glyph.renderable) {
                float emSize = Math.max(1.0E-6F, font.emSize());
                float scale = size / emSize;
                return (glyph.planeTop + glyph.planeBottom) * 0.5F * scale;
            } else {
                return 0.0F;
            }
        } else {
            return 0.0F;
        }
    }

    public static synchronized FontObject get(String id) {
        ensureBackendConfigured();
        FontObject fontObject = FONT_OBJECTS.get(id);
        if (fontObject == null) {
            throw new IllegalArgumentException("Font not registered: " + id);
        } else {
            return fontObject;
        }
    }

    static synchronized MsdfFont resolve(FontObject fontObject) {
        ensureBackendConfigured();
        MsdfFont font = REGISTERED_FONTS.get(fontObject.id);
        if (font == null) {
            throw new IllegalStateException("Font not registered: " + fontObject.id);
        } else {
            return font;
        }
    }

    public static synchronized boolean hasGlyph(FontObject fontObject, int codepoint) {
        if (fontObject == null) {
            return false;
        } else {
            try {
                MsdfFont font = REGISTERED_FONTS.get(fontObject.id);
                return font != null && font.glyph(codepoint) != null;
            } catch (Throwable var3) {
                return false;
            }
        }
    }

    private static void configureBackend(GlBackend glBackend) {
        Objects.requireNonNull(glBackend, "backend");
        if (backendConfigured) {
            if (backend != glBackend) {
                throw new IllegalStateException(
                        "FontRegistry already initialized with a different backend instance");
            }
        } else {
            backend = glBackend;
            backendConfigured = true;
            registerBuiltinFonts();
        }
    }

    private static void registerBuiltinFonts() {
        String[][] specs =
                new String[][] {
                    {
                        "SF_MEDIUM",
                        "assets/diadlo/fonts/interm.json",
                        "assets/diadlo/fonts/interm.png"
                    },
                    {
                        "SF_SEMI",
                        "assets/diadlo/fonts/semibold.json",
                        "assets/diadlo/fonts/semibold.png"
                    },
                    {"SF_BOLD", "assets/diadlo/fonts/bold.json", "assets/diadlo/fonts/bold.png"},
                    {
                        "SU",
                        "assets/diadlo/fonts/suisseintl_medium.json",
                        "assets/diadlo/fonts/suisseintl_medium.png"
                    },
                    {
                        "MONTSERRAT",
                        "assets/diadlo/fonts/montserrat_semibold.json",
                        "assets/diadlo/fonts/montserrat_semibold.png"
                    },
                    {"icons", "assets/diadlo/fonts/icons.json", "assets/diadlo/fonts/icons.png"},
                    {
                        "notify",
                        "assets/diadlo/fonts/notify.json",
                        "assets/diadlo/fonts/notify.png"
                    },
                    {
                        "test",
                        "assets/diadlo/fonts/productsans_medium.json",
                        "assets/diadlo/fonts/productsans_medium.png"
                    },
                    {
                        "diadlo",
                        "assets/diadlo/fonts/diadlo.json",
                        "assets/diadlo/fonts/diadlo.png"
                    },
                    {"logo", "assets/diadlo/fonts/logo.json", "assets/diadlo/fonts/logo.png"},
                    {
                        "iconwater",
                        "assets/diadlo/fonts/iconwater.json",
                        "assets/diadlo/fonts/iconwater.png"
                    },
                    {"meink", "assets/diadlo/fonts/meink.json", "assets/diadlo/fonts/meink.png"},
                    {
                        "mon",
                        "assets/diadlo/fonts/mon_icons.json",
                        "assets/diadlo/fonts/mon_icons.png"
                    },
                    {
                        "nuc",
                        "assets/diadlo/fonts/nuc_icons.json",
                        "assets/diadlo/fonts/nuc_icons.png"
                    },
                    {"deluxe", "assets/diadlo/fonts/test.json", "assets/diadlo/fonts/test.png"},
                    {"icon", "assets/diadlo/fonts/icon_2.json", "assets/diadlo/fonts/icon_2.png"},
                    {
                        "relake",
                        "assets/diadlo/fonts/relake.json",
                        "assets/diadlo/fonts/relake.png"
                    },
                    {
                        "delta_icons",
                        "assets/diadlo/fonts/delta_icons.json",
                        "assets/diadlo/fonts/delta_icons.png"
                    },
                    {
                        "delta_sf_regular",
                        "assets/diadlo/fonts/regular.json",
                        "assets/diadlo/fonts/regular.png"
                    },
                    {
                        "delta_onest_regular",
                        "assets/diadlo/fonts/onest_regular.json",
                        "assets/diadlo/fonts/onest_regular.png"
                    },
                    {
                        "delta_sf_medium",
                        "assets/diadlo/fonts/medium.json",
                        "assets/diadlo/fonts/medium.png"
                    },
                    {
                        "delta_gt_regular",
                        "assets/diadlo/fonts/gt_regular.json",
                        "assets/diadlo/fonts/gt_regular.png"
                    },
                    {"aco", "assets/diadlo/fonts/aco.json", "assets/diadlo/fonts/aco.png"},
                    {
                        "glyphter",
                        "assets/diadlo/fonts/glyphter.json",
                        "assets/diadlo/fonts/glyphter.png"
                    },
                    {
                        "iconsminced",
                        "assets/diadlo/fonts/iconsminced.json",
                        "assets/diadlo/fonts/iconsminced.png"
                    },
                    {
                        "diadlo_icons",
                        "assets/diadlo/fonts/diadlo_icons.json",
                        "assets/diadlo/fonts/diadlo_icons.png"
                    },
                    {
                        "stal_icons",
                        "assets/diadlo/fonts/stal_icons.json",
                        "assets/diadlo/fonts/stal_icons.png"
                    },
                    {
                        "iconkey",
                        "assets/diadlo/fonts/iconkey.json",
                        "assets/diadlo/fonts/iconkey.png"
                    },
                    {"glp", "assets/diadlo/fonts/glp.json", "assets/diadlo/fonts/glp.png"},
                    {"imeni", "assets/diadlo/fonts/imeni.json", "assets/diadlo/fonts/imeni.png"},
                    {"mace", "assets/diadlo/fonts/mace.json", "assets/diadlo/fonts/mace.png"},
                    {
                        "autbuy",
                        "assets/diadlo/fonts/autbuy.json",
                        "assets/diadlo/fonts/autbuy.png"
                    },
                    {"abuy", "assets/diadlo/fonts/abuy.json", "assets/diadlo/fonts/abuy.png"}
                };
        Map<String, MsdfFont.Decoded> decoded = new ConcurrentHashMap<>();
        Arrays.stream(specs)
                .parallel()
                .forEach(s -> decoded.put(s[0], MsdfFont.decode(s[1], s[2])));
        SF_MEDIUM = registerDecoded("SF_MEDIUM", decoded.get("SF_MEDIUM"));
        SF_SEMI = registerDecoded("SF_SEMI", decoded.get("SF_SEMI"));
        SF_BOLD = registerDecoded("SF_BOLD", decoded.get("SF_BOLD"));
        SU_MEDIUM = registerDecoded("SU", decoded.get("SU"));
        MONTSERRAT = registerDecoded("MONTSERRAT", decoded.get("MONTSERRAT"));
        ICONS = registerDecoded("icons", decoded.get("icons"));
        NOTIFY = registerDecoded("notify", decoded.get("notify"));
        TEST = registerDecoded("test", decoded.get("test"));
        VESENCE = registerDecoded("diadlo", decoded.get("diadlo"));
        LOGO = registerDecoded("logo", decoded.get("logo"));
        ICONWATER = registerDecoded("iconwater", decoded.get("iconwater"));
        MEINK = registerDecoded("meink", decoded.get("meink"));
        MON = registerDecoded("mon", decoded.get("mon"));
        NUC = registerDecoded("nuc", decoded.get("nuc"));
        DELUXE = registerDecoded("deluxe", decoded.get("deluxe"));
        ICON = registerDecoded("icon", decoded.get("icon"));
        RELAKE = registerDecoded("relake", decoded.get("relake"));
        DELTA_ICONS = registerDecoded("delta_icons", decoded.get("delta_icons"));
        DELTA_SF_REGULAR = registerDecoded("delta_sf_regular", decoded.get("delta_sf_regular"));
        DELTA_ONEST_REGULAR =
                registerDecoded("delta_onest_regular", decoded.get("delta_onest_regular"));
        DELTA_SF_MEDIUM = registerDecoded("delta_sf_medium", decoded.get("delta_sf_medium"));
        DELTA_GT_REGULAR = registerDecoded("delta_gt_regular", decoded.get("delta_gt_regular"));
        ACO = registerDecoded("aco", decoded.get("aco"));
        GLYPHTER = registerDecoded("glyphter", decoded.get("glyphter"));
        ICONSMINCED = registerDecoded("iconsminced", decoded.get("iconsminced"));
        DIADLO_ICONS = registerDecoded("diadlo_icons", decoded.get("diadlo_icons"));
        STAL_ICONS = registerDecoded("stal_icons", decoded.get("stal_icons"));
        ICONKEY = registerDecoded("iconkey", decoded.get("iconkey"));
        GLP = registerDecoded("glp", decoded.get("glp"));
        IMENI = registerDecoded("imeni", decoded.get("imeni"));
        MACE = registerDecoded("mace", decoded.get("mace"));
        AUTOBUY = registerDecoded("autbuy", decoded.get("autbuy"));
        ABUY = registerDecoded("abuy", decoded.get("abuy"));
    }

    private static FontObject registerDecoded(String id, MsdfFont.Decoded decoded) {
        if (decoded == null) {
            throw new IllegalStateException("Font decode failed / missing: " + id);
        } else {
            MsdfFont font = MsdfFont.finishUpload(backend, decoded);
            REGISTERED_FONTS.put(id, font);
            FontObject fontObject = new FontObject(id);
            FONT_OBJECTS.put(id, fontObject);
            return fontObject;
        }
    }

    public static synchronized void reset() {
        REGISTERED_FONTS.clear();
        FONT_OBJECTS.clear();
        backend = null;
        backendConfigured = false;
        rendererFontsInitialized = false;
    }

    private static void ensureBackendConfigured() {
        if (!backendConfigured || backend == null) {
            throw new IllegalStateException(
                    "FontRegistry.initialize(backend, renderer) must be called before use");
        }
    }
}
