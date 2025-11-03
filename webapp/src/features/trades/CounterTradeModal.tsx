import { useState, useMemo } from "react";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { counterTrade, type TradeResponse } from "../../api/trade";

type Props = {
  trade: TradeResponse;
  myId: string;
  onClose: () => void;
};

export function CounterTradeModal({ trade, myId, onClose }: Props) {
  const qc = useQueryClient();

  const mine = useMemo(
    () => trade.offeredBookIds.filter(() => true)
      .concat(trade.requestedBookIds.filter(() => true)), // build from both sides
    [trade]
  );

  // Split current trade by owner relative to me
  const myCurrent = {
    offered: trade.offeredBookIds.filter(() => true), // raw lists already separated by side
    requested: trade.requestedBookIds.filter(() => true)
  };


  const initialOffered = (isMine: boolean, ids: number[]) => ids;
  const initialRequested = (isMine: boolean, ids: number[]) => ids;

  const isProposer = trade.proposerId === myId;
  const myOfferedNow = isProposer ? trade.offeredBookIds : trade.requestedBookIds;
  const otherRequestedNow = isProposer ? trade.requestedBookIds : trade.offeredBookIds;

  const [offered, setOffered] = useState<number[]>(initialOffered(true, myOfferedNow));
  const [requested, setRequested] = useState<number[]>(initialRequested(false, otherRequestedNow));
  const [note, setNote] = useState("");

  const mut = useMutation({
    mutationFn: () => counterTrade(trade.id, offered, requested, note.trim()),
    onSuccess: async () => {
      await Promise.all([
        qc.invalidateQueries({ queryKey: ["trade", trade.id] }),
        qc.invalidateQueries({ queryKey: ["my-trades"] }),
      ]);
      onClose();
    },
  });

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
      <div className="w-[680px] max-w-[95vw] rounded-lg bg-white p-4 shadow-xl">
        <div className="mb-3 flex items-center justify-between">
          <h2 className="text-lg font-semibold">Counter trade</h2>
          <button onClick={onClose} aria-label="close" className="text-gray-500 hover:text-gray-700">✕</button>
        </div>

        <div className="grid gap-3">
          <div>
            <label className="mb-1 block text-sm font-medium">Offer your books</label>
            <input
              className="w-full rounded border px-3 py-2"
              value={offered.join(",")}
              onChange={(e) =>
                setOffered(
                  e.currentTarget.value
                    .split(",")
                    .map((s) => parseInt(s.trim(), 10))
                    .filter((n) => !isNaN(n))
                )
              }
              placeholder="Comma-separated IDs"
            />
            <p className="mt-1 text-xs text-gray-500">Books you are offering in the counter.</p>
          </div>

          <div>
            <label className="mb-1 block text-sm font-medium">Request their books</label>
            <input
              className="w-full rounded border px-3 py-2"
              value={requested.join(",")}
              onChange={(e) =>
                setRequested(
                  e.currentTarget.value
                    .split(",")
                    .map((s) => parseInt(s.trim(), 10))
                    .filter((n) => !isNaN(n))
                )
              }
              placeholder="Comma-separated IDs"
            />
            <p className="mt-1 text-xs text-gray-500">Books you want from the other party.</p>
          </div>

          <div>
            <label className="mb-1 block text-sm font-medium">Note (optional)</label>
            <input
              className="w-full rounded border px-3 py-2"
              value={note}
              onChange={(e) => setNote(e.currentTarget.value)}
              placeholder="Any message…"
            />
          </div>
        </div>

        <div className="mt-4 flex justify-end gap-2">
          <button className="rounded border px-4 py-2" onClick={onClose} disabled={mut.isPending}>Cancel</button>
          <button
            className="rounded bg-blue-600 px-4 py-2 text-white disabled:opacity-50"
            onClick={() => mut.mutate()}
            disabled={mut.isPending || offered.length === 0 || requested.length === 0}
          >
            {mut.isPending ? "Sending…" : "Send counter"}
          </button>
        </div>
      </div>
    </div>
  );
}
