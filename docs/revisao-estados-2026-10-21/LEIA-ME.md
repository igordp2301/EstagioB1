# Diagramas de estado corrigidos — 21/10/2026

Modelo nativo: `Diagramas de Estado - Central de Reservas - corrigidos.asta`.
As quatro imagens são exportadas pelo Astah e ficam em `imagens/`.

| Caso de uso | Estados representados |
|---|---|
| Gerenciar Usuários | Ativo e Inativo |
| Gerenciar Ambientes | Disponível e Inativo |
| Gerenciar Regras | Ativa e Inativa |
| Gerenciar Reservas | Pendente, Aprovada, Reprovada e Cancelada |
| Gerenciar Recursos | Sem diagrama próprio: cadastro, edição, consulta, associação e exclusão não constituem uma máquina de situações persistidas do recurso. |

Foram retirados Não cadastrado, Em cadastro, Em validação, Em edição e Em validação de edição. Não foram mantidas setas de consulta, exibição de erros ou atualização que não alteram os estados representados. Inativação permite reativação e não conduz a um estado final artificial.

Usuários usa uma visão resumida da situação cadastral, pelo atributo `ativo`. Ativo abrange os valores persistidos ATIVO_COM_PERFIL e ATIVO_SEM_PERFIL; permissões e alterações de perfil continuam descritas no caso de uso e não foram desdobradas nesta visão. O estado Inativo impede autenticação.

Ambientes usa os estados persistidos DISPONIVEL e INATIVO. Disponível significa cadastro habilitado; uma reserva ainda depende da disponibilidade do período e das regras. Manutenção não possui estado nem transição implementados e não foi acrescentada.

Regras representa a ativação/inativação persistida. A regra ativa só é considerada quando sua vigência se sobrepõe ao período da reserva. O pequeno losango inicial contempla o cadastro ativo por padrão e a possibilidade de cadastrar uma regra inativa. Alterar a situação na edição corresponde às mesmas transições ativar/inativar.

Reservas representa as mudanças efetivamente implementadas: solicitação gera Pendente; aprovação gera Aprovada; reprovação gera Reprovada; cancelamento gera Cancelada. Editar uma Aprovada retorna a Pendente. Editar uma Pendente mantém seu estado e foi omitido para simplificar. Edição e cancelamento exigem reserva ainda não iniciada, além das permissões e validações do caso de uso. Cancelada e Reprovada preservam o registro e não possuem saídas nesses fluxos. Concluída existe no enum, mas o caso de uso e o serviço não implementam sua transição; por isso não foi inventada uma conclusão automática.

Base: duas imagens obtidas da pasta fornecida no Drive, especificações dos cinco casos de uso da entrega padronizada de 15/10/2026 e entidades/serviços do backend atual. Os originais do Drive foram preservados localmente em `fontes/`.

Verificação: arquivo reaberto pela API do Astah; quatro diagramas, dez estados persistentes, dezessete transições, conexões válidas e nenhuma sobreposição de estados. Imagens exportadas pelo próprio Astah e conferidas visualmente.
