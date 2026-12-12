-- =====================================================================
-- DỮ LIỆU DEMO TỐI THIỂU cho MathBridge (toàn bộ là dữ liệu giả).
-- Chạy sau khi đã tạo schema (schema.sql). Không chứa dữ liệu thật.
--
-- Tài khoản demo (đăng nhập bằng email + mật khẩu):
--   admin@mathbridge.local  / admin123   (vai trò R005 - quản trị)
--   gv1@mathbridge.local    / gv123      (vai trò R002 - giáo viên)
--   covan1@mathbridge.local / cv123      (vai trò R003 - cố vấn)
--   hs1@mathbridge.local    / hs123      (vai trò R001 - học sinh)
-- Mật khẩu đang được lưu dạng văn bản thường vì code hiện tại so sánh trực tiếp.
-- =====================================================================
SET NOCOUNT ON;

-- Vai trò
INSERT INTO Role (ID_Role, TenVaiTro, GhiChu) VALUES
 (N'R001', N'HOC_SINH', N'Học sinh'),
 (N'R002', N'GIAO_VIEN', N'Giáo viên'),
 (N'R003', N'CO_VAN', N'Cố vấn học tập'),
 (N'R005', N'ADMIN', N'Quản trị viên');

-- Cơ sở và chương trình
INSERT INTO CoSo (ID_CS, TENCOSO, DIACHI2, HOTLINE, NGAYLAMVIEC, GIOMOCUA, GIODONGCUA) VALUES
 (N'CS001', N'Cơ sở demo', N'Địa chỉ demo', N'0000000000', N'Thứ 2 - Thứ 7', '08:00', '20:00');

INSERT INTO ChuongTrinh (ID_CT, TenCT, MoTa) VALUES
 (N'CT001', N'Toán 9 (demo)', N'Chương trình demo');

INSERT INTO CS_DaoTao_CT (ID_CS, ID_CT) VALUES (N'CS001', N'CT001');

-- Tài khoản (ID_HS và ID_NV là khóa không ràng buộc, nên điền trực tiếp)
INSERT INTO TaiKhoan (ID_TK, Email, PassWord, ID_HS, ID_NV, ThoiDiemTao, TrangThai) VALUES
 (N'TK001', N'admin@mathbridge.local',  N'admin123', NULL,    NULL,    GETDATE(), N'active'),
 (N'TK002', N'gv1@mathbridge.local',    N'gv123',    NULL,    N'NV001', GETDATE(), N'active'),
 (N'TK003', N'covan1@mathbridge.local', N'cv123',    NULL,    N'NV002', GETDATE(), N'active'),
 (N'TK004', N'hs1@mathbridge.local',    N'hs123',    N'HS001', NULL,    GETDATE(), N'active');

INSERT INTO TaiKhoan_VaiTro (ID_TK, ID_Role) VALUES
 (N'TK001', N'R005'),
 (N'TK002', N'R002'),
 (N'TK003', N'R003'),
 (N'TK004', N'R001');

-- Nhân viên (giáo viên và cố vấn)
INSERT INTO NhanVien (ID_NV, Ho, TenDem, Ten, Email, SDT, GioiTinh, ID_CS, ID_TK, ChucVu, ChuyenMon, KinhNghiem, ThoiGianTao, ThoiGianCapNhat, TrangThaiHoatDong) VALUES
 (N'NV001', N'Trần', N'Thị', N'Lan',  N'gv1@mathbridge.local',    N'0900000002', 0, N'CS001', N'TK002', N'Giáo viên', N'Toán',  5, GETDATE(), GETDATE(), 1),
 (N'NV002', N'Lê',   N'Văn', N'Minh', N'covan1@mathbridge.local', N'0900000003', 1, N'CS001', N'TK003', N'Cố vấn',   N'Tư vấn', 3, GETDATE(), GETDATE(), 1);

-- Học sinh
INSERT INTO HocSinh (ID_HS, Ho, TenDem, Ten, Email, SDT, DiaChi, GioiTinh, NgaySinh, ID_TK, ThoiGianTao, ThoiGianCapNhat, TrangThaiHoatDong) VALUES
 (N'HS001', N'Nguyễn', N'Văn', N'An', N'hs1@mathbridge.local', N'0900000001', N'Địa chỉ demo', 1, '2010-05-01', N'TK004', GETDATE(), GETDATE(), 1);

-- Phòng, lớp, buổi học
INSERT INTO Phong (ID_Phong, TenPhong, ID_CS, LoaiPhong, Tang, GhiChu) VALUES
 (N'PH001', N'Phòng 101', N'CS001', N'Lớp học', N'1', N'demo');

INSERT INTO LopHoc (ID_LH, TenLop, ID_CT, ID_NV, HinhThucHoc, LoaiNgay, SoBuoi, NgayBatDau, MucGia_thang, TrangThai, MoTa) VALUES
 (N'LH001', N'Toán 9 demo - Lớp 1', N'CT001', N'NV001', N'Offline', N'2-4-6', N'12', '2026-12-14', 1500000, N'Đang mở', N'Lớp demo');

INSERT INTO BuoiHocChiTiet (ID_BH, ID_LH, ID_Phong, NgayHoc, GioBatDau, GioKetThuc, TenCaHoc, ThuTuBuoiHoc, NoiDung, GhiChu) VALUES
 (N'BH001', N'LH001', N'PH001', '2026-12-14', '2026-12-14 18:00', '2026-12-14 19:30', N'Ca tối', N'1', N'Buổi 1 - Hàm số (demo)', N'demo');

-- Ghi danh và phân công cố vấn
INSERT INTO DangKyLH (ID_HS, ID_LH) VALUES (N'HS001', N'LH001');

INSERT INTO CoVan_HocSinh (ID_HS, ID_NV, NgayBatDau, TrangThai, GhiChu) VALUES
 (N'HS001', N'NV002', '2026-12-01', N'Đang phụ trách', N'demo');
