# MathBridge

Demo hệ thống quản lý trung tâm Toán học: backend Spring Boot, frontend HTML/CSS/JavaScript thuần, cơ sở dữ liệu SQL Server chạy trong Docker.

Tài liệu này hướng dẫn chạy dự án trên Windows. Làm theo đúng thứ tự, mỗi người làm trên máy của mình.

---

## 1. Yêu cầu

| Phần mềm | Ghi chú |
| --- | --- |
| **Docker Desktop** | Phải đang chạy (biểu tượng cá voi không báo lỗi). |
| **JDK 21** | Không dùng JDK 25: bản Lombok hiện tại không biên dịch được. Kiểm tra bằng `mvn -v`, dòng `Java version` phải là 21. |
| **Maven 3.6 trở lên** | Kiểm tra bằng `mvn -v`. |
| **Python 3** | Dùng để phục vụ frontend. Kiểm tra bằng `python --version`. |
| **Git** | Để clone repo. |

Không cần cài SQL Server, PostgreSQL hay MySQL lên máy. SQL Server chạy trong container Docker.

---

## 2. Chạy lần đầu

### Bước 1: Clone repo và vào thư mục dự án

```powershell
git clone <địa-chỉ-repo> MathBridge
```

```powershell
cd MathBridge
```

### Bước 2: Tạo file `.env` và đặt mật khẩu SQL Server

Repo không chứa mật khẩu. Mỗi người tự tạo mật khẩu cho SQL Server của mình:

```powershell
Copy-Item .env.example .env
```

Mở file `.env` bằng Notepad và điền giá trị cho `MSSQL_SA_PASSWORD`. Mật khẩu phải có:
- ít nhất 8 ký tự,
- chữ hoa, chữ thường, số và ký tự đặc biệt.

Ví dụ dạng đúng: `MatKhau@2026`.

> Bước này phải làm trước bước 3. Nếu chưa có `.env` hoặc để trống mật khẩu, container SQL Server sẽ không khởi động được.

### Bước 3: Khởi động SQL Server và tạo database

```powershell
.\setup-db.bat
```

Script này sẽ:
1. Khởi động SQL Server trong Docker (container `mathbridge-mssql`, cổng 1433).
2. Tạo file `mathbridge-backend\src\main\resources\application-local.properties` từ file mẫu, điền sẵn mật khẩu DB từ `.env` và một khóa JWT ngẫu nhiên.
3. Tạo database `MathBridge`, tạo 30 bảng và nạp dữ liệu demo.

Lần đầu Docker sẽ tải image SQL Server (khoảng 1–2 GB), có thể mất vài phút. Khi thấy dòng `XONG` kèm danh sách tài khoản demo là thành công.

> Nếu máy bạn đã có container `mssql` cũ đang chiếm cổng 1433, dừng nó trước:
>
> ```powershell
> docker stop mssql
> ```
>
> Nếu báo "No such container" thì bỏ qua.

### Bước 4: Chạy backend và frontend

Cách đơn giản nhất:

```powershell
.\run-all.bat
```

Script mở hai cửa sổ:
- **Backend** tại `http://localhost:8080` (cửa sổ Spring Boot). Lần đầu sẽ tải thư viện Maven nên hơi lâu.
- **Frontend** tại `http://localhost:8000` (cửa sổ Python).

Backend sẵn sàng khi cửa sổ backend có dòng `Started MathBridgeApplication`.

### Bước 5: Đăng nhập

Mở trình duyệt tại:

```
http://localhost:8000/pages/login.html
```

Đăng nhập bằng một trong các tài khoản demo:

| Vai trò | Email | Mật khẩu |
| --- | --- | --- |
| Quản trị | admin@mathbridge.local | admin123 |
| Giáo viên | gv1@mathbridge.local | gv123 |
| Cố vấn | covan1@mathbridge.local | cv123 |
| Học sinh | hs1@mathbridge.local | hs123 |

Cổng dành riêng cho portal: `http://localhost:8000/portal/LoginPortal.html`.

---

## 3. Chạy lại những lần sau

Sau lần đầu, không cần chạy `setup-db.bat` nữa. Chỉ cần:

```powershell
docker start mathbridge-mssql
```

```powershell
.\run-all.bat
```

Nếu Docker Desktop đã tự khởi động cùng máy và container đã chạy sẵn, có thể bỏ qua lệnh `docker start`.

---

## 4. Chạy thủ công (không dùng `run-all.bat`)

Mở hai cửa sổ PowerShell.

Cửa sổ 1, backend:

```powershell
cd mathbridge-backend
```

```powershell
mvn spring-boot:run
```

Cửa sổ 2, frontend:

```powershell
cd mathbridge-frontend
```

```powershell
python -m http.server 8000
```

---

## 5. Cấu hình

| File | Nội dung | Có commit không |
| --- | --- | --- |
| `mathbridge-backend/src/main/resources/application.properties` | Cấu hình chung: kết nối DB, cổng 8080, cấu hình MoMo/Gemini dạng `CHANGE_ME`. Không chứa bí mật. | Có |
| `mathbridge-backend/src/main/resources/application-local.properties.example` | Mẫu cấu hình riêng của từng người. | Có |
| `mathbridge-backend/src/main/resources/application-local.properties` | Cấu hình thật của bạn: mật khẩu DB, khóa JWT, khóa MoMo/Gemini. Do `setup-db.bat` tạo. | **Không** (đã `.gitignore`) |
| `.env` | Mật khẩu SQL Server cho Docker. | **Không** (đã `.gitignore`) |

