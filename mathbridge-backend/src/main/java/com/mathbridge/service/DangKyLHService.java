package com.mathbridge.service;

import com.mathbridge.dto.DangKyLHRequest;
import com.mathbridge.dto.DangKyLHResponse;
import com.mathbridge.entity.HocSinh;
import com.mathbridge.entity.DangKyLH;
import com.mathbridge.entity.DangKyLhId;
import com.mathbridge.entity.LopHoc;
import com.mathbridge.entity.Role;
import com.mathbridge.entity.TaiKhoan;
import com.mathbridge.entity.TaiKhoan_VaiTro;
import com.mathbridge.entity.TaiKhoanVaiTroId;
import com.mathbridge.repository.HocSinhRepository;
import com.mathbridge.repository.DangKyLHRepository;
import com.mathbridge.repository.LopHocRepository;
import com.mathbridge.repository.TaiKhoanRepository;
import com.mathbridge.repository.TaiKhoanVaiTroRepository;
import com.mathbridge.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
* Service xử lý logic đăng ký khóa học
*/
@Service
public class DangKyLHService {

   @Autowired
   private HocSinhRepository hocSinhRepository;

   @Autowired
   private DangKyLHRepository dangKyLHRepository;

   @Autowired
   private LopHocRepository lopHocRepository;

   @Autowired
   private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private TaiKhoanVaiTroRepository taiKhoanVaiTroRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final String STUDENT_ROLE_ID = "R001";

    // Regex kiểm tra số điện thoại Việt Nam (theo các đầu số bạn cung cấp)
    // Chỉ chấp nhận 10 chữ số, bắt đầu bằng một trong các prefix hợp lệ
    private static final Pattern VN_PHONE_PATTERN = Pattern.compile(
            "^(032|033|034|035|036|037|038|039|"
                    + "056|058|059|"
                    + "070|076|077|078|079|"
                    + "081|082|083|084|085|"
                    + "086|088|089|"
                    + "090|091|093|094|"
                    + "096|097|098|"
                    + "087)[0-9]{7}$"
    );

   /**
    * Tạo email unique, tự động thêm số nếu trùng
    * Format: <tendem>.<ten>.hs@mathbridge.vn hoặc <tendem>.<ten>.hs1@mathbridge.vn nếu trùng
    */
   private String generateUniqueEmail(String fullName) {
       String base = toEmailBase(fullName);
       String email = base + "@mathbridge.vn";
       int suffix = 0;

       while (hocSinhRepository.findByEmail(email).isPresent()) {
           suffix++;
           email = base + suffix + "@mathbridge.vn";
       }
       return email;
   }

   /**
    * Bỏ dấu tiếng Việt
    */
   private String removeVietnameseAccent(String input) {
       if (input == null || input.isEmpty()) return "";
       String norm = java.text.Normalizer.normalize(input, java.text.Normalizer.Form.NFD);
       String noAccent = norm.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
       return noAccent.replace('đ', 'd').replace('Đ', 'D');
   }

   /**
    * Tạo email base từ họ tên đầy đủ: <tendem>.<ten>.hs
    */
   private String toEmailBase(String fullName) {
       if (fullName == null || fullName.trim().isEmpty()) {
           return "hocsinh.hs";
       }
       String noAccent = removeVietnameseAccent(fullName).toLowerCase().trim();
       noAccent = noAccent.replaceAll("\\s+", " ");
       String[] parts = noAccent.split(" ");
       if (parts.length == 1) {
           return parts[0] + ".hs";
       }
       String lastName = parts[parts.length - 1];
       String middle = parts[parts.length - 2];
       return middle + "." + lastName + ".hs";
   }

