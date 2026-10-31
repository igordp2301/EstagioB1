# Diagramas de sequência com validações simples

Revisão de 15/10/2026, conforme o pedido de restaurar a simplicidade anterior.

A entrega volta ao modelo do arquivo `Sequence Diagram - cinco casos.asta`, de 07/10/2026, anterior à revisão extensa. Foram preservados os cinco diagramas, os quatro participantes de cada um, as operações principais, os argumentos e os retornos já existentes.

As inclusões são pequenas verificações dentro do controle. Cada desenho possui uma única saída curta de erro: informar a mensagem, apresentá-la ao usuário e encerrar a operação. Esse tratamento é resumido uma vez e vale também para as demais validações indicadas no desenho.

| Diagrama | Validações acrescentadas |
|---|---|
| Usuários | Dados no cadastro e na edição. |
| Ambientes | Dados no cadastro e na edição. |
| Recursos | Dados no cadastro e na edição; ausência de vínculos antes da exclusão. |
| Regras | Dados no cadastro e na edição. |
| Reservas | Dados na solicitação e edição; situação no cancelamento e reprovação; disponibilidade na aprovação. |

Não foram criados cenários separados para cada campo inválido, falha de rede, erro de servidor ou parâmetro malformado. As notas curtas do modelo anterior continuam explicando as regras essenciais. As mensagens novas descrevem o processamento do controle e não representam novos endpoints do sistema.

O arquivo editável e as cinco imagens estão nesta pasta. O PDF reúne um diagrama por página. Essa entrega substitui a versão extensa de 35 cenários como versão atual no Drive. A versão extensa permanece no histórico e na pasta local da revisão de 14/10/2026.

Conferência: as 196 mensagens originais foram preservadas. A versão simples tem 220 mensagens no total, incluindo 14 verificações e dez mensagens de erro distribuídas em cinco desvios, um por diagrama. A versão extensa tinha 769 mensagens e 70 desvios. O arquivo foi reaberto pela API do Astah e comparado com a base anterior; as imagens foram exportadas pelo próprio Astah e verificadas visualmente.
