package diadlo.module.impl.misc.autowarden;
import java.util.List;
public final class WardenTimerSmoke {
    public static void run() {
        var queue = new TickTaskScheduler();
        var actions = new StringBuilder();
        queue.enqueue(() -> actions.append("a"));
        queue.enqueue(() -> actions.append("b"));
        queue.tick();
        if (!"a".contentEquals(actions)) throw new AssertionError("first Warden task");
        queue.tick();
        if (!"ab".contentEquals(actions) || !queue.isEmpty()) throw new AssertionError("ordered Warden tasks");
        queue.enqueueAfter(() -> actions.append("x"), 4);
        queue.reset(); queue.tick();
        if (!"ab".contentEquals(actions)) throw new AssertionError("Warden task reset");
        var direction = LookRotation.between(net.minecraft.util.math.Vec3d.ZERO, new net.minecraft.util.math.Vec3d(0, 0, 2));
        if (direction.direction(0).distanceTo(new net.minecraft.util.math.Vec3d(0, 0, 1)) > 1e-5) throw new AssertionError("Warden look direction");
        var visited = new java.util.HashSet<net.minecraft.util.math.BlockPos>();
        if (!VoxelSegmentTraversal.allCellsMatch(new net.minecraft.util.math.Vec3d(.5, .5, .5), new net.minecraft.util.math.Vec3d(2.5, .5, .5), pos -> { visited.add(((net.minecraft.util.math.BlockPos) pos).toImmutable()); return true; }) || visited.size() != 3) throw new AssertionError("Warden voxel traversal");
        var box = new net.minecraft.util.math.Box(0, 0, 0, 1, 1, 1);
        var closest = InteractionPositionCandidates.closestPoint(box, new net.minecraft.util.math.Vec3d(2, .5, -.5));
        if (closest.distanceTo(new net.minecraft.util.math.Vec3d(1, .5, 0)) > 1e-8) throw new AssertionError("Warden nearest interaction point");
        var aim = new AimMotionEngine(new java.util.Random(1));
        var aimContext = new AimMotionEngine.Context(3, 0, 0, 0, 0, 0, 0);
        var turn = aim.step(1, 0, 0, 60, 20, .15F, aimContext);
        if (!Float.isFinite(turn.yaw()) || !Float.isFinite(turn.pitch()) || Math.abs(turn.pitch()) > 90) throw new AssertionError("Warden aim output");
        aim.reset();
        var opening = WardenTimerLabel.read(List.of("§aДо открытия: 2:05"));
        if (opening == null || opening.seconds() != 125 || opening.opened()) throw new AssertionError("opening");
        var closing = WardenTimerLabel.read(List.of("Сундук открыт", "Закроется через 1 минуту 12 секунд"));
        if (closing == null || !closing.opened() || closing.closingSeconds() != 72) throw new AssertionError("closing");
        if (WardenTimerLabel.read(List.of("Испытание 1:15")) != null) throw new AssertionError("trial");
        if (WardenAnarchyPresets.ANARCHIES.size() != 81 || !WardenAnarchyPresets.ANARCHIES.contains(215)) throw new AssertionError("presets");
        var world = new WardenWorldState();
        world.register_routes(215);
        if (WardenChestRoutes.ROUTES.size() != 34 || world.chests(215).size() != 34) throw new AssertionError("routes");
        var route = (WardenChestRoute) WardenChestRoutes.ROUTES.get(0);
        if (!route.equals(WardenChestRoutes.find(route.chest()))) throw new AssertionError("route lookup");
        var state = (WardenChestState) world.chests(215).get(route.chest());
        state.observeTimerLabel(opening);
        if (state.secondsUntilOpening() < 124 || state.secondsUntilOpening() > 127) throw new AssertionError("countdown");
        state.observeTimerLabel(closing);
        if (state.status != WardenChestStatus.ready) throw new AssertionError("open state");
        if (!WardenLootFilter.unwanted("cooked_porkchop") || !WardenLootFilter.unwanted("music_disc_cat") || WardenLootFilter.unwanted("shulker_spawn_egg") || WardenLootFilter.unwanted("diamond")) throw new AssertionError("loot filter");
        try {
            var dir = java.nio.file.Files.createTempDirectory("warden-store-");
            var file = dir.resolve("test.properties");
            var props = new java.util.Properties(); props.setProperty("home", "storage");
            AtomicProperties.store(file, props, "test");
            if (!"storage".equals(AtomicProperties.load(file).getProperty("home"))) throw new AssertionError("atomic persistence");
            java.nio.file.Files.delete(file); java.nio.file.Files.delete(dir);
        } catch (java.io.IOException e) { throw new AssertionError(e); }
        System.out.println("PASS: AutoWarden timer labels and anarchy presets");
    }
}
