ALTER TABLE notificacao
    ADD COLUMN IF NOT EXISTS reserva_id UUID REFERENCES reserva(id);

CREATE INDEX IF NOT EXISTS idx_notificacao_reserva_id ON notificacao (reserva_id, status);