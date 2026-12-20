package geometry2d;

import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;

public interface Figure {
    double area();
    double perimeter();

    Shape toJavaFxShape(double x, double y, Color color);
}
