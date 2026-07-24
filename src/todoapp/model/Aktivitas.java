package todoapp.model;

/**
 * ============================================================
 * KONSEP OOP: INHERITANCE (Parent Class / Superclass)
 * ============================================================
 * Class Aktivitas adalah parent class (superclass) yang memiliki
 * atribut dasar 'nama' dan 'tanggal'. Class ini akan di-extend
 * oleh class Tugas untuk mewarisi atribut-atribut dasarnya.
 * 
 * Selain itu, class ini juga menerapkan ENCAPSULATION dengan
 * menjadikan atribut sebagai 'private' dan menyediakan getter/setter.
 * ============================================================
 */
public class Aktivitas {

    // ============================================================
    // KONSEP OOP: ENCAPSULATION
    // Atribut menggunakan access modifier 'private' sehingga
    // tidak dapat diakses langsung dari luar class.
    // Akses dilakukan melalui method getter dan setter.
    // ============================================================
    private String nama;
    private String tanggal; // Format: YYYY-MM-DD

    /**
     * Constructor class Aktivitas
     * @param nama    nama aktivitas
     * @param tanggal tanggal aktivitas (format YYYY-MM-DD)
     */
    public Aktivitas(String nama, String tanggal) {
        this.nama = nama;
        this.tanggal = tanggal;
    }

    // ============================================================
    // ENCAPSULATION: Getter dan Setter Methods
    // Method publik untuk mengakses dan mengubah atribut private
    // ============================================================

    /**
     * Getter untuk atribut nama
     * @return nama aktivitas
     */
    public String getNama() {
        return nama;
    }

    /**
     * Setter untuk atribut nama
     * @param nama nama aktivitas baru
     */
    public void setNama(String nama) {
        this.nama = nama;
    }

    /**
     * Getter untuk atribut tanggal
     * @return tanggal aktivitas
     */
    public String getTanggal() {
        return tanggal;
    }

    /**
     * Setter untuk atribut tanggal
     * @param tanggal tanggal aktivitas baru (format YYYY-MM-DD)
     */
    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }
}
