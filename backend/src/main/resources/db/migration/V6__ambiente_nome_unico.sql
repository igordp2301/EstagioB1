DROP INDEX IF EXISTS uk_ambiente_nome_campus_ci;
CREATE UNIQUE INDEX IF NOT EXISTS uk_ambiente_nome_ci ON ambiente (lower(nome));