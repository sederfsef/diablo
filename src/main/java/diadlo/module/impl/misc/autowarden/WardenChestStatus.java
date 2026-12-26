package diadlo.module.impl.misc.autowarden;

public enum WardenChestStatus {
    unknown,
    waiting,
    ready,
    looted,
    unavailable;

    public static Object $vm$5367c754562030e0(Object var0) {
        Enum var12 = Enum.valueOf(WardenChestStatus.class, (String) var0);
        return (WardenChestStatus) var12;
    }

    public static Object $vm$41ef54ad7a732cde() {
        return (WardenChestStatus[]) ((Object) values().clone());
    }

    public static Object $vm$6cb75ac14a998807() {
        WardenChestStatus[] var10 = new WardenChestStatus[5];

        WardenChestStatus unknown2 = unknown;
        var10[0] = unknown2;

        WardenChestStatus waiting2 = waiting;
        var10[1] = waiting2;

        WardenChestStatus ready2 = ready;
        var10[2] = ready2;

        WardenChestStatus looted2 = looted;
        var10[3] = looted2;

        WardenChestStatus unavailable2 = unavailable;
        var10[4] = unavailable2;
        return var10;
    }
}
