package diadlo.module.impl.misc.autowarden;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
@FunctionalInterface
interface SegmentBoxPredicate { boolean test(Vec3d start, Vec3d end, Box bounds); }
