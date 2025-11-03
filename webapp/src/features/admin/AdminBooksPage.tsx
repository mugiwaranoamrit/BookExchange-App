// src/features/admin/AdminBooksPage.tsx
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { listBooks, deleteBook, itemsOf, resolveCoverUrl } from "../../api/book";
import { Link } from "react-router-dom";

export default function AdminBooksPage(){
  const qc = useQueryClient();
  const q = useQuery({ queryKey: ["admin-books"], queryFn: () => listBooks({ size: 100 }) });

  const del = useMutation({
    mutationFn: (id:number) => deleteBook(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["admin-books"] })
  });

  return (
    <div className="mt-4 space-y-3">
      <h2 className="text-lg font-semibold">All books</h2>
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        {itemsOf(q.data).map(b => (
          <div key={b.id} className="border rounded p-3 space-y-2">
            <Link to={`/books/${b.id}`}>
              <img
                src={resolveCoverUrl(b)}  // Resolve cover URL for books
                alt={b.title}
                className="w-full h-40 object-cover rounded"
              />
            </Link>
            <Link to={`/books/${b.id}`} className="font-medium">{b.title}</Link>
            <div className="text-xs text-gray-500">{b.author || "—"}</div>
            <div className="flex gap-2">
              <Link className="text-sm px-2 py-1 rounded bg-gray-100" to={`/books/${b.id}/edit`}>Edit</Link>
              <button className="text-sm px-2 py-1 rounded bg-red-600 text-white"
                      onClick={()=>del.mutate(b.id)}>
                Delete
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
