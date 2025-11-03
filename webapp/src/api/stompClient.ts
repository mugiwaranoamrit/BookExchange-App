import { Client } from "@stomp/stompjs";

export function createStompClient(token: string) {
  const base = (import.meta.env.VITE_API_BASE as string) || window.location.origin;
  const u = new URL(base);
  u.protocol = u.protocol === "https:" ? "wss:" : "ws:";
  u.pathname = (u.pathname.replace(/\/$/, "")) + "/ws";

  return new Client({
    brokerURL: u.toString(),
    connectHeaders: { Authorization: `Bearer ${token}` },
    reconnectDelay: 3000,
    heartbeatIncoming: 10000,
    heartbeatOutgoing: 10000,
    debug: () => {}
  });
}
