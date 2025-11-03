import { Navigate } from "react-router-dom";
import { useAuth } from "./useAuth";
import type { JSX } from "react";

export default function AdminRoute({ children }: { children: JSX.Element }) {
  const { ready, authenticated, hasRole, login } = useAuth();
  if (!ready) return <div className="p-6">Loading…</div>;
  if (!authenticated) { login(); return <div className="p-6">Redirecting…</div>; }
  return hasRole("ADMIN") ? children : <Navigate to="/" replace />;
}
