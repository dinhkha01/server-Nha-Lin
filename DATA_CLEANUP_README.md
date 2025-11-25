# Tính năng Dọn dẹp Dữ liệu Tự động

## Tổng quan
Hệ thống đã được cải thiện với tính năng tự động xóa dữ liệu cũ về giờ làm và lương sau 6 tháng để tối ưu hóa hiệu suất và quản lý dung lượng database.

## Các tính năng chính

### 1. Tự động xóa dữ liệu
- **WorkLog**: Xóa các bản ghi giờ làm việc cũ hơn 6 tháng
- **DailyWorkSummary**: Xóa các bản ghi tổng hợp công việc hàng ngày cũ hơn 6 tháng
- **Lịch trình**: Tự động chạy vào 2:00 AM ngày đầu tiên của mỗi tháng

### 2. Cấu hình linh hoạt
Trong file `application.properties`:
```properties
# Thời gian lưu trữ dữ liệu (tháng)
app.data.retention.months=6

# Bật/tắt tính năng dọn dẹp tự động
app.data.cleanup.enabled=true

# Cấu hình scheduling
spring.task.scheduling.pool.size=2
```

### 3. API quản lý thủ công

#### Kiểm tra số lượng dữ liệu cũ
```
GET /api/admin/cleanup/count
```
**Response:**
```json
{
  "oldDataCount": 150,
  "message": "Found 150 old records that can be cleaned up"
}
```

#### Thực hiện dọn dẹp thủ công
```
POST /api/admin/cleanup/manual
```
**Response:**
```json
{
  "success": true,
  "message": "Data cleanup completed successfully. Deleted 100 WorkLogs, 50 Summaries",
  "deletedWorkLogs": 100,
  "deletedSummaries": 50,
  "executionTime": "2024-11-12T15:30:00",
  "retentionPeriod": "6 months"
}
```

## Logging và Monitoring

Hệ thống ghi log chi tiết về quá trình dọn dẹp:
- Số lượng bản ghi được xóa
- Thời gian thực hiện
- Lỗi nếu có

Các log có thể được tìm thấy với prefix: `DataCleanupService`

## Lưu ý quan trọng

1. **Backup dữ liệu**: Đảm bảo có backup trước khi thực hiện dọn dẹp
2. **Thời gian chạy**: Scheduled job chạy vào 2:00 AM để tránh ảnh hưởng đến giờ làm việc
3. **Transaction**: Tất cả operations được thực hiện trong transaction để đảm bảo tính toàn vẹn dữ liệu
4. **Cấu hình**: Có thể tùy chỉnh thời gian lưu trữ và bật/tắt tính năng qua configuration

## Cách sử dụng

### Thay đổi thời gian lưu trữ
Sửa trong `application.properties`:
```properties
app.data.retention.months=12  # Lưu trữ 12 tháng thay vì 6 tháng
```

### Tắt tính năng tự động
```properties
app.data.cleanup.enabled=false
```

### Chạy dọn dẹp thủ công
Gọi API POST `/api/admin/cleanup/manual` hoặc sử dụng method `manualCleanup()` trong service.

## Kiến trúc

- **DataCleanupService**: Service chính xử lý logic dọn dẹp
- **DataCleanupController**: REST API để quản lý thủ công
- **Repository methods**: `deleteByWorkDateBefore()` và `countByWorkDateBefore()`
- **Scheduled job**: Tự động chạy theo cron expression
- **Configuration**: Linh hoạt qua application.properties
