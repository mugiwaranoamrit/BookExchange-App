import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { listMyBooks, deleteBook } from "../../api/book";
import { itemsOf } from "../../api/book";
import BookCard from "./BookCard";
import { Link } from "react-router-dom";

export default function MyBooksPage() {
  const qc = useQueryClient();
  const q = useQuery({ queryKey: ["my-books"], queryFn: () => listMyBooks() });

  const del = useMutation({
    mutationFn: (id: number) => deleteBook(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["my-books"] }),
  });

  return (
    <div className="mx-auto max-w-6xl p-6">
      <div className="flex justify-between items-center mb-4">
        <h1 className="text-2xl font-semibold">My books</h1>
        <Link to="/add-book" className="px-3 py-2 rounded bg-indigo-600 text-white">Add book</Link>
      </div>
      {q.isLoading && <div>Loading…</div>}
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        {itemsOf(q.data).map((b) => (
          <div key={b.id} className="space-y-2">
            <BookCard book={b} />
            <div className="flex gap-2">
              <Link className="text-sm px-2 py-1 rounded bg-gray-100" to={`/books/${b.id}/edit`}>Edit</Link>
              <button className="text-sm px-2 py-1 rounded bg-red-600 text-white" onClick={()=>del.mutate(b.id)} disabled={del.isPending}>
                {del.isPending ? "…" : "Delete"}
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
