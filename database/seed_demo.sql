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
 (N'HS001', N'NV002', '2026-12-01', N'Đang cố vấn', N'demo');

-- =====================================================================
-- DỮ LIỆU TEST BỔ SUNG (MB-20)
-- =====================================================================

-- Cơ sở & chương trình bổ sung
INSERT INTO CoSo (ID_CS, TENCOSO, DIACHI2, HOTLINE, NGAYLAMVIEC, GIOMOCUA, GIODONGCUA) VALUES
 (N'CS002', N'Cơ sở Quận 1', N'123 Nguyễn Huệ, Q.1, TP.HCM', N'0281234567', N'Thứ 2 - Chủ nhật', '07:30', '21:00');

INSERT INTO ChuongTrinh (ID_CT, TenCT, MoTa) VALUES
 (N'CT002', N'Toán 10 - Cơ bản', N'Chương trình Toán lớp 10 cơ bản'),
 (N'CT003', N'Toán 12 - Luyện thi ĐH', N'Ôn thi THPT Quốc gia môn Toán');

INSERT INTO CS_DaoTao_CT (ID_CS, ID_CT) VALUES
 (N'CS001', N'CT002'),
 (N'CS002', N'CT001'),
 (N'CS002', N'CT003');

-- Tài khoản bổ sung (giáo viên, cố vấn, học sinh)
INSERT INTO TaiKhoan (ID_TK, Email, PassWord, ID_HS, ID_NV, ThoiDiemTao, TrangThai) VALUES
 (N'TK005', N'gv2@mathbridge.local',    N'gv123', NULL,    N'NV003', GETDATE(), N'active'),
 (N'TK006', N'covan2@mathbridge.local', N'cv123', NULL,    N'NV004', GETDATE(), N'active'),
 (N'TK007', N'hs2@mathbridge.local',    N'hs123', N'HS002', NULL,    GETDATE(), N'active'),
 (N'TK008', N'hs3@mathbridge.local',    N'hs123', N'HS003', NULL,    GETDATE(), N'active'),
 (N'TK009', N'hs4@mathbridge.local',    N'hs123', N'HS004', NULL,    GETDATE(), N'active'),
 (N'TK010', N'hs5@mathbridge.local',    N'hs123', N'HS005', NULL,    GETDATE(), N'LOCK');

INSERT INTO TaiKhoan_VaiTro (ID_TK, ID_Role) VALUES
 (N'TK005', N'R002'),
 (N'TK006', N'R003'),
 (N'TK007', N'R001'),
 (N'TK008', N'R001'),
 (N'TK009', N'R001'),
 (N'TK010', N'R001');

-- Nhân viên bổ sung
INSERT INTO NhanVien (ID_NV, Ho, TenDem, Ten, Email, SDT, GioiTinh, ID_CS, ID_TK, ChucVu, ChuyenMon, KinhNghiem, ThoiGianTao, ThoiGianCapNhat, TrangThaiHoatDong) VALUES
 (N'NV003', N'Phạm',  N'Quốc', N'Huy',  N'gv2@mathbridge.local',    N'0900000004', 1, N'CS002', N'TK005', N'Giáo viên', N'Toán nâng cao', 7, GETDATE(), GETDATE(), 1),
 (N'NV004', N'Hoàng', N'Thị',  N'Mai',  N'covan2@mathbridge.local', N'0900000005', 0, N'CS002', N'TK006', N'Cố vấn',    N'Tư vấn học tập', 4, GETDATE(), GETDATE(), 1);

