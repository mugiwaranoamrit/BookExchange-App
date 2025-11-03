import { useQuery } from "@tanstack/react-query";
import { itemsOf, listBooks, type Book, type Page } from "../../api/book";
import { useMemo, useState } from "react";
import BookCard from "./BookCard";

export default function BrowseBooksPage() {
  const [q, setQ] = useState("");
  const debouncedQ = useMemo(() => q.trim(), [q]);

  const query = useQuery<Page<Book>, Error>({
    queryKey: ["books", { q: debouncedQ, page: 0 }],
    queryFn: () => listBooks({ q: debouncedQ, page: 0, size: 20 }),
    placeholderData: (prev) => prev,
  });

  const books = itemsOf(query.data);

  return (
    <div className="p-6 space-y-4">
      <h1 className="text-2xl font-semibold">Browse books</h1>
      <input
        placeholder="Search title / author / ISBN"
        className="w-full border rounded px-3 py-2"
        value={q}
        onChange={(e) => setQ(e.target.value)}
      />
      {query.isError ? (
        <div className="text-red-600">Could not load books.</div>
      ) : query.isLoading ? (
        <div>Loading…</div>
      ) : (
        <ul className="grid gap-4 md:grid-cols-3">
          {books.map((b, i) => (
            <li key={b.id ?? `${b.title}-${i}`}>
              <BookCard book={b} />
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
