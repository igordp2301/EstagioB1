import { NavLink, Outlet } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";

const NAV_ITEMS = [
  { to: "/dashboard", label: "Dashboard" },
  { to: "/usuarios", label: "Usuarios" },
  { to: "/ambientes", label: "Ambientes" }
];

export function AppLayout() {
  const { user, logout } = useAuth();

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div>
          <div className="brand">
            <div className="brand-badge">UniFil</div>
            <span>Central de Reservas</span>
          </div>

          <nav className="nav-list">
            {NAV_ITEMS.map((item) => (
              <NavLink
                key={item.to}
                className={({ isActive }) => `nav-item ${isActive ? "active" : ""}`}
                to={item.to}
              >
                <span className="nav-icon" />
                {item.label}
              </NavLink>
            ))}
          </nav>
        </div>

        <div className="sidebar-footer">
          <div className="current-user">
            <strong>{user?.nome}</strong>
            <span>{user?.perfil || "Sem perfil"}</span>
          </div>
          <button className="sidebar-link" onClick={logout} type="button">
            Sair
          </button>
        </div>
      </aside>

      <main className="content-area">
        <Outlet />
      </main>
    </div>
  );
}
