# Revisao dos diagramas de sequencia

## Entrega

- [Astah editavel corrigido](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/docs/Sequence Diagram - corrigido.asta>)
- [Imagem completa: usuarios](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/docs/SequenceUsuarios/Gerenciar Usuários.png>)
- [Imagem completa: ambientes](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/docs/SequenceAmbientes/Gerenciar Ambientes.png>)

O original em `C:/Users/a930327/OneDrive - ATOS/Documents/Estágio/Sequence/Sequence Diagram.asta` nao foi sobrescrito. A copia anterior a revisao permanece em `docs/Sequence Diagram - revisao.asta`. Foram mantidos os dois diagramas no mesmo projeto, seus namespaces, as classes originais e os quatro participantes de cada desenho. As apresentacoes foram reorganizadas para acomodar os fluxos que faltavam. Nao houve modificacao de codigo funcional.

## Resultado Para O Professor

Os parametros e retornos **existem no codigo**. A omissao era da documentacao dos diagramas, nao uma ausencia geral de argumentos ou respostas na implementacao. Java declara DTOs, UUID, String, Boolean, colecoes, entidades e `void`. O frontend e JavaScript: nao possui declaracoes TypeScript de retorno; `apiRequest` e assincrona e entrega o corpo JSON/texto ou rejeita com Error. Os tipos Promise mencionados nas notas descrevem esse comportamento, nao uma assinatura tipada existente.

Os repositories devolvem entidades, Optional ou boolean, nunca status HTTP. Os controllers convertem as entidades para DTOs; POST devolve `ResponseEntity<ResponseDTO>` com 201/Location e PUT/PATCH/GET respondem 200 quando concluidos. A validacao interna `validarAlteracoes` retorna `void`; ela pode lancar uma excecao.

## O Que Foi Implementado

| Diagrama | Correcoes aplicadas |
|---|---|
| Gerenciar Usuarios | Filtros e listagem tipada; lista vazia; cadastro com validacao, email normalizado/duplicidade e hash de senha; GET por UUID para editar; formulario e envio das alteracoes pelo Gestor; PUT com buscas/validacoes; senha opcional; PATCH de inativacao e ativacao; confirmacao somente para inativar; cancelamento sem HTTP; respostas de erro e efeitos reais da interface. |
| Gerenciar Ambientes | Filtros tipados; lista vazia; cadastro e atualizacao com unicidade, capacidade e resolucao de recursos; DTO com `Set<UUID>`; abertura da edicao com o objeto da listagem, sem GET inicial inventado; ordem real das validacoes antes de findById no PUT; fechamento do modal e recarga; PATCH de inativacao/ativacao; confirmacao/cancelamento; erros de recurso inexistente e persistencia. |

`alt` diferencia lista com itens / lista vazia. `opt` representa senha preenchida e inativacao confirmada. Os cenarios de operacao possuem guardas de escolha, para nao sugerir CRUD obrigatoriamente sequencial. `break` representa erros que encerram a interacao: o fluxo nao prossegue para o caminho de sucesso. Cada requisicao repetida em um caminho de falha e uma alternativa daquela operacao, nao uma repeticao obrigatoria de chamadas. As guardas de erro descrevem resultados do processamento, nao validacoes antecipadas no browser.

ControleUsuarios/ControleAmbientes abstraem controller, service e handler. Usuarios/Ambientes abstraem seus repositories; a entidade JPA nao executa consultas. RecursoService e RecursoRepository foram explicados sem atribuir suas buscas a AmbienteRepository e sem criar uma quinta linha de vida. As notas foram ligadas aos fragmentos correspondentes para evitar conectores atravessando as setas. Acoes do Gestor e mensagens de exibirFormulario/exibir/navigate sao descricoes de interacao, nao metodos inventados de backend.

## Rastreabilidade De Usuarios

