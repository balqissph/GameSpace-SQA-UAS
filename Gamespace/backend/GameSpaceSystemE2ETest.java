import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

public class GameSpaceSystemE2ETest {
    private WebDriver driver;

    @BeforeAll
    public static void startServer() throws Exception {
        // 1. Nyalakan server backend Java di background
        new Thread(() -> {
            try {
                GameSpaceServer.main(new String[]{});
            } catch (Exception ignored) {}
        }).start();
        Thread.sleep(2000); 
    }

    @BeforeEach
    public void setup() {

        System.setProperty("webdriver.chrome.driver", "../lib/chromedriver-win64/chromedriver.exe");
        driver = new ChromeDriver();
    }

    @Test
    public void testCompleteCheckoutFlow() throws Exception {
        System.out.println("Sistem Selenium mulai membuka browser...");
        
        // 3. Robot membuka halaman web PHP
        driver.get("http://localhost:8000/Gamespace/frontend/index.php");

        // 4. Robot mengisi form secara otomatis
        driver.findElement(By.id("userId")).clear();
        driver.findElement(By.id("userId")).sendKeys("U02");
        
        driver.findElement(By.id("quantity")).clear();
        driver.findElement(By.id("quantity")).sendKeys("25");
        
        driver.findElement(By.id("catatan")).clear();
        driver.findElement(By.id("catatan")).sendKeys("Simulasi E2E dengan Selenium Sukses");

        System.out.println("Sistem menekan tombol Checkout...");
        // 5. Robot menekan tombol checkout
        driver.findElement(By.id("btn-submit")).click();
        
        // Tunggu 2 detik agar halaman web selesai loading
        Thread.sleep(2000); 

        // 6. Validasi apakah robot melihat tulisan sukses di layar browser
        WebElement headerStatus = driver.findElement(By.tagName("h1"));
        Assertions.assertTrue(headerStatus.getText().contains("Status Transaksi: 200"), "Transaksi gagal diproses oleh server");
        
        WebElement orderNotes = driver.findElement(By.id("order-notes"));
        Assertions.assertTrue(orderNotes.getText().contains("Simulasi E2E dengan Selenium Sukses"), "Catatan tidak terender pada DOM");
        
        System.out.println("E2E SYSTEM TEST PASSED: Sistem berhasil menyelesaikan transaksi E2E!");
    }

    @AfterEach
    public void tearDown() {
        // Mematikan browser Chrome setelah tes selesai
        if (driver != null) {
            driver.quit();
        }
    }
}