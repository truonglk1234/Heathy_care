package com.group1.project.swp_project.service;

import com.group1.project.swp_project.dto.ConsultationBookingRequestDTO;
import com.group1.project.swp_project.dto.ConsultationBookingResponseDTO;

import com.group1.project.swp_project.entity.*;
import com.group1.project.swp_project.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ConsultationBookingService {

    private final ConsultationBookingRepository bookingRepository;
    private final ConsultationPaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final ServicePriceRepository servicePriceRepository;
    private final VnpayService vnpayService;


    public ConsultationBooking createBooking(Users user, ConsultationBookingRequestDTO req) {
        ServicePrice service = servicePriceRepository.findById(req.getServiceId())
                .orElseThrow(() -> new RuntimeException("Dịch vụ không tồn tại"));

        Users consultant = userRepository.findById(req.getConsultantId())
                .orElseThrow(() -> new RuntimeException("Tư vấn viên không tồn tại"));

        // ✅ Kiểm tra trùng giờ
        LocalDateTime newStart = req.getAppointmentDate();
        LocalDateTime startOfDay = newStart.toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);

        List<ConsultationBooking> existingBookings =
                bookingRepository.findByConsultantAndDate((long) consultant.getId(), startOfDay, endOfDay);

        LocalDateTime newEnd = newStart.plusMinutes(30);
        boolean isOverlap = existingBookings.stream().anyMatch(b -> {
            LocalDateTime start = b.getAppointmentDate();
            LocalDateTime end = start.plusMinutes(30);
            return newStart.isBefore(end) && newEnd.isAfter(start);
        });

        if (isOverlap) {
            throw new RuntimeException(" Khung giờ này đã có người đặt. Vui lòng chọn giờ khác!");
        }

        ConsultationBooking booking = ConsultationBooking.builder()
                .user(user)
                .consultant(consultant)
                .service(service)
                .appointmentDate(newStart)
                .name(req.getName())
                .phone(req.getPhone())
                .email(req.getEmail())
                .note(req.getNote())
                .status("Chờ thanh toán")
                .build();

        return bookingRepository.save(booking);
    }


    @Transactional
    public void processBookingAfterPayment(Long bookingId) {
        ConsultationBooking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy booking"));

        booking.setStatus("Đang xử lý");
        bookingRepository.save(booking);
    }


    public ConsultationBookingResponseDTO getBookingDetail(Long bookingId) {
        ConsultationBooking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy booking"));

        return ConsultationBookingResponseDTO.builder()
                .id(booking.getId())
                .serviceName(booking.getService().getName())
                .price((long) booking.getService().getPrice())
                .consultantName(booking.getConsultant().getProfile().getFullName())
                .appointmentDate(booking.getAppointmentDate())
                .status(booking.getStatus())
                .note(booking.getNote())
                .build();
    }


    public List<ConsultationBookingResponseDTO> getBookingsForConsultant(Long consultantId) {
        List<ConsultationBooking> bookings = bookingRepository.findByConsultantId(consultantId);

        return bookings.stream().map(b -> ConsultationBookingResponseDTO.builder()
                .id(b.getId())
                .serviceName(b.getService().getName())
                .price((long) b.getService().getPrice())
                .consultantName(b.getConsultant().getProfile().getFullName())
                .appointmentDate(b.getAppointmentDate())
                .status(b.getStatus())
                .note(b.getNote())
                .build()
        ).toList();
    }

    public ConsultationBooking updateBookingStatus(Long bookingId, String newStatus, Long consultantId) {
        ConsultationBooking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy booking"));



        String currentStatus = booking.getStatus();


        List<String> validTransitions = List.of(
                "Đang xử lý", "Đã tiếp nhận", "Đang tư vấn", "Kết thúc tư vấn"
        );

        if (!validTransitions.contains(newStatus)) {
            throw new RuntimeException("Trạng thái mới không hợp lệ");
        }

        switch (currentStatus) {
            case "Đang xử lý" -> {
                if (!newStatus.equals("Đã tiếp nhận")) {
                    throw new RuntimeException("Phải tiếp nhận trước khi tư vấn");
                }
            }
            case "Đã tiếp nhận" -> {
                if (!newStatus.equals("Đang tư vấn")) {
                    throw new RuntimeException("Phải bắt đầu tư vấn sau khi đã tiếp nhận");
                }
            }
            case "Đang tư vấn" -> {
                if (!newStatus.equals("Kết thúc tư vấn")) {
                    throw new RuntimeException("Phải kết thúc tư vấn sau khi đang tư vấn");
                }
            }
            default -> throw new RuntimeException("Không thể chuyển trạng thái từ: " + currentStatus);
        }

        booking.setStatus(newStatus);
        return bookingRepository.save(booking);
    }

    public List<ConsultationBookingResponseDTO> getBookingsForUser(Long userId) {
        List<ConsultationBooking> bookings = bookingRepository.findByUser_Id(userId);

        return bookings.stream().map(b -> {
            String consultantName = b.getConsultant() != null && b.getConsultant().getProfile() != null
                    ? b.getConsultant().getProfile().getFullName()
                    : "Chưa cập nhật";

            return ConsultationBookingResponseDTO.builder()
                    .id(b.getId())
                    .serviceName(b.getService().getName())
                    .price((long) b.getService().getPrice())
                    .consultantName(consultantName)
                    .appointmentDate(b.getAppointmentDate())
                    .status(b.getStatus())
                    .note(b.getNote())
                    .build();
        }).toList();
    }

    @Transactional
    public String refundBookingAndCancel(String txnRef) {
        Optional<ConsultationPayment> paymentOpt = paymentRepository.findByTxnRef(txnRef);
        if (paymentOpt.isEmpty()) throw new RuntimeException("Không tìm thấy thanh toán");

        ConsultationPayment payment = paymentOpt.get();
        if (!"Thành công".equals(payment.getPaymentStatus())) {
            throw new RuntimeException("Chỉ hoàn tiền cho thanh toán thành công");
        }

        ConsultationBooking booking = payment.getConsultationBooking();

        if (!List.of("Chờ thanh toán", "Đã tiếp nhận", "Đang xử lý").contains(booking.getStatus())) {
            throw new RuntimeException("Booking đã xử lý xong, không thể hủy");
        }

        if (booking.getAppointmentDate().isBefore(LocalDateTime.now().plusHours(6))) {
            throw new RuntimeException("Chỉ có thể hủy trước 6 giờ so với giờ hẹn");
        }

        // Gọi VNPay refund
        String response = vnpayService.refundPayment(
                txnRef, payment.getAmount(), booking.getUser().getEmail());

        booking.setStatus("Đã hủy");
        payment.setPaymentStatus("Đã hoàn tiền");
        payment.setRefundedAt(LocalDateTime.now());
        bookingRepository.save(booking);
        paymentRepository.save(payment);

        return "Hoàn tiền thành công: " + response;
    }

    public ConsultationBooking getBookingById(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy booking"));
    }
}
