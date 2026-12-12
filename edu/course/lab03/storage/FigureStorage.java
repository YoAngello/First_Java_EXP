package edu.course.lab03.storage;

import edu.course.lab03.exceptions.InvalidFileFormatException;
import edu.course.lab03.geometry2d.Figure;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface FigureStorage {
    //
    List<Figure> read(Path path) throws IOException, ClassCastException, InvalidFileFormatException, ClassNotFoundException;

    void write(Path path, List<Figure> figures) throws IOException;
}
