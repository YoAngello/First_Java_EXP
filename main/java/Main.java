
import classes.Book;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.*;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class Main {
    public static void main(String[] args) {
        DatabaseManager.initDatabase("init.sql");
        //1
        //getStydyMysicTable();
        //2
        //getStydyMysicTableNotMNotT();
        //3
        //InsertFavoriteMusic();
        //4
        //LibraryImporter.importFromJson("books.json");
        //5
        //printBooksSortedByYear();
        //6
        //printBooksBefore2000();
        //7
        //addAndPrintMyVisitorWithBooks();
        //8
        dropLibraryTables();

    }

    private static void getStydyMysicTable() {
        String sql = "SELECT id, name FROM study.music";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                System.out.println(id + " | " + name);
            }

        } catch (SQLException e) {
            System.err.println("Ошибка при чтении таблицы: " + e.getMessage());
        }

    }

    private static void getStydyMysicTableNotMNotT() {
        String sql1 = """
                SELECT id, name 
                FROM study.music 
                WHERE LOWER(name) NOT LIKE '%m%' 
                  AND LOWER(name) NOT LIKE '%t%'
                """;

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql1)) {

            while (rs.next()) {
                System.out.println(rs.getInt("id") + " | " + rs.getString("name"));
            }

        } catch (SQLException e) {
            System.err.println("Ошибка при чтении таблицы: " + e.getMessage());
        }
    }

    private static void InsertFavoriteMusic(){
        String sql = "INSERT INTO study.music (id, name) VALUES (?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Подставляем значения вместо знаков вопроса (нумерация начинается с 1)
            pstmt.setInt(1, 21);
            pstmt.setString(2, "KokoroToIuNaNoFukakai");

            // Выполняем запрос и получаем количество добавленных строк
            int rowsInserted = pstmt.executeUpdate();
            System.out.println("Добавлено записей: " + rowsInserted);

        } catch (SQLException e) {
            System.err.println("Ошибка при вставке: " + e.getMessage());
        }
    }

    private static void printBooksSortedByYear() {
        String sql = "SELECT id, name, author, publishing_year, isbn, publisher FROM study.books ORDER BY publishing_year ASC";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                System.out.printf("%d | %s — %s (%d)%n",
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("author"),
                        rs.getInt("publishing_year"));
            }

        } catch (SQLException e) {
            System.err.println("Ошибка при сортировке книг: " + e.getMessage());
        }
    }

    private static void printBooksBefore2000() {
        String sql = "SELECT id, name, author, publishing_year FROM study.books WHERE publishing_year < 2000";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("Книги, изданные до 2000 года");
            while (rs.next()) {
                System.out.printf("%d | %s — %s (%d)%n",
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("author"),
                        rs.getInt("publishing_year"));
            }

        } catch (SQLException e) {
            System.err.println("Ошибка при выборке книг: " + e.getMessage());
        }
    }

    private static void addAndPrintMyVisitorWithBooks() {
        String myPhone = "+7-800-535-35-35";

        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);

            try {
                int myVisitorId;
                try (PreparedStatement check = conn.prepareStatement("SELECT id FROM study.visitors WHERE phone = ?")) {
                    check.setString(1, myPhone);
                    ResultSet rs = check.executeQuery();
                    if (rs.next()) {
                        myVisitorId = rs.getInt("id");
                    } else {
                        String insertVisitor = "INSERT INTO study.visitors (name, surname, phone, subscribed) VALUES (?, ?, ?, ?)";
                        try (PreparedStatement ps = conn.prepareStatement(insertVisitor, Statement.RETURN_GENERATED_KEYS)) {
                            ps.setString(1, "Иван");
                            ps.setString(2, "Иванов");
                            ps.setString(3, myPhone);
                            ps.setBoolean(4, true);
                            ps.executeUpdate();
                            ResultSet keys = ps.getGeneratedKeys();
                            keys.next();
                            myVisitorId = keys.getInt(1);
                        }
                    }
                }

                List<Book> myBooks = List.of(
                        new Book() {{ setName("Мастер и Маргарита"); setAuthor("Михаил Булгаков"); setPublishingYear(1967); setIsbn("978-5-17-090630-7"); setPublisher("АСТ"); }},
                        new Book() {{ setName("1984"); setAuthor("Джордж Оруэлл"); setPublishingYear(1949); setIsbn("978-5-17-080115-2"); setPublisher("АСТ"); }}
                );

                for (Book book : myBooks) {
                    int bookId;
                    try (PreparedStatement checkBook = conn.prepareStatement("SELECT id FROM study.books WHERE isbn = ?")) {
                        checkBook.setString(1, book.getIsbn());
                        ResultSet rs = checkBook.executeQuery();
                        if (rs.next()) {
                            bookId = rs.getInt("id");
                        } else {
                            String insertBook = "INSERT INTO study.books (name, author, publishing_year, isbn, publisher) VALUES (?, ?, ?, ?, ?)";
                            try (PreparedStatement ps = conn.prepareStatement(insertBook, Statement.RETURN_GENERATED_KEYS)) {
                                ps.setString(1, book.getName());
                                ps.setString(2, book.getAuthor());
                                ps.setInt(3, book.getPublishingYear());
                                ps.setString(4, book.getIsbn());
                                ps.setString(5, book.getPublisher());
                                ps.executeUpdate();
                                ResultSet keys = ps.getGeneratedKeys();
                                keys.next();
                                bookId = keys.getInt(1);
                            }
                        }
                    }

                    try (PreparedStatement link = conn.prepareStatement(
                            "MERGE INTO study.visitor_books (visitor_id, book_id) KEY (visitor_id, book_id) VALUES (?, ?)")) {
                        link.setInt(1, myVisitorId);
                        link.setInt(2, bookId);
                        link.executeUpdate();
                    }
                }

                conn.commit();

                String selectJoined = """
                    SELECT v.name AS v_name, v.surname, v.phone, b.name AS b_name, b.author, b.publishing_year
                    FROM study.visitors v
                    JOIN study.visitor_books vb ON v.id = vb.visitor_id
                    JOIN study.books b ON b.id = vb.book_id
                    WHERE v.phone = ?
                    """;

                System.out.println("\n--- Добавленный посетитель и его книги ---");
                try (PreparedStatement ps = conn.prepareStatement(selectJoined)) {
                    ps.setString(1, myPhone);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            System.out.printf("%s %s (%s) -> %s — %s (%d)%n",
                                    rs.getString("v_name"),
                                    rs.getString("surname"),
                                    rs.getString("phone"),
                                    rs.getString("b_name"),
                                    rs.getString("author"),
                                    rs.getInt("publishing_year"));
                        }
                    }
                }

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.err.println("Ошибка при добавлении/чтении данных: " + e.getMessage());
        }
    }

    private static void dropLibraryTables() {
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("DROP TABLE IF EXISTS study.visitor_books");
            stmt.execute("DROP TABLE IF EXISTS study.books");
            stmt.execute("DROP TABLE IF EXISTS study.visitors");

            System.out.println("Таблицы посетителей и книг успешно удалены.");

        } catch (SQLException e) {
            System.err.println("Ошибка при удалении таблиц: " + e.getMessage());
        }
    }


}

