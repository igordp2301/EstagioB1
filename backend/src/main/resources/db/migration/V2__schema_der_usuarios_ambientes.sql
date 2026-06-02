CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS perfil (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome VARCHAR(50) NOT NULL UNIQUE,
    descricao VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS usuario (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL,
    senha_hash VARCHAR(255) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    perfil_id UUID REFERENCES perfil(id),
    estado VARCHAR(40) NOT NULL DEFAULT 'ATIVO_SEM_PERFIL'
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_usuario_email ON usuario (LOWER(email));
CREATE INDEX IF NOT EXISTS idx_usuario_nome ON usuario (nome);
CREATE INDEX IF NOT EXISTS idx_usuario_perfil_id ON usuario (perfil_id);

CREATE TABLE IF NOT EXISTS ambiente (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome VARCHAR(120) NOT NULL,
    tipo VARCHAR(80) NOT NULL,
    capacidade INT NOT NULL CHECK (capacidade > 0),
    territorio_campus VARCHAR(120),
    recursos VARCHAR(500),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    observacoes VARCHAR(500),
    estado VARCHAR(40) NOT NULL DEFAULT 'DISPONIVEL'
);

CREATE INDEX IF NOT EXISTS idx_ambiente_nome ON ambiente (nome);
CREATE INDEX IF NOT EXISTS idx_ambiente_ativo ON ambiente (ativo);

CREATE TABLE IF NOT EXISTS reserva (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    solicitante_id UUID REFERENCES usuario(id),
    ambiente_id UUID REFERENCES ambiente(id),
    aprovador_id UUID REFERENCES usuario(id),
    motivo_rejeicao VARCHAR(500),
    inicio_em TIMESTAMPTZ,
    fim_em TIMESTAMPTZ,
    publico_previsto INT,
    finalidade VARCHAR(160),
    status VARCHAR(40),
    criado_em TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_reserva_ambiente_id ON reserva (ambiente_id);
CREATE INDEX IF NOT EXISTS idx_reserva_solicitante_id ON reserva (solicitante_id);

CREATE TABLE IF NOT EXISTS reserva_historico (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reserva_id UUID REFERENCES reserva(id),
    acao VARCHAR(80),
    usuario_id UUID REFERENCES usuario(id),
    data_hora TIMESTAMPTZ,
    descricao VARCHAR(500)
);

CREATE TABLE IF NOT EXISTS notificacao (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tipo VARCHAR(80),
    evento VARCHAR(120),
    destinatario_usuario_id UUID REFERENCES usuario(id),
    titulo VARCHAR(160),
    mensagem VARCHAR(500),
    status VARCHAR(40),
    tentativas INT DEFAULT 0,
    enviada_em TIMESTAMPTZ,
    criada_em TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS regra (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tipo VARCHAR(80),
    ambiente_id UUID REFERENCES ambiente(id),
    descricao VARCHAR(500),
    inicio_em TIMESTAMPTZ,
    fim_em TIMESTAMPTZ,
    ativo BOOLEAN NOT NULL DEFAULT TRUE
);

INSERT INTO perfil (id, nome, descricao) VALUES
('11111111-1111-1111-1111-111111111111', 'GESTOR', 'Perfil com permissao para gerenciar usuarios e ambientes.'),
('22222222-2222-2222-2222-222222222222', 'PROFESSOR', 'Perfil para solicitacao e acompanhamento de reservas.')
ON CONFLICT (nome) DO NOTHING;

INSERT INTO usuario (id, nome, email, senha_hash, ativo, perfil_id, estado) VALUES
(
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    'Administrador',
    'admin@unifil.br',
    '$2a$10$BK/F8vMHj3dfCjUhscOK/.qsjuX.IJNbM3mBmRozubN0iR5oyqUYe',
    TRUE,
    '11111111-1111-1111-1111-111111111111',
    'ATIVO_COM_PERFIL'
)
ON CONFLICT DO NOTHING;
