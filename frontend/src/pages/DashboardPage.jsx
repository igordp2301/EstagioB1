export function DashboardPage() {
  return (
    <section className="panel dashboard-grid">
      <div>
        <h1>Dashboard</h1>
        <p>Estrutura base pronta para novos modulos da aplicacao.</p>
      </div>

      <div className="stats-grid">
        <article className="stat-card">
          <span>Total de modulos</span>
          <strong>6</strong>
        </article>
        <article className="stat-card">
          <span>Auth</span>
          <strong>JWT</strong>
        </article>
        <article className="stat-card">
          <span>Banco</span>
          <strong>PostgreSQL</strong>
        </article>
      </div>
    </section>
  );
}
