import exceptions.InvalidShapeParameterException;
import geometry2d.Circle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class CircleTest {
    private static final double EPS = 1e-6;

    @Test
    void testAreaAndPerimeter() {
        Circle c1 = new Circle(1.0);
        assertEquals(Math.PI, c1.area(), EPS);
        assertEquals(2 * Math.PI, c1.perimeter(), EPS);

        Circle c2 = new Circle(2.5);
        assertEquals(Math.PI * 6.25, c2.area(), EPS);
        assertEquals(2 * Math.PI * 2.5, c2.perimeter(), EPS);
    }

    @Test
    void testValidConstructorAndGetter() {
        Circle circle = new Circle(4.2);
        assertEquals(4.2, circle.getRadius(), EPS);
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -0.001, -5.0, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void testInvalidRadiusThrowsException(double invalidRadius) {
        assertThrows(InvalidShapeParameterException.class, () -> new Circle(invalidRadius));
    }

    @Test
    void testToStringContainsTypeAndRadius() {
        Circle circle = new Circle(3.5);
        String str = circle.toString();
        assertTrue(str.contains("Circle"), "toString должен содержать тип Circle");
        assertTrue(str.contains("3.5"), "toString должен содержать значение радиуса");
    }
}
