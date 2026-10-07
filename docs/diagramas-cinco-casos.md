# Cinco casos de uso: sequencias simplificadas

Arquivo editavel: [Sequence Diagram - cinco casos.asta](Sequence%20Diagram%20-%20cinco%20casos.asta).

Os dois diagramas aprovados de usuarios e ambientes foram preservados. Foram acrescentados Gerenciar Recursos, Gerenciar Regras e Gerenciar Reservas, incluindo solicitacoes e analise. Cada diagrama tem quatro participantes, chamadas com argumentos e retornos, notas curtas e nenhum fragmento opt, alt ou break.

## Recursos

[Imagem](diagramas-cinco-casos/SequenceRecursos/Gerenciar%20Recursos.png).

Listar, cadastrar, editar e excluir. A pesquisa por nome/descricao e local. A edicao abre com o objeto da listagem, sem GET por ID. O backend valida unicidade e impede excluir recurso vinculado a ambiente. DELETE e exclusao fisica e responde 204 sem corpo; nao e inativacao.

Fontes: `RecursoController.java`, `RecursoService.java`, `RecursoRepository.java`, `RecursoRequest.java`, `RecursoResponse.java` e `frontend/src/pages/RecursosPage.jsx`.

## Regras

[Imagem](diagramas-cinco-casos/SequenceRegras/Gerenciar%20Regras.png).

Listar, mostrar detalhes locais, cadastrar, editar, inativar e ativar. Edicao e detalhes reutilizam a listagem. Gestor administra ambientes do seu campus; ADMIN nao possui essa restricao. Exclusividade exige curso; bloqueio institucional nao deve possuir curso; fim da vigencia deve ser posterior ao inicio. Resolucao do ambiente e identificacao do usuario estao resumidas em notas, sem atribuir suas consultas a RegraRepository.

Fontes: `RegraController.java`, `RegraService.java`, `RegraRepository.java`, `RegraRequest.java`, `RegraResponse.java` e `frontend/src/pages/RegrasPage.jsx`.

## Reservas

[Imagem](diagramas-cinco-casos/SequenceReservas/Gerenciar%20Reservas.png).

Listar, solicitar, editar, cancelar, aprovar e reprovar. A linha de vida do ator representa um perfil por cenario: Professor nas solicitacoes, edicoes e cancelamentos; Gestor/ADMIN na analise. Os nomes das mensagens do ator descrevem interacoes, nao metodos Java ou funcoes React.

Solicitar cria reserva PENDENTE; editar uma reserva propria, futura e PENDENTE/APROVADA envia novamente para analise. Aprovar/reprovar exige reserva PENDENTE e acesso ao ambiente. Cancelar muda o status para CANCELADA, sem exclusao fisica. Justificativa de reprovacao e obrigatoria; motivo de cancelamento e opcional. Fechar o prompt de motivo ainda envia cancelamento com motivo vazio, conforme a implementacao atual.

Datas, capacidade, disponibilidade e regras sao validadas antes do salvamento. Historico e notificacoes sao dependencias resumidas em notas; suas consultas nao foram atribuidas a ReservaRepository. Nao foi inventado um endpoint de historico nem uma operacao para concluir reserva.

Fontes: `ReservaController.java`, `ReservaService.java`, `ReservaRepository.java`, `ReservaRequest.java`, `ReservaResponse.java`, `ReprovarReservaRequest.java`, `CancelarReservaRequest.java`, `RegraService.java` e `frontend/src/pages/ReservasPage.jsx`.

## Verificacao

O arquivo foi salvo, reaberto e validado com a API oficial do Astah 10.1. Foram confirmados cinco diagramas, quatro participantes por diagrama e ausencia de fragmentos combinados. Recursos tem 30 mensagens; Regras, 40; Reservas, 46. As imagens foram revisadas visualmente.

As notas de erro resumem as validacoes 422, ausencias 404 e, quando relevante, permissao 403 de `GlobalExceptionHandler.java`. A interface exibe erros com `resolveMessage`; as setas mostram os caminhos de sucesso, nao uma sequencia obrigatoria de CRUD. O codigo funcional nao foi alterado.

O arquivo de casos de uso `UseCase Diagram0.asta` possui os nomes correspondentes, mas as definicoes textuais dos casos estao vazias; o comportamento foi rastreado no codigo atual. A versao anterior com dois diagramas permanece intacta em `Sequence Diagram - simplificado.asta`.
