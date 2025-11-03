import { useEffect, useMemo, useState } from "react";
import { useQuery, useQueryClient } from "@tanstack/react-query";
import { Link, useNavigate, useParams } from "react-router-dom";
import {
  acceptTrade,
  cancelTrade,
  completeTrade,
  counterTrade,
  getTrade,
  type TradeStatus,
} from "../../api/trade";
import TradeStatusBadge from "../../components/TradeStatusBadge";
import { useAuthCtx } from "../../auth/AuthProvider";

// NEW: messaging API
import { ensureThread } from "../../api/messaging";

export default function TradeDetailPage() {
  const { id } = useParams();
  const tradeId = Number(id);
  const qc = useQueryClient();
  const navigate = useNavigate(); // NEW

  // Prefer stable KC subject as our user id, fall back to username
  const { sub: kcSub, username } = useAuthCtx();
  const userId = kcSub ?? username ?? "";

  // --- data
  const q = useQuery({
    queryKey: ["trade", tradeId],
    queryFn: () => getTrade(tradeId),
    enabled: Number.isFinite(tradeId),
  });

  const [busy, setBusy] = useState(false);
  const [err, setErr] = useState<string | null>(null);
  const [offered, setOffered] = useState("");
  const [requested, setRequested] = useState("");
  const [note, setNote] = useState("");

  const t = q.data;
  const status = (t?.status ?? "PROPOSED") as TradeStatus;
  const isTerminal = status === "CANCELLED" || status === "COMPLETED";

  const meProposer = !!(t && userId && t.proposerId === userId);
  const meResponder = !!(t && userId && t.responderId === userId);

  // who can do what
  const canAccept =
    !isTerminal &&
    ((status === "PROPOSED" && meResponder) ||
      (status === "COUNTERED" && meProposer));

  const canCounter = !isTerminal && status !== "ACCEPTED" && (meResponder || meProposer);
  const canCancel  = !isTerminal && (meResponder || meProposer);
  const canComplete = status === "ACCEPTED" && (meResponder || meProposer);

  // default fill for counter fields: show "what I offer" vs "what I want"
  const defaults = useMemo(() => {
    if (!t) return { offered: "", requested: "" };
    const swap = meResponder && (status === "PROPOSED" || status === "COUNTERED");
    return swap
      ? {
          offered: (t.requestedBookIds ?? []).join(","),
          requested: (t.offeredBookIds ?? []).join(","),
        }
      : {
          offered: (t.offeredBookIds ?? []).join(","),
          requested: (t.requestedBookIds ?? []).join(","),
        };
  }, [t?.id, status, meResponder]);

  useEffect(() => {
    setOffered(defaults.offered);
    setRequested(defaults.requested);
  }, [defaults.offered, defaults.requested]);

  useEffect(() => {
    setNote(t?.note ?? "");
  }, [t?.id]);

  const proposerLabel = useMemo(() => {
    if (!t) return "";
    const name = t.proposerUsername ?? t.proposerId;
    return meProposer ? `${name} (you)` : name;
  }, [t?.proposerUsername, t?.proposerId, meProposer]);

  const responderLabel = useMemo(() => {
    if (!t) return "";
    const name = t.responderUsername ?? t.responderId;
    return meResponder ? `${name} (you)` : name;
  }, [t?.responderUsername, t?.responderId, meResponder]);

  function parseIds(value: string): number[] {
    return value
      .split(",")
      .map((s) => parseInt(s.trim(), 10))
      .filter((n) => Number.isFinite(n));
  }

  async function run(fn: () => Promise<any>) {
    setErr(null);
    setBusy(true);
    try {
      await fn();
      // refresh detail + all list variants
      await Promise.all([
        qc.invalidateQueries({ queryKey: ["trade", tradeId] }),
        qc.invalidateQueries({ queryKey: ["trades"] }), // will catch any tabs/pages
      ]);
    } catch (e: any) {
      setErr(e?.message || "Action failed.");
    } finally {
      setBusy(false);
    }
  }

  //  open chat handler
  async function openChat() {
  setErr(null);
  setBusy(true);
  try {
    // send participants as fallback if trade-service cannot be reached
    const participants = (t?.proposerId && t?.responderId)
      ? [t.proposerId, t.responderId]
      : undefined;

    const resp = await ensureThread(String(t?.id), participants);

    // after ensuring the thread, go to Messages
    navigate(`/messages/${resp.threadId}`);
  } catch (e: any) {
    setErr(e?.response?.data?.message || e?.message || "Failed to open chat.");
  } finally {
    setBusy(false);
  }
}

  if (q.isLoading) return <div className="p-6">Loading…</div>;
  if (q.isError || !t)   return <div className="p-6 text-red-600">Could not load trade.</div>;

  return (
    <div className="mx-auto max-w-4xl p-6">
      <div className="mb-3 flex items-center justify-between">
        <h1 className="text-2xl font-semibold">Trade #{t.id}</h1>
        <Link to="/trades" className="text-sm underline">Back to list</Link>
      </div>

      {err && (
        <div className="mb-3 rounded border border-red-200 bg-red-50 p-2 text-sm text-red-700">
          {err}
        </div>
      )}

      <div className="rounded border p-3">
        <div className="mb-1 flex items-center justify-between">
          <div className="font-medium">Status</div>
          <TradeStatusBadge status={status} />
        </div>
        <div className="text-sm text-gray-700">
          <div><span className="font-medium">Proposer:</span> {proposerLabel}</div>
          <div><span className="font-medium">Responder:</span> {responderLabel}</div>
          <div className="mt-1"><span className="font-medium">Offered:</span> {t.offeredBookIds.join(", ")}</div>
          <div><span className="font-medium">Requested:</span> {t.requestedBookIds.join(", ")}</div>
          {t.note && <div className="mt-1"><span className="font-medium">Note:</span> {t.note}</div>}
        </div>
      </div>

      {(meProposer || meResponder) && !isTerminal && (
        <div className="mt-4 grid gap-3">
          {/* NEW: quick chat card */}
          <div className="rounded border p-3 flex items-center justify-between">
            <div className="text-sm">
              <div className="font-medium">Conversation</div>
              <div className="text-gray-600">Chat with the other party about this trade.</div>
            </div>
            <button
              className="rounded bg-blue-600 px-4 py-2 text-white disabled:opacity-50"
              disabled={busy}
              onClick={openChat}
            >
              {busy ? "Opening…" : "Open chat"}
            </button>
          </div>

          <div className="rounded border p-3">
            <div className="mb-2 font-medium">Counter offer</div>
            <div className="grid gap-2">
              <input
                className="rounded border px-3 py-2"
                placeholder="Your offered book IDs (e.g. 101,102)"
                value={offered}
                onChange={(e) => setOffered(e.currentTarget.value)}
              />
              <input
                className="rounded border px-3 py-2"
                placeholder="Requested book IDs (e.g. 205)"
                value={requested}
                onChange={(e) => setRequested(e.currentTarget.value)}
              />
              <input
                className="rounded border px-3 py-2"
                placeholder="Note (optional)"
                value={note}
                onChange={(e) => setNote(e.currentTarget.value)}
              />

              {canCounter && (
                <button
                  className="w-fit rounded bg-amber-600 px-4 py-2 text-white disabled:opacity-50"
                  disabled={busy || !offered || !requested}
                  onClick={() =>
                    run(() =>
                      counterTrade(
                        t.id,
                        parseIds(offered),
                        parseIds(requested),
                        note.trim()
                      )
                    )
                  }
                >
                  {busy ? "Working…" : "Send counter"}
                </button>
              )}
            </div>
          </div>

          <div className="flex flex-wrap gap-2">
            {canAccept && (
              <button
                className="rounded bg-green-600 px-4 py-2 text-white disabled:opacity-50"
                disabled={busy}
                onClick={() => run(() => acceptTrade(t.id))}
              >
                {busy ? "Working…" : "Accept"}
              </button>
            )}

            {canCancel && (
              <button
                className="rounded bg-red-600 px-4 py-2 text-white disabled:opacity-50"
                disabled={busy}
                onClick={() => run(() => cancelTrade(t.id))}
              >
                {busy ? "Working…" : "Cancel"}
              </button>
            )}

            {canComplete && (
              <button
                className="rounded bg-blue-600 px-4 py-2 text-white disabled:opacity-50"
                disabled={busy}
                onClick={() => run(() => completeTrade(t.id))}
              >
                {busy ? "Working…" : "Complete (handover done)"}
              </button>
            )}
          </div>
        </div>
      )}
    </div>
  );
}


