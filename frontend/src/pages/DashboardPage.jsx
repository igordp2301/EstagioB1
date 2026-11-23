import { useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import { apiRequest } from "../api/client";
import { formatDate, parseBrazilianDate } from "../utils/dateTime";
import { formatAmbienteTipo } from "../utils/labels";

const sources = {
  usuarios: "/users",
  ambientes: "/ambientes",
  reservas: "/reservas"
};

const statuses = [
  { key: "APROVADA", label: "Aprovadas", color: "var(--dashboard-green)" },
  { key: "PENDENTE", label: "Em análise", color: "var(--dashboard-amber)" },
  { key: "CONCLUIDA", label: "Concluídas", color: "var(--dashboard-blue)" },
  { key: "CANCELADA", label: "Canceladas", color: "var(--dashboard-gray)" },
  { key: "REPROVADA", label: "Reprovadas", color: "var(--dashboard-red)" }
];

const profiles = [
  { key: "PROFESSOR", label: "Professores", color: "var(--dashboard-purple)" },
  { key: "GESTOR", label: "Gestores", color: "var(--dashboard-blue)" },
  { key: "ADMIN", label: "Administradores", color: "var(--dashboard-green)" },
  { key: "SEM_PERFIL", label: "Sem perfil", color: "var(--dashboard-gray)" }
];

const numberFormat = new Intl.NumberFormat("pt-BR");
const formatNumber = (value) => value == null ? "—" : numberFormat.format(value);
const showTotal = (items) => items && `de ${formatNumber(items.length)} cadastrados`;

export function DashboardPage() {
  const [data, setData] = useState(null);

  useEffect(() => {
    const controller = new AbortController();
    const entries = Object.entries(sources);

    async function loadDashboard() {
      const results = await Promise.allSettled(
        entries.map(([, path]) => apiRequest(path, { signal: controller.signal }))
      );
      if (controller.signal.aborted) return;

      setData(Object.fromEntries(results.map((result, index) => [
        entries[index][0], result.status === "fulfilled" ? result.value : null
      ])));
    }

    loadDashboard();
    return () => controller.abort();
  }, []);

  return (
    <section className="panel dashboard-page">
      <header className="page-header dashboard-header">
        <h1>Dashboard</h1>
        <Link className="secondary-button compact link-button" to="/reservas">
          Ver reservas <span aria-hidden="true">→</span>
        </Link>
      </header>
      {!data ? (
        <div className="empty-state spacious" role="status">Carregando indicadores...</div>
      ) : <DashboardContent data={data} />}
    </section>
  );
}

function DashboardContent({ data }) {
  const { usuarios, ambientes, reservas } = data;
  const now = Date.now();
  const nextReservations = reservas?.filter((reserva) =>
    ["APROVADA", "PENDENTE"].includes(reserva.status) && Date.parse(reserva.inicioEm) >= now
  ).length;
  const statusesCount = reservas && countBy(reservas, (reserva) => reserva.status);
  const profilesCount = usuarios && countBy(usuarios, (usuario) => usuario.perfil || "SEM_PERFIL");

  return (
    <>
      {Object.values(data).includes(null) && (
        <div className="error-banner" role="alert">Alguns indicadores estão indisponíveis.</div>
      )}

      <div className="dashboard-metrics">
        <Metric title="Próximas reservas" value={nextReservations} caption="Aprovadas ou em análise" color="var(--dashboard-blue)" />
        <Metric title="Em análise" value={statusesCount && (statusesCount.get("PENDENTE") || 0)} caption={reservas && `de ${formatNumber(reservas.length)} reservas`} color="var(--dashboard-amber)" />
        <Metric title="Ambientes ativos" value={ambientes?.filter((ambiente) => ambiente.ativo).length} caption={showTotal(ambientes)} color="var(--dashboard-green)" />
        <Metric title="Usuários ativos" value={usuarios?.filter((usuario) => usuario.ativo).length} caption={showTotal(usuarios)} color="var(--dashboard-purple)" />
      </div>

      <div className="dashboard-charts">
        <ActivityChart reservas={reservas} today={formatDate(now)} />
        <StatusChart counts={statusesCount} total={reservas?.length} />
        <EnvironmentChart ambientes={ambientes} />
        <ProfileChart counts={profilesCount} total={usuarios?.length} />
      </div>
    </>
  );
}

function Metric({ title, value, caption, color }) {
  return (
    <article className="dashboard-metric" style={{ "--metric-color": color }}>
      <h2>{title}</h2>
      <strong>{formatNumber(value)}</strong>
      <p>{value == null ? "Indisponível" : caption}</p>
    </article>
  );
}

function ActivityChart({ reservas, today }) {
  const [period, setPeriod] = useState(30);
  const groups = useMemo(() => reservas && groupActivity(reservas, today, period), [reservas, today, period]);
  const total = groups?.reduce((sum, group) => sum + group.value, 0);
  const max = Math.max(1, ...(groups || []).map((group) => group.value));

  return (
    <article className="dashboard-chart dashboard-activity">
      <header className="dashboard-chart-header">
        <div>
          <h2>Solicitações de reserva</h2>
          <p>{period === 7 ? "Por dia" : "Em blocos de 5 dias"}</p>
        </div>
        <div className="dashboard-period" role="group" aria-label="Período das solicitações">
          {[7, 30].map((days) => (
            <button aria-pressed={period === days} key={days} onClick={() => setPeriod(days)} type="button">
              {days} dias
            </button>
          ))}
        </div>
      </header>

      {total > 0 ? (
        <>
          <div className="dashboard-activity-total" aria-live="polite">
            <strong>{formatNumber(total)}</strong>
            <span>no período</span>
          </div>
          <ul className="dashboard-activity-plot" role="list" aria-label="Solicitações no período" style={{ "--columns": groups.length }}>
            {groups.map((group) => {
              const range = group.start === group.end ? group.start : `${group.start} a ${group.end}`;
              const label = `${range} · ${formatNumber(group.value)} ${group.value === 1 ? "solicitação" : "solicitações"}`;
              return (
                <li aria-label={label} key={group.start} title={label}>
                  <div className="dashboard-column-slot" aria-hidden="true">
                    <div className={`dashboard-column${group.value === max ? " peak" : ""}`} style={{ "--height": `${group.value / max * 100}%` }}>
                      {group.value > 0 && <span>{formatNumber(group.value)}</span>}
                    </div>
                  </div>
                  <span className="dashboard-column-date" aria-hidden="true">{group.start.slice(0, 5)}</span>
                </li>
              );
            })}
          </ul>
        </>
      ) : <ChartEmpty unavailable={!groups}>Nenhuma solicitação no período.</ChartEmpty>}
    </article>
  );
}

function StatusChart({ counts, total }) {
  const items = counts && withCounts(statuses, counts);
  const segments = [];
  let accumulated = 0;
  items?.forEach(({ value, color }) => {
    if (!value) return;
    const start = accumulated / total * 100;
    accumulated += value;
    segments.push(`${color} ${start}% ${accumulated / total * 100}%`);
  });

  return (
    <article className="dashboard-chart">
      <header className="dashboard-chart-header">
        <div>
          <h2>Situação das reservas</h2>
          <p>Todos os períodos</p>
        </div>
      </header>
      {total > 0 ? (
        <div className="dashboard-status">
          <div className="dashboard-ring" style={{ backgroundImage: `conic-gradient(${segments.join(", ")})` }}>
            <div>
              <strong>{formatNumber(total)}</strong>
              <span>reservas</span>
            </div>
          </div>
          <Legend items={items} />
        </div>
      ) : <ChartEmpty unavailable={!counts}>Nenhuma reserva cadastrada.</ChartEmpty>}
    </article>
  );
}

function EnvironmentChart({ ambientes }) {
  const types = ambientes && [...countBy(ambientes, (ambiente) => formatAmbienteTipo(ambiente.tipo) || "Sem tipo")]
    .sort(([labelA, valueA], [labelB, valueB]) => valueB - valueA || labelA.localeCompare(labelB, "pt-BR"));
  const visible = types?.slice(0, 5);
  if (types?.length > 5) {
    visible.push(["Demais tipos", types.slice(5).reduce((sum, [, value]) => sum + value, 0)]);
  }

  return (
    <article className="dashboard-chart">
      <header className="dashboard-chart-header"><h2>Tipos de ambientes</h2></header>
      {visible?.length ? (
        <ul className="dashboard-types" role="list">
          {visible.map(([label, value], index) => (
            <li key={index}>
              <div><span>{label}</span><strong>{formatNumber(value)}</strong></div>
              <div className="dashboard-type-track" aria-hidden="true"><span style={{ width: `${value / ambientes.length * 100}%` }} /></div>
            </li>
          ))}
        </ul>
      ) : <ChartEmpty unavailable={!ambientes}>Nenhum ambiente cadastrado.</ChartEmpty>}
    </article>
  );
}

function ProfileChart({ counts, total }) {
  const items = counts && withCounts(profiles, counts);

  return (
    <article className="dashboard-chart">
      <header className="dashboard-chart-header"><h2>Perfis de usuários</h2></header>
      {total > 0 ? (
        <>
          <div className="dashboard-profile-band" aria-hidden="true">
            {items.filter((item) => item.value > 0).map((item) => (
              <span key={item.key} style={{ flexGrow: item.value, background: item.color }} />
            ))}
          </div>
          <Legend items={items} />
        </>
      ) : <ChartEmpty unavailable={!counts}>Nenhum usuário cadastrado.</ChartEmpty>}
    </article>
  );
}

function Legend({ items }) {
  return (
    <ul className="dashboard-legend" role="list">
      {items.map((item) => (
        <li key={item.key}>
          <span className="dashboard-legend-dot" style={{ background: item.color }} aria-hidden="true" />
          <span>{item.label}</span>
          <strong>{formatNumber(item.value)}</strong>
        </li>
      ))}
    </ul>
  );
}

function ChartEmpty({ children, unavailable }) {
  return <p className="dashboard-chart-empty" role="status">{unavailable ? "Dados indisponíveis." : children}</p>;
}

function countBy(items, getKey) {
  const counts = new Map();
  for (const item of items) {
    const key = getKey(item);
    counts.set(key, (counts.get(key) || 0) + 1);
  }
  return counts;
}

function withCounts(items, counts) {
  return items.map((item) => ({ ...item, value: counts.get(item.key) || 0 }));
}

function groupActivity(reservas, today, period) {
  const counts = countBy(reservas, (reserva) => formatDate(reserva.criadoEm));
  const cursor = new Date(`${parseBrazilianDate(today)}T12:00:00Z`);
  cursor.setUTCDate(cursor.getUTCDate() - period + 1);
  const step = period === 7 ? 1 : 5;
  const groups = [];

  for (let offset = 0; offset < period; offset += step) {
    const start = formatDate(cursor);
    let end = start;
    let value = 0;
    for (let day = 0; day < step; day += 1) {
      end = formatDate(cursor);
      value += counts.get(end) || 0;
      cursor.setUTCDate(cursor.getUTCDate() + 1);
    }
    groups.push({ start, end, value });
  }
  return groups;
}
