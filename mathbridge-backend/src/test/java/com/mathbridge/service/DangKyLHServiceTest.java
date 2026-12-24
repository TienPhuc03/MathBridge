package com.mathbridge.service;

import com.mathbridge.dto.DangKyLHRequest;
import com.mathbridge.entity.HocSinh;
import com.mathbridge.entity.LopHoc;
import com.mathbridge.entity.Role;
import com.mathbridge.entity.TaiKhoan;
import com.mathbridge.repository.DangKyLHRepository;
import com.mathbridge.repository.HocSinhRepository;
import com.mathbridge.repository.LopHocRepository;
import com.mathbridge.repository.RoleRepository;
import com.mathbridge.repository.TaiKhoanRepository;
import com.mathbridge.repository.TaiKhoanVaiTroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DangKyLHServiceTest {

    @Mock
    private HocSinhRepository hocSinhRepository;
    @Mock
    private TaiKhoanRepository taiKhoanRepository;
    @Mock
    private DangKyLHRepository dangKyLHRepository;
    @Mock
    private TaiKhoanVaiTroRepository taiKhoanVaiTroRepository;
    @Mock
    private RoleRepository roleRepository;
    @Spy
    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);
    @Mock
    private LopHocRepository lopHocRepository;
    @InjectMocks
    private DangKyLHService service;

    @Test
    void soDienThoaiDaCoTaiKhoanThiPhaiDangNhap() {
        when(hocSinhRepository.findBySdt("0900000001")).thenReturn(Optional.of(new HocSinh()));
        DangKyLHRequest req = new DangKyLHRequest();
        req.setHoTen("Nguyen Van A");
        req.setSoDienThoai("0900000001");
        req.setCourseId("LH001");

        assertThatThrownBy(() -> service.createPendingEnrollment(req)).hasMessageContaining("đăng nhập");
        verifyNoInteractions(taiKhoanRepository, dangKyLHRepository);
    }

    @Test
    void taiKhoanMoiLuuMatKhauDaMaHoa() {
        when(roleRepository.findById("R001")).thenReturn(Optional.of(new Role()));
        when(taiKhoanRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(hocSinhRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        DangKyLHRequest req = new DangKyLHRequest();
        req.setHoTen("Nguyen Van A");
        req.setSoDienThoai("0900000001");

        String shown = service.createPendingEnrollment(req).getPassword();

        ArgumentCaptor<TaiKhoan> saved = ArgumentCaptor.forClass(TaiKhoan.class);
        verify(taiKhoanRepository, atLeastOnce()).save(saved.capture());
        assertThat(passwordEncoder.matches(shown, saved.getValue().getPassWord())).isTrue();
    }

    @Test
    void dangKyKhongDuaHocSinhVaoLopTruocKhiThanhToan() {
        when(roleRepository.findById("R001")).thenReturn(Optional.of(new Role()));
        when(taiKhoanRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(hocSinhRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(lopHocRepository.findById("LH001")).thenReturn(Optional.of(lop("Đang tuyển sinh")));
        DangKyLHRequest req = new DangKyLHRequest();
        req.setHoTen("Nguyen Thi Ngoc Anh");
        req.setSoDienThoai("0900000001");
        req.setCourseId("LH001");

        service.createPendingEnrollment(req);

        verify(dangKyLHRepository, never()).save(any());
        ArgumentCaptor<HocSinh> hs = ArgumentCaptor.forClass(HocSinh.class);
        verify(hocSinhRepository).save(hs.capture());
        assertThat(hs.getValue().getTenDem()).isEqualTo("Thi Ngoc");
        assertThat(hs.getValue().getDiaChi()).isNotNull();
    }

    @ParameterizedTest
    @CsvSource({"Đang mở,true", "Đang tuyển sinh,true", "Tạm dừng,false", "Đã kết thúc,false", ",false"})
    void chiLopDangNhanHocSinhMoiDangKyDuoc(String trangThai, boolean nhan) {
        if (nhan) {
            DangKyLHService.requireOpen(lop(trangThai));
        } else {
            assertThatThrownBy(() -> DangKyLHService.requireOpen(lop(trangThai)))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Test
    void thuTienChoLopDaDungChiNhanHocSinhDangHocTrongLop() {
        when(dangKyLHRepository.existsById(any())).thenReturn(false, true);
        when(lopHocRepository.findById("LH004")).thenReturn(Optional.of(lop("Tạm dừng")));
        assertThatThrownBy(() -> service.enrollAfterCounterPayment("HS_MOI", "LH004"))
                .isInstanceOf(IllegalArgumentException.class);

        service.enrollAfterCounterPayment("HS_CU", "LH004");

        verify(dangKyLHRepository, never()).save(any());
    }

    private static LopHoc lop(String trangThai) {
        LopHoc lop = new LopHoc();
        lop.setTrangThai(trangThai);
        return lop;
    }
}
