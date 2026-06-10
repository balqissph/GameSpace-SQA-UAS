import org.junit.jupiter.api.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.*;

public class GameSpaceIntegrationTest {

    // Path ke file database relatif dari folder backend/
    private static final Path PRODUCTS_FILE  = Paths.get("../data/products.json");
    private static final Path ORDERS_FILE    = Paths.get("../data/orders.json");
    private static final Path PRODUCTS_SEED  = Paths.get("../data/products_seed.json");
    private static final Path ORDERS_SEED    = Paths.get("../data/orders_seed.json");

    @BeforeAll
    public static void startServer() throws Exception {
        // Menyalakan server backend di latar belakang secara otomatis
        new Thread(() -> {
            try {
                GameSpaceServer.main(new String[]{});
            } catch (Exception ignored) {}
        }).start();

        Thread.sleep(2000);
        System.out.println("Server berjalan di port 8080...");
    }

    @BeforeEach
    public void setUp() throws Exception {
        // Salin seed data bersih ke file aktif sebelum setiap test dimulai
        // Ini memastikan stok selalu penuh dan orders selalu kosong
        Files.copy(PRODUCTS_SEED, PRODUCTS_FILE, StandardCopyOption.REPLACE_EXISTING);
        Files.copy(ORDERS_SEED, ORDERS_FILE, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("[setUp] Database direset ke kondisi awal.");
    }

    @AfterEach
    public void tearDown() throws Exception {
        // Hapus file transaksi sampah setelah setiap test selesai
        Files.copy(ORDERS_SEED, ORDERS_FILE, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("[tearDown] File orders.json dibersihkan.");
    }

    @Test
    public void testCheckoutApiIntegration() throws Exception {
        HttpClient client = HttpClient.newHttpClient();

        String jsonPayload = "{\"userId\":\"U01\", \"productId\":\"G001\", \"quantity\":\"2\"}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI("http://localhost:8080/api/checkout"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("HTTP Response Code: " + response.statusCode());

        Assertions.assertEquals(200, response.statusCode());
        Assertions.assertTrue(response.body().contains("\"status\": \"success\""));
        Assertions.assertTrue(response.body().contains("\"orderId\":"));

        String ordersData = new String(Files.readAllBytes(ORDERS_FILE));
        Assertions.assertTrue(ordersData.contains("orderId"), "Integrasi penulisan ke database JSON gagal");

        System.out.println("INTEGRATION TEST PASSED: Data tersimpan di file!");
    }
}