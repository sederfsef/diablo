package diadlo.engine.neuro;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ThreadLocalRandom;

@Environment(EnvType.CLIENT)
public class NeuroNetwork {
    public static final int INPUT_SIZE = 10;
    public static final int HIDDEN_1 = 32;
    public static final int HIDDEN_2 = 16;
    public static final int OUTPUT_SIZE = 2;
    public static final double SCALE_YAW = 45.0;
    public static final double SCALE_PITCH = 30.0;
    private String name = "default";
    private int trainedEpochs = 0;
    private double lastLoss = 0.0;
    private long trainingTimestamp = 0L;
    private final double[][] w1 = new double[10][32];
    private final double[] b1 = new double[32];
    private final double[][] w2 = new double[32][16];
    private final double[] b2 = new double[16];
    private final double[][] w3 = new double[16][2];
    private final double[] b3 = new double[2];
    private final double[][] vW1 = new double[10][32];
    private final double[] vb1 = new double[32];
    private final double[][] vW2 = new double[32][16];
    private final double[] vb2 = new double[16];
    private final double[][] vW3 = new double[16][2];
    private final double[] vb3 = new double[2];

    public NeuroNetwork(String name) {
        this.name = name != null && !name.trim().isEmpty() ? name.trim() : "default";
        this.initDefaultWeights();
    }

    public void initDefaultWeights() {
        xavierInit(this.w1, this.b1, 10, 32);
        xavierInit(this.w2, this.b2, 32, 16);
        xavierInit(this.w3, this.b3, 16, 2);
        this.w1[0][0] = 0.45;
        this.w1[1][1] = 0.45;
        this.w2[0][0] = 0.5;
        this.w2[1][1] = 0.5;
        this.w3[0][0] = 0.4;
        this.w3[1][1] = 0.4;
    }

    private static void xavierInit(double[][] w, double[] b, int fanIn, int fanOut) {
        double limit = Math.sqrt(2.0 / (fanIn + fanOut));
        ThreadLocalRandom rng = ThreadLocalRandom.current();

        for (int i = 0; i < w.length; i++) {
            for (int j = 0; j < w[i].length; j++) {
                w[i][j] = rng.nextDouble(-limit, limit);
            }
        }

        for (int i = 0; i < b.length; i++) {
            b[i] = 0.0;
        }
    }

    public float[] predict(float[] input) {
        double[] in = new double[10];

        for (int i = 0; i < 10 && i < input.length; i++) {
            in[i] = Math.max(-1.0, Math.min(1.0, (double) input[i]));
        }

        double[] h1 = new double[32];

        for (int j = 0; j < 32; j++) {
            double sum = this.b1[j];

            for (int i = 0; i < 10; i++) {
                sum += in[i] * this.w1[i][j];
            }

            h1[j] = Math.tanh(sum);
        }

        double[] h2 = new double[16];

        for (int k = 0; k < 16; k++) {
            double sum = this.b2[k];

            for (int j = 0; j < 32; j++) {
                sum += h1[j] * this.w2[j][k];
            }

            h2[k] = Math.tanh(sum);
        }

        float[] out = new float[2];

        for (int l = 0; l < 2; l++) {
            double sum = this.b3[l];

            for (int k = 0; k < 16; k++) {
                sum += h2[k] * this.w3[k][l];
            }

            double scale = l == 0 ? 45.0 : 30.0;
            out[l] = (float) (Math.tanh(sum) * scale);
        }

        return out;
    }

