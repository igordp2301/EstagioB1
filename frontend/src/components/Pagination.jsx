import { useEffect, useState } from "react";

export function usePagination(items, pageSize = 10) {
  const [requestedPage, setPage] = useState(1);
  const totalPages = Math.max(1, Math.ceil(items.length / pageSize));
  const page = Math.min(requestedPage, totalPages);
  const start = (page - 1) * pageSize;

  useEffect(() => {
    if (requestedPage > totalPages) setPage(totalPages);
  }, [requestedPage, totalPages]);

  return {
    pageItems: items.slice(start, start + pageSize),
    controls: { page, totalPages, setPage }
  };
}

export function Pagination({ page, totalPages, setPage }) {
  if (totalPages <= 1) return null;

  return (
    <nav className="pagination" aria-label="Paginação">
      <button className="secondary-button compact" disabled={page === 1} onClick={() => setPage(page - 1)} type="button">Anterior</button>
      <span aria-live="polite">Página {page} de {totalPages}</span>
      <button className="secondary-button compact" disabled={page === totalPages} onClick={() => setPage(page + 1)} type="button">Próxima</button>
    </nav>
  );
}