-- Học sinh bổ sung
INSERT INTO HocSinh (ID_HS, Ho, TenDem, Ten, Email, SDT, DiaChi, GioiTinh, NgaySinh, ID_TK, ThoiGianTao, ThoiGianCapNhat, TrangThaiHoatDong) VALUES
 (N'HS002', N'Trần',   N'Thị',  N'Bình',  N'hs2@mathbridge.local', N'0900000012', N'Quận 3, TP.HCM',  0, '2009-08-15', N'TK007', GETDATE(), GETDATE(), 1),
 (N'HS003', N'Lê',     N'Hoàng',N'Cường', N'hs3@mathbridge.local', N'0900000013', N'Quận 5, TP.HCM',  1, '2009-11-20', N'TK008', GETDATE(), GETDATE(), 1),
 (N'HS004', N'Phạm',   N'Minh', N'Dung',  N'hs4@mathbridge.local', N'0900000014', N'Quận 1, TP.HCM',  0, '2008-03-10', N'TK009', GETDATE(), GETDATE(), 1),
 (N'HS005', N'Vũ',     N'Đức',  N'Em',    N'hs5@mathbridge.local', N'0900000015', N'Quận 10, TP.HCM', 1, '2010-01-25', N'TK010', GETDATE(), GETDATE(), 0);

-- Phòng, lớp học, buổi học bổ sung
INSERT INTO Phong (ID_Phong, TenPhong, ID_CS, LoaiPhong, Tang, GhiChu) VALUES
 (N'PH002', N'Phòng 102', N'CS001', N'Lớp học', N'1', N'Phòng máy chiếu'),
 (N'PH003', N'Phòng 201', N'CS002', N'Lớp học', N'2', N'Phòng lớn');

INSERT INTO LopHoc (ID_LH, TenLop, ID_CT, ID_NV, HinhThucHoc, LoaiNgay, SoBuoi, NgayBatDau, MucGia_thang, TrangThai, MoTa) VALUES
 (N'LH002', N'Toán 10 - Lớp A', N'CT002', N'NV001', N'Offline', N'3-5-7', N'16', '2026-12-15', 1800000, N'Đang mở', N'Lớp Toán 10 cơ bản'),
 (N'LH003', N'Toán 12 - Luyện đề', N'CT003', N'NV003', N'Online', N'2-4-6', N'20', '2026-12-16', 2200000, N'Đang tuyển sinh', N'Lớp luyện thi ĐH');

INSERT INTO BuoiHocChiTiet (ID_BH, ID_LH, ID_Phong, NgayHoc, GioBatDau, GioKetThuc, TenCaHoc, ThuTuBuoiHoc, NoiDung, GhiChu) VALUES
 (N'BH002', N'LH001', N'PH001', '2026-12-16', '2026-12-16 18:00', '2026-12-16 19:30', N'Ca tối', N'2', N'Buổi 2 - Phương trình bậc hai', N'test'),
 (N'BH003', N'LH002', N'PH002', '2026-12-15', '2026-12-15 17:30', '2026-12-15 19:00', N'Ca chiều', N'1', N'Buổi 1 - Mệnh đề và tập hợp', N'test'),
 (N'BH004', N'LH003', N'PH003', '2026-12-16', '2026-12-16 19:30', '2026-12-16 21:00', N'Ca tối', N'1', N'Buổi 1 - Khảo sát hàm số', N'test');

-- Ghi danh & phân công cố vấn bổ sung
INSERT INTO DangKyLH (ID_HS, ID_LH) VALUES
 (N'HS002', N'LH002'),
 (N'HS003', N'LH002'),
 (N'HS004', N'LH003');

INSERT INTO CoVan_HocSinh (ID_HS, ID_NV, NgayBatDau, TrangThai, GhiChu) VALUES
 (N'HS002', N'NV002', '2026-12-01', N'Đang cố vấn', N'test'),
 (N'HS003', N'NV002', '2026-12-05', N'Đang cố vấn', N'test'),
 (N'HS004', N'NV004', '2026-12-01', N'Đang cố vấn', N'test');

-- Bài tập & bài nộp
INSERT INTO BaiTap (ID_BT, ID_BH, TieuDe, MoTa, LoaiBT, NgayBatDau, NgayKetThuc, ThoiLuongPhut, ChoPhepLamBai, GhiChu) VALUES
 (N'BT001', N'BH001', N'Bài tập Hàm số bậc nhất', N'Làm 5 câu trắc nghiệm', N'Trắc nghiệm', '2026-12-14 19:30', '2026-12-21 23:59', 30, 1, N'test'),
 (N'BT002', N'BH003', N'Bài tập Tập hợp', N'Giải bài tập tự luận', N'Tự luận', '2026-12-15 19:00', '2026-12-22 23:59', 45, 1, N'test');

