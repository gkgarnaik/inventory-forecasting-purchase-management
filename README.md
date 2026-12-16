# StockWise — Inventory Forecasting & Purchase Management

Java 21, Spring Boot 3.5.8, MySQL, JPA, Spring Security JWT, React and Recharts. Admin creates suppliers, products and purchase orders; staff and admin record stock movements. Receiving an order updates stock atomically. Forecast uses a simple 30-day moving average, not machine learning; suggested purchase ignores open orders. Stock-out represents demand. Demo uses schema auto-update; not production hardened.

## Windows setup
Create `inventory_db` in MySQL. Copy `.mvn`, `mvnw` and `mvnw.cmd` from your previous working project into this folder if missing.
```powershell
.\mvnw.cmd clean test
$env:DB_URL='jdbc:mysql://localhost:3306/inventory_db'
$env:DB_USER='root'
$env:DB_PASSWORD=Read-Host 'MySQL password' -MaskInput
$env:JWT_SECRET=[guid]::NewGuid().ToString()+[guid]::NewGuid().ToString()
$env:ADMIN_PASSWORD=Read-Host 'Choose admin password' -MaskInput
$env:STAFF_PASSWORD=Read-Host 'Choose staff password' -MaskInput
.\mvnw.cmd spring-boot:run
```
In another terminal: `cd frontend`, `npm.cmd install`, `npm.cmd run dev`. Open http://localhost:5175. Backend port 8082. Login as admin@example.com or staff@example.com with chosen passwords (seeded only on first startup).

## Manual verification
Create supplier and product; stock in 100, stock out 30; verify 70 remaining and forecast 7 units. Attempt excessive stock-out (must fail). Create purchase for 20, receive it, verify 90 stock and duplicate receipt rejected. Login as staff and confirm admin actions are forbidden. Run `npm.cmd run build` in frontend. Never commit credentials.
