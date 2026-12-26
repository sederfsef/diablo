package diadlo.module.impl.combat.auraComponent.neural;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

@Environment(EnvType.CLIENT)
public final class GBMPredictor {
    private static final int NUM_TREES = 40;
    private static final int MAX_DEPTH = 3;
    private static final int NUM_ACTIONS = 9;
    private static final float LEARNING_RATE = 0.1F;
    private static final int MIN_SAMPLES = 20;
    private final int[][] treeFeatureIdx = new int[40][];
    private final float[][] treeThreshold = new float[40][];
    private final int[][][] treeChildren = new int[40][][];
    private final float[][] treeValues = new float[40][];
    private int trainedTrees = 0;
    private volatile boolean trained = false;
    private volatile boolean isTraining = false;
    private final float[] basePrediction = new float[9];

    public float[] predict(float[] features) {
        float[] result = new float[9];
        System.arraycopy(this.basePrediction, 0, result, 0, 9);

        for (int t = 0; t < this.trainedTrees; t++) {
            int node = 0;

            for (int d = 0;
                    d < 3 && this.treeFeatureIdx[t] != null && node < this.treeFeatureIdx[t].length;
                    d++) {
                int featIdx = this.treeFeatureIdx[t][node];
                if (featIdx < 0 || featIdx >= features.length) {
                    break;
                }

                if (features[featIdx] <= this.treeThreshold[t][node]) {
                    node = this.treeChildren[t][node][0];
                } else {
                    node = this.treeChildren[t][node][1];
                }

                if (node < 0) {
                    break;
                }
            }

            if (t < this.treeValues.length
                    && node >= 0
                    && node * 9 + 9 <= this.treeValues[t].length) {
                int base = node * 9;

                for (int a = 0; a < 9; a++) {
                    result[a] += 0.1F * this.treeValues[t][base + a];
                }
            }
        }

        return result;
    }

    public int getBestAction(float[] features) {
        float[] pred = this.predict(features);
        int best = 0;

        for (int a = 1; a < 9; a++) {
            if (pred[a] > pred[best]) {
                best = a;
            }
        }

        return best;
    }

    public float[] getActionConfidences(float[] features) {
        float[] pred = this.predict(features);
        float min = Float.MAX_VALUE;
        float max = Float.NEGATIVE_INFINITY;

        for (float v : pred) {
            if (v < min) {
                min = v;
            }

            if (v > max) {
                max = v;
            }
        }

        float range = max - min;
        if (range < 0.001F) {
            range = 1.0F;
        }

        float[] conf = new float[9];

        for (int a = 0; a < 9; a++) {
            conf[a] = (pred[a] - min) / range;
        }

        return conf;
    }

    public void train(HistoryManager history) {
        if (!this.isTraining) {
            this.isTraining = true;

            try {
                int n = history.size();
                if (n < 20) {
                    this.isTraining = false;
                    return;
                }

                int samples = Math.min(n, 2000);
                int startIdx = Math.max(0, n - samples);
                float[][] X = new float[samples][];
                float[][] y = new float[samples][];

                for (int i = 0; i < samples; i++) {
                    X[i] = history.getStates(startIdx + i);
                    int action = history.getAction(startIdx + i);
                    float reward = history.getReward(startIdx + i);
                    y[i] = new float[9];
                    if (action >= 0 && action < 9) {
                        y[i][action] = reward;
                    }
                }

                for (int a = 0; a < 9; a++) {
                    float sum = 0.0F;

                    for (int ix = 0; ix < samples; ix++) {
                        sum += y[ix][a];
                    }

                    this.basePrediction[a] = sum / samples;
                }

                float[][] currentPred = new float[samples][9];

                for (int ix = 0; ix < samples; ix++) {
                    System.arraycopy(this.basePrediction, 0, currentPred[ix], 0, 9);
                }

                this.trainedTrees = 0;

                for (int t = 0; t < 40; t++) {
                    float[][] residuals = new float[samples][9];

                    for (int ix = 0; ix < samples; ix++) {
                        for (int a = 0; a < 9; a++) {
                            residuals[ix][a] = y[ix][a] - currentPred[ix][a];
                        }
                    }

                    int[] features = new int[samples];
                    int ix = 0;

                    while (ix < samples) {
                        features[ix] = ix++;
                    }

                    GBMPredictor.TreeNode tree = this.buildTree(X, residuals, features, 0, 3);
                    if (tree == null) {
                        break;
                    }

                    this.encodeTree(t, tree);

                    for (int ixx = 0; ixx < samples; ixx++) {
                        float[] leafVal = this.predictTree(tree, X[ixx]);

                        for (int a = 0; a < 9; a++) {
                            currentPred[ixx][a] = currentPred[ixx][a] + 0.1F * leafVal[a];
                        }
                    }

                    this.trainedTrees = t + 1;
                }

                this.trained = this.trainedTrees > 0;
            } finally {
                this.isTraining = false;
            }
        }
    }

