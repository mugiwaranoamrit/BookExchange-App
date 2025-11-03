// src/router/router.tsx
import { createBrowserRouter, RouterProvider, Outlet, Link } from "react-router-dom";
import ProtectedRoute from "../auth/ProtectedRoute";
import AdminRoute from "../auth/AdminRoute";
import ProfilePage from "../features/user/ProfilePage";
import AdminHome from "../features/admin/AdminHome";
import Header from "../components/Header";
import { useQuery } from "@tanstack/react-query";
import { getMe } from "../api/user";
import { useAuth } from "../auth/useAuth";
import BrowseBooksPage from "../features/books/BrowseBooksPage";
import MyBooksPage from "../features/books/MyBooksPage";
import AddBookPage from "../features/books/AddBookPage";
import AdminBooksPage from "../features/admin/AdminBooksPage";
import AdminUsersPage from "../features/admin/AdminUsersPage";
import BookDetailsPage from "../features/books/BookDetailsPage";
import EditBookPage from "../features/books/EditBookPage";

// NEW: trade pages
import TradesListPage from "../features/trades/TradesListPage";
import TradeDetailPage from "../features/trades/TradeDetailPage";
import MessagesPage from "../features/messaging/MessagesPage";
import ThreadChatPage from "../features/messaging/ThreadChatPage";

function RootLayout() {
  return (
    <div className="min-h-screen">
      <Header />
      <Outlet />
    </div>
  );
}

function Home() {
  const { authenticated, login, hasRole } = useAuth();
  const me = useQuery({ queryKey: ["me-home"], queryFn: getMe, retry: false, enabled: authenticated });

  return (
    <div className="mx-auto max-w-5xl p-6 space-y-4">
      <h1 className="text-2xl font-semibold">Welcome to BookExchange</h1>
      {!authenticated ? (
        <div className="rounded bg-white shadow p-4">
          <p className="mb-3">Please log in to manage your profile and start exchanging books.</p>
          <button className="px-4 py-2 rounded bg-indigo-600 text-white" onClick={login}>Login</button>
        </div>
      ) : !me.data ? (
        <div className="rounded bg-white shadow p-4">
          <p className="mb-3">You’re logged in. Let’s create your profile to get started.</p>
          <Link to="/profile" className="px-4 py-2 rounded bg-indigo-600 text-white">Create your profile</Link>
        </div>
      ) : (
        <div className="rounded bg-white shadow p-4">
          <p className="mb-3">Jump back into your account.</p>
          <div className="flex gap-2">
            <Link to="/profile" className="px-4 py-2 rounded bg-indigo-600 text-white">Profile</Link>
            {hasRole("ADMIN") && <Link to="/admin" className="px-4 py-2 rounded bg-gray-800 text-white">Admin</Link>}
          </div>
        </div>
      )}
    </div>
  );
}

const router = createBrowserRouter([
  {
    path: "/",
    element: <RootLayout />,
    children: [
      { index: true, element: <Home /> },

      // public browse
      { path: "books", element: <BrowseBooksPage /> },
      { path: "books/:id", element: <BookDetailsPage /> },

      // user area
      { path: "profile", element: <ProtectedRoute><ProfilePage /></ProtectedRoute> },
      { path: "my-books", element: <ProtectedRoute><MyBooksPage /></ProtectedRoute> },
      { path: "add-book", element: <ProtectedRoute><AddBookPage /></ProtectedRoute> },
      { path: "books/:id/edit", element: <ProtectedRoute><EditBookPage /></ProtectedRoute> },

      // NEW: trades
      { path: "trades", element: <ProtectedRoute><TradesListPage /></ProtectedRoute> },
      { path: "trades/:id", element: <ProtectedRoute><TradeDetailPage /></ProtectedRoute> },

      { path: "messages", element: <ProtectedRoute><MessagesPage /></ProtectedRoute> },
      { path: "messages/:threadId", element: <ProtectedRoute><ThreadChatPage /></ProtectedRoute> },

      // admin area (nested)
      {
        path: "admin",
        element: <AdminRoute><AdminHome /></AdminRoute>,
        children: [
          { index: true, element: <AdminBooksPage /> },
          { path: "books", element: <AdminBooksPage /> },
          { path: "users", element: <AdminUsersPage /> },
        ],
      },
    ],
  },
]);

export default function AppRouter() {
  return <RouterProvider router={router} />;
}
