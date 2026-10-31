export const BRAZIL_TIME_ZONE = "America/Sao_Paulo";

const dateFormatter = new Intl.DateTimeFormat("pt-BR", {
  timeZone: BRAZIL_TIME_ZONE,
  day: "2-digit", month: "2-digit", year: "numeric"
});
const timeFormatter = new Intl.DateTimeFormat("pt-BR", {
  timeZone: BRAZIL_TIME_ZONE,
  hour: "2-digit", minute: "2-digit", hourCycle: "h23"
});
const partsFormatter = new Intl.DateTimeFormat("pt-BR", {
  timeZone: BRAZIL_TIME_ZONE, calendar: "gregory", numberingSystem: "latn",
  year: "numeric", month: "2-digit", day: "2-digit",
  hour: "2-digit", minute: "2-digit", hourCycle: "h23"
});

const pad = (value) => String(value).padStart(2, "0");

export function emptyDateTime() {
  return { date: "", hour: "", minute: "" };
}

export function maskBrazilianDate(value) {
  const digits = value.replace(/\D/g, "").slice(0, 8);
  return [digits.slice(0, 2), digits.slice(2, 4), digits.slice(4)].filter(Boolean).join("/");
}

function utcTimestamp(year, month, day, hour = 0, minute = 0) {
  const date = new Date(0);
  date.setUTCFullYear(year, month - 1, day);
  date.setUTCHours(hour, minute, 0, 0);
  return date.getTime();
}

export function parseBrazilianDate(value) {
  const match = /^(\d{2})\/(\d{2})\/(\d{4})$/.exec(value);
  if (!match) return null;
  const [, dd, mm, yyyy] = match;
  const day = Number(dd), month = Number(mm), year = Number(yyyy);
  if (year < 1 || month < 1 || month > 12 || day < 1 || day > 31) return null;
  const date = new Date(utcTimestamp(year, month, day));
  if (date.getUTCFullYear() !== year || date.getUTCMonth() + 1 !== month || date.getUTCDate() !== day) return null;
  return `${yyyy}-${mm}-${dd}`;
}

export function calendarDateToBrazilian(value) {
  const match = /^(\d{4})-(\d{2})-(\d{2})$/.exec(value);
  return match ? `${match[3]}/${match[2]}/${match[1]}` : "";
}

function brazilianParts(value) {
  return Object.fromEntries(partsFormatter.formatToParts(new Date(value))
    .filter((part) => part.type !== "literal")
    .map((part) => [part.type, Number(part.value)]));
}

export function toDateTimeFields(value) {
  if (!value || Number.isNaN(new Date(value).getTime())) return emptyDateTime();
  const parts = brazilianParts(value);
  return {
    date: `${pad(parts.day)}/${pad(parts.month)}/${String(parts.year).padStart(4, "0")}`,
    hour: pad(parts.hour), minute: pad(parts.minute)
  };
}

export function toApiDateTime(value) {
  const calendarDate = parseBrazilianDate(value.date);
  if (!calendarDate || !/^(?:[01]\d|2[0-3])$/.test(value.hour) || !/^[0-5]\d$/.test(value.minute)) {
    throw new Error("Informe uma data válida em dd/mm/aaaa e um horário entre 00:00 e 23:59.");
  }
  const [year, month, day] = calendarDate.split("-").map(Number);
  const hour = Number(value.hour), minute = Number(value.minute);
  const wallTime = utcTimestamp(year, month, day, hour, minute);
  let instant = wallTime;
  // Resolve the Brasília wall clock through the timezone database, not the computer's timezone.
  for (let attempt = 0; attempt < 4; attempt += 1) {
    const actual = brazilianParts(instant);
    const difference = wallTime - utcTimestamp(actual.year, actual.month, actual.day, actual.hour, actual.minute);
    if (!difference) return new Date(instant).toISOString();
    instant += difference;
  }
  throw new Error("Este horário não existe no fuso de Brasília. Escolha outro horário.");
}

export function formatDate(value) {
  return value && !Number.isNaN(new Date(value).getTime()) ? dateFormatter.format(new Date(value)) : "-";
}

export function formatTime(value) {
  return value && !Number.isNaN(new Date(value).getTime()) ? timeFormatter.format(new Date(value)) : "-";
}

export function formatDateTime(value) {
  return value && !Number.isNaN(new Date(value).getTime()) ? `${formatDate(value)} ${formatTime(value)}` : "-";
}
