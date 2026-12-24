-- Sửa dữ liệu cũ cho khớp quy tắc mới. KHÔNG tự chạy: file này đổi điểm và xếp loại đã lưu,
-- nên hãy sao lưu rồi mới chạy tay một lần, sau khi backend đã khởi động (để có cột mới).
SET XACT_ABORT ON;
BEGIN TRANSACTION;

-- Kết quả cũ không ghi lớp: gán được khi học sinh chỉ học một lớp
UPDATE kq SET ID_LH = (SELECT MIN(dk.ID_LH) FROM DangKyLH dk WHERE dk.ID_HS = kq.ID_HS)
FROM KetQuaHocTap kq
WHERE kq.ID_LH IS NULL AND (SELECT COUNT(*) FROM DangKyLH dk WHERE dk.ID_HS = kq.ID_HS) = 1;

-- Xếp loại cũ tính theo trung bình cộng, nay tính theo điểm tổng kết (hệ số 20/30/50)
UPDATE KetQuaHocTap
SET XepLoai = CASE WHEN DiemTongKet >= 8 THEN N'Giỏi' WHEN DiemTongKet >= 6.5 THEN N'Khá'
                   WHEN DiemTongKet >= 5 THEN N'TB' ELSE N'Yếu' END
WHERE DiemTongKet > 0;

-- Trang admin từng ghi trạng thái khác với phần tính điểm
UPDATE BaiNop SET TrangThai = 'DA_CHAM' WHERE TrangThai = N'Đã chấm';

COMMIT;
