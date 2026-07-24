package todoapp.view;

import todoapp.dao.TaskDAO;
import todoapp.model.Tugas;
import todoapp.model.User;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * ============================================================
 * Class TaskFormDialog
 * ============================================================
 * Dialog form untuk menambah atau mengedit tugas.
 * 
 * Form berisi input:
 * - Nama Tugas (JTextField)
 * - Kategori (JComboBox: Kuliah, Organisasi, Client, Lainnya)
 * - Prioritas (JComboBox: Rendah, Sedang, Tinggi)
 * - Deadline (JTextField: format YYYY-MM-DD)
 * - Status (JComboBox: Belum Mulai, Dalam Progress, Sudah Selesai)
 * - Tags (JTextField, opsional)
 * - Catatan (JTextArea, opsional)
 * 
 * Jika parameter 'tugasEdit' bernilai null, dialog berfungsi
 * sebagai form Tambah Tugas. Jika tidak null, berfungsi sebagai
 * form Edit Tugas dengan data yang sudah terisi.
 * ============================================================
 */
public class TaskFormDialog extends JDialog {

    // Data
    private User currentUser;
    private Tugas tugasEdit; // null = mode tambah, not null = mode edit
    private TaskDAO taskDAO;

    // Komponen input
    private JTextField txtNamaTugas;
    private JComboBox<String> cmbKategori;
    private JComboBox<String> cmbPrioritas;
    private DatePickerPanel dpDeadline;
    private JCheckBox chkAllDay;
    private JComboBox<String> cmbHour;
    private JComboBox<String> cmbMinute;
    private JComboBox<String> cmbStatus;
    private JTextField txtTags;
    private JTextArea txtCatatan;

    // Tombol
    private JButton btnSimpan;
    private JButton btnBatal;

    // Konstanta warna
    private static final Color PRIMARY_COLOR   = new Color(41, 128, 185);
    private static final Color PRIMARY_DARK    = new Color(31, 97, 141);
    private static final Color SECONDARY_COLOR = new Color(39, 174, 96);
    private static final Color BG_COLOR        = new Color(250, 250, 250);
    private static final Color CARD_COLOR      = Color.WHITE;
    private static final Color TEXT_COLOR      = new Color(44, 62, 80);
    private static final Color TEXT_LIGHT      = new Color(127, 140, 141);
    private static final Color DANGER_COLOR    = new Color(231, 76, 60);

    /**
     * Constructor TaskFormDialog
     * @param parent     frame parent (DashboardFrame)
     * @param user       user yang sedang login
     * @param tugasEdit  tugas yang akan diedit (null = mode tambah)
     */
    public TaskFormDialog(JFrame parent, User user, Tugas tugasEdit) {
        super(parent, true); // modal dialog
        this.currentUser = user;
        this.tugasEdit = tugasEdit;
        this.taskDAO = new TaskDAO();

        initializeDialog();
        createFormPanel();

        // Jika mode edit, isi form dengan data tugas
        if (tugasEdit != null) {
            populateForm();
        }
    }

    /**
     * Mengatur properti dasar dialog
     */
    private void initializeDialog() {
        setTitle(tugasEdit == null ? "Tambah Tugas Baru" : "Edit Tugas");
        setSize(520, 750);
        setLocationRelativeTo(getParent());
        setResizable(false);
        getContentPane().setBackground(BG_COLOR);
    }

