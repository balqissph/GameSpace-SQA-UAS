@echo off
echo ============================================
echo   GameSpace - PHP Code Coverage (Xdebug)
echo ============================================

cd /d "%~dp0"

echo.
echo [CEK] Memastikan PHP tersedia...
php -v
if errorlevel 1 (
    echo GAGAL: PHP tidak ditemukan di PATH.
    echo Pastikan XAMPP sudah diinstall dan tambahkan C:\xampp\php ke PATH.
    pause
    exit /b 1
)

echo.
echo [CEK] Memastikan Xdebug aktif...
php -m | findstr /i "xdebug" > nul
if errorlevel 1 (
    echo PERINGATAN: Xdebug tidak terdeteksi!
    echo.
    echo Cara mengaktifkan Xdebug di XAMPP:
    echo 1. Buka C:\xampp\php\php.ini
    echo 2. Cari baris yang mengandung "xdebug" lalu hapus titik koma di depannya
    echo    Contoh: ;zend_extension=xdebug  --^>  zend_extension=xdebug
    echo 3. Tambahkan baris berikut di bagian bawah php.ini:
    echo    [xdebug]
    echo    xdebug.mode=coverage
    echo    xdebug.start_with_request=yes
    echo 4. Simpan php.ini lalu jalankan script ini lagi.
    echo.
    pause
    exit /b 1
)
echo Xdebug terdeteksi!

echo.
echo [CEK] Memastikan Xdebug mode coverage aktif...
php -r "if (!in_array('coverage', explode(',', ini_get('xdebug.mode')))) { echo 'MODE_SALAH'; } else { echo 'MODE_OK'; }"  > nul 2>&1

echo.
echo [1/3] Membersihkan laporan lama...
if exist "coverage-report" rmdir /s /q "coverage-report"
mkdir "coverage-report\html"

echo.
echo [2/3] Menjalankan PHPUnit dengan pengukuran coverage...
php -d xdebug.mode=coverage ^
    vendor/bin/phpunit ^
    --configuration phpunit.xml ^
    --coverage-html coverage-report/html ^
    --coverage-text=coverage-report/coverage.txt ^
    --colors=always

if errorlevel 1 (
    echo.
    echo GAGAL: Ada test yang tidak lulus atau error!
    echo Cek output di atas untuk detail.
    pause
    exit /b 1
)

echo.
echo [3/3] Selesai!
echo ============================================
echo Laporan HTML ada di:
echo %~dp0coverage-report\html\index.html
echo.
echo Ringkasan coverage ada di:
echo %~dp0coverage-report\coverage.txt
echo.
echo Buka file HTML di browser untuk melihat detail coverage per baris.
echo ============================================
pause