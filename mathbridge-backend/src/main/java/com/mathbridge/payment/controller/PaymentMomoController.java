package com.mathbridge.payment.controller;

import com.mathbridge.dto.ApiResponse;
import com.mathbridge.payment.dto.MomoCreatePaymentRequest;
import com.mathbridge.payment.dto.MomoCreatePaymentResponse;
import com.mathbridge.payment.dto.MomoIpnRequest;
import com.mathbridge.payment.service.PaymentMomo;
import com.mathbridge.payment.service.PaymentMomoIpnService;
import com.mathbridge.service.StudentContextService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller xử lý payment MoMo
 */
@RestController
@RequestMapping("/api/portal/payment/momo")
public class PaymentMomoController {

    @Autowired
    private PaymentMomo paymentMomo;

    @Autowired
    private PaymentMomoIpnService ipnService;

    @Autowired
    private StudentContextService studentContextService;

    /**
     * Tạo payment request
     * POST /api/portal/payment/momo/create
     * 
     * Cần JWT token với role R001 (HOC_SINH)
     */
    @PostMapping("/create")
    public ResponseEntity<?> createPayment(
            @RequestBody @Valid MomoCreatePaymentRequest req,
            Authentication authentication) {
        try {
            // Lấy studentId từ JWT token
            String studentId = studentContextService.resolveStudentId(authentication);
            if (studentId == null) {
                return ResponseEntity.status(401)
                        .body(new ApiResponse<>(false, "Không tìm thấy thông tin học sinh trong token", null));
            }

            // Gọi service tạo payment
            MomoCreatePaymentResponse response = paymentMomo.createPayment(req, studentId);

            if (response.getResultCode() == 0) {
                // Thành công
                Map<String, Object> data = new HashMap<>();
                data.put("payUrl", response.getPayUrl());
                data.put("orderId", response.getOrderId());
                data.put("amount", response.getAmount());
                data.put("deeplink", response.getDeeplink());
                return ResponseEntity.ok(new ApiResponse<>(true, "Tạo payment thành công", data));
            } else {
                // Lỗi từ MoMo
                return ResponseEntity.status(400)
                        .body(new ApiResponse<>(false, "MoMo trả về lỗi: " + response.getMessage(), null));
            }

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(false, e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(new ApiResponse<>(false, "Lỗi khi tạo payment: " + e.getMessage(), null));
        }
    }

    /**
     * IPN callback từ MoMo
     * POST /api/portal/payment/momo/ipn
     * 
     * Endpoint này là PUBLIC (không cần JWT): MoMo gọi từ server, và trang Courses gửi lại
     * tham số có chữ ký khi MoMo chuyển học sinh về. Cả hai đều phải đúng chữ ký HMAC.
     */
    @PostMapping("/ipn")
    public ResponseEntity<?> handleIpn(@RequestBody MomoIpnRequest ipn) {
        try {
            System.out.println("[PaymentMomoController] ===== IPN Endpoint Called =====");
            System.out.println("[PaymentMomoController] Request body received");
            return ipnService.handleIpn(ipn);
        } catch (Exception e) {
            System.out.println("[PaymentMomoController] IPN Error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500)
                    .body("{\"resultCode\":5,\"message\":\"Internal server error: " + e.getMessage() + "\"}");
        }
    }

    /**
     * Kiểm tra trạng thái hóa đơn của học sinh đang đăng nhập
     * GET /api/portal/payment/momo/status?orderId=HD119
     */
    @GetMapping("/status")
    public ResponseEntity<?> checkPaymentStatus(@RequestParam String orderId, Authentication authentication) {
        try {
            return ipnService.checkPaymentStatus(orderId, studentContextService.resolveStudentId(authentication));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(new ApiResponse<>(false, "Lỗi khi kiểm tra trạng thái: " + e.getMessage(), null));
        }
    }
}
