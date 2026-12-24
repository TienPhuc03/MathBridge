package com.mathbridge.repository;

import com.mathbridge.entity.HoaDon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HoaDonRepository extends JpaRepository<HoaDon, String> {
    // Tìm hóa đơn theo học sinh
    List<HoaDon> findByHocSinh_IdHs(String idHs);
    
    // Tìm hóa đơn theo lớp học
    List<HoaDon> findByLopHoc_IdLh(String idLh);
    
    // Tìm hóa đơn theo học sinh và lớp học
    @org.springframework.data.jpa.repository.Query("SELECT h FROM HoaDon h WHERE h.hocSinh.idHs = :idHS AND h.lopHoc.idLh = :idLH")
    List<HoaDon> findByHocSinhIdAndLopHocId(@org.springframework.data.repository.query.Param("idHS") String idHS, @org.springframework.data.repository.query.Param("idLH") String idLH);
    
    // Tìm hóa đơn theo trạng thái
    List<HoaDon> findByTrangThai(String trangThai);
}