    private GBMPredictor.TreeNode buildTree(
            float[][] X, float[][] y, int[] sampleIdx, int depth, int maxDepth) {
        if (depth < maxDepth && sampleIdx.length >= 5) {
            int bestFeature = -1;
            float bestThreshold = 0.0F;
            float bestGain = 0.0F;
            int numFeatures = X[0].length;

            for (int f = 0; f < numFeatures; f++) {
                float minVal = Float.MAX_VALUE;
                float maxVal = Float.NEGATIVE_INFINITY;

                for (int idx : sampleIdx) {
                    float v = X[idx][f];
                    if (v < minVal) {
                        minVal = v;
                    }

                    if (v > maxVal) {
                        maxVal = v;
                    }
                }

                if (!(maxVal - minVal < 0.001F)) {
                    int numThresholds = Math.min(10, sampleIdx.length);

                    for (int t = 0; t < numThresholds; t++) {
                        float threshold =
                                minVal + (maxVal - minVal) * (t + 1) / (numThresholds + 1);
                        float gain = this.computeGain(y, sampleIdx, X, f, threshold);
                        if (gain > bestGain) {
                            bestGain = gain;
                            bestFeature = f;
                            bestThreshold = threshold;
                        }
                    }
                }
            }

            if (bestFeature >= 0 && !(bestGain < 0.001F)) {
                int leftCount = 0;
                int rightCount = 0;

                for (int idx : sampleIdx) {
                    if (X[idx][bestFeature] <= bestThreshold) {
                        leftCount++;
                    } else {
                        rightCount++;
                    }
                }

                int[] leftIdx = new int[leftCount];
                int[] rightIdx = new int[rightCount];
                int li = 0;
                int ri = 0;

                for (int idxx : sampleIdx) {
                    if (X[idxx][bestFeature] <= bestThreshold) {
                        leftIdx[li++] = idxx;
                    } else {
                        rightIdx[ri++] = idxx;
                    }
                }

                GBMPredictor.TreeNode left = this.buildTree(X, y, leftIdx, depth + 1, maxDepth);
                GBMPredictor.TreeNode right = this.buildTree(X, y, rightIdx, depth + 1, maxDepth);
                return left == null && right == null
                        ? this.createLeaf(y, sampleIdx)
                        : new GBMPredictor.TreeNode(bestFeature, bestThreshold, left, right);
            } else {
                return this.createLeaf(y, sampleIdx);
            }
        } else {
            return this.createLeaf(y, sampleIdx);
        }
    }

    private float computeGain(float[][] y, int[] idx, float[][] X, int feat, float threshold) {
        float[] leftSum = new float[9];
        float[] rightSum = new float[9];
        float[] totalSum = new float[9];
        int leftN = 0;
        int rightN = 0;

        for (int i : idx) {
            if (X[i][feat] <= threshold) {
                leftN++;

                for (int a = 0; a < 9; a++) {
                    leftSum[a] += y[i][a];
                }
            } else {
                rightN++;

                for (int a = 0; a < 9; a++) {
                    rightSum[a] += y[i][a];
                }
            }

            for (int a = 0; a < 9; a++) {
                totalSum[a] += y[i][a];
            }
        }

        if (leftN >= 3 && rightN >= 3) {
            float totalVar = 0.0F;
            float leftVar = 0.0F;
            float rightVar = 0.0F;
            int totalN = leftN + rightN;

            for (int a = 0; a < 9; a++) {
                float totalMean = totalSum[a] / totalN;
                float leftMean = leftSum[a] / leftN;
                float rightMean = rightSum[a] / rightN;
                totalVar += totalMean * totalMean * totalN;
                leftVar += leftMean * leftMean * leftN;
                rightVar += rightMean * rightMean * rightN;
            }

            return leftVar + rightVar - totalVar;
        } else {
            return 0.0F;
        }
    }

