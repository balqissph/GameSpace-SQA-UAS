<?php
$data = array(
    "userId" => $_POST['userId'],
    "productId" => $_POST['productId'],
    "quantity" => $_POST['quantity']
);

$payload = json_encode($data);

$ch = curl_init('http://localhost:8080/api/checkout');
curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
curl_setopt($ch, CURLOPT_POST, true);
curl_setopt($ch, CURLOPT_POSTFIELDS, $payload);
curl_setopt($ch, CURLOPT_HTTPHEADER, array('Content-Type: application/json'));

$response = curl_exec($ch);
$httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
curl_close($ch);

echo "<h1>Status Transaksi: " . $httpCode . "</h1>";
echo "<h3>Respon dari Core Engine:</h3>";
echo "<pre id='server-response'>" . htmlspecialchars($response) . "</pre>";

$catatan = $_POST['catatan'];
echo "<div id='order-notes'>";
echo "Catatan Pembeli: " . $catatan;
echo "</div>";
?>