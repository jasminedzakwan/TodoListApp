package todoapp.dao;

import todoapp.model.Tugas;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================
 * KONSEP OOP: ABSTRACTION (Implementasi Interface)
 * ============================================================
 * Class TaskDAO mengimplementasikan interface DatabaseOperations<Tugas>.
 * 
 * Sama seperti UserDAO, class ini WAJIB menyediakan implementasi
 * konkret untuk semua method abstrak dari interface DatabaseOperations.
 * 
 * Class ini bertanggung jawab sebagai Data Access Object (DAO)
 * untuk melakukan operasi CRUD pada tabel 'tasks' di database.
 * ============================================================
 */
public class TaskDAO implements DatabaseOperations<Tugas> {  // <-- ABSTRACTION: implements interface

    /**
     * IMPLEMENTASI method abstrak tambahData() dari interface.
     * Menambahkan tugas baru ke tabel 'tasks'.
     */
    @Override
    public boolean tambahData(Tugas tugas) {
        String sql = "INSERT INTO tasks (id_user, nama_tugas, kategori, prioritas, " +
                     "deadline, status, tags, catatan) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, tugas.getIdUser());
            pstmt.setString(2, tugas.getNamaTugas());
            pstmt.setString(3, tugas.getKategori());
            pstmt.setString(4, tugas.getPrioritas());
            pstmt.setString(5, tugas.getDeadline());
            pstmt.setString(6, tugas.getStatus());
            pstmt.setString(7, tugas.getTags());
            pstmt.setString(8, tugas.getCatatan());
            int rowsAffected = pstmt.executeUpdate();
            pstmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal menambah tugas: " + e.getMessage());
            return false;
        }
    }

    /**
     * IMPLEMENTASI method abstrak hapusData() dari interface.
     * Menghapus tugas berdasarkan id_task.
     */
    @Override
    public boolean hapusData(int id) {
        String sql = "DELETE FROM tasks WHERE id_task = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            int rowsAffected = pstmt.executeUpdate();
            pstmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal menghapus tugas: " + e.getMessage());
            return false;
        }
    }

    /**
     * IMPLEMENTASI method abstrak updateData() dari interface.
     * Memperbarui seluruh data tugas yang sudah ada.
     */
    @Override
    public boolean updateData(Tugas tugas) {
        String sql = "UPDATE tasks SET nama_tugas = ?, kategori = ?, prioritas = ?, " +
                     "deadline = ?, status = ?, tags = ?, catatan = ? WHERE id_task = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, tugas.getNamaTugas());
            pstmt.setString(2, tugas.getKategori());
            pstmt.setString(3, tugas.getPrioritas());
            pstmt.setString(4, tugas.getDeadline());
            pstmt.setString(5, tugas.getStatus());
            pstmt.setString(6, tugas.getTags());
            pstmt.setString(7, tugas.getCatatan());
            pstmt.setInt(8, tugas.getIdTask());
            int rowsAffected = pstmt.executeUpdate();
            pstmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal update tugas: " + e.getMessage());
            return false;
        }
    }

    /**
     * IMPLEMENTASI method abstrak ambilData() dari interface.
     * Mengambil seluruh data tugas dari database (semua user).
     */
    @Override
    public List<Tugas> ambilData() {
        List<Tugas> tugasList = new ArrayList<>();
        String sql = "SELECT * FROM tasks ORDER BY deadline ASC";
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                // Menggunakan Constructor Overloading #3 (dengan idTask)
                // Ini adalah contoh penggunaan POLYMORPHISM
                Tugas tugas = new Tugas(
                    rs.getInt("id_task"),
                    rs.getInt("id_user"),
                    rs.getString("nama_tugas"),
                    rs.getString("kategori"),
                    rs.getString("prioritas"),
                    rs.getString("deadline"),
                    rs.getString("status"),
                    rs.getString("tags"),
                    rs.getString("catatan")
                );
                tugasList.add(tugas);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal mengambil data tugas: " + e.getMessage());
        }
        return tugasList;
    }

    // ============================================================
    // Method Tambahan (di luar kontrak interface)
    // ============================================================

    /**
     * Mengambil semua tugas milik user tertentu berdasarkan id_user.
     * Hasil diurutkan berdasarkan prioritas (Tinggi > Sedang > Rendah)
     * dan kemudian berdasarkan deadline secara ascending.
     * 
     * @param idUser ID pengguna yang tugasnya ingin diambil
     * @return List berisi tugas-tugas milik user tersebut
     */
    public List<Tugas> ambilDataByUser(int idUser) {
        List<Tugas> tugasList = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE id_user = ? ORDER BY " +
                     "CASE prioritas " +
                     "  WHEN 'Tinggi' THEN 1 " +
                     "  WHEN 'Sedang' THEN 2 " +
                     "  WHEN 'Rendah' THEN 3 " +
                     "END, deadline ASC";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idUser);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Tugas tugas = new Tugas(
                    rs.getInt("id_task"),
                    rs.getInt("id_user"),
                    rs.getString("nama_tugas"),
                    rs.getString("kategori"),
                    rs.getString("prioritas"),
                    rs.getString("deadline"),
                    rs.getString("status"),
                    rs.getString("tags") != null ? rs.getString("tags") : "",
                    rs.getString("catatan") != null ? rs.getString("catatan") : ""
                );
                tugasList.add(tugas);
            }
            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal mengambil tugas user: " + e.getMessage());
        }
        return tugasList;
    }

    /**
     * Memperbarui hanya status dari sebuah tugas.
     * Berguna untuk fitur "Update Status" di dashboard.
     * 
     * @param idTask    ID tugas yang statusnya ingin diubah
     * @param newStatus status baru
     * @return true jika berhasil, false jika gagal
     */
    public boolean updateStatus(int idTask, String newStatus) {
        String sql = "UPDATE tasks SET status = ? WHERE id_task = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, newStatus);
            pstmt.setInt(2, idTask);
            int rowsAffected = pstmt.executeUpdate();
            pstmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal update status: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mengambil semua kategori unik yang pernah dibuat oleh user tertentu.
     * 
     * @param idUser ID pengguna
     * @return List berisi kategori-kategori unik
     */
    public List<String> getKategoriByUser(int idUser) {
        List<String> kategoriList = new ArrayList<>();
        String sql = "SELECT DISTINCT kategori FROM tasks WHERE id_user = ? ORDER BY kategori ASC";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idUser);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String kat = rs.getString("kategori");
                if (kat != null && !kat.trim().isEmpty()) {
                    kategoriList.add(kat);
                }
            }
            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal mengambil kategori unik: " + e.getMessage());
        }
        return kategoriList;
    }

    /**
     * Menghitung jumlah tugas milik user tertentu.
     * Jika parameter status bernilai null, menghitung total semua tugas.
     * Jika status diisi, menghitung tugas dengan status tersebut saja.
     * 
     * @param idUser ID pengguna
     * @param status status yang ingin dihitung (null = semua)
     * @return jumlah tugas
     */
    public int hitungTugas(int idUser, String status) {
        String sql;
        if (status == null) {
            sql = "SELECT COUNT(*) FROM tasks WHERE id_user = ?";
        } else {
            sql = "SELECT COUNT(*) FROM tasks WHERE id_user = ? AND status = ?";
        }
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idUser);
            if (status != null) {
                pstmt.setString(2, status);
            }
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int count = rs.getInt(1);
                rs.close();
                pstmt.close();
                return count;
            }
            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal menghitung tugas: " + e.getMessage());
        }
        return 0;
    }
}
