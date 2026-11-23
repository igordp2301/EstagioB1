DROP INDEX IF EXISTS uk_recurso_nome_ci;
CREATE UNIQUE INDEX uk_recurso_nome_ci ON recurso (lower(btrim(nome)));

CREATE TABLE curso (
    nome VARCHAR(120) PRIMARY KEY,
    CHECK (length(btrim(nome)) > 0)
);

CREATE UNIQUE INDEX uk_curso_nome_ci ON curso (lower(btrim(nome)));

INSERT INTO curso (nome)
SELECT min(btrim(nome))
FROM (
    SELECT curso AS nome FROM usuario
    UNION ALL
    SELECT curso AS nome FROM regra
) AS cursos_existentes
WHERE btrim(nome) <> ''
GROUP BY lower(btrim(nome));
