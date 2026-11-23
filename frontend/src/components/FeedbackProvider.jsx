import { createContext, useCallback, useContext, useEffect, useId, useRef, useState } from "react";

const FeedbackContext = createContext(null);

export function useFeedback() {
  return useContext(FeedbackContext);
}

export function FeedbackProvider({ children }) {
  const [toasts, setToasts] = useState([]);
  const [dialog, setDialog] = useState(null);
  const nextToastId = useRef(0);

  const showToast = useCallback((message, type = "success") => {
    const id = nextToastId.current++;
    setToasts((current) => current.some((toast) => toast.message === message && toast.type === type)
      ? current
      : [...current.slice(-2), { id, message, type }]);
  }, []);

  const dismissToast = useCallback((id) => {
    setToasts((current) => current.filter((toast) => toast.id !== id));
  }, []);

  function ask(options) {
    return new Promise((resolve) => setDialog({ ...options, resolve }));
  }

  function finishDialog(value) {
    setDialog(null);
    dialog.resolve(value);
  }

  useEffect(() => {
    function onInvalid(event) {
      const field = event.target;
      if (!field.form) return;

      event.preventDefault();
      const firstInvalid = Array.from(field.form.elements).find((item) => item.willValidate && !item.validity.valid);
      if (field !== firstInvalid) return;

      queueMicrotask(() => {
        field.focus();
        const message = field.validity.customError
          ? field.validationMessage
          : field.validity.valueMissing
            ? "Preencha o campo obrigatório em destaque."
            : field.title || field.validationMessage;
        showToast(message, "error");
      });
    }

    document.addEventListener("invalid", onInvalid, true);
    return () => document.removeEventListener("invalid", onInvalid, true);
  }, [showToast]);

  return (
    <FeedbackContext.Provider value={{ showToast, ask }}>
      {children}
      <div className="toast-stack" aria-label="Mensagens do sistema">
        {toasts.map((toast) => <Toast key={toast.id} toast={toast} onDismiss={dismissToast} />)}
      </div>
      {dialog ? <ActionDialog options={dialog} onFinish={finishDialog} /> : null}
    </FeedbackContext.Provider>
  );
}

function Toast({ toast, onDismiss }) {
  useEffect(() => {
    const timer = setTimeout(() => onDismiss(toast.id), toast.type === "error" ? 8000 : 5000);
    return () => clearTimeout(timer);
  }, [toast, onDismiss]);

  return (
    <div className={`toast ${toast.type}`}>
      <div role={toast.type === "error" ? "alert" : "status"}>{toast.message}</div>
      <button className="close-button" type="button" aria-label="Fechar mensagem" onClick={() => onDismiss(toast.id)}>×</button>
    </div>
  );
}

function ActionDialog({ options, onFinish }) {
  const dialogRef = useRef(null);
  const titleId = useId();
  const [text, setText] = useState("");

  useEffect(() => {
    const dialog = dialogRef.current;
    dialog.showModal();
    return () => dialog.close();
  }, []);

  function submit(event) {
    event.preventDefault();
    onFinish(options.fieldLabel ? text.trim() : true);
  }

  return (
    <dialog
      ref={dialogRef}
      className="modal-card action-dialog"
      aria-labelledby={titleId}
      onCancel={(event) => { event.preventDefault(); onFinish(null); }}
    >
      <div className="modal-header">
        <h2 id={titleId}>{options.title}</h2>
      </div>
      <form className="modal-form" onSubmit={submit}>
        {options.message ? <p>{options.message}</p> : null}
        {options.fieldLabel ? (
          <label>{options.fieldLabel}
            <textarea value={text} onChange={(event) => setText(event.target.value)} maxLength={500} />
          </label>
        ) : null}
        <div className="modal-actions">
          <button autoFocus className="secondary-button" type="button" onClick={() => onFinish(null)}>Voltar</button>
          <button className="primary-button" type="submit" disabled={options.fieldRequired && !text.trim()}>{options.confirmLabel}</button>
        </div>
      </form>
    </dialog>
  );
}
