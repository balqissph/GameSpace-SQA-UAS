import org.junit.Assert;
import org.junit.Test;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.net.URI;

import java.net.InetSocketAddress;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpPrincipal;

public class GameSpaceServerUnitTest {

    // Helper untuk mengakses fungsi private extractJsonValue menggunakan Reflection
    private String extractJsonValue(String json, String key) throws Exception {
        GameSpaceServer.CheckoutHandler handler = new GameSpaceServer.CheckoutHandler();
        Method extractMethod = GameSpaceServer.CheckoutHandler.class
                .getDeclaredMethod("extractJsonValue", String.class, String.class);
        extractMethod.setAccessible(true);
        return (String) extractMethod.invoke(handler, json, key);
    }

    // Helper untuk mensimulasikan request ke CheckoutHandler dengan Mocking Manual bawaan Java
    private String urusRequestCheckout(String mockJson, final String method) throws Exception {
        GameSpaceServer.CheckoutHandler handler = new GameSpaceServer.CheckoutHandler();

        final InputStream requestBodyStream = new ByteArrayInputStream(mockJson.getBytes());
        final ByteArrayOutputStream responseBodyStream = new ByteArrayOutputStream();
        final Headers responseHeaders = new Headers();

        HttpExchange fakeExchange = new HttpExchange() {
            @Override public Headers getRequestHeaders() { return new Headers(); }
            @Override public Headers getResponseHeaders() { return responseHeaders; }
            @Override public URI getRequestURI() { return null; }
            @Override public String getRequestMethod() { return method; }
            @Override public HttpContext getHttpContext() { return null; }
            @Override public void close() {}
            @Override public InputStream getRequestBody() { return requestBodyStream; }
            @Override public OutputStream getResponseBody() { return responseBodyStream; }

            public int lastResponseCode = 0;

            @Override
            public void sendResponseHeaders(int rCode, long responseLength) {
                this.lastResponseCode = rCode;
            }

            @Override public InetSocketAddress getRemoteAddress() { return null; }
            @Override public int getResponseCode() { return lastResponseCode; }
            @Override public InetSocketAddress getLocalAddress() { return null; }
            @Override public String getProtocol() { return "HTTP/1.1"; }
            @Override public Object getAttribute(String name) { return null; }
            @Override public void setAttribute(String name, Object value) {}
            @Override public void setStreams(InputStream i, OutputStream o) {}
            @Override public HttpPrincipal getPrincipal() { return null; }
        };

        handler.handle(fakeExchange);

        if (!"POST".equals(method)) {
            return "HTTP_STATUS_" + fakeExchange.getResponseCode();
        }

        return responseBodyStream.toString();
    }

    // ==========================================
    // SEKTOR 1: MENGETES FUNGSI EXTRACT JSON
    // ==========================================

    @Test
    public void testExtractJsonValueIsolated() throws Exception {
        // Branch: key ditemukan, value pakai quotes, endIndex dari koma
        String mockJson = "{\"userId\": \"U02\", \"productId\": \"G001\", \"quantity\": \"10\"}";
        String quantity = extractJsonValue(mockJson, "quantity");
        String userId   = extractJsonValue(mockJson, "userId");

        Assert.assertEquals("Kuantitas gagal diekstrak dengan benar", "10", quantity);
        Assert.assertEquals("User ID gagal diekstrak dengan benar", "U02", userId);
    }

    @Test
    public void testExtractJsonValueKeyNotFound() throws Exception {
        // Branch: startIndex == -1, return ""
        String mockJson = "{\"userId\": \"U01\"}";
        String result = extractJsonValue(mockJson, "keyTidakAda");
        Assert.assertEquals("Harus return string kosong jika key tidak ada", "", result);
    }

    @Test
    public void testExtractJsonValueLastKeyInObject() throws Exception {
        // Branch: key terakhir di JSON, endIndex dari "}" bukan ","
        String mockJson = "{\"userId\": \"U02\"}";
        String result = extractJsonValue(mockJson, "userId");
        Assert.assertEquals("Nilai key terakhir harus diekstrak dengan benar", "U02", result);
    }

    @Test
    public void testExtractJsonValueNumericValue() throws Exception {
        // Branch: value tanpa quotes (angka) → cabang startsWith('"') == false
        String mockJson = "{\"quantity\": 5}";
        String result = extractJsonValue(mockJson, "quantity");
        Assert.assertEquals("Nilai numerik tanpa quotes harus diekstrak dengan benar", "5", result);
    }

