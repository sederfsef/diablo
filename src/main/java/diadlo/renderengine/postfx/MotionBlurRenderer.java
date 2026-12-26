package diadlo.renderengine.postfx;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;
import diadlo.module.impl.visuals.MotionBlur;
import diadlo.renderengine.render.pipeline.MotionBlurPipeline;

public final class MotionBlurRenderer {
    private MotionBlurPipeline pipeline;
    private GpuTexture output;
    private GpuTextureView outputView;
    private ClientWorld world;
    private int width, height;
    private long time;
    private float yaw, pitch, velocityX, velocityY;
    public void render(MinecraftClient mc) {
        float strength=MotionBlur.amount();
        if (strength<=0 || mc.world==null || mc.player==null || mc.currentScreen!=null) {
            close(); return;
        }
        var fb=mc.getFramebuffer();
        if (fb==null || fb.getColorAttachment()==null || fb.textureWidth<=0 || fb.textureHeight<=0) return;
        if (width!=fb.textureWidth || height!=fb.textureHeight || world!=mc.world) {
            close(); width=fb.textureWidth; height=fb.textureHeight; world=mc.world;
            output=RenderSystem.getDevice().createTexture(()->"diadlo:motion_blur_output",
                GpuTexture.USAGE_COPY_SRC | GpuTexture.USAGE_COPY_DST
                | GpuTexture.USAGE_TEXTURE_BINDING | GpuTexture.USAGE_RENDER_ATTACHMENT,
                TextureFormat.RGBA8,width,height,1,1);
            outputView=RenderSystem.getDevice().createTextureView(output);
        }
        float nextYaw=mc.gameRenderer.getCamera().getYaw();
        float nextPitch=mc.gameRenderer.getCamera().getPitch();
        long now=System.nanoTime();
        double dt=(now-time)/1.0e9;
        float dx=MathHelper.wrapDegrees(nextYaw-yaw), dy=nextPitch-pitch;
        if(time!=0 && dt>0 && dt<0.25 && Math.abs(dx)<45 && Math.abs(dy)<45) {
            float response=(float)(1-Math.exp(-dt/0.04));
            velocityX+=(dx/(float)dt-velocityX)*response;
            velocityY+=(dy/(float)dt-velocityY)*response;
            // Fixed exposure, bounded kernel: no previous-frame accumulation or feedback.
            float shiftX=MathHelper.clamp(velocityX/12000F*strength,-0.025F,0.025F);
            float shiftY=MathHelper.clamp(-velocityY/12000F*strength,-0.025F,0.025F);
            if(Math.abs(shiftX)+Math.abs(shiftY)>0.00005F) {
                if(pipeline==null) pipeline=new MotionBlurPipeline();
                pipeline.apply(outputView,fb.getColorAttachmentView(),shiftX,shiftY);
                RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(
                    output,fb.getColorAttachment(),0,0,0,0,0,width,height);
            }
        } else velocityX=velocityY=0;
        yaw=nextYaw; pitch=nextPitch; time=now;
    }
    public void close() {
        if(outputView!=null) { outputView.close(); outputView=null; }
        if(output!=null) { output.close(); output=null; }
        if(pipeline!=null) { pipeline.close(); pipeline=null; }
        world=null; width=height=0; time=0; velocityX=velocityY=0;
    }
}
