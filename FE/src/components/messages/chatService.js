import SockJS from "sockjs-client";
import Stomp from "stompjs";

let stompClient = null;

export const connectChat = (bookingId, onMessage) => {
  console.log("Opening Web Socket...");
  const socket = new SockJS("http://localhost:8080/ws-chat"); // 🔹 Gọi đúng BE

  stompClient = Stomp.over(socket);

  stompClient.connect({}, () => {
    console.log(">>> CONNECTED");
    stompClient.subscribe(`/topic/${bookingId}`, (msg) => {
      onMessage(JSON.parse(msg.body));
    });
  });
};

export const disconnectChat = () => {
  if (stompClient && stompClient.connected) {
    stompClient.disconnect(() => console.log(">>> DISCONNECTED"));
  }
};

export const sendMessage = (bookingId, sender, content) => {
  if (stompClient && stompClient.connected) {
    stompClient.send(
      "/app/chat.send",
      {},
      JSON.stringify({ bookingId, sender, content })
    );
  }
};
