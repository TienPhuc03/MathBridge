# Danh sách Tài khoản & Dữ liệu Test (MathBridge)

Tài liệu này tổng hợp toàn bộ tài khoản đăng nhập và dữ liệu mẫu được nạp từ `database/seed_demo.sql`.

---

## 1. Tài khoản đăng nhập (Email / Mật khẩu)

### Quản trị viên (Admin)
| ID_TK | Email | Mật khẩu | Vai trò | Trạng thái |
|---|---|---|---|---|
| `TK001` | `admin@mathbridge.local` | `admin123` | `ADMIN` (`R005`) | `active` |

### Giáo viên
| ID_TK | ID_NV | Họ và tên | Email | Mật khẩu | Cơ sở | Trạng thái |
|---|---|---|---|---|---|---|
| `TK002` | `NV001` | Trần Thị Lan | `gv1@mathbridge.local` | `gv123` | `CS001` | `active` |
| `TK005` | `NV003` | Phạm Quốc Huy | `gv2@mathbridge.local` | `gv123` | `CS002` | `active` |
| `TK011` | `NV005` | Đặng Thanh Tùng | `gv3@mathbridge.local` | `gv123` | `CS003` | `active` |

### Cố vấn học tập
| ID_TK | ID_NV | Họ và tên | Email | Mật khẩu | Cơ sở | Trạng thái |
|---|---|---|---|---|---|---|
| `TK003` | `NV002` | Lê Văn Minh | `covan1@mathbridge.local` | `cv123` | `CS001` | `active` |
| `TK006` | `NV004` | Hoàng Thị Mai | `covan2@mathbridge.local` | `cv123` | `CS002` | `active` |
| `TK012` | `NV006` | Bùi Ngọc Hân | `covan3@mathbridge.local` | `cv123` | `CS003` | `active` |

### Học sinh
| ID_TK | ID_HS | Họ và tên | Email | Mật khẩu | Trạng thái |
|---|---|---|---|---|---|
| `TK004` | `HS001` | Nguyễn Văn An | `hs1@mathbridge.local` | `hs123` | `active` |
| `TK007` | `HS002` | Trần Thị Bình | `hs2@mathbridge.local` | `hs123` | `active` |
| `TK008` | `HS003` | Lê Hoàng Cường | `hs3@mathbridge.local` | `hs123` | `active` |
| `TK009` | `HS004` | Phạm Minh Dung | `hs4@mathbridge.local` | `hs123` | `active` |
| `TK010` | `HS005` | Vũ Đức Em | `hs5@mathbridge.local` | `hs123` | `LOCK` |
| `TK013` | `HS006` | Đỗ Gia Bảo | `hs6@mathbridge.local` | `hs123` | `active` |
| `TK014` | `HS007` | Ngô Thị Châu | `hs7@mathbridge.local` | `hs123` | `active` |
| `TK015` | `HS008` | Dương Quốc Đạt | `hs8@mathbridge.local` | `hs123` | `active` |
| `TK016` | `HS009` | Lý Minh Hà | `hs9@mathbridge.local` | `hs123` | `active` |
| `TK017` | `HS010` | Tô Hoàng Khang | `hs10@mathbridge.local` | `hs123` | `active` |
| `TK018` | `HS011` | Phan Thị Linh | `hs11@mathbridge.local` | `hs123` | `active` |
| `TK019` | `HS012` | Võ Anh Tuấn | `hs12@mathbridge.local` | `hs123` | `active` |
| `TK020` | `HS013` | Trịnh Ngọc Vy | `hs13@mathbridge.local` | `hs123` | `active` |
| `TK021` | `HS014` | Huỳnh Tấn Phát | `hs14@mathbridge.local` | `hs123` | `active` |
| `TK022` | `HS015` | Mai Phương Thảo | `hs15@mathbridge.local` | `hs123` | `active` |

---

## 2. Cơ sở, Chương trình & Phòng học

### Cơ sở (`CoSo`)
- `CS001`: Cơ sở demo — Địa chỉ demo
- `CS002`: Cơ sở Quận 1 — 123 Nguyễn Huệ, Q.1, TP.HCM
- `CS003`: Cơ sở Thủ Đức — 45 Võ Văn Ngân, TP. Thủ Đức

### Chương trình (`ChuongTrinh`)
- `CT001`: Toán 9 (demo)
- `CT002`: Toán 10 - Cơ bản
- `CT003`: Toán 12 - Luyện thi ĐH

### Phòng học (`Phong`)
- `PH001`: Phòng 101 (`CS001`)
- `PH002`: Phòng 102 (`CS001`)
- `PH003`: Phòng 201 (`CS002`)
- `PH004`: Phòng 202 (`CS002`)
- `PH005`: Phòng 301 (`CS003`)

---

## 3. Lớp học & Buổi học

