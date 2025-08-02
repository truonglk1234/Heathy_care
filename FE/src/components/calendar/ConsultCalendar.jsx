import React, { useState, useEffect } from 'react';
import Calendar from 'react-calendar';
import 'react-calendar/dist/Calendar.css';
import './ConsultCalendar.css';
import ViewConsultBookingModal from './ViewConsultBookingModal';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';

const ConsultCalendar = () => {
  const [selectedDate, setSelectedDate] = useState(new Date());
  const [appointments, setAppointments] = useState([]);
  const [calendarEvents, setCalendarEvents] = useState([]);
  const [viewingBooking, setViewingBooking] = useState(null);
  const [loading, setLoading] = useState(false);

  const navigate = useNavigate(); // 🔹 Dùng để điều hướng trang

  // Lấy danh sách lịch tư vấn từ BE
  useEffect(() => {
    const fetchConsultBookings = async () => {
      try {
        setLoading(true);
        const storedUser =
          localStorage.getItem('user') || sessionStorage.getItem('user');
        const token = storedUser ? JSON.parse(storedUser).token : null;
        if (!token) {
          alert('⚠️ Bạn chưa đăng nhập');
          return;
        }

        const res = await axios.get(
          'http://localhost:8080/api/consultations/my-bookings',
          {
            headers: { Authorization: `Bearer ${token}` },
          }
        );

        const data = res.data || [];
        setAppointments(data);

        // Đưa dữ liệu ra Calendar
        const events = data.map((item) => ({
          id: item.id,
          date: new Date(item.appointmentDate).toLocaleDateString('sv-SE'),
          title: item.serviceName,
        }));
        setCalendarEvents(events);
      } catch (err) {
        console.error('❌ Lỗi tải lịch tư vấn:', err);
        alert('Không thể tải lịch tư vấn');
      } finally {
        setLoading(false);
      }
    };

    fetchConsultBookings();
  }, []);

  // CSS trạng thái lịch hẹn
  const getStatusClass = (status) => {
    switch (status?.toLowerCase()) {
      case 'chờ thanh toán':
      case 'chờ xác nhận':
        return 'status-pending';
      case 'đã thanh toán':
      case 'đã tiếp nhận':
        return 'status-confirmed';
      case 'đang tư vấn':
        return 'status-processing';
      case 'kết thúc tư vấn':
      case 'hoàn tất':
        return 'status-complete';
      case 'đã huỷ':
        return 'status-cancelled';
      default:
        return '';
    }
  };

  return (
    <section className="cs-schedule-wrapper">
      <h1 className="cs-schedule-title">Lịch tư vấn</h1>

      {/* Calendar */}
      <div className="cs-calendar-wrapper">
        <Calendar
          locale="vi-VN"
          onChange={setSelectedDate}
          value={selectedDate}
          showNeighboringMonth={false}
          formatShortWeekday={(locale, date) =>
            ['CN', 'T2', 'T3', 'T4', 'T5', 'T6', 'T7'][date.getDay()]
          }
          tileContent={({ date, view }) => {
            if (view === 'month') {
              const dayStr = date.toLocaleDateString('sv-SE');
              const events = calendarEvents.filter((ev) => ev.date === dayStr);
              return (
                <>
                  {events.map((ev) => (
                    <div key={ev.id} className="cs-calendar-event-label">
                      {ev.title}
                    </div>
                  ))}
                </>
              );
            }
          }}
        />
      </div>

      {/* Danh sách lịch tư vấn */}
      <div className="cs-bookings-wrapper">
        <h2 className="cs-bookings-title">Danh sách lịch tư vấn đã đặt</h2>

        {loading && <p className="cs-bookings-loading">⏳ Đang tải dữ liệu...</p>}

        {!loading && appointments.length === 0 && (
          <p className="cs-bookings-empty">Bạn chưa có lịch tư vấn nào.</p>
        )}

        {!loading && appointments.length > 0 && (
          <table className="cs-bookings-table">
            <thead>
              <tr>
                <th>Ngày</th>
                <th>Gói tư vấn</th>
                <th>Tư vấn viên</th>
                <th>Trạng thái</th>
                <th>Hành động</th>
              </tr>
            </thead>
            <tbody>
              {appointments.map((cb) => (
                <tr key={cb.id}>
                  <td>
                    {new Date(cb.appointmentDate).toLocaleDateString('vi-VN')}
                  </td>
                  <td>{cb.serviceName}</td>
                  <td>{cb.consultantName}</td>
                  <td>
                    <span
                      className={`status-label ${getStatusClass(cb.status)}`}
                    >
                      {cb.status}
                    </span>
                  </td>
                  <td>
                    <div className="cs-actions">
                      {/* Nút xem chi tiết */}
                      <button
                        className="cs-view-btn"
                        onClick={() => setViewingBooking(cb)}
                      >
                        Xem
                      </button>

                      {/* Nút nhắn tin khi trạng thái hợp lệ */}
                      {(cb.status === 'Đã tiếp nhận' ||
                        cb.status === 'Đang tư vấn') && (
                        <button
                          className="cs-chat-btn"
                          onClick={() =>
                            navigate(`/messages?bookingId=${cb.id}`)
                          }
                        >
                          💬 Nhắn tin
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {/* Modal chi tiết */}
      <ViewConsultBookingModal
        booking={viewingBooking}
        onClose={() => setViewingBooking(null)}
      />
    </section>
  );
};

export default ConsultCalendar;
