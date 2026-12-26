package diadlo.module.impl.combat.nightix.rotation;

import java.util.Objects;

public final class NeuroRotationModel$Work {
    final float[] normalizedInput;
    final float[] hidden1;
    final float[] hidden2;
    final float[] outputs;
    final float[] outputGradients;
    final float[] hidden2Gradients;
    final float[] hidden1Gradients;
    final double[] mixtureWeights;
    // $VF: synthetic field
    final NeuroRotationModel model;

    public NeuroRotationModel$Work(NeuroRotationModel var1) {
        super();
        Objects.requireNonNull(var1);
        this.model = var1;

        int var13 = this.model.inputSize;

        this.normalizedInput = (new float[var13]);

        int var17 = this.model.hidden1Size;

        this.hidden1 = (new float[var17]);

        int var21 = this.model.hidden2Size;

        this.hidden2 = (new float[var21]);

        this.outputs = (new float[21]);

        this.outputGradients = (new float[21]);

        int var29 = this.model.hidden2Size;

        this.hidden2Gradients = (new float[var29]);

        int var33 = this.model.hidden1Size;

        this.hidden1Gradients = (new float[var33]);

        this.mixtureWeights = (new double[4]);
    }
}
