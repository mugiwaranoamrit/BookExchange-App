import { useCallback, useEffect, useRef, useState } from "react";
import {
  listMessages,
  getThread,
  markRead,
  sendMessage as sendHttp,
  type Message,
} from "../../api/messaging";
import { useParams } from "react-router-dom";
import { useThreadWs } from "../messaging/hooks";
import { useAuth } from "../../auth/AuthProvider";

export default function ThreadChatPage() {
  const { threadId = "" } = useParams();
  const { userId } = useAuth();

  const [initial, setInitial] = useState<Message[]>([]);
  const [meta, setMeta] = useState<{ exchangeId: string; participants: string[] }>();
  const [text, setText] = useState("");

  const bottomRef = useRef<HTMLDivElement>(null);

  // WebSocket hook (may be partially implemented in your setup)
  const { send: wsSend, messages: liveMessages, resetLocal } = useThreadWs(threadId);

  // ---- guards to stop storms / double mounts ----
  const initForThreadRef = useRef<string | null>(null);
  const loadingRef = useRef(false);

  // Make send stable and resilient (WS -> fallback to HTTP)
  const send = useCallback(
    async (content: string) => {
      if (!threadId) return;
      try {
        if (typeof wsSend === "function") {
          await wsSend(content);
        } else {
          // WS not ready/implemented
          await sendHttp(threadId, content);
        }
      } catch {
        // WS threw "Function not implemented" or failed -> HTTP fallback
        await sendHttp(threadId, content);
      }
    },
    [threadId, wsSend]
  );

  useEffect(() => {
    if (!threadId) return;

    // Ensure we run once per threadId, even under StrictMode
    if (initForThreadRef.current === threadId) return;
    initForThreadRef.current = threadId;

    resetLocal?.(); // drop any previous thread’s live buffer

    (async () => {
      if (loadingRef.current) return;
      loadingRef.current = true;
      try {
        const t = await getThread(threadId);
        setMeta({ exchangeId: t.exchangeId, participants: t.participants });

        const page = await listMessages(threadId, 0, 100);
        setInitial(page.content);

        // mark everything as read (server uses "now" when body is absent)
        await markRead(threadId);

        // gentle scroll after DOM paints
        setTimeout(() => bottomRef.current?.scrollIntoView({ behavior: "smooth" }), 60);
      } finally {
        loadingRef.current = false;
      }
    })();

    // cleanup when leaving this thread
    return () => {
      // allow re-init if user returns to this same id later
      initForThreadRef.current = null;
    };
    // NOTE: we intentionally only depend on threadId.
    // resetLocal is optional and may be unstable in identity; calling it directly is fine.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [threadId]);

  const all = [...initial, ...(liveMessages ?? [])];

  return (
    <div className="max-w-4xl mx-auto p-4">
      <div className="mb-3">
        <h2 className="text-xl font-semibold">Chat</h2>
        {meta && (
          <div className="text-sm text-gray-500">
            Exchange: {meta.exchangeId} • Participants: {meta.participants.join(", ")}
          </div>
        )}
      </div>

      <div className="border rounded-xl h-[60vh] overflow-y-auto p-3 space-y-2">
        {all.map((m) => {
          const mine = m.senderUserId === userId;
          return (
            <div
              key={m.id}
              className={`max-w-[70%] px-3 py-2 rounded-2xl ${
                mine ? "bg-blue-600 text-white ml-auto" : "bg-gray-100"
              }`}
            >
              <div className="text-sm whitespace-pre-wrap">{m.content}</div>
              <div className="text-[10px] opacity-80 mt-1">
                {new Date(m.createdAt).toLocaleTimeString()}
              </div>
            </div>
          );
        })}
        <div ref={bottomRef} />
      </div>

      <form
        className="mt-3 flex gap-2"
        onSubmit={async (e) => {
          e.preventDefault();
          const v = text.trim();
          if (!v) return;
          setText("");
          await send(v); // WS if available, else HTTP
          setTimeout(() => bottomRef.current?.scrollIntoView({ behavior: "smooth" }), 40);
        }}
      >
        <input
          className="flex-1 border rounded-xl px-3 py-2"
          maxLength={2000}
          value={text}
          onChange={(e) => setText(e.target.value)}
          placeholder="Type a message…"
        />
        <button className="px-4 py-2 rounded-xl bg-blue-600 text-white">Send</button>
      </form>
    </div>
  );
}
