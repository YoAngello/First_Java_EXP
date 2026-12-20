package shapesapp;

import geometry2d.Circle;
import geometry2d.Figure;
import geometry2d.Rectangle;
import javafx.fxml.FXML;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;

import java.util.Random;

public class ShapesController {

    @FXML
    private Pane canvasPane;

    private final Random random = new Random();

    @FXML
    public void initialize() {
        javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle();
        clip.widthProperty().bind(canvasPane.widthProperty());
        clip.heightProperty().bind(canvasPane.heightProperty());
        canvasPane.setClip(clip);
    }

    @FXML
    private void onAddCircle() {
        double radius = 20 + random.nextDouble() * 45; // от 20 до 65
        Figure circle = new Circle(radius);
        addFigureToCanvas(circle);
    }

    @FXML
    private void onAddRectangle() {
        double width = 30 + random.nextDouble() * 80;
        double height = 30 + random.nextDouble() * 80;
        Figure rectangle = new Rectangle(width, height);
        addFigureToCanvas(rectangle);
    }

    @FXML
    private void onClearCanvas() {
        canvasPane.getChildren().clear();
    }

    private void addFigureToCanvas(Figure figure) {
        double paneWidth = canvasPane.getWidth() > 0 ? canvasPane.getWidth() : 600;
        double paneHeight = canvasPane.getHeight() > 0 ? canvasPane.getHeight() : 400;

        // Случайные координаты внутри холста с небольшим отступом от краёв
        double x = 50 + random.nextDouble() * Math.max(10, paneWidth - 120);
        double y = 50 + random.nextDouble() * Math.max(10, paneHeight - 120);

        Shape shape = figure.toJavaFxShape(x, y, getRandomColor());
        enableMouseInteractions(shape);

        canvasPane.getChildren().add(shape);
    }

    private void enableMouseInteractions(Shape shape) {
        // Храним смещение курсора при захвате фигуры
        final double[] dragDelta = new double[2];

        shape.setOnMousePressed(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                // Левая кнопка: поднимаем фигуру на передний план (ось Z)
                shape.toFront();

                // Запоминаем разницу между текущим сдвигом фигуры и координатой мыши
                dragDelta[0] = shape.getTranslateX() - event.getSceneX();
                dragDelta[1] = shape.getTranslateY() - event.getSceneY();
            } else if (event.getButton() == MouseButton.SECONDARY) {
                // Правая кнопка: меняем цвет на случайный
                shape.setFill(getRandomColor());
            }
        });

        shape.setOnMouseDragged(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                shape.setTranslateX(event.getSceneX() + dragDelta[0]);
                shape.setTranslateY(event.getSceneY() + dragDelta[1]);
            }
        });
    }

    private Color getRandomColor() {
        return Color.color(random.nextDouble(), random.nextDouble(), random.nextDouble());
    }
}
