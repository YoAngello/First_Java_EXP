package edu.course.lab03.geometry3d;

import edu.course.lab03.exceptions.InvalidShapeParameterException;
import edu.course.lab03.geometry2d.Figure;
import java.io.Serializable;

public class Cylinder implements Serializable {
    private final Figure base;
    private final double height;
    private static final long serialVersionUID = 1L;

    public Cylinder(Figure base, double height) {
        if (base == null) {
            throw new InvalidShapeParameterException("base: основание цилиндра не может быть null");
        }
        if (!Double.isFinite(height) || height <= 0) {
            throw new InvalidShapeParameterException("height: высота должна быть положительным конечным числом, получено: " + height);
        }
        //
        this.base = base;
        this.height = height;
    }

    public Figure getBase() {
        return base;
    }

    public double getHeight() {
        return height;
    }

    public double volume() {
        return base.area() * height;
    }

    @Override
    public String toString() {
        return "Cylinder{" +
                "base=" + base +
                ", height=" + height +
                '}';
    }
}
