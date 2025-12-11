package lt.viko.ais.data;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Инициализация базы данных.
 * Берёт файл /schema.sql из classpath (src/main/resources)
 * и создаёт схему, но только если таблицы ещё не созданы.
 */
public class DbInitializer {

    private static final String SCHEMA_FILE = "/schema.sql";
    private static final String DB_FILE = "ais.db";

    public static void initialize() {
        try {

            //File dbFile = new File(DB_FILE);
            //if (dbFile.exists()) {
            //   dbFile.delete();
            //    System.out.println("Old database deleted.");
          //  }

            Connection conn = Database.getConnection();
            if (conn == null) {
                throw new RuntimeException("Cannot get database connection");
            }

            if (!isInitialized(conn)) {
                System.out.println("Initializing database from schema.sql...");
                executeSqlScript(conn, SCHEMA_FILE);
                System.out.println("Database initialized successfully!");
            } else {
                System.out.println("Database already initialized.");
            }

            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to initialize database", e);
        }
    }

    /**
     * Проверяем, инициализирована ли база.
     * Самый простой критерий – существует ли таблица users.
     */
    private static boolean isInitialized(Connection conn) {
        String sql = "SELECT name FROM sqlite_master WHERE type='table' AND name='users'";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next();
        } catch (SQLException e) {
            System.err.println("Failed to check if DB is initialized: " + e.getMessage());
            return false;
        }
    }

    /**
     * Выполнить все SQL-команды из файла.
     * Команды разделяются точкой с запятой ';'.
     */
    private static void executeSqlScript(Connection conn, String resourcePath) throws Exception {
        InputStream is = DbInitializer.class.getResourceAsStream(resourcePath);
        if (is == null) {
            throw new RuntimeException("SQL script not found: " + resourcePath);
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            StringBuilder sb = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.isEmpty() || line.startsWith("--")) {
                    continue;
                }

                sb.append(line).append(" ");

                if (line.endsWith(";")) {
                    String sql = sb.toString().trim();
                    sb.setLength(0);

                    if (sql.endsWith(";")) {
                        sql = sql.substring(0, sql.length() - 1);
                    }

                    try (Statement stmt = conn.createStatement()) {
                        stmt.executeUpdate(sql);
                    } catch (SQLException e) {
                        System.err.println("Error executing SQL: " + sql);
                        System.err.println("Error: " + e.getMessage());
                    }
                }
            }
        }
    }
}