INSERT INTO BaiNop (ID_BN, ID_BT, ID_HS, NoiDungBai, DiemSo, SoCauDung, TongSoCau, TrangThai, NhanXet) VALUES
 (N'BN001', N'BT001', N'HS001', N'Bài làm của HS001', 8.50, 4, 5, N'DA_CHAM', N'Làm tốt, cẩn thận hơn ở câu 5'),
 (N'BN002', N'BT002', N'HS002', N'Bài làm của HS002', NULL, NULL, NULL, N'Đã nộp', NULL);

-- Phương thức thanh toán, lịch sử & hóa đơn
INSERT INTO PhuongThucThanhToan (ID_PT, TenPT, HinhThucTT, GhiChu) VALUES
 (N'PT001', N'Chuyển khoản ngân hàng', N'Chuyển khoản', N'test'),
 (N'PT002', N'Tiền mặt tại quầy', N'Tiền mặt', N'test');

INSERT INTO LichSuThanhToan (ID_LS, ID_PT, HinhThuc, Thang, TongTien, TrangThaiThanhToan, GhiChu) VALUES
 (N'LS001', N'PT001', N'Chuyển khoản', N'12/2026', 1500000, N'Thành công', N'Thanh toán học phí tháng 12');

INSERT INTO HoaDon (ID_HoaDon, ID_HS, ID_LH, ID_LS, NgayDangKy, HanThanhToan, NgayThanhToan, SoThang, TongTien, TrangThai) VALUES
 (N'HD001', N'HS001', N'LH001', N'LS001', '2026-12-01', '2026-12-10', '2026-12-05', N'1', 1500000, N'Đã thanh toán'),
 (N'HD002', N'HS002', N'LH002', NULL,     '2026-12-10', '2026-12-25', NULL,         N'1', 1800000, N'Chưa thanh toán');

-- Đánh giá, kết quả học tập & yêu cầu hỗ trợ
INSERT INTO DanhGiaLopHoc (ID_DGLH, ID_HS, ID_LH, DiemDanhGia, NhanXet, ThoiDiemDanhGia) VALUES
 (N'DG001', N'HS001', N'LH001', 5, N'Giáo viên giảng dễ hiểu', GETDATE());

INSERT INTO KetQuaHocTap (ID_KQ, ID_HS, ID_LH, DiemTrungBinh, DiemTongKet, XepLoai) VALUES
 (N'KQ001', N'HS001', N'LH001', 8.50, 8.75, N'Giỏi'),
 (N'KQ002', N'HS002', N'LH002', 7.80, 8.00, N'Giỏi');

INSERT INTO YeuCauHoTro (ID_YC, ID_HS, ID_LH, LoaiYeuCau, TieuDe, NoiDung, TrangThai, ThoiDiemTao) VALUES
 (N'YC001', N'HS002', N'LH002', N'Học vụ', N'Xin đổi ca học', N'Em muốn xin chuyển sang ca tối thứ 2-4-6', N'Đang xử lý', GETDATE());

-- =====================================================================
-- DỮ LIỆU TEST MỞ RỘNG (THÊM NHIỀU BẢN GHI ĐỂ TEST DANH SÁCH & PHÂN TRANG)
-- =====================================================================

-- Thêm cơ sở & phòng học
INSERT INTO CoSo (ID_CS, TENCOSO, DIACHI2, HOTLINE, NGAYLAMVIEC, GIOMOCUA, GIODONGCUA) VALUES
 (N'CS003', N'Cơ sở Thủ Đức', N'45 Võ Văn Ngân, TP. Thủ Đức', N'0289876543', N'Thứ 2 - Thứ 7', '08:00', '20:30');

INSERT INTO Phong (ID_Phong, TenPhong, ID_CS, LoaiPhong, Tang, GhiChu) VALUES
 (N'PH004', N'Phòng 202', N'CS002', N'Lớp học', N'2', N'Phòng điều hòa'),
 (N'PH005', N'Phòng 301', N'CS003', N'Lớp học', N'3', N'Phòng mới');

