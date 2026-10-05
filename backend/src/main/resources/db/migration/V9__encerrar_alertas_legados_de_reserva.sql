UPDATE notificacao
SET status = 'LIDA'
WHERE status = 'NAO_LIDA'
  AND evento = 'RESERVA'
  AND titulo IN ('Nova solicitacao de reserva', 'Reserva editada');
