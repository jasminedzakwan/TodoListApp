package todoapp.dao;

import todoapp.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================
 * KONSEP OOP: ABSTRACTION (Implementasi Interface)
 * ============================================================
 * Class UserDAO mengimplementasikan interface DatabaseOperations<User>.
 * 
 * Dengan kata kunci 'implements', class ini WAJIB menyediakan
 * implementasi konkret untuk SEMUA method abstrak yang didefinisikan
 * di interface DatabaseOperations, yaitu:
 * - tambahData(User user)
 * - hapusData(int id)
 * - updateData(User user)
 * - ambilData()
 * 
 * Class ini bertanggung jawab sebagai Data Access Object (DAO)
 * untuk melakukan operasi CRUD pada tabel 'users' di database.
 * ============================================================
 */
public class UserDAO implements DatabaseOperations<User> {  // <-- ABSTRACTION: implements interface

    /**
     * ============================================================
     * IMPLEMENTASI method abstrak tambahData() dari interface
     * ============================================================
     * Menambahkan user baru ke tabel 'users' di database.
     * Menggunakan PreparedStatement untuk mencegah SQL Injection.
     */
    @Override
    public boolean tambahData(User user) {
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            int rowsAffected = pstmt.executeUpdate();
            pstmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal menambah user: " + e.getMessage());
            return false;
        }
    }

    /**
     * ============================================================
     * IMPLEMENTASI method abstrak hapusData() dari interface
     * ============================================================
     * Menghapus user dari database berdasarkan id_user.
     */
    @Override
    public boolean hapusData(int id) {
        String sql = "DELETE FROM users WHERE id_user = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            int rowsAffected = pstmt.executeUpdate();
            pstmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal menghapus user: " + e.getMessage());
            return false;
        }
    }

    /**
     * ============================================================
     * IMPLEMENTASI method abstrak updateData() dari interface
     * ============================================================
     * Memperbarui data user yang sudah ada di database.
     */
    @Override
    public boolean updateData(User user) {
        String sql = "UPDATE users SET username = ?, password = ? WHERE id_user = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setInt(3, user.getIdUser());
            int rowsAffected = pstmt.executeUpdate();
            pstmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal update user: " + e.getMessage());
            return false;
        }
    }

    /**
     * ============================================================
     * IMPLEMENTASI method abstrak ambilData() dari interface
     * ============================================================
     * Mengambil seluruh data user dari database.
     * Mengembalikan List<User> berisi semua user yang terdaftar.
     */
    @Override
    public List<User> ambilData() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users";
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                User user = new User(
                    rs.getInt("id_user"),
                    rs.getString("username"),
                    rs.getString("password")
                );
                users.add(user);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal mengambil data user: " + e.getMessage());
        }
        return users;
    }

    // ============================================================
    // Method Tambahan (di luar kontrak interface)
    // ============================================================

    /**
     * Autentikasi user untuk proses login.
     * Memverifikasi username dan password terhadap data di database.
     * 
     * @param username username yang diinput user
     * @param password password yang diinput user
     * @return objek User jika autentikasi berhasil, null jika gagal
     */
    public User authenticate(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                User user = new User(
                    rs.getInt("id_user"),
                    rs.getString("username"),
                    rs.getString("password")
                );
                rs.close();
                pstmt.close();
                return user;
            }
            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal autentikasi: " + e.getMessage());
        }
        return null;
    }

    /**
     * Memeriksa apakah username sudah terdaftar di database.
     * 
     * @param username username yang ingin diperiksa
     * @return true jika sudah ada, false jika belum
     */
    public boolean isUsernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                boolean exists = rs.getInt(1) > 0;
                rs.close();
                pstmt.close();
                return exists;
            }
            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal memeriksa username: " + e.getMessage());
        }
        return false;
    }
}
