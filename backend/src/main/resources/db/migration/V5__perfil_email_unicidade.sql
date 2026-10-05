ALTER TABLE usuario ADD COLUMN IF NOT EXISTS perfil VARCHAR(20);

UPDATE usuario u
SET perfil = p.nome
FROM perfil p
WHERE u.perfil_id = p.id
  AND p.nome IN ('GESTOR', 'PROFESSOR');

ALTER TABLE usuario DROP CONSTRAINT IF EXISTS usuario_perfil_id_fkey;
ALTER TABLE usuario DROP COLUMN IF EXISTS perfil_id;
DROP INDEX IF EXISTS idx_usuario_perfil_id;
DROP TABLE IF EXISTS perfil;

ALTER TABLE usuario DROP CONSTRAINT IF EXISTS ck_usuario_email_institucional;
ALTER TABLE usuario ADD CONSTRAINT ck_usuario_email_institucional
    CHECK (email = lower(email) AND email ~ '^[^@[:space:]]+@unifil\.br$');

CREATE INDEX IF NOT EXISTS idx_usuario_perfil ON usuario (perfil);
CREATE UNIQUE INDEX IF NOT EXISTS uk_recurso_nome_ci ON recurso (lower(nome));
CREATE UNIQUE INDEX IF NOT EXISTS uk_ambiente_nome_campus_ci
  ON ambiente (lower(nome), coalesce(lower(territorio_campus), ''));