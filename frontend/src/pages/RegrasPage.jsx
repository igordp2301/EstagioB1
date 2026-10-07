import { useEffect, useMemo, useState } from "react";
import { apiRequest } from "../api/client";
import { resolveMessage } from "./UsuariosPage";

const emptyForm = {
  tipo: "BLOQUEIO_INSTITUCIONAL",
  ambienteId: "",
  curso: "",
  descricao: "",
  inicioEm: "",
  fimEm: "",
  ativo: true
};

const tipoOptions = [
  { value: "BLOQUEIO_INSTITUCIONAL", label: "Bloqueio institucional" },
  { value: "EXCLUSIVIDADE", label: "Exclusividade" }
];

export function RegrasPage() {
  const [regras, setRegras] = useState([]);
  const [ambientes, setAmbientes] = useState([]);
  const [filters, setFilters] = useState({ ativo: "true", ambienteId: "", tipo: "" });
  const [modal, setModal] = useState({ open: false, mode: "create", regra: null });
  const [details, setDetails] = useState(null);
  const [form, setForm] = useState(emptyForm);
  const [error, setError] = useState("");
  const [feedback, setFeedback] = useState("");
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);

  const selectedAmbiente = useMemo(
    () => ambientes.find((ambiente) => ambiente.id === form.ambienteId) || null,
    [ambientes, form.ambienteId]
  );

  async function loadData(nextFilters = filters) {
    setLoading(true);
    setError("");
    try {
      const [regrasResponse, ambientesResponse] = await Promise.all([
        fetchRegras(nextFilters),
        apiRequest("/ambientes?ativo=true")
      ]);
      setRegras(regrasResponse);
      setAmbientes(ambientesResponse);
    } catch (requestError) {
      setError(resolveMessage(requestError));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadData();
  }, []);

  function updateFilter(field, value) {
    setFilters((current) => ({ ...current, [field]: value }));
  }

  function updateField(field, value) {
    setForm((current) => {
      const next = { ...current, [field]: value };
      if (field === "tipo" && value === "BLOQUEIO_INSTITUCIONAL") {
        next.curso = "";
      }
      return next;
    });
  }

  function openCreateModal() {
    setForm(emptyForm);
    setModal({ open: true, mode: "create", regra: null });
    setError("");
    setFeedback("");
  }

  function openEditModal(regra) {
    setForm({
      tipo: regra.tipo,
      ambienteId: regra.ambienteId,
      curso: regra.curso || "",
      descricao: regra.descricao || "",
      inicioEm: toLocalInput(regra.inicioEm),
      fimEm: toLocalInput(regra.fimEm),
      ativo: Boolean(regra.ativo)
    });
    setModal({ open: true, mode: "edit", regra });
    setError("");
    setFeedback("");
  }

  async function submitRegra(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      const payload = {
        tipo: form.tipo,
        ambienteId: form.ambienteId,
        curso: form.tipo === "EXCLUSIVIDADE" ? form.curso : null,
        descricao: form.descricao || null,
        inicioEm: new Date(form.inicioEm).toISOString(),
        fimEm: new Date(form.fimEm).toISOString(),
        ativo: form.ativo
      };

      if (modal.mode === "edit") {
        await apiRequest(`/regras/${modal.regra.id}`, { method: "PUT", body: JSON.stringify(payload) });
        setFeedback("Regra atualizada.");
      } else {
        await apiRequest("/regras", { method: "POST", body: JSON.stringify(payload) });
        setFeedback("Regra cadastrada.");
      }

      setModal({ open: false, mode: "create", regra: null });
      await loadData();
    } catch (requestError) {
      setError(resolveMessage(requestError));
    } finally {
      setBusy(false);
    }
  }

  async function runAction(action, message) {
    setError("");
    setFeedback("");
    try {
      await action();
      setFeedback(message);
      await loadData();
    } catch (requestError) {
      setError(resolveMessage(requestError));
    }
  }

  async function inativarRegra(regra) {
    if (!window.confirm("Deseja inativar esta regra?")) {
      return;
    }
    await runAction(() => apiRequest(`/regras/${regra.id}/inativar`, { method: "PATCH" }), "Regra inativada.");
  }

  async function ativarRegra(regra) {
    await runAction(() => apiRequest(`/regras/${regra.id}/ativar`, { method: "PATCH" }), "Regra ativada.");
  }

  function submitFilters(event) {
    event.preventDefault();
    loadData();
  }

  function clearFilters() {
    const nextFilters = { ativo: "true", ambienteId: "", tipo: "" };
    setFilters(nextFilters);
    loadData(nextFilters);
  }

  return (
    <section className="panel">
      <div className="page-header">
        <div>
          <h1>Regras</h1>
          <p>Gerencie bloqueios e exclusividades dos ambientes</p>
        </div>
        <button className="primary-button link-button" onClick={openCreateModal} type="button">
          <span className="button-symbol">+</span>
          Nova Regra
        </button>
      </div>

      <form className="filters-bar" onSubmit={submitFilters}>
        <label>Tipo
          <select value={filters.tipo} onChange={(event) => updateFilter("tipo", event.target.value)}>
            <option value="">Todos</option>
            {tipoOptions.map((tipo) => <option key={tipo.value} value={tipo.value}>{tipo.label}</option>)}
          </select>
        </label>
        <label>Ambiente
          <select value={filters.ambienteId} onChange={(event) => updateFilter("ambienteId", event.target.value)}>
            <option value="">Todos</option>
            {ambientes.map((ambiente) => <option key={ambiente.id} value={ambiente.id}>{ambiente.nome}</option>)}
          </select>
        </label>
        <label>Status
          <select value={filters.ativo} onChange={(event) => updateFilter("ativo", event.target.value)}>
            <option value="true">Ativas</option>
            <option value="false">Inativas</option>
            <option value="all">Todas</option>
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
              <th>Tipo</th>
              <th>Ambiente</th>
              <th>Curso</th>
              <th>Vigencia</th>
              <th>Status</th>
              <th>Acoes</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr><td colSpan="6" className="empty-state">Carregando regras...</td></tr>
            ) : regras.length ? (
              regras.map((regra) => (
                <tr key={regra.id}>
                  <td>{formatTipo(regra.tipo)}</td>
                  <td>{regra.ambienteNome}<br /><span className="muted-text">{regra.territorioCampus || "-"}</span></td>
                  <td>{regra.curso || "-"}</td>
                  <td>{formatDateTime(regra.inicioEm)}<br />{formatDateTime(regra.fimEm)}</td>
                  <td><span className={`status-badge ${regra.ativo ? "active" : "inactive"}`}>{regra.ativo ? "Ativa" : "Inativa"}</span></td>
                  <td>
                    <div className="table-actions">
                      <button className="icon-button" onClick={() => setDetails(regra)} type="button">Detalhes</button>
                      <button className="icon-button" onClick={() => openEditModal(regra)} type="button">Editar</button>
                      {regra.ativo ? (
                        <button className="icon-button danger" onClick={() => inativarRegra(regra)} type="button">Inativar</button>
                      ) : (
                        <button className="icon-button" onClick={() => ativarRegra(regra)} type="button">Ativar</button>
                      )}
                    </div>
                  </td>
                </tr>
              ))
            ) : (
              <tr><td colSpan="6" className="empty-state">Nenhuma regra encontrada.</td></tr>
            )}
          </tbody>
        </table>
      </div>

      {modal.open ? (
        <div className="modal-backdrop">
          <section className="modal-card ambiente-modal-card">
            <div className="modal-header">
              <h2>{modal.mode === "edit" ? "Editar Regra" : "Nova Regra"}</h2>
              <button className="close-button" onClick={() => setModal({ open: false, mode: "create", regra: null })} type="button">x</button>
            </div>
            <form className="modal-form" onSubmit={submitRegra}>
              <div className="modal-grid">
                <label><span className="label-text">Tipo <span className="required">*</span></span>
                  <select required value={form.tipo} onChange={(event) => updateField("tipo", event.target.value)}>
                    {tipoOptions.map((tipo) => <option key={tipo.value} value={tipo.value}>{tipo.label}</option>)}
                  </select>
                </label>
                <label><span className="label-text">Ambiente <span className="required">*</span></span>
                  <select required value={form.ambienteId} onChange={(event) => updateField("ambienteId", event.target.value)}>
                    <option value="">Selecione</option>
                    {ambientes.map((ambiente) => <option key={ambiente.id} value={ambiente.id}>{ambiente.nome} - {ambiente.territorioCampus}</option>)}
                  </select>
                </label>
              </div>

              {selectedAmbiente ? (
                <div className="environment-facts">
                  <span>{selectedAmbiente.tipo}</span>
                  <span>{selectedAmbiente.capacidade} pessoas</span>
                  <span>{selectedAmbiente.territorioCampus}</span>
                </div>
              ) : null}

              {form.tipo === "EXCLUSIVIDADE" ? (
                <label><span className="label-text">Curso <span className="required">*</span></span>
                  <input required maxLength="120" value={form.curso} onChange={(event) => updateField("curso", event.target.value)} />
                </label>
              ) : null}

              <div className="modal-grid">
                <label><span className="label-text">Inicio <span className="required">*</span></span>
                  <input required type="datetime-local" value={form.inicioEm} onChange={(event) => updateField("inicioEm", event.target.value)} />
                </label>
                <label><span className="label-text">Fim <span className="required">*</span></span>
                  <input required type="datetime-local" value={form.fimEm} onChange={(event) => updateField("fimEm", event.target.value)} />
                </label>
              </div>

              <label>Descricao
                <textarea maxLength="500" value={form.descricao} onChange={(event) => updateField("descricao", event.target.value)} />
              </label>

              <label className="checkbox-option flat">
                <input checked={form.ativo} onChange={(event) => updateField("ativo", event.target.checked)} type="checkbox" />
                <span>Regra ativa</span>
              </label>

              <div className="modal-actions">
                <button className="secondary-button" onClick={() => setModal({ open: false, mode: "create", regra: null })} type="button">Cancelar</button>
                <button className="primary-button" disabled={busy} type="submit">{busy ? "Salvando..." : "Salvar"}</button>
              </div>
            </form>
          </section>
        </div>
      ) : null}

      {details ? (
        <div className="modal-backdrop">
          <section className="modal-card resource-modal-card">
            <div className="modal-header">
              <h2>Detalhes da Regra</h2>
              <button className="close-button" onClick={() => setDetails(null)} type="button">x</button>
            </div>
            <div className="details-list">
              <p><strong>Tipo:</strong> {formatTipo(details.tipo)}</p>
              <p><strong>Ambiente:</strong> {details.ambienteNome}</p>
              <p><strong>Campus:</strong> {details.territorioCampus || "-"}</p>
              <p><strong>Curso:</strong> {details.curso || "-"}</p>
              <p><strong>Inicio:</strong> {formatDateTime(details.inicioEm)}</p>
              <p><strong>Fim:</strong> {formatDateTime(details.fimEm)}</p>
              <p><strong>Status:</strong> {details.ativo ? "Ativa" : "Inativa"}</p>
              <p><strong>Descricao:</strong> {details.descricao || "-"}</p>
            </div>
          </section>
        </div>
      ) : null}
    </section>
  );
}

