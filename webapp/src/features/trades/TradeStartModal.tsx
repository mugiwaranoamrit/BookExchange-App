import { useState } from "react";
import { proposeTrade } from "../../api/trade";

type Props = {
  requestedBookIds: number[];
  myBookIds?: number[];
  onClose: () => void;
  onCreated: (tradeId: number) => void;
};

export default function TradeStartModal({
  requestedBookIds,
  myBookIds,
  onClose,
  onCreated,
}: Props) {
  const [offered, setOffered] = useState<number[]>([]);
  const [requested, setRequested] = useState<number[]>(requestedBookIds ?? []);
  const [note, setNote] = useState("");
  const [busy, setBusy] = useState(false);
  const [err, setErr] = useState<string | null>(null);

  const toggleOffered = (id: number) =>
    setOffered((prev) => (prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id]));

  async function submit() {
    setErr(null);
    setBusy(true);
    try {
      const resp = await proposeTrade(offered, requested, note.trim() || undefined);


      onCreated(resp.id);
    } catch (e: any) {
      setErr(e?.message || "Failed to create trade.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
      <div className="w-[680px] max-w-[95vw] rounded-lg bg-white p-4 shadow-xl">
        <div className="mb-3 flex items-center justify-between">
          <h2 className="text-lg font-semibold">Start a Trade</h2>
          <button
            onClick={onClose}
            aria-label="close"
            className="text-gray-500 hover:text-gray-700"
          >
            ✕
          </button>
        </div>

        <div className="grid gap-3">
          {/* Requested */}
          <div>
            <label className="mb-1 block text-sm font-medium">Requested book IDs</label>
            <input
              className="w-full rounded border px-3 py-2"
              value={requested.join(",")}
              onChange={(e) => {
                const ids = e.currentTarget.value
                  .split(",")
                  .map((s) => parseInt(s.trim(), 10))
                  .filter((n) => !Number.isNaN(n));
                setRequested(ids);
              }}
              placeholder="e.g. 205,206"
            />
            <p className="mt-1 text-xs text-gray-500">
              Books you want. Pre-filled with the current book.
            </p>
          </div>

          {/* Offered */}
          <div>
            <label className="mb-1 block text-sm font-medium">Offer your books</label>

            {myBookIds && myBookIds.length > 0 ? (
              <div className="flex flex-wrap gap-2">
                {myBookIds.map((id) => (
                  <button
                    key={id}
                    type="button"
                    onClick={() => toggleOffered(id)}
                    className={`rounded border px-3 py-1 text-sm ${
                      offered.includes(id) ? "bg-blue-600 text-white" : "bg-white"
                    }`}
                  >
                    #{id}
                  </button>
                ))}
              </div>
            ) : (
              <input
                className="w-full rounded border px-3 py-2"
                placeholder="Type your book IDs, e.g. 101,102"
                onChange={(e) => {
                  const ids = e.currentTarget.value
                    .split(",")
                    .map((s) => parseInt(s.trim(), 10))
                    .filter((n) => !Number.isNaN(n));
                  setOffered(ids);
                }}
              />
            )}

            <p className="mt-1 text-xs text-gray-500">
              Pick above or type a comma-separated list.
            </p>
          </div>

          {/* Note */}
          <div>
            <label className="mb-1 block text-sm font-medium">Note (optional)</label>
            <input
              className="w-full rounded border px-3 py-2"
              value={note}
              onChange={(e) => setNote(e.currentTarget.value)}
              placeholder="Any message to the other user…"
            />
          </div>

          {err && (
            <div className="rounded border border-red-200 bg-red-50 p-2 text-sm text-red-700">
              {err}
            </div>
          )}
        </div>

        <div className="mt-4 flex justify-end gap-2">
          <button className="rounded border px-4 py-2" onClick={onClose} disabled={busy}>
            Cancel
          </button>
          <button
            className="rounded bg-blue-600 px-4 py-2 text-white disabled:opacity-50"
            onClick={submit}
            disabled={busy || offered.length === 0 || requested.length === 0}
          >
            {busy ? "Creating…" : "Create trade"}
          </button>
        </div>
      </div>
    </div>
  );
}
