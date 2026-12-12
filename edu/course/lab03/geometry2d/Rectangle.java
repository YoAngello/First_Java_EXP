package edu.course.lab03.geometry2d;

import edu.course.lab03.exceptions.InvalidShapeParameterException;

public class Rectangle implements Figure{
    private final double  length;
    private final double wight;
    private static final long serialVersionUID = 1L;

    public Rectangle(double length, double wight) {
        if (!Double.isFinite(length) || length <= 0) {
            throw new InvalidShapeParameterException(
                    "length: значение должно быть положительным конечным числом, получено: " + length
            );
        }
        if (!Double.isFinite(wight) || wight <= 0) {
            throw new InvalidShapeParameterException(
                    "width: значение должно быть положительным конечным числом, получено: " + wight
            );
        }

        this.length = length;
        this.wight = wight;
    }

    public double getLength() {
        return length;
    }

    public double getWight() {
        return wight;
    }

    @Override
    public double area() {
        return wight * length;
    }

    @Override
    public double perimetr() {
        return 2 * wight + 2 * length;
    }

    @Override
    public String toString() {
        return "Rectangle{" +
                "length=" + length +
                ", wight=" + wight +
                '}';
    }
}