    /**
     * Membuat panel form dengan semua komponen input
     */
    private void createFormPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_COLOR);

        // ============================================================
        // HEADER dialog
        // ============================================================
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setPreferredSize(new Dimension(0, 55));

        JLabel lblHeader = new JLabel(tugasEdit == null ? 
            "Tambah Tugas Baru" : "Edit Tugas");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblHeader.setForeground(Color.WHITE);
        headerPanel.add(lblHeader);

        // ============================================================
        // FORM CONTENT
        // ============================================================
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(CARD_COLOR);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(15, 25, 10, 25),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
            )
        ));

        // -- Nama Tugas (wajib) --
        formPanel.add(createLabel("Nama Tugas *"));
        txtNamaTugas = createTextField("Masukkan nama tugas...");
        formPanel.add(txtNamaTugas);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        // -- Kategori (dropdown) --
        formPanel.add(createLabel("Kategori *"));
        
        JPanel panelKategori = new JPanel(new BorderLayout(5, 0));
        panelKategori.setOpaque(false);
        panelKategori.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        panelKategori.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Load categories: default + distinct from database
        java.util.List<String> categories = new java.util.ArrayList<>();
        categories.add("Kuliah");
        categories.add("Organisasi");
        categories.add("Client");
        categories.add("Lainnya");
        
        // Add existing categories from DB
        for (String dbKat : taskDAO.getKategoriByUser(currentUser.getIdUser())) {
            if (!categories.contains(dbKat) && dbKat != null && !dbKat.trim().isEmpty()) {
                categories.add(dbKat);
            }
        }
        
        cmbKategori = createComboBox(categories.toArray(new String[0]));
        panelKategori.add(cmbKategori, BorderLayout.CENTER);
        
        JButton btnAddKategori = new JButton("+");
        btnAddKategori.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnAddKategori.setPreferredSize(new Dimension(45, 36));
        btnAddKategori.setFocusPainted(false);
        btnAddKategori.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAddKategori.setToolTipText("Tambah Kategori Custom");
        btnAddKategori.addActionListener(e -> {
            String newKategori = JOptionPane.showInputDialog(this, 
                "Masukkan nama kategori baru:", 
                "Tambah Kategori Custom", 
                JOptionPane.PLAIN_MESSAGE);
            if (newKategori != null) {
                newKategori = newKategori.trim();
                if (!newKategori.isEmpty()) {
                    // Check if already exists
                    boolean exists = false;
                    for (int i = 0; i < cmbKategori.getItemCount(); i++) {
                        if (cmbKategori.getItemAt(i).equalsIgnoreCase(newKategori)) {
                            cmbKategori.setSelectedIndex(i);
                            exists = true;
                            break;
                        }
                    }
                    if (!exists) {
                        cmbKategori.addItem(newKategori);
                        cmbKategori.setSelectedItem(newKategori);
                    }
                }
            }
        });
        panelKategori.add(btnAddKategori, BorderLayout.EAST);
        formPanel.add(panelKategori);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        // -- Prioritas (dropdown) --
        formPanel.add(createLabel("Prioritas *"));
        String[] prioritasOptions = {"Rendah", "Sedang", "Tinggi"};
        cmbPrioritas = createComboBox(prioritasOptions);
        cmbPrioritas.setSelectedItem("Sedang"); // Default
        formPanel.add(cmbPrioritas);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        // -- Deadline (DatePicker) --
        formPanel.add(createLabel("Deadline *"));
        dpDeadline = new DatePickerPanel(LocalDate.now());
        formPanel.add(dpDeadline);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        // -- Waktu Deadline (All Day / Jam Spesifik) --
        formPanel.add(createLabel("Waktu Deadline"));
        JPanel panelWaktu = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panelWaktu.setOpaque(false);
        panelWaktu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        panelWaktu.setAlignmentX(Component.LEFT_ALIGNMENT);

        chkAllDay = new JCheckBox("Sepanjang Hari (All Day)", true);
        chkAllDay.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkAllDay.setOpaque(false);

        String[] hours = new String[24];
        for (int i = 0; i < 24; i++) hours[i] = String.format("%02d", i);
        cmbHour = createComboBox(hours);
        cmbHour.setPreferredSize(new Dimension(65, 36));
        cmbHour.setEnabled(false);

        String[] minutes = new String[60];
        for (int i = 0; i < 60; i++) minutes[i] = String.format("%02d", i);
        cmbMinute = createComboBox(minutes);
        cmbMinute.setPreferredSize(new Dimension(65, 36));
        cmbMinute.setEnabled(false);

        chkAllDay.addActionListener(e -> {
            boolean isAllDay = chkAllDay.isSelected();
            cmbHour.setEnabled(!isAllDay);
            cmbMinute.setEnabled(!isAllDay);
        });

        panelWaktu.add(chkAllDay);
        panelWaktu.add(Box.createHorizontalStrut(10));
        panelWaktu.add(new JLabel("Jam: "));
        panelWaktu.add(cmbHour);
        panelWaktu.add(new JLabel(" : "));
        panelWaktu.add(cmbMinute);

        formPanel.add(panelWaktu);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        // -- Status (dropdown) --
        formPanel.add(createLabel("Status *"));
        String[] statusOptions = {"Belum Mulai", "Dalam Progress", "Sudah Selesai"};
        cmbStatus = createComboBox(statusOptions);
        formPanel.add(cmbStatus);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        // -- Tags (opsional) --
        formPanel.add(createLabel("Tags (opsional, pisahkan dengan koma)"));
        txtTags = createTextField("Contoh: kuliah, tugas, pemrograman");
        formPanel.add(txtTags);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        // -- Catatan (opsional, TextArea) --
        formPanel.add(createLabel("Catatan (opsional)"));
        txtCatatan = new JTextArea(3, 20);
        txtCatatan.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtCatatan.setLineWrap(true);
        txtCatatan.setWrapStyleWord(true);
        txtCatatan.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8)); // padding di dalam text area

        JScrollPane scrollCatatan = new JScrollPane(txtCatatan);
        scrollCatatan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        scrollCatatan.setPreferredSize(new Dimension(Integer.MAX_VALUE, 80));
        scrollCatatan.setMinimumSize(new Dimension(100, 50));
        scrollCatatan.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollCatatan.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1)); // Border di scroll pane
        formPanel.add(scrollCatatan);

        // ============================================================
        // TOMBOL AKSI
        // ============================================================
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 15));
        buttonPanel.setBackground(BG_COLOR);

        btnBatal = new JButton("Batal");
        btnBatal.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnBatal.setForeground(TEXT_COLOR);
        btnBatal.setBackground(new Color(220, 220, 220));
        btnBatal.setPreferredSize(new Dimension(100, 38));
        btnBatal.setFocusPainted(false);
        btnBatal.setBorderPainted(false);
        btnBatal.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnSimpan = new JButton(tugasEdit == null ? "Simpan" : "Update");
        btnSimpan.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setBackground(tugasEdit == null ? SECONDARY_COLOR : PRIMARY_COLOR);
        btnSimpan.setPreferredSize(new Dimension(120, 38));
        btnSimpan.setFocusPainted(false);
        btnSimpan.setBorderPainted(false);
        btnSimpan.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effects
        Color simpanColor = tugasEdit == null ? SECONDARY_COLOR : PRIMARY_COLOR;
        Color simpanHover = tugasEdit == null ? new Color(30, 132, 73) : PRIMARY_DARK;

        btnSimpan.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { btnSimpan.setBackground(simpanHover); }
            @Override
            public void mouseExited(MouseEvent e) { btnSimpan.setBackground(simpanColor); }
        });
        btnBatal.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { btnBatal.setBackground(new Color(200, 200, 200)); }
            @Override
            public void mouseExited(MouseEvent e) { btnBatal.setBackground(new Color(220, 220, 220)); }
        });

        buttonPanel.add(btnBatal);
        buttonPanel.add(btnSimpan);

        // ============================================================
        // EVENT HANDLING
        // ============================================================
        btnSimpan.addActionListener(e -> prosesSimpan());
        btnBatal.addActionListener(e -> dispose());

        // Susun ke main panel
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    /**
     * Mengisi form dengan data tugas yang akan diedit
     */
    private void populateForm() {
        if (tugasEdit != null) {
            txtNamaTugas.setText(tugasEdit.getNamaTugas());
            
            // Pastikan kategori tugas yang diedit ada di pilihan JComboBox
            String kat = tugasEdit.getKategori();
            boolean exists = false;
            for (int i = 0; i < cmbKategori.getItemCount(); i++) {
                if (cmbKategori.getItemAt(i).equals(kat)) {
                    exists = true;
                    break;
                }
            }
            if (!exists && kat != null && !kat.trim().isEmpty()) {
                cmbKategori.addItem(kat);
            }
            
            cmbKategori.setSelectedItem(kat);
            cmbPrioritas.setSelectedItem(tugasEdit.getPrioritas());
            
            // Mengisi Deadline & Jam secara dinamis
            String deadlineVal = tugasEdit.getDeadline();
            if (deadlineVal != null && deadlineVal.contains(" ")) {
                String[] parts = deadlineVal.split(" ");
                dpDeadline.setDateFromString(parts[0]);
                chkAllDay.setSelected(false);
                cmbHour.setEnabled(true);
                cmbMinute.setEnabled(true);
                if (parts[1].contains(":")) {
                    String[] timeParts = parts[1].split(":");
                    cmbHour.setSelectedItem(timeParts[0]);
                    cmbMinute.setSelectedItem(timeParts[1]);
                }
            } else {
                dpDeadline.setDateFromString(deadlineVal);
                chkAllDay.setSelected(true);
                cmbHour.setEnabled(false);
                cmbMinute.setEnabled(false);
            }

            cmbStatus.setSelectedItem(tugasEdit.getStatus());
            txtTags.setText(tugasEdit.getTags());
            txtCatatan.setText(tugasEdit.getCatatan());
        }
    }

    /**
     * Proses simpan/update tugas
     */
    private void prosesSimpan() {
        // Ambil nilai dari form
        String namaTugas = txtNamaTugas.getText().trim();
        String kategori  = (String) cmbKategori.getSelectedItem();
        String prioritas = (String) cmbPrioritas.getSelectedItem();
        
        // Gabungkan tanggal dan jam/menit
        String deadline = dpDeadline.getDateString();
        if (!chkAllDay.isSelected()) {
            deadline += " " + cmbHour.getSelectedItem() + ":" + cmbMinute.getSelectedItem();
        }

        String status    = (String) cmbStatus.getSelectedItem();
        String tags      = txtTags.getText().trim();
        String catatan   = txtCatatan.getText().trim();

        // ============================================================
        // VALIDASI INPUT
        // ============================================================

        // Validasi nama tugas (wajib diisi)
        if (namaTugas.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Nama Tugas tidak boleh kosong!",
                "Validasi", JOptionPane.WARNING_MESSAGE);
            txtNamaTugas.requestFocus();
            return;
        }

        // ============================================================
        // PROSES SIMPAN / UPDATE
        // ============================================================
        boolean success;

        if (tugasEdit == null) {
            // ============================================================
            // MODE TAMBAH (menggunakan constructor overloading)
            // ============================================================
            Tugas tugasBaru;

            if (tags.isEmpty() && catatan.isEmpty()) {
                // POLYMORPHISM: Menggunakan Constructor Overloading #1
                // (tanpa tags dan catatan)
                tugasBaru = new Tugas(
                    currentUser.getIdUser(), namaTugas, kategori,
                    prioritas, deadline, status
                );
                System.out.println("[INFO] Menggunakan Constructor #1 (tanpa tags & catatan)");
            } else {
                // POLYMORPHISM: Menggunakan Constructor Overloading #2
                // (dengan tags dan catatan)
                tugasBaru = new Tugas(
                    currentUser.getIdUser(), namaTugas, kategori,
                    prioritas, deadline, status, tags, catatan
                );
                System.out.println("[INFO] Menggunakan Constructor #2 (dengan tags & catatan)");
            }

            success = taskDAO.tambahData(tugasBaru);

            if (success) {
                JOptionPane.showMessageDialog(this,
                    "Tugas berhasil ditambahkan!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Gagal menambahkan tugas!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }

        } else {
            // ============================================================
            // MODE EDIT
            // ============================================================
            tugasEdit.setNamaTugas(namaTugas);
            tugasEdit.setKategori(kategori);
            tugasEdit.setPrioritas(prioritas);
            tugasEdit.setDeadline(deadline);
            tugasEdit.setStatus(status);
            tugasEdit.setTags(tags);
            tugasEdit.setCatatan(catatan);

            success = taskDAO.updateData(tugasEdit);

            if (success) {
                JOptionPane.showMessageDialog(this,
                    "Tugas berhasil diperbarui!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Gagal memperbarui tugas!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ============================================================
    // HELPER METHODS untuk membuat komponen GUI
    // ============================================================

    /**
     * Membuat JLabel dengan style konsisten
     */
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXT_COLOR);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        return label;
    }

    /**
     * Membuat JTextField dengan style konsisten
     */
    private JTextField createTextField(String placeholder) {
        JTextField textField = new JTextField();
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        textField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        textField.setAlignmentX(Component.LEFT_ALIGNMENT);
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));

        // Placeholder effect
        textField.setForeground(TEXT_LIGHT);
        textField.setText(placeholder);

        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (textField.getText().equals(placeholder)) {
                    textField.setText("");
                    textField.setForeground(TEXT_COLOR);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (textField.getText().isEmpty()) {
                    textField.setText(placeholder);
                    textField.setForeground(TEXT_LIGHT);
                }
            }
        });

        return textField;
    }

    /**
     * Membuat JComboBox dengan style konsisten
     */
    private JComboBox<String> createComboBox(String[] options) {
        JComboBox<String> comboBox = new JComboBox<>(options);
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comboBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        comboBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        comboBox.setBackground(Color.WHITE);
        return comboBox;
    }
}
