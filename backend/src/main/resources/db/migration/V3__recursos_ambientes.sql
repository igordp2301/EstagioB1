CREATE TABLE IF NOT EXISTS recurso (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome VARCHAR(80) NOT NULL UNIQUE,
    descricao VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS ambiente_recurso (
    ambiente_id UUID NOT NULL REFERENCES ambiente(id) ON DELETE CASCADE,
    recurso_id UUID NOT NULL REFERENCES recurso(id) ON DELETE RESTRICT,
    PRIMARY KEY (ambiente_id, recurso_id)
);

CREATE INDEX IF NOT EXISTS idx_ambiente_recurso_recurso_id ON ambiente_recurso (recurso_id);

INSERT INTO recurso (id, nome, descricao) VALUES
('33333333-3333-3333-3333-333333333333', 'Projetor', 'Projetor multimidia.'),
('44444444-4444-4444-4444-444444444444', 'Notebook', 'Notebook disponivel no ambiente.'),
('55555555-5555-5555-5555-555555555555', 'Computadores', 'Computadores para uso em aula.'),
('66666666-6666-6666-6666-666666666666', 'Quadro', 'Quadro branco ou lousa.'),
('77777777-7777-7777-7777-777777777777', 'Ar-condicionado', 'Climatizacao disponivel.')
ON CONFLICT (nome) DO NOTHING;

