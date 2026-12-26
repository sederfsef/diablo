package diadlo.module.impl.combat.auraComponent.neural;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.concurrent.ThreadLocalRandom;

public final class SmileMLP implements Serializable {
    private static final long serialVersionUID = 2L;
    private static final int HIDDEN_1 = 28;
    private static final int HIDDEN_2 = 18;
    private final int inputSize;
    private final int outputSize;
    private final double[][] W1;
    private final double[] b1;
    private final double[][] W2;
    private final double[] b2;
    private final double[][] W3;
    private final double[] b3;

    public SmileMLP(int inputSize, int outputSize) {
        this.inputSize = inputSize;
        this.outputSize = outputSize;
        this.W1 = new double[inputSize][28];
        this.b1 = new double[28];
        this.W2 = new double[28][18];
        this.b2 = new double[18];
        this.W3 = new double[18][outputSize];
        this.b3 = new double[outputSize];
        xavierInit(this.W1, this.b1, inputSize, 28);
        xavierInit(this.W2, this.b2, 28, 18);
        xavierInit(this.W3, this.b3, 18, outputSize);
    }

    private static void xavierInit(double[][] w, double[] b, int fanIn, int fanOut) {
        double range = Math.sqrt(6.0 / (fanIn + fanOut));
        ThreadLocalRandom rng = ThreadLocalRandom.current();

        for (int i = 0; i < w.length; i++) {
            for (int j = 0; j < w[i].length; j++) {
                w[i][j] = rng.nextDouble(-range, range);
            }
        }

        for (int i = 0; i < b.length; i++) {
            b[i] = 0.0;
        }
    }

    public float[] forward(float[] x) {
        double[] h1 = new double[28];

        for (int j = 0; j < 28; j++) {
            double sum = this.b1[j];

            for (int i = 0; i < this.inputSize; i++) {
                sum += x[i] * this.W1[i][j];
            }

            h1[j] = Math.tanh(sum);
        }

        double[] h2 = new double[18];

        for (int k = 0; k < 18; k++) {
            double sum = this.b2[k];

            for (int j = 0; j < 28; j++) {
                sum += h1[j] * this.W2[j][k];
            }

            h2[k] = Math.tanh(sum);
        }

        float[] out = new float[this.outputSize];

        for (int l = 0; l < this.outputSize; l++) {
            double sum = this.b3[l];

            for (int k = 0; k < 18; k++) {
                sum += h2[k] * this.W3[k][l];
            }

            out[l] = (float) sum;
        }

        return out;
    }

