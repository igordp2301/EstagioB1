ALTER TABLE reserva
    ALTER COLUMN solicitante_id SET NOT NULL,
    ALTER COLUMN ambiente_id SET NOT NULL,
    ALTER COLUMN inicio_em SET NOT NULL,
    ALTER COLUMN fim_em SET NOT NULL,
    ALTER COLUMN finalidade SET NOT NULL,
    ALTER COLUMN status SET NOT NULL;

CREATE INDEX IF NOT EXISTS idx_reserva_status ON reserva (status);
CREATE INDEX IF NOT EXISTS idx_reserva_periodo ON reserva (ambiente_id, inicio_em, fim_em);
CREATE INDEX IF NOT EXISTS idx_notificacao_destinatario ON notificacao (destinatario_usuario_id, status);
