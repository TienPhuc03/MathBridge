-- Backend chạy file này mỗi lần khởi động (spring.sql.init) để đưa database đã tạo từ schema.sql
-- lên cấu trúc mới nhất. Chỉ thêm cột trống, không sửa dữ liệu: việc đó nằm ở database/update-data.sql.
-- Mọi câu lệnh phải chạy lại nhiều lần mà không sai, và kết thúc bằng dấu chấm phẩy.

-- Giờ bắt đầu và giờ nộp, để server kiểm tra được thời gian làm bài
IF COL_LENGTH('BaiNop', 'ThoiGianBatDau') IS NULL
    ALTER TABLE BaiNop ADD ThoiGianBatDau datetime2(6), ThoiGianNop datetime2(6);

-- Kết quả học tập tính theo từng lớp, có đủ 3 cột điểm giáo viên nhập
IF COL_LENGTH('KetQuaHocTap', 'ID_LH') IS NULL
    ALTER TABLE KetQuaHocTap ADD
        ID_LH nvarchar(10) CONSTRAINT FK_KetQuaHocTap_LopHoc REFERENCES LopHoc,
        Diem15Phut numeric(5,2), Diem45Phut numeric(5,2), DiemThiHK numeric(5,2);
