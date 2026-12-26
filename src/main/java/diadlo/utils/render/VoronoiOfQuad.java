package diadlo.utils.render;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

public class VoronoiOfQuad {
    private List<VoronoiOfQuad.Polygon> polygons = new ArrayList<>();
    private List<VoronoiOfQuad.Polygon> polygonsDontTouch = new ArrayList<>();
    public float x;
    public float y;
    public float x2;
    public float y2;
    public float cx;
    public float cy;
    private static final Random RANDOM = new Random();
    private static final AtomicInteger UNIQUE_COUNTER = new AtomicInteger();
    private final ArrayList<VoronoiOfQuad.Polygon> tempListPolygon = new ArrayList<>();

    public VoronoiOfQuad(
            float x,
            float y,
            float x2,
            float y2,
            List<VoronoiOfQuad.Vec2f> points,
            boolean createInitThread) {
        this.x = x;
        this.y = y;
        this.x2 = x2;
        this.y2 = y2;
        this.cx = this.x + (this.x2 - this.x) / 2.0F;
        this.cy = this.y + (this.y2 - this.y) / 2.0F;
        if (createInitThread) {
            CompletableFuture.runAsync(
                    () -> {
                        this.polygons = this.getVoronoiPolygons(x, y, x2, y2, points);
                        this.polygonsDontTouch = this.copyList(this.polygons);
                    });
        } else {
            this.polygons = this.getVoronoiPolygons(x, y, x2, y2, points);
            this.polygonsDontTouch = this.copyList(this.polygons);
        }
    }

    public VoronoiOfQuad(
            float x, float y, float x2, float y2, int countOfPoints, boolean createInitThread) {
        this(x, y, x2, y2, new ArrayList<>(), createInitThread);
        List<VoronoiOfQuad.Vec2f> points = this.genPointsInBounds(x, y, x2, y2, countOfPoints);
        if (createInitThread) {
            CompletableFuture.runAsync(
                    () -> {
                        this.polygons = this.getVoronoiPolygons(x, y, x2, y2, points);
                        this.polygonsDontTouch = this.copyList(this.polygons);
                    });
        } else {
            this.polygons = this.getVoronoiPolygons(x, y, x2, y2, points);
            this.polygonsDontTouch = this.copyList(this.polygons);
        }
    }

    public List<VoronoiOfQuad.Polygon> getPolygons() {
        return this.polygons;
    }

    public List<VoronoiOfQuad.Polygon> getPolygonsDontTouch() {
        return this.polygonsDontTouch;
    }

    private List<VoronoiOfQuad.Polygon> copyList(List<VoronoiOfQuad.Polygon> src) {
        List<VoronoiOfQuad.Polygon> list = new ArrayList<>();

        for (VoronoiOfQuad.Polygon p : src) {
            list.add(p.copy());
        }

        return list;
    }

    private List<VoronoiOfQuad.Vec2f> genPointsInBounds(
            float x, float y, float x2, float y2, int countOfPoints) {
        List<VoronoiOfQuad.Vec2f> list = new ArrayList<>();

        for (int i = 0; i < countOfPoints; i++) {
            float px = x + RANDOM.nextFloat() * (x2 - x);
            float py = y + RANDOM.nextFloat() * (y2 - y);
            list.add(new VoronoiOfQuad.Vec2f(px, py));
        }

        return list;
    }

    public List<VoronoiOfQuad.Polygon> getVoronoiPolygons(
            float x, float y, float x2, float y2, List<VoronoiOfQuad.Vec2f> points) {
        this.tempListPolygon.clear();
        List<VoronoiOfQuad.Vec2f> boundsRectVecList =
                Arrays.asList(
                        new VoronoiOfQuad.Vec2f(x, y),
                        new VoronoiOfQuad.Vec2f(x2, y),
                        new VoronoiOfQuad.Vec2f(x2, y2),
                        new VoronoiOfQuad.Vec2f(x, y2));
        int countOfPoints = points.size();

        for (int iLevel0 = 0; iLevel0 < countOfPoints; iLevel0++) {
            List<VoronoiOfQuad.Vec2f> current = new ArrayList<>(boundsRectVecList);

            for (int iLevel1 = 0; iLevel1 < countOfPoints; iLevel1++) {
                if (iLevel1 != iLevel0) {
                    float a = 2.0F * (points.get(iLevel1).x - points.get(iLevel0).x);
                    float b = 2.0F * (points.get(iLevel1).y - points.get(iLevel0).y);
                    float c =
                            points.get(iLevel0).x * points.get(iLevel0).x
                                    + points.get(iLevel0).y * points.get(iLevel0).y
                                    - (points.get(iLevel1).x * points.get(iLevel1).x
                                            + points.get(iLevel1).y * points.get(iLevel1).y);
                    current = this.clipPolygon(current, a, b, c);
                    if (current.isEmpty()) {
                        break;
                    }
                }
            }

            if (!current.isEmpty()) {
                this.tempListPolygon.add(
                        new VoronoiOfQuad.Polygon(
                                this, new ArrayList<>(current), UNIQUE_COUNTER.incrementAndGet()));
            }
        }

        return new ArrayList<>(this.tempListPolygon);
    }