    // ==========================================
    // SEKTOR 2: MENGETES PERCABANGAN DISKON (BRANCH COVERAGE)
    // ==========================================

    @Test
    public void testDiskonQuantity20() throws Exception {
        // Qty 25 → Base 2.500.000 * 0.85 = 2.125.000 → Regular (>1.5jt) → -50.000 = 2.075.000
        // U01 = REGULAR di users.json
        String reqJson = "{\"userId\": \"U01\", \"productId\": \"G001\", \"quantity\": \"25\"}";
        String resJson = urusRequestCheckout(reqJson, "POST");

        Assert.assertTrue("Harus sukses", resJson.contains("\"status\": \"success\""));
        Assert.assertTrue("Total akhir salah untuk Qty 25", resJson.contains("\"finalTotal\": 2075000.0"));
    }

    @Test
    public void testDiskonQuantity10() throws Exception {
        // Qty 10 → Base 1.000.000 * 0.90 = 900.000 → Regular (<=1.5jt) → Tetap 900.000
        String reqJson = "{\"userId\": \"U01\", \"productId\": \"G001\", \"quantity\": \"10\"}";
        String resJson = urusRequestCheckout(reqJson, "POST");

        Assert.assertTrue("Total akhir salah untuk Qty 10", resJson.contains("\"finalTotal\": 900000.0"));
    }

    @Test
    public void testDiskonQuantity5() throws Exception {
        // Qty 5 → Base 500.000 * 0.95 = 475.000 → Regular (<=1.5jt) → Tetap 475.000
        String reqJson = "{\"userId\": \"U01\", \"productId\": \"G001\", \"quantity\": \"5\"}";
        String resJson = urusRequestCheckout(reqJson, "POST");

        Assert.assertTrue("Total akhir salah untuk Qty 5", resJson.contains("\"finalTotal\": 475000.0"));
    }

    @Test
    public void testTanpaDiskon() throws Exception {
        // Qty 2 → Base 200.000 → Regular → Tetap 200.000
        String reqJson = "{\"userId\": \"U01\", \"productId\": \"G001\", \"quantity\": \"2\"}";
        String resJson = urusRequestCheckout(reqJson, "POST");

        Assert.assertTrue("Total tanpa diskon salah", resJson.contains("\"finalTotal\": 200000.0"));
    }

    @Test
    public void testDiskonUserVIP() throws Exception {
        // FIX: U02 = VIP di users.json (bukan U01!)
        // Qty 2 → Base 200.000 → VIP Diskon 20% → 200.000 * 0.80 = 160.000
        String reqJson = "{\"userId\": \"U02\", \"productId\": \"G001\", \"quantity\": \"2\"}";
        String resJson = urusRequestCheckout(reqJson, "POST");

        Assert.assertTrue("Diskon untuk user VIP salah", resJson.contains("\"finalTotal\": 160000.0"));
    }

    @Test
    public void testDiskonVIPDenganQuantityBesar() throws Exception {
        // U02 = VIP, Qty 20 → Base 2.000.000 * 0.85 = 1.700.000 → VIP * 0.80 = 1.360.000
        // Branch: quantity >= 20 DAN userRole VIP → dua diskon sekaligus
        String reqJson = "{\"userId\": \"U02\", \"productId\": \"G001\", \"quantity\": \"20\"}";
        String resJson = urusRequestCheckout(reqJson, "POST");

        Assert.assertTrue("Harus sukses", resJson.contains("\"status\": \"success\""));
        Assert.assertTrue("Total VIP + diskon qty 20 salah", resJson.contains("\"finalTotal\": 1360000.0"));
    }

    @Test
    public void testDiskonRegularTotalLebihDari1_5Juta() throws Exception {
        // U01 = REGULAR, Qty 20 → Base 2.000.000 * 0.85 = 1.700.000 → Regular >1.5jt → -50.000 = 1.650.000
        // Branch: non-VIP DAN total > 1.500.000
        String reqJson = "{\"userId\": \"U01\", \"productId\": \"G001\", \"quantity\": \"20\"}";
        String resJson = urusRequestCheckout(reqJson, "POST");

        Assert.assertTrue("Total Regular >1.5jt salah", resJson.contains("\"finalTotal\": 1650000.0"));
    }

    @Test
    public void testMethodSelainPOST() throws Exception {
        // Branch: non-POST → HTTP 405
        String resJson = urusRequestCheckout("{}", "GET");

        Assert.assertEquals("Harus mengembalikan HTTP Status 405", "HTTP_STATUS_405", resJson);
    }
}