    public void trainOnBatch(float[][] X, float[][] Y, int epochs, float lr) {
        if (X != null && Y != null && X.length != 0 && X.length == Y.length) {
            double learningRate = Math.max(1.0E-5, (double) lr);
            int n = X.length;

            for (int ep = 0; ep < epochs; ep++) {
                double[][] dW1 = new double[this.inputSize][28];
                double[] db1 = new double[28];
                double[][] dW2 = new double[28][18];
                double[] db2 = new double[18];
                double[][] dW3 = new double[18][this.outputSize];
                double[] db3 = new double[this.outputSize];

                for (int s = 0; s < n; s++) {
                    float[] x = X[s];
                    float[] target = Y[s];
                    double[] z1 = new double[28];
                    double[] a1 = new double[28];

                    for (int j = 0; j < 28; j++) {
                        double sum = this.b1[j];

                        for (int i = 0; i < this.inputSize; i++) {
                            sum += x[i] * this.W1[i][j];
                        }

                        z1[j] = sum;
                        a1[j] = Math.tanh(sum);
                    }

                    double[] z2 = new double[18];
                    double[] a2 = new double[18];

                    for (int k = 0; k < 18; k++) {
                        double sum = this.b2[k];

                        for (int j = 0; j < 28; j++) {
                            sum += a1[j] * this.W2[j][k];
                        }

                        z2[k] = sum;
                        a2[k] = Math.tanh(sum);
                    }

                    double[] out = new double[this.outputSize];

                    for (int l = 0; l < this.outputSize; l++) {
                        double sum = this.b3[l];

                        for (int k = 0; k < 18; k++) {
                            sum += a2[k] * this.W3[k][l];
                        }

                        out[l] = sum;
                    }

                    double[] dOut = new double[this.outputSize];

                    for (int l = 0; l < this.outputSize; l++) {
                        dOut[l] = 2.0 * (out[l] - target[l]) / n;
                    }

                    double[] dA2 = new double[18];

                    for (int k = 0; k < 18; k++) {
                        double sum = 0.0;

                        for (int l = 0; l < this.outputSize; l++) {
                            sum += dOut[l] * this.W3[k][l];
                        }

                        dA2[k] = sum * (1.0 - a2[k] * a2[k]);
                    }

                    double[] dA1 = new double[28];

                    for (int j = 0; j < 28; j++) {
                        double sum = 0.0;

                        for (int k = 0; k < 18; k++) {
                            sum += dA2[k] * this.W2[j][k];
                        }

                        dA1[j] = sum * (1.0 - a1[j] * a1[j]);
                    }

                    for (int l = 0; l < this.outputSize; l++) {
                        for (int k = 0; k < 18; k++) {
                            dW3[k][l] = dW3[k][l] + dOut[l] * a2[k];
                        }

                        db3[l] += dOut[l];
                    }

                    for (int k = 0; k < 18; k++) {
                        for (int j = 0; j < 28; j++) {
                            dW2[j][k] = dW2[j][k] + dA2[k] * a1[j];
                        }

                        db2[k] += dA2[k];
                    }

                    for (int j = 0; j < 28; j++) {
                        for (int i = 0; i < this.inputSize; i++) {
                            dW1[i][j] = dW1[i][j] + dA1[j] * x[i];
                        }

                        db1[j] += dA1[j];
                    }
                }

                for (int i = 0; i < this.inputSize; i++) {
                    for (int j = 0; j < 28; j++) {
                        this.W1[i][j] = this.W1[i][j] - learningRate * dW1[i][j];
                    }
                }

                for (int j = 0; j < 28; j++) {
                    this.b1[j] = this.b1[j] - learningRate * db1[j];
                }

                for (int j = 0; j < 28; j++) {
                    for (int k = 0; k < 18; k++) {
                        this.W2[j][k] = this.W2[j][k] - learningRate * dW2[j][k];
                    }
                }

                for (int k = 0; k < 18; k++) {
                    this.b2[k] = this.b2[k] - learningRate * db2[k];
                }

                for (int k = 0; k < 18; k++) {
                    for (int l = 0; l < this.outputSize; l++) {
                        this.W3[k][l] = this.W3[k][l] - learningRate * dW3[k][l];
                    }
                }

                for (int l = 0; l < this.outputSize; l++) {
                    this.b3[l] = this.b3[l] - learningRate * db3[l];
                }
            }
        }
    }

    public SmileMLP deepCopy() {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();

            try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
                oos.writeObject(this);
            }

            SmileMLP var3;
            try (ObjectInputStream var10 =
                    new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
                var3 = (SmileMLP) var10.readObject();
            }

            return var3;
        } catch (Exception var9) {
            return new SmileMLP(this.inputSize, this.outputSize);
        }
    }

    public void save(File file) {
        if (file != null) {
            file.getParentFile().mkdirs();

            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
                oos.writeObject(this);
            } catch (IOException var7) {
            }
        }
    }

    public static SmileMLP load(File file) {
        if (file != null && file.exists()) {
            try {
                SmileMLP var7;
                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                    var7 = ois.readObject() instanceof SmileMLP var3 ? var3 : null;
                }

                return var7;
            } catch (ClassNotFoundException | IOException var61) {
                return null;
            }
        } else {
            return null;
        }
    }

    public int getInputSize() {
        return this.inputSize;
    }

    public int getOutputSize() {
        return this.outputSize;
    }
}
