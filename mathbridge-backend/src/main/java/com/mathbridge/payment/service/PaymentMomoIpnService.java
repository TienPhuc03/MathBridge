package com.mathbridge.payment.service;

import com.mathbridge.dto.ApiResponse;
import com.mathbridge.entity.HoaDon;
import com.mathbridge.payment.dto.MomoIpnRequest;
import com.mathbridge.payment.utils.HmacSignatureUtil;
import com.mathbridge.repository.HoaDonRepository;
import com.mathbridge.service.DangKyLHService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Service xử lý IPN callback từ MoMo
 */
@Service
public class PaymentMomoIpnService {

    @Value("${momo.access-key}")
    private String accessKey;

    @Value("${momo.secret-key}")
    private String secretKey;

    @Autowired
    private HoaDonRepository hoaDonRepository;

    @Autowired
    private DangKyLHService dangKyLHService;

    /**
     * Xử lý IPN callback từ MoMo
     */
    @Transactional
    public ResponseEntity<?> handleIpn(MomoIpnRequest ipn) {
        try {
            System.out.println("[PaymentMomoIpnService] ===== IPN Callback Received =====");
            System.out.println("[PaymentMomoIpnService] OrderId: " + ipn.getOrderId());
            System.out.println("[PaymentMomoIpnService] ResultCode: " + ipn.getResultCode());
            System.out.println("[PaymentMomoIpnService] Amount: " + ipn.getAmount());
            System.out.println("[PaymentMomoIpnService] ExtraData: " + ipn.getExtraData());
            
            // 1. Verify signature
            String rawSignature = String.format(
                    "accessKey=%s&amount=%s&extraData=%s&message=%s&orderId=%s&orderInfo=%s&orderType=%s&partnerCode=%s&payType=%s&requestId=%s&responseTime=%s&resultCode=%s&transId=%s",
                    accessKey,
                    ipn.getAmount(),
                    ipn.getExtraData() != null ? ipn.getExtraData() : "",
                    ipn.getMessage() != null ? ipn.getMessage() : "",
                    ipn.getOrderId(),
                    ipn.getOrderInfo() != null ? ipn.getOrderInfo() : "",
                    ipn.getOrderType() != null ? ipn.getOrderType() : "",
                    ipn.getPartnerCode(),
                    ipn.getPayType() != null ? ipn.getPayType() : "",
                    ipn.getRequestId(),
                    ipn.getResponseTime(),
                    ipn.getResultCode(),
                    ipn.getTransId() != null ? ipn.getTransId() : ""
            );

            String expectedSignature;
            try {
                expectedSignature = HmacSignatureUtil.sign(secretKey, rawSignature);
            } catch (Exception e) {
                return ResponseEntity.status(400)
                        .body("{\"resultCode\":5,\"message\":\"Invalid signature generation\"}");
            }

            if (!expectedSignature.equals(ipn.getSignature())) {
                return ResponseEntity.status(400)
                        .body("{\"resultCode\":5,\"message\":\"Invalid signature\"}");
            }

            // 2. Tìm HoaDon theo orderId
            Optional<HoaDon> hoaDonOpt = hoaDonRepository.findById(ipn.getOrderId());
            if (hoaDonOpt.isEmpty()) {
                return ResponseEntity.status(400)
                        .body("{\"resultCode\":5,\"message\":\"Order not found\"}");
            }

            HoaDon hoaDon = hoaDonOpt.get();

            // 3. Verify amount khớp
            if (hoaDon.getTongTien().longValue() != ipn.getAmount()) {
                return ResponseEntity.status(400)
                        .body("{\"resultCode\":5,\"message\":\"Amount mismatch\"}");
            }

            // Cùng một kết quả có thể đến nhiều lần (MoMo gọi lại, hoặc trang web gửi lại)
            if ("Da Thanh Toan".equals(hoaDon.getTrangThai())) {
                return ResponseEntity.ok(Map.of("resultCode", 0, "message", "Success"));
            }

            // 4. Cập nhật trạng thái HoaDon
            System.out.println("[PaymentMomoIpnService] Processing IPN for orderId: " + ipn.getOrderId());
            System.out.println("[PaymentMomoIpnService] resultCode: " + ipn.getResultCode());
            System.out.println("[PaymentMomoIpnService] amount: " + ipn.getAmount());
            
            if (ipn.getResultCode() == 0) {
                // Thanh toán thành công
                System.out.println("[PaymentMomoIpnService] Payment successful - updating to 'Da Thanh Toan'");
                hoaDon.setTrangThai("Da Thanh Toan");
                hoaDon.setNgayThanhToan(LocalDate.now());
                hoaDon.setHanThanhToan(null); // Đã thanh toán thì không còn hạn
                System.out.println("[PaymentMomoIpnService] Set NgayThanhToan: " + hoaDon.getNgayThanhToan());
                System.out.println("[PaymentMomoIpnService] Set TrangThai: " + hoaDon.getTrangThai());
                
                // Tự động đăng ký lớp học sau khi thanh toán thành công
                try {
                    String studentId = hoaDon.getIdHs();
                    String classId = hoaDon.getIdLh();
                    boolean enrolled = dangKyLHService.autoEnrollAfterPayment(studentId, classId);
                    if (enrolled) {
                        System.out.println("[PaymentMomoIpnService] Successfully auto-enrolled student " + studentId + " to class " + classId);
                    } else {
                        System.out.println("[PaymentMomoIpnService] Student " + studentId + " already enrolled in class " + classId);
                    }
                } catch (Exception enrollError) {
                    System.err.println("[PaymentMomoIpnService] Error auto-enrolling after payment: " + enrollError.getMessage());
                    // Không throw exception để không ảnh hưởng đến việc cập nhật HoaDon
                    enrollError.printStackTrace();
                }
            } else {
                // Thanh toán thất bại
                System.out.println("[PaymentMomoIpnService] Payment failed (resultCode: " + ipn.getResultCode() + ") - updating to 'Chua Thanh Toan'");
                hoaDon.setTrangThai("Chua Thanh Toan");
                hoaDon.setNgayThanhToan(null); // Xóa ngày thanh toán nếu thất bại
            }

            hoaDonRepository.save(hoaDon);
            System.out.println("[PaymentMomoIpnService] HoaDon updated successfully. ID: " + hoaDon.getIdHoaDon() + ", TrangThai: " + hoaDon.getTrangThai());

            // 5. Trả response cho MoMo
            Map<String, Object> response = new HashMap<>();
            response.put("resultCode", 0);
            response.put("message", "Success");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body("{\"resultCode\":5,\"message\":\"Internal server error: " + e.getMessage() + "\"}");
        }
    }

