package edu.course.lab03.storage;

import edu.course.lab03.exceptions.InvalidFileFormatException;
import edu.course.lab03.geometry2d.Figure;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class BinaryFigureStorage implements FigureStorage{
    @Override
    public List<Figure> read(Path path) throws IOException, ClassNotFoundException, InvalidFileFormatException {
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(path))) {
            Object obj = ois.readObject();

            if (!(obj instanceof List<?> rawList)) {
                throw new InvalidFileFormatException("Файл не содержит список фигур");
            }

            List<Figure> figures = new ArrayList<>(rawList.size());
            for (Object item : rawList) {
                if (!(item instanceof Figure figure)) {
                    throw new InvalidFileFormatException("В списке обнаружен элемент, не являющийся фигурой");
                }
                figures.add(figure);
            }
            return figures;
        }
    }

    @Override
    public void write(Path path, List<Figure> figures) throws IOException {
        if (figures == null) {
            throw new IllegalArgumentException("Список фигур не может быть null");
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(path))) {
            // Оборачиваем в ArrayList, так как переданный List может быть несериализуемым (например, List.of())
            oos.writeObject(new ArrayList<>(figures));
        }
    }
}
