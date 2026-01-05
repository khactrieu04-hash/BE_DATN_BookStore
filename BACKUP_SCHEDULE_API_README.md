# API Điều Chỉnh Lịch Trình Backup

## Tổng quan
API để điều chỉnh cron expressions và startup delay cho hệ thống backup tự động.

## Endpoints

### 1. Lấy Cấu Hình Hiện Tại
```http
GET /v1/api/admin/database/schedule
Authorization: Bearer {admin_jwt_token}
```

**Response:**
```json
{
    "statusCode": 200,
    "message": "Current backup schedule retrieved successfully",
    "data": {
        "dailyCron": "0 0 2 * * *",
        "cleanupCron": "0 0 3 * * SUN",
        "startupDelayMs": 60000,
        "dailyCronDescription": "Every day at 02:00",
        "cleanupCronDescription": "Every SUN at 03:00",
        "startupDelayDescription": "1 minute(s) 0 second(s)",
        "scheduledBackupsEnabled": true,
        "lastUpdated": "2025-12-02 16:25:00"
    }
}
```

### 2. Cập Nhật Toàn Bộ Lịch Trình
```http
PUT /v1/api/admin/database/schedule
Content-Type: application/json
Authorization: Bearer {admin_jwt_token}

{
    "dailyCron": "0 0 3 * * *",
    "cleanupCron": "0 0 4 * * SUN", 
    "startupDelayMs": 120000
}
```

### 3. Cập Nhật Chỉ Daily Backup
```http
PUT /v1/api/admin/database/schedule/daily?cron=0 30 2 * * *
Authorization: Bearer {admin_jwt_token}
```

### 4. Cập Nhật Chỉ Weekly Cleanup
```http
PUT /v1/api/admin/database/schedule/cleanup?cron=0 0 4 * * SUN
Authorization: Bearer {admin_jwt_token}
```

### 5. Cập Nhật Startup Delay
```http
PUT /v1/api/admin/database/schedule/startup-delay?delayMs=180000
Authorization: Bearer {admin_jwt_token}
```

### 6. Reset Về Mặc Định
```http
POST /v1/api/admin/database/schedule/reset
Authorization: Bearer {admin_jwt_token}
```

## Cron Expression Format

Sử dụng 6 trường: `giây phút giờ ngày tháng thứ`

**Ví dụ:**
- `0 0 2 * * *` - Hàng ngày lúc 02:00:00
- `0 30 14 * * MON` - Thứ 2 hàng tuần lúc 14:30:00
- `0 0 23 1 * *` - Ngày 1 hàng tháng lúc 23:00:00
- `0 15 10 * * *` - Hàng ngày lúc 10:15:00

## Validation Rules

1. **Daily Cron**: Phải là cron expression hợp lệ
2. **Cleanup Cron**: Phải là cron expression hợp lệ
3. **Startup Delay**: Tối thiểu 1000ms (1 giây)

## Ghi chú Quan trọng

1. **Hiệu lực**: Cron expressions được cập nhật vào `application.properties` nhưng **chỉ có hiệu lực sau khi restart ứng dụng** vì `@Scheduled` annotations được đọc lúc startup.

2. **Dynamic Scheduling**: Hiện tại chỉ có logging cho refresh. Để có dynamic scheduling thực sự, cần triển khai `TaskScheduler` với `ScheduledFuture` management.

3. **Startup Delay**: Áp dụng ngay lập tức cho lần khởi động tiếp theo.

4. **File Persistence**: Tất cả thay đổi được ghi vào `application.properties` để duy trì qua các lần restart.

## Curl Examples

```bash
# Lấy cấu hình hiện tại
curl -X GET "http://localhost:8080/v1/api/admin/database/schedule" \
     -H "Authorization: Bearer YOUR_ADMIN_JWT"

# Thay đổi daily backup sang 03:30
curl -X PUT "http://localhost:8080/v1/api/admin/database/schedule/daily?cron=0%2030%203%20*%20*%20*" \
     -H "Authorization: Bearer YOUR_ADMIN_JWT"

# Thay đổi startup delay thành 2 phút
curl -X PUT "http://localhost:8080/v1/api/admin/database/schedule/startup-delay?delayMs=120000" \
     -H "Authorization: Bearer YOUR_ADMIN_JWT"

# Reset về mặc định
curl -X POST "http://localhost:8080/v1/api/admin/database/schedule/reset" \
     -H "Authorization: Bearer YOUR_ADMIN_JWT"
```

## Security
- Tất cả endpoints yêu cầu role `ADMIN`
- Sử dụng JWT Bearer token authentication
- Validate input để tránh cron expressions không hợp lệ