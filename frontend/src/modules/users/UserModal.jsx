import { useEffect, useState } from "react";

const INITIAL_FORM = {
  name: "",
  email: "",
  password: "",
  role: "PROFESSOR",
  campus: ""
};

export function UserModal({ isOpen, mode, user, onClose, onSubmit, busy }) {
  const [form, setForm] = useState(INITIAL_FORM);

  useEffect(() => {
    if (!isOpen) {
      return;
    }

    if (user) {
      setForm({
        name: user.name ?? "",
        email: user.email ?? "",
        password: "",
        role: user.role ?? "PROFESSOR",
        campus: user.campus ?? ""
      });
      return;
    }

    setForm(INITIAL_FORM);
  }, [isOpen, user]);

  if (!isOpen) {
    return null;
  }

  function handleChange(event) {
    const { name, value } = event.target;
    setForm((current) => ({ ...current, [name]: value }));
  }

  function handleSubmit(event) {
    event.preventDefault();
    onSubmit(form);
  }

  const isEditMode = mode === "edit";

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal-card" onClick={(event) => event.stopPropagation()}>
        <div className="modal-header">
          <h2>{isEditMode ? "Editar Usuario" : "Convidar Usuario"}</h2>
          <button className="close-button" onClick={onClose} type="button">
            x
          </button>
        </div>

        <form className="modal-form" onSubmit={handleSubmit}>
          <label>
            Nome
            <input
              name="name"
              onChange={handleChange}
              placeholder="Nome completo"
              required
              value={form.name}
            />
          </label>

          <label>
            Email
            <input
              name="email"
              onChange={handleChange}
              placeholder="email@unifil.br"
              required
              type="email"
              value={form.email}
            />
          </label>

          <div className="modal-grid">
            <label>
              Perfil
              <select name="role" onChange={handleChange} value={form.role}>
                <option value="ADMIN">ADMIN</option>
                <option value="PROFESSOR">PROFESSOR</option>
                <option value="COORDINATOR">COORDINATOR</option>
              </select>
            </label>

            <label>
              Campus
              <input
                name="campus"
                onChange={handleChange}
                placeholder="Campus"
                value={form.campus}
              />
            </label>
          </div>

          <label>
            {isEditMode ? "Nova senha" : "Senha"}
            <input
              name="password"
              onChange={handleChange}
              placeholder={isEditMode ? "Deixe em branco para manter" : "Minimo 8 caracteres"}
              required={!isEditMode}
              type="password"
              value={form.password}
            />
          </label>

          <div className="modal-actions">
            <button className="secondary-button" onClick={onClose} type="button">
              Cancelar
            </button>
            <button className="primary-button" disabled={busy} type="submit">
              {busy ? "Salvando..." : isEditMode ? "Salvar Alteracoes" : "Enviar Convite"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
