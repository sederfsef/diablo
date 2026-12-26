package diadlo.utils.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import org.w3c.dom.Node;

import diadlo.renderengine.render.Renderer2D;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.metadata.IIOMetadataNode;
import javax.imageio.stream.ImageInputStream;

@Environment(EnvType.CLIENT)
public final class GifTexture {
    private static final Map<String, GifTexture> CACHE = new ConcurrentHashMap<>();
    private static final int REGISTER_PER_FRAME = 32;
    private final String resourcePath;
    private final String key;
    private volatile boolean decoded = false;
    private volatile boolean failed = false;
    private volatile boolean ready = false;
    private byte[][] framePng;
    private int[] delaysMs;
    private int frameW;
    private int frameH;
    private int frameCount;
    private int totalDurationMs;
    private Identifier[] frameIds;
    private int registeredCount = 0;
    private long startTimeMs = -1L;

    private GifTexture(String resourcePath) {
        this.resourcePath = resourcePath;
        this.key = resourcePath.replaceAll("[^a-zA-Z0-9_]", "_").toLowerCase(Locale.ROOT);
    }

    public static GifTexture of(String resourcePath, int maxSize) {
        GifTexture t = CACHE.get(resourcePath);
        if (t == null) {
            t = new GifTexture(resourcePath);
            GifTexture prev = CACHE.putIfAbsent(resourcePath, t);
            if (prev != null) {
                return prev;
            }

            t.startDecode(maxSize <= 0 ? 128 : maxSize);
        }

        return t;
    }

    public boolean isReady() {
        return this.ready;
    }

    public void drawCover(Renderer2D r, float x, float y, float w, float h, float rounding) {
        Identifier id = this.currentId();
        if (id != null) {
            float ar = (float) this.frameW / this.frameH;
            float rectAr = w / h;
            float dw;
            float dh;
            if (ar > rectAr) {
                dh = h;
                dw = h * ar;
            } else {
                dw = w;
                dh = w / ar;
            }

            float dx = x + (w - dw) / 2.0F;
            float dy = y + (h - dh) / 2.0F;
            r.pushRoundedClipRect(x, y, w, h, rounding, rounding, rounding, rounding);
            r.drawImage(id, dx, dy, dw, dh, -1, false, 0.0F);
            r.popClipRect();
        }
    }

    public void draw(Renderer2D r, float x, float y, float w, float h, float rounding) {
        Identifier id = this.currentId();
        if (id != null) {
            r.drawImage(id, x, y, w, h, -1, false, rounding);
        }
    }

    private Identifier currentId() {
        if (this.failed) {
            return null;
        } else {
            if (!this.ready) {
                this.ensureRegistered();
                if (!this.ready) {
                    return null;
                }
            }

            return this.frameIds[this.currentFrameIndex()];
        }
    }

    private int currentFrameIndex() {
        if (this.frameCount <= 1) {
            return 0;
        } else {
            long now = System.currentTimeMillis();
            if (this.startTimeMs < 0L) {
                this.startTimeMs = now;
            }

            long elapsed = (now - this.startTimeMs) % this.totalDurationMs;
            int acc = 0;

            for (int i = 0; i < this.frameCount; i++) {
                acc += this.delaysMs[i];
                if (elapsed < acc) {
                    return i;
                }
            }

            return this.frameCount - 1;
        }
    }