    /**
     * Kiểm tra trạng thái payment theo orderId
     * Chỉ trả về hóa đơn của chính học sinh đó
     */
    public ResponseEntity<?> checkPaymentStatus(String orderId, String idHs) {
        try {
            Optional<HoaDon> hoaDonOpt = hoaDonRepository.findById(orderId);
            if (hoaDonOpt.isEmpty() || !hoaDonOpt.get().getIdHs().equals(idHs)) {
                return ResponseEntity.status(404)
                        .body(new ApiResponse<>(false, "Không tìm thấy đơn hàng với ID: " + orderId, null));
            }

            HoaDon hoaDon = hoaDonOpt.get();
            Map<String, Object> data = new HashMap<>();
            data.put("orderId", hoaDon.getIdHoaDon());
            data.put("status", hoaDon.getTrangThai());
            data.put("amount", hoaDon.getTongTien());
            data.put("ngayDangKy", hoaDon.getNgayDangKy());
            data.put("ngayThanhToan", hoaDon.getNgayThanhToan());
            data.put("hanThanhToan", hoaDon.getHanThanhToan());
            data.put("isPaid", "Da Thanh Toan".equals(hoaDon.getTrangThai()));

            return ResponseEntity.ok(new ApiResponse<>(true, "Lấy trạng thái thành công", data));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(new ApiResponse<>(false, "Lỗi khi kiểm tra trạng thái: " + e.getMessage(), null));
        }
    }
}
