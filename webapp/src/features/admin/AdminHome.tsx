import { NavLink, Outlet } from "react-router-dom";

export default function AdminHome(){
  return (
    <div className="mx-auto max-w-6xl p-6 space-y-4">
      <h1 className="text-2xl font-semibold">Admin</h1>
      <div className="flex gap-3 border-b">
        <NavLink to="/admin/books" className={({isActive}) => `px-3 py-2 ${isActive?'border-b-2 border-indigo-600 font-medium':''}`}>Books</NavLink>
        <NavLink to="/admin/users" className={({isActive}) => `px-3 py-2 ${isActive?'border-b-2 border-indigo-600 font-medium':''}`}>Users</NavLink>
      </div>
      <Outlet />
    </div>
  );
}
