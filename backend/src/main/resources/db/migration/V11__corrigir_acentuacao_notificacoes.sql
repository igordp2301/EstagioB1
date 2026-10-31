UPDATE notificacao
SET titulo = 'Nova solicitação de reserva'
WHERE titulo = 'Nova solicitacao de reserva';

UPDATE notificacao
SET mensagem = CASE mensagem
    WHEN 'Existe uma nova reserva aguardando analise.'
        THEN 'Existe uma nova reserva aguardando análise.'
    WHEN 'Uma reserva foi alterada e aguarda analise.'
        THEN 'Uma reserva foi alterada e aguarda análise.'
    WHEN 'Sua solicitacao de reserva foi aprovada.'
        THEN 'Sua solicitação de reserva foi aprovada.'
    ELSE mensagem
END
WHERE mensagem IN (
    'Existe uma nova reserva aguardando analise.',
    'Uma reserva foi alterada e aguarda analise.',
    'Sua solicitacao de reserva foi aprovada.'
);

UPDATE notificacao
SET mensagem = 'Sua solicitação de reserva foi reprovada. Justificativa: '
    || substring(mensagem FROM char_length('Sua solicitacao de reserva foi reprovada. Justificativa: ') + 1)
WHERE mensagem LIKE 'Sua solicitacao de reserva foi reprovada. Justificativa: %';
