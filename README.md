# TaskTracker - Aplikasi To-Do List Desktop

## Deskripsi
Aplikasi desktop **To-Do List / Task Tracker** berbasis Java Swing dengan database SQLite.
Dibuat sebagai proyek akhir semester dengan penerapan konsep Object-Oriented Programming (OOP).

---

## Teknologi yang Digunakan
- **Bahasa**: Java (JDK 8+)
- **GUI**: Java Swing (JFrame, JPanel, JTable, JComboBox, dll.)
- **Database**: SQLite (via JDBC - sqlite-jdbc driver)
- **Build**: Manual compilation / IDE

---

## Struktur Proyek
```
TodoListApp/
├── src/
│   └── todoapp/
│       ├── model/                          # Package Model
│       │   ├── Aktivitas.java              # Parent class (Inheritance)
│       │   ├── Tugas.java                  # Child class (Inheritance + Polymorphism)
│       │   └── User.java                   # Model User (Encapsulation)
│       ├── dao/                            # Package DAO (Database)
│       │   ├── DatabaseOperations.java     # Interface (Abstraction)
│       │   ├── DatabaseConnection.java     # Koneksi SQLite
│       │   ├── UserDAO.java                # DAO untuk tabel users
│       │   └── TaskDAO.java                # DAO untuk tabel tasks
│       ├── view/                           # Package View (GUI)
│       │   ├── LoginFrame.java             # Halaman Login
│       │   ├── DashboardFrame.java         # Halaman Dashboard
│       │   └── TaskFormDialog.java         # Dialog Tambah/Edit Tugas
│       └── Main.java                       # Entry Point Aplikasi
├── sql/
│   └── create_tables.sql                   # Query SQL pembuatan tabel
├── lib/
│   └── sqlite-jdbc-3.49.1.0.jar            # SQLite JDBC Driver (download manual)
├── compile.bat                             # Script kompilasi
├── run.bat                                 # Script menjalankan aplikasi
└── README.md                               # Dokumentasi ini
```

---

## Konsep OOP yang Diterapkan

### 1. Encapsulation
- **Lokasi**: `User.java`, `Aktivitas.java`, `Tugas.java`
- **Penjelasan**: Semua atribut pada class model menggunakan access modifier `private`. Akses ke atribut dilakukan melalui method `getter` dan `setter` yang bersifat `public`.
- **Contoh**:
```java
private String nama;        // Atribut private
public String getNama() { return nama; }      // Getter
public void setNama(String nama) { this.nama = nama; }  // Setter
```

### 2. Inheritance
- **Lokasi**: `Aktivitas.java` (parent) → `Tugas.java` (child)
- **Penjelasan**: Class `Tugas` meng-extend class `Aktivitas` menggunakan keyword `extends`. `Tugas` mewarisi atribut `nama` dan `tanggal` dari `Aktivitas`, serta menambahkan atribut spesifik seperti `prioritas`, `status`, `kategori`, `tags`, dan `catatan`.
- **Contoh**:
```java
public class Aktivitas {                    // Parent class
    private String nama;
    private String tanggal;
}

public class Tugas extends Aktivitas {      // Child class
    private String prioritas;               // Atribut tambahan
    private String status;
}
```

### 3. Polymorphism (Overloading)
- **Lokasi**: `Tugas.java`
- **Penjelasan**: Class `Tugas` memiliki 3 constructor dengan parameter berbeda (constructor overloading). Java memilih constructor yang tepat berdasarkan jumlah dan tipe argumen yang diberikan.
- **Contoh**:
```java
// Constructor #1: Input wajib saja (tanpa tags dan catatan)
public Tugas(int idUser, String namaTugas, String kategori,
             String prioritas, String deadline, String status) { ... }

// Constructor #2: Full input (dengan tags dan catatan)
public Tugas(int idUser, String namaTugas, String kategori,
             String prioritas, String deadline, String status,
             String tags, String catatan) { ... }

// Constructor #3: Lengkap dengan idTask (dari database)
public Tugas(int idTask, int idUser, String namaTugas, ...) { ... }
```

### 4. Abstraction (Interface)
- **Lokasi**: `DatabaseOperations.java` (interface), `UserDAO.java` & `TaskDAO.java` (implementasi)
- **Penjelasan**: Interface `DatabaseOperations<T>` mendefinisikan kontrak method abstrak untuk operasi CRUD. Class `UserDAO` dan `TaskDAO` mengimplementasikan interface ini.
- **Contoh**:
```java
public interface DatabaseOperations<T> {    // Interface
    boolean tambahData(T data);
    boolean hapusData(int id);
    boolean updateData(T data);
    List<T> ambilData();
}

public class UserDAO implements DatabaseOperations<User> {  // Implementasi
    @Override
    public boolean tambahData(User user) { ... }
    // ... implementasi method lainnya
}
```

---

## Struktur Database

### Tabel `users`
| Kolom     | Tipe    | Keterangan            |
|-----------|---------|-----------------------|
| id_user   | INTEGER | Primary Key, Auto Inc |
| username  | TEXT    | NOT NULL, UNIQUE      |
| password  | TEXT    | NOT NULL              |

### Tabel `tasks`
| Kolom      | Tipe    | Keterangan                              |
|------------|---------|-----------------------------------------|
| id_task    | INTEGER | Primary Key, Auto Inc                   |
| id_user    | INTEGER | Foreign Key → users(id_user)            |
| nama_tugas | TEXT    | NOT NULL                                |
| kategori   | TEXT    | NOT NULL, Default: 'Lainnya'            |
| prioritas  | TEXT    | NOT NULL, Default: 'Sedang'             |
| deadline   | TEXT    | NOT NULL, Format: YYYY-MM-DD            |
| status     | TEXT    | NOT NULL, Default: 'Belum Mulai'        |
| tags       | TEXT    | Opsional                                |
| catatan    | TEXT    | Opsional                                |

---

## Cara Menjalankan Aplikasi

### Prasyarat
1. **JDK 8 atau lebih baru** sudah terinstall
2. **SQLite JDBC Driver** - Download dari:
   https://github.com/xerial/sqlite-jdbc/releases
   - Download file `sqlite-jdbc-3.49.1.0.jar` (atau versi terbaru)
   - Letakkan di folder `lib/`

### Langkah-langkah

#### Menggunakan Command Line:
```bash
# 1. Compile
compile.bat

# 2. Jalankan
run.bat
```

#### Menggunakan IDE (IntelliJ IDEA / Eclipse / NetBeans):
1. Buka project folder di IDE
2. Tambahkan `lib/sqlite-jdbc-3.49.1.0.jar` ke Build Path / Libraries
3. Set `todoapp.Main` sebagai Main Class
4. Run

---

## Akun Default
| Username | Password  |
|----------|-----------|
| admin    | admin123  |

> Anda juga bisa mendaftarkan akun baru melalui tombol "Daftar" di halaman login.

---

## Fitur Aplikasi
1. **Login & Registrasi** - Autentikasi user dengan database
2. **Dashboard** - Ringkasan statistik tugas dan daftar tugas dalam tabel
3. **Tambah Tugas** - Form lengkap dengan validasi input
4. **Edit Tugas** - Mengubah data tugas yang sudah ada
5. **Update Status** - Mengubah status tugas (Belum Mulai / Dalam Progress / Sudah Selesai)
6. **Hapus Tugas** - Menghapus tugas dengan konfirmasi
7. **Logout** - Kembali ke halaman login

---

## Dibuat Untuk
Proyek Akhir Semester - Pemrograman Berorientasi Objek (OOP)
