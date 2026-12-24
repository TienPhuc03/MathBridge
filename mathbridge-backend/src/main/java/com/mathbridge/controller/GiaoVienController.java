package com.mathbridge.controller;

import com.mathbridge.dto.*;
import com.mathbridge.dto.portalteacher.TeacherClassEvaluationDTO;
import com.mathbridge.dto.portalteacher.TeacherScheduleResponseDTO;
import com.mathbridge.dto.portalteacher.TeacherSessionDetailDTO;
import com.mathbridge.service.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/portal/teacher")
@CrossOrigin(origins = "*")
public class GiaoVienController {

    private final HocSinhLopHocService hocSinhLopHocService;
    private final BaiTapService baiTapService;
    private final DiemSoService diemSoService;
    private final BuoiHocChiTietService buoiHocChiTietService;
    private final PortalTeacherService portalTeacherService;
    private final NhanVienService nhanVienService;
    private final LopHocService lopHocService;

    public GiaoVienController(HocSinhLopHocService hocSinhLopHocService,
                              BaiTapService baiTapService,
                              DiemSoService diemSoService,
                              BuoiHocChiTietService buoiHocChiTietService,
                              PortalTeacherService portalTeacherService,
                              NhanVienService nhanVienService,
                              LopHocService lopHocService) {
        this.hocSinhLopHocService = hocSinhLopHocService;
        this.baiTapService = baiTapService;
        this.diemSoService = diemSoService;
        this.buoiHocChiTietService = buoiHocChiTietService;
        this.portalTeacherService = portalTeacherService;
        this.nhanVienService = nhanVienService;
        this.lopHocService = lopHocService;
    }

    // ===== HỒ SƠ & LỚP CỦA GIÁO VIÊN =====
    @GetMapping("/{idNv}/lophoc")
    @PreAuthorize("@access.isStaff(authentication, #idNv)")
    public List<LopHocDTO> getLopHocByGiaoVien(@PathVariable("idNv") String idNv) {
        return lopHocService.getLopHocByGiaoVien(idNv);
    }

    @GetMapping("/account/{idTk}")
    @PreAuthorize("@access.isAccount(authentication, #idTk)")
    public ResponseEntity<ApiResponse<NhanVienProfileDTO>> getProfileByAccount(@PathVariable String idTk) {
        return nhanVienService.getProfileByAccountId(idTk)
                .map(profile -> ResponseEntity.ok(
                        new ApiResponse<>(true, "Lấy thông tin giáo viên thành công", profile)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponse<>(false, "Không tìm thấy thông tin giáo viên", null)));
    }

