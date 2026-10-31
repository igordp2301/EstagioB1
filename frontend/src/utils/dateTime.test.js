import assert from "node:assert/strict";
import { spawnSync } from "node:child_process";
import test from "node:test";
import {
  formatDate,
  formatDateTime,
  formatTime,
  parseBrazilianDate,
  toApiDateTime,
  toDateTimeFields
} from "./dateTime.js";

test("datas brasileiras são interpretadas como dia/mês/ano", () => {
  assert.equal(parseBrazilianDate("06/11/2026"), "2026-11-06");
  assert.equal(parseBrazilianDate("31/12/2026"), "2026-12-31");
  assert.equal(parseBrazilianDate("01/01/0001"), "0001-01-01");
  assert.equal(parseBrazilianDate("29/02/2000"), "2000-02-29");
  assert.equal(parseBrazilianDate("29/02/2028"), "2028-02-29");
});

test("datas impossíveis ou incompletas não viram outro dia silenciosamente", () => {
  for (const value of [
    "31/04/2026", "31/06/2026", "29/02/2026", "29/02/1900", "29/02/2100",
    "00/01/2026", "32/01/2026", "01/00/2026", "01/13/2026", "01/01/0000",
    "1/01/2026", "01/1/2026", "01/01/26", "2026-01-01", "01/01/2026 ", ""
  ]) {
    assert.equal(parseBrazilianDate(value), null, value);
  }
});

test("agendamentos em Brasília preservam meia-noite e o último minuto do dia", () => {
  const cases = [
    [{ date: "24/10/2026", hour: "00", minute: "00" }, "2026-10-24T03:00:00.000Z"],
    [{ date: "24/10/2026", hour: "23", minute: "59" }, "2026-10-25T02:59:00.000Z"],
    [{ date: "31/12/2026", hour: "23", minute: "59" }, "2027-01-01T02:59:00.000Z"],
    [{ date: "29/02/2028", hour: "12", minute: "30" }, "2028-02-29T15:30:00.000Z"]
  ];
  for (const [fields, instant] of cases) {
    assert.equal(toApiDateTime(fields), instant);
    assert.deepEqual(toDateTimeFields(instant), fields);
  }
});

test("horários inválidos não são enviados para a API", () => {
  const valid = { date: "24/10/2026", hour: "00", minute: "00" };
  for (const fields of [
    { ...valid, date: "31/04/2026" },
    { ...valid, hour: "24" },
    { ...valid, hour: "-1" },
    { ...valid, hour: "1" },
    { ...valid, hour: "" },
    { ...valid, minute: "60" },
    { ...valid, minute: "-1" },
    { ...valid, minute: "5" },
    { ...valid, minute: "" }
  ]) {
    assert.throws(() => toApiDateTime(fields), /data válida.*00:00 e 23:59/);
  }
});

test("a data e o horário exibidos usam Brasília, quatro dígitos e relógio de 24 horas", () => {
  const midnight = "2026-10-24T03:00:00Z";
  const lastMinute = "2026-10-25T02:59:00Z";
  assert.equal(formatDate(midnight), "24/10/2026");
  assert.equal(formatTime(midnight), "00:00");
  assert.equal(formatTime(lastMinute), "23:59");
  assert.equal(formatDateTime(lastMinute), "24/10/2026 23:59");
  assert.equal(formatDateTime("2026-10-25T11:59:00+09:00"), "24/10/2026 23:59");
  assert.deepEqual(toDateTimeFields("2026-10-25T11:59:00+09:00"), {
    date: "24/10/2026", hour: "23", minute: "59"
  });
});

test("a conversão respeita o histórico do fuso em vez de presumir UTC−3", () => {
  assert.equal(
    toApiDateTime({ date: "01/12/2018", hour: "12", minute: "00" }),
    "2018-12-01T14:00:00.000Z"
  );
  assert.throws(
    () => toApiDateTime({ date: "04/11/2018", hour: "00", minute: "30" }),
    /horário não existe/
  );
});

test("trocar o fuso do computador não altera a gravação nem a exibição", () => {
  const moduleUrl = new URL("./dateTime.js", import.meta.url).href;
  const script = `
    import { formatDateTime, toApiDateTime, toDateTimeFields } from ${JSON.stringify(moduleUrl)};
    const fields = { date: "24/10/2026", hour: "23", minute: "59" };
    const instant = toApiDateTime(fields);
    process.stdout.write(JSON.stringify({ instant, fields: toDateTimeFields(instant), display: formatDateTime(instant) }));
  `;
  const expected = {
    instant: "2026-10-25T02:59:00.000Z",
    fields: { date: "24/10/2026", hour: "23", minute: "59" },
    display: "24/10/2026 23:59"
  };
  for (const timeZone of ["UTC", "America/Los_Angeles", "Asia/Tokyo", "America/Sao_Paulo"]) {
    const result = spawnSync(process.execPath, ["--input-type=module", "-e", script], {
      env: { ...process.env, TZ: timeZone },
      encoding: "utf8",
      timeout: 10000,
      windowsHide: true
    });
    assert.ifError(result.error);
    assert.equal(result.status, 0, `${timeZone}: ${result.stderr}`);
    assert.deepEqual(JSON.parse(result.stdout), expected, timeZone);
  }
});