    private GBMPredictor.TreeNode createLeaf(float[][] y, int[] sampleIdx) {
        float[] values = new float[9];
        int n = sampleIdx.length;

        for (int i : sampleIdx) {
            for (int a = 0; a < 9; a++) {
                values[a] += y[i][a];
            }
        }

        for (int a = 0; a < 9; a++) {
            values[a] /= Math.max(n, 1);
        }

        GBMPredictor.TreeNode leaf = new GBMPredictor.TreeNode(-1, 0.0F, null, null);
        leaf.values = values;
        return leaf;
    }

    private float[] predictTree(GBMPredictor.TreeNode node, float[] x) {
        if (node == null) {
            return new float[9];
        } else if (node.featureIdx < 0) {
            return node.values != null ? node.values : new float[9];
        } else {
            return x[node.featureIdx] <= node.threshold
                    ? this.predictTree(node.left, x)
                    : this.predictTree(node.right, x);
        }
    }

    private void encodeTree(int treeIdx, GBMPredictor.TreeNode root) {
        int nodeCount = this.countNodes(root);
        this.treeFeatureIdx[treeIdx] = new int[nodeCount];
        this.treeThreshold[treeIdx] = new float[nodeCount];
        this.treeChildren[treeIdx] = new int[nodeCount][2];
        this.treeValues[treeIdx] = new float[nodeCount * 9];

        for (int i = 0; i < nodeCount; i++) {
            this.treeFeatureIdx[treeIdx][i] = -1;
            this.treeChildren[treeIdx][i][0] = -1;
            this.treeChildren[treeIdx][i][1] = -1;
        }

        this.encodeNode(treeIdx, root, 0, new int[] {0});
    }

    private void encodeNode(int treeIdx, GBMPredictor.TreeNode node, int depth, int[] counter) {
        if (node != null) {
            int idx = (int) (counter[0]++);
            if (idx < this.treeFeatureIdx[treeIdx].length) {
                if (node.featureIdx < 0) {
                    this.treeFeatureIdx[treeIdx][idx] = -1;
                    if (node.values != null) {
                        System.arraycopy(node.values, 0, this.treeValues[treeIdx], idx * 9, 9);
                    }
                } else {
                    this.treeFeatureIdx[treeIdx][idx] = node.featureIdx;
                    this.treeThreshold[treeIdx][idx] = node.threshold;
                    int leftIdx = counter[0];
                    this.treeChildren[treeIdx][idx][0] = leftIdx;
                    this.encodeNode(treeIdx, node.left, depth + 1, counter);
                    int rightIdx = counter[0];
                    this.treeChildren[treeIdx][idx][1] = rightIdx;
                    this.encodeNode(treeIdx, node.right, depth + 1, counter);
                }
            }
        }
    }

    private int countNodes(GBMPredictor.TreeNode node) {
        if (node == null) {
            return 0;
        } else {
            return node.featureIdx < 0
                    ? 1
                    : 1 + this.countNodes(node.left) + this.countNodes(node.right);
        }
    }

    public boolean isTrained() {
        return this.trained;
    }

    public boolean isTraining() {
        return this.isTraining;
    }

    public void saveToFile(File file) {
        if (file != null) {
            try {
                JsonObject root = new JsonObject();
                root.addProperty("trainedTrees", this.trainedTrees);
                JsonArray baseArr = new JsonArray();

                for (float v : this.basePrediction) {
                    baseArr.add(v);
                }

                root.add("basePrediction", baseArr);
                JsonArray treesArr = new JsonArray();

                for (int t = 0; t < this.trainedTrees; t++) {
                    JsonObject treeObj = new JsonObject();
                    JsonArray featArr = new JsonArray();
                    if (this.treeFeatureIdx[t] != null) {
                        for (int v : this.treeFeatureIdx[t]) {
                            featArr.add(v);
                        }
                    }

                    treeObj.add("features", featArr);
                    JsonArray threshArr = new JsonArray();
                    if (this.treeThreshold[t] != null) {
                        for (float v : this.treeThreshold[t]) {
                            threshArr.add(v);
                        }
                    }

                    treeObj.add("thresholds", threshArr);
                    JsonArray valArr = new JsonArray();
                    if (this.treeValues[t] != null) {
                        for (float v : this.treeValues[t]) {
                            valArr.add(v);
                        }
                    }

                    treeObj.add("values", valArr);
                    JsonArray childrenArr = new JsonArray();
                    if (this.treeChildren[t] != null) {
                        for (int i = 0; i < this.treeChildren[t].length; i++) {
                            JsonArray pair = new JsonArray();
                            pair.add(this.treeChildren[t][i][0]);
                            pair.add(this.treeChildren[t][i][1]);
                            childrenArr.add(pair);
                        }
                    }

                    treeObj.add("children", childrenArr);
                    treesArr.add(treeObj);
                }

                root.add("trees", treesArr);
                file.getParentFile().mkdirs();
                Gson gson = new GsonBuilder().setPrettyPrinting().create();

                try (FileWriter writer = new FileWriter(file)) {
                    writer.write(gson.toJson(root));
                }
            } catch (IOException var16) {
            }
        }
    }