    @PutMapping("/account/{idTk}")
    @PreAuthorize("@access.isAccount(authentication, #idTk)")
    public ResponseEntity<ApiResponse<NhanVienProfileDTO>> updateProfileByAccount(
            @PathVariable String idTk,
            @RequestBody NhanVienProfileUpdateDTO request) {
        try {
            NhanVienProfileDTO updated = nhanVienService.updateProfileByAccountId(idTk, request);
            return ResponseEntity.ok(new ApiResponse<>(true, "Cập nhật thông tin thành công", updated));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse<>(false, "Lỗi hệ thống khi cập nhật thông tin giáo viên", null));
        }
    }

    // ===== HỌC SINH =====
    @GetMapping("/lophoc/{idLh}/hocsinh")
    @PreAuthorize("@access.ownsClass(authentication, #idLh)")
    public ResponseEntity<List<HocSinhLopHocDTO>> getHocSinhByLopHoc(@PathVariable String idLh) {
        List<HocSinhLopHocDTO> hocSinhs = hocSinhLopHocService.getHocSinhByLopHoc(idLh);
        return ResponseEntity.ok(hocSinhs);
    }

    // ===== BÀI TẬP =====
    @GetMapping("/lophoc/{idLh}/baitap")
    @PreAuthorize("@access.ownsClass(authentication, #idLh)")
    public ResponseEntity<List<BaiTapDTO>> getBaiTapByLopHoc(@PathVariable String idLh) {
        List<BaiTapDTO> baiTaps = baiTapService.getBaiTapByLopHoc(idLh);
        return ResponseEntity.ok(baiTaps);
    }

    @GetMapping("/{idNv}/baitap")
    @PreAuthorize("@access.isStaff(authentication, #idNv)")
    public ResponseEntity<List<BaiTapDTO>> getBaiTapByGiaoVien(@PathVariable String idNv) {
        try {
            System.out.println("=== Controller: getBaiTapByGiaoVien called with idNv: " + idNv + " ===");
            List<BaiTapDTO> baiTaps = baiTapService.getBaiTapByGiaoVien(idNv);
            System.out.println("Controller: Returning " + (baiTaps != null ? baiTaps.size() : 0) + " assignments");
            return ResponseEntity.ok(baiTaps != null ? baiTaps : java.util.Collections.emptyList());
        } catch (Exception e) {
            System.err.println("ERROR in Controller getBaiTapByGiaoVien: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(java.util.Collections.emptyList());
        }
    }

    @PostMapping("/baitap")
    @PreAuthorize("@access.canAssignTo(authentication, #baiTapDTO)")
    public ResponseEntity<BaiTapDTO> createBaiTap(@RequestBody BaiTapDTO baiTapDTO) {
        BaiTapDTO created = baiTapService.createBaiTap(baiTapDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/baitap/{idBt}")
    @PreAuthorize("@access.ownsAssignment(authentication, #idBt) and @access.canAssignTo(authentication, #baiTapDTO)")
    public ResponseEntity<BaiTapDTO> updateBaiTap(@PathVariable String idBt,
                                                  @RequestBody BaiTapDTO baiTapDTO) {
        BaiTapDTO updated = baiTapService.updateBaiTap(idBt, baiTapDTO);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/baitap/{idBt}")
    @PreAuthorize("@access.ownsAssignment(authentication, #idBt)")
    public ResponseEntity<Void> deleteBaiTap(@PathVariable String idBt) {
        baiTapService.deleteBaiTap(idBt);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/baitap/{idBt}/bainop")
    @PreAuthorize("@access.ownsAssignment(authentication, #idBt)")
    public ResponseEntity<List<BaiNopDTO>> getBaiNopByBaiTap(@PathVariable String idBt) {
        List<BaiNopDTO> baiNops = baiTapService.getBaiNopByBaiTap(idBt);
        return ResponseEntity.ok(baiNops);
    }

    @PutMapping("/bainop/{idBn}/chamdiem")
    @PreAuthorize("@access.ownsSubmission(authentication, #idBn)")
    public ResponseEntity<BaiNopDTO> chamDiemBaiNop(@PathVariable String idBn,
                                                    @RequestParam(required = false) BigDecimal diemSo,
                                                    @RequestParam(required = false) String nhanXet) {
        BaiNopDTO updated = baiTapService.chamDiemBaiNop(idBn, diemSo, nhanXet);
        return ResponseEntity.ok(updated);
    }

    // ===== ĐIỂM SỐ =====
    @GetMapping("/lophoc/{idLh}/diemso")
    @PreAuthorize("@access.ownsClass(authentication, #idLh)")
    public ResponseEntity<List<DiemSoDTO>> getDiemSoByLopHoc(@PathVariable String idLh) {
        List<DiemSoDTO> diemSos = diemSoService.getDiemSoByLopHoc(idLh);
        return ResponseEntity.ok(diemSos);
    }

    @PutMapping("/lophoc/{idLh}/hocsinh/{idHs}/diemso")
    @PreAuthorize("@access.ownsClass(authentication, #idLh) and @access.studentInClass(#idHs, #idLh)")
    public ResponseEntity<DiemSoDTO> updateDiemSo(@PathVariable String idLh,
                                                  @PathVariable String idHs,
                                                  @RequestParam String loaiDiem,
                                                  @RequestParam(required = false) BigDecimal diemSo) {
        DiemSoDTO updated = diemSoService.updateDiemSo(idHs, idLh, loaiDiem, diemSo);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/lophoc/{idLh}/diemso/export")
    @PreAuthorize("@access.ownsClass(authentication, #idLh)")
    public ResponseEntity<String> exportBaoCaoDiemSo(@PathVariable String idLh) {
        diemSoService.exportBaoCaoDiemSo(idLh);
        return ResponseEntity.ok("Báo cáo đã được xuất");
    }

    // ===== LỊCH DẠY =====
    @GetMapping("/lophoc/{idLh}/buoihoc")
    @PreAuthorize("@access.ownsClass(authentication, #idLh)")
    public ResponseEntity<List<BuoiHocChiTietDTO>> getBuoiHocByLopHoc(@PathVariable String idLh) {
        List<BuoiHocChiTietDTO> buoiHocs = buoiHocChiTietService.getBuoiHocByLopHoc(idLh);
        return ResponseEntity.ok(buoiHocs);
    }

    @GetMapping("/{idNv}/buoihoc")
    @PreAuthorize("@access.isStaff(authentication, #idNv)")
    public ResponseEntity<List<BuoiHocChiTietDTO>> getBuoiHocByGiaoVien(@PathVariable String idNv) {
        List<BuoiHocChiTietDTO> buoiHocs = buoiHocChiTietService.getBuoiHocByGiaoVien(idNv);
        return ResponseEntity.ok(buoiHocs);
    }

    @GetMapping("/{idNv}/schedule")
    @PreAuthorize("@access.isStaff(authentication, #idNv)")
    public ResponseEntity<TeacherScheduleResponseDTO> getTeacherSchedule(
            @PathVariable String idNv,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false, defaultValue = "1") Integer days) {
        return ResponseEntity.ok(portalTeacherService.getTeacherSchedule(idNv, date, days != null ? days : 1));
    }

    @GetMapping("/buoihoc/{idBh}/details")
    @PreAuthorize("@access.ownsSession(authentication, #idBh)")
    public ResponseEntity<TeacherSessionDetailDTO> getSessionDetail(@PathVariable String idBh) {
        return ResponseEntity.ok(portalTeacherService.getSessionDetail(idBh));
    }

    @GetMapping("/lophoc/{idLh}/danhgia")
    @PreAuthorize("@access.ownsClass(authentication, #idLh)")
    public ResponseEntity<List<TeacherClassEvaluationDTO>> getClassEvaluations(@PathVariable String idLh) {
        return ResponseEntity.ok(portalTeacherService.getClassEvaluations(idLh));
    }

    @PostMapping("/buoihoc")
    @PreAuthorize("@access.ownsClass(authentication, #dto.idLh)")
    public ResponseEntity<BuoiHocChiTietDTO> createBuoiHoc(@RequestBody BuoiHocChiTietDTO dto) {
        BuoiHocChiTietDTO created = buoiHocChiTietService.createBuoiHoc(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/buoihoc/{idBh}")
    @PreAuthorize("@access.ownsSession(authentication, #idBh)")
    public ResponseEntity<BuoiHocChiTietDTO> updateBuoiHoc(@PathVariable String idBh,
                                                           @RequestBody BuoiHocChiTietDTO dto) {
        BuoiHocChiTietDTO updated = buoiHocChiTietService.updateBuoiHoc(idBh, dto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/buoihoc/{idBh}")
    @PreAuthorize("@access.ownsSession(authentication, #idBh)")
    public ResponseEntity<Void> deleteBuoiHoc(@PathVariable String idBh) {
        buoiHocChiTietService.deleteBuoiHoc(idBh);
        return ResponseEntity.noContent().build();
    }
}