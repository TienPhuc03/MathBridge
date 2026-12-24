package com.mathbridge.security;

import com.mathbridge.dto.BaiTapDTO;
import com.mathbridge.entity.DangKyLhId;
import com.mathbridge.entity.NhanVien;
import com.mathbridge.repository.BaiNopRepository;
import com.mathbridge.repository.BaiTapRepository;
import com.mathbridge.repository.BuoiHocChiTietRepository;
import com.mathbridge.repository.DangKyLHRepository;
import com.mathbridge.repository.LopHocRepository;
import com.mathbridge.repository.NhanVienRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/**
 * Kiểm tra dữ liệu có thuộc người đang đăng nhập không.
 * Dùng trong {@code @PreAuthorize("@access....")}; trả false thì API trả 403.
 */
@Component("access")
@RequiredArgsConstructor
public class AccessGuard {

    private final NhanVienRepository nhanVienRepository;
    private final LopHocRepository lopHocRepository;
    private final BuoiHocChiTietRepository buoiHocRepository;
    private final BaiTapRepository baiTapRepository;
    private final BaiNopRepository baiNopRepository;
    private final DangKyLHRepository dangKyLHRepository;

    /** ID_NV của người đang đăng nhập, null nếu không phải nhân viên. */
    public String staffId(Authentication auth) {
        String idTk = accountId(auth);
        return idTk == null ? null : nhanVienRepository.findByIdTk(idTk).map(NhanVien::getIdNv).orElse(null);
    }

    public boolean isAccount(Authentication auth, String idTk) {
        return idTk != null && idTk.equals(accountId(auth));
    }

    public boolean isStaff(Authentication auth, String idNv) {
        return idNv != null && idNv.equals(staffId(auth));
    }

    public boolean ownsClass(Authentication auth, String idLh) {
        return idLh != null && lopHocRepository.existsByIdLhAndIdNv(idLh, staffId(auth));
    }

    public boolean ownsSession(Authentication auth, String idBh) {
        return idBh != null && buoiHocRepository.existsByIdBhAndLopHoc_IdNv(idBh, staffId(auth));
    }

    public boolean ownsAssignment(Authentication auth, String idBt) {
        return idBt != null && baiTapRepository.existsByIdBtAndBuoiHocChiTiet_LopHoc_IdNv(idBt, staffId(auth));
    }

    public boolean ownsSubmission(Authentication auth, String idBn) {
        return idBn != null && baiNopRepository.existsByIdBnAndBaiTap_BuoiHocChiTiet_LopHoc_IdNv(idBn, staffId(auth));
    }

    /** Lớp/buổi học mà bài tập được giao vào; thứ tự ưu tiên giống BaiTapServiceImpl.resolveBuoiHocReference. */
    public boolean canAssignTo(Authentication auth, BaiTapDTO dto) {
        return dto.getIdBh() != null ? ownsSession(auth, dto.getIdBh()) : ownsClass(auth, dto.getIdLh());
    }

    public boolean studentInClass(String idHs, String idLh) {
        return dangKyLHRepository.existsById(new DangKyLhId(idHs, idLh));
    }

    private String accountId(Authentication auth) {
        return auth != null && auth.getPrincipal() instanceof Jwt jwt ? jwt.getClaimAsString("uid") : null;
    }
}
