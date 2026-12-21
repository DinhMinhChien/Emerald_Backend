[emerald_backend_readme.md](https://github.com/user-attachments/files/36626484/emerald_backend_readme.md)
# Emerald Management System — Backend

Hệ thống Backend quản lý chung cư **Emerald Management System**, được xây dựng bằng **Java / Spring Boot**, cung cấp RESTful API và WebSocket phục vụ cho cả **Ban Quản Lý (BQL)** và **Cổng thông tin Cư dân (Resident Portal)**.

---

## Tính năng chính

* **Xác thực & Phân quyền (`Auth`, `Me`, `Keycloak`):**
  * Đăng nhập, đăng xuất, làm mới token (Refresh Token), đổi mật khẩu và truy xuất thông tin người dùng hiện tại.
  * Tích hợp **Keycloak** quản lý danh tính và phân quyền truy cập.
* **Quản lý Tòa nhà & Căn hộ (`Tower`, `Apartment`):**
  * Quản lý danh sách tòa nhà, căn hộ, trạng thái căn hộ (`ApartmentStatus`).
  * Tra cứu chi tiết căn hộ, danh sách cư dân đang cư trú và phương tiện thuộc căn hộ.
* **Quản lý Cư dân & Cư trú (`Resident`, `Residency`):**
  * Tạo tài khoản chủ hộ, thêm thành viên hộ gia đình, cập nhật thông tin cá nhân.
  * Khóa/mở khóa tài khoản cư dân, đặt lại mật khẩu, xử lý nghiệp vụ chuyển đi (`Move-out`).
* **Quản lý Phương tiện (`Vehicle`, `VehicleQuota`):**
  * Đăng ký phương tiện theo định mức từng căn hộ (`VehicleQuota`), quản lý trạng thái xe, thu hồi thẻ xe khi chuyển đi.
* **Quản lý Biểu phí, Kỳ thu & Hóa đơn (`FeeTariff`, `BillingPeriod`, `Invoice`):**
  * Tra cứu biểu phí hiện hành (`FeeTariff`).
  * Xem trước (Preview) và phát hành hóa đơn hàng loạt theo kỳ thu (`BillingPeriod`).
  * Ghi nhận thanh toán (`Pay`), hủy hóa đơn có lý do (`Void`), và tổng hợp thống kê hóa đơn theo tháng.
* **Quản lý Sự cố & Real-time (`Incident`, `WebSocket`, `Cloudinary`):**
  * Tiếp nhận, bắt đầu xử lý, hoàn thành và hủy sự cố kèm lịch sử thay đổi (`IncidentEvent`).
  * Lưu trữ hình ảnh đính kèm sự cố (`IncidentAttachment`) thông qua **Cloudinary**.
  * Đẩy thông báo cập nhật trạng thái sự cố theo thời gian thực qua **WebSocket** có xác thực (`IncidentWebSocketAuthInterceptor`, `IncidentRealtimeBroadcaster`).
* **Cổng thông tin Cư dân (`ResidentPortal`):**
  * Xem trang chủ tổng quan, hồ sơ cá nhân, tra cứu hóa đơn của căn hộ, gửi yêu cầu và theo dõi tiến độ xử lý sự cố.
* **Dashboard tổng quan (`Dashboard`):**
  * Cung cấp các chỉ số thống kê phục vụ Ban Quản Lý.

---

## Công nghệ sử dụng

* **Ngôn ngữ & Framework:** Java, Spring Boot (Maven Wrapper `mvnw`)
* **Cơ sở dữ liệu:** MySQL (schema khởi tạo tại `emerald_schema.sql`)
* **Xác thực & Bảo mật:** Spring Security, Keycloak
* **Real-time:** Spring WebSocket
* **Lưu trữ tệp tin / hình ảnh:** Cloudinary
* **Kiểm thử:** JUnit / Spring Boot Test
* **Đóng gói & Triển khai:** Docker (`Dockerfile`), Google Cloud Build (`cloudbuild.yaml`)

---

## Cấu trúc thư mục

```text
Emerald_Backend/
├── .mvn/                         # Cấu hình Maven Wrapper
├── src/
│   ├── main/
│   │   ├── java/org/example/emeraldmanagementsystem/
│   │   │   ├── common/           # BaseResponse, FieldViolation và các Enum nghiệp vụ
│   │   │   ├── config/           # Cấu hình Security, Keycloak, CORS, WebSocket, Cloudinary, Auditing
│   │   │   ├── controller/       # REST Controllers (Apartment, Resident, Invoice, Incident, Portal, ...)
│   │   │   ├── dto/              # Request DTOs & Response DTOs
│   │   │   ├── entity/           # JPA Entities (Tower, Apartment, Resident, Invoice, Incident, ...)
│   │   │   ├── exception/        # BusinessException, ErrorResponse, GlobalExceptionHandler
│   │   │   ├── repository/       # Spring Data JPA Repositories
│   │   │   ├── service/          # Service Interfaces & Implementations
│   │   │   ├── utils/            # Tiện ích bảo mật (SecurityUtils)
│   │   │   └── websocket/        # WebSocket Auth Interceptor & Realtime Broadcaster
│   │   └── resources/
│   │       └── application.yaml  # Cấu hình ứng dụng
│   └── test/                     # Unit & Integration Tests cho Controller, Repository, Service, WebSocket
├── emerald_schema.sql            # Script khởi tạo cấu trúc CSDL và dữ liệu mẫu
├── Dockerfile                    # Cấu hình build Docker image
├── cloudbuild.yaml               # Cấu hình CI/CD trên Google Cloud Build
├── pom.xml                       # Quản lý dependencies Maven
└── mvnw / mvnw.cmd               # Maven Wrapper
```

---

## Yêu cầu môi trường

* **JDK** (phiên bản tương ứng trong `pom.xml`, thường là Java 17 hoặc 21)
* **MySQL Server**
* **Keycloak Server** (đã cấu hình Realm và Client)
* **Tài khoản Cloudinary** (cho tính năng tải ảnh sự cố)
* **Docker** *(tùy chọn, nếu chạy bằng container)*

---

## Hướng dẫn cài đặt và chạy dự án

### 1. Clone mã nguồn

```bash
git clone https://github.com/DinhMinhChien/Emerald_Backend.git
cd Emerald_Backend
```

### 2. Khởi tạo Cơ sở dữ liệu

Tạo database trong MySQL và import file `emerald_schema.sql`:

```bash
mysql -u <username> -p <database_name> < emerald_schema.sql
```

### 3. Cấu hình ứng dụng

Mở file `src/main/resources/application.yaml` (hoặc thiết lập các biến môi trường tương ứng) để điền thông tin kết nối:

* Thông tin kết nối **MySQL** (`datasource.url`, `username`, `password`)
* Thông tin **Keycloak** (`server-url`, `realm`, `client-id`, `client-secret`)
* Thông tin **Cloudinary** (`cloud-name`, `api-key`, `api-secret`)
* Cấu hình **CORS** cho địa chỉ Frontend

### 4. Chạy ứng dụng ở môi trường Local

Trên Linux / macOS:

```bash
./mvnw spring-boot:run
```

Trên Windows (PowerShell / CMD):

```powershell
.\mvnw.cmd spring-boot:run
```

### 5. Chạy bộ kiểm thử (Tests)

Dự án có đầy đủ các bài test cho tầng `config`, `controller`, `repository`, `service` và `websocket`:

```bash
./mvnw test
```

---

## Triển khai với Docker

### Build Docker image

```bash
docker build -t emerald-backend .
```

### Chạy container

```bash
docker run -d -p 8080:8080 --name emerald-backend emerald-backend
```

*(Truyền thêm các biến môi trường `-e` hoặc `--env-file .env` theo cấu hình trong `application.yaml`.)*

Ngoài ra, dự án có sẵn file `cloudbuild.yaml` để hỗ trợ build và triển khai tự động trên **Google Cloud Build**.
