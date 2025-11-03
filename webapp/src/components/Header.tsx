import Button from "./Button";
import { useAuth } from "../auth/useAuth";
import { NavLink } from "react-router-dom";

function NavItem({
  to,
  children,
  end = false,
}: {
  to: string;
  children: React.ReactNode;
  end?: boolean;
}) {
  return (
    <NavLink
      to={to}
      end={end}
      className={({ isActive }) =>
        "px-3 py-2 rounded text-sm " +
        (isActive ? "bg-indigo-100 text-indigo-700" : "text-gray-700 hover:bg-gray-100")
      }
    >
      {children}
    </NavLink>
  );
}

export default function Header() {
  const { authenticated, username, login, logout, register, hasRole } = useAuth();

  return (
    <header className="sticky top-0 z-10 bg-white border-b">
      <div className="mx-auto max-w-6xl px-4 h-14 flex items-center justify-between">
        <div className="flex items-center gap-3">
          <NavLink to="/" className="text-lg font-semibold" end>
            BookExchange
          </NavLink>

          <nav className="hidden sm:flex items-center gap-1 ml-2">
            <NavItem to="/" end>Home</NavItem>
            <NavItem to="/books">Browse</NavItem>
            {authenticated && <NavItem to="/my-books">My books</NavItem>}
            {authenticated && <NavItem to="/add-book">Add book</NavItem>}
            {authenticated && <NavItem to="/trades">Trades</NavItem>}
            {authenticated && <NavItem to="/messages">Messages</NavItem>}
            {hasRole("ADMIN") && <NavItem to="/admin">Admin</NavItem>}
          </nav>
        </div>

        <div className="flex items-center gap-2">
          {authenticated ? (
            <>
              <NavItem to="/profile">Profile</NavItem>
              <span className="text-sm text-gray-700 hidden sm:inline">Hi, {username}</span>
              <Button onClick={logout}>Logout</Button>
            </>
          ) : (
            <>
              <Button onClick={register}>Sign up</Button>
              <Button onClick={login}>Login</Button>
            </>
          )}
        </div>
      </div>
    </header>
  );
}