   /**
    * Tạo học sinh mới từ form đăng ký
    * Logic: Tạo TaiKhoan → Tạo HocSinh → Cập nhật TaiKhoan với ID_HS
    */
   private HocSinh createStudent(DangKyLHRequest req, String password) {
       String email = generateUniqueEmail(req.getHoTen());

       TaiKhoan taiKhoan = new TaiKhoan();
       String tkId = newId("TK", taiKhoanRepository::existsById);
       taiKhoan.setIdTk(tkId);
       taiKhoan.setEmail(email);
       taiKhoan.setPassWord(passwordEncoder.encode(password));
       taiKhoan.setTrangThai("pending");
       taiKhoan.setThoiDiemTao(LocalDateTime.now());
       taiKhoan = taiKhoanRepository.save(taiKhoan);
        ensureStudentRole(taiKhoan);

       HocSinh hs = new HocSinh();
       String newId = newId("HS", hocSinhRepository::existsById);
       hs.setIdHs(newId);
       // set khóa ngoại ID_TK đúng với cấu trúc bảng HocSinh (ID_TK NOT NULL)
       hs.setIdTk(taiKhoan.getIdTk());

       String[] nameParts = parseFullName(req.getHoTen());
       hs.setHo(nameParts[0]);
       hs.setTenDem(nameParts.length > 2 ? String.join(" ", Arrays.copyOfRange(nameParts, 1, nameParts.length - 1)) : "");
       hs.setTen(nameParts[nameParts.length - 1]);

       hs.setEmail(email);
       hs.setSdt(req.getSoDienThoai());
       hs.setGioiTinh(req.getGioiTinh() != null && req.getGioiTinh() == 1);
       hs.setDiaChi(req.getDiaChi() != null ? req.getDiaChi() : ""); // form không bắt buộc, cột không cho phép null
       hs.setNgaySinh(req.getNgaySinh());
       hs.setThoiGianTao(LocalDateTime.now());
       hs.setThoiGianCapNhat(LocalDateTime.now());
       hs.setTrangThaiHoatDong(true);

       hs = hocSinhRepository.save(hs);

       taiKhoan.setIdHs(newId);
       taiKhoanRepository.save(taiKhoan);

       return hs;
   }

    /**
     * Gán vai trò học sinh mặc định (R001) cho tài khoản nếu chưa có
     */
    private void ensureStudentRole(TaiKhoan taiKhoan) {
        if (taiKhoan == null || taiKhoan.getIdTk() == null) {
            return;
        }
        TaiKhoanVaiTroId mappingId = new TaiKhoanVaiTroId(taiKhoan.getIdTk(), STUDENT_ROLE_ID);
        if (taiKhoanVaiTroRepository.existsById(mappingId)) {
            return;
        }
        Role studentRole = roleRepository.findById(STUDENT_ROLE_ID)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy vai trò học sinh (R001) trong hệ thống"));
        TaiKhoan_VaiTro mapping = new TaiKhoan_VaiTro();
        mapping.setId(mappingId);
        mapping.setTaiKhoan(taiKhoan);
        mapping.setRole(studentRole);
        taiKhoanVaiTroRepository.save(mapping);
    }

   /**
    * Tạo mật khẩu ngẫu nhiên cho tài khoản mới (chỉ hiện một lần cho người vừa đăng ký)
    */
   private String generatePassword() {
       return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
   }

   private static String newId(String prefix, Predicate<String> exists) {
       String id;
       do {
           id = prefix + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
       } while (exists.test(id));
       return id;
   }

   /**
    * Parse tên đầy đủ thành mảng [Họ, Tên đệm..., Tên]
    */
   private String[] parseFullName(String fullName) {
       if (fullName == null || fullName.trim().isEmpty()) {
           return new String[]{"", "", ""};
       }
       String[] parts = fullName.trim().split("\\s+");
       return parts;
   }

