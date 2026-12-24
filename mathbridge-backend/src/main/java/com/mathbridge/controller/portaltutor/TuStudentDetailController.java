package com.mathbridge.controller.portaltutor;

import com.mathbridge.dto.PortalStudentDTO.StudentDashboardDTO;
import com.mathbridge.security.AccessGuard;
import com.mathbridge.service.portaltutor.TuAssignedStudentService;
import com.mathbridge.service.portaltutor.TuStudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/portal/tutor")
public class TuStudentDetailController {

    private final TuAssignedStudentService assignedStudentService;
    private final TuStudentService tuStudentService;
    private final AccessGuard access;

    public TuStudentDetailController(TuAssignedStudentService assignedStudentService,
            TuStudentService tuStudentService, AccessGuard access) {
        this.assignedStudentService = assignedStudentService;
        this.tuStudentService = tuStudentService;
        this.access = access;
    }

    /**
     * Trả về dashboard chi tiết của học sinh cho cố vấn nếu cố vấn đang phụ trách
     * học sinh đó.
     * ID cố vấn luôn lấy từ token, không nhận từ client.
     */
    @GetMapping("/students/{idHs}/dashboard")
    public ResponseEntity<?> getStudentDashboardForTutor(@PathVariable String idHs,
            Authentication authentication) {
        String idNv = access.staffId(authentication);
        boolean allowed = assignedStudentService.isTutorAssignedToStudent(idNv, idHs);
        if (!allowed) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Tutor is not assigned to this student");
        }

        StudentDashboardDTO dashboard = tuStudentService.getStudentDashboardForTutor(idNv, idHs);
        return ResponseEntity.ok(dashboard);
    }
}
