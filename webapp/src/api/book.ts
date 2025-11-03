import { http } from "./http";

export type Book = {
  id: number;
  ownerId: string;
  title: string;
  author?: string;
  isbn?: string;


  value?: number;
  condition?: "NEW" | "GOOD" | "FAIR" | "POOR";

  
  bookCondition?: "NEW" | "GOOD" | "FAIR" | "POOR";
  bookValue?: number;

  description?: string;
  coverUrl?: string;
  createdAt?: string;
  updatedAt?: string;
};

export type Page<T> = {
  content: T[];
  totalPages: number;
  totalElements: number;
  size: number;
  number: number;
};

const normalize = (b: Book): Book => ({
  ...b,
  bookValue: b.bookValue ?? b.value ?? undefined,
  bookCondition: b.bookCondition ?? b.condition ?? undefined,
});

export function itemsOf<T>(maybePage: T[] | Page<T> | undefined | null): T[] {
  if (!maybePage) return [];
  return Array.isArray(maybePage) ? maybePage : maybePage.content ?? [];
}

export const listBooks = (params?: { q?: string; page?: number; size?: number }) =>
  http
    .get<Page<Book>>("/books/search", {
      params: { q: params?.q ?? "", page: params?.page ?? 0, size: params?.size ?? 20 },
    })
    .then((r) => ({
      ...r.data,
      content: (r.data.content ?? []).map(normalize),
    }));

export const listMyBooks = (params?: { page?: number; size?: number }) =>
  http
    .get<Page<Book>>("/books/mine", { params: { page: params?.page ?? 0, size: params?.size ?? 20 } })
    .then((r) => ({
      ...r.data,
      content: (r.data.content ?? []).map(normalize),
    }));

export type CreatedBook = { id?: number };

export const createBook = (payload: {
  title: string;
  author?: string;
  isbn?: string;
  bookCondition?: string;
  bookValue: number;
  description?: string;
}) =>
  http
    .post(
      "/books",
      {
        title: payload.title,
        author: payload.author,
        isbn: payload.isbn,
        condition: payload.bookCondition,
        value: payload.bookValue,
        description: payload.description,
      },
      { validateStatus: () => true }
    )
    .then((res) => {
      if (res.status >= 400) {
        const msg = (res.data as any)?.message || `HTTP ${res.status}`;
        throw new Error(msg);
      }
      let id: number | undefined =
        (res.data as any)?.id ??
        (res.data as any)?.data?.id ??
        (res.data as any)?.book?.id;
      if (!id) {
        const loc = (res.headers as any)["location"] || (res.headers as any)["Location"];
        if (loc) {
          const m = /\/(\d+)(?:\/)?$/.exec(String(loc));
          if (m) id = Number(m[1]);
        }
      }
      return { id } as CreatedBook;
    });

export const getBook = (id: number) =>
  http.get<Book>(`/books/${id}`).then((r) => normalize(r.data));

export const updateBook = (
  id: number,
  payload: {
    title?: string;
    author?: string;
    isbn?: string;
    bookCondition?: string;
    bookValue?: number;
    description?: string;
  }
) =>
  http
    .put(
      `/books/${id}`,
      {
        title: payload.title,
        author: payload.author,
        isbn: payload.isbn,
        condition: payload.bookCondition,
        value: payload.bookValue,
        description: payload.description,
      },
      { validateStatus: () => true }
    )
    .then(async (res) => {
      if (res.status >= 400) {
        const msg = (res.data as any)?.message ?? `HTTP ${res.status}`;
        throw new Error(msg);
      }
      const maybeBook = (res.data as any)?.book ?? res.data;
      if (!maybeBook || typeof maybeBook !== "object") {
        const fresh = await getBook(id);
        return fresh;
      }
      return normalize(maybeBook as Book);
    });

export const deleteBook = (id: number) =>
  http.delete<void>(`/books/${id}`).then((r) => r.data);

export const uploadBookCover = (id: number, file: File) => {
  const form = new FormData();
  form.append("file", file);
  return http.put(`/books/${id}/cover`, form, {
    headers: { "Content-Type": "multipart/form-data" },
  });
};

export function resolveCoverUrl(book: Book): string {
  const base = (http.defaults as any)?.baseURL || "";
  const rel = book.coverUrl || `/media/books/${book.id}.jpg`;
  return /^https?:\/\//i.test(rel) ? rel : `${base}${rel}`;
}
