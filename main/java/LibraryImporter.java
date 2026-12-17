import classes.Book;
import classes.Visitor;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class LibraryImporter {

    public static void importFromJson(String resourceFileName) {
        List<Visitor> visitors = readVisitorsFromJson(resourceFileName);

        try (Connection conn = DatabaseManager.getConnection()) {
            // Выключаем авто-коммит, чтобы вся загрузка прошла как одна транзакция
            conn.setAutoCommit(false);

            try {
                for (Visitor visitor : visitors) {
                    int visitorId = getOrInsertVisitor(conn, visitor);

                    if (visitor.getFavoriteBooks() != null) {
                        for (Book book : visitor.getFavoriteBooks()) {
                            int bookId = getOrInsertBook(conn, book);
                            linkVisitorAndBook(conn, visitorId, bookId);
                        }
                    }
                }

                // Фиксируем все изменения в базе разом
                conn.commit();
                System.out.println("Импорт данных из " + resourceFileName + " успешно завершён!");

            } catch (SQLException e) {
                // Если на любом этапе произошла ошибка — откатываем всё назад
                conn.rollback();
                throw new RuntimeException("Ошибка при импорте данных, транзакция отменена", e);
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка подключения к БД", e);
        }
    }

    // 1. Чтение списка посетителей из JSON в resources
    private static List<Visitor> readVisitorsFromJson(String fileName) {
        Gson gson = new Gson();
        Type listType = new TypeToken<List<Visitor>>() {}.getType();

        try (InputStream is = LibraryImporter.class.getClassLoader().getResourceAsStream(fileName)) {
            if (is == null) {
                throw new IllegalArgumentException("Файл не найден в resources: " + fileName);
            }
            try (Reader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
                return gson.fromJson(reader, listType);
            }
        } catch (Exception e) {
            throw new RuntimeException("Ошибка чтения JSON-файла: " + fileName, e);
        }
    }

    // 2. Поиск или вставка уникального посетителя (уникальность по phone)
    private static int getOrInsertVisitor(Connection conn, Visitor visitor) throws SQLException {
        String selectSql = "SELECT id FROM study.visitors WHERE phone = ?";
        try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
            selectStmt.setString(1, visitor.getPhone());
            try (ResultSet rs = selectStmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }

        String insertSql = "INSERT INTO study.visitors (name, surname, phone, subscribed) VALUES (?, ?, ?, ?)";
        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            insertStmt.setString(1, visitor.getName());
            insertStmt.setString(2, visitor.getSurname());
            insertStmt.setString(3, visitor.getPhone());
            insertStmt.setBoolean(4, visitor.isSubscribed());
            insertStmt.executeUpdate();

            try (ResultSet keys = insertStmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Не удалось получить ID для посетителя: " + visitor.getPhone());
    }

    // 3. Поиск или вставка уникальной книги (уникальность по isbn)
    private static int getOrInsertBook(Connection conn, Book book) throws SQLException {
        String selectSql = "SELECT id FROM study.books WHERE isbn = ?";
        try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
            selectStmt.setString(1, book.getIsbn());
            try (ResultSet rs = selectStmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }

        String insertSql = "INSERT INTO study.books (name, author, publishing_year, isbn, publisher) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            insertStmt.setString(1, book.getName());
            insertStmt.setString(2, book.getAuthor());
            insertStmt.setInt(3, book.getPublishingYear());
            insertStmt.setString(4, book.getIsbn());
            insertStmt.setString(5, book.getPublisher());
            insertStmt.executeUpdate();

            try (ResultSet keys = insertStmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Не удалось получить ID для книги: " + book.getIsbn());
    }

    // 4. Связывание посетителя и книги без дублей (синтаксис H2 MERGE)
    private static void linkVisitorAndBook(Connection conn, int visitorId, int bookId) throws SQLException {
        String mergeSql = "MERGE INTO study.visitor_books (visitor_id, book_id) KEY (visitor_id, book_id) VALUES (?, ?)";
        try (PreparedStatement mergeStmt = conn.prepareStatement(mergeSql)) {
            mergeStmt.setInt(1, visitorId);
            mergeStmt.setInt(2, bookId);
            mergeStmt.executeUpdate();
        }
    }
}
