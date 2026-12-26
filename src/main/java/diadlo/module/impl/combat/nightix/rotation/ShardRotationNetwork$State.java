package diadlo.module.impl.combat.nightix.rotation;

import java.util.Arrays;
import java.util.Objects;

final class ShardRotationNetwork$State {
    final float[] hidden;
    private final float[] projection;
    private final float[] inputGates;
    private final float[] hiddenGates;
    private final float[] nextHidden;
    final float[] output;
    // $VF: synthetic field
    final ShardRotationNetwork this$0;

    ShardRotationNetwork$State(ShardRotationNetwork var1) {
        super();
        Objects.requireNonNull(var1);
        this.this$0 = var1;

        int var13 = this.this$0.hiddenSize;

        this.hidden = (new float[var13]);

        int var17 = this.this$0.projectionSize;

        this.projection = (new float[var17]);

        int var22 = this.this$0.hiddenSize;
        int var23 = 3 * var22;

        this.inputGates = (new float[var23]);

        int var28 = this.this$0.hiddenSize;
        int var29 = 3 * var28;

        this.hiddenGates = (new float[var29]);

        int var33 = this.this$0.hiddenSize;

        this.nextHidden = (new float[var33]);

        int outputsResult = ShardRotationNetwork.outputsBody(this.this$0);

        this.output = (new float[outputsResult]);
    }

    void clear() {
        clearBody(this);
    }

    public static void clearBody(Object instance) {
        Arrays.fill(((ShardRotationNetwork$State) instance).hidden, 0.0F);
    }

    public static float[] $vm$access$78(ShardRotationNetwork$State var0) {
        return var0.projection;
    }

    public static float[] $vm$access$79(ShardRotationNetwork$State var0) {
        return var0.inputGates;
    }

    public static float[] $vm$access$80(ShardRotationNetwork$State var0) {
        return var0.hiddenGates;
    }

    public static float[] $vm$access$81(ShardRotationNetwork$State var0) {
        return var0.nextHidden;
    }
}
