package diadlo.module.impl.combat.auraComponent.neural;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Environment(EnvType.CLIENT)
public final class HitboxWaypoints {
    private static final int GRID_RES = 4;
    private static final int MIN_SAMPLES_PER_CELL = 3;
    private static final float MERGE_DIST = 0.35F;
    private static final float MIN_WAYPOINT_DIST = 0.12F;
    private static List<HitboxWaypoints.Waypoint> waypoints = new ArrayList<>();
    private static boolean loaded = false;
    private static int lastPickedIdx = -2;
    private static int staleCount = 0;

    public static void load(File dataset) {
        loaded = false;
        waypoints.clear();
        if (dataset != null && dataset.exists()) {
            List<ExpertCapture.Sample> samples = ExpertCapture.loadAll(dataset);
            if (samples.size() >= 50) {
                float gridStep = 0.25F;
                float[][][] gridX = new float[4][4][4];
                float[][][] gridY = new float[4][4][4];
                float[][][] gridZ = new float[4][4][4];
                int[][][] gridCount = new int[4][4][4];
                int[][][] gridHits = new int[4][4][4];
                float boxHalf = 0.3F;
                float boxMin = -boxHalf;
                float boxRange = boxHalf * 2.0F;

                for (ExpertCapture.Sample s : samples) {
                    int gx =
                            (int)
                                    MathHelper.clamp(
                                            (s.aimLocalX - boxMin) / boxRange * 4.0F, 0.0F, 3.0F);
                    int gy =
                            (int)
                                    MathHelper.clamp(
                                            (s.aimLocalY - boxMin) / boxRange * 4.0F, 0.0F, 3.0F);
                    int gz =
                            (int)
                                    MathHelper.clamp(
                                            (s.aimLocalZ - boxMin) / boxRange * 4.0F, 0.0F, 3.0F);
                    gridX[gx][gy][gz] = gridX[gx][gy][gz] + s.aimLocalX;
                    gridY[gx][gy][gz] = gridY[gx][gy][gz] + s.aimLocalY;
                    gridZ[gx][gy][gz] = gridZ[gx][gy][gz] + s.aimLocalZ;
                    gridCount[gx][gy][gz]++;
                    if (s.hit) {
                        gridHits[gx][gy][gz]++;
                    }
                }

                List<float[]> rawPoints = new ArrayList<>();
                List<Integer> rawHits = new ArrayList<>();
                List<Integer> rawTotals = new ArrayList<>();

                for (int x = 0; x < 4; x++) {
                    for (int y = 0; y < 4; y++) {
                        for (int z = 0; z < 4; z++) {
                            int count = gridCount[x][y][z];
                            if (count >= 3) {
                                float px = gridX[x][y][z] / count;
                                float py = gridY[x][y][z] / count;
                                float pz = gridZ[x][y][z] / count;
                                rawPoints.add(new float[] {px, py, pz});
                                rawHits.add(gridHits[x][y][z]);
                                rawTotals.add(count);
                            }
                        }
                    }
                }

                if (!rawPoints.isEmpty()) {
                    List<float[]> merged = new ArrayList<>();
                    List<Integer> mergedHits = new ArrayList<>();
                    List<Integer> mergedTotals = new ArrayList<>();
                    boolean[] used = new boolean[rawPoints.size()];

                    for (int i = 0; i < rawPoints.size(); i++) {
                        if (!used[i]) {
                            float cx = rawPoints.get(i)[0];
                            float cy = rawPoints.get(i)[1];
                            float cz = rawPoints.get(i)[2];
                            int totalH = rawHits.get(i);
                            int totalN = rawTotals.get(i);

                            for (int j = i + 1; j < rawPoints.size(); j++) {
                                if (!used[j]) {
                                    float dx = rawPoints.get(j)[0] - cx;
                                    float dy = rawPoints.get(j)[1] - cy;
                                    float dz = rawPoints.get(j)[2] - cz;
                                    float dist = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
                                    if (dist < 0.35F) {
                                        float w =
                                                (float) rawTotals.get(j).intValue()
                                                        / (totalN + rawTotals.get(j));
                                        cx += dx * w;
                                        cy += dy * w;
                                        cz += dz * w;
                                        totalH += rawHits.get(j);
                                        totalN += rawTotals.get(j);
                                        used[j] = true;
                                    }
                                }
                            }

                            merged.add(new float[] {cx, cy, cz});
                            mergedHits.add(totalH);
                            mergedTotals.add(totalN);
                            used[i] = true;
                        }
                    }

                    float maxFreq = 0.0F;

                    for (int count : mergedTotals) {
                        maxFreq = Math.max(maxFreq, (float) count);
                    }

                    for (int ix = 0; ix < merged.size(); ix++) {
                        float[] pos = merged.get(ix);
                        float freq =
                                maxFreq > 0.0F ? mergedTotals.get(ix).intValue() / maxFreq : 0.0F;
                        float radius = 0.15F + (1.0F - freq) * 0.15F;
                        waypoints.add(
                                new HitboxWaypoints.Waypoint(
                                        pos[0],
                                        pos[1],
                                        pos[2],
                                        freq,
                                        radius,
                                        mergedHits.get(ix),
                                        mergedTotals.get(ix)));
                    }

                    waypoints.sort((a, b) -> Float.compare(b.frequency, a.frequency));
                    loaded = true;
                }
            }
        }
    }

