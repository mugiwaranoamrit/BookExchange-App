import { useParams, useNavigate } from "react-router-dom";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { getBook, updateBook, uploadBookCover } from "../../api/book";
import { useState } from "react";

export default function EditBookPage() {
  const { id } = useParams<{ id: string }>();
  const bookId = Number(id);
  const nav = useNavigate();
  const qc = useQueryClient();

  const q = useQuery({
    queryKey: ["book", bookId],
    queryFn: () => getBook(bookId),
    enabled: Number.isFinite(bookId) && bookId > 0,
  });

  const [file, setFile] = useState<File | null>(null);
  const [err, setErr] = useState<string>();

  const mut = useMutation({
    mutationFn: async (payload: {
      title?: string;
      author?: string;
      isbn?: string;
      bookCondition?: string;
      bookValue?: number;
      description?: string;
    }) => {
      const updated = await updateBook(bookId, payload);   // normalized
      if (file) await uploadBookCover(bookId, file);
      return updated;
    },
    onSuccess: async (updated) => {
      // update detail cache instantly, then refresh lists
      qc.setQueryData(["book", bookId], updated);
      await Promise.all([
        qc.invalidateQueries({ queryKey: ["my-books"] }),
        qc.invalidateQueries({ queryKey: ["books"] }),
      ]);
      nav(`/books/${bookId}`);
    },
    onError: (e: any) => setErr(e?.message ?? "Failed to update"),
  });

  if (q.isLoading) return <div className="p-6">Loading…</div>;
  if (!q.data) return <div className="p-6">Not found.</div>;
  const b = q.data;

  const onSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setErr(undefined);

    const form = new FormData(e.target as HTMLFormElement);
    const valRaw = String(form.get("bookValue") ?? "").trim();
    const val = valRaw === "" ? undefined : Number(valRaw);

    const payload = {
      title: String(form.get("title") ?? ""),
      author: String(form.get("author") ?? ""),
      isbn: String(form.get("isbn") ?? ""),
      bookCondition: String(form.get("bookCondition") ?? ""),
      bookValue: val, // undefined if empty
      description: String(form.get("description") ?? ""),
    };

    mut.mutate(payload);
  };

  return (
    <div className="p-6 space-y-4 max-w-3xl">
      <h1 className="text-2xl font-semibold">Edit book</h1>

      {err && (
        <div className="rounded border border-red-200 bg-red-50 text-red-700 p-3">
          {err}
        </div>
      )}

      <form className="space-y-3" onSubmit={onSubmit}>
        <div>
          <label className="block text-sm font-medium">Title</label>
          <input
            name="title"
            className="w-full border rounded px-3 py-2"
            defaultValue={b.title}
            required
          />
        </div>

        <div className="grid md:grid-cols-2 gap-3">
          <div>
            <label className="block text-sm font-medium">Author</label>
            <input
              name="author"
              className="w-full border rounded px-3 py-2"
              defaultValue={b.author || ""}
            />
          </div>
          <div>
            <label className="block text-sm font-medium">ISBN</label>
            <input
              name="isbn"
              className="w-full border rounded px-3 py-2"
              defaultValue={b.isbn || ""}
            />
          </div>
        </div>

        <div className="grid md:grid-cols-2 gap-3">
          <div>
            <label className="block text-sm font-medium">Condition</label>
            <select
              name="bookCondition"
              className="w-full border rounded px-3 py-2"
              defaultValue={b.bookCondition || "GOOD"}
            >
              <option value="NEW">NEW</option>
              <option value="GOOD">GOOD</option>
              <option value="FAIR">FAIR</option>
              <option value="POOR">POOR</option>
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium">Value (1–4)</label>
            <input
              name="bookValue"
              type="number"
              min={1}
              max={4}
              className="w-full border rounded px-3 py-2"
              defaultValue={b.bookValue ?? 1}
            />
          </div>
        </div>

        <div>
          <label className="block text-sm font-medium">Description</label>
          <textarea
            name="description"
            className="w-full border rounded px-3 py-2"
            rows={4}
            defaultValue={b.description || ""}
          />
        </div>

        <div>
          <label className="block text-sm font-medium">Replace cover (optional)</label>
          <input
            type="file"
            accept="image/*"
            onChange={(e) => setFile(e.target.files?.[0] ?? null)}
          />
        </div>

        <div className="flex gap-2">
          <button
            className="px-4 py-2 rounded bg-indigo-600 text-white"
            disabled={mut.isPending}
          >
            {mut.isPending ? "Saving…" : "Save"}
          </button>
          <button
            type="button"
            className="px-4 py-2 rounded bg-gray-100"
            onClick={() => nav(-1)}
          >
            Cancel
          </button>
        </div>
      </form>
    </div>
  );
}
