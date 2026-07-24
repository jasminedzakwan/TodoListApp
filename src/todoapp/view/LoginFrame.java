package todoapp.view;

import todoapp.dao.DatabaseConnection;
import todoapp.dao.UserDAO;
import todoapp.model.User;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * ============================================================
 * Class LoginFrame
 * ============================================================
 * Halaman Login - Layar pertama saat aplikasi dibuka.
 * Berisi input username, password, dan tombol Login/Daftar.
 * Pengguna wajib login untuk masuk ke Dashboard.
 * ============================================================
 */
public class LoginFrame extends JFrame {

    // Komponen GUI
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnDaftar;

    // DAO untuk operasi database
    private UserDAO userDAO;

    // Konstanta warna tema aplikasi
    private static final Color PRIMARY_COLOR     = new Color(41, 128, 185);   // Biru
    private static final Color PRIMARY_DARK      = new Color(31, 97, 141);    // Biru gelap
    private static final Color SECONDARY_COLOR   = new Color(39, 174, 96);   // Hijau
    private static final Color BG_COLOR          = new Color(236, 240, 241);  // Abu muda
    private static final Color CARD_COLOR        = Color.WHITE;
    private static final Color TEXT_COLOR        = new Color(44, 62, 80);     // Gelap
    private static final Color TEXT_LIGHT        = new Color(127, 140, 141);  // Abu
    private static final Color DANGER_COLOR      = new Color(231, 76, 60);    // Merah

    /**
     * Constructor LoginFrame
     * Menginisialisasi dan menampilkan halaman login
     */
    public LoginFrame() {
        userDAO = new UserDAO();
        initializeFrame();
        createLoginPanel();
        setVisible(true);
    }

    /**
     * Mengatur properti dasar JFrame
     */
    private void initializeFrame() {
        setTitle("TaskTracker - Login");
        setSize(480, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Posisi tengah layar
        setResizable(false);
        getContentPane().setBackground(BG_COLOR);
    }

    /**
     * Membuat panel login dengan semua komponen GUI
     */
    private void createLoginPanel() {
        // Panel utama dengan BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_COLOR);

        // ============================================================
        // HEADER: Judul Aplikasi
        // ============================================================
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setPreferredSize(new Dimension(480, 160));
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 20, 0));

