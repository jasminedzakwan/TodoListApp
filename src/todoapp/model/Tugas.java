package todoapp.model;

/**
 * ============================================================
 * KONSEP OOP: INHERITANCE (Child Class / Subclass)
 * ============================================================
 * Class Tugas meng-extend (mewarisi) class Aktivitas (parent class).
 * Dengan inheritance, Tugas secara otomatis memiliki atribut
 * 'nama' dan 'tanggal' dari Aktivitas, lalu menambahkan
 * atribut-atribut spesifik seperti prioritas, status, kategori,
 * tags, dan catatan.
 * 
 * Keyword 'extends' menunjukkan hubungan IS-A:
 * "Tugas IS-A Aktivitas" (Tugas adalah sebuah Aktivitas)
 * ============================================================
 *
 * KONSEP OOP: POLYMORPHISM (Constructor Overloading)
 * ============================================================
 * Class ini memiliki beberapa constructor dengan parameter berbeda:
 * 1. Constructor #1: Input WAJIB saja (tanpa tags dan catatan)
 * 2. Constructor #2: FULL input (lengkap dengan tags dan catatan)
 * 3. Constructor #3: Lengkap termasuk idTask (untuk data dari DB)
 * 
 * Ini adalah contoh method/constructor overloading, yaitu salah
 * satu bentuk dari compile-time polymorphism. Java menentukan
 * constructor mana yang dipanggil berdasarkan jumlah dan tipe
 * parameter yang diberikan.
 * ============================================================
 *
 * KONSEP OOP: ENCAPSULATION
 * ============================================================
 * Semua atribut spesifik Tugas menggunakan access modifier 'private'
 * dan diakses melalui getter/setter.
 * ============================================================
 */
public class Tugas extends Aktivitas {  // <-- INHERITANCE: extends Aktivitas

    // ============================================================
    // ENCAPSULATION: Atribut private spesifik class Tugas
    // Atribut 'nama' dan 'tanggal' sudah diwarisi dari Aktivitas
    // ============================================================
    private int idTask;
    private int idUser;
    private String kategori;    // Kuliah, Organisasi, Client, Lainnya
    private String prioritas;   // Rendah, Sedang, Tinggi
    private String status;      // Belum Mulai, Dalam Progress, Sudah Selesai
    private String tags;        // Opsional
    private String catatan;     // Opsional

    /**
     * ============================================================
     * POLYMORPHISM: Constructor Overloading #1
     * ============================================================
     * Constructor untuk input WAJIB saja (tanpa tags dan catatan).
     * Digunakan ketika user hanya mengisi field yang required.
     * 
     * @param idUser     ID pengguna pemilik tugas
     * @param namaTugas  nama tugas
     * @param kategori   kategori tugas
     * @param prioritas  tingkat prioritas
     * @param deadline   tanggal deadline (YYYY-MM-DD)
     * @param status     status tugas
     */
    public Tugas(int idUser, String namaTugas, String kategori,
                 String prioritas, String deadline, String status) {
        // Memanggil constructor parent class (Aktivitas) dengan super()
        // Ini menunjukkan bahwa Tugas mewarisi inisialisasi dari Aktivitas
        super(namaTugas, deadline);
        this.idUser = idUser;
        this.kategori = kategori;
        this.prioritas = prioritas;
        this.status = status;
        this.tags = "";       // Default kosong karena opsional
        this.catatan = "";    // Default kosong karena opsional
    }

