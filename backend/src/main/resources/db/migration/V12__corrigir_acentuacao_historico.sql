-- Atualiza somente mensagens fixas geradas pelo sistema, preservando textos dos usuários.
UPDATE reserva_historico
SET descricao = CASE descricao
    WHEN 'Solicitacao de reserva registrada.'
        THEN 'Solicitação de reserva registrada.'
    WHEN 'Reserva editada e enviada para nova analise.'
        THEN 'Reserva editada e enviada para nova análise.'
    ELSE descricao
END
WHERE descricao IN (
    'Solicitacao de reserva registrada.',
    'Reserva editada e enviada para nova analise.'
);

-- Corrige descrições de exemplo apenas quando ainda mantêm o texto original.
UPDATE recurso
SET descricao = 'Projetor multimídia.'
WHERE id = '33333333-3333-3333-3333-333333333333'
  AND descricao = 'Projetor multimidia.';

UPDATE recurso
SET descricao = 'Notebook disponível no ambiente.'
WHERE id = '44444444-4444-4444-4444-444444444444'
  AND descricao = 'Notebook disponivel no ambiente.';

UPDATE recurso
SET descricao = 'Climatização disponível.'
WHERE id = '77777777-7777-7777-7777-777777777777'
  AND descricao = 'Climatizacao disponivel.';
