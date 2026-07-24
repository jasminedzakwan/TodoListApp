package todoapp;

import todoapp.dao.DatabaseConnection;
import todoapp.view.LoginFrame;

import javax.swing.*;

/**
 * ============================================================
 * Class Main - Entry Point Aplikasi TaskTracker
 * ============================================================
 * Class ini merupakan titik masuk (entry point) aplikasi.
 * 
 * Alur kerja:
 * 1. Mengatur Look and Feel GUI (Nimbus jika tersedia)
 * 2. Menginisialisasi database (membuat tabel jika belum ada)
 * 3. Menampilkan halaman Login sebagai layar pertama
 * 4. Menutup koneksi database saat aplikasi ditutup
 * ============================================================
 */
public class Main {

    public static void main(String[] args) {
        // ============================================================
        // 1. Mengatur Look and Feel (tema visual Swing)
        // ============================================================
        try {
            // Mencoba menggunakan Nimbus Look and Feel untuk tampilan modern
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // Jika Nimbus tidak tersedia, gunakan System Look and Feel
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                System.err.println("[WARNING] Gagal mengatur Look and Feel.");
            }
        }

        // ============================================================
        // 2. Inisialisasi Database
        // ============================================================
        System.out.println("============================================");
        System.out.println("  TaskTracker - To-Do List Application");
        System.out.println("  Proyek Akhir Semester - Java Desktop App");
        System.out.println("============================================");
        System.out.println();

        DatabaseConnection.initializeDatabase();
        System.out.println();

        // ============================================================
        // 3. Menjalankan GUI di Event Dispatch Thread (EDT)
        //    Best practice Swing: semua operasi GUI harus
        //    dijalankan di EDT untuk thread safety.
        // ============================================================
        SwingUtilities.invokeLater(() -> {
            new LoginFrame(); // Tampilkan halaman login
        });

        // ============================================================
        // 4. Shutdown Hook: menutup koneksi database saat JVM exit
        // ============================================================
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            DatabaseConnection.closeConnection();
            System.out.println("[INFO] Aplikasi ditutup. Terima kasih!");
        }));
    }
}
