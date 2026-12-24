package com.mathbridge.controller.portaltutor;

import com.mathbridge.dto.portaltutor.TuAssignedStudentResponseDTO;
import com.mathbridge.security.AccessGuard;
import com.mathbridge.service.portaltutor.TuAssignedStudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/portal/tutor/assigned-students")
@CrossOrigin(origins = "*")
public class TuAssignedStudentController {

    private final TuAssignedStudentService assignedStudentService;
    private final AccessGuard access;

    public TuAssignedStudentController(TuAssignedStudentService assignedStudentService,
            AccessGuard access) {
        this.assignedStudentService = assignedStudentService;
        this.access = access;
    }

    /**
     * Lay ID_NV cua co van dang dang nhap
     */
    @GetMapping("/tutor-id")
    public ResponseEntity<Map<String, String>> getTutorId(Authentication authentication) {
        String idNv = access.staffId(authentication);
        return idNv == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(Map.of("idNv", idNv));
    }

    /**
     * Lay danh sach hoc sinh dang duoc phan cong cho co van
     * ID co van luon lay tu token, khong nhan tu client
     */
    @GetMapping
    public ResponseEntity<List<TuAssignedStudentResponseDTO>> getAssignedStudents(
            Authentication authentication,
            @RequestParam(required = false, defaultValue = "active") String filter) {
        try {
            String idNv = access.staffId(authentication);
            if (idNv == null) {
                return ResponseEntity.ok(List.of());
            }

            List<TuAssignedStudentResponseDTO> students;
            if ("all".equalsIgnoreCase(filter)) {
                students = assignedStudentService.getAllAssignedStudents(idNv);
            } else if ("active".equalsIgnoreCase(filter)) {
                students = assignedStudentService.getActiveAssignedStudents(idNv);
            } else {
                students = assignedStudentService.getAssignedStudentsByStatus(idNv, filter);
            }

            return ResponseEntity.ok(students);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Lay so luong hoc sinh dang duoc phan cong
     */
    @GetMapping("/count")
    public ResponseEntity<Long> getAssignedStudentsCount(Authentication authentication) {
        try {
            String idNv = access.staffId(authentication);
            if (idNv == null) {
                return ResponseEntity.ok(0L);
            }

            Long count = assignedStudentService.countActiveAssignedStudents(idNv);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Lấy chi tiết một học sinh được phân công cho cố vấn
     * GET /api/portal/tutor/assigned-students/{idHs}
     */
    @GetMapping("/{idHs}")
    public ResponseEntity<?> getAssignedStudentDetail(
            @PathVariable String idHs,
            Authentication authentication) {
        try {
            TuAssignedStudentResponseDTO student =
                    assignedStudentService.getAssignedStudentDetail(access.staffId(authentication), idHs);
            return ResponseEntity.ok(student);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Lỗi hệ thống: " + e.getMessage());
        }
    }

    /**
     * Kết thúc phân công cho một học sinh bởi cố vấn
     * PUT /api/portal/tutor/assigned-students/{idHs}/finish
     */
    @PutMapping("/{idHs}/finish")
    public ResponseEntity<?> finishAssignedStudent(@PathVariable String idHs, Authentication authentication) {
        try {
            TuAssignedStudentResponseDTO updated =
                    assignedStudentService.finishAssignedStudent(access.staffId(authentication), idHs);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
