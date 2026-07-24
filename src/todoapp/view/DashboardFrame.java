package todoapp.view;

import todoapp.dao.TaskDAO;
import todoapp.model.Tugas;
import todoapp.model.User;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * ============================================================
 * Class DashboardFrame
 * ============================================================
 * Halaman utama aplikasi setelah user berhasil login.
 * Menampilkan:
 * - Sapaan untuk pengguna
 * - Rekap jumlah tugas (Total, Selesai, Dalam Progress, Belum Mulai)
 * - Daftar seluruh tugas dalam bentuk JTable
 * - Tombol: Tambah Tugas, Edit Tugas, Update Status, Hapus Tugas, Logout
 * ============================================================
 */
public class DashboardFrame extends JFrame {

    // Data user yang sedang login
    private User currentUser;

    // DAO untuk operasi database task
    private TaskDAO taskDAO;

    // Komponen GUI
    private JTable tabelTugas;
    private DefaultTableModel tableModel;
    private JLabel lblTotal, lblSelesai, lblProgress, lblBelum;
    private JButton btnTambah, btnEdit, btnUpdateStatus, btnHapus, btnLogout;
    private JTextField txtSearch;
    private JComboBox<String> cmbFilterKategori;
    private JComboBox<String> cmbFilterStatus;

    // List tugas saat ini
    private List<Tugas> daftarTugas;

    // Konstanta warna tema
    private static final Color PRIMARY_COLOR     = new Color(41, 128, 185);
    private static final Color PRIMARY_DARK      = new Color(31, 97, 141);
    private static final Color SECONDARY_COLOR   = new Color(39, 174, 96);
    private static final Color WARNING_COLOR     = new Color(243, 156, 18);
    private static final Color DANGER_COLOR      = new Color(231, 76, 60);
    private static final Color INFO_COLOR        = new Color(52, 152, 219);
    private static final Color BG_COLOR          = new Color(236, 240, 241);
    private static final Color CARD_COLOR        = Color.WHITE;
    private static final Color TEXT_COLOR        = new Color(44, 62, 80);
    private static final Color TEXT_LIGHT        = new Color(127, 140, 141);

    /**
     * Constructor DashboardFrame
     * @param user objek User yang sedang login
     */
    public DashboardFrame(User user) {
        this.currentUser = user;
        this.taskDAO = new TaskDAO();
        initializeFrame();
        createDashboard();
        refreshData();
        setVisible(true);
    }

