package com.mathbridge.service;

import com.mathbridge.dto.DiemSoDTO;
import com.mathbridge.repository.BaiNopRepository;
import com.mathbridge.repository.DangKyLHRepository;
import com.mathbridge.repository.KetQuaHocTapRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

// Kết quả mong đợi lấy theo quy tắc đã chốt ở MB-28, không theo code đang chạy.
@ExtendWith(MockitoExtension.class)
class DiemSoServiceImplTest {

    @Mock
    private DangKyLHRepository dangKyLHRepository;
    @Mock
    private BaiNopRepository baiNopRepository;
    @Mock
    private KetQuaHocTapRepository ketQuaHocTapRepository;
    @InjectMocks
    private DiemSoServiceImpl service;

    @ParameterizedTest(name = "ba điểm {0} -> {1}")
    @CsvSource({"4.99,Yếu", "5.00,TB", "6.49,TB", "6.50,Khá", "7.99,Khá", "8.00,Giỏi"})
    void xepLoaiTaiCacBien(String diem, String xepLoai) {
        DiemSoDTO dto = nhapDiem(diem, diem, diem);

        assertThat(dto.getDiemTongKet()).isEqualByComparingTo(diem);
        assertThat(dto.getXepLoai()).isEqualTo(xepLoai);
    }

    @ParameterizedTest(name = "{0}, {1}, {2} -> {3}")
    @CsvSource({
            "10,10,5,7.50",
            "7.25,6.25,6,6.33", // 6.325 làm tròn lên
            "7.01,7,7,7.00"     // 7.002 làm tròn xuống
    })
    void diemTongKetTheoTrongSoLamTronHaiSo(String d15, String d45, String thi, BigDecimal tongKet) {
        assertThat(nhapDiem(d15, d45, thi).getDiemTongKet()).isEqualTo(tongKet);
    }

    @ParameterizedTest(name = "15p={0}, 45p={1}, thi={2}")
    @CsvSource({",8,8", "8,,8", "8,8,"})
    void thieuMotDiemThiChuaXepLoai(String d15, String d45, String thi) {
        assertThat(nhapDiem(d15, d45, thi).getXepLoai()).isEqualTo("N");
    }

    @Test
    @Disabled("MB-79: xếp loại theo trung bình cộng thay vì trọng số 20/30/50")
    void xepLoaiTheoDiemTongKet() {
        assertThat(nhapDiem("10", "10", "5").getXepLoai()).isEqualTo("Khá");
    }

    @Test
    @Disabled("MB-80: đủ 3 điểm và bằng 0 bị xếp loại N thay vì Yếu")
    void baDiemKhongXepLoaiYeu() {
        assertThat(nhapDiem("0", "0", "0").getXepLoai()).isEqualTo("Yếu");
    }

    @Test
    @Disabled("MB-81: để trống một ô điểm thì không lưu được")
    void deTrongMotOThiChuaXepLoai() {
        service.updateDiemSo("HS001", "LH001", "15P", new BigDecimal("8"));

        assertThat(service.updateDiemSo("HS001", "LH001", "45P", null).getXepLoai()).isEqualTo("N");
    }

    // Nhập lần lượt từng điểm như màn hình của giáo viên; null là chưa nhập.
    private DiemSoDTO nhapDiem(String d15, String d45, String thi) {
        DiemSoDTO dto = null;
        if (d15 != null) dto = service.updateDiemSo("HS001", "LH001", "15P", new BigDecimal(d15));
        if (d45 != null) dto = service.updateDiemSo("HS001", "LH001", "45P", new BigDecimal(d45));
        if (thi != null) dto = service.updateDiemSo("HS001", "LH001", "HK", new BigDecimal(thi));
        return dto;
    }
}