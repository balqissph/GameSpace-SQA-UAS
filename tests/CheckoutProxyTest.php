<?php
use PHPUnit\Framework\TestCase;

class CheckoutProxyTest extends TestCase {

    public function testCurlBridgeForwardsDataSuccessfully() {
        // 1. Persiapan: Simulasi isi form seolah-olah user baru saja mengklik tombol submit
        $_POST['userId']    = 'U01';
        $_POST['productId'] = 'G001';
        $_POST['quantity']  = '5';
        $_POST['catatan']   = 'Tes Otomatisasi Unit Test';

        // 2. Eksekusi: Menangkap output render dari file checkout.php
        ob_start();
        include __DIR__ . '/../Gamespace/frontend/checkout.php';
        $output = ob_get_clean();

        // 3. Verifikasi
        $this->assertStringContainsString('Catatan Pembeli: Tes Otomatisasi Unit Test', $output);
        $this->assertStringContainsString('Status Transaksi:', $output);
    }

    public function testIndexPageRendersForm() {
        // Verifikasi bahwa index.php menghasilkan form HTML yang benar
        ob_start();
        include __DIR__ . '/../Gamespace/frontend/index.php';
        $output = ob_get_clean();

        $this->assertStringContainsString('GameSpace Playground', $output);
        $this->assertStringContainsString('<form', $output);
        $this->assertStringContainsString('id="userId"', $output);
        $this->assertStringContainsString('id="quantity"', $output);
        $this->assertStringContainsString('id="btn-submit"', $output);
        $this->assertStringContainsString('action="checkout.php"', $output);
    }
}