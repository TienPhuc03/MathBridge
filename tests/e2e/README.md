# Kiểm thử tự động E2E (Playwright) — MathBridge

Bộ kiểm thử giao diện end-to-end bằng **Playwright** đặt tại `tests/e2e/`, tổ chức theo mô hình Page Object Model (POM).

## 1. Yêu cầu trước khi chạy

- **Node.js** 18 trở lên (khuyến nghị Node.js 20/22 LTS).
- Hệ thống MathBridge đang chạy đầy đủ:
  - SQL Server Docker (`mathbridge-mssql`, đã nạp `schema.sql` và `seed_demo.sql`).
  - Backend Spring Boot tại `http://localhost:8080`.
  - Frontend tại `http://localhost:8000` (chạy bằng `.\run-all.bat`).

## 2. Cài đặt lần đầu

```powershell
cd tests\e2e
npm install
npx playwright install chromium
```

## 3. Chạy kiểm thử

```powershell
# Chạy toàn bộ test (headless)
npm test

# Chỉ chạy nhóm luồng đăng nhập
npm run test:login

# Chạy có mở trình duyệt để quan sát
npm run test:headed

# Mở giao diện Playwright UI Mode
npm run test:ui

# Xem báo cáo HTML sau khi chạy
npm run report
```

Có thể ghi đè URL frontend bằng biến môi trường `BASE_URL` (mặc định `http://localhost:8000`):

```powershell
$env:BASE_URL = "http://localhost:8000"
npm test
```

## 4. Cấu trúc thư mục

```text
tests/e2e/
├── package.json            # Khai báo @playwright/test và npm scripts
├── playwright.config.js    # Cấu hình baseURL, reporter HTML, screenshot/trace khi fail
├── fixtures/
│   └── accounts.js         # Tài khoản demo (Học sinh, Giáo viên, Cố vấn, Admin) và dữ liệu sai
├── pages/                  # Page Object Model cho các trang đăng nhập
│   ├── StudentLoginPage.js # /pages/login.html
│   ├── PortalLoginPage.js  # /portal/LoginPortal.html
│   └── AdminLoginPage.js   # /portal/admin/login.html
└── specs/
    └── auth/
        ├── student-login.spec.js
        ├── portal-login.spec.js
        └── admin-login.spec.js
```

## 5. Phạm vi kịch bản đăng nhập hiện có (`specs/auth`)

- **Học sinh (`/pages/login.html`)**: đăng nhập thành công (`R001` → lưu JWT & chuyển về `index.html`), bỏ trống email/mật khẩu, sai mật khẩu, email không tồn tại, dùng tài khoản vai trò khác bị chặn, chuyển tab Đăng nhập/Đăng ký tự xóa thông báo lỗi.
- **Giáo viên & Cố vấn (`/portal/LoginPortal.html`)**: đăng nhập Giáo viên (`R002` → `portal/teacher/index_teacher.html`), đăng nhập Cố vấn (`R003` → `portal/tutor/index_tutor.html`), bỏ trống trường bắt buộc, sai mật khẩu, tài khoản Học sinh/Admin bị chặn.
- **Admin (`/portal/admin/login.html`)**: đăng nhập Admin (`R005` → `portal/admin/index_admin.html`), sai mật khẩu, tài khoản không có quyền Admin bị chặn, tự động chuyển vào Dashboard khi đã có phiên đăng nhập hợp lệ.
