-- ============================================================
-- SQL Script untuk membuat struktur database To-Do List App
-- Database: SQLite
-- Proyek Akhir Semester - Task Tracker Application
-- ============================================================

-- Mengaktifkan Foreign Key di SQLite
PRAGMA foreign_keys = ON;

-- ============================================================
-- TABEL 1: users
-- Menyimpan data pengguna aplikasi
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    id_user   INTEGER PRIMARY KEY AUTOINCREMENT,
    username  TEXT    NOT NULL UNIQUE,
    password  TEXT    NOT NULL
);

-- ============================================================
-- TABEL 2: tasks
-- Menyimpan data tugas/task milik pengguna
-- Relasi: id_user adalah Foreign Key yang merujuk ke tabel users
-- ============================================================
CREATE TABLE IF NOT EXISTS tasks (
    id_task    INTEGER PRIMARY KEY AUTOINCREMENT,
    id_user    INTEGER NOT NULL,
    nama_tugas TEXT    NOT NULL,
    kategori   TEXT    NOT NULL DEFAULT 'Lainnya',
    prioritas  TEXT    NOT NULL DEFAULT 'Sedang',
    deadline   TEXT    NOT NULL,  -- Format: YYYY-MM-DD
    status     TEXT    NOT NULL DEFAULT 'Belum Mulai',
    tags       TEXT,              -- Opsional
    catatan    TEXT,              -- Opsional
    FOREIGN KEY (id_user) REFERENCES users(id_user) ON DELETE CASCADE
);

-- ============================================================
-- Data Awal: Insert user default untuk pengujian
-- Username: admin | Password: admin123
-- ============================================================
INSERT OR IGNORE INTO users (username, password) VALUES ('admin', 'admin123');

-- ============================================================
-- Contoh data tugas untuk pengujian (opsional, bisa dihapus)
-- ============================================================
-- INSERT INTO tasks (id_user, nama_tugas, kategori, prioritas, deadline, status, tags, catatan)
-- VALUES (1, 'Buat Laporan Akhir', 'Kuliah', 'Tinggi', '2026-07-01', 'Dalam Progress', 'laporan,semester', 'Deadline minggu depan');
