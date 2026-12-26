package diadlo.utils.render;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;

import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class UVoronoiIntegration {
    private VoronoiOfQuad voronoi;
    private Matrix4f matrix;

    public static UVoronoiIntegration generateDefault(int pointsCount, boolean createInitThread) {
        return new UVoronoiIntegration(
                new VoronoiOfQuad(-0.5F, -0.5F, 0.5F, 0.5F, pointsCount, createInitThread));
    }

    public UVoronoiIntegration(VoronoiOfQuad voronoi) {
        this.voronoi = voronoi;
    }

    public UVoronoiIntegration setMatrix(Matrix4f matrix) {
        this.matrix = matrix;
        return this;
    }

    private List<VoronoiOfQuad.Polygon> snapshotPolygons() {
        List<VoronoiOfQuad.Polygon> base = new ArrayList<>();

        for (VoronoiOfQuad.Polygon polygon : this.voronoi.getPolygons()) {
            base.add(polygon);
        }

        return base;
    }

    private List<VoronoiOfQuad.Polygon> getSpreadPolygons(
            List<VoronoiOfQuad.Polygon> base, boolean asCopied, float mulTrans, float mulRotate) {
        List<VoronoiOfQuad.Polygon> polygons;
        if (asCopied) {
            polygons = new ArrayList<>(base.size());

            for (VoronoiOfQuad.Polygon polygon : base) {
                polygons.add(polygon.copy());
            }
        } else {
            polygons = base;
        }

        if (mulTrans == 0.0F && mulRotate == 0.0F) {
            return polygons;
        } else {
            List<VoronoiOfQuad.Polygon> result = new ArrayList<>(polygons.size());

            for (VoronoiOfQuad.Polygon poly : polygons) {
                VoronoiOfQuad.Polygon updated = poly;
                if (mulTrans != 0.0F) {
                    updated =
                            poly.translateAwayPosLoc(
                                    this.voronoi.cx,
                                    this.voronoi.cy,
                                    poly.distanceToAtCenter(this.voronoi.cx, this.voronoi.cy)
                                            * mulTrans);
                }

                if (mulRotate != 0.0F) {
                    updated =
                            updated.rotateAtYOfAngleAwayPos(
                                    this.voronoi.cx,
                                    this.voronoi.cy,
                                    updated.distanceToAtCenter(this.voronoi.cx, this.voronoi.cy)
                                            * mulRotate);
                }

                result.add(updated);
            }

            return result;
        }
    }

    public void renderFillSegments(
            VertexConsumer buffer,
            boolean temporalMode,
            float trans,
            float rot,
            float aPC,
            int color1,
            int color2,
            int color3,
            int color4) {
        if (this.voronoi != null) {
            List<VoronoiOfQuad.Polygon> basePolygons = this.snapshotPolygons();
            if (!basePolygons.isEmpty()) {
                List<VoronoiOfQuad.Polygon> polygonsToDraw =
                        this.getSpreadPolygons(basePolygons, temporalMode, trans, rot);
                if (!polygonsToDraw.isEmpty()) {
                    int indexPoly = 0;

                    for (VoronoiOfQuad.Polygon renderPolygon : polygonsToDraw) {
                        if (indexPoly >= basePolygons.size()) {
                            break;
                        }

                        VoronoiOfQuad.Polygon staticPolygon = basePolygons.get(indexPoly);
                        indexPoly++;
                        if (staticPolygon != null) {
                            List<VoronoiOfQuad.Vec2f> staticVecList =
                                    staticPolygon.getAllVertices();
                            List<VoronoiOfQuad.Vec2f> dynamicVecList =
                                    renderPolygon.getAllVertices();
                            int n = Math.min(staticVecList.size(), dynamicVecList.size());
                            if (n >= 3) {
                                for (int i = 1; i < n - 1; i++) {
                                    this.pushVertex4Color(
                                            buffer,
                                            dynamicVecList.get(0),
                                            staticVecList.get(0),
                                            color1,
                                            color2,
                                            color3,
                                            color4,
                                            aPC);
                                    this.pushVertex4Color(
                                            buffer,
                                            dynamicVecList.get(i),
                                            staticVecList.get(i),
                                            color1,
                                            color2,
                                            color3,
                                            color4,
                                            aPC);
                                    this.pushVertex4Color(
                                            buffer,
                                            dynamicVecList.get(i + 1),
                                            staticVecList.get(i + 1),
                                            color1,
                                            color2,
                                            color3,
                                            color4,
                                            aPC);
                                    this.pushVertex4Color(
                                            buffer,
                                            dynamicVecList.get(i + 1),
                                            staticVecList.get(i + 1),
                                            color1,
                                            color2,
                                            color3,
                                            color4,
                                            aPC);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public void renderLineSegments(
            VertexConsumer buffer,
            boolean temporalMode,
            float trans,
            float rot,
            float aPC,
            int color1,
            int color2,
            int color3,
            int color4) {
        if (this.voronoi != null) {
            List<VoronoiOfQuad.Polygon> basePolygons = this.snapshotPolygons();
            if (!basePolygons.isEmpty()) {
                List<VoronoiOfQuad.Polygon> polygonsToDraw =
                        this.getSpreadPolygons(basePolygons, temporalMode, trans, rot);
                if (!polygonsToDraw.isEmpty()) {
                    int indexPoly = 0;

                    for (VoronoiOfQuad.Polygon renderPolygon : polygonsToDraw) {
                        if (indexPoly >= basePolygons.size()) {
                            break;
                        }

                        VoronoiOfQuad.Polygon staticPolygon = basePolygons.get(indexPoly);
                        indexPoly++;
                        if (staticPolygon != null) {
                            List<VoronoiOfQuad.Vec2f> staticVecList =
                                    staticPolygon.getAllVertices();
                            List<VoronoiOfQuad.Vec2f> dynamicVecList =
                                    renderPolygon.getAllVertices();
                            int n = Math.min(staticVecList.size(), dynamicVecList.size());
                            if (n >= 2) {
                                for (int i = 0; i < n - 1; i++) {
                                    this.pushVertexColorOnly(
                                            buffer,
                                            dynamicVecList.get(i),
                                            staticVecList.get(i),
                                            color1,
                                            color2,
                                            color3,
                                            color4,
                                            aPC);
                                    this.pushVertexColorOnly(
                                            buffer,
                                            dynamicVecList.get(i + 1),
                                            staticVecList.get(i + 1),
                                            color1,
                                            color2,
                                            color3,
                                            color4,
                                            aPC);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void pushVertex4Color(
            VertexConsumer buffer,
            VoronoiOfQuad.Vec2f posVec,
            VoronoiOfQuad.Vec2f texVec,
            int c1,
            int c2,
            int c3,
            int c4,
            float aPC) {
        float u = this.uvU(texVec);
        float v = this.uvV(texVec);
        int color = bilerp(c1, c2, c3, c4, u, v);
        int alpha = (int) (ColorUtil.alpha(color) * aPC);
        alpha = Math.max(0, Math.min(255, alpha));
        int r = ColorUtil.red(color);
        int g = ColorUtil.green(color);
        int b = ColorUtil.blue(color);
        if (this.matrix != null) {
            buffer.vertex(this.matrix, posVec.x, posVec.y, 0.0F)
                    .color(r, g, b, alpha)
                    .texture(u, v)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(15728880)
                    .normal(0.0F, 0.0F, 1.0F);
        } else {
            buffer.vertex(posVec.x, posVec.y, 0.0F)
                    .color(r, g, b, alpha)
                    .texture(u, v)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(15728880)
                    .normal(0.0F, 0.0F, 1.0F);
        }
    }

    private void pushVertexColorOnly(
            VertexConsumer buffer,
            VoronoiOfQuad.Vec2f posVec,
            VoronoiOfQuad.Vec2f texVec,
            int c1,
            int c2,
            int c3,
            int c4,
            float aPC) {
        float u = this.uvU(texVec);
        float v = this.uvV(texVec);
        int color = bilerp(c1, c2, c3, c4, u, v);
        int alpha = (int) (ColorUtil.alpha(color) * aPC);
        alpha = Math.max(0, Math.min(255, alpha));
        int r = ColorUtil.red(color);
        int g = ColorUtil.green(color);
        int b = ColorUtil.blue(color);
        if (this.matrix != null) {
            buffer.vertex(this.matrix, posVec.x, posVec.y, 0.0F).color(r, g, b, alpha);
        } else {
            buffer.vertex(posVec.x, posVec.y, 0.0F).color(r, g, b, alpha);
        }
    }

    private float uvU(VoronoiOfQuad.Vec2f texVec) {
        float width = Math.max(1.0E-4F, this.voronoi.x2 - this.voronoi.x);
        return clamp01((texVec.x - this.voronoi.x) / width);
    }

    private float uvV(VoronoiOfQuad.Vec2f texVec) {
        float height = Math.max(1.0E-4F, this.voronoi.y2 - this.voronoi.y);
        return clamp01((texVec.y - this.voronoi.y) / height);
    }

    private static int bilerp(int c1, int c2, int c3, int c4, float u, float v) {
        int top = ColorUtil.interpolate(c1, c2, u);
        int bottom = ColorUtil.interpolate(c4, c3, u);
        return ColorUtil.interpolate(top, bottom, v);
    }

    private static float clamp01(float v) {
        if (v < 0.0F) {
            return 0.0F;
        } else {
            return v > 1.0F ? 1.0F : v;
        }
    }
}
