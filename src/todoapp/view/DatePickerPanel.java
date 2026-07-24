package todoapp.view;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * ============================================================
 * Class DatePickerPanel
 * ============================================================
 * Komponen custom Date Picker untuk Java Swing.
 * Menampilkan text field dengan tombol kalender. Ketika tombol
 * diklik, muncul popup kalender untuk memilih tanggal.
 * 
 * Dibuat tanpa library eksternal - murni Java Swing.
 * ============================================================
 */
public class DatePickerPanel extends JPanel {

    // Tanggal yang dipilih
    private LocalDate selectedDate;

    // Bulan & tahun yang sedang ditampilkan di kalender
    private YearMonth displayedMonth;

    // Komponen utama
    private JTextField txtDate;
    private JButton btnCalendar;

    // Komponen popup kalender
    private JDialog calendarDialog;
    private JPanel daysGridPanel;
    private JLabel lblMonthYear;

    // Format tanggal
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // Konstanta warna
    private static final Color PRIMARY_COLOR   = new Color(41, 128, 185);
    private static final Color PRIMARY_LIGHT   = new Color(214, 234, 248);
    private static final Color SECONDARY_COLOR = new Color(39, 174, 96);
    private static final Color TEXT_COLOR      = new Color(44, 62, 80);
    private static final Color TEXT_LIGHT      = new Color(127, 140, 141);
    private static final Color TODAY_COLOR     = new Color(231, 76, 60);
    private static final Color HOVER_COLOR     = new Color(235, 245, 251);
    private static final Color WEEKEND_COLOR   = new Color(250, 235, 235);
    private static final Color HEADER_BG       = new Color(41, 128, 185);

    /**
     * Constructor DatePickerPanel
     * @param initialDate tanggal awal (null = hari ini)
     */
    public DatePickerPanel(LocalDate initialDate) {
        this.selectedDate = (initialDate != null) ? initialDate : LocalDate.now();
        this.displayedMonth = YearMonth.from(selectedDate);

        setLayout(new BorderLayout(0, 0));
        setOpaque(false);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        setAlignmentX(Component.LEFT_ALIGNMENT);

        createComponents();
    }

    /**
     * Constructor default (tanggal hari ini)
     */
    public DatePickerPanel() {
        this(LocalDate.now());
    }

