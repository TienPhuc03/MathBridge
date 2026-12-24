package com.mathbridge.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "KetQuaHocTap")
public class KetQuaHocTap {

    @Id
    @Column(name = "ID_KQ", length = 10, nullable = false)
    private String idKq;

    @Column(name = "ID_HS", length = 10, nullable = false)
    private String idHs;

    @Column(name = "ID_LH", length = 10)
    private String idLh;

    // Ba cột điểm giáo viên nhập; null là chưa nhập (lấy theo bài nộp)
    @Column(name = "Diem15Phut", precision = 5, scale = 2)
    private BigDecimal diem15Phut;

    @Column(name = "Diem45Phut", precision = 5, scale = 2)
    private BigDecimal diem45Phut;

    @Column(name = "DiemThiHK", precision = 5, scale = 2)
    private BigDecimal diemThiHK;

    // Điểm là số thập phân (ví dụ 8.25), nên scale phải là 2. scale = 0 sẽ làm tròn điểm thành số nguyên.
    @Column(name = "DiemTrungBinh", precision = 5, scale = 2, nullable = false)
    private BigDecimal diemTrungBinh;

    @Column(name = "DiemTongKet", precision = 5, scale = 2)
    private BigDecimal diemTongKet;

    @Column(name = "XepLoai", length = 10, nullable = false)
    private String xepLoai;

    @ManyToOne
    @JoinColumn(name = "ID_HS", insertable = false, updatable = false)
    private HocSinh hocSinh;

    @ManyToOne
    @JoinColumn(name = "ID_LH", insertable = false, updatable = false)
    private LopHoc lopHoc;
}
