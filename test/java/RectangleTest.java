import exceptions.InvalidShapeParameterException;
import geometry2d.Rectangle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class RectangleTest {
    private static final double EPS = 1e-6;

    @Test
    void testSquareAreaAndPerimeter() {
        Rectangle square = new Rectangle(4.0, 4.0);
        assertEquals(16.0, square.area(), EPS);
        assertEquals(16.0, square.perimeter(), EPS);
    }

    @Test
    void testDifferentSidesAreaAndPerimeter() {
        Rectangle rect1 = new Rectangle(3.0, 5.0);
        assertEquals(15.0, rect1.area(), EPS);
        assertEquals(16.0, rect1.perimeter(), EPS);

        Rectangle rect2 = new Rectangle(2.5, 4.0);
        assertEquals(10.0, rect2.area(), EPS);
        assertEquals(13.0, rect2.perimeter(), EPS);
    }

    @Test
    void testValidConstructorAndGetters() {
        Rectangle rect = new Rectangle(6.5, 2.5);
        assertEquals(6.5, rect.getLength(), EPS);
        assertEquals(2.5, rect.getWigth(), EPS);
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void testInvalidFirstParameterThrowsException(double invalidLength) {
        assertThrows(InvalidShapeParameterException.class, () -> new Rectangle(invalidLength, 5.0));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void testInvalidSecondParameterThrowsException(double invalidWidth) {
        assertThrows(InvalidShapeParameterException.class, () -> new Rectangle(5.0, invalidWidth));
    }

    @Test
    void testToStringContainsTypeAndParameters() {
        Rectangle rect = new Rectangle(3.0, 7.5);
        String str = rect.toString();
        assertTrue(str.contains("Rectangle"), "toString должен содержать тип Rectangle");
        assertTrue(str.contains("3.0"), "toString должен содержать первую сторону");
        assertTrue(str.contains("7.5"), "toString должен содержать вторую сторону");
    }
}
