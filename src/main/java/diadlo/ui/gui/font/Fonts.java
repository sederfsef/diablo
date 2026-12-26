package diadlo.ui.gui.font;

import diadlo.utils.render.text.FontObject;
import diadlo.utils.render.text.FontRegistry;

public class Fonts {
    public static final StyledFont[] sf_medium = new StyledFont[80];
    public static final StyledFont[] sf_regular = new StyledFont[80];
    public static final StyledFont[] sf_semibold = new StyledFont[80];
    public static final StyledFont[] sf_bold = new StyledFont[80];
    public static final StyledFont[] icons = new StyledFont[80];
    public static final StyledFont[] diadlo_icons = new StyledFont[80];
    public static final StyledFont[] diadlo = new StyledFont[80];
    public static final StyledFont[] vesence = diadlo;
    public static final StyledFont[] waypoint_icons = new StyledFont[80];
    public static final StyledFont[] iconwater = new StyledFont[80];
    public static final StyledFont[] notification = new StyledFont[80];
    public static final StyledFont[] newicons = new StyledFont[80];
    public static final StyledFont[] glp = new StyledFont[80];
    public static final StyledFont[] meink = new StyledFont[80];
    public static final StyledFont[] iconsminced = new StyledFont[80];
    public static final StyledFont[] wtmico = new StyledFont[80];
    public static final StyledFont[] stal_icons = new StyledFont[80];
    public static final StyledFont[] afina_icons = new StyledFont[80];
    public static final StyledFont[] iconkey = new StyledFont[80];
    public static final StyledFont[] imeni = new StyledFont[80];

    public static void init() {
        fill(sf_medium, FontRegistry.SF_MEDIUM);
        fill(sf_bold, FontRegistry.SF_BOLD);
        fill(
                sf_regular,
                FontRegistry.DELTA_SF_REGULAR != null
                        ? FontRegistry.DELTA_SF_REGULAR
                        : FontRegistry.SF_MEDIUM);
        fill(
                sf_semibold,
                FontRegistry.SF_SEMI != null ? FontRegistry.SF_SEMI : FontRegistry.SF_MEDIUM);
        fill(icons, FontRegistry.ICONS);
        fill(
                diadlo_icons,
                FontRegistry.DIADLO_ICONS != null
                        ? FontRegistry.DIADLO_ICONS
                        : FontRegistry.ICONS);
        fill(diadlo, FontRegistry.VESENCE != null ? FontRegistry.VESENCE : FontRegistry.SF_MEDIUM);
        fill(waypoint_icons, FontRegistry.ICONS);
        fill(
                iconwater,
                FontRegistry.ICONWATER != null ? FontRegistry.ICONWATER : FontRegistry.ICONS);
        fill(
                notification,
                FontRegistry.NOTIFY != null ? FontRegistry.NOTIFY : FontRegistry.SF_MEDIUM);
        fill(newicons, FontRegistry.ICONS);
        fill(glp, FontRegistry.GLYPHTER != null ? FontRegistry.GLYPHTER : FontRegistry.ICONS);
        fill(meink, FontRegistry.MEINK != null ? FontRegistry.MEINK : FontRegistry.SF_MEDIUM);
        fill(
                iconsminced,
                FontRegistry.ICONSMINCED != null ? FontRegistry.ICONSMINCED : FontRegistry.ICONS);
        fill(wtmico, FontRegistry.ICONS);
        fill(
                stal_icons,
                FontRegistry.STAL_ICONS != null ? FontRegistry.STAL_ICONS : FontRegistry.ICONS);
        fill(afina_icons, FontRegistry.ICONS);
        fill(iconkey, FontRegistry.ICONKEY != null ? FontRegistry.ICONKEY : FontRegistry.ICONS);
        fill(imeni, FontRegistry.IMENI != null ? FontRegistry.IMENI : FontRegistry.ICONS);
    }

    private static void fill(StyledFont[] target, FontObject fontObject) {
        for (int i = 0; i < target.length; i++) {
            target[i] = new StyledFont(fontObject, Math.max(1, i));
        }
    }

    static {
        init();
    }
}
