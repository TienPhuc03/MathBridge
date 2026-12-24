package com.mathbridge.service;

import com.mathbridge.entity.TaiKhoan;
import com.mathbridge.repository.HocSinhRepository;
import com.mathbridge.repository.NhanVienRepository;
import com.mathbridge.repository.TaiKhoanRepository;
import com.mathbridge.repository.TaiKhoanVaiTroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private TaiKhoanRepository taiKhoanRepository;
    @Mock
    private TaiKhoanVaiTroRepository taiKhoanVaiTroRepository;
    @Mock
    private HocSinhRepository hocSinhRepository;
    @Mock
    private NhanVienRepository nhanVienRepository;
    @Spy
    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);
    @InjectMocks
    private AuthService authService;

    @ParameterizedTest
    @ValueSource(strings = {"LOCK", "LOCKED", "locked", "INACTIVE"})
    void taiKhoanBiKhoaKhongDangNhapDuoc(String trangThai) {
        TaiKhoan tk = new TaiKhoan();
        tk.setPassWord("dung");
        tk.setTrangThai(trangThai);
        when(taiKhoanRepository.findByEmail("a@test.local")).thenReturn(Optional.of(tk));

        assertThat(authService.authenticate("a@test.local", "dung")).isNull();
    }

    @Test
    void matKhauCuDuocMaHoaKhiDangNhapRoiVanDangNhapDuoc() {
        TaiKhoan tk = new TaiKhoan();
        tk.setPassWord("dung");
        when(taiKhoanRepository.findByEmail("a@test.local")).thenReturn(Optional.of(tk));

        assertThat(authService.authenticate("a@test.local", "sai")).isNull();
        assertThat(tk.getPassWord()).isEqualTo("dung");

        assertThat(authService.authenticate("a@test.local", "dung")).isNotNull();
        String hash = tk.getPassWord();
        assertThat(hash).startsWith("$2");
        verify(taiKhoanRepository).save(tk);

        assertThat(authService.authenticate("a@test.local", "dung")).isNotNull();
        assertThat(authService.authenticate("a@test.local", "sai")).isNull();
        assertThat(authService.authenticate("a@test.local", hash)).isNull();
        assertThat(authService.authenticate("a@test.local", null)).isNull();
    }
}
