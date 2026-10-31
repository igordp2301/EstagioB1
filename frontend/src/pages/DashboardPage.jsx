import { useEffect, useMemo, useState } from "react";
import { apiRequest } from "../api/client";
import { resolveMessage } from "./UsuariosPage";
import { formatAmbienteTipo } from "../utils/labels";

export function DashboardPage() {
  const [usuarios, setUsuarios] = useState([]);
  const [ambientes, setAmbientes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadDashboard() {
      setLoading(true);
      setError("");

      try {
        const [usuariosAtivos, usuariosInativos, ambientesAtivos, ambientesInativos] = await Promise.all([
          apiRequest("/users?ativo=true"),
          apiRequest("/users?ativo=false"),
          apiRequest("/ambientes?ativo=true"),
          apiRequest("/ambientes?ativo=false")
        ]);

        setUsuarios([...usuariosAtivos, ...usuariosInativos]);
        setAmbientes([...ambientesAtivos, ...ambientesInativos]);
      } catch (requestError) {
        setError(resolveMessage(requestError));
      } finally {
        setLoading(false);
      }
    }

    loadDashboard();
  }, []);

  const resumoUsuarios = useMemo(() => buildUserSummary(usuarios), [usuarios]);
  const resumoAmbientes = useMemo(() => buildAmbienteSummary(ambientes), [ambientes]);

  return (
    <section className="panel dashboard-page clean">
      <div className="page-header dashboard-header">
        <div>
          <h1>Dashboard</h1>
          <p>Visão geral da Central de Reservas</p>
        </div>
      </div>

      {error ? <div className="error-banner">{error}</div> : null}

      {loading ? (
        <div className="empty-state spacious">Carregando indicadores...</div>
      ) : (
        <>
          <div className="overview-grid">
            <OverviewCard
              title="Usuários"
              total={resumoUsuarios.total}
              active={resumoUsuarios.ativos}
              inactive={resumoUsuarios.inativos}
              activeLabel="Ativos"
              inactiveLabel="Inativos"
            />
            <OverviewCard
              title="Ambientes"
              total={resumoAmbientes.total}
              active={resumoAmbientes.ativos}
              inactive={resumoAmbientes.inativos}
              activeLabel="Disponíveis"
              inactiveLabel="Inativos"
            />
          </div>

          <div className="visual-grid">
            <DistributionCard
              title="Perfis de usuários"
              items={[
                { label: "Gestores", value: resumoUsuarios.gestores, tone: "danger" },
                { label: "Professores", value: resumoUsuarios.professores, tone: "warning" },
                { label: "Sem perfil", value: resumoUsuarios.semPerfil, tone: "neutral" }
              ]}
              total={resumoUsuarios.total}
            />

            <DistributionCard
              title="Tipos de ambientes"
              items={resumoAmbientes.tipos.slice(0, 5).map((tipo) => ({
                label: formatAmbienteTipo(tipo.nome),
                value: tipo.quantidade,
                tone: "accent"
              }))}
              total={resumoAmbientes.total}
              emptyText="Nenhum ambiente cadastrado."
            />
          </div>
        </>
      )}
    </section>
  );
}

function OverviewCard({ title, total, active, inactive, activeLabel, inactiveLabel }) {
  const activePercent = percentage(active, total);

  return (
    <article className="overview-card">
      <div>
        <span className="overview-label">{title}</span>
        <strong>{total}</strong>
        <p>{active} {activeLabel.toLowerCase()} de {total || 0} cadastrados</p>
      </div>

      <div
        className="donut-chart"
        style={{ "--active": `${activePercent}%` }}
        aria-label={`${activeLabel}: ${active}. ${inactiveLabel}: ${inactive}.`}
      >
        <span>{activePercent}%</span>
      </div>

      <div className="chart-legend">
        <span><i className="legend-active" />{activeLabel}: {active}</span>
        <span><i className="legend-inactive" />{inactiveLabel}: {inactive}</span>
      </div>
    </article>
  );
}

function DistributionCard({ title, items, total, emptyText = "Nenhum registro encontrado." }) {
  return (
    <article className="distribution-card">
      <h2>{title}</h2>
      <div className="distribution-list">
        {items.length ? items.map((item) => (
          <div className="distribution-row" key={item.label}>
            <div className="distribution-info">
              <span>{item.label}</span>
              <strong>{item.value}</strong>
            </div>
            <div className="distribution-track">
              <span className={item.tone} style={{ width: `${percentage(item.value, total)}%` }} />
            </div>
          </div>
        )) : (
          <span className="muted-text">{emptyText}</span>
        )}
      </div>
    </article>
  );
}

function buildUserSummary(usuarios) {
  const ativos = usuarios.filter((usuario) => usuario.ativo).length;
  const gestores = usuarios.filter((usuario) => hasPerfil(usuario, ["gestor", "admin"])).length;
  const professores = usuarios.filter((usuario) => hasPerfil(usuario, ["professor"])).length;
  const semPerfil = usuarios.filter((usuario) => !usuario.perfil).length;

  return {
    total: usuarios.length,
    ativos,
    inativos: usuarios.length - ativos,
    gestores,
    professores,
    semPerfil
  };
}

function buildAmbienteSummary(ambientes) {
  const ativos = ambientes.filter((ambiente) => ambiente.ativo).length;
  const tipoMap = new Map();

  ambientes.forEach((ambiente) => {
    const tipo = ambiente.tipo || "SEM TIPO";
    tipoMap.set(tipo, (tipoMap.get(tipo) || 0) + 1);
  });

  return {
    total: ambientes.length,
    ativos,
    inativos: ambientes.length - ativos,
    tipos: Array.from(tipoMap.entries())
      .map(([nome, quantidade]) => ({ nome, quantidade }))
      .sort((a, b) => b.quantidade - a.quantidade || a.nome.localeCompare(b.nome))
  };
}

function hasPerfil(usuario, values) {
  const perfil = (usuario.perfil || "").toLowerCase();
  return values.some((value) => perfil.includes(value));
}

function percentage(value, total) {
  if (!total) {
    return 0;
  }
  return Math.round((value / total) * 100);
}
