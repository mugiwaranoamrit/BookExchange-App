import { useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { Link } from "react-router-dom";
import { getMyTrades, type TradeResponse, type TradeStatus } from "../../api/trade";
import TradeStatusBadge from "../../components/TradeStatusBadge";
import { useAuth } from "../../auth/useAuth";

const ALL: TradeStatus[] = ["PROPOSED","COUNTERED","ACCEPTED","CANCELLED","COMPLETED"];


export default function TradesListPage() {
  // single active tab instead of multi-select
  const [active, setActive] = useState<TradeStatus>("PROPOSED");
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(10);
  const { userId  } = useAuth();

  const q = useQuery({
    queryKey: ["trades", { status: active, page, size }],
    queryFn: () => getMyTrades([active], page, size),
  });

  if (q.isLoading) return <div className="p-6">Loading…</div>;
  if (q.isError || !q.data) return <div className="p-6 text-red-600">Could not load trades.</div>;
  const data = q.data;

  return (
    <div className="mx-auto max-w-5xl p-6">
      <h1 className="mb-4 text-2xl font-semibold">My Trades</h1>

      {/* tabs */}
      <div className="mb-3 flex flex-wrap items-center gap-2">
        {ALL.map((s) => (
          <button
            key={s}
            className={`rounded-full border px-3 py-1 text-sm ${
              active === s ? "bg-blue-600 text-white" : "bg-white"
            }`}
            onClick={() => { setActive(s); setPage(0); }}
          >
            {s}
          </button>
        ))}
        <div className="ml-auto flex items-center gap-2 text-sm">
          <span>Page size</span>
          <select
            value={size}
            onChange={(e) => { setPage(0); setSize(parseInt(e.currentTarget.value, 10)); }}
            className="rounded border px-2 py-1"
          >
            {[5, 10, 20, 50].map((n) => <option key={n} value={n}>{n}</option>)}
          </select>
        </div>
      </div>

      {/* list */}
      <div className="grid gap-3">
        {data.content.map((t: TradeResponse) => {
          const meProposer = !!userId  && t.proposerId === userId ;
          const role = meProposer ? "You are the proposer" : "You are the responder";
          return (
            <Link key={t.id} to={`/trades/${t.id}`} className="block rounded border p-3 hover:bg-gray-50">
              <div className="flex items-center justify-between">
                <div className="font-medium">Trade #{t.id}</div>
                <TradeStatusBadge status={t.status} />
              </div>
              <div className="mt-1 text-sm text-gray-700">
                <span className="font-medium">Proposer:</span> {t.proposerUsername ?? t.proposerId} ·{" "}
                <span className="font-medium">Responder:</span> {t.responderUsername ?? t.responderId}
                <span className="ml-2 text-xs text-gray-500">({role})</span>
              </div>
              <div className="mt-1 text-sm">
                <span className="font-medium">Offered:</span> {t.offeredBookIds.join(", ")} ·{" "}
                <span className="font-medium">Requested:</span> {t.requestedBookIds.join(", ")}
              </div>
            </Link>
          );
        })}
        {data.content.length === 0 && (
          <div className="rounded border p-4 text-sm text-gray-600">No trades in this tab.</div>
        )}
      </div>

      {/* pagination */}
      <div className="mt-4 flex items-center justify-center gap-2">
        <button className="rounded border px-3 py-1" disabled={page <= 0} onClick={() => setPage(p => p - 1)}>
          Prev
        </button>
        <div className="text-sm">Page {data.number + 1} / {Math.max(1, data.totalPages)}</div>
        <button
          className="rounded border px-3 py-1"
          disabled={page >= data.totalPages - 1}
          onClick={() => setPage(p => p + 1)}
        >
          Next
        </button>
      </div>
    </div>
  );
}