-- Thêm tài khoản (GV, Cố vấn, 10 học sinh HS006..HS015)
INSERT INTO TaiKhoan (ID_TK, Email, PassWord, ID_HS, ID_NV, ThoiDiemTao, TrangThai) VALUES
 (N'TK011', N'gv3@mathbridge.local',    N'gv123', NULL,    N'NV005', GETDATE(), N'active'),
 (N'TK012', N'covan3@mathbridge.local', N'cv123', NULL,    N'NV006', GETDATE(), N'active'),
 (N'TK013', N'hs6@mathbridge.local',    N'hs123', N'HS006', NULL,    GETDATE(), N'active'),
 (N'TK014', N'hs7@mathbridge.local',    N'hs123', N'HS007', NULL,    GETDATE(), N'active'),
 (N'TK015', N'hs8@mathbridge.local',    N'hs123', N'HS008', NULL,    GETDATE(), N'active'),
 (N'TK016', N'hs9@mathbridge.local',    N'hs123', N'HS009', NULL,    GETDATE(), N'active'),
 (N'TK017', N'hs10@mathbridge.local',   N'hs123', N'HS010', NULL,    GETDATE(), N'active'),
 (N'TK018', N'hs11@mathbridge.local',   N'hs123', N'HS011', NULL,    GETDATE(), N'active'),
 (N'TK019', N'hs12@mathbridge.local',   N'hs123', N'HS012', NULL,    GETDATE(), N'active'),
 (N'TK020', N'hs13@mathbridge.local',   N'hs123', N'HS013', NULL,    GETDATE(), N'active'),
 (N'TK021', N'hs14@mathbridge.local',   N'hs123', N'HS014', NULL,    GETDATE(), N'active'),
 (N'TK022', N'hs15@mathbridge.local',   N'hs123', N'HS015', NULL,    GETDATE(), N'active');

INSERT INTO TaiKhoan_VaiTro (ID_TK, ID_Role) VALUES
 (N'TK011', N'R002'),
 (N'TK012', N'R003'),
 (N'TK013', N'R001'),
 (N'TK014', N'R001'),
 (N'TK015', N'R001'),
 (N'TK016', N'R001'),
 (N'TK017', N'R001'),
 (N'TK018', N'R001'),
 (N'TK019', N'R001'),
 (N'TK020', N'R001'),
 (N'TK021', N'R001'),
 (N'TK022', N'R001');

-- Thêm nhân viên
INSERT INTO NhanVien (ID_NV, Ho, TenDem, Ten, Email, SDT, GioiTinh, ID_CS, ID_TK, ChucVu, ChuyenMon, KinhNghiem, ThoiGianTao, ThoiGianCapNhat, TrangThaiHoatDong) VALUES
 (N'NV005', N'Đặng', N'Thanh', N'Tùng',  N'gv3@mathbridge.local',    N'0900000006', 1, N'CS003', N'TK011', N'Giáo viên', N'Hình học', 6, GETDATE(), GETDATE(), 1),
 (N'NV006', N'Bùi',  N'Ngọc',  N'Hân',   N'covan3@mathbridge.local', N'0900000007', 0, N'CS003', N'TK012', N'Cố vấn',    N'Tư vấn',   2, GETDATE(), GETDATE(), 1);

