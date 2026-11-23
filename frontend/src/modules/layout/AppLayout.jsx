import { useEffect, useState } from "react";
import { NavLink, Outlet, useLocation } from "react-router-dom";
import { apiRequest } from "../../api/client";
import { Pagination, usePagination } from "../../components/Pagination";
import { useAuth } from "../auth/AuthContext";

const NAV_ITEMS = [
  { to: "/dashboard", label: "Dashboard", icon: DashboardIcon, roles: ["ADMIN", "GESTOR"] },
  { to: "/usuarios", label: "Usuários", icon: UsersIcon, roles: ["ADMIN", "GESTOR"] },
  { to: "/ambientes", label: "Ambientes", icon: BuildingIcon, roles: ["ADMIN", "GESTOR"] },
  { to: "/recursos", label: "Recursos", icon: ToolIcon, roles: ["ADMIN", "GESTOR"] },
  { to: "/regras", label: "Regras", icon: RuleIcon, roles: ["ADMIN", "GESTOR"] },
  { to: "/reservas", label: "Reservas", icon: CalendarIcon, roles: ["ADMIN", "GESTOR", "PROFESSOR"] }
];

export function AppLayout() {
  const { user, logout } = useAuth();
  const location = useLocation();
  const [notifications, setNotifications] = useState([]);
  const [notificationsOpen, setNotificationsOpen] = useState(false);
  const { pageItems, controls } = usePagination(notifications, 5);
  const unreadNotifications = notifications.filter((notification) => notification.status === "NAO_LIDA");

  useEffect(() => {
    let active = true;

    async function loadNotifications() {
      try {
        const response = await apiRequest("/notificacoes", { cache: "no-store" });
        if (!active) return;
        setNotifications(response);
      } catch {
        if (active) setNotifications([]);
      }
    }

    loadNotifications();
    const refreshTimer = window.setInterval(() => loadNotifications(), 3000);
    setNotificationsOpen(false);
    return () => {
      active = false;
      window.clearInterval(refreshTimer);
    };
  }, [location.pathname]);

  async function toggleNotifications() {
    const willOpen = !notificationsOpen;
    setNotificationsOpen(willOpen);
    if (willOpen) controls.setPage(1);
    if (willOpen && user?.perfil === "PROFESSOR" && unreadNotifications.length) {
      try {
        await apiRequest("/notificacoes/marcar-como-lidas", { method: "PATCH" });
        setNotifications((current) => current.map((notification) => ({ ...notification, status: "LIDA" })));
      } catch {
        // Keep the notifications visible if marking them as read fails.
      }
    }
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div>
          <div className="brand">
            <div className="brand-badge">UniFil</div>
            <span>Central de Reservas</span>
          </div>

          <nav className="nav-list">
            {NAV_ITEMS.filter((item) => !item.roles || item.roles.includes(user?.perfil)).map((item) => (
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
        <div className="notification-area">
          <button
            className={`notification-button ${unreadNotifications.length ? "has-unread" : ""}`}
            onClick={toggleNotifications}
            type="button"
            aria-label={unreadNotifications.length ? `${unreadNotifications.length} notificações não lidas` : "Notificações"}
            aria-expanded={notificationsOpen}
          >
            <BellIcon />
            {unreadNotifications.length ? <span className="notification-count">{unreadNotifications.length > 99 ? "99+" : unreadNotifications.length}</span> : null}
          </button>
          {notificationsOpen ? (
            <div className="notification-popover">
              <div className="notification-popover-header">
                <strong>Notificações</strong>
                {unreadNotifications.length ? <span>{unreadNotifications.length} não lida(s)</span> : null}
              </div>
              {notifications.length ? pageItems.map((notification) => (
                <article className="notification-item" key={notification.id}>
                  <strong>{notification.titulo}</strong>
                  <p>{notification.mensagem?.replace(/^Sua solicitacao de reserva foi /, "Sua solicitação de reserva foi ")}</p>
                </article>
              )) : <p className="notification-empty">Nenhuma notificação nova.</p>}
              <Pagination {...controls} />
            </div>
          ) : null}
        </div>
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

function CalendarIcon() {
  return (
    <svg className="nav-icon" aria-hidden="true" viewBox="0 0 24 24">
      <path d="M7 3v4M17 3v4M4 9h16" />
      <rect x="4" y="5" width="16" height="15" rx="2" />
      <path d="M8 13h.1M12 13h.1M16 13h.1M8 16h.1M12 16h.1" />
    </svg>
  );
}

function ToolIcon() {
  return (
    <svg className="nav-icon" aria-hidden="true" viewBox="0 0 24 24">
      <path d="M14.5 5.5 18 2l4 4-3.5 3.5" />
      <path d="M14 6 5 15l-1 5 5-1 9-9" />
      <path d="m6.5 17.5 2 2" />
    </svg>
  );
}

function BellIcon() {
  return (
    <svg className="bell-icon" aria-hidden="true" viewBox="0 0 24 24">
      <path d="M18 9a6 6 0 0 0-12 0c0 7-3 7-3 9h18c0-2-3-2-3-9" />
      <path d="M10 21h4" />
    </svg>
  );
}

function RuleIcon() {
  return (
    <svg className="nav-icon" aria-hidden="true" viewBox="0 0 24 24">
      <path d="M5 4h14v16H5z" />
      <path d="M8 8h8M8 12h8M8 16h5" />
    </svg>
  );
}
