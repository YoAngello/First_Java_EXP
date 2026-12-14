import exceptions.InvalidShapeParameterException;
import geometry2d.Circle;
import geometry2d.Figure;
import geometry2d.Rectangle;
import geometry3d.Cylinder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class CylinderTest {
    private static final double EPS = 1e-6;

    @Test
    void testVolumeWithDifferentBasesAndHeights() {
        // Цилиндр с круглым основанием (r = 2, h = 5 -> V = pi * 4 * 5)
        Figure circleBase = new Circle(2.0);
        Cylinder c1 = new Cylinder(circleBase, 5.0);
        assertEquals(Math.PI * 4.0 * 5.0, c1.volume(), EPS);

        // Цилиндр с прямоугольным основанием (3 x 4, h = 10 -> V = 12 * 10 = 120)
        Figure rectBase = new Rectangle(3.0, 4.0);
        Cylinder c2 = new Cylinder(rectBase, 10.0);
        assertEquals(120.0, c2.volume(), EPS);
    }

    @Test
    void testValidConstructorAndGetters() {
        Figure base = new Circle(3.0);
        Cylinder cylinder = new Cylinder(base, 7.5);

        // assertSame проверяет, что геттер вернул именно переданный объект-основание
        assertSame(base, cylinder.getBase());
        assertEquals(7.5, cylinder.getHeight(), EPS);
    }

    @Test
    void testNullBaseThrowsException() {
        assertThrows(InvalidShapeParameterException.class, () -> new Cylinder(null, 5.0));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -2.5, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void testInvalidHeightThrowsException(double invalidHeight) {
        Figure validBase = new Circle(2.0);
        assertThrows(InvalidShapeParameterException.class, () -> new Cylinder(validBase, invalidHeight));
    }

    @Test
    void testToStringContainsTypeBaseAndHeight() {
        Figure base = new Rectangle(2.0, 4.0);
        Cylinder cylinder = new Cylinder(base, 9.0);
        String str = cylinder.toString();

        assertTrue(str.contains("Cylinder"), "toString должен содержать тип Cylinder");
        assertTrue(str.contains("Rectangle"), "toString должен содержать описание основания");
        assertTrue(str.contains("9.0"), "toString должен содержать высоту");
    }
}