    private List<VoronoiOfQuad.Vec2f> clipPolygon(
            List<VoronoiOfQuad.Vec2f> polygon, float a, float b, float c) {
        List<VoronoiOfQuad.Vec2f> tempListVec2f = new ArrayList<>();
        int n = polygon.size();

        for (int i = 0; i < n; i++) {
            VoronoiOfQuad.Vec2f p1 = polygon.get(i);
            VoronoiOfQuad.Vec2f p2 = polygon.get((i + 1) % n);
            boolean s1 = this.isInside(p1, a, b, c);
            boolean s2 = this.isInside(p2, a, b, c);
            if (s1) {
                if (!s2) {
                    VoronoiOfQuad.Vec2f intersect = this.findIntersection(p1, p2, a, b, c);
                    if (intersect != null) {
                        tempListVec2f.add(intersect);
                    }
                } else {
                    tempListVec2f.add(p2);
                }
            } else if (s2) {
                VoronoiOfQuad.Vec2f intersect = this.findIntersection(p1, p2, a, b, c);
                if (intersect != null) {
                    tempListVec2f.add(intersect);
                }

                tempListVec2f.add(p2);
            }
        }

        return tempListVec2f;
    }

    private boolean isInside(VoronoiOfQuad.Vec2f p, float a, float b, float c) {
        return a * p.x + b * p.y + c <= 0.0F;
    }

    private VoronoiOfQuad.Vec2f findIntersection(
            VoronoiOfQuad.Vec2f p1, VoronoiOfQuad.Vec2f p2, float a, float b, float c) {
        float dx = p2.x - p1.x;
        float dy = p2.y - p1.y;
        float denom = a * dx + b * dy;
        if (Math.abs(denom) < 1.0E-4) {
            return null;
        } else {
            float num = -(a * p1.x + b * p1.y + c);
            float t = num / denom;
            return t >= 0.0F && t <= 1.0F
                    ? new VoronoiOfQuad.Vec2f(p1.x + t * dx, p1.y + t * dy)
                    : null;
        }
    }

    public static class Polygon {
        private final VoronoiOfQuad owner;
        private final List<VoronoiOfQuad.Vec2f> vertices;
        public final int uniqueInt;

        public Polygon(VoronoiOfQuad owner, List<VoronoiOfQuad.Vec2f> vertices, int uniqueInt) {
            this.owner = owner;
            this.vertices = vertices;
            this.uniqueInt = uniqueInt;
        }

        public List<VoronoiOfQuad.Vec2f> getAllVertices() {
            return this.vertices;
        }

        public VoronoiOfQuad.Polygon copy() {
            List<VoronoiOfQuad.Vec2f> copy = new ArrayList<>();

            for (VoronoiOfQuad.Vec2f v : this.vertices) {
                copy.add(v.copy());
            }

            return new VoronoiOfQuad.Polygon(this.owner, copy, this.uniqueInt);
        }

        public float distanceToAtCenter(float cx, float cy) {
            VoronoiOfQuad.Vec2f center = this.getCenter();
            float dx = center.x - cx;
            float dy = center.y - cy;
            return (float) Math.sqrt(dx * dx + dy * dy);
        }

        public VoronoiOfQuad.Polygon translateAwayPosLoc(float cx, float cy, float amount) {
            if (amount == 0.0F) {
                return this;
            } else {
                VoronoiOfQuad.Vec2f center = this.getCenter();
                float dx = center.x - cx;
                float dy = center.y - cy;
                float len = (float) Math.sqrt(dx * dx + dy * dy);
                if (len < 1.0E-4F) {
                    return this;
                } else {
                    float nx = dx / len;
                    float ny = dy / len;

                    for (VoronoiOfQuad.Vec2f v : this.vertices) {
                        v.x += nx * amount;
                        v.y += ny * amount;
                    }

                    return this;
                }
            }
        }

        public VoronoiOfQuad.Polygon rotateAtYOfAngleAwayPos(float cx, float cy, float angle) {
            if (angle == 0.0F) {
                return this;
            } else {
                double rad = Math.toRadians(angle);
                float cos = (float) Math.cos(rad);
                float sin = (float) Math.sin(rad);

                for (VoronoiOfQuad.Vec2f v : this.vertices) {
                    float px = v.x - cx;
                    float py = v.y - cy;
                    float rx = px * cos - py * sin;
                    float ry = px * sin + py * cos;
                    v.x = rx + cx;
                    v.y = ry + cy;
                }

                return this;
            }
        }

        private VoronoiOfQuad.Vec2f getCenter() {
            if (this.vertices.isEmpty()) {
                return new VoronoiOfQuad.Vec2f(this.owner.cx, this.owner.cy);
            } else {
                float sx = 0.0F;
                float sy = 0.0F;

                for (VoronoiOfQuad.Vec2f v : this.vertices) {
                    sx += v.x;
                    sy += v.y;
                }

                float inv = 1.0F / this.vertices.size();
                return new VoronoiOfQuad.Vec2f(sx * inv, sy * inv);
            }
        }
    }

    public static class Vec2f {
        public float x;
        public float y;

        public Vec2f(float x, float y) {
            this.x = x;
            this.y = y;
        }

        public VoronoiOfQuad.Vec2f copy() {
            return new VoronoiOfQuad.Vec2f(this.x, this.y);
        }
    }
}
