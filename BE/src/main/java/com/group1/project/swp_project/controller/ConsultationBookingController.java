package com.group1.project.swp_project.controller;

import com.group1.project.swp_project.dto.ConsultationBookingRequestDTO;
import com.group1.project.swp_project.dto.ConsultationBookingResponseDTO;
import com.group1.project.swp_project.entity.ConsultationBooking;
import com.group1.project.swp_project.entity.Users;
import com.group1.project.swp_project.repository.UserRepository;
import com.group1.project.swp_project.service.ConsultationBookingService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Đặt lịch tư vấn")
@RestController
@RequestMapping("api/consultations")
@RequiredArgsConstructor
public class ConsultationBookingController {

    private final ConsultationBookingService consultationBookingService;
    private final UserRepository userRepository;

    @PostMapping("/book")
    public ResponseEntity<?> createBooking(@RequestBody @NotNull ConsultationBookingRequestDTO request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        Users user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + email));

        ConsultationBooking booking = consultationBookingService.createBooking(user, request);
        return ResponseEntity.ok(booking);
    }

    @GetMapping("/my-bookings")
    public ResponseEntity<?> getMyBookings() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        Users user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + email));

        List<ConsultationBookingResponseDTO> bookings = consultationBookingService.getBookingsForUser((long) user.getId());
        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/consultant/my-tasks")
    public ResponseEntity<List<ConsultationBookingResponseDTO>> getConsultantTasks() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        Users consultant = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Consultant not found for email: " + email));

        List<ConsultationBookingResponseDTO> bookings = consultationBookingService.getBookingsForConsultant((long) consultant.getId());
        return ResponseEntity.ok(bookings);
    }

    /**
     * API cập nhật trạng thái lịch tư vấn
     * (Đang xử lý -> Đã tiếp nhận -> Đang tư vấn -> Kết thúc tư vấn)
     */
    @PutMapping("/{bookingId}/status")
    public ResponseEntity<?> updateBookingStatus(
            @PathVariable Long bookingId,
            @RequestParam String status) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        Users consultant = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Consultant not found for email: " + email));

        ConsultationBooking updatedBooking =
                consultationBookingService.updateBookingStatus(bookingId, status, (long) consultant.getId());

        return ResponseEntity.ok(Map.of(
                "message", "Cập nhật trạng thái thành công",
                "id", updatedBooking.getId(),
                "status", updatedBooking.getStatus()
        ));
    }

    @DeleteMapping("/{bookingId}/cancel")
    public ResponseEntity<?> cancelBookingAndRefund(@PathVariable Long bookingId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Users user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ConsultationBooking booking = consultationBookingService.getBookingById(bookingId);

        if (!booking.getUser().getEmail().equals(email)) {
            return ResponseEntity.status(403).body("Bạn không có quyền hủy booking này");
        }

        String txnRef = booking.getConsultationPayment().getTxnRef();
        String result = consultationBookingService.refundBookingAndCancel(txnRef);
        return ResponseEntity.ok(Map.of("message", result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getBookingDetail(@PathVariable Long id) {
        ConsultationBookingResponseDTO res = consultationBookingService.getBookingDetail(id);
        return ResponseEntity.ok(res);
    }
}