    public void loadFromFile(File file) {
        if (file != null && file.exists()) {
            try (FileReader reader = new FileReader(file)) {
                JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                if (root.has("trainedTrees")) {
                    this.trainedTrees = root.get("trainedTrees").getAsInt();
                }

                if (root.has("basePrediction")) {
                    JsonArray arr = root.getAsJsonArray("basePrediction");

                    for (int i = 0; i < Math.min(arr.size(), 9); i++) {
                        this.basePrediction[i] = arr.get(i).getAsFloat();
                    }
                }

                if (root.has("trees")) {
                    JsonArray treesArr = root.getAsJsonArray("trees");

                    for (int t = 0; t < Math.min(treesArr.size(), 40); t++) {
                        JsonObject treeObj = treesArr.get(t).getAsJsonObject();
                        if (treeObj.has("features")) {
                            JsonArray arr = treeObj.getAsJsonArray("features");
                            this.treeFeatureIdx[t] = new int[arr.size()];

                            for (int i = 0; i < arr.size(); i++) {
                                this.treeFeatureIdx[t][i] = arr.get(i).getAsInt();
                            }
                        }

                        if (treeObj.has("thresholds")) {
                            JsonArray arr = treeObj.getAsJsonArray("thresholds");
                            this.treeThreshold[t] = new float[arr.size()];

                            for (int i = 0; i < arr.size(); i++) {
                                this.treeThreshold[t][i] = arr.get(i).getAsFloat();
                            }
                        }

                        if (treeObj.has("values")) {
                            JsonArray arr = treeObj.getAsJsonArray("values");
                            this.treeValues[t] = new float[arr.size()];

                            for (int i = 0; i < arr.size(); i++) {
                                this.treeValues[t][i] = arr.get(i).getAsFloat();
                            }
                        }

                        int nodeCount =
                                this.treeFeatureIdx[t] != null ? this.treeFeatureIdx[t].length : 0;
                        this.treeChildren[t] = new int[nodeCount][2];
                        if (treeObj.has("children")) {
                            JsonArray childrenArr = treeObj.getAsJsonArray("children");

                            for (int i = 0; i < Math.min(childrenArr.size(), nodeCount); i++) {
                                JsonArray pair = childrenArr.get(i).getAsJsonArray();
                                this.treeChildren[t][i][0] = pair.get(0).getAsInt();
                                this.treeChildren[t][i][1] = pair.get(1).getAsInt();
                            }
                        } else {
                            for (int i = 0; i < nodeCount; i++) {
                                if (this.treeFeatureIdx[t] != null
                                        && this.treeFeatureIdx[t][i] < 0) {
                                    this.treeChildren[t][i][0] = -1;
                                    this.treeChildren[t][i][1] = -1;
                                } else {
                                    this.treeChildren[t][i][0] = i * 2 + 1;
                                    this.treeChildren[t][i][1] = i * 2 + 2;
                                }
                            }
                        }
                    }
                }

                this.trained = this.trainedTrees > 0;
            } catch (IllegalStateException | IOException var13) {
            }
        }
    }

    private static class TreeNode {
        int featureIdx;
        float threshold;
        GBMPredictor.TreeNode left;
        GBMPredictor.TreeNode right;
        float[] values;

        TreeNode(
                int featureIdx,
                float threshold,
                GBMPredictor.TreeNode left,
                GBMPredictor.TreeNode right) {
            this.featureIdx = featureIdx;
            this.threshold = threshold;
            this.left = left;
            this.right = right;
        }
    }
}
