import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { apiRequest } from "../api/client";
import { CursoField } from "../components/CursoField";
import { useFeedback } from "../components/FeedbackProvider";
import { resolveMessage } from "./UsuariosPage";

const initialForm = {
  nome: "",
  email: "",
  senha: "",
  perfil: "",
  territorioCampus: "",
  curso: ""
};

export function UsuarioFormPage() {
  const { showToast } = useFeedback();
  const { id } = useParams();
  const navigate = useNavigate();
  const isEdit = Boolean(id);
  const [form, setForm] = useState(initialForm);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    async function load() {
      try {
        if (isEdit) {
          const usuario = await apiRequest(`/users/${id}`);
          setForm({
            nome: usuario.nome,
            email: usuario.email,
            senha: "",
            perfil: usuario.perfil || "",
            territorioCampus: usuario.territorioCampus || "",
            curso: usuario.curso || ""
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
        perfil: form.perfil || null,
        territorioCampus: form.territorioCampus || null,
        curso: form.curso || null
      };
      if (isEdit) {
        await apiRequest(`/users/${id}`, { method: "PUT", body: JSON.stringify(payload) });
      } else {
        await apiRequest("/users", { method: "POST", body: JSON.stringify(payload) });
      }
      showToast(isEdit ? "Usuário atualizado." : "Usuário cadastrado.");
      navigate("/usuarios");
    } catch (requestError) {
      showToast(resolveMessage(requestError), "error");
    } finally {
      setBusy(false);
    }
  }

  return (
    <section className="panel form-panel">
      <div className="page-header">
        <div>
          <h1>{isEdit ? "Editar usuário" : "Novo usuário"}</h1>
          <p>{isEdit ? "Atualizar e validar alterações." : "Cadastrar novo usuário."}</p>
        </div>
        <Link className="secondary-button link-button" to="/usuarios">Voltar</Link>
      </div>

      {error ? <div className="error-banner">{error}</div> : null}

      <p className="required-note"><span className="required" aria-hidden="true">*</span> Campos obrigatórios</p>
      <form className="entity-form" onSubmit={handleSubmit}>
        <label><span>Nome <span className="required" aria-hidden="true">*</span></span>
          <input required value={form.nome} onChange={(event) => updateField("nome", event.target.value)} />
        </label>
        <label><span>E-mail <span className="required" aria-hidden="true">*</span></span>
          <input required type="email" pattern="^[^@\s]+@unifil\.br$" title="Use um e-mail institucional @unifil.br" value={form.email} onChange={(event) => updateField("email", event.target.value)} />
        </label>
        <label><span>Senha{isEdit ? null : <span className="required" aria-hidden="true"> *</span>}</span>
          <input
            required={!isEdit}
            type="password"
            value={form.senha}
            onChange={(event) => updateField("senha", event.target.value)}
            placeholder={isEdit ? "Deixe em branco para manter" : ""}
          />
        </label>
        <label>Perfil
          <select value={form.perfil} onChange={(event) => updateField("perfil", event.target.value)}>
            <option value="">Sem perfil</option>
            <option value="ADMIN">ADMIN</option>
            <option value="GESTOR">GESTOR</option>
            <option value="PROFESSOR">PROFESSOR</option>
          </select>
        </label>
        {form.perfil === "GESTOR" ? (
          <label><span>Território/Campus <span className="required" aria-hidden="true">*</span></span>
            <input required value={form.territorioCampus} onChange={(event) => updateField("territorioCampus", event.target.value)} />
          </label>
        ) : null}
        {form.perfil === "PROFESSOR" ? (
          <CursoField value={form.curso} onChange={(curso) => updateField("curso", curso)} />
        ) : null}
        <div className="form-actions">
          <button className="primary-button" disabled={busy} type="submit">{busy ? "Salvando..." : "Salvar"}</button>
        </div>
      </form>
    </section>
  );
}
