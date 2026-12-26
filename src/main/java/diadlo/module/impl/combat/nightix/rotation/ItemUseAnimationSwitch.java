package diadlo.module.impl.combat.nightix.rotation;
import net.minecraft.item.consume.UseAction;

import java.lang.reflect.Array;
// $VF: synthetic class
class ItemUseAnimationSwitch {
    // $VF: synthetic field
    static final int[] CASE_BY_USE_ANIMATION;

    static {
        try {
            int length = Array.getLength(UseAction.values());
            int[] caseByUseAnimation = new int[length];
            CASE_BY_USE_ANIMATION = caseByUseAnimation;

            try {
                int[] caseByUseAnimation2 = CASE_BY_USE_ANIMATION;

                int var14 = UseAction.BOW.ordinal();

                caseByUseAnimation2[var14] = 1;
            } catch (NoSuchFieldError failure) {
            }

            try {
                int[] caseByUseAnimation3 = CASE_BY_USE_ANIMATION;

                int var19 = UseAction.CROSSBOW.ordinal();

                caseByUseAnimation3[var19] = 2;
            } catch (NoSuchFieldError failure2) {
            }

            try {
                int[] caseByUseAnimation4 = CASE_BY_USE_ANIMATION;

                int var24 = UseAction.TRIDENT.ordinal();

                caseByUseAnimation4[var24] = 3;
            } catch (NoSuchFieldError failure3) {
            }

            try {
                int[] caseByUseAnimation5 = CASE_BY_USE_ANIMATION;

                int var29 = UseAction.SPEAR.ordinal();

                caseByUseAnimation5[var29] = 4;
            } catch (NoSuchFieldError failure4) {
            }

            try {
                int[] caseByUseAnimation6 = CASE_BY_USE_ANIMATION;

                int var34 = UseAction.SPYGLASS.ordinal();

                caseByUseAnimation6[var34] = 5;
            } catch (NoSuchFieldError failure5) {
            }

            try {
                int[] caseByUseAnimation7 = CASE_BY_USE_ANIMATION;

                int var39 = UseAction.BRUSH.ordinal();

                caseByUseAnimation7[var39] = 6;
            } catch (NoSuchFieldError failure6) {
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }
}
