import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { apiRequest } from "../api/client";
import { resolveMessage } from "./UsuariosPage";

const initialForm = {
  nome: "",
  email: "",
  senha: "",
  perfilId: ""
};

export function UsuarioFormPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const isEdit = Boolean(id);
  const [form, setForm] = useState(initialForm);
  const [perfis, setPerfis] = useState([]);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    async function load() {
      try {
        const perfisResponse = await apiRequest("/perfis");
        setPerfis(perfisResponse);
        if (isEdit) {
          const usuario = await apiRequest(`/users/${id}`);
          setForm({
            nome: usuario.nome,
            email: usuario.email,
            senha: "",
            perfilId: usuario.perfil?.id || ""
          });
        }
      } catch (requestError) {
        setError(resolveMessage(requestError));
      }
    }
    load();
  }, [id, isEdit]);

  function updateField(field, value) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      const payload = {
        nome: form.nome,
        email: form.email,
        senha: form.senha || null,
        perfilId: form.perfilId || null
      };
      if (isEdit) {
        await apiRequest(`/users/${id}`, { method: "PUT", body: JSON.stringify(payload) });
      } else {
        await apiRequest("/users", { method: "POST", body: JSON.stringify(payload) });
      }
      navigate("/usuarios");
    } catch (requestError) {
      setError(resolveMessage(requestError));
    } finally {
      setBusy(false);
    }
  }

  return (
    <section className="panel form-panel">
      <div className="page-header">
        <div>
          <h1>{isEdit ? "Editar usuario" : "Novo usuario"}</h1>
          <p>{isEdit ? "Fluxo atualizarUsuarios e validarAlteracoes." : "Fluxo cadastrarUsuarios e enviarDadosUsuarios."}</p>
        </div>
        <Link className="secondary-button link-button" to="/usuarios">Voltar</Link>
      </div>

      {error ? <div className="error-banner">{error}</div> : null}

      <form className="entity-form" onSubmit={handleSubmit}>
        <label>Nome
          <input required value={form.nome} onChange={(event) => updateField("nome", event.target.value)} />
        </label>
        <label>Email
          <input required type="email" value={form.email} onChange={(event) => updateField("email", event.target.value)} />
        </label>
        <label>Senha
          <input
            required={!isEdit}
            type="password"
            value={form.senha}
            onChange={(event) => updateField("senha", event.target.value)}
            placeholder={isEdit ? "Deixe em branco para manter" : ""}
          />
        </label>
        <label>Perfil
          <select value={form.perfilId} onChange={(event) => updateField("perfilId", event.target.value)}>
            <option value="">Sem perfil</option>
            {perfis.map((perfil) => (
              <option key={perfil.id} value={perfil.id}>{perfil.nome}</option>
            ))}
          </select>
        </label>
        <div className="form-actions">
          <button className="primary-button" disabled={busy} type="submit">{busy ? "Salvando..." : "Salvar"}</button>
        </div>
      </form>
    </section>
  );
}

