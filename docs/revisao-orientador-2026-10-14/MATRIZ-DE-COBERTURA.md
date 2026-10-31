# Matriz de cobertura das especificações e sequências

Revisão de 14/10/2026. Cada identificador abaixo aparece no diagrama Astah e no PDF de leitura por cenário. Os cenários são independentes: não representam uma execução obrigatória de todas as operações em sequência. Os fragmentos `break` interrompem o cenário quando a condição de erro é satisfeita.

O participante Controle reúne segurança, controller, service e tratamento de exceções. Repositórios agrega persistência; cada mensagem identifica explicitamente o repositório responsável. As mensagens do ator descrevem interações; não são assinaturas Java/React. As consultas por ID disponíveis na API estão diferenciadas da abertura de telas que reutilizam a listagem.

## Gerenciar Usuários

| Fluxo da especificação | Cenário no diagrama |
|---|---|
| 2.1 Listagem; 3.1 Consulta | U01 |
| 2.2 Cadastro | U02 |
| 2.3 Visualização; 2.4 e 3.2 Edição | U03 |
| 2.5 e 3.3 Inativação; reativação descrita na revisão | U04 |
| 4.1 Campos obrigatórios, e-mail válido/institucional e unicidade | U02, U03, U05 |
| Senha, perfil e campos condicionais de campus/curso | U02, U03, U05 |
| Nome/e-mail/senha/campus/curso fora dos limites | U05 |
| Registro inexistente e integridade | U05 |
| Desistência antes do envio e inativação cancelada | U04, U05 |
| Autenticação, autorização, parâmetros inválidos, falha inesperada/rede | U00 |

## Gerenciar Ambientes

| Fluxo da especificação | Cenário no diagrama |
|---|---|
| 2.1 Cadastro | A02 |
| 3.1 Consulta e filtros | A01, A03 |
| 3.2 Edição | A03 |
| 3.3 Inativação; reativação descrita na revisão | A04 |
| 4.1 Campos obrigatórios, capacidade, limites e unicidade | A02, A03, A05 |
| Associação de recursos; nenhum recurso informado | A02, A03 |
| Recurso inexistente na associação | A05 |
| Ambiente inexistente e integridade | A05 |
| Desistência e confirmação recusada | A04, A05 |
| Autenticação, perfis de leitura/escrita, parâmetros e falhas | A00 |

## Gerenciar Recursos

Na versão 1.2 da especificação, os antigos títulos 2.1–2.7 passaram a ser itens de lista 1–7, com passos FB1.1, FB1.2 etc. A correspondência abaixo preserva a leitura das referências da versão 1.1 nos diagramas. Os alternativos 3.1–3.12 e os subfluxos 4.1–4.3 mantêm seus identificadores.

| Fluxo da especificação | Cenário no diagrama |
|---|---|
| FB1 Listagem e filtro por nome/descrição (antes 2.1) | C01 |
| FB2 Cadastro (antes 2.2) | C02 |
| FB3 Consulta (antes 2.3) | C03 |
| FB4 Edição (antes 2.4) | C03 |
| FB5 Exclusão (antes 2.5) | C04 |
| FB6 Associação a ambientes (antes 2.6) | C06, A02, A03 |
| FB7 Consulta de ambientes por recurso (antes 2.7) | C06, A01 |
| 3.1 Não autenticado | C00 |
| 3.2 Perfil não autorizado | C00 |
| 3.3 Nome não informado | C05 |
| 3.4 Nome acima de 80 caracteres | C05 |
| 3.5 Descrição acima de 255 caracteres | C05 |
| 3.6 Nome duplicado | C02, C03, C05 |
| 3.7 Recurso não encontrado | C05 |
| 3.8 Exclusão de recurso associado | C04, C05 |
| 3.9 Identificador inválido | C00 |
| 3.10 Recurso inexistente na associação | C06, A05 |
| 3.11 Nenhum resultado no filtro | C01 |
| 3.12 Erro interno | C00, C05 |
| 4.1 Validação dos dados | C02, C03, C05 |
| 4.2 Validação para exclusão | C04, C05 |
| 4.3 Validação da associação | C06, A02, A03, A05 |
| Exclusão cancelada na confirmação | C04 |