    /**
     * Mengatur properti dasar JFrame
     */
    private void initializeFrame() {
        setTitle("TaskTracker - Dashboard [" + currentUser.getUsername() + "]");
        setSize(1050, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));
        getContentPane().setBackground(BG_COLOR);
    }

    /**
     * Membuat layout dashboard lengkap
     */
    private void createDashboard() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(BG_COLOR);

        // Header
        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);

        // Konten (kartu summary + tabel)
        JPanel contentPanel = new JPanel(new BorderLayout(0, 15));
        contentPanel.setBackground(BG_COLOR);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        contentPanel.add(createSummaryPanel(), BorderLayout.NORTH);
        contentPanel.add(createTablePanel(), BorderLayout.CENTER);

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // Footer tombol aksi
        mainPanel.add(createButtonPanel(), BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    /**
     * Membuat panel header dengan sapaan dan tombol logout
     */
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new GridBagLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setPreferredSize(new Dimension(0, 70));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 25, 0, 25));

        // Sapaan pengguna
        JPanel greetingPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        greetingPanel.setOpaque(false);

        JLabel lblAppName = new JLabel("TaskTracker");
        lblAppName.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblAppName.setForeground(Color.WHITE);

        JLabel lblGreeting = new JLabel("    Selamat datang, " + currentUser.getUsername() + "!");
        lblGreeting.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblGreeting.setForeground(new Color(214, 234, 248));

        greetingPanel.add(lblAppName);
        greetingPanel.add(lblGreeting);

        // Tombol Logout
        btnLogout = createStyledButton("Logout", DANGER_COLOR, new Color(192, 57, 43));
        btnLogout.setPreferredSize(new Dimension(100, 36));
        btnLogout.addActionListener(e -> prosesLogout());

        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        logoutPanel.setOpaque(false);
        logoutPanel.add(btnLogout);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.VERTICAL;

        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        headerPanel.add(greetingPanel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.0;
        gbc.anchor = GridBagConstraints.EAST;
        headerPanel.add(logoutPanel, gbc);

        return headerPanel;
    }

    /**
     * Membuat panel summary dengan kartu-kartu statistik tugas
     */
    private JPanel createSummaryPanel() {
        JPanel summaryPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        summaryPanel.setBackground(BG_COLOR);
        summaryPanel.setPreferredSize(new Dimension(0, 90));

        // Kartu: Total Tugas
        lblTotal = new JLabel("0", SwingConstants.CENTER);
        summaryPanel.add(createSummaryCard("Total Tugas", lblTotal, PRIMARY_COLOR));

        // Kartu: Sudah Selesai
        lblSelesai = new JLabel("0", SwingConstants.CENTER);
        summaryPanel.add(createSummaryCard("Sudah Selesai", lblSelesai, SECONDARY_COLOR));

        // Kartu: Dalam Progress
        lblProgress = new JLabel("0", SwingConstants.CENTER);
        summaryPanel.add(createSummaryCard("Dalam Progress", lblProgress, WARNING_COLOR));

        // Kartu: Belum Mulai
        lblBelum = new JLabel("0", SwingConstants.CENTER);
        summaryPanel.add(createSummaryCard("Belum Mulai", lblBelum, DANGER_COLOR));

        return summaryPanel;
    }

    /**
     * Membuat kartu summary individual
     */
    private JPanel createSummaryCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));

        // Accent line di atas
        JPanel accentLine = new JPanel();
        accentLine.setBackground(accentColor);
        accentLine.setPreferredSize(new Dimension(0, 4));

        JPanel innerPanel = new JPanel(new BorderLayout());
        innerPanel.setBackground(CARD_COLOR);

        // Label judul
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTitle.setForeground(TEXT_LIGHT);

        // Label nilai
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(TEXT_COLOR);

        innerPanel.add(lblTitle, BorderLayout.NORTH);
        innerPanel.add(valueLabel, BorderLayout.CENTER);

        card.add(accentLine, BorderLayout.NORTH);
        card.add(innerPanel, BorderLayout.CENTER);

        return card;
    }

    /**
     * Membuat panel tabel tugas dengan JTable
     */
    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(CARD_COLOR);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));

        // Label judul tabel dan panel filter/pencarian
        JPanel tableTitlePanel = new JPanel(new BorderLayout(15, 0));
        tableTitlePanel.setBackground(CARD_COLOR);
        tableTitlePanel.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        
        JLabel lblTableTitle = new JLabel("Daftar Tugas");
        lblTableTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTableTitle.setForeground(TEXT_COLOR);
        tableTitlePanel.add(lblTableTitle, BorderLayout.WEST);

        // Panel Pencarian dan Filter
        JPanel searchFilterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        searchFilterPanel.setOpaque(false);

        // Search Input
        txtSearch = new JTextField(12);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        txtSearch.setForeground(TEXT_LIGHT);
        txtSearch.setText("Cari tugas...");
        txtSearch.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (txtSearch.getText().equals("Cari tugas...")) {
                    txtSearch.setText("");
                    txtSearch.setForeground(TEXT_COLOR);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (txtSearch.getText().isEmpty()) {
                    txtSearch.setText("Cari tugas...");
                    txtSearch.setForeground(TEXT_LIGHT);
                }
            }
        });
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
        });

        // Category Filter
        cmbFilterKategori = new JComboBox<>();
        cmbFilterKategori.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbFilterKategori.setBackground(Color.WHITE);
        cmbFilterKategori.addItem("Semua Kategori");
        cmbFilterKategori.addActionListener(e -> applyFilters());

        // Status Filter
        String[] statusFilters = {"Semua Status", "Belum Mulai", "Dalam Progress", "Sudah Selesai"};
        cmbFilterStatus = new JComboBox<>(statusFilters);
        cmbFilterStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbFilterStatus.setBackground(Color.WHITE);
        cmbFilterStatus.addActionListener(e -> applyFilters());

        searchFilterPanel.add(new JLabel("Cari:"));
        searchFilterPanel.add(txtSearch);
        searchFilterPanel.add(new JLabel("Kategori:"));
        searchFilterPanel.add(cmbFilterKategori);
        searchFilterPanel.add(new JLabel("Status:"));
        searchFilterPanel.add(cmbFilterStatus);

        tableTitlePanel.add(searchFilterPanel, BorderLayout.EAST);

        // Definisi kolom tabel
        String[] columnNames = {
            "No", "ID", "Nama Tugas", "Kategori", "Prioritas",
            "Deadline", "Status", "Tags", "Catatan"
        };

        // Table model (non-editable)
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Semua cell tidak bisa diedit langsung
            }
        };

        // Buat JTable
        tabelTugas = new JTable(tableModel);
        tabelTugas.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabelTugas.setRowHeight(32);
        tabelTugas.setGridColor(new Color(230, 230, 230));
        tabelTugas.setShowVerticalLines(true);
        tabelTugas.setShowHorizontalLines(true);
        tabelTugas.setSelectionBackground(new Color(214, 234, 248));
        tabelTugas.setSelectionForeground(TEXT_COLOR);
        tabelTugas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelTugas.setIntercellSpacing(new Dimension(1, 1));

        // Header styling
        JTableHeader header = tabelTugas.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(0, 36));
        header.setReorderingAllowed(false);
        
        // Custom Table Header Renderer to fix Nimbus contrast issue (dark gray background, white text)
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setBackground(new Color(90, 100, 110)); // Darker gray for high contrast
                lbl.setForeground(Color.WHITE);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(130, 135, 140)),
                    BorderFactory.createEmptyBorder(5, 5, 5, 5)
                ));
                return lbl;
            }
        });

        // Atur lebar kolom
        tabelTugas.getColumnModel().getColumn(0).setPreferredWidth(35);   // No
        tabelTugas.getColumnModel().getColumn(1).setPreferredWidth(35);   // ID
        tabelTugas.getColumnModel().getColumn(2).setPreferredWidth(200);  // Nama Tugas
        tabelTugas.getColumnModel().getColumn(3).setPreferredWidth(90);   // Kategori
        tabelTugas.getColumnModel().getColumn(4).setPreferredWidth(75);   // Prioritas
        tabelTugas.getColumnModel().getColumn(5).setPreferredWidth(95);   // Deadline
        tabelTugas.getColumnModel().getColumn(6).setPreferredWidth(110);  // Status
        tabelTugas.getColumnModel().getColumn(7).setPreferredWidth(100);  // Tags
        tabelTugas.getColumnModel().getColumn(8).setPreferredWidth(130);  // Catatan

        // Custom cell renderer untuk warna prioritas dan status
        tabelTugas.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);

                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 248, 250));
                    String val = value != null ? value.toString() : "";

                    // Warnai kolom Prioritas
                    if (column == 4) {
                        switch (val) {
                            case "Tinggi":
                                c.setForeground(DANGER_COLOR);
                                break;
                            case "Sedang":
                                c.setForeground(WARNING_COLOR);
                                break;
                            case "Rendah":
                                c.setForeground(SECONDARY_COLOR);
                                break;
                            default:
                                c.setForeground(TEXT_COLOR);
                        }
                        setFont(getFont().deriveFont(Font.BOLD));
                    }
                    // Warnai kolom Status
                    else if (column == 6) {
                        switch (val) {
                            case "Sudah Selesai":
                                c.setForeground(SECONDARY_COLOR);
                                break;
                            case "Dalam Progress":
                                c.setForeground(WARNING_COLOR);
                                break;
                            case "Belum Mulai":
                                c.setForeground(DANGER_COLOR);
                                break;
                            default:
                                c.setForeground(TEXT_COLOR);
                        }
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else {
                        c.setForeground(TEXT_COLOR);
                        setFont(getFont().deriveFont(Font.PLAIN));
                    }
                }

                setHorizontalAlignment(column <= 1 ? CENTER : LEFT);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });

        // ScrollPane untuk tabel
        JScrollPane scrollPane = new JScrollPane(tabelTugas);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        tablePanel.add(tableTitlePanel, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    /**
     * Membuat panel tombol aksi di bagian bawah
     */
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttonPanel.setBackground(BG_COLOR);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 15, 20));

        // Tombol Tambah Tugas
        btnTambah = createStyledButton("+ Tambah Tugas", SECONDARY_COLOR, new Color(30, 132, 73));
        btnTambah.setPreferredSize(new Dimension(155, 40));
        btnTambah.addActionListener(e -> prosesTambahTugas());

        // Tombol Edit Tugas
        btnEdit = createStyledButton("Edit Tugas", INFO_COLOR, new Color(36, 113, 163));
        btnEdit.setPreferredSize(new Dimension(130, 40));
        btnEdit.addActionListener(e -> prosesEditTugas());

        // Tombol Update Status
        btnUpdateStatus = createStyledButton("Update Status", WARNING_COLOR, new Color(194, 125, 14));
        btnUpdateStatus.setPreferredSize(new Dimension(150, 40));
        btnUpdateStatus.addActionListener(e -> prosesUpdateStatus());

        // Tombol Hapus Tugas
        btnHapus = createStyledButton("Hapus Tugas", DANGER_COLOR, new Color(192, 57, 43));
        btnHapus.setPreferredSize(new Dimension(135, 40));
        btnHapus.addActionListener(e -> prosesHapusTugas());

        // Tombol Refresh (styled like Batal/Cancel)
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.setForeground(TEXT_COLOR);
        btnRefresh.setBackground(new Color(220, 220, 220));
        btnRefresh.setPreferredSize(new Dimension(110, 40));
        btnRefresh.setFocusPainted(false);
        btnRefresh.setBorderPainted(false);
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnRefresh.setBackground(new Color(200, 200, 200));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btnRefresh.setBackground(new Color(220, 220, 220));
            }
        });
        btnRefresh.addActionListener(e -> refreshData());

        buttonPanel.add(btnTambah);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnUpdateStatus);
        buttonPanel.add(btnHapus);
        buttonPanel.add(Box.createHorizontalStrut(20));
        buttonPanel.add(btnRefresh);

        return buttonPanel;
    }

    /**
     * Membuat tombol dengan style kustom
     */
    private JButton createStyledButton(String text, Color bgColor, Color hoverColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    /**
     * Memuat ulang data dari database dan memperbarui tabel serta summary
     */
    public void refreshData() {
        // Ambil tugas milik user yang sedang login
        daftarTugas = taskDAO.ambilDataByUser(currentUser.getIdUser());

        // Update pilihan kategori filter
        updateFilterKategoriOptions();

        // Terapkan filter dan tampilkan data
        applyFilters();

        // Update summary cards
        int total    = taskDAO.hitungTugas(currentUser.getIdUser(), null);
        int selesai  = taskDAO.hitungTugas(currentUser.getIdUser(), "Sudah Selesai");
        int progress = taskDAO.hitungTugas(currentUser.getIdUser(), "Dalam Progress");
        int belum    = taskDAO.hitungTugas(currentUser.getIdUser(), "Belum Mulai");

        lblTotal.setText(String.valueOf(total));
        lblSelesai.setText(String.valueOf(selesai));
        lblProgress.setText(String.valueOf(progress));
        lblBelum.setText(String.valueOf(belum));
    }

    /**
     * Menyaring daftar tugas secara real-time berdasarkan input pencarian dan filter
     */
    private void applyFilters() {
        if (daftarTugas == null) return;

        String query = txtSearch != null ? txtSearch.getText().trim().toLowerCase() : "";
        if (query.equals("cari tugas...")) {
            query = "";
        }
        String filterKategori = cmbFilterKategori != null ? (String) cmbFilterKategori.getSelectedItem() : "Semua Kategori";
        String filterStatus = cmbFilterStatus != null ? (String) cmbFilterStatus.getSelectedItem() : "Semua Status";

        tableModel.setRowCount(0);
        int no = 1;
        for (Tugas tugas : daftarTugas) {
            boolean matchesSearch = query.isEmpty() || 
                                    tugas.getNamaTugas().toLowerCase().contains(query) ||
                                    (tugas.getTags() != null && tugas.getTags().toLowerCase().contains(query));
            
            boolean matchesKategori = filterKategori == null || 
                                      filterKategori.equals("Semua Kategori") || 
                                      tugas.getKategori().equals(filterKategori);
            
            boolean matchesStatus = filterStatus == null || 
                                    filterStatus.equals("Semua Status") || 
                                    tugas.getStatus().equals(filterStatus);

            if (matchesSearch && matchesKategori && matchesStatus) {
                Object[] row = {
                    no++,
                    tugas.getIdTask(),
                    tugas.getNamaTugas(),
                    tugas.getKategori(),
                    tugas.getPrioritas(),
                    tugas.getDeadline(),
                    tugas.getStatus(),
                    tugas.getTags(),
                    tugas.getCatatan()
                };
                tableModel.addRow(row);
            }
        }
    }

    /**
     * Memperbarui opsi filter kategori secara dinamis
     */
    private void updateFilterKategoriOptions() {
        if (cmbFilterKategori == null) return;
        
        String selected = (String) cmbFilterKategori.getSelectedItem();
        
        // Nonaktifkan listener sementara agar tidak men-trigger applyFilters berulang kali
        ActionListener[] listeners = cmbFilterKategori.getActionListeners();
        for (ActionListener al : listeners) {
            cmbFilterKategori.removeActionListener(al);
        }
        
        cmbFilterKategori.removeAllItems();
        cmbFilterKategori.addItem("Semua Kategori");
        cmbFilterKategori.addItem("Kuliah");
        cmbFilterKategori.addItem("Organisasi");
        cmbFilterKategori.addItem("Client");
        cmbFilterKategori.addItem("Lainnya");
        
        // Masukkan kategori kustom yang ada di daftar tugas
        if (daftarTugas != null) {
            for (Tugas t : daftarTugas) {
                String kat = t.getKategori();
                boolean exists = false;
                for (int i = 0; i < cmbFilterKategori.getItemCount(); i++) {
                    if (cmbFilterKategori.getItemAt(i).equals(kat)) {
                        exists = true;
                        break;
                    }
                }
                if (!exists && kat != null && !kat.trim().isEmpty()) {
                    cmbFilterKategori.addItem(kat);
                }
            }
        }
        
        // Kembalikan seleksi sebelumnya jika masih ada
        if (selected != null) {
            boolean found = false;
            for (int i = 0; i < cmbFilterKategori.getItemCount(); i++) {
                if (cmbFilterKategori.getItemAt(i).equals(selected)) {
                    cmbFilterKategori.setSelectedItem(selected);
                    found = true;
                    break;
                }
            }
            if (!found) cmbFilterKategori.setSelectedIndex(0);
        } else {
            cmbFilterKategori.setSelectedIndex(0);
        }
        
        // Aktifkan kembali listener
        for (ActionListener al : listeners) {
            cmbFilterKategori.addActionListener(al);
        }
    }

    /**
     * Proses menambah tugas baru via TaskFormDialog
     */
    private void prosesTambahTugas() {
        TaskFormDialog dialog = new TaskFormDialog(this, currentUser, null);
        dialog.setVisible(true);
        refreshData(); // Refresh setelah dialog ditutup
    }

    /**
     * Proses edit tugas yang dipilih
     */
    private void prosesEditTugas() {
        int selectedRow = tabelTugas.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Pilih tugas yang ingin diedit di tabel!",
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Ambil tugas yang dipilih berdasarkan ID tugas di tabel
        int idTask = (int) tabelTugas.getValueAt(selectedRow, 1);
        Tugas tugasTerpilih = null;
        for (Tugas t : daftarTugas) {
            if (t.getIdTask() == idTask) {
                tugasTerpilih = t;
                break;
            }
        }

        // Buka dialog edit
        TaskFormDialog dialog = new TaskFormDialog(this, currentUser, tugasTerpilih);
        dialog.setVisible(true);
        refreshData();
    }

    /**
     * Proses update status tugas yang dipilih
     */
    private void prosesUpdateStatus() {
        int selectedRow = tabelTugas.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Pilih tugas yang ingin diupdate statusnya di tabel!",
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idTask = (int) tabelTugas.getValueAt(selectedRow, 1);
        Tugas tugasTerpilih = null;
        for (Tugas t : daftarTugas) {
            if (t.getIdTask() == idTask) {
                tugasTerpilih = t;
                break;
            }
        }
        String currentStatus = tugasTerpilih.getStatus();

        // Pilihan status
        String[] statusOptions = {"Belum Mulai", "Dalam Progress", "Sudah Selesai"};
        String newStatus = (String) JOptionPane.showInputDialog(
            this,
            "Pilih status baru untuk tugas:\n\"" + tugasTerpilih.getNamaTugas() + "\"",
            "Update Status",
            JOptionPane.PLAIN_MESSAGE,
            null,
            statusOptions,
            currentStatus
        );

        if (newStatus != null && !newStatus.equals(currentStatus)) {
            boolean success = taskDAO.updateStatus(tugasTerpilih.getIdTask(), newStatus);
            if (success) {
                JOptionPane.showMessageDialog(this,
                    "Status berhasil diupdate menjadi \"" + newStatus + "\"!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Gagal mengupdate status!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Proses hapus tugas yang dipilih
     */
    private void prosesHapusTugas() {
        int selectedRow = tabelTugas.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Pilih tugas yang ingin dihapus di tabel!",
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idTask = (int) tabelTugas.getValueAt(selectedRow, 1);
        Tugas tugasTerpilih = null;
        for (Tugas t : daftarTugas) {
            if (t.getIdTask() == idTask) {
                tugasTerpilih = t;
                break;
            }
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Apakah Anda yakin ingin menghapus tugas:\n\"" + tugasTerpilih.getNamaTugas() + "\"?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = taskDAO.hapusData(tugasTerpilih.getIdTask());
            if (success) {
                JOptionPane.showMessageDialog(this,
                    "Tugas berhasil dihapus!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Gagal menghapus tugas!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Proses logout dan kembali ke halaman login
     */
    private void prosesLogout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Apakah Anda yakin ingin logout?",
            "Konfirmasi Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            dispose(); // Tutup dashboard
            new LoginFrame(); // Buka halaman login
        }
    }
}
