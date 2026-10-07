import { useEffect, useMemo, useState } from "react";
import { apiRequest } from "../api/client";
import { useAuth } from "../modules/auth/AuthContext";
import { resolveMessage } from "./UsuariosPage";

const emptyForm = {
  campus: "",
  ambienteId: "",
  inicioEm: "",
  fimEm: "",
  publicoPrevisto: "",
  finalidade: ""
};

const statusOptions = ["PENDENTE", "APROVADA", "REPROVADA", "CANCELADA", "CONCLUIDA"];

export function ReservasPage() {
  const { user } = useAuth();
  const isGestor = ["ADMIN", "GESTOR"].includes(user?.perfil);
  const isProfessor = user?.perfil === "PROFESSOR";
  const [reservas, setReservas] = useState([]);
  const [ambientes, setAmbientes] = useState([]);
  const [filters, setFilters] = useState({ status: "", ambienteId: "", data: "" });
  const [modal, setModal] = useState({ open: false, mode: "create", reserva: null });
  const [form, setForm] = useState(emptyForm);
  const [error, setError] = useState("");
  const [feedback, setFeedback] = useState("");
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const campusOptions = useMemo(() => buildCampusOptions(ambientes), [ambientes]);
  const selectedAmbiente = useMemo(
    () => ambientes.find((ambiente) => ambiente.id === form.ambienteId) || null,
    [ambientes, form.ambienteId]
  );
  const publicoExcedeCapacidade = Boolean(
    selectedAmbiente
    && form.publicoPrevisto
    && Number(form.publicoPrevisto) > selectedAmbiente.capacidade
  );
  const ambientesDoCampus = useMemo(
    () => ambientes.filter((ambiente) => ambiente.territorioCampus === form.campus),
    [ambientes, form.campus]
  );

  async function loadData(nextFilters = filters) {
    setLoading(true);
    setError("");
    try {
      const [reservasResponse, ambientesResponse] = await Promise.all([
        apiRequest(`/reservas${buildQuery(nextFilters)}`),
        apiRequest("/ambientes?ativo=true")
      ]);
      setReservas(reservasResponse);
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

  function openCreateModal() {
    setForm(emptyForm);
    setModal({ open: true, mode: "create", reserva: null });
    setError("");
    setFeedback("");
  }

  function openEditModal(reserva) {
    const ambiente = ambientes.find((item) => item.id === reserva.ambienteId);
    setForm({
      campus: ambiente?.territorioCampus || "",
      ambienteId: reserva.ambienteId || "",
      inicioEm: toLocalInput(reserva.inicioEm),
      fimEm: toLocalInput(reserva.fimEm),
      publicoPrevisto: reserva.publicoPrevisto || "",
      finalidade: reserva.finalidade || ""
    });
    setModal({ open: true, mode: "edit", reserva });
    setError("");
    setFeedback("");
  }

  async function submitReserva(event) {
    event.preventDefault();
    if (publicoExcedeCapacidade) {
      setError("Publico previsto excede a capacidade do ambiente selecionado.");
      return;
    }
    setBusy(true);
    setError("");
    try {
      const payload = {
        ambienteId: form.ambienteId,
        inicioEm: new Date(form.inicioEm).toISOString(),
        fimEm: new Date(form.fimEm).toISOString(),
        publicoPrevisto: form.publicoPrevisto ? Number(form.publicoPrevisto) : null,
        finalidade: form.finalidade
      };

      if (modal.mode === "edit") {
        await apiRequest(`/reservas/${modal.reserva.id}`, { method: "PUT", body: JSON.stringify(payload) });
        setFeedback("Reserva editada e enviada para analise.");
      } else {
        await apiRequest("/reservas", { method: "POST", body: JSON.stringify(payload) });
        setFeedback("Solicitacao de reserva registrada.");
      }

      setModal({ open: false, mode: "create", reserva: null });
      await loadData();
    } catch (requestError) {
      setError(resolveMessage(requestError));
    } finally {
      setBusy(false);
    }
  }

  async function runReservaAction(action, message) {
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

  async function cancelarReserva(reserva) {
    const motivo = window.prompt("Motivo do cancelamento (opcional):") || "";
    await runReservaAction(
      () => apiRequest(`/reservas/${reserva.id}/cancelar`, { method: "PATCH", body: JSON.stringify({ motivo }) }),
      "Reserva cancelada."
    );
  }

  async function aprovarReserva(reserva) {
    if (!window.confirm("Deseja aprovar esta reserva?")) {
      return;
    }
    await runReservaAction(() => apiRequest(`/reservas/${reserva.id}/aprovar`, { method: "PATCH" }), "Reserva aprovada.");
  }

  async function reprovarReserva(reserva) {
    const justificativa = window.prompt("Informe a justificativa da reprovacao:");
    if (!justificativa?.trim()) {
      return;
    }
    await runReservaAction(
      () => apiRequest(`/reservas/${reserva.id}/reprovar`, { method: "PATCH", body: JSON.stringify({ justificativa }) }),
      "Reserva reprovada."
    );
  }

  function submitFilters(event) {
    event.preventDefault();
    loadData();
  }

  function clearFilters() {
    const nextFilters = { status: "", ambienteId: "", data: "" };
    setFilters(nextFilters);
    loadData(nextFilters);
  }

  return (
    <section className="panel">
      <div className="page-header">
        <div>
          <h1>Reservas</h1>
          <p>{isGestor ? "Analise solicitacoes e acompanhe o uso dos ambientes" : "Solicite e acompanhe suas reservas"}</p>
        </div>
        {isProfessor ? (
          <button className="primary-button link-button" onClick={openCreateModal} type="button">
            <span className="button-symbol">+</span>
            Nova Reserva
          </button>
        ) : null}
      </div>

      <form className="filters-bar" onSubmit={submitFilters}>
        <label>Status
          <select value={filters.status} onChange={(event) => setFilters((current) => ({ ...current, status: event.target.value }))}>
            <option value="">Todos</option>
            {statusOptions.map((status) => <option key={status} value={status}>{formatStatus(status)}</option>)}
          </select>
        </label>
        <label>Ambiente
          <select value={filters.ambienteId} onChange={(event) => setFilters((current) => ({ ...current, ambienteId: event.target.value }))}>
            <option value="">Todos</option>
            {ambientes.map((ambiente) => <option key={ambiente.id} value={ambiente.id}>{ambiente.nome}</option>)}
          </select>
        </label>
        <label>Data
          <input type="date" value={filters.data} onChange={(event) => setFilters((current) => ({ ...current, data: event.target.value }))} />
        </label>
        <div className="filters-actions">
          <button className="primary-button compact" type="submit">Filtrar</button>
          <button className="secondary-button compact" onClick={clearFilters} type="button">Limpar</button>
        </div>
      </form>

      {feedback ? <div className="success-banner">{feedback}</div> : null}
      {error ? <div className="error-banner">{error}</div> : null}

      <div className="table-card">
        <table className="data-table reservas-table">
          <thead>
            <tr>
              <th>Ambiente</th>
              <th>Solicitante</th>
              <th>Data</th>
              <th>Horario</th>
              <th>Finalidade</th>
              <th>Status</th>
              <th>Acoes</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr><td colSpan="7" className="empty-state">Carregando reservas...</td></tr>
            ) : reservas.length ? (
              reservas.map((reserva) => (
                <tr key={reserva.id}>
                  <td>{reserva.ambienteNome}</td>
                  <td>{reserva.solicitanteNome}</td>
                  <td>{formatDate(reserva.inicioEm)}</td>
                  <td>{formatTime(reserva.inicioEm)} - {formatTime(reserva.fimEm)}</td>
                  <td>{reserva.finalidade}</td>
                  <td><span className={`status-badge ${statusClass(reserva.status)}`}>{formatStatus(reserva.status)}</span></td>
                  <td>
                    <div className="table-actions">
                      {isProfessor && canEdit(reserva) ? <button className="icon-button" onClick={() => openEditModal(reserva)} type="button">Editar</button> : null}
                      {isProfessor && canEdit(reserva) ? <button className="icon-button danger" onClick={() => cancelarReserva(reserva)} type="button">Cancelar</button> : null}
                      {isGestor && reserva.status === "PENDENTE" ? <button className="icon-button" onClick={() => aprovarReserva(reserva)} type="button">Aprovar</button> : null}
                      {isGestor && reserva.status === "PENDENTE" ? <button className="icon-button danger" onClick={() => reprovarReserva(reserva)} type="button">Reprovar</button> : null}
                      {!canEdit(reserva) && !(isGestor && reserva.status === "PENDENTE") ? <span className="muted-text">Sem acoes</span> : null}
                    </div>
                  </td>
                </tr>
              ))
            ) : (
              <tr><td colSpan="7" className="empty-state">Nenhuma reserva encontrada.</td></tr>
            )}
          </tbody>
        </table>
      </div>

      {modal.open ? (
        <div className="modal-backdrop">
          <section className="modal-card ambiente-modal-card">
            <div className="modal-header">
              <h2>{modal.mode === "edit" ? "Editar Reserva" : "Nova Reserva"}</h2>
              <button className="close-button" onClick={() => setModal({ open: false, mode: "create", reserva: null })} type="button">x</button>
            </div>
            <form className="modal-form" onSubmit={submitReserva}>
              <section className="reservation-environment-picker">
                <div className="environment-selectors">
                  <label><span className="label-text">Campus <span className="required">*</span></span>
                    <select
                      required
                      value={form.campus}
                      onChange={(event) => setForm((current) => ({ ...current, campus: event.target.value, ambienteId: "" }))}
                    >
                      <option value="">Selecione</option>
                      {campusOptions.map((campus) => <option key={campus} value={campus}>{campus}</option>)}
                    </select>
                  </label>

                  <label><span className="label-text">Sala <span className="required">*</span></span>
                    <select
                      disabled={!form.campus}
                      required
                      value={form.ambienteId}
                      onChange={(event) => setForm((current) => ({ ...current, ambienteId: event.target.value }))}
                    >
                      <option value="">Selecione</option>
                      {ambientesDoCampus.map((ambiente) => <option key={ambiente.id} value={ambiente.id}>{ambiente.nome}</option>)}
                    </select>
                  </label>
                </div>

                <div className="environment-details-panel">
                  {selectedAmbiente ? (
                    <>
                      <div className="environment-details-header">
                        <div>
                          <span className="type-pill">{selectedAmbiente.tipo}</span>
                          <h3>{selectedAmbiente.nome}</h3>
                        </div>
                        <span className={`status-dot ${selectedAmbiente.ativo ? "active" : "inactive"}`}>
                          {selectedAmbiente.ativo ? "Ativo" : "Inativo"}
                        </span>
                      </div>

                      <div className="environment-facts">
                        <span><strong>{selectedAmbiente.capacidade}</strong> pessoas</span>
                        <span>{selectedAmbiente.territorioCampus}</span>
                      </div>

                      <div className="environment-resource-area">
                        <span className="environment-detail-label">Recursos</span>
                        <div className="chip-list">
                          {selectedAmbiente.recursos?.length ? selectedAmbiente.recursos.map((recurso) => (
                            <span className="resource-chip outline" key={recurso.id}>{recurso.nome}</span>
                          )) : <span className="muted-text">Sem recursos cadastrados</span>}
                        </div>
                      </div>

                      {selectedAmbiente.observacoes ? (
                        <p className="environment-observation">{selectedAmbiente.observacoes}</p>
                      ) : null}
                    </>
                  ) : (
                    <div className="empty-state environment-empty-state">Selecione um campus e uma sala para ver os detalhes do ambiente.</div>
                  )}
                </div>
              </section>
              <div className="modal-grid">
                <label><span className="label-text">Inicio <span className="required">*</span></span>
                  <input required type="datetime-local" value={form.inicioEm} onChange={(event) => setForm((current) => ({ ...current, inicioEm: event.target.value }))} />
                </label>
                <label><span className="label-text">Fim <span className="required">*</span></span>
                  <input required type="datetime-local" value={form.fimEm} onChange={(event) => setForm((current) => ({ ...current, fimEm: event.target.value }))} />
                </label>
              </div>
              <label>Publico previsto
                <input min="1" type="number" value={form.publicoPrevisto} onChange={(event) => setForm((current) => ({ ...current, publicoPrevisto: event.target.value }))} />
                {publicoExcedeCapacidade ? (
                  <span className="field-alert">Capacidade maxima deste ambiente: {selectedAmbiente.capacidade} pessoas.</span>
                ) : null}
              </label>
              <label><span className="label-text">Finalidade <span className="required">*</span></span>
                <textarea required maxLength="160" value={form.finalidade} onChange={(event) => setForm((current) => ({ ...current, finalidade: event.target.value }))} />
              </label>
              <div className="modal-actions">
                <button className="secondary-button" onClick={() => setModal({ open: false, mode: "create", reserva: null })} type="button">Cancelar</button>
                <button className="primary-button" disabled={busy || publicoExcedeCapacidade} type="submit">{busy ? "Salvando..." : "Solicitar"}</button>
              </div>
            </form>
          </section>
        </div>
      ) : null}
    </section>
  );
}

function buildQuery(filters) {
  const params = new URLSearchParams();
  if (filters.status) params.set("status", filters.status);
  if (filters.ambienteId) params.set("ambienteId", filters.ambienteId);
  if (filters.data) params.set("data", filters.data);
  const query = params.toString();
  return query ? `?${query}` : "";
}

function buildCampusOptions(ambientes) {
  return Array.from(new Set(
    ambientes
      .map((ambiente) => ambiente.territorioCampus)
      .filter(Boolean)
  )).sort((a, b) => a.localeCompare(b));
}

function canEdit(reserva) {
  return ["PENDENTE", "APROVADA"].includes(reserva.status) && new Date(reserva.inicioEm) > new Date();
}

function toLocalInput(value) {
  if (!value) return "";
  const date = new Date(value);
  date.setMinutes(date.getMinutes() - date.getTimezoneOffset());
  return date.toISOString().slice(0, 16);
}

function formatDate(value) {
  return new Intl.DateTimeFormat("pt-BR").format(new Date(value));
}

function formatTime(value) {
  return new Intl.DateTimeFormat("pt-BR", { hour: "2-digit", minute: "2-digit" }).format(new Date(value));
}

function formatStatus(status) {
  const labels = { PENDENTE: "Pendente", APROVADA: "Aprovada", REPROVADA: "Reprovada", CANCELADA: "Cancelada", CONCLUIDA: "Concluida" };
  return labels[status] || status;
}

function statusClass(status) {
  if (status === "APROVADA") return "active";
  if (status === "REPROVADA" || status === "CANCELADA") return "inactive";
  return "neutral";
}