| Operacao | Frontend / HTTP | Controller e retorno declarado | Processamento/persistencia e resultado |
|---|---|---|---|
| Listar | `loadData(nextFilters)` -> `fetchUsuarios(filters)` -> GET `/api/users` | `visualizarUsuarios(Boolean ativo, String nome, String email, String perfil): List<UsuarioResponse>` | Service `visualizarUsuarios(...)` -> `findUsuarios(...)`; repository `findAll(spec, Sort.by(ASC,"nome")): List<Usuario>`; 200 com lista de DTOs. Lista vazia exibe "Nenhum usuario cadastrado.". |
| Consultar para editar | `UsuarioFormPage.load()` -> GET `/api/users/{id}` | `findUsuarios(UUID id): UsuarioResponse` | Service `findById(UUID): Usuario`; repository herdado `findById(UUID): Optional<Usuario>`; Optional.empty provoca 404; encontrado apresenta formulario e senha vazia. |
| Cadastrar | `handleSubmit(event)` -> POST `/api/users`, body UsuarioRequest | `cadastrarUsuarios(UsuarioRequest): ResponseEntity<UsuarioResponse>` | `cadastrarUsuarios` -> `createUsuarios(enviarDadosUsuarios(request))`; validarAlteracoes(request,null,true); findByEmailIgnoreCase; encode; save retorna Usuario; 201 com UsuarioResponse; navigate("/usuarios"). |
| Atualizar | `handleSubmit(event)` -> PUT `/api/users/{id}`, body UsuarioRequest | `atualizarUsuarios(UUID,UsuarioRequest): UsuarioResponse` | `updateUsuarios` -> `atualizarUsuarios`; findById primeiro, validarAlteracoes(request,id,false), setters, senha somente se hasText, save retorna Usuario; 200 DTO e navigate. |
| Inativar | `inativarUsuario(id)` -> window.confirm -> runAction -> PATCH `/api/users/{id}/inativar` | `inativarUsuario(UUID): UsuarioResponse` | findById, setAtivo(false), save; 200 DTO; "Usuario inativado." e loadData. Confirmacao false: return sem backend. |
| Ativar | `ativarUsuario(id)` -> runAction -> PATCH `/api/users/{id}/ativar` | `ativarUsuario(UUID): UsuarioResponse` | findById, setAtivo(true), save; 200 DTO; "Usuario ativado." e loadData. Nao ha confirmacao. |

Evidencias: [UsuarioController.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/controller/UsuarioController.java:38>), [UsuarioService.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/service/UsuarioService.java:32>), [UsuarioRepository.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/repository/UsuarioRepository.java:10>), [UsuariosPage.jsx](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/frontend/src/pages/UsuariosPage.jsx:19>), [UsuarioFormPage.jsx](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/frontend/src/pages/UsuarioFormPage.jsx:24>).

UsuarioRequest possui `nome,email,senha,perfil,territorioCampus,curso: String`. Nome obrigatorio/max120; email obrigatorio, valido, institucional @unifil.br/max160; senha nullable mas tamanho6..120 quando fornecida, obrigatoria no cadastro por regra do service; campus/curso max120. GESTOR exige campus; PROFESSOR exige curso; perfil pode ser null ou ADMIN/GESTOR/PROFESSOR. Email e trim/lowercase, `findByEmailIgnoreCase(String): Optional<Usuario>`. A duplicidade rejeita apenas resultado com ID diferente de currentId; o proprio email e permitido na edicao. `validarAlteracoes(UsuarioRequest,UUID,boolean): void` e `exibirErros(String): void` (este lanca BusinessException).

UsuarioResponse: id UUID; nome/email/perfil/territorioCampus/curso String; ativo boolean; criadoEm/atualizadoEm OffsetDateTime; estado UsuarioEstado. Senha/hash nao sao devolvidos. Evidencias: [UsuarioRequest.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/dto/request/UsuarioRequest.java:8>), [UsuarioResponse.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/dto/response/UsuarioResponse.java:8>), [validarAlteracoes](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/service/UsuarioService.java:132>).

## Rastreabilidade De Ambientes

| Operacao | Frontend / HTTP | Controller e retorno declarado | Processamento/persistencia e resultado |
|---|---|---|---|
| Listar | `loadAmbientes(nextFilters)` -> `fetchAmbientes(filters)` e GET `/api/recursos` em Promise.all | `visualizarAmbientes(Boolean ativo,String nome,String tipo,String campus,UUID recursoId): List<AmbienteResponse>` | `visualizarAmbientes` -> `findAmbientes`; findAll(spec,Sort.by(ASC,"nome")) retorna List<Ambiente>; 200 DTOs; vazio exibe "Nenhum ambiente cadastrado.". |
| Cadastrar | `openCreateModal()`; `submitAmbiente(event)` -> POST `/api/ambientes` | `cadastrarAmbientes(AmbienteRequest): ResponseEntity<AmbienteResponse>` | `createAmbientes(enviarDadosAmbientes(request))`; validarAlteracoes, validarUnicidade(request,null), existsDuplicate retorna boolean, recursos, save retorna Ambiente; 201 DTO, feedback, fecha modal, loadAmbientes. |
| Editar/atualizar | `openEditModal(ambiente)` usa objeto da lista; `submitAmbiente(event)` -> PUT `/api/ambientes/{id}` | `atualizarAmbientes(UUID,AmbienteRequest): AmbienteResponse` | `updateAmbientes` -> `atualizarAmbientes`; validarAlteracoes -> validarUnicidade/existsDuplicate -> findById -> setters/recursos -> save; 200 DTO, "Ambiente atualizado.", fecha modal e recarrega. |
| Inativar | `inativarAmbiente(id)` -> confirm -> runAction -> PATCH `/api/ambientes/{id}/inativar` | `inativarAmbientes(UUID): AmbienteResponse` | findById, setAtivo(false), save; 200 DTO; "Ambiente inativado." e loadAmbientes. Cancelamento nao chama backend; sem bloqueio por reservas. |
| Ativar | `ativarAmbiente(id)` -> runAction -> PATCH `/api/ambientes/{id}/ativar` | `ativarAmbientes(UUID): AmbienteResponse` | findById, setAtivo(true), save; 200 DTO; "Ambiente ativado." e loadAmbientes; sem confirm. |

