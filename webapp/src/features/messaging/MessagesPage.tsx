import { useEffect, useState } from "react";
import { listThreads, listMessages, markRead, type ThreadSummary } from "../../api/messaging";
import { Link, useNavigate } from "react-router-dom";

export default function MessagesPage() {
  const [threads, setThreads] = useState<ThreadSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    (async () => {
      setLoading(true);
      const res = await listThreads(0, 100);
      setThreads(res.content);
      setLoading(false);
    })();
  }, []);

  return (
    <div className="max-w-6xl mx-auto p-4">
      <h1 className="text-2xl font-semibold mb-4">Messages</h1>
      {loading ? <div>Loading…</div> : (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <div className="md:col-span-1 space-y-2">
            {threads.map(t => (
              <div key={t.threadId} className="border rounded-xl p-3 hover:bg-gray-50 flex items-center justify-between">
                <div>
                  <div className="text-sm text-gray-500">Exchange: {t.exchangeId.substring(0,8)}…</div>
                  <div className="text-base">{t.lastMessageSnippet || "No messages yet"}</div>
                  {t.lastMessageAt && <div className="text-xs text-gray-400">{new Date(t.lastMessageAt).toLocaleString()}</div>}
                </div>
                <div className="flex items-center gap-2">
                  {t.unreadCount > 0 && <span className="bg-blue-600 text-white text-xs rounded-full px-2 py-0.5">{t.unreadCount}</span>}
                  <button
                    className="text-sm px-3 py-1 rounded-lg border"
                    onClick={() => navigate(`/messages/${t.threadId}`)}
                  >Open</button>
                </div>
              </div>
            ))}
            {threads.length === 0 && <div className="text-gray-500">No threads yet.</div>}
          </div>

          <div className="md:col-span-2 p-6 rounded-xl border text-gray-500">
            Select a thread to view messages.
          </div>
        </div>
      )}
    </div>
  );
}
