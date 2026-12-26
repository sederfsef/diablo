package diadlo.utils.render.world;

import com.mojang.blaze3d.systems.RenderPass;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.Objects;
import java.util.function.Consumer;

@Environment(EnvType.CLIENT)
public interface MoreMultiPhase {
    Object withRenderPassSetup(Consumer<RenderPass> var1);

    static MoreMultiPhase cast(Object multiPhase) {
        Objects.requireNonNull(multiPhase, "multiPhase");
        return (MoreMultiPhase) multiPhase;
    }
}
