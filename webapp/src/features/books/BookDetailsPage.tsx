import { useParams, Link, useNavigate } from "react-router-dom";
import { useQuery } from "@tanstack/react-query";
import { getBook, resolveCoverUrl, type Book } from "../../api/book";
import { useState } from "react";
import { useAuth } from "../../auth/useAuth";

import TradeStartModal from "../trades/TradeStartModal";

export default function BookDetailsPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { authenticated, username } = useAuth();
  const [openTrade, setOpenTrade] = useState(false);

  const q = useQuery({
    queryKey: ["book", id],
    queryFn: () => getBook(Number(id)),
    enabled: !!id,
    staleTime: 0,
    refetchOnMount: "always",
  });

  if (q.isLoading) return <div className="p-6">Loading…</div>;
  if (q.isError || !q.data) return <div className="p-6 text-red-600">Could not load book.</div>;

  const b: Book = q.data;
  const coverSrc =
    resolveCoverUrl(b) + (b.updatedAt ? `?v=${new Date(b.updatedAt).getTime()}` : "");
  const val = b.value ?? b.bookValue;
  const cond = b.condition ?? b.bookCondition;

  return (
    <div className="mx-auto max-w-6xl p-6">
      <div className="grid gap-6 md:grid-cols-[300px,1fr]">
        <div className="rounded-lg overflow-hidden border bg-white">
          <img
            src={coverSrc}
            alt={b.title}
            className="w-full h-[420px] object-cover"
            onError={(e) => {
              (e.currentTarget as HTMLImageElement).src =
                "https://placehold.co/600x800?text=No+Cover";
            }}
          />
        </div>

        <div className="space-y-4">
          <div>
            <h1 className="text-3xl font-semibold">{b.title}</h1>
            {b.author && <p className="text-gray-700">{b.author}</p>}
            {b.isbn && <p className="text-sm text-gray-500">ISBN: {b.isbn}</p>}
          </div>

          <div className="flex flex-wrap gap-2">
            <span className="px-2 py-1 rounded bg-gray-100 text-sm">
              Value: {val ?? "—"}
            </span>
            <span className="px-2 py-1 rounded bg-gray-100 text-sm">
              Condition: {cond ?? "—"}
            </span>
          </div>

          {b.description && (
            <div className="prose max-w-none">
              <h3 className="font-medium">Description</h3>
              <p className="whitespace-pre-wrap">{b.description}</p>
            </div>
          )}

          <div className="pt-2 flex items-center gap-2">
            <Link
              to="/books"
              className="inline-block px-4 py-2 rounded bg-indigo-600 text-white hover:bg-indigo-700"
            >
              ← Back to Browse
            </Link>

            {/* NEW: Start Trade button (only if logged in and not the owner) */}
            {authenticated && username !== b.ownerId && (
              <>
                <button
                  className="inline-block px-4 py-2 rounded bg-blue-600 text-white hover:bg-blue-700"
                  onClick={() => setOpenTrade(true)}
                >
                  Start Trade
                </button>
                {openTrade && (
                  <TradeStartModal
                    requestedBookIds={[b.id]}
              
                    onClose={() => setOpenTrade(false)}
                    onCreated={(tradeId: any) => {
                      setOpenTrade(false);
                      navigate(`/trades/${tradeId}`);
                    }}
                  />
                )}
              </>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