### Lớp học (`LopHoc`)
| ID_LH | Tên lớp | Chương trình | Giáo viên | Hình thức | Lịch học | Học phí/tháng | Trạng thái |
|---|---|---|---|---|---|---|---|
| `LH001` | Toán 9 demo - Lớp 1 | `CT001` | `NV001` | Offline | 2-4-6 | 1,500,000 | Đang mở |
| `LH002` | Toán 10 - Lớp A | `CT002` | `NV001` | Offline | 3-5-7 | 1,800,000 | Đang mở |
| `LH003` | Toán 12 - Luyện đề | `CT003` | `NV003` | Online | 2-4-6 | 2,200,000 | Đang tuyển sinh |
| `LH004` | Toán 9 - Lớp B | `CT001` | `NV005` | Offline | 3-5-7 | 1,600,000 | Tạm dừng |
| `LH005` | Toán 10 - Nâng cao | `CT002` | `NV003` | Offline | 2-4-6 | 2,000,000 | Đang mở |
| `LH006` | Toán 12 - Cấp tốc | `CT003` | `NV005` | Online | 3-5-7 | 2,500,000 | Đã kết thúc |

### Buổi học (`BuoiHocChiTiet`)
> **Lưu ý:** Cặp buổi học **`BH001`** và **`BH009`** cố ý trùng phòng (`PH001`), cùng ngày (`2026-12-14`) và chồng giờ (`18:00-19:30` vs `19:00-20:30`) để test chức năng phát hiện trùng lịch.

| ID_BH | Lớp | Phòng | Ngày học | Giờ học | Ghi chú |
|---|---|---|---|---|---|
| `BH001` | `LH001` | `PH001` | 2026-12-14 | 18:00 - 19:30 | **Trùng lịch với `BH009`** |
| `BH002` | `LH001` | `PH001` | 2026-12-16 | 18:00 - 19:30 | test |
| `BH003` | `LH002` | `PH002` | 2026-12-15 | 17:30 - 19:00 | test |
| `BH004` | `LH003` | `PH003` | 2026-12-16 | 19:30 - 21:00 | test |
| `BH005` | `LH004` | `PH005` | 2026-12-17 | 18:00 - 19:30 | test |
| `BH006` | `LH005` | `PH004` | 2026-12-18 | 17:30 - 19:00 | test |
| `BH007` | `LH005` | `PH004` | 2026-12-20 | 17:30 - 19:00 | test |
| `BH008` | `LH006` | `PH003` | 2026-12-19 | 19:30 - 21:00 | test |
| `BH009` | `LH002` | `PH001` | 2026-12-14 | 19:00 - 20:30 | **Cố ý trùng phòng & giờ với `BH001`** |

---

## 4. Bài tập, Thanh toán & Nghiệp vụ khác

- **Bài tập (`BaiTap`):** `BT001` (Trắc nghiệm, `BH001`), `BT002` (Tự luận, `BH003`), `BT003` (Tự luận, `BH005`), `BT004` (Trắc nghiệm, `BH006`).
- **Bài nộp (`BaiNop`):** `BN001`..`BN006` (gồm cả bài đã chấm điểm và bài đã nộp chờ chấm) + `BinhLuanBaiNop` (`BL001`, `BL002`).
- **Hóa đơn (`HoaDon`):** `HD001`..`HD006` (gồm 3 hóa đơn đã thanh toán `LS001`–`LS003` và 3 hóa đơn chưa thanh toán).
- **Đánh giá:** `DanhGiaLopHoc` (`DG001`), `DanhGiaBuoiHoc` (`DGB01`, `DGB02`).
- **Kết quả học tập (`KetQuaHocTap`):** `KQ001`..`KQ005`.
- **Yêu cầu hỗ trợ (`YeuCauHoTro`):** `YC001`..`YC003`.
- **Liên hệ tư vấn (`LienHeTuVan`):** `TV001`, `TV002`.
- **Tuyển dụng:** `TinTuyenDung` (`TD001`), `UngVien` (`UV001`).

---

## 5. Các file đã thay đổi & Hướng dẫn chạy lại

### Các file đã thay đổi / tạo mới
1. `database/seed_demo.sql` — Bổ sung toàn bộ dữ liệu test mở rộng (tài khoản, nhân viên, học sinh, lớp học, buổi học, bài tập, bài nộp, hóa đơn, đánh giá, hỗ trợ, tuyển dụng).
2. `docs/TEST_DATA_ACCOUNTS.md` — File tổng hợp tài khoản, mật khẩu, dữ liệu test và hướng dẫn chạy.

### Hướng dẫn chạy để tạo mới & nạp lại dữ liệu
1. **Nếu chưa từng tạo database:**
   - Chạy file `setup-db.bat` ở thư mục gốc (sẽ tự khởi động Docker SQL Server và chạy `database/init-db.ps1`).
2. **Nếu database `MathBridge` đã tồn tại từ trước (cần xóa để nạp lại dữ liệu mới):**
   Mở PowerShell tại thư mục gốc `MathBridge-main` và chạy:
   ```powershell
   $pw = (Get-Content .env | Where-Object { $_ -match '^MSSQL_SA_PASSWORD=' }) -replace '^MSSQL_SA_PASSWORD=',''
   docker exec mathbridge-mssql /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -P "$pw" -C -Q "ALTER DATABASE MathBridge SET SINGLE_USER WITH ROLLBACK IMMEDIATE; DROP DATABASE MathBridge;"
   powershell -NoProfile -ExecutionPolicy Bypass -File ".\database\init-db.ps1"
   ```
3. **Khởi động Backend & Frontend:**
   - Chạy `run-all.bat` (hoặc chạy riêng `run-backend.bat` và `run-frontend.bat`), sau đó truy cập `http://localhost:8000`.
