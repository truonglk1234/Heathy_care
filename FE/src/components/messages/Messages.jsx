import React, { useState, useEffect, useRef } from "react";
import { useSearchParams } from "react-router-dom";
import axios from "axios";
import "./Messages.css";

const Messages = () => {
  const [searchParams] = useSearchParams();
  const bookingId = searchParams.get("bookingId");
  const [messages, setMessages] = useState([]);
  const [input, setInput] = useState("");
  const [lastId, setLastId] = useState(0);
  const chatBodyRef = useRef(null);

  // Lấy thông tin user đăng nhập từ localStorage/sessionStorage
  const userData =
    JSON.parse(localStorage.getItem("user")) ||
    JSON.parse(sessionStorage.getItem("user"));

  const currentRole = userData?.role; // "Customer" hoặc "Consultant"

  // Hàm lấy tin nhắn
  const fetchMessages = async () => {
    if (!bookingId) return;

    try {
      const res = await axios.get("http://localhost:8080/api/messages", {
        params: { bookingId, lastId },
      });

      if (res.data && res.data.length > 0) {
        setMessages((prev) => {
          const existingIds = new Set(prev.map((m) => m.id));
          const newMsgs = res.data.filter((m) => !existingIds.has(m.id));
          return [...prev, ...newMsgs];
        });
        setLastId(res.data[res.data.length - 1].id);
      }
    } catch (err) {
      console.error("❌ Lỗi tải tin nhắn:", err);
    }
  };

  // Polling 2s/lần
  useEffect(() => {
    fetchMessages(); // gọi ngay lần đầu
    const interval = setInterval(fetchMessages, 2000);
    return () => clearInterval(interval);
  }, [bookingId, lastId]);

  // Auto scroll xuống cuối
  useEffect(() => {
    if (chatBodyRef.current) {
      chatBodyRef.current.scrollTop = chatBodyRef.current.scrollHeight;
    }
  }, [messages]);

  // Gửi tin nhắn
  const handleSend = async () => {
    if (input.trim() === "" || !bookingId) return;

    try {
      await axios.post("http://localhost:8080/api/messages", {
        bookingId,
        sender: currentRole === "Customer" ? "Khách hàng" : "Tư vấn viên",
        content: input,
      });
      setInput("");
    } catch (err) {
      console.error("❌ Lỗi gửi tin nhắn:", err);
    }
  };

  return (
    <div className="messages-container">
      <div className="chat-header">
        <h3>Phòng chat: {bookingId}</h3>
      </div>

      <div className="chat-body" ref={chatBodyRef}>
        {messages.map((msg) => (
          <div
            key={msg.id}
            className={`chat-message ${
              (msg.sender === "Khách hàng" && currentRole === "Customer") ||
              (msg.sender === "Tư vấn viên" && currentRole === "Consultant")
                ? "sent"
                : "received"
            }`}
          >
            <div className="bubble">
              <strong>{msg.sender}: </strong>
              {msg.content}
            </div>
          </div>
        ))}
      </div>

      <div className="chat-input">
        <input
          type="text"
          placeholder="Nhập tin nhắn..."
          value={input}
          onChange={(e) => setInput(e.target.value)}
          onKeyDown={(e) => e.key === "Enter" && handleSend()}
        />
        <button onClick={handleSend}>Gửi</button>
      </div>
    </div>
  );
};

export default Messages;
