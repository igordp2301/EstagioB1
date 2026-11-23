import { useEffect, useMemo, useState } from "react";
import { apiRequest } from "../api/client";
import { useFeedback } from "../components/FeedbackProvider";
import { Pagination, usePagination } from "../components/Pagination";
import { resolveMessage } from "./UsuariosPage";

const emptyForm = {
  nome: "",
  descricao: ""
};

export function RecursosPage() {
  const { ask, showToast } = useFeedback();
  const [recursos, setRecursos] = useState([]);
  const [search, setSearch] = useState("");
  const [modal, setModal] = useState({ open: false, mode: "create", recurso: null });
  const [form, setForm] = useState(emptyForm);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);

  const filteredRecursos = useMemo(() => {
    const term = search.trim().toLowerCase();
    if (!term) {
      return recursos;
    }
    return recursos.filter((recurso) =>
      recurso.nome.toLowerCase().includes(term)
      || (recurso.descricao || "").toLowerCase().includes(term)
    );
  }, [recursos, search]);
  const { pageItems, controls } = usePagination(filteredRecursos);

  async function loadRecursos() {
    setLoading(true);
    setError("");
    try {
      setRecursos(await apiRequest("/recursos"));
    } catch (requestError) {
      setError(resolveMessage(requestError));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadRecursos();
  }, []);

  function openCreateModal() {
    setForm(emptyForm);
    setModal({ open: true, mode: "create", recurso: null });
    setError("");
  }

  function openEditModal(recurso) {
    setForm({
      nome: recurso.nome,
      descricao: recurso.descricao || ""
    });
    setModal({ open: true, mode: "edit", recurso });
    setError("");
  }

  async function submitRecurso(event) {
    event.preventDefault();
    const nome = form.nome.trim().toLowerCase();
    if (recursos.some((recurso) => recurso.id !== modal.recurso?.id && recurso.nome.trim().toLowerCase() === nome)) {
      showToast("Já existe um recurso cadastrado com este nome.", "error");
      return;
    }
    setBusy(true);
    setError("");

    try {
      if (modal.mode === "edit") {
        await apiRequest(`/recursos/${modal.recurso.id}`, { method: "PUT", body: JSON.stringify(form) });
        showToast("Recurso atualizado.");
      } else {
        await apiRequest("/recursos", { method: "POST", body: JSON.stringify(form) });
        showToast("Recurso criado.");
      }

      setModal({ open: false, mode: "create", recurso: null });
      await loadRecursos();
    } catch (requestError) {
      showToast(resolveMessage(requestError), "error");
    } finally {
      setBusy(false);
    }
  }

  async function excluirRecurso(recurso) {
    const confirmed = await ask({
      title: "Excluir recurso",
      message: `Deseja excluir o recurso “${recurso.nome}”?`,
      confirmLabel: "Excluir"
    });
    if (!confirmed) {
      return;
    }

    setError("");
    try {
      await apiRequest(`/recursos/${recurso.id}`, { method: "DELETE" });
      showToast("Recurso excluído.");
      await loadRecursos();
    } catch (requestError) {
      showToast(resolveMessage(requestError), "error");
    }
  }

  return (
    <section className="panel">
      <div className="page-header">
        <div>
          <h1>Recursos</h1>
          <p>Gerencie os recursos vinculados aos ambientes</p>
        </div>
        <button className="primary-button link-button" onClick={openCreateModal} type="button">
          <span className="button-symbol">+</span>
          Novo Recurso
        </button>
      </div>

      <form className="filters-bar recursos-filter" onSubmit={(event) => event.preventDefault()}>
        <label>Buscar
          <input value={search} onChange={(event) => { setSearch(event.target.value); controls.setPage(1); }} placeholder="Nome ou descrição" />
        </label>
      </form>

      {error ? <div className="error-banner">{error}</div> : null}

      <div className="table-card">
        <table className="data-table recursos-table">
          <thead>
            <tr>
              <th>Nome</th>
              <th>Descrição</th>
              <th>Ações</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr><td colSpan="3" className="empty-state">Carregando recursos...</td></tr>
            ) : filteredRecursos.length ? (
              pageItems.map((recurso) => (
                <tr key={recurso.id}>
                  <td><strong>{recurso.nome}</strong></td>
                  <td>{recurso.descricao || <span className="muted-text">Sem descrição</span>}</td>
                  <td>
                    <div className="table-actions">
                      <button className="icon-button" onClick={() => openEditModal(recurso)} type="button">Editar</button>
                      <button className="icon-button danger" onClick={() => excluirRecurso(recurso)} type="button">Excluir</button>
                    </div>
                  </td>
                </tr>
              ))
            ) : (
              <tr><td colSpan="3" className="empty-state">Nenhum recurso encontrado.</td></tr>
            )}
          </tbody>
        </table>
      </div>
      {!loading && <Pagination {...controls} />}

      {modal.open ? (
        <div className="modal-backdrop">
          <section className="modal-card resource-modal-card">
            <div className="modal-header">
              <h2>{modal.mode === "edit" ? "Editar Recurso" : "Novo Recurso"}</h2>
              <button className="close-button" onClick={() => setModal({ open: false, mode: "create", recurso: null })} type="button">x</button>
            </div>
            <form className="modal-form" onSubmit={submitRecurso}>
              <label><span className="label-text">Nome <span className="required">*</span></span>
                <input required maxLength="80" value={form.nome} onChange={(event) => setForm((current) => ({ ...current, nome: event.target.value }))} />
              </label>
              <label>Descrição
                <textarea maxLength="255" value={form.descricao} onChange={(event) => setForm((current) => ({ ...current, descricao: event.target.value }))} />
              </label>
              <div className="modal-actions">
                <button className="secondary-button" onClick={() => setModal({ open: false, mode: "create", recurso: null })} type="button">Cancelar</button>
                <button className="primary-button" disabled={busy} type="submit">{busy ? "Salvando..." : "Salvar"}</button>
              </div>
            </form>
          </section>
        </div>
      ) : null}
    </section>
  );
}
