import { useEffect, useId, useRef, useState } from "react";
import { createPortal } from "react-dom";
import { apiRequest } from "../api/client";
import { useFeedback } from "./FeedbackProvider";

export function CursoField({ value, onChange }) {
  const { showToast } = useFeedback();
  const selectId = useId();
  const titleId = useId();
  const createButton = useRef(null);
  const [cursos, setCursos] = useState([]);
  const [editing, setEditing] = useState(false);
  const [nome, setNome] = useState("");
  const [busy, setBusy] = useState(false);
  const cursoSelecionado = cursos.find((curso) => curso.toLowerCase() === value.trim().toLowerCase()) || value;

  useEffect(() => {
    let active = true;
    apiRequest("/cursos")
      .then((response) => {
        if (active) setCursos((current) => mergeCursos(current, response));
      })
      .catch((error) => { if (active) showToast(error.message, "error"); });
    return () => { active = false; };
  }, [showToast]);

  function close() {
    setEditing(false);
    setNome("");
    createButton.current?.focus();
  }

  function handleDialogKey(event) {
    if (event.key === "Escape" && !busy) {
      event.stopPropagation();
      close();
    }
    if (event.key !== "Tab") return;

    const controls = event.currentTarget.querySelectorAll("input, button:not(:disabled)");
    const first = controls[0];
    const last = controls[controls.length - 1];
    if (event.target === (event.shiftKey ? first : last)) {
      event.preventDefault();
      (event.shiftKey ? last : first).focus();
    }
  }

  async function cadastrar(event) {
    event.preventDefault();
    event.stopPropagation();
    const nomeLimpo = nome.trim();
    if (!nomeLimpo) {
      showToast("Informe o nome do curso.", "error");
      return;
    }
    setBusy(true);
    try {
      const curso = await apiRequest("/cursos", { method: "POST", body: JSON.stringify({ nome: nomeLimpo }) });
      setCursos((current) => mergeCursos(current, [curso.nome]));
      onChange(curso.nome);
      close();
      showToast("Curso cadastrado e selecionado.");
    } catch (error) {
      showToast(error.message, "error");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="curso-field">
      <label htmlFor={selectId}>
        <span className="label-text">Curso <span className="required" aria-hidden="true">*</span></span>
      </label>
      <div className="field-with-action">
        <select id={selectId} required value={cursoSelecionado} onChange={(event) => onChange(event.target.value)}>
          <option value="">Selecione</option>
          {cursoSelecionado && !cursos.includes(cursoSelecionado) ? <option>{cursoSelecionado}</option> : null}
          {cursos.map((curso) => <option key={curso}>{curso}</option>)}
        </select>
        <button ref={createButton} className="secondary-button" type="button" onClick={() => setEditing(true)}>Novo curso</button>
      </div>
      {editing ? createPortal(
        <div className="modal-backdrop nested">
          <section className="modal-card resource-modal-card" role="dialog" aria-modal="true" aria-labelledby={titleId} onKeyDown={handleDialogKey}>
            <div className="modal-header">
              <h2 id={titleId}>Novo curso</h2>
            </div>
            <form className="modal-form" onSubmit={cadastrar}>
              <label><span className="label-text">Nome <span className="required" aria-hidden="true">*</span></span>
                <input autoFocus required maxLength={120} value={nome} onChange={(event) => setNome(event.target.value)} />
              </label>
              <div className="modal-actions">
                <button className="secondary-button" disabled={busy} type="button" onClick={close}>Cancelar</button>
                <button className="primary-button" disabled={busy} type="submit">{busy ? "Salvando..." : "Cadastrar"}</button>
              </div>
            </form>
          </section>
        </div>,
        document.body
      ) : null}
    </div>
  );
}

function mergeCursos(current, additions) {
  return [...new Set([...current, ...additions])].sort((a, b) => a.localeCompare(b, "pt-BR"));
}