-- Thêm 10 học sinh
INSERT INTO HocSinh (ID_HS, Ho, TenDem, Ten, Email, SDT, DiaChi, GioiTinh, NgaySinh, ID_TK, ThoiGianTao, ThoiGianCapNhat, TrangThaiHoatDong) VALUES
 (N'HS006', N'Đỗ',     N'Gia',   N'Bảo',   N'hs6@mathbridge.local',  N'0900000016', N'Quận 7, TP.HCM',   1, '2009-02-14', N'TK013', GETDATE(), GETDATE(), 1),
 (N'HS007', N'Ngô',    N'Thị',   N'Châu',  N'hs7@mathbridge.local',  N'0900000017', N'Quận 2, TP.HCM',   0, '2009-04-22', N'TK014', GETDATE(), GETDATE(), 1),
 (N'HS008', N'Dương',  N'Quốc',  N'Đạt',   N'hs8@mathbridge.local',  N'0900000018', N'Quận 4, TP.HCM',   1, '2008-07-19', N'TK015', GETDATE(), GETDATE(), 1),
 (N'HS009', N'Lý',     N'Minh',  N'Hà',    N'hs9@mathbridge.local',  N'0900000019', N'Quận 6, TP.HCM',   0, '2010-09-05', N'TK016', GETDATE(), GETDATE(), 1),
 (N'HS010', N'Tô',     N'Hoàng', N'Khang', N'hs10@mathbridge.local', N'0900000020', N'Quận 8, TP.HCM',   1, '2008-12-11', N'TK017', GETDATE(), GETDATE(), 1),
 (N'HS011', N'Phan',   N'Thị',   N'Linh',  N'hs11@mathbridge.local', N'0900000021', N'Bình Thạnh, HCM',  0, '2009-06-30', N'TK018', GETDATE(), GETDATE(), 1),
 (N'HS012', N'Võ',     N'Anh',   N'Tuấn',  N'hs12@mathbridge.local', N'0900000022', N'Phú Nhuận, HCM',   1, '2010-03-18', N'TK019', GETDATE(), GETDATE(), 1),
 (N'HS013', N'Trịnh',  N'Ngọc',  N'Vy',    N'hs13@mathbridge.local', N'0900000023', N'Tân Bình, HCM',    0, '2008-10-08', N'TK020', GETDATE(), GETDATE(), 1),
 (N'HS014', N'Huỳnh',  N'Tấn',   N'Phát',  N'hs14@mathbridge.local', N'0900000024', N'Gò Vấp, HCM',      1, '2009-01-12', N'TK021', GETDATE(), GETDATE(), 1),
 (N'HS015', N'Mai',    N'Phương',N'Thảo',  N'hs15@mathbridge.local', N'0900000025', N'Thủ Đức, HCM',     0, '2010-11-27', N'TK022', GETDATE(), GETDATE(), 1);

-- Thêm lớp học & buổi học
INSERT INTO LopHoc (ID_LH, TenLop, ID_CT, ID_NV, HinhThucHoc, LoaiNgay, SoBuoi, NgayBatDau, MucGia_thang, TrangThai, MoTa) VALUES
 (N'LH004', N'Toán 9 - Lớp B',       N'CT001', N'NV005', N'Offline', N'3-5-7', N'12', '2026-12-17', 1600000, N'Tạm dừng', N'Lớp tăng cường'),
 (N'LH005', N'Toán 10 - Nâng cao',   N'CT002', N'NV003', N'Offline', N'2-4-6', N'16', '2026-12-18', 2000000, N'Đang mở', N'Lớp chuyên đề'),
 (N'LH006', N'Toán 12 - Cấp tốc',    N'CT003', N'NV005', N'Online',  N'3-5-7', N'24', '2026-12-19', 2500000, N'Đã kết thúc', N'Luyện đề thi thử');

INSERT INTO BuoiHocChiTiet (ID_BH, ID_LH, ID_Phong, NgayHoc, GioBatDau, GioKetThuc, TenCaHoc, ThuTuBuoiHoc, NoiDung, GhiChu) VALUES
 (N'BH005', N'LH004', N'PH005', '2026-12-17', '2026-12-17 18:00', '2026-12-17 19:30', N'Ca tối',   N'1', N'Buổi 1 - Hệ phương trình', N'test'),
 (N'BH006', N'LH005', N'PH004', '2026-12-18', '2026-12-18 17:30', '2026-12-18 19:00', N'Ca chiều', N'1', N'Buổi 1 - Vectơ', N'test'),
 (N'BH007', N'LH005', N'PH004', '2026-12-20', '2026-12-20 17:30', '2026-12-20 19:00', N'Ca chiều', N'2', N'Buổi 2 - Tích vô hướng', N'test'),
 (N'BH008', N'LH006', N'PH003', '2026-12-19', '2026-12-19 19:30', '2026-12-19 21:00', N'Ca tối',   N'1', N'Buổi 1 - Nguyên hàm tích phân', N'test'),
 (N'BH009', N'LH002', N'PH001', '2026-12-14', '2026-12-14 19:00', '2026-12-14 20:30', N'Ca tối',   N'2', N'Buổi test trùng phòng PH001 và trùng giờ với BH001', N'Cố ý trùng lịch để test');

