import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../modules/auth/AuthContext";

export function LoginPage() {
  const navigate = useNavigate();
  const { login } = useAuth();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    setBusy(true);
    setError("");

    try {
      const response = await login({ email, senha: password });
      navigate(response.usuario?.perfil === "PROFESSOR" ? "/reservas" : "/dashboard", { replace: true });
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="login-shell">
      <section className="login-card">
        <div className="login-brand">
          <div className="brand-badge large">UniFil</div>
          <div>
            <h1>Central de Reservas</h1>
          </div>
        </div>

        <form autoComplete="off" className="login-form" onSubmit={handleSubmit}>
          <label>
            E-mail
            <input onChange={(event) => setEmail(event.target.value)} type="email" value={email} />
          </label>

          <label>
            Senha
            <span className="password-field">
              <input onChange={(event) => setPassword(event.target.value)} type={showPassword ? "text" : "password"} value={password} />
              <button
                aria-label={showPassword ? "Ocultar senha" : "Visualizar senha"}
                className="password-toggle"
                onClick={() => setShowPassword((current) => !current)}
                type="button"
              >
                {showPassword ? "Ocultar" : "Visualizar"}
              </button>
            </span>
          </label>

          {error ? <div className="error-banner">{error}</div> : null}

          <button className="primary-button wide" disabled={busy} type="submit">
            {busy ? "Entrando..." : "Entrar"}
          </button>
        </form>

      </section>
    </div>
  );
}
