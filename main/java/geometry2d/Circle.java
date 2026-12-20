package geometry2d;

import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;

public class Circle implements Figure {
    private final double radius;

    public Circle(double radius) {
        if (radius <= 0) throw new IllegalArgumentException("Радиус должен быть > 0");
        this.radius = radius;
    }

    @Override
    public double area() { return Math.PI * radius * radius; }

    @Override
    public double perimeter() { return 2 * Math.PI * radius; }

    @Override
    public Shape toJavaFxShape(double x, double y, Color color) {
        javafx.scene.shape.Circle fxCircle = new javafx.scene.shape.Circle(x, y, radius);
        fxCircle.setFill(color);
        fxCircle.setStroke(Color.BLACK); // тонкая обводка, чтобы фигуры не сливались
        return fxCircle;
    }
}
