@echo off
echo ============================================
echo   GameSpace - Java Code Coverage (JaCoCo)
echo ============================================

cd /d "%~dp0Gamespace\backend"

set JUNIT_JAR=..\lib\junit-platform-console-standalone-1.13.0-M3.jar
set JACOCO_AGENT=..\lib\jacoco\jacocoagent.jar
set JACOCO_CLI=..\lib\jacoco\jacococli.jar
set CP=.;%JUNIT_JAR%;..\lib\guava-33.6.0-jre.jar;..\lib\byte-buddy-1.18.8-jdk5.jar;..\lib\opentelemetry-api-1.62.0.jar;..\lib\opentelemetry-context-1.62.0.jar

echo.
echo [1/4] Compile semua file Java...
javac -cp "%JUNIT_JAR%" GameSpaceServer.java GameSpaceServerUnitTest.java GameSpaceIntegrationTest.java
if errorlevel 1 (
    echo GAGAL compile! Cek error di atas.
    pause
    exit /b 1
)

echo.
echo [2/4] Jalankan Unit Test + Integration Test dengan JaCoCo...
echo       (GameSpaceSystemE2ETest tidak diikutkan - butuh browser Selenium)
java -javaagent:"%JACOCO_AGENT%"=destfile=jacoco_all.exec ^
     -cp "%CP%" ^
     org.junit.platform.console.ConsoleLauncher ^
     --select-class=GameSpaceServerUnitTest ^
     --select-class=GameSpaceIntegrationTest

echo.
echo [3/4] Generate laporan HTML JaCoCo...
echo       PENTING: hanya class produksi + test yang relevan, E2E dikecualikan
java -jar "%JACOCO_CLI%" report jacoco_all.exec ^
     --classfiles "GameSpaceServer.class" ^
     --classfiles "GameSpaceServer$CheckoutHandler.class" ^
     --classfiles "GameSpaceServerUnitTest.class" ^
     --classfiles "GameSpaceIntegrationTest.class" ^
     --sourcefiles "GameSpaceServer.java" ^
     --sourcefiles "GameSpaceServerUnitTest.java" ^
     --sourcefiles "GameSpaceIntegrationTest.java" ^
     --html jacoco-report ^
     --xml jacoco-report.xml

echo.
echo [4/4] Selesai!
echo ============================================
echo Laporan HTML ada di:
echo %~dp0Gamespace\backend\jacoco-report\index.html
echo Buka file itu di browser untuk melihat coverage.
echo ============================================
pause