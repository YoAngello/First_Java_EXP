package geometry2d;

import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;

public class Rectangle implements Figure {
    private final double width;
    private final double height;

    public Rectangle(double width, double height) {
        if (width <= 0 || height <= 0) throw new IllegalArgumentException("Стороны должны быть > 0");
        this.width = width;
        this.height = height;
    }

    @Override
    public double area() { return width * height; }

    @Override
    public double perimeter() { return 2 * (width + height); }

    @Override
    public Shape toJavaFxShape(double x, double y, Color color) {
        javafx.scene.shape.Rectangle fxRect = new javafx.scene.shape.Rectangle(x, y, width, height);
        fxRect.setFill(color);
        fxRect.setStroke(Color.BLACK);
        return fxRect;
    }
}
