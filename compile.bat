@echo off
REM ============================================================
REM Script untuk COMPILE aplikasi TaskTracker
REM Pastikan JDK sudah terinstall dan JAVA_HOME sudah diset
REM Pastikan file sqlite-jdbc-*.jar ada di folder lib/
REM ============================================================

echo ============================================
echo   Compiling TaskTracker Application...
echo ============================================
echo.

REM Cek apakah folder lib berisi SQLite JDBC driver
if not exist "lib\sqlite-jdbc-3.49.1.0.jar" (
    echo [ERROR] File sqlite-jdbc-3.49.1.0.jar tidak ditemukan di folder lib/
    echo Silakan download dari: https://github.com/xerial/sqlite-jdbc/releases
    echo Letakkan file JAR di folder lib/
    echo.
    pause
    exit /b 1
)

REM Buat folder output jika belum ada
if not exist "bin" mkdir bin

REM Compile semua file Java
javac -d bin -cp "lib\sqlite-jdbc-3.49.1.0.jar" src\todoapp\model\Aktivitas.java src\todoapp\model\User.java src\todoapp\model\Tugas.java src\todoapp\dao\DatabaseOperations.java src\todoapp\dao\DatabaseConnection.java src\todoapp\dao\UserDAO.java src\todoapp\dao\TaskDAO.java src\todoapp\view\LoginFrame.java src\todoapp\view\DashboardFrame.java src\todoapp\view\TaskFormDialog.java src\todoapp\view\DatePickerPanel.java src\todoapp\Main.java

if %ERRORLEVEL% EQU 0 (
    echo.
    echo [SUKSES] Kompilasi berhasil!
    echo File .class tersimpan di folder bin/
    echo Jalankan 'run.bat' untuk menjalankan aplikasi.
) else (
    echo.
    echo [GAGAL] Kompilasi gagal! Periksa error di atas.
)

echo.
pause