   /**
    * Tạo đăng ký pending
    */
   @Transactional
   public DangKyLHResponse createPendingEnrollment(DangKyLHRequest req) {
       // Validate request chung
       if (req.getHoTen() == null || req.getHoTen().trim().isEmpty()) {
           throw new RuntimeException("Họ tên không được để trống");
       }
       if (req.getSoDienThoai() == null || req.getSoDienThoai().trim().isEmpty()) {
           throw new RuntimeException("Số điện thoại không được để trống");
       }

       // Chuẩn hóa và validate số điện thoại Việt Nam
       String rawPhone = req.getSoDienThoai();
       String digitsOnly = rawPhone.replaceAll("\\D", ""); // bỏ khoảng trắng, dấu +
       if (!VN_PHONE_PATTERN.matcher(digitsOnly).matches()) {
           throw new RuntimeException("Số điện thoại không hợp lệ. Vui lòng dùng số di động Việt Nam (10 số).");
       }
       // Ghi lại dạng chuẩn vào request để các bước sau dùng
       req.setSoDienThoai(digitsOnly);

       // API này không cần đăng nhập, nên không trả thông tin hay thao tác trên tài khoản đã có
       if (hocSinhRepository.findBySdt(digitsOnly).isPresent()) {
           throw new RuntimeException("Số điện thoại này đã có tài khoản. Vui lòng đăng nhập để đăng ký khóa học.");
       }

       if (req.getCourseId() != null && !req.getCourseId().isBlank()) {
           LopHoc lopHoc = lopHocRepository.findById(req.getCourseId())
               .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại với mã: " + req.getCourseId()));
           requireOpen(lopHoc);
       }

       // Chỉ tạo tài khoản. Học sinh vào lớp sau khi thanh toán (autoEnrollAfterPayment).
       String password = generatePassword();
       HocSinh student = createStudent(req, password);
       return new DangKyLHResponse(null, student.getIdHs(), student.getEmail(), password);
   }

   /** Chỉ lớp "Đang mở" và "Đang tuyển sinh" nhận học sinh mới. Dùng chung cho đăng ký, tiền mặt và MoMo. */
   public static void requireOpen(LopHoc lopHoc) {
       String trangThai = lopHoc.getTrangThai();
       if (!"Đang mở".equals(trangThai) && !"Đang tuyển sinh".equals(trangThai)) {
           throw new IllegalArgumentException("Lớp học này hiện không nhận đăng ký. Trạng thái: " + trangThai);
       }
   }

   /**
    * Ghi danh khi trung tâm xác nhận đã thu tiền. Học sinh đang ở trong lớp thì vẫn đóng tiền được
    * dù lớp đã ngừng nhận đăng ký.
    */
   @Transactional
   public void enrollAfterCounterPayment(String studentId, String classId) {
       if (dangKyLHRepository.existsById(new DangKyLhId(studentId, classId))) {
           return;
       }
       requireOpen(lopHocRepository.findById(classId)
               .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy lớp học với ID: " + classId)));
       autoEnrollAfterPayment(studentId, classId);
   }

   /**
    * Tự động đăng ký lớp học sau khi thanh toán thành công
    * @param studentId ID học sinh
    * @param classId ID lớp học
    * @return true nếu đăng ký thành công, false nếu đã đăng ký rồi
    */
   @Transactional
   public boolean autoEnrollAfterPayment(String studentId, String classId) {
       try {
           System.out.println("[DangKyLHService] Auto enrolling student " + studentId + " to class " + classId);
           
           // Kiểm tra học sinh và lớp học tồn tại
           HocSinh hocSinh = hocSinhRepository.findById(studentId)
                   .orElseThrow(() -> new RuntimeException("Không tìm thấy học sinh với ID: " + studentId));
           
           LopHoc lopHoc = lopHocRepository.findById(classId)
                   .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp học với ID: " + classId));
           
           // Kiểm tra xem đã đăng ký chưa
           DangKyLhId id = new DangKyLhId(studentId, classId);
           Optional<DangKyLH> existingEnrollment = dangKyLHRepository.findById(id);
           
           if (existingEnrollment.isPresent()) {
               System.out.println("[DangKyLHService] Student already enrolled in class");
               return false; // Đã đăng ký rồi
           }
           
           // Tạo đăng ký mới
           DangKyLH enrollment = new DangKyLH();
           enrollment.setId(id);
           enrollment.setHocSinh(hocSinh);
           enrollment.setLopHoc(lopHoc);
           
           dangKyLHRepository.save(enrollment);
           System.out.println("[DangKyLHService] Successfully enrolled student " + studentId + " to class " + classId);
           
           return true;
       } catch (Exception e) {
           System.err.println("[DangKyLHService] Error auto enrolling: " + e.getMessage());
           e.printStackTrace();
           throw new RuntimeException("Lỗi khi tự động đăng ký lớp học: " + e.getMessage(), e);
       }
   }
}
