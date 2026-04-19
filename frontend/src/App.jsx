import { Navigate, Route, Routes } from "react-router-dom";
import { useAuth } from "./modules/auth/AuthContext";
import { ProtectedRoute } from "./modules/auth/ProtectedRoute";
import { AppLayout } from "./modules/layout/AppLayout";
import { DashboardPage } from "./pages/DashboardPage";
import { LoginPage } from "./pages/LoginPage";
import { UsersPage } from "./pages/UsersPage";

function PlaceholderPage({ title, description }) {
  return (
    <section className="panel placeholder-panel">
      <h1>{title}</h1>
      <p>{description}</p>
    </section>
  );
}

export default function App() {
  const { isAuthenticated } = useAuth();

  return (
    <Routes>
      <Route
        path="/login"
        element={isAuthenticated ? <Navigate to="/users" replace /> : <LoginPage />}
      />
      <Route
        path="/"
        element={
          <ProtectedRoute>
            <AppLayout />
          </ProtectedRoute>
        }
      >
        <Route index element={<Navigate to="/users" replace />} />
        <Route path="dashboard" element={<DashboardPage />} />
        <Route path="reservas" element={<PlaceholderPage title="Reservas" description="Area reservada para o proximo CRUD." />} />
        <Route path="ambientes" element={<PlaceholderPage title="Ambientes" description="Estrutura pronta para novas entidades." />} />
        <Route path="users" element={<UsersPage />} />
        <Route path="regras" element={<PlaceholderPage title="Regras" description="Pagina placeholder para expandir o sistema." />} />
        <Route path="notificacoes" element={<PlaceholderPage title="Notificacoes" description="Pagina placeholder para expandir o sistema." />} />
      </Route>
      <Route path="*" element={<Navigate to={isAuthenticated ? "/users" : "/login"} replace />} />
    </Routes>
  );
}
