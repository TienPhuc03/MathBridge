package com.mathbridge.controller;

import com.mathbridge.dto.GiaoVienCardDTO;
import com.mathbridge.service.NhanVienService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public/nhanvien")
@CrossOrigin(origins = "*")
public class NhanVienController {

    private final NhanVienService nhanVienService;

    public NhanVienController(NhanVienService nhanVienService) {
        this.nhanVienService = nhanVienService;
    }

    // GET /api/public/nhanvien/giaovien
    @GetMapping("/giaovien")
    public List<GiaoVienCardDTO> getDanhSachGiaoVien() {
        return nhanVienService.getDanhSachGiaoVien();
    }
}
