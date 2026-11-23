import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { apiRequest } from "../api/client";
import { useFeedback } from "../components/FeedbackProvider";
import { Pagination, usePagination } from "../components/Pagination";

export function UsuariosPage() {
  const { ask, showToast } = useFeedback();
  const [usuarios, setUsuarios] = useState([]);
  const { pageItems, controls } = usePagination(usuarios);
  const perfis = ["ADMIN", "GESTOR", "PROFESSOR"];
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  const [openActionsId, setOpenActionsId] = useState(null);
  const [filters, setFilters] = useState({
    ativo: "true",
    nome: "",
    email: "",
    perfil: ""
  });

  async function loadData(nextFilters = filters) {
    setLoading(true);
    setError("");
    try {
      const usuariosPromise = fetchUsuarios(nextFilters);
      const usuariosResponse = await usuariosPromise;
      setUsuarios(usuariosResponse);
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

  function submitFilters(event) {
    event.preventDefault();
    controls.setPage(1);
    loadData();
  }

  function clearFilters() {
    controls.setPage(1);
    const nextFilters = { ativo: "true", nome: "", email: "", perfil: "" };
    setFilters(nextFilters);
    loadData(nextFilters);
  }

  async function inativarUsuario(id) {
    const confirmed = await ask({
      title: "Inativar usuário",
      message: "Deseja inativar este usuário?",
      confirmLabel: "Inativar"
    });
    if (!confirmed) {
      return;
    }
    await runAction(() => apiRequest(`/users/${id}/inativar`, { method: "PATCH" }), "Usuário inativado.");
  }

  async function ativarUsuario(id) {
    await runAction(() => apiRequest(`/users/${id}/ativar`, { method: "PATCH" }), "Usuário ativado.");
  }

  async function atribuirPerfil(id, perfil) {
    await runAction(
      () => apiRequest(`/users/${id}/atribuir-perfil`, { method: "PATCH", body: JSON.stringify({ perfil }) }),
      "Perfil atribuído."
    );
  }

  async function removerPerfil(id) {
    await runAction(() => apiRequest(`/users/${id}/remover-perfil`, { method: "PATCH" }), "Perfil removido.");
  }

  async function runAction(action, message) {
    setError("");
    try {
      await action();
      showToast(message);
      await loadData();
    } catch (requestError) {
      showToast(resolveMessage(requestError), "error");
    }
  }

  return (
    <section className="panel">
      <div className="page-header">
        <div>
          <h1>Usuários</h1>
          <p>Gerencie os usuários e seus perfis de acesso</p>
        </div>
        <Link className="primary-button link-button" to="/usuarios/novo">
          <span className="button-symbol">♙</span>
          Cadastrar Usuário
        </Link>
      </div>

      <form className="filters-bar" onSubmit={submitFilters}>
        <label>Nome
          <input value={filters.nome} onChange={(event) => updateFilter("nome", event.target.value)} placeholder="Buscar por nome" />
        </label>
        <label>E-mail
          <input value={filters.email} onChange={(event) => updateFilter("email", event.target.value)} placeholder="Buscar por e-mail" />
        </label>
        <label>Perfil
          <select value={filters.perfil} onChange={(event) => updateFilter("perfil", event.target.value)}>
            <option value="">Todos</option>
            {perfis.map((perfil) => <option key={perfil} value={perfil}>{perfil}</option>)}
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

      <div className="table-card">
        <table className="data-table">
          <thead>
            <tr>
              <th>Nome</th>
              <th>E-mail</th>
              <th>Perfil</th>
              <th>Território/Curso</th>
              <th>Status</th>
              <th>Ações</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr><td colSpan="6" className="empty-state">Carregando usuários...</td></tr>
            ) : usuarios.length ? (
              pageItems.map((usuario) => (
                <tr key={usuario.id}>
                  <td>{usuario.nome}</td>
                  <td>{usuario.email}</td>
                  <td>
                    <span className={`profile-badge ${resolvePerfilClass(usuario.perfil)}`}>
                      {usuario.perfil || "SEM PERFIL"}
                    </span>
                  </td>
                  <td>{usuario.perfil === "PROFESSOR" ? usuario.curso || "-" : usuario.territorioCampus || "-"}</td>
                  <td>
                    <span className={`status-badge ${usuario.ativo ? "active" : "inactive"}`}>
                      {usuario.ativo ? "Ativo" : "Inativo"}
                    </span>
                  </td>
                  <td className="actions-cell">
                    <button
                      className="pencil-action"
                      onClick={() => setOpenActionsId((current) => current === usuario.id ? null : usuario.id)}
                      title="Ações"
                      type="button"
                    >
                      ✎
                    </button>
                    {openActionsId === usuario.id ? (
                      <div className="actions-popover">
                        <Link className="action-menu-item" to={`/usuarios/${usuario.id}/editar`}>Editar</Link>
                        {usuario.ativo ? (
                          <button className="action-menu-item" onClick={() => inativarUsuario(usuario.id)} type="button">Inativar</button>
                        ) : (
                          <button className="action-menu-item" onClick={() => ativarUsuario(usuario.id)} type="button">Ativar</button>
                        )}
                        <select
                          className="action-menu-select"
                          onChange={(event) => event.target.value && atribuirPerfil(usuario.id, event.target.value)}
                          value=""
                        >
                          <option value="">Atribuir perfil</option>
                          {perfis.map((perfil) => (
                            <option key={perfil} value={perfil}>{perfil}</option>
                          ))}
                        </select>
                        <button className="action-menu-item danger" onClick={() => removerPerfil(usuario.id)} type="button">Remover perfil</button>
                      </div>
                    ) : null}
                  </td>
                </tr>
              ))
            ) : (
              <tr><td colSpan="6" className="empty-state">Nenhum usuário cadastrado.</td></tr>
            )}
          </tbody>
        </table>
      </div>
      {!loading && <Pagination {...controls} />}
    </section>
  );
}

export function resolveMessage(error) {
  if (error?.payload?.errors?.length) {
    return error.payload.errors.map((fieldError) => fieldError.message).join(" ");
  }
  return error?.message || "Erro na requisição.";
}

function buildQuery(filters) {
  const params = new URLSearchParams();

  if (filters.ativo !== "all") {
    params.set("ativo", filters.ativo);
  }

  if (filters.nome.trim()) {
    params.set("nome", filters.nome.trim());
  }

  if (filters.email.trim()) {
    params.set("email", filters.email.trim());
  }

  if (filters.perfil) {
    params.set("perfil", filters.perfil);
  }

  const query = params.toString();
  return query ? `?${query}` : "";
}

async function fetchUsuarios(filters) {
  if (filters.ativo !== "all") {
    return apiRequest(`/users${buildQuery(filters)}`);
  }

  const [ativos, inativos] = await Promise.all([
    apiRequest(`/users${buildQuery({ ...filters, ativo: "true" })}`),
    apiRequest(`/users${buildQuery({ ...filters, ativo: "false" })}`)
  ]);

  return [...ativos, ...inativos].sort((a, b) => a.nome.localeCompare(b.nome));
}

function resolvePerfilClass(perfil) {
  const value = (perfil || "").toLowerCase();
  if (value.includes("gestor") || value.includes("admin")) {
    return "admin";
  }
  if (value.includes("professor")) {
    return "professor";
  }
  return "neutral";
}
