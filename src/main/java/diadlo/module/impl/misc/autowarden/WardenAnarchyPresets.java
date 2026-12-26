package diadlo.module.impl.misc.autowarden;

import java.util.stream.IntStream;
import java.util.List;

public final class WardenAnarchyPresets {
    public static final List<Integer> ANARCHIES = IntStream.concat(
            IntStream.concat(IntStream.rangeClosed(101, 112), IntStream.rangeClosed(201, 230)),
            IntStream.concat(IntStream.rangeClosed(301, 322),
                    IntStream.concat(IntStream.rangeClosed(501, 513), IntStream.rangeClosed(901, 904))))
            .boxed().toList();
    private WardenAnarchyPresets() {}
}
