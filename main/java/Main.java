import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.Locale.filter;


public class Main {
    public static void main(String[] args) throws IOException {
        List<Visitor> visitors = getVisitorList();
        List<Book> books;

        int countVisitors = visitors.size();
        books = getBooks(visitors);
        //1
        System.out.println(countVisitors);
        //2
        System.out.println(books);
        //3
        System.out.println(sortedByYear(books));
        //4
        System.out.println(LoversJaneAustern(visitors,books));
        //5
        System.out.println(MaxCountFavoredBooks(visitors));
        //6
        CAMCA(visitors);
    }

    private static List<Visitor> getVisitorList() throws IOException {
        Gson gson = new Gson();
        Type listType = new TypeToken<List<Visitor>>() {
        }.getType();

        List<Visitor> visitors;
        List<Book> books;
        try (Reader reader = Files.newBufferedReader(Path.of("src/main/resources/books.json"), StandardCharsets.UTF_8)) {
            visitors = gson.fromJson(reader, listType);

        }
        int countVisitors = visitors.size();
        return visitors;
    }

    private static List<Book> getBooks(List<Visitor> visitors) {
        //Тут Можно Было Генерить методы в мейне......................................................................................................................................................................................................................................................
        List<Book> books;
        books = visitors.stream().flatMap(visitor -> visitor.getFavoriteBooks().stream())
                .distinct().toList();
        //System.out.println(books);
        return books;
    }

    public static void CAMCA(List<Visitor> visitors){
        double averageBooks = visitors.stream()
                .mapToInt(visitor -> visitor.getFavoriteBooks().size())
                .average()
                .orElse(0.0);

        Map<String, List<Visitor>> groupedVisitors = visitors.stream()
                .filter(Visitor::isSubscribed)
                .collect(Collectors.groupingBy(visitor -> {
                    int count = visitor.getFavoriteBooks().size();
                    if (count > averageBooks) {
                        return "you are a bookworm";
                    } else if (count < averageBooks) {
                        return "read more";
                    } else {
                        return "fine";
                    }
                }));

        List<SmsMessage> smsMessages = groupedVisitors.entrySet().stream()
                .flatMap(entry -> entry.getValue().stream()
                        .map(visitor -> new SmsMessage(visitor.getPhone(), entry.getKey())))
                .toList();

        smsMessages.forEach(System.out::println);
    }
    public static int MaxCountFavoredBooks(List<Visitor> visitors){
        return visitors.stream().mapToInt(visitor -> visitor.getFavoriteBooks().size()).max().orElse(0);
    }
    public static List<Visitor> LoversJaneAustern(List<Visitor> visitors, List<Book> books){
        return visitors.stream()
                .filter(visitor -> visitor
                        .getFavoriteBooks()
                        .stream()
                        .anyMatch(book -> "Jane Austen".equals(book.getAuthor())))
                .toList();
    }
    public static List<Book> sortedByYear(List<Book> books){
        return books.stream().sorted(Comparator.comparing(Book::getPublishingYear))
                .toList();
    }

}