-- Ghi danh nhiều học sinh vào các lớp
INSERT INTO DangKyLH (ID_HS, ID_LH) VALUES
 (N'HS006', N'LH001'), (N'HS007', N'LH001'), (N'HS008', N'LH003'),
 (N'HS009', N'LH004'), (N'HS010', N'LH003'), (N'HS011', N'LH002'),
 (N'HS012', N'LH004'), (N'HS013', N'LH005'), (N'HS014', N'LH005'),
 (N'HS015', N'LH006');

-- Phân công cố vấn
INSERT INTO CoVan_HocSinh (ID_HS, ID_NV, NgayBatDau, TrangThai, GhiChu) VALUES
 (N'HS006', N'NV002', '2026-12-01', N'Đang cố vấn', N'test'),
 (N'HS007', N'NV004', '2026-12-01', N'Đang cố vấn', N'test'),
 (N'HS008', N'NV004', '2026-12-02', N'Đang cố vấn', N'test'),
 (N'HS009', N'NV006', '2026-12-03', N'Đang cố vấn', N'test'),
 (N'HS010', N'NV006', '2026-12-04', N'Đang cố vấn', N'test');

-- Thêm bài tập, bài nộp & bình luận
INSERT INTO BaiTap (ID_BT, ID_BH, TieuDe, MoTa, LoaiBT, NgayBatDau, NgayKetThuc, ThoiLuongPhut, ChoPhepLamBai, GhiChu) VALUES
 (N'BT003', N'BH005', N'Bài tập Hệ phương trình', N'Giải 4 hệ phương trình', N'Tự luận', '2026-12-17 19:30', '2026-12-24 23:59', 45, 1, N'test'),
 (N'BT004', N'BH006', N'Trắc nghiệm Vectơ', N'10 câu trắc nghiệm cơ bản', N'Trắc nghiệm', '2026-12-18 19:00', '2026-12-25 23:59', 20, 1, N'test');

INSERT INTO BaiNop (ID_BN, ID_BT, ID_HS, NoiDungBai, DiemSo, SoCauDung, TongSoCau, TrangThai, NhanXet) VALUES
 (N'BN003', N'BT001', N'HS006', N'Bài làm của HS006', 9.00, 5, 5, N'DA_CHAM', N'Xuất sắc'),
 (N'BN004', N'BT001', N'HS007', N'Bài làm của HS007', 7.00, 3, 5, N'DA_CHAM', N'Cần ôn lại phần đồ thị'),
 (N'BN005', N'BT003', N'HS009', N'Bài làm của HS009', NULL, NULL, NULL, N'Đã nộp', NULL),
 (N'BN006', N'BT004', N'HS013', N'Bài làm của HS013', 8.00, 8, 10, N'DA_CHAM', N'Tốt');

INSERT INTO BinhLuanBaiNop (ID_BL, ID_BN, ID_TK_Gui, NoiDung, ThoiDiemTao, DaDoc) VALUES
 (N'BL001', N'BN001', N'TK002', N'Em xem lại câu 5 nhé.', GETDATE(), 1),
 (N'BL002', N'BN001', N'TK004', N'Dạ em đã hiểu rồi ạ, cảm ơn cô.', GETDATE(), 0);

-- Thêm lịch sử thanh toán & hóa đơn
INSERT INTO LichSuThanhToan (ID_LS, ID_PT, HinhThuc, Thang, TongTien, TrangThaiThanhToan, GhiChu) VALUES
 (N'LS002', N'PT002', N'Tiền mặt',     N'12/2026', 1800000, N'Thành công', N'Đóng tại quầy'),
 (N'LS003', N'PT001', N'Chuyển khoản', N'12/2026', 2200000, N'Thành công', N'CK Vietcombank');

