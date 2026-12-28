# Book Management API

REST API quản lý sách, tác giả và thể loại, có đăng nhập bằng JWT và phân quyền USER / ADMIN.
Dự án cá nhân trong lộ trình học Backend Java của mình.

## Công nghệ

| Nhóm         | Dùng gì                                       |
| ------------ | --------------------------------------------- |
| Nền tảng     | Java 17, Spring Boot 4.1.1, Maven             |
| Dữ liệu      | MySQL, Spring Data JPA (Hibernate), Flyway    |
| Bảo mật      | Spring Security, JWT (HS256), BCrypt          |
| Tài liệu API | Swagger UI (springdoc-openapi)                |
| Kiểm thử     | JUnit, Mockito, MockMvc, Spring Security Test |

## Chức năng

- Quản lý sách, tác giả, thể loại: xem, thêm, sửa, xoá
- Tìm kiếm, lọc, sắp xếp và phân trang danh sách sách, tác giả
- Đăng ký, đăng nhập, nhận JWT có hạn 1 giờ
- Phân quyền: ai cũng xem được, đăng nhập mới thêm/sửa được, chỉ ADMIN được xoá
- Kiểm tra dữ liệu đầu vào và chặn dữ liệu trùng
- Mọi lỗi, kể cả 401 và 403, trả về cùng một định dạng JSON

## Kiến trúc

```
Client → Security Filter (kiểm tra JWT) → Controller → Service → Repository → MySQL
```

| Package         | Vai trò                           |
| --------------- | --------------------------------- |
| `config`        | Cấu hình bảo mật                  |
| `controller`    | Nhận request, trả response        |
| `service`       | Xử lý nghiệp vụ                   |
| `repository`    | Truy vấn database                 |
| `model`         | Entity                            |
| `dto`, `mapper` | Dữ liệu vào/ra và phần chuyển đổi |
| `exception`     | Xử lý lỗi tập trung               |

## Cách chạy

**Yêu cầu:** JDK 17 trở lên, MySQL đang chạy.

**1. Lấy code và tạo database**

```bash
git clone https://github.com/dunghdtt/Book-management.git
cd Book-management
```

```sql
CREATE DATABASE book_management;
```

Các bảng do Flyway tự tạo khi ứng dụng khởi động.

**2. Đặt biến môi trường**

| Biến          | Bắt buộc | Ý nghĩa                                                |
| ------------- | -------- | ------------------------------------------------------ |
| `DB_PASSWORD` | Có       | Mật khẩu MySQL                                         |
| `JWT_SECRET`  | Có       | Khoá ký JWT, tối thiểu 32 ký tự                        |
| `DB_USERNAME` | Không    | Mặc định `root`                                        |
| `DB_URL`      | Không    | Mặc định `jdbc:mysql://localhost:3306/book_management` |

```powershell
# Windows PowerShell
$env:DB_PASSWORD = "<mật khẩu MySQL của bạn>"
$env:JWT_SECRET  = "<chuỗi ngẫu nhiên từ 32 ký tự>"
```

```bash
# Linux / macOS
export DB_PASSWORD="<mật khẩu MySQL của bạn>"
export JWT_SECRET="<chuỗi ngẫu nhiên từ 32 ký tự>"
```

**3. Chạy ứng dụng**

```bash
./mvnw spring-boot:run          # Windows: .\mvnw.cmd spring-boot:run
```

- API: `http://localhost:8081/api/v1`
- Swagger UI: `http://localhost:8081/swagger-ui.html` (tắt ở profile `prod`)

## Đăng nhập và phân quyền

1. `POST /api/v1/auth/register` để tạo tài khoản (luôn có vai trò `USER`).
2. `POST /api/v1/auth/login` để nhận token.
3. Gửi token trong header: `Authorization: Bearer <token>`. Trong Swagger, bấm **Authorize** rồi dán token.

|                              | Chưa đăng nhập |  USER  | ADMIN |
| ---------------------------- | :------------: | :----: | :---: |
| Xem (GET)                    |       ✅       |   ✅   |  ✅   |
| Thêm, sửa (POST, PUT, PATCH) |     ❌ 401     |   ✅   |  ✅   |
| Xoá (DELETE)                 |     ❌ 401     | ❌ 403 |  ✅   |

Tạo ADMIN đầu tiên: đăng ký tài khoản, đổi vai trò trong MySQL, rồi đăng nhập lại để nhận token mới.

```sql
UPDATE users SET role = 'ADMIN' WHERE username = '<username>';
```

## Danh sách API

Mọi đường dẫn bắt đầu bằng `/api/v1`.

### Tài khoản

| Method | URL              | Mô tả               |
| ------ | ---------------- | ------------------- |
| POST   | `/auth/register` | Đăng ký             |
| POST   | `/auth/login`    | Đăng nhập, nhận JWT |

### Sách

