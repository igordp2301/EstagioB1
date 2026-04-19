import { useEffect, useMemo, useState } from "react";
import { apiRequest } from "../api/client";
import { useAuth } from "../modules/auth/AuthContext";
import { UserModal } from "../modules/users/UserModal";

export function UsersPage() {
  const { token } = useAuth();
  const [users, setUsers] = useState([]);
  const [feedback, setFeedback] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [searchName, setSearchName] = useState("");
  const [selectedUser, setSelectedUser] = useState(null);
  const [modalState, setModalState] = useState({ open: false, mode: "create", user: null });

  async function loadUsers() {
    setLoading(true);
    try {
      const response = await apiRequest("/users", { token });
      setUsers(response);
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadUsers();
  }, []);

  function handleSearchByName(event) {
    event.preventDefault();
    const normalizedSearch = searchName.trim().toLowerCase();

    if (!normalizedSearch) {
      setSelectedUser(null);
      setError("");
      return;
    }

    setError("");
    setFeedback("");

    const matchedUser = users.find((user) => user.name.toLowerCase().includes(normalizedSearch));

    if (!matchedUser) {
      setSelectedUser(null);
      setError("Nenhum usuario encontrado com esse nome.");
      return;
    }

    setSelectedUser(matchedUser);
  }

  function openCreateModal() {
    setModalState({ open: true, mode: "create", user: null });
  }

  function openEditModal(user) {
    setModalState({ open: true, mode: "edit", user });
  }

  async function handleSubmitUser(formData) {
    setBusy(true);
    setError("");
    setFeedback("");

    try {
      const payload =
        modalState.mode === "edit" && !formData.password
          ? { ...formData, password: undefined }
          : formData;

      if (modalState.mode === "edit" && modalState.user) {
        await apiRequest(`/users/${modalState.user.id}`, {
          method: "PUT",
          token,
          body: JSON.stringify(payload)
        });
        setFeedback("Usuario atualizado com sucesso.");
      } else {
        await apiRequest("/users", {
          method: "POST",
          token,
          body: JSON.stringify(payload)
        });
        setFeedback("Usuario criado com sucesso.");
      }

      setModalState({ open: false, mode: "create", user: null });
      await loadUsers();
    } catch (requestError) {
      setError(resolveMessage(requestError));
    } finally {
      setBusy(false);
    }
  }

  async function handleDeleteUser(userId) {
    const shouldDelete = window.confirm("Deseja realmente remover este usuario?");
    if (!shouldDelete) {
      return;
    }

    setError("");
    setFeedback("");

    try {
      await apiRequest(`/users/${userId}`, {
        method: "DELETE",
        token,
        body: undefined
      });
      setFeedback("Usuario removido com sucesso.");
      if (selectedUser?.id === userId) {
        setSelectedUser(null);
      }
      await loadUsers();
    } catch (requestError) {
      setError(requestError.message);
    }
  }

  const tableContent = useMemo(() => {
    if (loading) {
      return (
        <tr>
          <td colSpan="5" className="empty-state">
            Carregando usuarios...
          </td>
        </tr>
      );
    }

    if (!users.length) {
      return (
        <tr>
          <td colSpan="5" className="empty-state">
            Nenhum usuario cadastrado.
          </td>
        </tr>
      );
    }

    return users.map((user) => (
      <tr key={user.id}>
        <td>{user.name}</td>
        <td>{user.email}</td>
        <td>
          <span className={`profile-badge ${user.role.toLowerCase()}`}>{user.role}</span>
        </td>
        <td>{user.campus || "-"}</td>
        <td>
          <div className="table-actions">
            <button className="icon-button" onClick={() => openEditModal(user)} type="button">
              Editar
            </button>
            <button className="icon-button danger" onClick={() => handleDeleteUser(user.id)} type="button">
              Excluir
            </button>
          </div>
        </td>
      </tr>
    ));
  }, [loading, users, selectedUser]);

  return (
    <>
      <section className="panel">
        <div className="page-header">
          <div>
            <h1>Usuarios</h1>
            <p>Gerencie os usuarios e seus perfis de acesso.</p>
          </div>

          <div className="header-actions">
            <form className="search-form" onSubmit={handleSearchByName}>
              <input
                onChange={(event) => setSearchName(event.target.value)}
                placeholder="Buscar por nome"
                type="text"
                value={searchName}
              />
              <button className="secondary-button" type="submit">
                Buscar
              </button>
            </form>

            <button className="primary-button" onClick={openCreateModal} type="button">
              Convidar Usuario
            </button>
          </div>
        </div>

        {feedback ? <div className="success-banner">{feedback}</div> : null}
        {error ? <div className="error-banner">{error}</div> : null}

        <div className="table-card">
          <table className="users-table">
            <thead>
              <tr>
                <th>Nome</th>
                <th>Email</th>
                <th>Perfil</th>
                <th>Campus</th>
                <th>Acoes</th>
              </tr>
            </thead>
            <tbody>{tableContent}</tbody>
          </table>
        </div>

        {selectedUser ? (
          <article className="user-highlight">
            <div>
              <span className="eyebrow">Busca por nome</span>
              <h2>{selectedUser.name}</h2>
              <p>
                {selectedUser.email} | {selectedUser.role} | {selectedUser.campus || "Sem campus"}
              </p>
            </div>
            <button className="secondary-button" onClick={() => openEditModal(selectedUser)} type="button">
              Editar usuario
            </button>
          </article>
        ) : null}
      </section>

      <UserModal
        busy={busy}
        isOpen={modalState.open}
        mode={modalState.mode}
        onClose={() => setModalState({ open: false, mode: "create", user: null })}
        onSubmit={handleSubmitUser}
        user={modalState.user}
      />
    </>
  );
}

function resolveMessage(error) {
  if (error?.payload?.fieldErrors?.length) {
    return error.payload.fieldErrors.map((fieldError) => fieldError.message).join(" ");
  }

  return error.message;
}
