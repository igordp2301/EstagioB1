import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { apiRequest } from "../api/client";
import { useFeedback } from "../components/FeedbackProvider";
import { resolveMessage } from "./UsuariosPage";

const initialForm = {
  nome: "",
  tipo: "",
  capacidade: 1,
  territorioCampus: "",
  recursoIds: [],
  observacoes: ""
};

export function AmbienteFormPage() {
  const { showToast } = useFeedback();
  const { id } = useParams();
  const navigate = useNavigate();
  const isEdit = Boolean(id);
  const [form, setForm] = useState(initialForm);
  const [recursos, setRecursos] = useState([]);
  const [novoRecurso, setNovoRecurso] = useState({ nome: "", descricao: "" });
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    async function load() {
      try {
        setRecursos(await apiRequest("/recursos"));
        if (isEdit) {
          const ambiente = await apiRequest(`/ambientes/${id}`);
          setForm({
            nome: ambiente.nome,
            tipo: ambiente.tipo,
            capacidade: ambiente.capacidade,
            territorioCampus: ambiente.territorioCampus || "",
            recursoIds: ambiente.recursos?.map((recurso) => recurso.id) || [],
            observacoes: ambiente.observacoes || ""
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

  function toggleRecurso(recursoId) {
    setForm((current) => {
      const selected = current.recursoIds.includes(recursoId);
      return {
        ...current,
        recursoIds: selected
          ? current.recursoIds.filter((idSelecionado) => idSelecionado !== recursoId)
          : [...current.recursoIds, recursoId]
      };
    });
  }

  async function criarRecurso(event) {
    event.preventDefault();
    setError("");
    try {
      const created = await apiRequest("/recursos", {
        method: "POST",
        body: JSON.stringify(novoRecurso)
      });
      setRecursos((current) => [...current, created].sort((a, b) => a.nome.localeCompare(b.nome)));
      setForm((current) => ({ ...current, recursoIds: [...current.recursoIds, created.id] }));
      setNovoRecurso({ nome: "", descricao: "" });
      showToast("Recurso criado e selecionado.");
    } catch (requestError) {
      showToast(resolveMessage(requestError), "error");
    }
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      const payload = { ...form, capacidade: Number(form.capacidade) };
      if (isEdit) {
        await apiRequest(`/ambientes/${id}`, { method: "PUT", body: JSON.stringify(payload) });
      } else {
        await apiRequest("/ambientes", { method: "POST", body: JSON.stringify(payload) });
      }
      showToast(isEdit ? "Ambiente atualizado." : "Ambiente criado.");
      navigate("/ambientes");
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
          <h1>{isEdit ? "Editar ambiente" : "Novo ambiente"}</h1>
          <p>{isEdit ? "Atualize os dados do ambiente." : "Cadastre um novo ambiente."}</p>
        </div>
        <Link className="secondary-button link-button" to="/ambientes">Voltar</Link>
      </div>

      {error ? <div className="error-banner">{error}</div> : null}

      <form className="entity-form" onSubmit={handleSubmit}>
        <label>Nome
          <input required value={form.nome} onChange={(event) => updateField("nome", event.target.value)} />
        </label>
        <label>Tipo
          <input required value={form.tipo} onChange={(event) => updateField("tipo", event.target.value)} />
        </label>
        <label>Capacidade
          <input required min="1" type="number" value={form.capacidade} onChange={(event) => updateField("capacidade", event.target.value)} />
        </label>
        <label>Território/Campus
          <input value={form.territorioCampus} onChange={(event) => updateField("territorioCampus", event.target.value)} />
        </label>
        <fieldset className="resource-fieldset">
          <legend>Recursos</legend>
          <div className="checkbox-grid">
            {recursos.length ? recursos.map((recurso) => (
              <label className="checkbox-option" key={recurso.id}>
                <input
                  checked={form.recursoIds.includes(recurso.id)}
                  onChange={() => toggleRecurso(recurso.id)}
                  type="checkbox"
                />
                <span>{recurso.nome}</span>
              </label>
            )) : <span className="empty-state">Nenhum recurso cadastrado.</span>}
          </div>
        </fieldset>
        <label>Observações
          <textarea value={form.observacoes} onChange={(event) => updateField("observacoes", event.target.value)} />
        </label>
        <div className="form-actions">
          <button className="primary-button" disabled={busy} type="submit">{busy ? "Salvando..." : "Salvar"}</button>
        </div>
      </form>

      <form className="entity-form resource-create-form" onSubmit={criarRecurso}>
        <h2>Novo recurso</h2>
        <label>Nome
          <input required value={novoRecurso.nome} onChange={(event) => setNovoRecurso((current) => ({ ...current, nome: event.target.value }))} />
        </label>
        <label>Descrição
          <input value={novoRecurso.descricao} onChange={(event) => setNovoRecurso((current) => ({ ...current, descricao: event.target.value }))} />
        </label>
        <div className="form-actions">
          <button className="secondary-button" type="submit">Criar recurso</button>
        </div>
      </form>
    </section>
  );
}
