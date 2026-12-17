import Classes.Invoker;
import Classes.MyClass;
//CHORTICINA RABOTE
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.stream.Stream;

public class Main {
    public static void main(String[] args) {
        UdachiPriZapuske();
    }
    //№1
    private static void UdachiPriZapuske() {
        MyClass myClass = new MyClass();
        Invoker invoker = new Invoker();
        invoker.invokeAnnotatedMethods(myClass);
    }
    //№2
    private static void RabotaWithFailami() throws IOException {
        String surname = "Sotnicenko";
        String name = "Platon";
        Path rootDir = Path.of(surname);
        Path nameFile = rootDir.resolve(name);
        Path dir1 = rootDir.resolve("dir1");
        Path dir2 = dir1.resolve("dir2");
        Path dir3 = dir2.resolve("dir3");

        try {
            Files.createDirectories(rootDir);

            if (Files.notExists(nameFile)){
               Files.createFile(nameFile);
            }

            Files.createDirectories(dir3);
            Files.copy(nameFile, dir3.resolve(name), StandardCopyOption.REPLACE_EXISTING);

            Path file1 = dir1.resolve("file1");
            if (Files.notExists(file1)) {
                Files.createFile(file1);
            }

            Path file2 = dir2.resolve("file2");
            if (Files.notExists(file2)) {
                Files.createFile(file2);
            }

            System.out.println("Содержимое директории " + surname + ":");
            try (Stream<Path> walkStream = Files.walk(rootDir)) {
                walkStream.forEach(path -> {
                    String fileName = path.getFileName().toString();
                    if (Files.isDirectory(path)) {
                        System.out.println("D: " + fileName);
                    } else if (Files.isRegularFile(path)) {
                        System.out.println("F: " + fileName);
                    }
                });
            }

            try (Stream<Path> deleteStream = Files.walk(dir1)) {
                deleteStream
                        .sorted(Comparator.reverseOrder())
                        .forEach(path -> {
                            try {
                                Files.delete(path);
                            } catch (IOException e) {
                                System.err.println("Не удалось удалить " + path + ": " + e.getMessage());
                            }
                        });
            }
            System.out.println("\nДиректория dir1 успешно удалена.");

        } catch (IOException e) {
            System.err.println("Ошибка при работе с файловой системой: " + e.getMessage());
        }

    }
}
