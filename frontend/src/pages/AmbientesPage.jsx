import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { apiRequest } from "../api/client";
import { resolveMessage } from "./UsuariosPage";

export function AmbientesPage() {
  const [ambientes, setAmbientes] = useState([]);
  const [recursos, setRecursos] = useState([]);
  const [error, setError] = useState("");
  const [feedback, setFeedback] = useState("");
  const [loading, setLoading] = useState(true);
  const [filters, setFilters] = useState({
    ativo: "true",
    nome: "",
    tipo: "",
    campus: "",
    recursoId: ""
  });

  async function loadAmbientes(nextFilters = filters) {
    setLoading(true);
    setError("");
    try {
      const [ambientesResponse, recursosResponse] = await Promise.all([
        apiRequest(`/ambientes${buildAmbienteQuery(nextFilters)}`),
        apiRequest("/recursos")
      ]);
      setAmbientes(ambientesResponse);
      setRecursos(recursosResponse);
    } catch (requestError) {
      setError(resolveMessage(requestError));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadAmbientes();
  }, []);

  function updateFilter(field, value) {
    setFilters((current) => ({ ...current, [field]: value }));
  }

  function submitFilters(event) {
    event.preventDefault();
    loadAmbientes();
  }

  function clearFilters() {
    const nextFilters = { ativo: "true", nome: "", tipo: "", campus: "", recursoId: "" };
    setFilters(nextFilters);
    loadAmbientes(nextFilters);
  }

  async function inativarAmbiente(id) {
    if (!window.confirm("Deseja inativar este ambiente?")) {
      return;
    }
    await runAction(() => apiRequest(`/ambientes/${id}/inativar`, { method: "PATCH" }), "Ambiente inativado.");
  }

  async function ativarAmbiente(id) {
    await runAction(() => apiRequest(`/ambientes/${id}/ativar`, { method: "PATCH" }), "Ambiente ativado.");
  }

  async function verificarDisponibilidade(id) {
    await runAction(async () => {
      const response = await apiRequest(`/ambientes/${id}/disponibilidade`);
      setFeedback(response.mensagem);
    }, "");
  }

  async function runAction(action, message) {
    setError("");
    setFeedback("");
    try {
      await action();
      if (message) {
        setFeedback(message);
      }
      await loadAmbientes();
    } catch (requestError) {
      setError(resolveMessage(requestError));
    }
  }

  return (
    <section className="panel">
      <div className="page-header">
        <div>
          <h1>Ambientes</h1>
          <p>Suc_Gerenciar_Ambientes: listar, cadastrar, editar, inativar e verificar disponibilidade.</p>
        </div>
        <Link className="primary-button link-button" to="/ambientes/novo">Novo ambiente</Link>
      </div>

      <form className="filters-bar" onSubmit={submitFilters}>
        <label>Nome
          <input value={filters.nome} onChange={(event) => updateFilter("nome", event.target.value)} placeholder="Buscar por nome" />
        </label>
        <label>Tipo
          <input value={filters.tipo} onChange={(event) => updateFilter("tipo", event.target.value)} placeholder="Laboratorio, sala..." />
        </label>
        <label>Campus
          <input value={filters.campus} onChange={(event) => updateFilter("campus", event.target.value)} placeholder="Campus" />
        </label>
        <label>Recurso
          <select value={filters.recursoId} onChange={(event) => updateFilter("recursoId", event.target.value)}>
            <option value="">Todos</option>
            {recursos.map((recurso) => (
              <option key={recurso.id} value={recurso.id}>{recurso.nome}</option>
            ))}
          </select>
        </label>
        <label>Status
          <select value={filters.ativo} onChange={(event) => updateFilter("ativo", event.target.value)}>
            <option value="true">Ativos</option>
            <option value="false">Inativos</option>
            <option value="all">Todos</option>
          </select>
        </label>
        <div className="filters-actions">
          <button className="primary-button compact" type="submit">Filtrar</button>
          <button className="secondary-button compact" onClick={clearFilters} type="button">Limpar</button>
        </div>
      </form>

      {feedback ? <div className="success-banner">{feedback}</div> : null}
      {error ? <div className="error-banner">{error}</div> : null}

      <div className="table-card">
        <table className="data-table">
          <thead>
            <tr>
              <th>Nome</th>
              <th>Tipo</th>
              <th>Capacidade</th>
              <th>Campus</th>
              <th>Recursos</th>
              <th>Estado</th>
              <th>Status</th>
              <th>Acoes</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr><td colSpan="8" className="empty-state">Carregando ambientes...</td></tr>
            ) : ambientes.length ? (
              ambientes.map((ambiente) => (
                <tr key={ambiente.id}>
                  <td>{ambiente.nome}</td>
                  <td>{ambiente.tipo}</td>
                  <td>{ambiente.capacidade}</td>
                  <td>{ambiente.territorioCampus || "-"}</td>
                  <td>
                    <div className="chip-list">
                      {ambiente.recursos?.length ? ambiente.recursos.map((recurso) => (
                        <span className="resource-chip" key={recurso.id}>{recurso.nome}</span>
                      )) : <span>-</span>}
                    </div>
                  </td>
                  <td>{ambiente.estado?.toLowerCase()}</td>
                  <td>{ambiente.ativo ? "Ativo" : "Inativo"}</td>
                  <td>
                    <div className="table-actions">
                      <Link className="secondary-button compact" to={`/ambientes/${ambiente.id}/editar`}>Editar</Link>
                      {ambiente.ativo ? (
                        <button className="secondary-button compact" onClick={() => inativarAmbiente(ambiente.id)} type="button">Inativar</button>
                      ) : (
                        <button className="primary-button compact" onClick={() => ativarAmbiente(ambiente.id)} type="button">Ativar</button>
                      )}
                      <button className="secondary-button compact" onClick={() => verificarDisponibilidade(ambiente.id)} type="button">Disponibilidade</button>
                    </div>
                  </td>
                </tr>
              ))
            ) : (
              <tr><td colSpan="8" className="empty-state">Nenhum ambiente cadastrado.</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}

function buildAmbienteQuery(filters) {
  const params = new URLSearchParams();

  if (filters.ativo !== "all") {
    params.set("ativo", filters.ativo);
  }
  if (filters.nome.trim()) {
    params.set("nome", filters.nome.trim());
  }
  if (filters.tipo.trim()) {
    params.set("tipo", filters.tipo.trim());
  }
  if (filters.campus.trim()) {
    params.set("campus", filters.campus.trim());
  }
  if (filters.recursoId) {
    params.set("recursoId", filters.recursoId);
  }

  const query = params.toString();
  return query ? `?${query}` : "";
}