## Gerenciar Regras

| Fluxo da nova especificação | Cenário no diagrama |
|---|---|
| 2.1 Listagem e filtros | G01 |
| 2.2 Cadastro | G02 |
| 2.3 Visualização e 2.4 Edição | G03 |
| 2.5 Inativação e 2.6 Reativação | G04 |
| 2.7 Aplicação das regras na reserva | G06; R02, R03, R05 |
| 3.1 Listagem vazia | G01 |
| 3.2 Não autenticado | G00 |
| 3.3 Perfil/campus não autorizado | G00, G05 |
| 3.4 Obrigatoriedade e limites | G05 |
| 3.5 Tipo/vigência inválidos | G05 |
| 3.6 Curso incompatível com o tipo | G05 |
| 3.7 Regra, ambiente ou usuário autenticado inexistente | G05 |
| 3.8 Desistência | G04; fechamento local descrito em G03/G04 |
| 3.9 Parâmetros, integridade, falha interna e rede | G00, G05 |
| 3.10 Reserva impedida por bloqueio ou exclusividade | G06 |
| 4.1 Validação dos dados | G02, G03, G05 |
| 4.2 Validação de perfil/campus | G02, G03, G04, G05 |
| 4.3 Validação de regras para reserva | G06 |

## Gerenciar Reservas

| Fluxo da especificação | Cenário no diagrama |
|---|---|
| 2.1 Listagem e filtros por perfil | R01 |
| 2.2 Solicitação | R02 |
| 2.3 Visualização; 2.4 Edição | R03 |
| 2.5 Cancelamento | R04 |
| 3.1 Nenhuma reserva encontrada | R01 |
| 3.2 Campos obrigatórios | R07 |
| 3.3 Ambiente indisponível | R07; consultas em R02, R03, R05 |
| 3.4 Datas/horários inválidos | R07 |
| 3.5 Desistência antes do envio | R04, R05, R06; fechamento de formulário descrito na revisão |
| 3.6 Reserva inexistente/indisponível ao Professor | R08 |
| 3.7 Edição não permitida | R03, R08 |
| 3.8 Cancelamento não permitido | R04, R08 |
| 3.9 Falha no processamento | R00, R08 |
| 3.10 Aprovação | R05 |
| 3.11 Reprovação | R06 |
| 4.1 Validação dos dados, ambiente ativo e capacidade | R02, R03, R07 |
| 4.2 Disponibilidade e exclusão do próprio ID | R02, R03, R05, R07 |
| 4.3 Situação, histórico e notificações | R02 a R06 |
| Perfil/campus, situação pendente e justificativa | R00, R05, R06, R08 |
| Bloqueio institucional e exclusividade por curso | R07, G06 |

## Esclarecimentos de escopo incorporados aos documentos

- Usuários e Ambientes são inativados e podem ser reativados. Recursos são excluídos fisicamente apenas quando não possuem vínculos. Reservas usam cancelamento lógico.
- Reservas PENDENTES e APROVADAS ocupam o período. A edição retorna a PENDENTE e gera nova análise.
- Fechar o prompt de motivo do cancelamento de reserva ainda envia motivo vazio no frontend atual. A desistência sem alteração aplica-se ao fechamento de formulário, à confirmação de aprovação e ao prompt de reprovação vazio/cancelado.
- CONCLUIDA existe no enum, mas ainda não há operação ou rotina implementada para concluir reservas. Foi identificada como previsão no texto e na nota final R08, sem criar endpoint fictício.
- Não há janela institucional adicional nem antecedência mínima separada do início da reserva. A validação atual exige período futuro e fim posterior ao início.
- Não foram acrescentadas ao código regras novas de unicidade de regras, proibição de sobreposição de regras ou reprocessamento de reservas já existentes.

## Verificação

O projeto Astah é gerado pela API oficial e reaberto por um verificador independente. A verificação exige cinco diagramas, quatro participantes por diagrama, 35 cenários e 70 desvios, sem sucesso ou persistência nos fragmentos de erro. A ordem vertical das respostas HTTP também é conferida. As imagens são exportadas pelo comando oficial do Astah. Os documentos são lidos novamente no Drive e suas versões em PDF são usadas na conferência visual.