    private void ensureRegistered() {
        if (!this.ready && !this.failed && this.decoded) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc != null && mc.getTextureManager() != null) {
                try {
                    if (this.frameIds == null) {
                        this.frameIds = new Identifier[this.frameCount];
                    }

                    int end = Math.min(this.frameCount, this.registeredCount + 32);

                    for (int i = this.registeredCount; i < end; i++) {
                        int fi = i;
                        NativeImage img =
                                NativeImage.read(new ByteArrayInputStream(this.framePng[i]));
                        NativeImageBackedTexture tex =
                                new NativeImageBackedTexture(
                                        () -> "diadlo_gif_" + this.key + "_" + fi, img);
                        Identifier id =
                                Identifier.of("diadlo", "gifframe/" + this.key + "/" + i + ".png");
                        mc.getTextureManager().registerTexture(id, tex);

                        try {
                            tex.getGlTextureView();
                        } catch (Throwable var9) {
                        }

                        this.frameIds[i] = id;
                        this.framePng[i] = null;
                    }

                    this.registeredCount = end;
                    if (this.registeredCount >= this.frameCount) {
                        this.framePng = null;
                        this.ready = true;
                    }
                } catch (Throwable var10) {
                    this.failed = true;
                }
            }
        }
    }

    private void startDecode(int maxSize) {
        Thread th =
                new Thread(
                        () -> {
                            try {
                                this.decode(maxSize);
                            } catch (Throwable var3) {
                                this.failed = true;
                            }
                        },
                        "diadlo-gif-decode");
        th.setDaemon(true);
        th.setPriority(1);
        th.start();
    }

    private void decode(int maxSize) throws Exception {
        InputStream in = GifTexture.class.getClassLoader().getResourceAsStream(this.resourcePath);
        if (in == null) {
            this.failed = true;
        } else {
            List<byte[]> pngs = new ArrayList<>();
            List<Integer> delays = new ArrayList<>();

            int outW;
            int outH;
            try (ImageInputStream iis = ImageIO.createImageInputStream(in)) {
                ImageReader reader = ImageIO.getImageReadersByFormatName("gif").next();
                reader.setInput(iis, false);
                int n = reader.getNumImages(true);
                if (n <= 0) {
                    this.failed = true;
                    return;
                }

                BufferedImage first = reader.read(0);
                int canvasW = first.getWidth();
                int canvasH = first.getHeight();

                try {
                    IIOMetadata sm = reader.getStreamMetadata();
                    if (sm != null) {
                        IIOMetadataNode root =
                                (IIOMetadataNode) sm.getAsTree(sm.getNativeMetadataFormatName());
                        IIOMetadataNode lsd = child(root, "LogicalScreenDescriptor");
                        if (lsd != null) {
                            int lw = intAttr(lsd, "logicalScreenWidth", canvasW);
                            int lh = intAttr(lsd, "logicalScreenHeight", canvasH);
                            if (lw > 0) {
                                canvasW = lw;
                            }

                            if (lh > 0) {
                                canvasH = lh;
                            }
                        }
                    }
                } catch (Throwable var30) {
                }

                float scale = 1.0F;
                int maxDim = Math.max(canvasW, canvasH);
                if (maxDim > maxSize) {
                    scale = (float) maxSize / maxDim;
                }

                outW = Math.max(1, Math.round(canvasW * scale));
                outH = Math.max(1, Math.round(canvasH * scale));
                BufferedImage canvas = new BufferedImage(canvasW, canvasH, 2);
                Graphics2D g = canvas.createGraphics();
                BufferedImage prevSnapshot = null;

                for (int i = 0; i < n; i++) {
                    BufferedImage frame = i == 0 ? first : reader.read(i);
                    int left = 0;
                    int top = 0;
                    int delayCenti = 10;
                    int disposal = 0;

                    try {
                        IIOMetadata meta = reader.getImageMetadata(i);
                        IIOMetadataNode mroot =
                                (IIOMetadataNode)
                                        meta.getAsTree(meta.getNativeMetadataFormatName());
                        IIOMetadataNode idesc = child(mroot, "ImageDescriptor");
                        if (idesc != null) {
                            left = intAttr(idesc, "imageLeftPosition", 0);
                            top = intAttr(idesc, "imageTopPosition", 0);
                        }

                        IIOMetadataNode gce = child(mroot, "GraphicControlExtension");
                        if (gce != null) {
                            delayCenti = intAttr(gce, "delayTime", 10);
                            disposal = disposalCode(gce.getAttribute("disposalMethod"));
                        }
                    } catch (Throwable var29) {
                    }

                    if (disposal == 3) {
                        prevSnapshot = copyImage(canvas);
                    }

                    g.drawImage(frame, left, top, null);
                    BufferedImage out;
                    if (outW == canvasW && outH == canvasH) {
                        out = copyImage(canvas);
                    } else {
                        out = new BufferedImage(outW, outH, 2);
                        Graphics2D sg = out.createGraphics();
                        sg.setRenderingHint(
                                RenderingHints.KEY_INTERPOLATION,
                                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                        sg.setRenderingHint(
                                RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                        sg.drawImage(canvas, 0, 0, outW, outH, null);
                        sg.dispose();
                    }

                    ByteArrayOutputStream baos = new ByteArrayOutputStream(4096);
                    ImageIO.write(out, "png", baos);
                    pngs.add(baos.toByteArray());
                    int d = delayCenti <= 0 ? 100 : delayCenti * 10;
                    if (d < 20) {
                        d = 100;
                    }

                    delays.add(d);
                    if (disposal == 2) {
                        Composite oc = g.getComposite();
                        g.setComposite(AlphaComposite.Clear);
                        g.fillRect(left, top, frame.getWidth(), frame.getHeight());
                        g.setComposite(oc);
                    } else if (disposal == 3 && prevSnapshot != null) {
                        Composite oc = g.getComposite();
                        g.setComposite(AlphaComposite.Src);
                        g.drawImage(prevSnapshot, 0, 0, null);
                        g.setComposite(oc);
                    }
                }

                g.dispose();
                reader.dispose();
            }

            this.frameW = outW;
            this.frameH = outH;
            this.frameCount = pngs.size();
            this.framePng = pngs.toArray(new byte[0][]);
            this.delaysMs = new int[delays.size()];
            int total = 0;

            for (int i = 0; i < delays.size(); i++) {
                this.delaysMs[i] = delays.get(i);
                total += delays.get(i);
            }

            this.totalDurationMs = Math.max(1, total);
            this.decoded = true;
        }
    }

    private static IIOMetadataNode child(IIOMetadataNode root, String name) {
        if (root == null) {
            return null;
        } else {
            for (int i = 0; i < root.getLength(); i++) {
                Node node = root.item(i);
                if (node instanceof IIOMetadataNode && node.getNodeName().equalsIgnoreCase(name)) {
                    return (IIOMetadataNode) node;
                }
            }

            return null;
        }
    }

    private static int intAttr(IIOMetadataNode node, String attr, int def) {
        try {
            String v = node.getAttribute(attr);
            return v != null && !v.isEmpty() ? Integer.parseInt(v.trim()) : def;
        } catch (Exception var4) {
            return def;
        }
    }

    private static int disposalCode(String dm) {
        if (dm == null) {
            return 0;
        } else {
            switch (dm) {
                case "doNotDispose":
                    return 1;
                case "restoreToBackgroundColor":
                    return 2;
                case "restoreToPrevious":
                    return 3;
                default:
                    return 0;
            }
        }
    }

    private static BufferedImage copyImage(BufferedImage src) {
        BufferedImage c = new BufferedImage(src.getWidth(), src.getHeight(), 2);
        Graphics2D g = c.createGraphics();
        g.drawImage(src, 0, 0, null);
        g.dispose();
        return c;
    }
}