    /**
     * Membuat komponen text field + tombol kalender
     */
    private void createComponents() {
        // Text field (read-only) menampilkan tanggal terpilih
        txtDate = new JTextField(selectedDate.format(DATE_FORMAT));
        txtDate.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtDate.setEditable(false);
        txtDate.setBackground(Color.WHITE);
        txtDate.setForeground(TEXT_COLOR);
        txtDate.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        txtDate.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Klik text field juga buka kalender
        txtDate.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showCalendarPopup();
            }
        });

        // Tombol kalender
        btnCalendar = new JButton("+");
        btnCalendar.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        btnCalendar.setPreferredSize(new Dimension(42, 36));
        btnCalendar.setBackground(PRIMARY_COLOR);
        btnCalendar.setForeground(Color.WHITE);
        btnCalendar.setFocusPainted(false);
        btnCalendar.setBorderPainted(false);
        btnCalendar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCalendar.setToolTipText("Pilih tanggal dari kalender");

        btnCalendar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnCalendar.setBackground(new Color(31, 97, 141));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btnCalendar.setBackground(PRIMARY_COLOR);
            }
        });

        btnCalendar.addActionListener(e -> showCalendarPopup());

        add(txtDate, BorderLayout.CENTER);
        add(btnCalendar, BorderLayout.EAST);
    }

    /**
     * Menampilkan popup kalender
     */
    private void showCalendarPopup() {
        // Cari parent frame/dialog
        Window parentWindow = SwingUtilities.getWindowAncestor(this);

        if (parentWindow instanceof JDialog) {
            calendarDialog = new JDialog((JDialog) parentWindow, "Pilih Tanggal", true);
        } else if (parentWindow instanceof JFrame) {
            calendarDialog = new JDialog((JFrame) parentWindow, "Pilih Tanggal", true);
        } else {
            calendarDialog = new JDialog((Frame) null, "Pilih Tanggal", true);
        }

        calendarDialog.setUndecorated(true);
        calendarDialog.setSize(340, 350);
        calendarDialog.setResizable(false);

        // Posisikan di bawah text field
        Point location = txtDate.getLocationOnScreen();
        calendarDialog.setLocation(location.x, location.y + txtDate.getHeight() + 4);

        // Buat konten kalender
        JPanel calendarPanel = createCalendarPanel();
        calendarDialog.setContentPane(calendarPanel);

        // Tutup saat klik di luar
        calendarDialog.addWindowFocusListener(new WindowFocusListener() {
            @Override
            public void windowGainedFocus(WindowEvent e) {}
            @Override
            public void windowLostFocus(WindowEvent e) {
                calendarDialog.dispose();
            }
        });

        calendarDialog.setVisible(true);
    }

    /**
     * Membuat panel kalender lengkap
     */
    private JPanel createCalendarPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180), 1),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));

        // ============ HEADER: Navigasi Bulan ============
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(HEADER_BG);
        headerPanel.setPreferredSize(new Dimension(0, 45));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Tombol bulan sebelumnya
        JButton btnPrev = createNavButton("<");
        btnPrev.addActionListener(e -> {
            displayedMonth = displayedMonth.minusMonths(1);
            refreshCalendar();
        });

        // Tombol bulan berikutnya
        JButton btnNext = createNavButton(">");
        btnNext.addActionListener(e -> {
            displayedMonth = displayedMonth.plusMonths(1);
            refreshCalendar();
        });

        // Label bulan & tahun
        lblMonthYear = new JLabel("", SwingConstants.CENTER);
        lblMonthYear.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblMonthYear.setForeground(Color.WHITE);
        updateMonthYearLabel();

        headerPanel.add(btnPrev, BorderLayout.WEST);
        headerPanel.add(lblMonthYear, BorderLayout.CENTER);
        headerPanel.add(btnNext, BorderLayout.EAST);

        // ============ NAMA HARI ============
        JPanel dayNamesPanel = new JPanel(new GridLayout(1, 7, 1, 0));
        dayNamesPanel.setBackground(new Color(245, 248, 250));
        dayNamesPanel.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        String[] dayNames = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};
        for (int i = 0; i < dayNames.length; i++) {
            JLabel lbl = new JLabel(dayNames[i], SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setForeground(i >= 5 ? TODAY_COLOR : TEXT_LIGHT);
            dayNamesPanel.add(lbl);
        }

        // ============ GRID TANGGAL ============
        daysGridPanel = new JPanel(new GridLayout(6, 7, 1, 1));
        daysGridPanel.setBackground(new Color(230, 230, 230));
        daysGridPanel.setBorder(BorderFactory.createEmptyBorder(2, 8, 4, 8));
        populateDaysGrid();

        // ============ FOOTER: Tombol Hari Ini ============
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        footerPanel.setBackground(Color.WHITE);
        footerPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)));

        JButton btnToday = new JButton("Hari Ini (" + LocalDate.now().format(DATE_FORMAT) + ")");
        btnToday.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnToday.setForeground(Color.WHITE);
        btnToday.setBackground(SECONDARY_COLOR);
        btnToday.setFocusPainted(false);
        btnToday.setBorderPainted(false);
        btnToday.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnToday.setPreferredSize(new Dimension(220, 30));
        btnToday.addActionListener(e -> {
            selectDate(LocalDate.now());
        });
        btnToday.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { btnToday.setBackground(new Color(30, 132, 73)); }
            @Override
            public void mouseExited(MouseEvent e) { btnToday.setBackground(SECONDARY_COLOR); }
        });

        footerPanel.add(btnToday);

        // Susun semua
        JPanel topSection = new JPanel(new BorderLayout());
        topSection.add(headerPanel, BorderLayout.NORTH);
        topSection.add(dayNamesPanel, BorderLayout.SOUTH);

        mainPanel.add(topSection, BorderLayout.NORTH);
        mainPanel.add(daysGridPanel, BorderLayout.CENTER);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        return mainPanel;
    }

    /**
     * Mengisi grid dengan tombol-tombol tanggal
     */
    private void populateDaysGrid() {
        daysGridPanel.removeAll();

        LocalDate firstOfMonth = displayedMonth.atDay(1);
        int dayOfWeekValue = firstOfMonth.getDayOfWeek().getValue(); // 1=Senin, 7=Minggu
        int daysInMonth = displayedMonth.lengthOfMonth();

        // Bulan sebelumnya (hari-hari abu)
        YearMonth prevMonth = displayedMonth.minusMonths(1);
        int prevMonthDays = prevMonth.lengthOfMonth();

        int startOffset = dayOfWeekValue - 1; // Berapa sel kosong sebelum tanggal 1

        LocalDate today = LocalDate.now();

        // Total sel = 42 (6 baris x 7 kolom)
        for (int cell = 0; cell < 42; cell++) {
            JButton dayButton = new JButton();
            dayButton.setFont(new Font("Segoe UI", Font.PLAIN, 11)); // Slightly smaller font to guarantee fit
            dayButton.setFocusPainted(false);
            dayButton.setBorderPainted(false);
            dayButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            dayButton.setMargin(new Insets(0, 0, 0, 0));
            dayButton.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2)); // Clears Nimbus button padding to prevent truncation

            int dayColumn = cell % 7; // 0=Senin, 5=Sabtu, 6=Minggu
            boolean isWeekend = (dayColumn >= 5);

            if (cell < startOffset) {
                // Hari dari bulan sebelumnya
                int day = prevMonthDays - startOffset + cell + 1;
                dayButton.setText(String.valueOf(day));
                dayButton.setForeground(new Color(200, 200, 200));
                dayButton.setBackground(Color.WHITE);
                dayButton.setEnabled(false);

            } else if (cell < startOffset + daysInMonth) {
                // Hari dari bulan ini
                int day = cell - startOffset + 1;
                LocalDate thisDate = displayedMonth.atDay(day);
                dayButton.setText(String.valueOf(day));

                if (thisDate.equals(selectedDate)) {
                    // Tanggal yang sedang dipilih
                    dayButton.setBackground(PRIMARY_COLOR);
                    dayButton.setForeground(Color.WHITE);
                    dayButton.setFont(dayButton.getFont().deriveFont(Font.BOLD));
                } else if (thisDate.equals(today)) {
                    // Hari ini
                    dayButton.setBackground(Color.WHITE);
                    dayButton.setForeground(TODAY_COLOR);
                    dayButton.setFont(dayButton.getFont().deriveFont(Font.BOLD));
                    dayButton.setBorderPainted(true);
                    dayButton.setBorder(BorderFactory.createLineBorder(TODAY_COLOR, 2));
                } else if (isWeekend) {
                    dayButton.setBackground(WEEKEND_COLOR);
                    dayButton.setForeground(new Color(180, 80, 80));
                } else {
                    dayButton.setBackground(Color.WHITE);
                    dayButton.setForeground(TEXT_COLOR);
                }

                // Hover effect
                final Color originalBg = dayButton.getBackground();
                final Color originalFg = dayButton.getForeground();
                final boolean isSelected = thisDate.equals(selectedDate);

                dayButton.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (!isSelected) {
                            dayButton.setBackground(PRIMARY_LIGHT);
                            dayButton.setForeground(PRIMARY_COLOR);
                        }
                    }
                    @Override
                    public void mouseExited(MouseEvent e) {
                        if (!isSelected) {
                            dayButton.setBackground(originalBg);
                            dayButton.setForeground(originalFg);
                        }
                    }
                });

                // Klik untuk memilih tanggal
                dayButton.addActionListener(e -> selectDate(thisDate));

            } else {
                // Hari dari bulan berikutnya
                int day = cell - startOffset - daysInMonth + 1;
                dayButton.setText(String.valueOf(day));
                dayButton.setForeground(new Color(200, 200, 200));
                dayButton.setBackground(Color.WHITE);
                dayButton.setEnabled(false);
            }

            daysGridPanel.add(dayButton);
        }

        daysGridPanel.revalidate();
        daysGridPanel.repaint();
    }

    /**
     * Memilih tanggal dan menutup popup
     */
    private void selectDate(LocalDate date) {
        this.selectedDate = date;
        this.displayedMonth = YearMonth.from(date);
        txtDate.setText(date.format(DATE_FORMAT));

        if (calendarDialog != null && calendarDialog.isVisible()) {
            calendarDialog.dispose();
        }
    }

    /**
     * Refresh tampilan kalender (navigasi bulan)
     */
    private void refreshCalendar() {
        updateMonthYearLabel();
        populateDaysGrid();
    }

    /**
     * Update label bulan & tahun
     */
    private void updateMonthYearLabel() {
        if (lblMonthYear != null) {
            String monthName = displayedMonth.getMonth()
                .getDisplayName(TextStyle.FULL, new Locale("id", "ID"));
            // Capitalize first letter
            monthName = monthName.substring(0, 1).toUpperCase() + monthName.substring(1);
            lblMonthYear.setText(monthName + " " + displayedMonth.getYear());
        }
    }

    /**
     * Membuat tombol navigasi (prev/next)
     */
    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(HEADER_BG);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(40, 35));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(31, 97, 141));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(HEADER_BG);
            }
        });

        return btn;
    }

    // ============================================================
    // PUBLIC API
    // ============================================================

    /**
     * Mendapatkan tanggal yang dipilih dalam format String (YYYY-MM-DD)
     * @return tanggal terpilih sebagai String
     */
    public String getDateString() {
        return selectedDate.format(DATE_FORMAT);
    }

    /**
     * Mendapatkan tanggal yang dipilih sebagai objek LocalDate
     * @return tanggal terpilih
     */
    public LocalDate getDate() {
        return selectedDate;
    }

    /**
     * Mengatur tanggal dari String (format YYYY-MM-DD)
     * @param dateStr tanggal dalam format YYYY-MM-DD
     */
    public void setDateFromString(String dateStr) {
        try {
            this.selectedDate = LocalDate.parse(dateStr, DATE_FORMAT);
            this.displayedMonth = YearMonth.from(selectedDate);
            txtDate.setText(dateStr);
        } catch (Exception e) {
            System.err.println("[WARNING] Format tanggal tidak valid: " + dateStr);
        }
    }

    /**
     * Mengatur tanggal dari objek LocalDate
     * @param date tanggal baru
     */
    public void setDate(LocalDate date) {
        this.selectedDate = date;
        this.displayedMonth = YearMonth.from(date);
        txtDate.setText(date.format(DATE_FORMAT));
    }
}
