import org.h2.tools.RunScript;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseManager {
    private static final String URL = "jdbc:h2:./data/musicdb;AUTO_SERVER=TRUE";

    private static final String USER = "sa";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
    public static void initDatabase(String scriptName) {
        try (Connection conn = getConnection();
             InputStream is = DatabaseManager.class.getClassLoader().getResourceAsStream(scriptName)) {

            if (is == null) {
                throw new IllegalArgumentException("SQL-скрипт не найден в resources: " + scriptName);
            }

            try (Reader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
                RunScript.execute(conn, reader);
            }
        } catch (Exception e) {
            throw new RuntimeException("Ошибка при инициализации БД", e);
        }
    }
}
