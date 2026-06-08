import { NavLink, Outlet } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";

const NAV_ITEMS = [
  { to: "/dashboard", label: "Dashboard", icon: DashboardIcon },
  { to: "/usuarios", label: "Usuarios", icon: UsersIcon },
  { to: "/ambientes", label: "Ambientes", icon: BuildingIcon }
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
                <item.icon />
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

function DashboardIcon() {
  return (
    <svg className="nav-icon" aria-hidden="true" viewBox="0 0 24 24">
      <rect x="4" y="4" width="6" height="6" rx="1.5" />
      <rect x="14" y="4" width="6" height="6" rx="1.5" />
      <rect x="4" y="14" width="6" height="6" rx="1.5" />
      <rect x="14" y="14" width="6" height="6" rx="1.5" />
    </svg>
  );
}

function UsersIcon() {
  return (
    <svg className="nav-icon" aria-hidden="true" viewBox="0 0 24 24">
      <circle cx="9" cy="8" r="3" />
      <path d="M3.8 19c.7-3.4 2.5-5.2 5.2-5.2s4.5 1.8 5.2 5.2" />
      <circle cx="17" cy="9" r="2.4" />
      <path d="M14.8 14.2c2.9.3 4.6 1.9 5.4 4.8" />
    </svg>
  );
}

function BuildingIcon() {
  return (
    <svg className="nav-icon" aria-hidden="true" viewBox="0 0 24 24">
      <path d="M5 20V7.5L12 4l7 3.5V20" />
      <path d="M8 20v-4h8v4" />
      <path d="M9 10h.1M12 10h.1M15 10h.1M9 13h.1M12 13h.1M15 13h.1" />
    </svg>
  );
}
