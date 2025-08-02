package com.group1.project.swp_project.controller;

import com.group1.project.swp_project.service.ConsultationPaymentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Thanh toán dịch vụ tư vấn")
@RestController
@RequestMapping("/api/v1/consultation-payment")
@RequiredArgsConstructor
public class ConsultationPaymentController {

    private final ConsultationPaymentService paymentService;

    @PostMapping("/create-payment")
    public ResponseEntity<String> createPayment(HttpServletRequest request,
                                                @RequestParam Long bookingId) {
        String paymentUrl = paymentService.createPayment(request, bookingId);
        return ResponseEntity.ok(paymentUrl);
    }

    @GetMapping("/vnpay-callback")
    public void vnpayCallback(HttpServletRequest request, HttpServletResponse response) throws Exception {
        paymentService.handleCallback(request);
        String code = request.getParameter("vnp_ResponseCode");
        if ("00".equals(code)) {
            response.sendRedirect("http://localhost:5173/consult-schedule");
        } else {
            response.sendRedirect("http://localhost:5173/");
        }
    }
}