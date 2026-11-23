import { useEffect, useState } from "react";
import { apiRequest } from "../api/client";
import { useFeedback } from "../components/FeedbackProvider";
import { Pagination, usePagination } from "../components/Pagination";
import { resolveMessage } from "./UsuariosPage";
import { formatAmbienteTipo } from "../utils/labels";

const emptyAmbienteForm = {
  nome: "",
  tipo: "",
  capacidade: "",
  territorioCampus: "",
  recursoIds: [],
  observacoes: ""
};

const emptyResourceForm = {
  nome: "",
  descricao: ""
};

const defaultTipos = ["SALA", "LAB", "AUDITORIO", "MULTIMIDIA"];

export function AmbientesPage() {
  const { ask, showToast } = useFeedback();
  const [ambientes, setAmbientes] = useState([]);
  const { pageItems, controls } = usePagination(ambientes);
  const [recursos, setRecursos] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  const [filters, setFilters] = useState({
    ativo: "true",
    nome: "",
    tipo: "",
    campus: "",
    recursoId: ""
  });
  const [ambienteModal, setAmbienteModal] = useState({ open: false, mode: "create", id: null });
  const [ambienteForm, setAmbienteForm] = useState(emptyAmbienteForm);
  const [resourceModalOpen, setResourceModalOpen] = useState(false);
  const [resourceForm, setResourceForm] = useState(emptyResourceForm);
  const [tipoModalOpen, setTipoModalOpen] = useState(false);
  const [novoTipo, setNovoTipo] = useState("");
  const [customTipos, setCustomTipos] = useState([]);
  const [busy, setBusy] = useState(false);

  const tipoOptions = buildTipoOptions(ambientes, customTipos);

  async function loadAmbientes(nextFilters = filters) {
    setLoading(true);
    setError("");
    try {
      const ambientesPromise = fetchAmbientes(nextFilters);
      const [ambientesResponse, recursosResponse] = await Promise.all([
        ambientesPromise,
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
    controls.setPage(1);
    loadAmbientes();
  }

  function clearFilters() {
    controls.setPage(1);
    const nextFilters = { ativo: "true", nome: "", tipo: "", campus: "", recursoId: "" };
    setFilters(nextFilters);
    loadAmbientes(nextFilters);
  }

  function openCreateModal() {
    setAmbienteForm(emptyAmbienteForm);
    setAmbienteModal({ open: true, mode: "create", id: null });
    setError("");
  }

  function openEditModal(ambiente) {
    setAmbienteForm({
      nome: ambiente.nome,
      tipo: ambiente.tipo,
      capacidade: ambiente.capacidade,
      territorioCampus: ambiente.territorioCampus || "",
      recursoIds: ambiente.recursos?.map((recurso) => recurso.id) || [],
      observacoes: ambiente.observacoes || ""
    });
    setAmbienteModal({ open: true, mode: "edit", id: ambiente.id });
    setError("");
  }

  function updateAmbienteField(field, value) {
    setAmbienteForm((current) => ({ ...current, [field]: value }));
  }

  function toggleRecurso(recursoId) {
    setAmbienteForm((current) => {
      const selected = current.recursoIds.includes(recursoId);
      return {
        ...current,
        recursoIds: selected
          ? current.recursoIds.filter((idSelecionado) => idSelecionado !== recursoId)
          : [...current.recursoIds, recursoId]
      };
    });
  }

  async function submitAmbiente(event) {
    event.preventDefault();
    const nome = ambienteForm.nome.trim().toLowerCase();
    const duplicado = ambientes.some((ambiente) =>
      ambiente.id !== ambienteModal.id
      && ambiente.nome.trim().toLowerCase() === nome
    );
    if (duplicado) {
      showToast("Já existe um ambiente cadastrado com este nome.", "error");
      return;
    }
    setBusy(true);
    setError("");
    try {
      const payload = {
        ...ambienteForm,
        capacidade: Number(ambienteForm.capacidade)
      };

      if (ambienteModal.mode === "edit") {
        await apiRequest(`/ambientes/${ambienteModal.id}`, { method: "PUT", body: JSON.stringify(payload) });
        showToast("Ambiente atualizado.");
      } else {
        await apiRequest("/ambientes", { method: "POST", body: JSON.stringify(payload) });
        showToast("Ambiente criado.");
      }

      setAmbienteModal({ open: false, mode: "create", id: null });
      await loadAmbientes();
    } catch (requestError) {
      showToast(resolveMessage(requestError), "error");
    } finally {
      setBusy(false);
    }
  }

  async function criarRecurso(event) {
    event.preventDefault();
    const nome = resourceForm.nome.trim().toLowerCase();
    if (recursos.some((recurso) => recurso.nome.trim().toLowerCase() === nome)) {
      showToast("Já existe um recurso cadastrado com este nome.", "error");
      return;
    }
    setBusy(true);
    setError("");
    try {
      const created = await apiRequest("/recursos", {
        method: "POST",
        body: JSON.stringify(resourceForm)
      });
      setRecursos((current) => [...current, created].sort((a, b) => a.nome.localeCompare(b.nome)));
      setAmbienteForm((current) => ({ ...current, recursoIds: [...current.recursoIds, created.id] }));
      setResourceForm(emptyResourceForm);
      setResourceModalOpen(false);
      showToast("Recurso criado e selecionado.");
    } catch (requestError) {
      showToast(resolveMessage(requestError), "error");
    } finally {
      setBusy(false);
    }
  }

  function criarTipo(event) {
    event.preventDefault();
    const normalizedTipo = novoTipo.trim().toUpperCase();
    if (!normalizedTipo) {
      return;
    }

    setCustomTipos((current) => current.includes(normalizedTipo) ? current : [...current, normalizedTipo]);
    setAmbienteForm((current) => ({ ...current, tipo: normalizedTipo }));
    setNovoTipo("");
    setTipoModalOpen(false);
    showToast("Tipo criado e selecionado.");
  }

  async function inativarAmbiente(id) {
    const confirmed = await ask({
      title: "Inativar ambiente",
      message: "Deseja inativar este ambiente?",
      confirmLabel: "Inativar"
    });
    if (!confirmed) {
      return;
    }
    await runAction(() => apiRequest(`/ambientes/${id}/inativar`, { method: "PATCH" }), "Ambiente inativado.");
  }

  async function ativarAmbiente(id) {
    await runAction(() => apiRequest(`/ambientes/${id}/ativar`, { method: "PATCH" }), "Ambiente ativado.");
  }

  async function runAction(action, message) {
    setError("");
    try {
      await action();
      if (message) {
        showToast(message);
      }
      await loadAmbientes();
    } catch (requestError) {
      showToast(resolveMessage(requestError), "error");
    }
  }

  return (
    <section className="panel">
      <div className="page-header">
        <div>
          <h1>Ambientes</h1>
          <p>Cadastro e gestão dos ambientes reserváveis</p>
        </div>
        <button className="primary-button link-button" onClick={openCreateModal} type="button">
          <span className="button-symbol">+</span>
          Novo Ambiente
        </button>
      </div>

      <form className="filters-bar" onSubmit={submitFilters}>
        <label>Nome
          <input value={filters.nome} onChange={(event) => updateFilter("nome", event.target.value)} placeholder="Buscar por nome" />
        </label>
        <label>Tipo
          <input value={filters.tipo} onChange={(event) => updateFilter("tipo", event.target.value)} placeholder="Laboratório, sala..." />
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

      {error ? <div className="error-banner">{error}</div> : null}

      {loading ? (
        <div className="empty-state spacious">Carregando ambientes...</div>
      ) : ambientes.length ? (
        <div className="ambiente-grid">
          {pageItems.map((ambiente) => (
            <article className={`ambiente-card ${ambiente.ativo ? "" : "inactive"}`} key={ambiente.id}>
              <div className="ambiente-card-top">
                <div>
                  <h2>{ambiente.nome}</h2>
                  <span className="type-pill">{formatAmbienteTipo(ambiente.tipo)}</span>
                </div>
                <div className="card-actions">
                  <button className="ghost-icon" onClick={() => openEditModal(ambiente)} title="Editar" type="button">Editar</button>
                  {ambiente.ativo ? (
                    <button className="ghost-icon danger" onClick={() => inativarAmbiente(ambiente.id)} title="Inativar" type="button">Inativar</button>
                  ) : (
                    <button className="ghost-icon success" onClick={() => ativarAmbiente(ambiente.id)} title="Ativar" type="button">Ativar</button>
                  )}
                </div>
              </div>

              <div className="ambiente-meta">
                <span>{ambiente.capacidade} pessoas</span>
                <span>{ambiente.territorioCampus}</span>
              </div>

              <div className="chip-list">
                {ambiente.recursos?.length ? ambiente.recursos.map((recurso) => (
                  <span className="resource-chip outline" key={recurso.id}>{recurso.nome}</span>
                )) : <span className="muted-text">Sem recursos</span>}
              </div>

              <div className="ambiente-card-footer">
                <span className={`status-dot ${ambiente.ativo ? "active" : "inactive"}`}>{ambiente.ativo ? "Ativo" : "Inativo"}</span>
              </div>
            </article>
          ))}
        </div>
      ) : (
        <div className="empty-state spacious">Nenhum ambiente cadastrado.</div>
      )}
      {!loading && <Pagination {...controls} />}

      {ambienteModal.open ? (
        <div className="modal-backdrop">
          <section className="modal-card ambiente-modal-card">
            <div className="modal-header">
              <h2>{ambienteModal.mode === "edit" ? "Editar Ambiente" : "Novo Ambiente"}</h2>
              <button className="close-button" onClick={() => setAmbienteModal({ open: false, mode: "create", id: null })} type="button">x</button>
            </div>

            <form className="modal-form" onSubmit={submitAmbiente}>
              <div className="modal-grid">
                <label><span className="label-text">Nome <span className="required">*</span></span>
                  <input required placeholder="Ex: B203" value={ambienteForm.nome} onChange={(event) => updateAmbienteField("nome", event.target.value)} />
                </label>
                <label><span className="label-text">Tipo <span className="required">*</span></span>
                  <span className="field-with-action">
                    <select required value={ambienteForm.tipo} onChange={(event) => updateAmbienteField("tipo", event.target.value)}>
                      <option value="">Selecione</option>
                      {tipoOptions.map((tipo) => (
                        <option key={tipo} value={tipo}>{formatTipo(tipo)}</option>
                      ))}
                    </select>
                    <button className="add-resource-button" onClick={() => setTipoModalOpen(true)} title="Adicionar tipo" type="button">+</button>
                  </span>
                </label>
                <label><span className="label-text">Capacidade <span className="required">*</span></span>
                  <input required min="1" type="number" value={ambienteForm.capacidade} onChange={(event) => updateAmbienteField("capacidade", event.target.value)} />
                </label>
                <label><span className="label-text">Campus <span className="required">*</span></span>
                  <input required placeholder="Ex: Campus Central" value={ambienteForm.territorioCampus} onChange={(event) => updateAmbienteField("territorioCampus", event.target.value)} />
                </label>
              </div>

              <fieldset className="resource-fieldset flat">
                <legend>
                  Recursos
                  <button className="add-resource-button" onClick={() => setResourceModalOpen(true)} title="Adicionar recurso" type="button">+</button>
                </legend>
                <div className="checkbox-grid resource-checkboxes">
                  {recursos.length ? recursos.map((recurso) => (
                    <label className="checkbox-option flat" key={recurso.id}>
                      <input checked={ambienteForm.recursoIds.includes(recurso.id)} onChange={() => toggleRecurso(recurso.id)} type="checkbox" />
                      <span>{recurso.nome}</span>
                    </label>
                  )) : <span className="empty-state">Nenhum recurso cadastrado.</span>}
                </div>
              </fieldset>

              <label>Observações
                <textarea placeholder="Informações adicionais..." value={ambienteForm.observacoes} onChange={(event) => updateAmbienteField("observacoes", event.target.value)} />
              </label>

              <div className="modal-actions">
                <button className="secondary-button" onClick={() => setAmbienteModal({ open: false, mode: "create", id: null })} type="button">Cancelar</button>
                <button className="primary-button" disabled={busy} type="submit">{busy ? "Salvando..." : ambienteModal.mode === "edit" ? "Salvar" : "Criar"}</button>
              </div>
            </form>
          </section>
        </div>
      ) : null}

      {resourceModalOpen ? (
        <div className="modal-backdrop nested">
          <section className="modal-card resource-modal-card">
            <div className="modal-header">
              <h2>Novo Recurso</h2>
              <button className="close-button" onClick={() => setResourceModalOpen(false)} type="button">x</button>
            </div>
            <form className="modal-form" onSubmit={criarRecurso}>
              <label><span className="label-text">Nome <span className="required">*</span></span>
                <input required placeholder="Ex: TV" value={resourceForm.nome} onChange={(event) => setResourceForm((current) => ({ ...current, nome: event.target.value }))} />
              </label>
              <label>Descrição
                <input placeholder="Opcional" value={resourceForm.descricao} onChange={(event) => setResourceForm((current) => ({ ...current, descricao: event.target.value }))} />
              </label>
              <div className="modal-actions">
                <button className="secondary-button" onClick={() => setResourceModalOpen(false)} type="button">Cancelar</button>
                <button className="primary-button" disabled={busy} type="submit">Criar</button>
              </div>
            </form>
          </section>
        </div>
      ) : null}

      {tipoModalOpen ? (
        <div className="modal-backdrop nested">
          <section className="modal-card resource-modal-card">
            <div className="modal-header">
              <h2>Novo Tipo</h2>
              <button className="close-button" onClick={() => setTipoModalOpen(false)} type="button">x</button>
            </div>
            <form className="modal-form" onSubmit={criarTipo}>
              <label><span className="label-text">Nome <span className="required">*</span></span>
                <input required placeholder="Ex: Biblioteca" value={novoTipo} onChange={(event) => setNovoTipo(event.target.value)} />
              </label>
              <div className="modal-actions">
                <button className="secondary-button" onClick={() => setTipoModalOpen(false)} type="button">Cancelar</button>
                <button className="primary-button" type="submit">Criar</button>
              </div>
            </form>
          </section>
        </div>
      ) : null}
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

async function fetchAmbientes(filters) {
  if (filters.ativo !== "all") {
    return apiRequest(`/ambientes${buildAmbienteQuery(filters)}`);
  }

  const [ativos, inativos] = await Promise.all([
    apiRequest(`/ambientes${buildAmbienteQuery({ ...filters, ativo: "true" })}`),
    apiRequest(`/ambientes${buildAmbienteQuery({ ...filters, ativo: "false" })}`)
  ]);

  return [...ativos, ...inativos].sort((a, b) => a.nome.localeCompare(b.nome));
}

function buildTipoOptions(ambientes, customTipos) {
  const values = new Set(defaultTipos);
  ambientes.forEach((ambiente) => {
    if (ambiente.tipo) {
      values.add(ambiente.tipo);
    }
  });
  customTipos.forEach((tipo) => values.add(tipo));
  return Array.from(values).sort((a, b) => a.localeCompare(b));
}

function formatTipo(tipo) {
  return formatAmbienteTipo(tipo)
    .toLowerCase()
    .split(/[\s_-]+/)
    .filter(Boolean)
    .map((part) => part.charAt(0).toUpperCase() + part.slice(1))
    .join(" ");
}
