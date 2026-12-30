package io.github.alexf6.homestead.block;

import io.github.alexf6.homestead.core.SofaShapeCalculator.SofaShape;
import java.util.Locale;
import net.minecraft.util.StringRepresentable;

/**
 * {@link SofaShape} como valor de propiedad de bloque. Tiene exactamente las mismas constantes y en el
 * mismo orden; una prueba lo comprueba, así que añadir una forma obliga a añadirla aquí también.
 */
public enum SofaShapeState implements StringRepresentable {
    SINGLE(SofaShape.SINGLE),
    STRAIGHT(SofaShape.STRAIGHT),
    END_LEFT(SofaShape.END_LEFT),
    END_RIGHT(SofaShape.END_RIGHT),
    INNER_LEFT(SofaShape.INNER_LEFT),
    INNER_RIGHT(SofaShape.INNER_RIGHT),
    OUTER_LEFT(SofaShape.OUTER_LEFT),
    OUTER_RIGHT(SofaShape.OUTER_RIGHT);

    private final SofaShape shape;

    SofaShapeState(SofaShape shape) {
        this.shape = shape;
    }

    public SofaShape shape() {
        return shape;
    }

    public static SofaShapeState of(SofaShape shape) {
        return values()[shape.ordinal()];
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
