package diadlo.utils.render.font;

import diadlo.utils.render.text.FontRegistry;

public class Fonts {
    public static final StyledFont[] sf_medium = new StyledFont[80];
    public static final StyledFont[] sf_regular = new StyledFont[80];
    public static final StyledFont[] sf_semibold = new StyledFont[80];
    public static final StyledFont[] sf_bold = new StyledFont[80];
    public static final StyledFont[] icons = new StyledFont[80];
    public static final StyledFont[] diadlo_icons = new StyledFont[80];
    public static final StyledFont[] diadlo = new StyledFont[80];
    public static final StyledFont[] waypoint_icons = new StyledFont[80];
    public static final StyledFont[] iconwater = new StyledFont[80];
    public static final StyledFont[] notification = new StyledFont[80];
    public static final StyledFont[] newicons = new StyledFont[80];
    public static final StyledFont[] glp = new StyledFont[80];
    public static final StyledFont[] meink = new StyledFont[80];
    public static final StyledFont[] iconsminced = new StyledFont[80];
    public static final StyledFont[] glyphter = new StyledFont[80];
    public static final StyledFont[] iconkey = new StyledFont[80];
    public static final StyledFont[] icon = new StyledFont[80];
    public static final StyledFont[] stal_icons = new StyledFont[80];
    public static final StyledFont[] imeni = new StyledFont[80];
    public static final StyledFont[] nuc = new StyledFont[80];

    static {
        for (int i = 0; i < 80; i++) {
            float s = i;
            sf_medium[i] = new StyledFont(FontRegistry.SF_MEDIUM, s);
            sf_regular[i] = new StyledFont(FontRegistry.DELTA_SF_REGULAR, s);
            sf_semibold[i] = new StyledFont(FontRegistry.SF_SEMI, s);
            sf_bold[i] = new StyledFont(FontRegistry.SF_BOLD, s);
            icons[i] = new StyledFont(FontRegistry.ICONS, s);
            diadlo[i] = new StyledFont(FontRegistry.VESENCE, s);
            waypoint_icons[i] = new StyledFont(FontRegistry.DIADLO_ICONS, s);
            iconwater[i] = new StyledFont(FontRegistry.ICONWATER, s);
            notification[i] = new StyledFont(FontRegistry.NOTIFY, s);
            newicons[i] = new StyledFont(FontRegistry.DIADLO_ICONS, s);
            diadlo_icons[i] = new StyledFont(FontRegistry.DIADLO_ICONS, s);
            glp[i] = new StyledFont(FontRegistry.GLP, s);
            meink[i] = new StyledFont(FontRegistry.MEINK, s);
            iconsminced[i] = new StyledFont(FontRegistry.ICONSMINCED, s);
            glyphter[i] = new StyledFont(FontRegistry.GLYPHTER, s);
            iconkey[i] = new StyledFont(FontRegistry.ICONKEY, s);
            icon[i] = new StyledFont(FontRegistry.ICON, s);
            stal_icons[i] = new StyledFont(FontRegistry.STAL_ICONS, s);
            imeni[i] = new StyledFont(FontRegistry.IMENI, s);
            nuc[i] = new StyledFont(FontRegistry.NUC, s);
        }
    }
}
