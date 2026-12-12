package edu.course.lab03.app;

import edu.course.lab03.exceptions.InvalidFileFormatException;
import edu.course.lab03.exceptions.InvalidShapeParameterException;
import edu.course.lab03.geometry2d.Figure;
import edu.course.lab03.geometry3d.Cylinder;
import edu.course.lab03.storage.BinaryFigureStorage;
import edu.course.lab03.storage.FigureStorage;
import edu.course.lab03.storage.TextFigureStorage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            // 1. Получаем пути к файлам из аргументов или с клавиатуры
            Path inputTextPath;
            Path outputBinaryPath;

            if (args.length >= 2) {
                inputTextPath = Path.of(args[0]);
                outputBinaryPath = Path.of(args[1]);
            } else {
                System.out.print("Введите путь к входному текстовому файлу (Пиши Data/figures.txt): ");
                inputTextPath = Path.of(scanner.nextLine().trim());

                System.out.print("Введите путь к выходному бинарному файлу (Пиши Data/figures.bin): ");
                outputBinaryPath = Path.of(scanner.nextLine().trim());
            }

            // Работаем с хранилищами строго через интерфейс FigureStorage
            FigureStorage textStorage = new TextFigureStorage();
            FigureStorage binaryStorage = new BinaryFigureStorage();

            // 2. Читаем список фигур из текстового файла
            List<Figure> figures = textStorage.read(inputTextPath);
            System.out.println("\nУспешно прочитано фигур: " + figures.size());

            // 3. Выводим тип, параметры, площадь и периметр каждой фигуры через Figure
            for (Figure figure : figures) {
                System.out.printf(
                        "%s | Площадь: %.2f | Периметр: %.2f%n",
                        figure, figure.area(), figure.perimetr()
                );
            }

            // 4. Случайный выбор основания и создание цилиндра
            if (figures.isEmpty()) {
                System.out.println("\nСписок фигур пуст — создание цилиндра пропущено.");
            } else {
                Random random = new Random();
                Figure randomBase = figures.get(random.nextInt(figures.size()));

                System.out.print("\nВведите высоту цилиндра: ");
                // Заменяем запятую на точку, если пользователь введёт дробное число через запятую
                String heightInput = scanner.nextLine().trim().replace(',', '.');
                double height = Double.parseDouble(heightInput);

                Cylinder cylinder = new Cylinder(randomBase, height);
                System.out.printf(
                        "Создан цилиндр -> Основание: %s | Высота: %.2f | Объём: %.2f%n",
                        cylinder.getBase(), cylinder.getHeight(), cylinder.volume()
                );
            }

            // 5. Сохраняем прочитанный список в бинарный файл через сериализацию
            binaryStorage.write(outputBinaryPath, figures);
            System.out.println("\nСписок успешно сохранён в бинарный файл: " + outputBinaryPath);

        } catch (InvalidPathException e) {
            System.err.println("Некорректный путь к файлу: " + e.getMessage());
        } catch (InvalidFileFormatException e) {
            System.err.println("Ошибка формата файла: " + e.getMessage());
            if (e.getCause() != null) {
                System.err.println("Исходная причина: " + e.getCause());
            }
        } catch (IOException e) {
            System.err.println("Ошибка ввода-вывода при работе с файлом: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.err.println("Класс не найден при десериализации: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Ошибка: высота цилиндра должна быть корректным числом.");
        } catch (InvalidShapeParameterException e) {
            System.err.println("Ошибка параметров фигуры: " + e.getMessage());
        }
    }
}

