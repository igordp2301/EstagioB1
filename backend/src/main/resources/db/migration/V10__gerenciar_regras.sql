ALTER TABLE usuario ADD COLUMN IF NOT EXISTS territorio_campus VARCHAR(120);
ALTER TABLE usuario ADD COLUMN IF NOT EXISTS curso VARCHAR(120);

UPDATE usuario
SET perfil = 'ADMIN'
WHERE lower(email) = 'admin@unifil.br'
  AND perfil = 'GESTOR';

ALTER TABLE regra ADD COLUMN IF NOT EXISTS curso VARCHAR(120);

ALTER TABLE regra DROP CONSTRAINT IF EXISTS ck_regra_tipo;
ALTER TABLE regra ADD CONSTRAINT ck_regra_tipo
    CHECK (tipo IN ('EXCLUSIVIDADE', 'BLOQUEIO_INSTITUCIONAL'));

ALTER TABLE regra DROP CONSTRAINT IF EXISTS ck_regra_periodo;
ALTER TABLE regra ADD CONSTRAINT ck_regra_periodo
    CHECK (fim_em > inicio_em);

ALTER TABLE regra DROP CONSTRAINT IF EXISTS ck_regra_curso_por_tipo;
ALTER TABLE regra ADD CONSTRAINT ck_regra_curso_por_tipo
    CHECK (
        (tipo = 'EXCLUSIVIDADE' AND curso IS NOT NULL AND length(trim(curso)) > 0)
        OR
        (tipo = 'BLOQUEIO_INSTITUCIONAL' AND curso IS NULL)
    );

CREATE INDEX IF NOT EXISTS idx_regra_ambiente_periodo ON regra (ambiente_id, inicio_em, fim_em);
CREATE INDEX IF NOT EXISTS idx_regra_ativo ON regra (ativo);
