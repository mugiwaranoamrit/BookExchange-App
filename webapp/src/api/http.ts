// src/api/http.ts
import axios from "axios";

export const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE ?? "http://localhost:8080",
});

export function setAuthToken(token?: string) {
  if (token) http.defaults.headers.common["Authorization"] = `Bearer ${token}`;
  else delete http.defaults.headers.common["Authorization"];
}

export const API_BASE =
  import.meta.env.VITE_API_BASE || "http://localhost:8080";

/** Turn a relative media path like "/media/..." into an absolute URL */
export function img(url?: string | null): string {
  if (!url) return "";
  if (/^https?:\/\//i.test(url)) return url; // already absolute
  return `${API_BASE}${url.startsWith("/") ? "" : "/"}${url}`;
}
