package com.mathbridge.security;

import com.mathbridge.controller.GiaoVienController;
import com.mathbridge.controller.SupportRequestController;
import com.mathbridge.controller.portaltutor.TuAssignedStudentController;
import com.mathbridge.entity.NhanVien;
import com.mathbridge.payment.controller.PaymentMomoController;
import com.mathbridge.payment.service.PaymentMomo;
import com.mathbridge.payment.service.PaymentMomoIpnService;
import com.mathbridge.repository.*;
import com.mathbridge.repository.StudentRepo.DangKyLHStudentRepository;
import com.mathbridge.repository.StudentRepo.YeuCauHoTroStudentRepository;
import com.mathbridge.service.*;
import com.mathbridge.service.portaltutor.TuAssignedStudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Ai được gọi API nào, và chỉ được đụng vào dữ liệu của chính mình. */
@WebMvcTest(controllers = {GiaoVienController.class, SupportRequestController.class,
        TuAssignedStudentController.class, PaymentMomoController.class},
        properties = "mathbridge.security.jwt-secret=test-only-secret-key-at-least-32-characters")
@Import({SecurityConfig.class, AccessGuard.class})
class ApiAccessTest {

    private static final String CLASS_STUDENTS = "/api/portal/teacher/lophoc/LH001/hocsinh";

    @Autowired
    private MockMvc mvc;

    @MockBean private NhanVienRepository nhanVienRepository;
    @MockBean private LopHocRepository lopHocRepository;
    @MockBean private BuoiHocChiTietRepository buoiHocRepository;
    @MockBean private BaiTapRepository baiTapRepository;
    @MockBean private BaiNopRepository baiNopRepository;
    @MockBean private DangKyLHRepository dangKyLHRepository;
    @MockBean private HocSinhRepository hocSinhRepository;
    @MockBean private YeuCauHoTroStudentRepository supportRepository;
    @MockBean private DangKyLHStudentRepository dangKyLHStudentRepository;
    @MockBean private HocSinhLopHocService hocSinhLopHocService;
    @MockBean private BaiTapService baiTapService;
    @MockBean private DiemSoService diemSoService;
    @MockBean private BuoiHocChiTietService buoiHocChiTietService;
    @MockBean private PortalTeacherService portalTeacherService;
    @MockBean private NhanVienService nhanVienService;
    @MockBean private LopHocService lopHocService;
    @MockBean private StudentContextService studentContextService;
    @MockBean private TuAssignedStudentService assignedStudentService;
    @MockBean private PaymentMomo paymentMomo;
    @MockBean private PaymentMomoIpnService ipnService;

    @BeforeEach
    void giaoVienNV001DayLopLH001() {
        staff("TK002", "NV001");
        staff("TK005", "NV003");
        when(lopHocRepository.existsByIdLhAndIdNv("LH001", "NV001")).thenReturn(true);
    }

    @Test
    void chiGiaoVienCuaLopXemDuocHocSinh() throws Exception {
        mvc.perform(get(CLASS_STUDENTS)).andExpect(status().isUnauthorized());
        mvc.perform(get(CLASS_STUDENTS).with(user("TK004", "R001"))).andExpect(status().isForbidden());
        mvc.perform(get(CLASS_STUDENTS).with(user("TK005", "R002"))).andExpect(status().isForbidden());
        mvc.perform(get(CLASS_STUDENTS).with(user("TK002", "R002"))).andExpect(status().isOk());
    }

    @Test
    void giaoVienKhongSuaDuocDiemHayHoSoCuaNguoiKhac() throws Exception {
        mvc.perform(put("/api/portal/teacher/lophoc/LH001/hocsinh/HS001/diemso?loaiDiem=diem15p&diemSo=10")
                .with(user("TK005", "R002"))).andExpect(status().isForbidden());
        mvc.perform(delete("/api/portal/teacher/baitap/BT001").with(user("TK005", "R002")))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/portal/teacher/account/TK002").with(user("TK005", "R002"))
                .contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isForbidden());
        verify(baiTapService, never()).deleteBaiTap(any());
    }

    @Test
    void giaoVienChiGiaoBaiVaoLopCuaMinh() throws Exception {
        String body = "{\"idLh\":\"LH001\",\"tieuDe\":\"x\"}";
        mvc.perform(post("/api/portal/teacher/baitap").with(user("TK005", "R002"))
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        mvc.perform(post("/api/portal/teacher/baitap").with(user("TK002", "R002"))
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated());
    }

    @Test
    void coVanLuonDungMaCuaChinhMinhDuGuiMaKhac() throws Exception {
        staff("TK003", "NV002");
        mvc.perform(get("/api/portal/tutor/assigned-students").with(user("TK004", "R001")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/portal/tutor/assigned-students?idNv=NV999").with(user("TK003", "R003")))
                .andExpect(status().isOk());
        verify(assignedStudentService).getActiveAssignedStudents("NV002");
    }

    @Test
    void hocSinhKhongXoaDuocYeuCauCuaBan() throws Exception {
        when(studentContextService.resolveStudentId(any())).thenReturn("HS001");
        when(supportRepository.findByIdYcAndIdHs("YC001", "HS001")).thenReturn(Optional.empty());

        mvc.perform(delete("/api/portal/support/YC001").with(user("TK004", "R001")))
                .andExpect(status().isNotFound());
        verify(supportRepository, never()).deleteById(any());
    }

    @Test
    void momoGoiIpnKhongCanTokenConHocSinhKhongTuXacNhanDuoc() throws Exception {
        mvc.perform(post("/api/portal/payment/momo/ipn").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk());
        verify(ipnService).handleIpn(any());
        mvc.perform(get("/api/portal/payment/momo/status?orderId=HD1")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/portal/payment/momo/manual-update?orderId=HD1").with(user("TK004", "R001")))
                .andExpect(status().isNotFound());
    }

    private void staff(String idTk, String idNv) {
        NhanVien nv = new NhanVien();
        nv.setIdNv(idNv);
        when(nhanVienRepository.findByIdTk(idTk)).thenReturn(Optional.of(nv));
    }

    private static RequestPostProcessor user(String idTk, String role) {
        return jwt().jwt(j -> j.claim("uid", idTk)).authorities(new SimpleGrantedAuthority(role));
    }
}
