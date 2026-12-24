package com.mathbridge.service;

import com.mathbridge.dto.DiemSoDTO;
import com.mathbridge.entity.KetQuaHocTap;
import com.mathbridge.repository.BaiNopRepository;
import com.mathbridge.repository.DangKyLHRepository;
import com.mathbridge.repository.KetQuaHocTapRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DiemSoServiceTest {

    private final Map<String, KetQuaHocTap> bang = new HashMap<>();
    private DiemSoServiceImpl service;

    @BeforeEach
    void setUp() {
        KetQuaHocTapRepository repo = mock(KetQuaHocTapRepository.class);
        when(repo.findFirstByIdHsAndIdLh(any(), any()))
                .thenAnswer(i -> Optional.ofNullable(bang.get(i.getArgument(0) + "/" + i.getArgument(1))));
        when(repo.save(any())).thenAnswer(i -> {
            KetQuaHocTap kq = i.getArgument(0);
            bang.put(kq.getIdHs() + "/" + kq.getIdLh(), kq);
            return kq;
        });
        service = new DiemSoServiceImpl(mock(DangKyLHRepository.class), mock(BaiNopRepository.class), repo);
    }

    @ParameterizedTest
    @CsvSource({"10,8,6,7.40,Khá", "8,8,8,8.00,Giỏi", "5,5,5,5.00,TB", "0,0,0,0.00,Yếu", "10,10,0,5.00,TB"})
    void xepLoaiTheoDiemTongKet(BigDecimal d15, BigDecimal d45, BigDecimal thi, BigDecimal tongKet, String xepLoai) {
        nhap("LH001", "15P", d15);
        nhap("LH001", "45P", d45);
        DiemSoDTO dto = nhap("LH001", "HK", thi);

        assertThat(dto.getDiemTongKet()).isEqualByComparingTo(tongKet);
        assertThat(dto.getXepLoai()).isEqualTo(xepLoai);
    }

    @Test
    void xoaMotOThiQuayVeChuaXepLoai() {
        for (String loai : new String[]{"15P", "45P", "HK"}) {
            nhap("LH001", loai, BigDecimal.TEN);
        }
        DiemSoDTO dto = nhap("LH001", "45P", null);

        assertThat(dto.getDiem45Phut()).isNull();
        assertThat(dto.getDiemTongKet()).isNull();
        assertThat(dto.getXepLoai()).isEqualTo("N");
    }

    @Test
    void diemHaiLopKhongLanSangNhau() {
        nhap("LH001", "15P", BigDecimal.TEN);

        assertThat(nhap("LH002", "45P", BigDecimal.ONE).getDiem15Phut()).isNull();
        assertThat(bang.get("HS001/LH001").getDiem15Phut()).isEqualByComparingTo("10");
    }

    @ParameterizedTest
    @CsvSource({"-0.1", "10.1", "100"})
    void diemNgoaiThangBiTuChoi(BigDecimal diem) {
        assertThatThrownBy(() -> nhap("LH001", "15P", diem)).isInstanceOf(IllegalArgumentException.class);
        assertThat(bang).isEmpty();
    }

    private DiemSoDTO nhap(String lop, String loai, BigDecimal diem) {
        return service.updateDiemSo("HS001", lop, loai, diem);
    }
}