    public double trainBatch(
            float[][] inputs, float[][] targets, double learningRate, double momentum) {
        if (inputs != null
                && targets != null
                && inputs.length != 0
                && inputs.length == targets.length) {
            int n = inputs.length;
            double totalLoss = 0.0;
            double[][] dW1 = new double[10][32];
            double[] db1 = new double[32];
            double[][] dW2 = new double[32][16];
            double[] db2 = new double[16];
            double[][] dW3 = new double[16][2];
            double[] db3 = new double[2];
            double weightDecay = 1.0E-4;

            for (int s = 0; s < n; s++) {
                double[] in = new double[10];

                for (int i = 0; i < 10 && i < inputs[s].length; i++) {
                    in[i] = Math.max(-1.0, Math.min(1.0, (double) inputs[s][i]));
                }

                double[] h1 = new double[32];

                for (int j = 0; j < 32; j++) {
                    double sum = this.b1[j];

                    for (int i = 0; i < 10; i++) {
                        sum += in[i] * this.w1[i][j];
                    }

                    h1[j] = Math.tanh(sum);
                }

                double[] h2 = new double[16];

                for (int k = 0; k < 16; k++) {
                    double sum = this.b2[k];

                    for (int j = 0; j < 32; j++) {
                        sum += h1[j] * this.w2[j][k];
                    }

                    h2[k] = Math.tanh(sum);
                }

                double[] deltaOut = new double[2];

                for (int l = 0; l < 2; l++) {
                    double sum = this.b3[l];

                    for (int k = 0; k < 16; k++) {
                        sum += h2[k] * this.w3[k][l];
                    }

                    double act = Math.tanh(sum);
                    double scale = l == 0 ? 45.0 : 30.0;
                    double targetNorm = Math.max(-1.0, Math.min(1.0, targets[s][l] / scale));
                    double diff = act - targetNorm;
                    totalLoss += diff * diff;
                    double dtanh = Math.max(0.001, 1.0 - act * act);
                    double grad = Math.max(-1.5, Math.min(1.5, diff * dtanh));
                    deltaOut[l] = grad;
                    db3[l] += grad;

                    for (int k = 0; k < 16; k++) {
                        dW3[k][l] = dW3[k][l] + grad * h2[k];
                    }
                }

                double[] delta2 = new double[16];

                for (int k = 0; k < 16; k++) {
                    double sum = 0.0;

                    for (int l = 0; l < 2; l++) {
                        sum += deltaOut[l] * this.w3[k][l];
                    }

                    double dtanh = Math.max(0.001, 1.0 - h2[k] * h2[k]);
                    double grad2 = Math.max(-1.5, Math.min(1.5, sum * dtanh));
                    delta2[k] = grad2;
                    db2[k] += grad2;

                    for (int j = 0; j < 32; j++) {
                        dW2[j][k] = dW2[j][k] + grad2 * h1[j];
                    }
                }

                for (int j = 0; j < 32; j++) {
                    double sum = 0.0;

                    for (int k = 0; k < 16; k++) {
                        sum += delta2[k] * this.w2[j][k];
                    }

                    double dtanh = Math.max(0.001, 1.0 - h1[j] * h1[j]);
                    double grad1 = Math.max(-1.5, Math.min(1.5, sum * dtanh));
                    db1[j] += grad1;

                    for (int i = 0; i < 10; i++) {
                        dW1[i][j] = dW1[i][j] + grad1 * in[i];
                    }
                }
            }

            double invN = 1.0 / n;

            for (int l = 0; l < 2; l++) {
                this.vb3[l] = momentum * this.vb3[l] - learningRate * (db3[l] * invN);
                this.b3[l] = Math.max(-2.5, Math.min(2.5, this.b3[l] + this.vb3[l]));

                for (int k = 0; k < 16; k++) {
                    this.vW3[k][l] =
                            momentum * this.vW3[k][l]
                                    - learningRate
                                            * (dW3[k][l] * invN + weightDecay * this.w3[k][l]);
                    this.w3[k][l] = Math.max(-3.0, Math.min(3.0, this.w3[k][l] + this.vW3[k][l]));
                }
            }

            for (int k = 0; k < 16; k++) {
                this.vb2[k] = momentum * this.vb2[k] - learningRate * (db2[k] * invN);
                this.b2[k] = Math.max(-2.5, Math.min(2.5, this.b2[k] + this.vb2[k]));

                for (int j = 0; j < 32; j++) {
                    this.vW2[j][k] =
                            momentum * this.vW2[j][k]
                                    - learningRate
                                            * (dW2[j][k] * invN + weightDecay * this.w2[j][k]);
                    this.w2[j][k] = Math.max(-3.0, Math.min(3.0, this.w2[j][k] + this.vW2[j][k]));
                }
            }

            for (int j = 0; j < 32; j++) {
                this.vb1[j] = momentum * this.vb1[j] - learningRate * (db1[j] * invN);
                this.b1[j] = Math.max(-2.5, Math.min(2.5, this.b1[j] + this.vb1[j]));

                for (int i = 0; i < 10; i++) {
                    this.vW1[i][j] =
                            momentum * this.vW1[i][j]
                                    - learningRate
                                            * (dW1[i][j] * invN + weightDecay * this.w1[i][j]);
                    this.w1[i][j] = Math.max(-3.0, Math.min(3.0, this.w1[i][j] + this.vW1[i][j]));
                }
            }

            return totalLoss / (n * 2);
        } else {
            return 0.0;
        }
    }

