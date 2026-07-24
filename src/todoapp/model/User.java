package todoapp.model;

/**
 * ============================================================
 * KONSEP OOP: ENCAPSULATION
 * ============================================================
 * Class User menerapkan encapsulation dengan menjadikan semua
 * atribut sebagai 'private' dan menyediakan method getter
 * serta setter untuk mengakses dan mengubah nilainya.
 * 
 * Atribut private:
 * - idUser   : ID unik pengguna (Primary Key)
 * - username : Nama pengguna untuk login
 * - password : Kata sandi pengguna
 * ============================================================
 */
public class User {

    // ============================================================
    // ENCAPSULATION: Semua atribut menggunakan access modifier 'private'
    // ============================================================
    private int idUser;
    private String username;
    private String password;

    /**
     * Constructor tanpa ID (untuk registrasi user baru)
     * @param username nama pengguna
     * @param password kata sandi
     */
    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    /**
     * Constructor dengan ID (untuk data dari database)
     * @param idUser   ID pengguna
     * @param username nama pengguna
     * @param password kata sandi
     */
    public User(int idUser, String username, String password) {
        this.idUser = idUser;
        this.username = username;
        this.password = password;
    }

    // ============================================================
    // ENCAPSULATION: Getter dan Setter Methods
    // Menyediakan akses terkontrol ke atribut private
    // ============================================================

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "User{idUser=" + idUser + ", username='" + username + "'}";
    }
}