Evidencias: [AmbienteController.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/controller/AmbienteController.java:39>), [AmbienteService.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/service/AmbienteService.java:34>), [AmbienteRepository.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/repository/AmbienteRepository.java:11>), [AmbientesPage.jsx](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/frontend/src/pages/AmbientesPage.jsx:45>).

AmbienteRequest: nome/tipo/territorioCampus/observacoes String, capacidade Integer, recursoIds Set<UUID>. Nome/tipo obrigatorios/max120/80; capacidade nao null e >=1; campus max120, mas nao obrigatorio por @NotBlank; observacoes max500. validarAlteracoes(AmbienteRequest) e validarUnicidade(AmbienteRequest,UUID) retornam void; existsDuplicate(String,UUID) retorna boolean. `RecursoService.findAllByIds(Set<UUID>): Set<Recurso>` e SEMPRE chamado, mesmo null/vazio (retorna conjunto vazio). Para IDs nao vazios, chama findById de cada recurso, usa RecursoRepository e lanca ResourceNotFoundException se faltar algum.

AmbienteResponse: id UUID; nome/tipo/territorioCampus/observacoes String; capacidade Integer; recursos List<RecursoResponse>; ativo boolean; estado AmbienteEstado. Evidencias: [AmbienteRequest.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/dto/request/AmbienteRequest.java:10>), [AmbienteResponse.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/dto/response/AmbienteResponse.java:8>), [RecursoService.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/service/RecursoService.java:72>).

As duas telas usam duas consultas (ativo=true/false) para status "Todos", unindo e ordenando os resultados. Na tela de ambientes, submitAmbiente tambem verifica duplicidade na lista antes do HTTP; se encontrar, setError e return, mantendo modal aberto. Essa validacao nao substitui a do backend. Uma falha ao recarregar depois de salvar/PATCH pode aparecer na tela, mas nao desfaz a operacao ja concluida.

## Erros Verificados

| Condicao | Handler e parametros reais | HTTP / corpo / interface |
|---|---|---|
| Usuario/ambiente/recurso inexistente | `handleNotFound(ResourceNotFoundException)` | 404 / ApiErrorResponse; mensagem da excecao; sem continuacao para sucesso. |
| DTO invalido | `handleValidation(MethodArgumentNotValidException)` | 422 / ApiErrorResponse com errors[{field,message}]; resolveMessage concatena mensagens de campos. |
| Regra de negocio/duplicidade | `handleBusiness(RuntimeException)` | 422 / ApiErrorResponse; mensagem da excecao; nao foi inventado 409. |
| Violacao de integridade ao persistir | `handleBusiness(RuntimeException)` | 422 / ApiErrorResponse; save lanca excecao (nao retorno normal); sem sucesso. |
| UUID/Boolean malformado | `handleTypeMismatch()` | 400 / "Parametro informado em formato invalido.". |
| AccessDeniedException na autorizacao de metodo | `handleAccessDenied()` | 403 / "Voce nao possui permissao para executar esta acao.". |
| Outra Exception | `handleUnexpected(Exception)` | 500 / "Ocorreu um erro inesperado.". |
| fetch rejeita sem resposta | Sem handler/resposta HTTP observavel na tela | Error -> catch -> resolveMessage -> setError; nao comprova que o servidor nao executou a requisicao. |

Todos os handlers listados devolvem ApiErrorResponse. Seus campos sao timestamp OffsetDateTime, status int, error/message String e errors List<FieldValidationError>; este possui field/message String. apiRequest adiciona Authorization quando existe token, parseResponse lanca Error com status/payload para HTTP nao OK. Autenticacao nao e retorno de repository: handleBadCredentials() mapeia 401 no fluxo de login; respostas dos filtros de seguranca nao foram equiparadas automaticamente a esse handler.

Evidencias: [GlobalExceptionHandler.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/exception/GlobalExceptionHandler.java:19>), [ApiErrorResponse.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/exception/ApiErrorResponse.java:6>), [client.js](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/frontend/src/api/client.js:19>), [resolveMessage](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/frontend/src/pages/UsuariosPage.jsx:202>). UsuarioController exige ADMIN/GESTOR; AmbienteController permite leitura tambem a PROFESSOR, mas escrita exige ADMIN/GESTOR.

