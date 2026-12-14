package geometry2d;

import geometry2d.Figure;
import exceptions.InvalidShapeParameterException;

public class Circle implements Figure {
    private final double radius;
    private static final long serialVersionUID = 1L;

    public Circle(double radius) {
        if (!Double.isFinite(radius) || radius <= 0) {
            throw new InvalidShapeParameterException(
                    "radius: значение должно быть положительным конечным числом, получено: " + radius
            );
        }

        this.radius = radius;
    }

    @Override
    public double area() {
        return Math.PI * radius * radius;
    }

    @Override
    public double perimeter() {
        return 2 * Math.PI * radius;
    }

    public double getRadius() {
        return radius;
    }

    @Override
    public String toString() {
        return "Circle{" +
                "radius=" + radius +
                '}';
    }
}
