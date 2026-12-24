package com.mathbridge.payment;

import com.mathbridge.entity.HoaDon;
import com.mathbridge.payment.dto.MomoIpnRequest;
import com.mathbridge.payment.service.PaymentMomoIpnService;
import com.mathbridge.payment.utils.HmacSignatureUtil;
import com.mathbridge.repository.HoaDonRepository;
import com.mathbridge.service.DangKyLHService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PaymentMomoIpnServiceTest {

    @Mock
    private HoaDonRepository hoaDonRepository;
    @Mock
    private DangKyLHService dangKyLHService;
    @InjectMocks
    private PaymentMomoIpnService service;

    private final HoaDon hoaDon = new HoaDon();

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "accessKey", "ak");
        ReflectionTestUtils.setField(service, "secretKey", "sk");
        hoaDon.setIdHoaDon("HD001");
        hoaDon.setIdHs("HS001");
        hoaDon.setIdLh("LH001");
        hoaDon.setTongTien(BigDecimal.valueOf(1500000));
        hoaDon.setTrangThai("PENDING");
        lenient().when(hoaDonRepository.findById("HD001")).thenReturn(Optional.of(hoaDon));
    }

    @Test
    void chuKyDungThiGhiNhanDaTraVaXepLopMotLan() throws Exception {
        assertThat(service.handleIpn(signedByMomo()).getStatusCode().value()).isEqualTo(200);
        assertThat(service.handleIpn(signedByMomo()).getStatusCode().value()).isEqualTo(200);

        assertThat(hoaDon.getTrangThai()).isEqualTo("Da Thanh Toan");
        verify(dangKyLHService, times(1)).autoEnrollAfterPayment("HS001", "LH001");
    }

    @Test
    void suaDuLieuSauKhiKyThiBiTuChoi() throws Exception {
        MomoIpnRequest ipn = signedByMomo();
        ipn.setMessage("sua");

        assertThat(service.handleIpn(ipn).getStatusCode().value()).isEqualTo(400);
        assertThat(hoaDon.getTrangThai()).isEqualTo("PENDING");
        verify(dangKyLHService, never()).autoEnrollAfterPayment(any(), any());
    }

    @Test
    void hocSinhChiXemDuocHoaDonCuaMinh() {
        assertThat(service.checkPaymentStatus("HD001", "HS001").getStatusCode().value()).isEqualTo(200);
        assertThat(service.checkPaymentStatus("HD001", "HS002").getStatusCode().value()).isEqualTo(404);
    }

    private static MomoIpnRequest signedByMomo() throws Exception {
        MomoIpnRequest ipn = new MomoIpnRequest();
        ipn.setPartnerCode("P");
        ipn.setOrderId("HD001");
        ipn.setRequestId("R1");
        ipn.setAmount(1500000L);
        ipn.setOrderInfo("Toan 9");
        ipn.setOrderType("momo_wallet");
        ipn.setTransId("99");
        ipn.setResultCode(0);
        ipn.setMessage("ok");
        ipn.setPayType("qr");
        ipn.setResponseTime(123L);
        ipn.setExtraData("");
        ipn.setSignature(HmacSignatureUtil.sign("sk", "accessKey=ak&amount=1500000&extraData=&message=ok"
                + "&orderId=HD001&orderInfo=Toan 9&orderType=momo_wallet&partnerCode=P&payType=qr"
                + "&requestId=R1&responseTime=123&resultCode=0&transId=99"));
        return ipn;
    }
}
