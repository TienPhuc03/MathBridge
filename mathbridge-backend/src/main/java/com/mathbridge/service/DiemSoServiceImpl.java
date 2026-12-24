package com.mathbridge.service;

import com.mathbridge.dto.DiemSoDTO;
import com.mathbridge.entity.BaiNop;
import com.mathbridge.entity.HocSinh;
import com.mathbridge.entity.KetQuaHocTap;
import com.mathbridge.repository.BaiNopRepository;
import com.mathbridge.repository.DangKyLHRepository;
import com.mathbridge.repository.KetQuaHocTapRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class DiemSoServiceImpl implements DiemSoService {

    // WAITING_REVIEW cũng có điểm (phần trắc nghiệm) nhưng chưa phải điểm cuối cùng
    private static final Set<String> DA_CO_DIEM = Set.of("DA_CHAM", "GRADED_AUTO", "AUTO_SUBMITTED");

    private final DangKyLHRepository dangKyLHRepository;
    private final BaiNopRepository baiNopRepository;
    private final KetQuaHocTapRepository ketQuaHocTapRepository;

    public DiemSoServiceImpl(DangKyLHRepository dangKyLHRepository,
                            BaiNopRepository baiNopRepository,
                            KetQuaHocTapRepository ketQuaHocTapRepository) {
        this.dangKyLHRepository = dangKyLHRepository;
        this.baiNopRepository = baiNopRepository;
        this.ketQuaHocTapRepository = ketQuaHocTapRepository;
    }

    /** Ba cột điểm của một học sinh trong một lớp; null là chưa có điểm. */
    private record BangDiem(BigDecimal diem15Phut, BigDecimal diem45Phut, BigDecimal diemThiHK) {

        boolean du() {
            return diem15Phut != null && diem45Phut != null && diemThiHK != null;
        }

        BigDecimal trungBinh() {
            return !du() ? null : diem15Phut.add(diem45Phut).add(diemThiHK)
                    .divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);
        }

        /** 20% điểm 15 phút + 30% điểm 45 phút + 50% điểm thi */
        BigDecimal tongKet() {
            return !du() ? null : diem15Phut.multiply(new BigDecimal("0.2"))
                    .add(diem45Phut.multiply(new BigDecimal("0.3")))
                    .add(diemThiHK.multiply(new BigDecimal("0.5")))
                    .setScale(2, RoundingMode.HALF_UP);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<DiemSoDTO> getDiemSoByLopHoc(String idLh) {
        return dangKyLHRepository.findByLopHocId(idLh).stream()
                .map(dk -> {
                    HocSinh hs = dk.getHocSinh();
                    List<BaiNop> baiNops = baiNopRepository.findByIdHsAndBaiTap_BuoiHocChiTiet_IdLh(hs.getIdHs(), idLh);
                    KetQuaHocTap ketQua = ketQuaHocTapRepository.findFirstByIdHsAndIdLh(hs.getIdHs(), idLh).orElse(null);

                    DiemSoDTO dto = toDto(hs.getIdHs(), ketQua, bangDiem(ketQua, baiNops));
                    dto.setHoTen(Stream.of(hs.getHo(), hs.getTenDem(), hs.getTen())
                            .filter(s -> s != null && !s.isBlank())
                            .collect(Collectors.joining(" ")));
                    dto.setEmail(hs.getEmail());
                    dto.setSoBaiTap(baiNops.size());
                    dto.setSoBaiDaNop((int) baiNops.stream()
                            .filter(bn -> "DA_NOP".equals(bn.getTrangThai()) || "DA_CHAM".equals(bn.getTrangThai()))
                            .count());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DiemSoDTO updateDiemSo(String idHs, String idLh, String loaiDiem, BigDecimal diemSo) {
        kiemTraDiem(diemSo);
        List<BaiNop> baiNops = baiNopRepository.findByIdHsAndBaiTap_BuoiHocChiTiet_IdLh(idHs, idLh);
        BangDiem tuBaiNop = bangDiem(null, baiNops);
        KetQuaHocTap ketQua = timHoacTao(idHs, idLh);

        String loai = loaiDiem.toUpperCase();
        if (loai.contains("15")) {
            ketQua.setDiem15Phut(boNeuTrung(diemSo, tuBaiNop.diem15Phut()));
        } else if (loai.contains("45")) {
            ketQua.setDiem45Phut(boNeuTrung(diemSo, tuBaiNop.diem45Phut()));
        } else if (loai.contains("HK") || loai.contains("THI")) {
            ketQua.setDiemThiHK(boNeuTrung(diemSo, tuBaiNop.diemThiHK()));
        } else {
            throw new IllegalArgumentException("Loại điểm không hợp lệ: " + loaiDiem);
        }

        BangDiem diem = bangDiem(ketQua, baiNops);
        ghiKetQua(ketQua, diem);
        return toDto(idHs, ketQua, diem);
    }

    @Override
    @Transactional
    public void capNhatKetQua(String idHs, String idLh) {
        KetQuaHocTap ketQua = timHoacTao(idHs, idLh);
        BangDiem diem = bangDiem(ketQua, baiNopRepository.findByIdHsAndBaiTap_BuoiHocChiTiet_IdLh(idHs, idLh));
        if (diem.du()) {
            ghiKetQua(ketQua, diem);
        }
    }

    @Override
    public void exportBaoCaoDiemSo(String idLh) {
        // Implementation for exporting grade report
    }

    public static void kiemTraDiem(BigDecimal diemSo) {
        if (diemSo != null && (diemSo.signum() < 0 || diemSo.compareTo(BigDecimal.TEN) > 0)) {
            throw new IllegalArgumentException("Điểm số phải từ 0 đến 10");
        }
    }

    /** Xếp loại theo điểm tổng kết; "N" là chưa đủ điểm. */
    public static String xepLoai(BigDecimal tongKet) {
        if (tongKet == null) {
            return "N";
        }
        double diem = tongKet.doubleValue();
        return diem >= 8.0 ? "Giỏi" : diem >= 6.5 ? "Khá" : diem >= 5.0 ? "TB" : "Yếu";
    }

    private KetQuaHocTap timHoacTao(String idHs, String idLh) {
        return ketQuaHocTapRepository.findFirstByIdHsAndIdLh(idHs, idLh).orElseGet(() -> {
            KetQuaHocTap moi = new KetQuaHocTap();
            moi.setIdKq("KQ" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            moi.setIdHs(idHs);
            moi.setIdLh(idLh);
            return moi;
        });
    }

    private void ghiKetQua(KetQuaHocTap ketQua, BangDiem diem) {
        ketQua.setDiemTrungBinh(diem.du() ? diem.trungBinh() : BigDecimal.ZERO); // cột này không cho phép null
        ketQua.setDiemTongKet(diem.tongKet());
        ketQua.setXepLoai(xepLoai(diem.tongKet()));
        ketQuaHocTapRepository.save(ketQua);
    }

    /** Màn hình gửi lại cả điểm lấy từ bài nộp. Không lưu các điểm đó, để chấm lại bài thì điểm vẫn tự cập nhật. */
    private static BigDecimal boNeuTrung(BigDecimal diemNhap, BigDecimal diemTuBaiNop) {
        return diemNhap != null && diemTuBaiNop != null && diemNhap.compareTo(diemTuBaiNop) == 0 ? null : diemNhap;
    }

    /** Ưu tiên điểm giáo viên nhập, chưa nhập thì lấy trung bình các bài nộp cùng loại. */
    private static BangDiem bangDiem(KetQuaHocTap ketQua, List<BaiNop> baiNops) {
        BigDecimal nhap15 = ketQua != null ? ketQua.getDiem15Phut() : null;
        BigDecimal nhap45 = ketQua != null ? ketQua.getDiem45Phut() : null;
        BigDecimal nhapThi = ketQua != null ? ketQua.getDiemThiHK() : null;
        return new BangDiem(
                nhap15 != null ? nhap15 : tinhDiemTheoLoai(baiNops, "KIEM_TRA_15P"),
                nhap45 != null ? nhap45 : tinhDiemTheoLoai(baiNops, "KIEM_TRA_45P"),
                nhapThi != null ? nhapThi : tinhDiemTheoLoai(baiNops, "THI_HK"));
    }

    private static BigDecimal tinhDiemTheoLoai(List<BaiNop> baiNops, String loaiBt) {
        List<BigDecimal> diems = baiNops.stream()
                .filter(bn -> loaiBt.equals(bn.getBaiTap().getLoaiBt())
                        && bn.getDiemSo() != null
                        && bn.getTrangThai() != null && DA_CO_DIEM.contains(bn.getTrangThai()))
                .map(BaiNop::getDiemSo)
                .toList();
        return diems.isEmpty() ? null : diems.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(diems.size()), 2, RoundingMode.HALF_UP);
    }

    private static DiemSoDTO toDto(String idHs, KetQuaHocTap ketQua, BangDiem diem) {
        DiemSoDTO dto = new DiemSoDTO();
        dto.setIdHs(idHs);
        dto.setDiem15Phut(diem.diem15Phut());
        dto.setDiem45Phut(diem.diem45Phut());
        dto.setDiemThiHK(diem.diemThiHK());
        // Kết quả lưu từ trước chỉ có điểm tổng kết, không có từng cột điểm
        boolean ketQuaCu = !diem.du() && ketQua != null && ketQua.getDiemTongKet() != null;
        dto.setDiemTrungBinh(ketQuaCu ? ketQua.getDiemTrungBinh() : diem.trungBinh());
        dto.setDiemTongKet(ketQuaCu ? ketQua.getDiemTongKet() : diem.tongKet());
        dto.setXepLoai(xepLoai(dto.getDiemTongKet()));
        return dto;
    }
}