        // Ikon aplikasi (emoji sebagai teks)
        JLabel lblIcon = new JLabel("\u2611", SwingConstants.CENTER);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        lblIcon.setForeground(Color.WHITE);
        lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Judul aplikasi
        JLabel lblTitle = new JLabel("TaskTracker", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Subjudul
        JLabel lblSubtitle = new JLabel("Kelola Tugas Anda dengan Mudah", SwingConstants.CENTER);
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitle.setForeground(new Color(214, 234, 248));
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(Box.createVerticalGlue());
        headerPanel.add(lblIcon);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        headerPanel.add(lblTitle);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        headerPanel.add(lblSubtitle);
        headerPanel.add(Box.createVerticalGlue());

        // ============================================================
        // FORM LOGIN: Card panel berisi input dan tombol
        // ============================================================
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(CARD_COLOR);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(20, 40, 30, 40),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                BorderFactory.createEmptyBorder(30, 30, 30, 30)
            )
        ));

        // Label "Masuk ke Akun Anda"
        JLabel lblLogin = new JLabel("Masuk ke Akun Anda");
        lblLogin.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblLogin.setForeground(TEXT_COLOR);
        lblLogin.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Separator
        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        separator.setForeground(new Color(220, 220, 220));

        // Label & Input Username
        JLabel lblUsername = new JLabel("Username");
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUsername.setForeground(TEXT_COLOR);
        lblUsername.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtUsername = new JTextField();
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        // Label & Input Password
        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPassword.setForeground(TEXT_COLOR);
        lblPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        // Tombol Login
        btnLogin = new JButton("Login");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setBackground(PRIMARY_COLOR);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect untuk tombol Login
        btnLogin.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnLogin.setBackground(PRIMARY_DARK);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btnLogin.setBackground(PRIMARY_COLOR);
            }
        });

        // Tombol Daftar
        btnDaftar = new JButton("Belum punya akun? Daftar di sini");
        btnDaftar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnDaftar.setForeground(PRIMARY_COLOR);
        btnDaftar.setBackground(CARD_COLOR);
        btnDaftar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        btnDaftar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnDaftar.setFocusPainted(false);
        btnDaftar.setBorderPainted(false);
        btnDaftar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDaftar.setContentAreaFilled(false);

        // Susun komponen ke dalam card panel
        cardPanel.add(lblLogin);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        cardPanel.add(separator);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        cardPanel.add(lblUsername);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        cardPanel.add(txtUsername);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 16)));
        cardPanel.add(lblPassword);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        cardPanel.add(txtPassword);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 24)));
        cardPanel.add(btnLogin);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        cardPanel.add(btnDaftar);

        // ============================================================
        // FOOTER: Info user default
        // ============================================================
        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(BG_COLOR);
        footerPanel.setPreferredSize(new Dimension(480, 40));
        JLabel lblFooter = new JLabel("Akun default: admin / admin123");
        lblFooter.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblFooter.setForeground(TEXT_LIGHT);
        footerPanel.add(lblFooter);

        // Susun semua panel ke frame
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(cardPanel, BorderLayout.CENTER);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);

        // ============================================================
        // EVENT HANDLING
        // ============================================================
        btnLogin.addActionListener(e -> prosesLogin());
        btnDaftar.addActionListener(e -> prosesDaftar());

        // Enter key untuk login
        txtPassword.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    prosesLogin();
                }
            }
        });

        txtUsername.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    txtPassword.requestFocus();
                }
            }
        });
    }

    /**
     * Proses autentikasi login
     */
    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        // Validasi input kosong
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Username dan Password tidak boleh kosong!",
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Autentikasi melalui UserDAO
        User user = userDAO.authenticate(username, password);

        if (user != null) {
            JOptionPane.showMessageDialog(this,
                "Login berhasil! Selamat datang, " + user.getUsername() + "!",
                "Sukses", JOptionPane.INFORMATION_MESSAGE);
            dispose(); // Tutup halaman login
            new DashboardFrame(user); // Buka dashboard
        } else {
            JOptionPane.showMessageDialog(this,
                "Username atau Password salah!",
                "Login Gagal", JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
            txtPassword.requestFocus();
        }
    }

    /**
     * Proses registrasi user baru
     */
    private void prosesDaftar() {
        // Panel untuk dialog registrasi
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField regUsername = new JTextField();
        JPasswordField regPassword = new JPasswordField();

        panel.add(new JLabel("Username:"));
        panel.add(regUsername);
        panel.add(new JLabel("Password:"));
        panel.add(regPassword);

        int result = JOptionPane.showConfirmDialog(this, panel,
            "Daftar Akun Baru", JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String username = regUsername.getText().trim();
            String password = new String(regPassword.getPassword()).trim();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Username dan Password tidak boleh kosong!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (username.length() < 3 || password.length() < 3) {
                JOptionPane.showMessageDialog(this,
                    "Username dan Password minimal 3 karakter!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (userDAO.isUsernameExists(username)) {
                JOptionPane.showMessageDialog(this,
                    "Username '" + username + "' sudah terdaftar!",
                    "Gagal", JOptionPane.ERROR_MESSAGE);
                return;
            }

            User newUser = new User(username, password);
            if (userDAO.tambahData(newUser)) {
                JOptionPane.showMessageDialog(this,
                    "Registrasi berhasil! Silakan login dengan akun baru Anda.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
                txtUsername.setText(username);
                txtPassword.setText("");
                txtPassword.requestFocus();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Gagal mendaftarkan akun. Silakan coba lagi.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