    public static boolean isLoaded() {
        return loaded && !waypoints.isEmpty();
    }

    public static int size() {
        return waypoints.size();
    }

    public static HitboxWaypoints.Waypoint get(int idx) {
        return idx >= 0 && idx < waypoints.size() ? waypoints.get(idx) : null;
    }

    public static List<HitboxWaypoints.Waypoint> getAll() {
        return waypoints;
    }

    public static HitboxWaypoints.Waypoint pickWaypoint(
            float[] currentPos, boolean preferAttack, float contextRandom) {
        if (waypoints.isEmpty()) {
            return null;
        } else {
            float bestScore = -10.0F;
            int bestIdx = 0;
            ThreadLocalRandom rng = ThreadLocalRandom.current();
            boolean forceFarthest = staleCount >= 2;

            for (int i = 0; i < waypoints.size(); i++) {
                HitboxWaypoints.Waypoint wp = waypoints.get(i);
                float dx = wp.x - currentPos[0];
                float dy = wp.y - currentPos[1];
                float dz = wp.z - currentPos[2];
                float dist = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
                float distScore;
                if (forceFarthest && i != lastPickedIdx) {
                    distScore = MathHelper.clamp(dist / 0.85F, 0.0F, 1.0F);
                } else {
                    distScore = 1.0F - MathHelper.clamp(dist / 0.85F, 0.0F, 1.0F);
                }

                float freqScore = wp.frequency;
                float attackBonus = preferAttack && wp.isAttackZone() ? 0.35F : 0.0F;
                float randomNoise = contextRandom * 0.15F;
                float score = distScore * 0.25F + freqScore * 0.35F + attackBonus + randomNoise;
                if (i == lastPickedIdx) {
                    score -= 0.8F;
                }

                if (dist < 0.12F && !forceFarthest) {
                    score -= 0.5F;
                }

                if (score > bestScore) {
                    bestScore = score;
                    bestIdx = i;
                }
            }

            if (bestIdx == lastPickedIdx && waypoints.size() > 1) {
                staleCount++;
            } else {
                staleCount = 0;
            }

            lastPickedIdx = bestIdx;
            return waypoints.get(bestIdx);
        }
    }

