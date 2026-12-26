package diadlo.module.impl.misc.autowarden;

import java.util.List;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;
import diadlo.module.impl.combat.nightix.recovery.RecordMethods;

public record WardenRouteConfig(
        List<Integer> anarchies,
        int anarchy,
        int supply_anarchy,
        int storage_anarchy,
        String storage_clan_home,
        String warden_home,
        String supply_container,
        String loot_container) {
    public WardenRouteConfig(
            List<Integer> anarchies,
            int anarchy,
            int supply_anarchy,
            int storage_anarchy,
            String storage_clan_home,
            String warden_home,
            String supply_container,
            String loot_container) {
        this.anarchies = anarchies;
        this.anarchy = anarchy;
        this.supply_anarchy = supply_anarchy;
        this.storage_anarchy = storage_anarchy;
        this.storage_clan_home = storage_clan_home;
        this.warden_home = warden_home;
        this.supply_container = supply_container;
        this.loot_container = loot_container;
    }

    public WardenRouteConfig with_anarchy(int var1) {
        return (WardenRouteConfig) with_anarchyBody(this, var1);
    }

    @Override
    public final String toString() {
        return (String) toStringBody(this);
    }

    @Override
    public final int hashCode() {
        return hashCodeBody(this);
    }

    @Override
    public final boolean equals(Object var1) {
        return equalsBody(this, var1);
    }

    public List<Integer> anarchies() {
        return (List<Integer>) anarchiesBody(this);
    }

    public int anarchy() {
        return anarchyBody(this);
    }

    public int supply_anarchy() {
        return supply_anarchyBody(this);
    }

    public int storage_anarchy() {
        return storage_anarchyBody(this);
    }

    public String storage_clan_home() {
        return (String) storage_clan_homeBody(this);
    }

    public String warden_home() {
        return (String) warden_homeBody(this);
    }

    public String supply_container() {
        return (String) supply_containerBody(this);
    }

    public String loot_container() {
        return (String) loot_containerBody(this);
    }

    // $VF: synthetic method
    private static String 駍停涍(WardenRouteConfig var0) {
        return RecordMethods.toString(
                var0,
                WardenRouteConfig.class,
                "anarchies;anarchy;supply_anarchy;storage_anarchy;storage_clan_home;warden_home;supply_container;loot_container",
                "1:anarchies\n1:anarchy\n1:supply_anarchy\n1:storage_anarchy\n1:storage_clan_home\n1:warden_home\n1:supply_container\n1:loot_container");
    }

    // $VF: synthetic method
    private static int 恦详滫(WardenRouteConfig var0) {
        return RecordMethods.hashCode(
                var0,
                WardenRouteConfig.class,
                "anarchies;anarchy;supply_anarchy;storage_anarchy;storage_clan_home;warden_home;supply_container;loot_container",
                "1:anarchies\n1:anarchy\n1:supply_anarchy\n1:storage_anarchy\n1:storage_clan_home\n1:warden_home\n1:supply_container\n1:loot_container");
    }

    // $VF: synthetic method
    private static boolean 喟倪稠(WardenRouteConfig var0, Object var1) {
        return RecordMethods.equals(
                var0,
                var1,
                WardenRouteConfig.class,
                "anarchies;anarchy;supply_anarchy;storage_anarchy;storage_clan_home;warden_home;supply_container;loot_container",
                "1:anarchies\n1:anarchy\n1:supply_anarchy\n1:storage_anarchy\n1:storage_clan_home\n1:warden_home\n1:supply_container\n1:loot_container");
    }

    public static Object anarchiesBody(Object instance) {
        return ((WardenRouteConfig) instance).anarchies;
    }

    public static int anarchyBody(Object instance) {
        return ((WardenRouteConfig) instance).anarchy;
    }

    public static boolean equalsBody(Object instance, Object var1) {
        return 喟倪稠((WardenRouteConfig) instance, var1);
    }

    public static int hashCodeBody(Object instance) {
        return 恦详滫((WardenRouteConfig) instance);
    }

    public static Object loot_containerBody(Object instance) {
        return ((WardenRouteConfig) instance).loot_container;
    }

    public static int storage_anarchyBody(Object instance) {
        return ((WardenRouteConfig) instance).storage_anarchy;
    }

    public static Object storage_clan_homeBody(Object instance) {
        return ((WardenRouteConfig) instance).storage_clan_home;
    }

    public static int supply_anarchyBody(Object instance) {
        return ((WardenRouteConfig) instance).supply_anarchy;
    }

    public static Object supply_containerBody(Object instance) {
        return ((WardenRouteConfig) instance).supply_container;
    }

    public static Object toStringBody(Object instance) {
        return 駍停涍((WardenRouteConfig) instance);
    }

    public static Object warden_homeBody(Object instance) {
        return ((WardenRouteConfig) instance).warden_home;
    }

    public static Object with_anarchyBody(Object instance, int var1) {
        int anarchy = ((WardenRouteConfig) instance).anarchy;
        if (var1 == anarchy) {
            return instance;
        } else {
            ClassInitialization.ensureInitialized(WardenRouteConfig.class);
            List anarchies = ((WardenRouteConfig) instance).anarchies;
            String storage_clan_home = ((WardenRouteConfig) instance).storage_clan_home;
            String warden_home = ((WardenRouteConfig) instance).warden_home;
            String supply_container = ((WardenRouteConfig) instance).supply_container;
            String loot_container = ((WardenRouteConfig) instance).loot_container;
            return new WardenRouteConfig(
                    anarchies,
                    var1,
                    var1,
                    var1,
                    storage_clan_home,
                    warden_home,
                    supply_container,
                    loot_container);
        }
    }
}
