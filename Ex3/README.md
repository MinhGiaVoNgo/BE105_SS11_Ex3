# Bài tập giỏi 3 (SS11): Giao tiếp bất đồng bộ với Redis Pub/Sub

## Nội dung chính
- **Channel Redis**: `pharmacy-alerts`.
- **Publisher** (`PharmacyAlertPublisher`): Khi nhập hàng thành công (`POST /api/v1/pharmacy/import`), tạo đối tượng `PharmacyAlert` (`{ "type": "IMPORT", "message": "Đã nhập 100 hộp Panadol" }`), dùng `ObjectMapper` serialize sang JSON và phát lên channel `pharmacy-alerts` qua `StringRedisTemplate.convertAndSend(...)`.
- **Subscribers** (`PharmacyAlertSubscriber` & `BranchDashboardSubscriber`): Lắng nghe channel `pharmacy-alerts` thông qua `RedisMessageListenerContainer`, dùng `ObjectMapper` deserialize JSON về đối tượng `PharmacyAlert` và in ra Console ngay lập tức theo cơ chế **Fire-and-forget** (fan-out tới mọi Dashboard đang lắng nghe).

## Cách chạy và kiểm tra
1. Khởi động Redis bằng Docker Compose:
   ```bash
   docker compose up -d
   ```
2. Khởi động dịch vụ (`pharmacy-pubsub-service`, port `8083`):
   ```bash
   cd pharmacy-pubsub-service
   mvn spring-boot:run
   ```
   *(Tùy chọn: có thể mở thêm terminal chạy instance thứ 2 với `--server.port=8093` hoặc chạy `docker exec -it ss11-ex3-redis redis-cli SUBSCRIBE pharmacy-alerts` để quan sát nhiều Subscriber nhận đồng thời.)*
3. Gọi API nhập hàng:
   ```bash
   curl -X POST http://localhost:8083/api/v1/pharmacy/import \
     -H "Content-Type: application/json" \
     -d '{"medicineName":"Panadol","quantity":100}'
   ```
   Quan sát Console: cả hai màn hình Dashboard Subscriber đều in ngay nội dung `{ "type": "IMPORT", "message": "Đã nhập 100 hộp Panadol" }`.
