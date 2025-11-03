import type { TradeStatus } from "../api/trade";

export default function TradeStatusBadge({ status }: { status: TradeStatus }) {
  const color =
    status === "PROPOSED"  ? "bg-sky-100 text-sky-900" :
    status === "COUNTERED" ? "bg-amber-100 text-amber-900" :
    status === "ACCEPTED"  ? "bg-emerald-100 text-emerald-900" :
    status === "COMPLETED" ? "bg-blue-100 text-blue-900" :
                             "bg-gray-100 text-gray-900";
  return (
    <span className={`rounded px-2 py-0.5 text-xs font-medium ${color}`}>{status}</span>
  );
}
