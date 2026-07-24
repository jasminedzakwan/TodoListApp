package todoapp.dao;

import java.util.List;

/**
 * ============================================================
 * KONSEP OOP: ABSTRACTION (Interface)
 * ============================================================
 * Interface DatabaseOperations mendefinisikan kontrak (contract)
 * berupa method-method abstrak untuk operasi CRUD (Create, Read,
 * Update, Delete) pada database.
 * 
 * Interface ini WAJIB diimplementasikan oleh setiap class DAO
 * (Data Access Object), seperti UserDAO dan TaskDAO. Setiap class
 * yang mengimplementasikan interface ini HARUS menyediakan
 * implementasi konkret untuk semua method abstrak.
 * 
 * Method abstrak yang didefinisikan:
 * - tambahData(T data)  : Menambahkan data baru ke database
 * - hapusData(int id)    : Menghapus data dari database berdasarkan ID
 * - updateData(T data)   : Memperbarui data yang sudah ada di database
 * - ambilData()          : Mengambil seluruh data dari database
 * 
 * Menggunakan Generic Type <T> (Generics) agar interface ini
 * fleksibel dan dapat digunakan untuk berbagai tipe objek
 * (User, Tugas, dll) tanpa perlu membuat interface terpisah.
 * ============================================================
 */
public interface DatabaseOperations<T> {

    /**
     * Method abstrak untuk menambahkan data baru ke database.
     * Implementasi di class DAO akan berisi query INSERT SQL.
     * 
     * @param data objek yang akan ditambahkan ke database
     * @return true jika operasi berhasil, false jika gagal
     */
    boolean tambahData(T data);

    /**
     * Method abstrak untuk menghapus data dari database berdasarkan ID.
     * Implementasi di class DAO akan berisi query DELETE SQL.
     * 
     * @param id Primary Key dari data yang akan dihapus
     * @return true jika operasi berhasil, false jika gagal
     */
    boolean hapusData(int id);

    /**
     * Method abstrak untuk memperbarui data yang sudah ada di database.
     * Implementasi di class DAO akan berisi query UPDATE SQL.
     * 
     * @param data objek dengan data yang sudah diperbarui
     * @return true jika operasi berhasil, false jika gagal
     */
    boolean updateData(T data);

    /**
     * Method abstrak untuk mengambil seluruh data dari database.
     * Implementasi di class DAO akan berisi query SELECT SQL.
     * 
     * @return List yang berisi semua objek data dari database
     */
    List<T> ambilData();
}