INSERT INTO HoaDon (ID_HoaDon, ID_HS, ID_LH, ID_LS, NgayDangKy, HanThanhToan, NgayThanhToan, SoThang, TongTien, TrangThai) VALUES
 (N'HD003', N'HS003', N'LH002', N'LS002', '2026-12-05', '2026-12-15', '2026-12-12', N'1', 1800000, N'Đã thanh toán'),
 (N'HD004', N'HS004', N'LH003', N'LS003', '2026-12-06', '2026-12-16', '2026-12-14', N'1', 2200000, N'Đã thanh toán'),
 (N'HD005', N'HS006', N'LH001', NULL,     '2026-12-15', '2026-12-28', NULL,         N'1', 1500000, N'Chưa thanh toán'),
 (N'HD006', N'HS009', N'LH004', NULL,     '2026-12-16', '2026-12-29', NULL,         N'1', 1600000, N'Chưa thanh toán');

-- Thêm đánh giá, kết quả học tập, yêu cầu hỗ trợ, liên hệ tư vấn, tuyển dụng
INSERT INTO DanhGiaBuoiHoc (ID_DGBH, ID_BH, ID_HS, DiemDanhGia, NhanXet, ThoiDiemDanhGia) VALUES
 (N'DGB01', N'BH001', N'HS001', 5, N'Buổi học rất hay', GETDATE()),
 (N'DGB02', N'BH003', N'HS002', 4, N'Bài tập hơi nhanh nhưng dễ hiểu', GETDATE());

INSERT INTO KetQuaHocTap (ID_KQ, ID_HS, ID_LH, DiemTrungBinh, DiemTongKet, XepLoai) VALUES
 (N'KQ003', N'HS006', N'LH001', 9.20, 9.40, N'Giỏi'),
 (N'KQ004', N'HS007', N'LH001', 6.80, 7.00, N'Khá'),
 (N'KQ005', N'HS009', N'LH004', 8.10, 8.25, N'Giỏi');

INSERT INTO YeuCauHoTro (ID_YC, ID_HS, ID_LH, LoaiYeuCau, TieuDe, NoiDung, TrangThai, ThoiDiemTao) VALUES
 (N'YC002', N'HS006', N'LH001', N'Kỹ thuật', N'Không tải được tài liệu', N'Em bấm tải PDF nhưng báo lỗi', N'Đã xử lý', GETDATE()),
 (N'YC003', N'HS009', N'LH004', N'Học phí',  N'Ưu đãi học phí', N'Hỏi về ưu đãi đóng 3 tháng', N'Mới', GETDATE());

INSERT INTO LienHeTuVan (ID_TV, HoTen, SDT, Email, HinhThucTuVan, TieuDe, NoiDung, TrangThai, ThoiDiemTao) VALUES
 (N'TV001', N'Nguyễn Minh Tâm', N'0912345678', N'tam@example.com', N'Gọi điện', N'Tư vấn lớp Toán 9', N'Muốn hỏi lịch học tối 2-4-6', N'Chờ liên hệ', GETDATE()),
 (N'TV002', N'Lê Thị Hồng',     N'0987654321', N'hong@example.com', N'Trực tiếp', N'Đăng ký học thử', N'Đăng ký cho bé lớp 10', N'Đã tư vấn', GETDATE());

INSERT INTO TinTuyenDung (ID_TD, TieuDe, ViTri, CapBac, HinhThucLamViec, KinhNghiem, MucLuongTu, MucLuongDen, SoLuongTuyen, MoTa, YeuCau, TrangThai, HanNop) VALUES
 (N'TD001', N'Tuyển Giáo viên Toán THCS', N'Giáo viên Toán', N'Junior/Mid', N'Full-time', 1, N'12000000', N'20000000', 2, N'Giảng dạy Toán cấp 2', N'Tốt nghiệp ĐH Sư phạm Toán', N'Đang tuyển', '2027-01-31');

INSERT INTO UngVien (ID_UV, HoTen, Email, SDT, TrangThaiHoSo, GhiChu) VALUES
 (N'UV001', N'Trần Văn Nam', N'nam.uv@example.com', N'0901122334', N'Mới nộp', N'Ứng tuyển GV Toán THCS');
