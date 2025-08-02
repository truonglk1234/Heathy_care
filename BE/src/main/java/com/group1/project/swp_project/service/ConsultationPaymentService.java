package com.group1.project.swp_project.service;

import com.group1.project.swp_project.entity.ConsultationBooking;
import com.group1.project.swp_project.entity.ConsultationPayment;
import com.group1.project.swp_project.repository.ConsultationBookingRepository;
import com.group1.project.swp_project.repository.ConsultationPaymentRepository;
import com.group1.project.swp_project.utils.VnPayUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ConsultationPaymentService {

    private final ConsultationBookingRepository bookingRepo;
    private final ConsultationPaymentRepository paymentRepo;
    private final VnpayService vnpayService;

    @Value("${vnpay.hashSecret}")
    private String vnp_HashSecret;

    public String createPayment(HttpServletRequest request, Long bookingId) {
        ConsultationBooking booking = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy booking"));

        long amount = booking.getService().getPrice();
        String orderInfo = "Thanh toán dịch vụ tư vấn booking #" + booking.getId();

        // ✅ ReturnUrl khớp với controller
        String returnUrl = "http://localhost:8080/api/v1/consultation-payment/vnpay-callback";
        String paymentUrl = vnpayService.createPaymentUrl(request, amount, orderInfo, returnUrl);

        String txnRef = Arrays.stream(paymentUrl.split("\\?")[1].split("&"))
                .filter(p -> p.startsWith("vnp_TxnRef="))
                .map(p -> p.split("=")[1])
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không lấy được mã txnRef"));

        ConsultationPayment payment = new ConsultationPayment();
        payment.setConsultationBooking(booking);
        payment.setAmount(amount);
        payment.setPaymentMethod("VNPAY");
        payment.setPaymentStatus("Đang xử lý");
        payment.setTxnRef(txnRef);
        payment.setCreatedAt(LocalDateTime.now());

        paymentRepo.save(payment);
        return paymentUrl;
    }

    @Transactional
    public void handleCallback(HttpServletRequest request) {
        Map<String, String> fields = new HashMap<>();
        Enumeration<String> params = request.getParameterNames();
        while (params.hasMoreElements()) {
            String name = params.nextElement();
            fields.put(name, request.getParameter(name));
        }

        String vnp_SecureHash = fields.remove("vnp_SecureHash");
        fields.remove("vnp_SecureHashType");

        List<String> keys = new ArrayList<>(fields.keySet());
        Collections.sort(keys);
        StringBuilder hashData = new StringBuilder();
        for (int i = 0; i < keys.size(); i++) {
            String key = keys.get(i);
            hashData.append(key).append('=')
                    .append(URLEncoder.encode(fields.get(key), StandardCharsets.UTF_8));
            if (i < keys.size() - 1) hashData.append('&');
        }

        String secureHash = VnPayUtils.hmacSHA512(vnp_HashSecret, hashData.toString());
        if (!secureHash.equals(vnp_SecureHash)) {
            throw new RuntimeException("Sai chữ ký VNPay");
        }

        String txnRef = request.getParameter("vnp_TxnRef");
        String respCode = request.getParameter("vnp_ResponseCode");

        ConsultationPayment payment = paymentRepo.findByTxnRef(txnRef)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thanh toán"));

        ConsultationBooking booking = payment.getConsultationBooking();

        if ("00".equals(respCode)) {
            payment.setPaymentStatus("Thành công");
            booking.setStatus("Đang xử lý");
        } else {
            payment.setPaymentStatus("Thất bại");
            booking.setStatus("Thanh toán thất bại");
        }

        payment.setPayDate(LocalDateTime.now());
        payment.setBankCode(request.getParameter("vnp_BankCode"));
        payment.setBankTranNo(request.getParameter("vnp_BankTranNo"));
        payment.setVnpTransactionNo(request.getParameter("vnp_TransactionNo"));

        paymentRepo.save(payment);
        bookingRepo.save(booking);
    }
}
