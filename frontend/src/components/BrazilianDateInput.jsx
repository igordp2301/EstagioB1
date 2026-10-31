import { useEffect, useRef } from "react";
import { calendarDateToBrazilian, maskBrazilianDate, parseBrazilianDate } from "../utils/dateTime";

export function BrazilianDateInput({ value, onChange, required = false, label = "Data" }) {
  const textInput = useRef(null);
  const calendarInput = useRef(null);
  const validityMessage = value
    ? (parseBrazilianDate(value) ? "" : "Informe uma data válida no formato dd/mm/aaaa.")
    : (required ? "Informe a data no formato dd/mm/aaaa." : "");

  useEffect(() => {
    textInput.current?.setCustomValidity(validityMessage);
  }, [validityMessage]);

  function openCalendar() {
    if (calendarInput.current?.showPicker) {
      calendarInput.current.showPicker();
    } else {
      textInput.current?.focus();
    }
  }

  return (
    <span className="brazilian-date-input">
      <input
        ref={textInput}
        aria-label={label}
        autoComplete="off"
        inputMode="numeric"
        maxLength={10}
        placeholder="dd/mm/aaaa"
        required={required}
        type="text"
        value={value}
        onChange={(event) => onChange(maskBrazilianDate(event.target.value))}
      />
      <input
        ref={calendarInput}
        aria-hidden="true"
        className="native-date-picker"
        tabIndex={-1}
        type="date"
        value={parseBrazilianDate(value) || ""}
        onChange={(event) => onChange(calendarDateToBrazilian(event.target.value))}
      />
      <button aria-label={`Abrir calendário: ${label}`} className="calendar-picker-button" onClick={openCalendar} type="button">
        <svg aria-hidden="true" viewBox="0 0 24 24">
          <rect x="4" y="5" width="16" height="16" rx="2" />
          <path d="M8 3v4M16 3v4M4 11h16M8 15h.1M12 15h.1M16 15h.1" />
        </svg>
      </button>
    </span>
  );
}

export function BrazilianDateTimeInput({ label, value, onChange, required = false }) {
  function updateField(field, nextValue) {
    onChange({ ...value, [field]: nextValue });
  }

  return (
    <fieldset className="brazilian-datetime-field">
      <legend>{label}{required ? <span className="required"> *</span> : null}</legend>
      <div className="brazilian-datetime-controls">
        <label className="datetime-date-label">
          <span>Data</span>
          <BrazilianDateInput label={`Data de ${label.toLowerCase()}`} required={required} value={value.date} onChange={(date) => updateField("date", date)} />
        </label>
        <label>
          <span>Hora</span>
          <select
            aria-label={`Hora de ${label.toLowerCase()}`}
            required={required}
            value={value.hour}
            onInvalid={(event) => event.target.setCustomValidity("Selecione a hora, de 00 a 23.")}
            onChange={(event) => { event.target.setCustomValidity(""); updateField("hour", event.target.value); }}
          >
            <option value="">HH</option>
            {Array.from({ length: 24 }, (_, hour) => String(hour).padStart(2, "0")).map((hour) => <option key={hour} value={hour}>{hour}</option>)}
          </select>
        </label>
        <label>
          <span>Minutos</span>
          <select
            aria-label={`Minutos de ${label.toLowerCase()}`}
            required={required}
            value={value.minute}
            onInvalid={(event) => event.target.setCustomValidity("Selecione os minutos, de 00 a 59.")}
            onChange={(event) => { event.target.setCustomValidity(""); updateField("minute", event.target.value); }}
          >
            <option value="">mm</option>
            {Array.from({ length: 60 }, (_, minute) => String(minute).padStart(2, "0")).map((minute) => <option key={minute} value={minute}>{minute}</option>)}
          </select>
        </label>
      </div>
    </fieldset>
  );
}