## Divergencias E Limites

- O desenho antigo de ambientes usava get/set/delete/OK e uma consulta inicial para editar. O codigo usa metodos concretos, DTOs e inativacao; a edicao do modal nao faz GET inicial. Essas divergencias foram corrigidas.
- O caso de uso encontrado em `C:/Users/a930327/OneDrive - ATOS/Documents/Estágio/UseCase/UseCase Diagram0.asta` contem Suc_Gerenciar_Usuarios e Suc_Gerenciar_Ambientes (nomes acentuados no arquivo), mas suas definicoes textuais estao vazias. Foi possivel conferir o escopo grafico, nao validar uma sequencia textual inexistente. Nao foi inventado bloqueio por reservas.
- Endpoint GET /ambientes/{id} existe no backend e outro formulario pode usa-lo; ele nao pertence a abertura do modal de AmbientesPage representada aqui.
- A API oficial do Astah 10.1 apresentou falha ao criar mensagens de retorno dentro de alt com varios operandos. Os retornos foram criados antes de fragmentos break/opt de um operando; o alt de lista foi preenchido com as mensagens nos dois operandos corretos. Nao houve edicao do formato interno .asta.
- A verificacao foi documental/estatica e do arquivo Astah; nao foi executada uma nova bateria de testes HTTP do aplicativo.

Defeito separado, nao alterado: o filtro `perfil` em UsuarioService.findUsuarios usa UsuarioPerfil.valueOf sem converter IllegalArgumentException para uma falha de entrada. Um valor fora do enum pode chegar ao handler generico 500, ao contrario de parsePerfil usado na escrita. Evidencia: [UsuarioService.java:94](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/service/UsuarioService.java:94>). Proposta: validar o filtro explicitamente e mapear entrada invalida para uma resposta 4xx consistente, com teste; nao ajustar o diagrama como se essa correcao ja existisse.

## Imagens Por Cenario

Os PNGs abaixo sao recortes dos exports nativos, com o cabecalho dos quatro participantes repetido para leitura. O projeto Astah continua contendo apenas os dois diagramas.

| Cenario | Usuarios | Ambientes |
|---|---|---|
| Listar | [PNG](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/docs/SequenceUsuarios/cenarios/01-listar.png>) | [PNG](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/docs/SequenceAmbientes/cenarios/01-listar.png>) |
| Cadastrar | [PNG](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/docs/SequenceUsuarios/cenarios/02-cadastrar.png>) | [PNG](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/docs/SequenceAmbientes/cenarios/02-cadastrar.png>) |
| Editar | [PNG](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/docs/SequenceUsuarios/cenarios/03-editar.png>) | [PNG](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/docs/SequenceAmbientes/cenarios/03-editar.png>) |
| Inativar | [PNG](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/docs/SequenceUsuarios/cenarios/04-inativar.png>) | [PNG](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/docs/SequenceAmbientes/cenarios/04-inativar.png>) |
| Ativar | [PNG](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/docs/SequenceUsuarios/cenarios/05-ativar.png>) | [PNG](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/docs/SequenceAmbientes/cenarios/05-ativar.png>) |
| Erros comuns | [PNG](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/docs/SequenceUsuarios/cenarios/06-erros.png>) | [PNG](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/docs/SequenceAmbientes/cenarios/06-erros.png>) |

## Validacao

O arquivo foi salvo pela API oficial, reaberto para leitura independente e verificado: exatamente dois diagramas; quatro participantes corretos por diagrama; retornos UML presentes; uma mensagem em cada operando do alt de lista; save fora do opt de senha; sem save nos caminhos de erro anteriores a persistencia; sem HTTP 200/201 dentro de break; sem delete nem GET inventado para abrir a edicao de ambientes. Usuarios possui 155 mensagens (61 retornos), alt=1, opt=9, break=15. Ambientes possui 162 mensagens (64 retornos), alt=1, opt=7, break=14. A falha de integridade contem a tentativa de save, mas nao um retorno normal dele.

As imagens foram conferidas por trechos para manter legibilidade. As barras de ativacao e espacamentos foram ajustados pelo editor nativo; eventos do Gestor e exibicao sao assincronos e respostas de backend sao mensagens de retorno. A copia corrigida tambem foi reaberta na interface do Astah.

Ferramentas oficiais: [Editor de scripts do Astah](https://astah.net/support/script-editor/) e [SequenceDiagramEditor da API 10.1](https://members.change-vision.com/javadoc/astah-api/10_1_0/api/en/doc/javadoc/com/change_vision/jude/api/inf/editor/SequenceDiagramEditor.html). Scripts de revisao/reabertura e verificadores estao em docs/astah-tools para rastreabilidade; nao sao dependencias do aplicativo.