| Method | URL           | Mô tả                                                     |
| ------ | ------------- | --------------------------------------------------------- |
| GET    | `/books`      | Danh sách. Lọc: `keyword`, `author`, `fromYear`, `toYear` |
| GET    | `/books/{id}` | Xem một cuốn                                              |
| POST   | `/books`      | Thêm                                                      |
| PUT    | `/books/{id}` | Cập nhật toàn bộ                                          |
| PATCH  | `/books/{id}` | Cập nhật một phần (`title`, `publishedYear`, `isbn`)      |
| DELETE | `/books/{id}` | Xoá                                                       |

### Tác giả

| Method | URL                   | Mô tả                                                                    |
| ------ | --------------------- | ------------------------------------------------------------------------ |
| GET    | `/authors`            | Danh sách. Lọc: `keyword`, `nationality`, `fromBirthYear`, `toBirthYear` |
| GET    | `/authors/{id}`       | Xem một tác giả                                                          |
| GET    | `/authors/{id}/books` | Sách của tác giả                                                         |
| POST   | `/authors`            | Thêm                                                                     |
| PUT    | `/authors/{id}`       | Cập nhật                                                                 |
| DELETE | `/authors/{id}`       | Xoá (409 nếu tác giả còn sách)                                           |

### Thể loại

| Method | URL                      | Mô tả                           |
| ------ | ------------------------ | ------------------------------- |
| GET    | `/categories`            | Danh sách                       |
| GET    | `/categories/{id}`       | Xem một thể loại                |
| GET    | `/categories/{id}/books` | Sách thuộc thể loại             |
| POST   | `/categories`            | Thêm                            |
| PUT    | `/categories/{id}`       | Cập nhật                        |
| DELETE | `/categories/{id}`       | Xoá (409 nếu thể loại còn sách) |

### Thống kê

| Method | URL                    | Mô tả      |
| ------ | ---------------------- | ---------- |
| GET    | `/stats/count`         | Số sách    |
| GET    | `/stats/authors/count` | Số tác giả |

### Phân trang và sắp xếp

Dùng cho `/books` và `/authors`:

| Tham số     | Mặc định | Ghi chú                                                                                                |
| ----------- | -------- | ------------------------------------------------------------------------------------------------------ |
| `page`      | `0`      | Trang đầu tiên là 0                                                                                    |
| `size`      | `5`      | Tối đa 50                                                                                              |
| `sortBy`    | `id`     | Sách: `id`, `title`, `author.name`, `publishedYear`. Tác giả: `id`, `name`, `nationality`, `birthYear` |
| `direction` | `asc`    | `asc` hoặc `desc`                                                                                      |

Ví dụ: `GET /api/v1/books?keyword=java&fromYear=2010&page=0&size=10&sortBy=title&direction=desc`

## Ví dụ

**Thêm sách:** `POST /api/v1/books`

```json
{
  "title": "Refactoring",
  "authorId": 1,
  "publishedYear": 2018,
  "isbn": "9780134757599",
  "categoryIds": [1]
}
```

`isbn` và `categoryIds` không bắt buộc.

**Thành công (201)**

```json
{
  "success": true,
  "message": "Thêm sách thành công",
  "data": {
    "id": 10,
    "title": "Refactoring",
    "authorId": 1,
    "authorName": "Martin Fowler",
    "publishedYear": 2018,
    "isbn": "9780134757599",
    "categoryNames": ["Programming"]
  }
}
```

**Lỗi khi chưa đăng nhập (401)**

```json
{
  "success": false,
  "message": "Ban can dang nhap",
  "data": null
}
```

## Mã lỗi

| Mã  | Khi nào                                                             |
| --- | ------------------------------------------------------------------- |
| 400 | Dữ liệu hoặc tham số không hợp lệ                                   |
| 401 | Chưa đăng nhập, token sai hoặc hết hạn, sai tài khoản khi đăng nhập |
| 403 | Đã đăng nhập nhưng không đủ quyền                                   |
| 404 | Không tìm thấy dữ liệu hoặc đường dẫn                               |
| 405 | Phương thức không được hỗ trợ cho đường dẫn này                     |
| 409 | Dữ liệu bị trùng, hoặc còn dữ liệu liên quan nên không xoá được     |
| 415 | Body không phải JSON                                                |
| 500 | Lỗi hệ thống                                                        |

## Kiểm thử

```bash
./mvnw test                     # Windows: .\mvnw.cmd test
```

38 test, gồm unit test (Service, Mapper), test Controller, Repository và integration test.
Cần MySQL đang chạy và hai biến `DB_PASSWORD`, `JWT_SECRET`.

## Chạy bằng Docker (khuyên dùng)

Yêu cầu: Docker Desktop đang chạy. Không cần cài Java hay MySQL.

```bash
git clone https://github.com/dunghdtt/Book-management.git
cd Book-management
cp .env.example .env
docker compose up -d --build
```

Mở file `.env` và đổi hai giá trị mẫu trước khi chạy.

- API: http://localhost:8081/api/v1/books
- Swagger: http://localhost:8081/swagger-ui.html

Tắt: `docker compose down` (thêm `-v` nếu muốn xoá cả dữ liệu).
