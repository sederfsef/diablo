package diadlo.module.api;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
@Environment(EnvType.CLIENT)
public @interface IModule {
    String name();

    String description() default "У модуля нет описания";

    Category category();

    int bind() default -1;
}