    public JsonObject toJsonObject() {
        JsonObject root = new JsonObject();
        root.addProperty("name", this.name);
        root.addProperty("version", "2.1");
        root.addProperty("architecture", "mlp_human_rot_v2");
        root.addProperty(
                "created",
                this.trainingTimestamp > 0L ? this.trainingTimestamp : System.currentTimeMillis());
        root.addProperty("epochs", this.trainedEpochs);
        root.addProperty("loss", this.lastLoss);
        JsonObject arch = new JsonObject();
        arch.addProperty("inputSize", 10);
        arch.addProperty("hidden1", 32);
        arch.addProperty("hidden2", 16);
        arch.addProperty("outputSize", 2);
        root.add("architecture_meta", arch);
        root.add("w1", matrixToJson(this.w1));
        root.add("b1", vectorToJson(this.b1));
        root.add("w2", matrixToJson(this.w2));
        root.add("b2", vectorToJson(this.b2));
        root.add("w3", matrixToJson(this.w3));
        root.add("b3", vectorToJson(this.b3));
        return root;
    }

    public boolean fromJsonObject(JsonObject root) {
        try {
            if (root.has("name")) {
                this.name = root.get("name").getAsString();
            }

            if (root.has("epochs")) {
                this.trainedEpochs = root.get("epochs").getAsInt();
            }

            if (root.has("loss")) {
                this.lastLoss = root.get("loss").getAsDouble();
            }

            if (root.has("created")) {
                this.trainingTimestamp = root.get("created").getAsLong();
            }

            if (root.has("w1")
                    && root.has("b1")
                    && root.has("w2")
                    && root.has("b2")
                    && root.has("w3")
                    && root.has("b3")) {
                jsonToMatrix(root.getAsJsonArray("w1"), this.w1);
                jsonToVector(root.getAsJsonArray("b1"), this.b1);
                jsonToMatrix(root.getAsJsonArray("w2"), this.w2);
                jsonToVector(root.getAsJsonArray("b2"), this.b2);
                jsonToMatrix(root.getAsJsonArray("w3"), this.w3);
                jsonToVector(root.getAsJsonArray("b3"), this.b3);
                return true;
            }
        } catch (Exception var3) {
        }

        return false;
    }

    public boolean saveToFile(File file) {
        if (file == null) {
            return false;
        } else {
            try {
                if (file.getParentFile() != null && !file.getParentFile().exists()) {
                    file.getParentFile().mkdirs();
                }

                Gson gson = new GsonBuilder().setPrettyPrinting().create();

                boolean var4;
                try (FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8)) {
                    gson.toJson(this.toJsonObject(), writer);
                    var4 = true;
                }

                return var4;
            } catch (Exception var8) {
                return false;
            }
        }
    }

    public static NeuroNetwork loadFromFile(File file) {
        if (file != null && file.exists() && file.isFile()) {
            try {
                NeuroNetwork var5;
                try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8)) {
                    Gson gson = new Gson();
                    JsonObject obj = (JsonObject) gson.fromJson(reader, JsonObject.class);
                    if (obj == null) {
                        return null;
                    }

                    NeuroNetwork net = new NeuroNetwork(file.getName().replace(".json", ""));
                    if (!net.fromJsonObject(obj)) {
                        return null;
                    }

                    var5 = net;
                }

                return var5;
            } catch (Exception var8) {
                return null;
            }
        } else {
            return null;
        }
    }

    private static JsonArray matrixToJson(double[][] m) {
        JsonArray arr = new JsonArray();

        for (double[] row : m) {
            JsonArray r = new JsonArray();

            for (double v : row) {
                r.add(Math.round(v * 100000.0) / 100000.0);
            }

            arr.add(r);
        }

        return arr;
    }

    private static JsonArray vectorToJson(double[] v) {
        JsonArray arr = new JsonArray();

        for (double val : v) {
            arr.add(Math.round(val * 100000.0) / 100000.0);
        }

        return arr;
    }

    private static void jsonToMatrix(JsonArray arr, double[][] m) {
        int rows = Math.min(arr.size(), m.length);

        for (int i = 0; i < rows; i++) {
            JsonArray row = arr.get(i).getAsJsonArray();
            int cols = Math.min(row.size(), m[i].length);

            for (int j = 0; j < cols; j++) {
                m[i][j] = row.get(j).getAsDouble();
            }
        }
    }

    private static void jsonToVector(JsonArray arr, double[] v) {
        int len = Math.min(arr.size(), v.length);

        for (int i = 0; i < len; i++) {
            v[i] = arr.get(i).getAsDouble();
        }
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getTrainedEpochs() {
        return this.trainedEpochs;
    }

    public void setTrainedEpochs(int trainedEpochs) {
        this.trainedEpochs = trainedEpochs;
    }

    public double getLastLoss() {
        return this.lastLoss;
    }

    public void setLastLoss(double lastLoss) {
        this.lastLoss = lastLoss;
    }

    public long getTrainingTimestamp() {
        return this.trainingTimestamp;
    }

    public void setTrainingTimestamp(long trainingTimestamp) {
        this.trainingTimestamp = trainingTimestamp;
    }
}
