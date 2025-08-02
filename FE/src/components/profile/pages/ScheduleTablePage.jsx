import React, { useState, useEffect } from "react";
import Pagination from "./Pagination";
import "./ScheduleTablePage.css";
import axios from "axios";
import { useNavigate } from "react-router-dom";

const ScheduleTablePage = () => {
  const [tasks, setTasks] = useState([]);
  const [page, setPage] = useState(1);
  const pageSize = 5;
  const navigate = useNavigate(); // 🔹 Điều hướng sang trang messages

  // Lấy token
  const token =
    localStorage.getItem("token") || sessionStorage.getItem("token");

  // Lấy danh sách lịch hẹn của tư vấn viên và sắp xếp tăng dần theo ngày
  const fetchTasks = async () => {
    try {
      const res = await axios.get(
        "http://localhost:8080/api/consultations/consultant/my-tasks",
        {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        }
      );

      // 🔹 Sắp xếp lịch theo ngày tăng dần
      const sortedData = res.data.sort(
        (a, b) => new Date(a.appointmentDate) - new Date(b.appointmentDate)
      );

      setTasks(sortedData);
    } catch (error) {
      console.error("❌ Lỗi tải lịch hẹn:", error.response?.data || error);
    }
  };

  useEffect(() => {
    fetchTasks();
  }, []);

  // Gọi API cập nhật trạng thái
  const updateStatus = async (id, newStatus) => {
    try {
      await axios.put(
        `http://localhost:8080/api/consultations/${id}/status`,
        {},
        {
          params: { status: newStatus },
          headers: {
            Authorization: `Bearer ${token}`,
          },
        }
      );

      // Cập nhật lại danh sách ngay trên FE
      setTasks((prev) =>
        prev
          .map((t) => (t.id === id ? { ...t, status: newStatus } : t))
          .sort(
            (a, b) => new Date(a.appointmentDate) - new Date(b.appointmentDate)
          )
      );
    } catch (error) {
      console.error(
        "❌ Lỗi cập nhật trạng thái:",
        error.response?.data || error
      );
      alert(error.response?.data?.message || "Không thể cập nhật trạng thái");
    }
  };

  const totalPages = Math.ceil(tasks.length / pageSize);
  const paginatedTasks = tasks.slice((page - 1) * pageSize, page * pageSize);

  return (
    <div className="schedule-table-wrapper">
      <h2 className="schedule-table-title">📅 Lịch hẹn của bạn</h2>

      <table className="schedule-table">
        <thead>
          <tr>
            <th>Dịch vụ</th>
            <th>Ngày hẹn</th>
            <th>Trạng thái</th>
            <th>Hành động</th>
          </tr>
        </thead>
        <tbody>
          {paginatedTasks.map((t) => (
            <tr key={t.id}>
              <td>{t.serviceName}</td>
              <td>
                {t.appointmentDate
                  ? new Date(t.appointmentDate).toLocaleString("vi-VN")
                  : "Không có"}
              </td>
              <td>
                <span
                  className={`schedule-table-badge ${
                    t.status === "Đang xử lý"
                      ? "schedule-table-badge-pending"
                      : t.status === "Đã tiếp nhận"
                      ? "schedule-table-badge-confirmed"
                      : t.status === "Đang tư vấn"
                      ? "schedule-table-badge-processing"
                      : "schedule-table-badge-complete"
                  }`}
                >
                  {t.status}
                </span>
              </td>
              <td>
                {["Đang xử lý", "Đã tiếp nhận", "Đang tư vấn"].includes(
                  t.status
                ) ? (
                  <div className="action-container">
                    <select
                      className="status-select"
                      value={t.status}
                      onChange={(e) => updateStatus(t.id, e.target.value)}
                    >
                      <option value="Đang xử lý">Đang xử lý</option>
                      <option value="Đã tiếp nhận">Đã tiếp nhận</option>
                      <option value="Đang tư vấn">Đang tư vấn</option>
                      <option value="Kết thúc tư vấn">Kết thúc tư vấn</option>
                    </select>

                    {/* 🔹 Nút nhắn tin */}
                    {(t.status === "Đã tiếp nhận" ||
                      t.status === "Đang tư vấn") && (
                      <button
                        className="chat-btn"
                        onClick={() => navigate(`/messages?bookingId=${t.id}`)}
                      >
                        💬 Nhắn tin
                      </button>
                    )}
                  </div>
                ) : (
                  "-"
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      <Pagination page={page} totalPages={totalPages} setPage={setPage} />
    </div>
  );
};

export default ScheduleTablePage;
