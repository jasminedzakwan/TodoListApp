package todoapp.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * ============================================================
 * Class DatabaseConnection
 * ============================================================
 * Mengatur koneksi ke database SQLite menggunakan JDBC.
 * Menggunakan pola desain Singleton untuk memastikan hanya
 * ada satu instance koneksi database yang aktif pada satu waktu.
 * 
 * Database file: todolist.db (akan dibuat otomatis di direktori
 * tempat aplikasi dijalankan)
 * ============================================================
 */
public class DatabaseConnection {

    // URL koneksi ke database SQLite
    private static final String DB_URL = "jdbc:sqlite:todolist.db";

    // Instance koneksi tunggal (Singleton)
    private static Connection connection;

    /**
     * Private constructor untuk mencegah pembuatan instance dari luar.
     * Ini adalah bagian dari implementasi pola Singleton.
     */
    private DatabaseConnection() {
    }

    /**
     * Mendapatkan koneksi ke database SQLite.
     * Jika koneksi belum ada atau sudah tertutup, akan dibuat koneksi baru.
     * 
     * @return objek Connection ke database
     * @throws SQLException jika gagal membuat koneksi
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Memuat driver SQLite JDBC
                Class.forName("org.sqlite.JDBC");
            } catch (ClassNotFoundException e) {
                System.err.println("[ERROR] SQLite JDBC Driver tidak ditemukan!");
                System.err.println("Pastikan file sqlite-jdbc-*.jar ada di classpath.");
                throw new SQLException("Driver tidak ditemukan", e);
            }
            connection = DriverManager.getConnection(DB_URL);
        }
        return connection;
    }

    /**
     * Inisialisasi database: membuat tabel-tabel yang diperlukan
     * jika belum ada, dan menambahkan data user default.
     * Method ini dipanggil sekali saat aplikasi pertama kali dijalankan.
     */
    public static void initializeDatabase() {
        try {
            Connection conn = getConnection();
            Statement stmt = conn.createStatement();

            // Aktifkan foreign keys di SQLite
            stmt.execute("PRAGMA foreign_keys = ON");

            // ============================================================
            // Membuat Tabel 1: users
            // ============================================================
            String createUsersTable =
                "CREATE TABLE IF NOT EXISTS users (" +
                "    id_user  INTEGER PRIMARY KEY AUTOINCREMENT," +
                "    username TEXT    NOT NULL UNIQUE," +
                "    password TEXT    NOT NULL" +
                ")";
            stmt.execute(createUsersTable);
            System.out.println("[INFO] Tabel 'users' siap.");

            // ============================================================
            // Membuat Tabel 2: tasks
            // Foreign Key: id_user merujuk ke tabel users
            // ============================================================
            String createTasksTable =
                "CREATE TABLE IF NOT EXISTS tasks (" +
                "    id_task    INTEGER PRIMARY KEY AUTOINCREMENT," +
                "    id_user    INTEGER NOT NULL," +
                "    nama_tugas TEXT    NOT NULL," +
                "    kategori   TEXT    NOT NULL DEFAULT 'Lainnya'," +
                "    prioritas  TEXT    NOT NULL DEFAULT 'Sedang'," +
                "    deadline   TEXT    NOT NULL," +
                "    status     TEXT    NOT NULL DEFAULT 'Belum Mulai'," +
                "    tags       TEXT," +
                "    catatan    TEXT," +
                "    FOREIGN KEY (id_user) REFERENCES users(id_user) ON DELETE CASCADE" +
                ")";
            stmt.execute(createTasksTable);
            System.out.println("[INFO] Tabel 'tasks' siap.");

            // Insert user default untuk pengujian
            String insertDefaultUser =
                "INSERT OR IGNORE INTO users (username, password) VALUES ('admin', 'admin123')";
            stmt.execute(insertDefaultUser);
            System.out.println("[INFO] User default (admin/admin123) siap.");

            stmt.close();
            System.out.println("[INFO] Database berhasil diinisialisasi.");

        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal menginisialisasi database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Menutup koneksi database.
     * Sebaiknya dipanggil saat aplikasi akan ditutup.
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[INFO] Koneksi database ditutup.");
            }
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal menutup koneksi: " + e.getMessage());
        }
    }
}