**Khóa MoMo và Gemini là tùy chọn.** Nếu để `CHANGE_ME`, phần còn lại của hệ thống vẫn chạy. Chỉ thanh toán online qua MoMo và chatbot Gemini không hoạt động. Muốn dùng, điền giá trị vào `application-local.properties`, rồi khởi động lại backend.

Mật khẩu SQL Server trong `.env` và `application-local.properties` phải giống nhau. Nếu đổi một trong hai, hãy đổi cả hai.

---

## 6. Cấu trúc thư mục

```
MathBridge/
├── .env.example                 # mẫu biến môi trường (mật khẩu SQL Server)
├── docker-compose.yml           # SQL Server trong Docker
├── setup-db.bat                 # chạy một lần để tạo database
├── run-all.bat                  # khởi động backend + frontend
├── database/
│   ├── schema.sql               # 30 bảng (sinh từ entity JPA)
│   ├── seed_demo.sql            # dữ liệu demo (giả)
│   └── init-db.ps1              # script được setup-db.bat gọi
├── mathbridge-backend/          # Spring Boot (cổng 8080)
│   └── src/main/resources/      # application*.properties
├── mathbridge-frontend/         # HTML/CSS/JS (cổng 8000)
│   ├── pages/login.html
│   └── portal/LoginPortal.html
└── docs/payments/               # tài liệu tích hợp MoMo
```

---

## 7. Lỗi thường gặp

| Triệu chứng | Nguyên nhân và cách sửa |
| --- | --- |
| `MSSQL_SA_PASSWORD dang trong trong file .env` hoặc cảnh báo `MSSQL_SA_PASSWORD variable is not set` khi chạy `setup-db.bat` | Chưa tạo `.env` hoặc để trống mật khẩu. Làm lại Bước 2. |
| Docker báo `port is already allocated` hoặc cổng 1433 bị chiếm | Có container SQL Server khác đang chạy. Chạy `docker stop mssql` (hoặc container khác đang giữ cổng 1433), rồi chạy lại `setup-db.bat`. |
| Backend báo lỗi đăng nhập SQL Server (mã `18456`) | Mật khẩu trong `application-local.properties` khác với `.env`. Sửa cho khớp, rồi khởi động lại backend. |
| Backend báo `Failed to open the explicitly specified database 'MathBridge'` | Chưa tạo database. Chạy lại `setup-db.bat`. |
| `Could not open JPA EntityManager` khi đăng nhập | Backend không kết nối được SQL Server. Kiểm tra `docker ps` có thấy container `mathbridge-mssql` đang chạy không. |
| Cổng 8080 đã được dùng | Có backend khác đang chạy. Tắt nó, hoặc chạy backend trên cổng khác: `mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8091`. Khi đó frontend không kết nối được vì `config.js` đang trỏ tới 8080. |
| Hàng loạt lỗi `cannot find symbol` ở các hàm `get...`/`set...` khi biên dịch | Maven đang dùng JDK 25. Đặt `JAVA_HOME` về JDK 21 rồi mở lại PowerShell. |
| `mvn` hoặc `java` không được nhận dạng | Chưa cài hoặc chưa thêm vào PATH. Mở cửa sổ PowerShell mới sau khi cài. |
| Đăng nhập báo sai mật khẩu với tài khoản demo | Dữ liệu demo chưa được nạp. Kiểm tra cửa sổ `setup-db.bat` có báo `XONG` không. |
| Trang login hiện trắng hoặc lỗi CORS | Mở frontend qua `http://localhost:8000`, không mở file HTML trực tiếp. |

### Làm lại database từ đầu

Lệnh này xóa toàn bộ dữ liệu của container và volume của bạn:

```powershell
docker compose down -v
```

Sau đó chạy lại:

```powershell
.\setup-db.bat
```

---

## 8. API tiêu biểu

| Endpoint | Method | Ghi chú |
| --- | --- | --- |
| `/api/public/auth/login` | POST | Đăng nhập bằng `email` + `password`, trả JWT. |
| `/api/public/centers` | GET | Danh sách cơ sở. |
| `/api/public/enroll/pending` | POST | Đăng ký học. |
| `/api/public/giaovien/{idNv}/schedule` | GET | Lịch dạy của giáo viên. |
| `/api/public/giaovien/buoihoc/{idBh}/details` | GET | Chi tiết buổi học. |
| `/api/public/giaovien/lophoc/{idLh}/baitap` | GET | Bài tập của lớp. |

Các endpoint `/api/portal/...` yêu cầu header `Authorization: Bearer <token>`.

---

## 9. Lưu ý

- Đây là **bản demo**. Mật khẩu tài khoản đang lưu dạng văn bản thường, một số endpoint chưa có xác thực. Không đưa lên môi trường thật khi chưa xử lý.
- Không commit file `.env`, `application-local.properties`, và không đưa mật khẩu, khóa API vào code hay vào chat.
- Dữ liệu trong `database/seed_demo.sql` là giả, không dùng dữ liệu thật của học viên.

---

## 10. Đóng góp

1. Tạo branch từ `main`: `git checkout -b feature/ten-tinh-nang`.
2. Commit theo quy ước: `feat:`, `fix:`, `docs:`...
3. Mở Pull Request, mô tả thay đổi và đính kèm ảnh chụp nếu thay đổi giao diện.
