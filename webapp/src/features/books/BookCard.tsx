import type { JSX } from "react";
import type { Book } from "../../api/book";
import { img } from "../../api/http";
import { Link } from "react-router-dom";

function Cover({ book }: { book: Book }): JSX.Element {
  // Prefer backend-provided URL and make it absolute via img()
  const src = book.coverUrl ? img(book.coverUrl) : "";
  const val = book.value ?? book.bookValue;
  const cond = book.condition ?? book.bookCondition;
  <div className="text-xs text-gray-500">Value: {val ?? "—"} • {cond ?? "—"}</div>

  return (
    <img
      src={src || "https://placehold.co/320x180?text=No+Cover"}
      alt={book.title}
      className="w-full h-40 object-cover rounded"
      onError={(e) => {
        // prevent infinite loop if placeholder fails
        e.currentTarget.onerror = null;
        e.currentTarget.src = "https://placehold.co/320x180?text=No+Cover";
      }}
    />
  );
}

export default function BookCard({ book }: { book: Book }) {
  return (
    <div className="border rounded p-3 space-y-2">
      <Link to={`/books/${book.id}`}>
        <Cover book={book} />
      </Link>
      <div className="font-medium">
        <Link to={`/books/${book.id}`}>{book.title}</Link>
      </div>
      {book.author && <div className="text-sm text-gray-600">{book.author}</div>}
      <div className="text-xs text-gray-500">
        Value: {book.bookValue} • {book.bookCondition || "—"}
      </div>
    </div>
  );
}