function buildQuery(filters) {
  const params = new URLSearchParams();
  if (filters.ativo !== "all") params.set("ativo", filters.ativo);
  if (filters.ambienteId) params.set("ambienteId", filters.ambienteId);
  if (filters.tipo) params.set("tipo", filters.tipo);
  const query = params.toString();
  return query ? `?${query}` : "";
}

async function fetchRegras(filters) {
  if (filters.ativo !== "all") {
    return apiRequest(`/regras${buildQuery(filters)}`);
  }

  const [ativas, inativas] = await Promise.all([
    apiRequest(`/regras${buildQuery({ ...filters, ativo: "true" })}`),
    apiRequest(`/regras${buildQuery({ ...filters, ativo: "false" })}`)
  ]);
  return [...ativas, ...inativas].sort((a, b) => a.ambienteNome.localeCompare(b.ambienteNome));
}

function toLocalInput(value) {
  if (!value) return "";
  const date = new Date(value);
  date.setMinutes(date.getMinutes() - date.getTimezoneOffset());
  return date.toISOString().slice(0, 16);
}

function formatDateTime(value) {
  return new Intl.DateTimeFormat("pt-BR", {
    dateStyle: "short",
    timeStyle: "short"
  }).format(new Date(value));
}

function formatTipo(tipo) {
  return tipo === "EXCLUSIVIDADE" ? "Exclusividade" : "Bloqueio institucional";
}
