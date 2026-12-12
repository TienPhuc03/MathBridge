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
}
