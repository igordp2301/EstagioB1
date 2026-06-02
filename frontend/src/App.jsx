import { Navigate, Route, Routes } from "react-router-dom";
import { useAuth } from "./modules/auth/AuthContext";
import { ProtectedRoute } from "./modules/auth/ProtectedRoute";
import { AppLayout } from "./modules/layout/AppLayout";
import { DashboardPage } from "./pages/DashboardPage";
import { LoginPage } from "./pages/LoginPage";
import { AmbientesPage } from "./pages/AmbientesPage";
import { AmbienteFormPage } from "./pages/AmbienteFormPage";
import { UsuariosPage } from "./pages/UsuariosPage";
import { UsuarioFormPage } from "./pages/UsuarioFormPage";

export default function App() {
  const { isAuthenticated } = useAuth();

  return (
    <Routes>
      <Route
        path="/login"
        element={isAuthenticated ? <Navigate to="/dashboard" replace /> : <LoginPage />}
      />
      <Route
        path="/"
        element={
          <ProtectedRoute>
            <AppLayout />
          </ProtectedRoute>
        }
      >
        <Route index element={<Navigate to="/dashboard" replace />} />
        <Route path="dashboard" element={<DashboardPage />} />
        <Route path="usuarios" element={<UsuariosPage />} />
        <Route path="usuarios/novo" element={<UsuarioFormPage />} />
        <Route path="usuarios/:id/editar" element={<UsuarioFormPage />} />
        <Route path="ambientes" element={<AmbientesPage />} />
        <Route path="ambientes/novo" element={<AmbienteFormPage />} />
        <Route path="ambientes/:id/editar" element={<AmbienteFormPage />} />
      </Route>
      <Route path="*" element={<Navigate to={isAuthenticated ? "/dashboard" : "/login"} replace />} />
    </Routes>
  );
}
