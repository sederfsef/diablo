package diadlo.module.impl.misc.autowarden;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Load;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Unload;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.chunk.WorldChunk;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class LoadedChunkIndex {
    private static final Object loadedChunks;
    private static Object level;
    private static int revision;

    private LoadedChunkIndex() {}

    public static void initialize() {
        initializeBody();
    }

    public static int revision() {
        return revisionBody();
    }

    public static List chunks(ClientWorld var0) {
        return (List) chunksBody(var0);
    }

    public static List blockEntities(ClientWorld level) {
        return (List) blockEntitiesBody(level);
    }

    private static void onChunkLoad(ClientWorld level, WorldChunk chunk) {
        onChunkLoadBody(level, chunk);
    }

    // $VF: synthetic method
    private static void lambda$initialize$0(ClientWorld var0, WorldChunk var1) {
        $vm$d5da7a48224c2477(var0, var1);
    }

    // $VF: synthetic method
    private static Load 艖責剭() {
        return $vm$lambdaFactory$1030();
    }

    // $VF: synthetic method
    private static Unload 岒蕟棖() {
        return $vm$lambdaFactory$1031();
    }

    static {
        ClassInitialization.ensureInitialized(LinkedHashSet.class);
        LinkedHashSet loadedChunks2 = new LinkedHashSet();
        loadedChunks = loadedChunks2;
    }

    public static Object chunksBody(Object var0) {
        Object level2 = level;
        Object var13;
        if (var0 == level2) {
            ClassInitialization.ensureInitialized(ArrayList.class);
            Object loadedChunks2 = loadedChunks;
            var13 = new ArrayList((Collection) loadedChunks2);
        } else {
            var13 = List.of();
        }

        return var13;
    }

    public static void $vm$d5da7a48224c2477(Object var0, Object var1) {
        if (((Set) loadedChunks).remove(var1)) {
            int revision2 = revision + 1;
            revision = revision2;
        }
    }

    public static Object blockEntitiesBody(Object var0) {
        Object level2 = level;
        if (var0 != level2) {
            return List.of();
        } else {
            ClassInitialization.ensureInitialized(ArrayList.class);
            ArrayList var13 = new ArrayList();

            Iterator var15 = ((Set) loadedChunks).iterator();

            while (true) {
                if (!var15.hasNext()) {
                    return var13;
                }

                Object var17 = var15.next();

                Collection var20 = ((Map) ((WorldChunk) var17).getBlockEntities()).values();
                var13.addAll(var20);
            }
        }
    }

    public static void initializeBody() {
        Event chunkLoad = ClientChunkEvents.CHUNK_LOAD;
        Load var10 = 艖責剭();
        chunkLoad.register(var10);
        Event chunkUnload = ClientChunkEvents.CHUNK_UNLOAD;
        Unload var12 = 岒蕟棖();
        chunkUnload.register(var12);
    }

    public static void onChunkLoadBody(Object var0, Object chunk) {
        if (level != var0) {
            ((Set) loadedChunks).clear();
            level = var0;
        }

        ((Set) loadedChunks).add(chunk);

        int revision2 = revision + 1;
        revision = revision2;
    }

    public static int revisionBody() {
        return revision;
    }

    public static Load $vm$lambdaFactory$1030() {
        return LoadedChunkIndex.RecoveredLambda1030.INSTANCE;
    }

    public static Unload $vm$lambdaFactory$1031() {
        return LoadedChunkIndex.RecoveredLambda1031.INSTANCE;
    }

    public static void $vm$access$1307(ClientWorld var0, WorldChunk var1) {
        onChunkLoad(var0, var1);
    }

    public static void $vm$access$1308(ClientWorld var0, WorldChunk var1) {
        lambda$initialize$0(var0, var1);
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1030 implements Load {
        public static final LoadedChunkIndex.RecoveredLambda1030 INSTANCE =
                new LoadedChunkIndex.RecoveredLambda1030();

        @Override
        public void onChunkLoad(ClientWorld var1, WorldChunk var2) {
            LoadedChunkIndex.$vm$access$1307(var1, var2);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1031 implements Unload {
        public static final LoadedChunkIndex.RecoveredLambda1031 INSTANCE =
                new LoadedChunkIndex.RecoveredLambda1031();

        @Override
        public void onChunkUnload(ClientWorld var1, WorldChunk var2) {
            LoadedChunkIndex.$vm$access$1308(var1, var2);
        }
    }
}
