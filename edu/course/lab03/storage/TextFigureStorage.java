package edu.course.lab03.storage;

import edu.course.lab03.exceptions.InvalidFileFormatException;
import edu.course.lab03.exceptions.InvalidShapeParameterException;
import edu.course.lab03.geometry2d.Circle;
import edu.course.lab03.geometry2d.Figure;
import edu.course.lab03.geometry2d.Rectangle;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TextFigureStorage implements FigureStorage{
    private static final String Delimiter = ";";

    private Figure parseLine(String line, int lineNumber) throws InvalidFileFormatException{
        String[] parts = line.split(Delimiter, -1);
        String type = parts[0].trim().toUpperCase();

        try{
            switch (type) {
                case "CIRCLE":
                    if (parts.length != 2) {
                        throw new InvalidFileFormatException(
                                "Строка " + lineNumber + ": для CIRCLE ожидается 1 параметр, получено " + (parts.length - 1)
                        );
                    }
                    double radius = Double.parseDouble(parts[1].trim());
                    return new Circle(radius);

                case "RECTANGLE":
                    if (parts.length != 3) {
                        throw new InvalidFileFormatException(
                                "Строка " + lineNumber + ": для RECTANGLE ожидается 2 параметра, получено " + (parts.length - 1)
                        );
                    }
                    double width = Double.parseDouble(parts[1].trim());
                    double height = Double.parseDouble(parts[2].trim());
                    return new Rectangle(width, height);

                default:
                    throw new InvalidFileFormatException(
                            "Строка " + lineNumber + ": неизвестный тип фигуры '" + parts[0] + "'"
                    );
            }
        } catch (NumberFormatException e) {
            throw new InvalidFileFormatException(
                    "Строка " + lineNumber + ": некорректный формат числа", e
            );
        } catch (InvalidShapeParameterException e) {
            throw new InvalidFileFormatException(
                    "Строка " + lineNumber + ": некорректные параметры фигуры (" + e.getMessage() + ")", e
            );
        }

    }

    @Override
    public List<Figure> read(Path path) throws IOException, ClassCastException, InvalidFileFormatException {
        List<Figure> figures = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)){
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue; // пустые строки игнорируем
                }

                figures.add(parseLine(trimmed, lineNumber));
            }
        }
        return figures;
    }

    @Override
    public void write(Path path, List<Figure> figures) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            for (Figure figure : figures) {
                if (figure instanceof Circle c) {
                    writer.write("CIRCLE" + Delimiter + c.getRadius());
                } else if (figure instanceof Rectangle r) {
                    writer.write("RECTANGLE" + Delimiter + r.getLength() + Delimiter + r.getWight());
                } else {
                    throw new IllegalArgumentException("Неподдерживаемый тип фигуры: " + figure.getClass().getName());
                }
                writer.newLine();
            }
        }

    }
}