    /**
     * ============================================================
     * POLYMORPHISM: Constructor Overloading #2
     * ============================================================
     * Constructor untuk FULL INPUT (lengkap dengan tags dan catatan).
     * Digunakan ketika user mengisi semua field termasuk opsional.
     * 
     * Perhatikan perbedaan jumlah parameter dengan Constructor #1.
     * Java secara otomatis memilih constructor yang tepat berdasarkan
     * jumlah dan tipe argumen yang diberikan (compile-time polymorphism).
     * 
     * @param idUser     ID pengguna pemilik tugas
     * @param namaTugas  nama tugas
     * @param kategori   kategori tugas
     * @param prioritas  tingkat prioritas
     * @param deadline   tanggal deadline (YYYY-MM-DD)
     * @param status     status tugas
     * @param tags       tag/label tugas (opsional)
     * @param catatan    catatan tambahan (opsional)
     */
    public Tugas(int idUser, String namaTugas, String kategori,
                 String prioritas, String deadline, String status,
                 String tags, String catatan) {
        super(namaTugas, deadline);  // Memanggil constructor parent
        this.idUser = idUser;
        this.kategori = kategori;
        this.prioritas = prioritas;
        this.status = status;
        this.tags = (tags != null) ? tags : "";
        this.catatan = (catatan != null) ? catatan : "";
    }

    /**
     * ============================================================
     * POLYMORPHISM: Constructor Overloading #3
     * ============================================================
     * Constructor lengkap termasuk idTask.
     * Digunakan saat mengambil data dari database yang sudah memiliki
     * ID task (Primary Key auto-generated).
     * 
     * @param idTask     ID tugas dari database
     * @param idUser     ID pengguna pemilik tugas
     * @param namaTugas  nama tugas
     * @param kategori   kategori tugas
     * @param prioritas  tingkat prioritas
     * @param deadline   tanggal deadline (YYYY-MM-DD)
     * @param status     status tugas
     * @param tags       tag/label tugas
     * @param catatan    catatan tambahan
     */
    public Tugas(int idTask, int idUser, String namaTugas, String kategori,
                 String prioritas, String deadline, String status,
                 String tags, String catatan) {
        super(namaTugas, deadline);  // Memanggil constructor parent
        this.idTask = idTask;
        this.idUser = idUser;
        this.kategori = kategori;
        this.prioritas = prioritas;
        this.status = status;
        this.tags = (tags != null) ? tags : "";
        this.catatan = (catatan != null) ? catatan : "";
    }

    // ============================================================
    // ENCAPSULATION: Getter dan Setter Methods
    // Menyediakan akses terkontrol ke atribut-atribut private
    // ============================================================

    public int getIdTask() {
        return idTask;
    }

    public void setIdTask(int idTask) {
        this.idTask = idTask;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getPrioritas() {
        return prioritas;
    }

    public void setPrioritas(String prioritas) {
        this.prioritas = prioritas;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    // ============================================================
    // Convenience Methods
    // Method pembantu yang memanfaatkan method dari parent class
    // (menunjukkan penggunaan inheritance dalam akses data)
    // ============================================================

    /**
     * Mengambil nama tugas (mengakses getNama() dari parent Aktivitas)
     */
    public String getNamaTugas() {
        return getNama();  // Memanggil method dari parent class
    }

    /**
     * Mengatur nama tugas (mengakses setNama() dari parent Aktivitas)
     */
    public void setNamaTugas(String namaTugas) {
        setNama(namaTugas);  // Memanggil method dari parent class
    }

    /**
     * Mengambil deadline (mengakses getTanggal() dari parent Aktivitas)
     */
    public String getDeadline() {
        return getTanggal();  // Memanggil method dari parent class
    }

    /**
     * Mengatur deadline (mengakses setTanggal() dari parent Aktivitas)
     */
    public void setDeadline(String deadline) {
        setTanggal(deadline);  // Memanggil method dari parent class
    }

    /**
     * Representasi string dari objek Tugas (untuk debugging)
     */
    @Override
    public String toString() {
        return "Tugas{" +
                "idTask=" + idTask +
                ", idUser=" + idUser +
                ", namaTugas='" + getNama() + '\'' +
                ", kategori='" + kategori + '\'' +
                ", prioritas='" + prioritas + '\'' +
                ", deadline='" + getTanggal() + '\'' +
                ", status='" + status + '\'' +
                ", tags='" + tags + '\'' +
                ", catatan='" + catatan + '\'' +
                '}';
    }
}
