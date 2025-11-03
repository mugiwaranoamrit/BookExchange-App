import { useQuery } from "@tanstack/react-query";
import { itemsOf, listMyBooks } from "../../api/book";
import BookCard from "./BookCard";

export default function MyBooksPanel() {
  const q = useQuery({
    queryKey: ["my-books", { page: 0 }],
    queryFn: () => listMyBooks({ page: 0 }),
  });

  if (q.isLoading) return <div>Loading…</div>;
  if (q.isError) return <div className="text-red-600">Could not load your books.</div>;

  const books = itemsOf(q.data);

  return books.length === 0 ? (
    <div className="text-gray-500">You haven’t added any books yet.</div>
  ) : (
    <ul className="grid gap-4 md:grid-cols-3">
      {books.slice(0, 6).map((b) => (
        <li key={b.id}>
          <BookCard book={b} />
        </li>
      ))}
    </ul>
  );
}
