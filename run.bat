@echo off
REM ============================================================
REM Script untuk MENJALANKAN aplikasi TaskTracker
REM Pastikan sudah menjalankan compile.bat terlebih dahulu
REM ============================================================

echo ============================================
echo   Starting TaskTracker Application...
echo ============================================
echo.

REM Cek apakah folder bin sudah ada (sudah dikompilasi)
if not exist "bin\todoapp\Main.class" (
    echo [ERROR] Aplikasi belum dikompilasi!
    echo Jalankan 'compile.bat' terlebih dahulu.
    echo.
    pause
    exit /b 1
)

REM Jalankan aplikasi
java -cp "bin;lib\sqlite-jdbc-3.49.1.0.jar" todoapp.Main

echo.
pause