    public static HitboxWaypoints.BezierPath createPath(
            float[] from, HitboxWaypoints.Waypoint target, float jitter) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        float dx = target.x - from[0];
        float dy = target.y - from[1];
        float dz = target.z - from[2];
        float dist = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        float ctrlRange = Math.max(dist * 0.4F, 0.05F) * jitter;
        float[] p1 =
                new float[] {
                    from[0] + dx * 0.33F + (rng.nextFloat() - 0.5F) * ctrlRange,
                    from[1] + dy * 0.33F + (rng.nextFloat() - 0.5F) * ctrlRange,
                    from[2] + dz * 0.33F + (rng.nextFloat() - 0.5F) * ctrlRange
                };
        float[] p2 =
                new float[] {
                    from[0] + dx * 0.66F + (rng.nextFloat() - 0.5F) * ctrlRange,
                    from[1] + dy * 0.66F + (rng.nextFloat() - 0.5F) * ctrlRange,
                    from[2] + dz * 0.66F + (rng.nextFloat() - 0.5F) * ctrlRange
                };
        return new HitboxWaypoints.BezierPath(
                (float[]) from.clone(), p1, p2, new float[] {target.x, target.y, target.z});
    }

    public static float boostCurve(float t) {
        return (float) (Math.sin(Math.PI * t) * 0.5 + 0.5);
    }

    public static float easeInOutCubic(float t) {
        return t < 0.5F ? 4.0F * t * t * t : 1.0F - (float) Math.pow(-2.0F * t + 2.0F, 3.0) / 2.0F;
    }

    public static void resetAll() {
        loaded = false;
        waypoints.clear();
        lastPickedIdx = -2;
        staleCount = 0;
    }

    private HitboxWaypoints() {}

    public static final class BezierPath {
        public final float[] p0;
        public final float[] p1;
        public final float[] p2;
        public final float[] p3;
        public final float totalDist;

        public BezierPath(float[] p0, float[] p1, float[] p2, float[] p3) {
            this.p0 = p0;
            this.p1 = p1;
            this.p2 = p2;
            this.p3 = p3;
            this.totalDist = estimateDist(p0, p3);
        }

        public float[] pointAt(float t) {
            float u = 1.0F - t;
            float uu = u * u;
            float uuu = uu * u;
            float tt = t * t;
            float ttt = tt * t;
            return new float[] {
                uuu * this.p0[0]
                        + 3.0F * uu * t * this.p1[0]
                        + 3.0F * u * tt * this.p2[0]
                        + ttt * this.p3[0],
                uuu * this.p0[1]
                        + 3.0F * uu * t * this.p1[1]
                        + 3.0F * u * tt * this.p2[1]
                        + ttt * this.p3[1],
                uuu * this.p0[2]
                        + 3.0F * uu * t * this.p1[2]
                        + 3.0F * u * tt * this.p2[2]
                        + ttt * this.p3[2]
            };
        }

        private static float estimateDist(float[] a, float[] b) {
            float dx = b[0] - a[0];
            float dy = b[1] - a[1];
            float dz = b[2] - a[2];
            return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        }
    }

    public static final class PathState {
        public boolean active = false;
        public HitboxWaypoints.BezierPath currentPath = null;
        public float progress = 0.0F;
        public float speed = 0.08F;
        public float[] currentPos = new float[] {0.0F, 0.0F, 0.0F};
        public int currentWaypointIdx = -1;
        public int nextWaypointIdx = -1;
        public float lingerTicks = 0.0F;
        public float lingerMax = 8.0F;

        public void reset() {
            this.active = false;
            this.currentPath = null;
            this.progress = 0.0F;
            this.currentWaypointIdx = -1;
            this.nextWaypointIdx = -1;
            this.lingerTicks = 0.0F;
        }
    }

    public static final class Waypoint {
        public float x;
        public float y;
        public float z;
        public float frequency;
        public float radius;
        public int hitCount;
        public int totalCount;

        public Waypoint(
                float x,
                float y,
                float z,
                float frequency,
                float radius,
                int hitCount,
                int totalCount) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.frequency = frequency;
            this.radius = radius;
            this.hitCount = hitCount;
            this.totalCount = totalCount;
        }

        public boolean isAttackZone() {
            return this.totalCount > 0 && (float) this.hitCount / this.totalCount > 0.3F;
        }
    }
}
