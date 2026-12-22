package com.mathbridge.service;

import com.mathbridge.entity.TaiKhoan;
import com.mathbridge.repository.HocSinhRepository;
import com.mathbridge.repository.NhanVienRepository;
import com.mathbridge.repository.TaiKhoanRepository;
import com.mathbridge.repository.TaiKhoanVaiTroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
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
    @InjectMocks
    private AuthService authService;

    @Test
    void taiKhoanBiKhoaKhongDangNhapDuoc() {
        TaiKhoan tk = new TaiKhoan();
        tk.setPassWord("dung");
        tk.setTrangThai("LOCK");
        when(taiKhoanRepository.findByEmail("a@test.local")).thenReturn(Optional.of(tk));

        assertThat(authService.authenticate("a@test.local", "dung")).isNull();
    }
}
