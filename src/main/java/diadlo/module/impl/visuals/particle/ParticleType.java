package diadlo.module.impl.visuals.particle;

import net.minecraft.util.Identifier;

public enum ParticleType {
    BLOOM("bloom", "Свечение"),
    STAR("star", "Звёзды"),
    SNOW("snowflake", "Снежинки"),
    HEART("heart", "Сердечки"),
    DOLLAR("dollar", "Доллары"),
    TRIANGLE("triangle", "Треугольники"),
    GENSHIN("genshin", "Геншин"),
    SAKURA("sakura", "Сакура"),
    CROWN("crown", "Короны"),
    CUBEBLAST1("cubeblast1", "Взрыв кубиков"),
    LINE("line", "Линии"),
    LIGHTNING("lightning", "Молнии"),
    RHOMBUS("rhombus", "Ромбы"),
    CROSS("cross", "Кресты"),
    CUBES("cubes", "Кубы", true);

    private final String name;
    private final String renderName;
    private final Identifier texture;
    private final boolean isCube;

    private ParticleType(String name, String renderName) {
        this(name, renderName, false);
    }

    private ParticleType(String name, String renderName, boolean isCube) {
        this.name = name;
        this.renderName = renderName;
        this.isCube = isCube;
        this.texture = isCube ? null : Identifier.of("diadlo", "images/world/pt/" + name + ".png");
    }

    public String getName() {
        return this.name;
    }

    public String getRenderName() {
        return this.renderName;
    }

    public Identifier getTexture() {
        return this.texture;
    }

    public boolean isCube() {
        return this.isCube;
    }
}
