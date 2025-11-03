import { useEffect, useRef, useState, useCallback } from "react";
import { createStompClient } from "../../api/stompClient";
import { type Message, sendMessage } from "../../api/messaging";
import { useAuth } from "../../auth/AuthProvider";

export function useThreadWs(threadId: string) {
  const { token } = useAuth();
  const [messages, setMessages] = useState<Message[]>([]);
  const clientRef = useRef<ReturnType<typeof createStompClient> | null>(null);
  const subRef = useRef<{ unsubscribe: () => void } | null>(null);
  const seenRef = useRef<Set<string>>(new Set());

  useEffect(() => {
    if (!token) return;

    const client = createStompClient(token);
    client.onConnect = () => {
      subRef.current = client.subscribe(`/topic/threads/${threadId}`, (frame) => {
        const msg = JSON.parse(frame.body) as Message;
        if (!seenRef.current.has(msg.id)) {
          seenRef.current.add(msg.id);
          setMessages((prev) => [...prev, msg]);
        }
      });
    };
    client.activate();
    clientRef.current = client;

    return () => {
      try { subRef.current?.unsubscribe(); } catch {}
      try { client.deactivate(); } catch {}
      subRef.current = null;
      clientRef.current = null;
      seenRef.current.clear();
    };
  }, [threadId, token]);

  const send = useCallback(async (content: string) => {
    const msg = await sendMessage(threadId, content); // persisted + server will broadcast
    if (!seenRef.current.has(msg.id)) {
      seenRef.current.add(msg.id);
      setMessages((prev) => [...prev, msg]); 
    }
  }, [threadId]);

  const resetLocal = useCallback(() => {
    seenRef.current.clear();
    setMessages([]);
  }, []);

  return { messages, send, resetLocal };
}
