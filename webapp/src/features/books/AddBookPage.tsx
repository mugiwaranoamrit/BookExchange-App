// src/features/books/AddBookPage.tsx
import { useState } from "react";
import { createBook, uploadBookCover } from "../../api/book";
import { useNavigate } from "react-router-dom";
import { useQueryClient } from "@tanstack/react-query";

export default function AddBookPage() {
  const nav = useNavigate();
  const qc = useQueryClient();
  const [err, setErr] = useState<string>();
  const [title, setTitle] = useState("");
  const [author, setAuthor] = useState("");
  const [isbn, setIsbn] = useState("");
  const [bookCondition, setBookCondition] = useState("NEW");
  const [bookValue, setBookValue] = useState(1);
  const [description, setDescription] = useState("");
  const [file, setFile] = useState<File | null>(null);
  const [submitting, setSubmitting] = useState(false);

  const onSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setErr(undefined);
    setSubmitting(true);
    try {
      const created = await createBook({
        title,
        author: author || undefined,
        isbn: isbn || undefined,
        bookCondition,
        bookValue: Number(bookValue),
        description: description || undefined,
      });

      if (!created.id) throw new Error("Created but no id returned");

      if (file) await uploadBookCover(created.id, file);

      // refresh lists
      await Promise.all([
        qc.invalidateQueries({ queryKey: ["books", "browse"] }),
        qc.invalidateQueries({ queryKey: ["books", "mine"] }),
      ]);

      nav("/my-books");
    } catch (ex: any) {
      setErr(ex?.message ?? ex?.response?.data?.message ?? "Failed to create book");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="p-6 space-y-4 max-w-3xl">
      <h1 className="text-2xl font-semibold">Add a book</h1>
      {err && <div className="rounded border border-red-200 bg-red-50 text-red-700 p-3">{err}</div>}

      <form className="space-y-3" onSubmit={onSubmit}>
        <div>
          <label className="block text-sm font-medium">Title</label>
          <input className="w-full border rounded px-3 py-2" value={title} onChange={(e) => setTitle(e.target.value)} required />
        </div>

        <div className="grid md:grid-cols-2 gap-3">
          <div>
            <label className="block text-sm font-medium">Author</label>
            <input className="w-full border rounded px-3 py-2" value={author} onChange={(e) => setAuthor(e.target.value)} />
          </div>
          <div>
            <label className="block text-sm font-medium">ISBN</label>
            <input className="w-full border rounded px-3 py-2" value={isbn} onChange={(e) => setIsbn(e.target.value)} />
          </div>
        </div>

        <div className="grid md:grid-cols-2 gap-3">
          <div>
            <label className="block text-sm font-medium">Condition</label>
            <select className="w-full border rounded px-3 py-2" value={bookCondition} onChange={(e) => setBookCondition(e.target.value)}>
              <option value="NEW">NEW</option>
              <option value="GOOD">GOOD</option>
              <option value="FAIR">FAIR</option>
              <option value="POOR">POOR</option>
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium">Value (1–4)</label>
            <input
              type="number"
              min={1}
              max={4}
              className="w-full border rounded px-3 py-2"
              value={bookValue}
              onChange={(e) => setBookValue(Number(e.target.value))}
              required
            />
          </div>
        </div>

        <div>
          <label className="block text-sm font-medium">Description</label>
          <textarea className="w-full border rounded px-3 py-2" rows={4} value={description} onChange={(e) => setDescription(e.target.value)} />
        </div>

        <div>
          <label className="block text-sm font-medium">Cover image (optional)</label>
          <input type="file" accept="image/*" onChange={(e) => setFile(e.target.files?.[0] ?? null)} />
          <p className="text-xs text-gray-500">PNG or JPEG, up to ~5MB.</p>
        </div>

        <button disabled={submitting} className="px-4 py-2 rounded bg-indigo-600 text-white disabled:opacity-60">
          {submitting ? "Creating..." : "Create"}
        </button>
      </form>
    </div>
  );
}
