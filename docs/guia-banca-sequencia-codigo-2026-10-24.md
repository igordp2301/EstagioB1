# Roteiro da banca: do diagrama de sequência ao código

Conferido em 24/10/2026 com o código local e os cinco diagramas de Gerenciar Usuários, Ambientes, Recursos, Regras e Reservas. Os números dos cenários abaixo são os números das mensagens principais dos diagramas. Este roteiro é material de estudo; os diagramas e o sistema não foram alterados nesta tarefa.

Fonte: [pasta de diagramas no Google Drive](https://drive.google.com/drive/u/1/folders/14cWPLjtsfZuBr0p0am2WB4BLhmn7-9Mx).

## 1. O procedimento para qualquer cenário

1. Identifique o caso de uso, o ator, a ação e a condição escolhida. Exemplo: gestor aprovando uma reserva pendente do seu campus. Cada bloco do diagrama é um cenário independente.
2. Leia as notas do diagrama. Neles, **Controle = Controller + Service**. A última linha de vida representa o acesso pelo **Repository**, conforme as próprias notas.
3. Abra a tela e encontre o evento: botão `onClick` ou formulário `onSubmit`. Siga até a função indicada nas tabelas deste roteiro. Diga quais dados ela recebe ou monta.
4. Mostre o `apiRequest` e identifique **método HTTP + caminho + corpo/filtros**. Isso determina qual método do controller será executado. Caminho sozinho não basta: GET e POST usam o mesmo endereço em vários casos.
5. Abra o controller. Mostre `@RequestMapping`, o mapping do método e os parâmetros. `@PathVariable` recebe o ID da URL, `@RequestParam` recebe filtros e `@RequestBody` recebe o JSON. `@Valid` dispara a validação do DTO antes da execução do corpo do método.
6. Entre no service chamado pelo controller. Siga a ordem real das instruções: consulta, validações, alteração de estado e persistência. Nas chamadas auxiliares, explique o motivo de entrar nelas.
7. Mostre o repository usado e a entidade persistida. Explique quais valores são consultados ou gravados. Se o método for herdado do Spring Data, mostre a herança da interface em vez de procurar uma implementação manual inexistente no projeto.
8. Volte pelo retorno: entidade → `XResponse.from(...)` no controller → JSON/HTTP → `await` da tela → mensagem, fechamento do modal, navegação ou recarga.
9. Se a banca escolher um erro, pare no ramo que o provoca. Mostre a exceção, seu tratamento e a mensagem na tela. O caminho de sucesso não continua depois de uma exceção que interrompe a operação.

Fala que organiza a demonstração:

> “Vou acompanhar este cenário do evento da tela até a persistência e depois mostrar o retorno. No meu diagrama, o controle está resumido em uma linha de vida; no código, ele está dividido em controller e service.”

## 2. Como navegar no VS Code

- **Ctrl+P**: abrir pelo nome do arquivo, por exemplo `ReservaController.java`.
- **Ctrl+F**: localizar o método dentro do arquivo.
- **Ctrl+Shift+F**: procurar o nome no projeto inteiro. Se aparecerem vários resultados, use a classe e a assinatura para escolher.
- **F12** ou **Ctrl+clique**: ir à definição, quando a extensão da linguagem estiver ativa.
- **Alt+←**: voltar ao ponto anterior depois de entrar em um método.
- **Ctrl+G**: ir à linha. Os links deste roteiro abrem os arquivos nas linhas verificadas nesta revisão; edições futuras podem deslocá-las.

Se F12 entrar em uma biblioteca ou não resolver uma chamada, abra o service explicitamente e procure a declaração do método. Para `findAll`, `findById`, `save` e `delete` herdados, basta explicar que o Spring Data fornece a implementação.

## 3. Mapa das camadas

| Diagrama | Tela em React | Controle no Java | Persistência |
|---|---|---|---|
| Reservas | [ReservasPage.jsx](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/frontend/src/pages/ReservasPage.jsx:48>) | [ReservaController.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/controller/ReservaController.java:41>) + [ReservaService.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/service/ReservaService.java:47>) | [ReservaRepository.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/repository/ReservaRepository.java>) |
| Regras | [RegrasPage.jsx](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/frontend/src/pages/RegrasPage.jsx:40>) | [RegraController.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/controller/RegraController.java:37>) + [RegraService.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/service/RegraService.java:35>) | [RegraRepository.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/repository/RegraRepository.java>) |
| Recursos | [RecursosPage.jsx](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/frontend/src/pages/RecursosPage.jsx:31>) | [RecursoController.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/controller/RecursoController.java:37>) + [RecursoService.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/service/RecursoService.java:25>) | [RecursoRepository.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/repository/RecursoRepository.java>) |
| Ambientes | [AmbientesPage.jsx](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/frontend/src/pages/AmbientesPage.jsx:46>) | [AmbienteController.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/controller/AmbienteController.java:39>) + [AmbienteService.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/service/AmbienteService.java:34>) | [AmbienteRepository.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/repository/AmbienteRepository.java>) |
| Usuários | [UsuariosPage.jsx](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/frontend/src/pages/UsuariosPage.jsx:19>) + [UsuarioFormPage.jsx](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/frontend/src/pages/UsuarioFormPage.jsx:48>) | [UsuarioController.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/controller/UsuarioController.java:38>) + [UsuarioService.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/service/UsuarioService.java:32>) | [UsuarioRepository.java](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/repository/UsuarioRepository.java>) |

O caminho comum é: **ator → tela → requisição HTTP → controller → service → repository → banco → retorno para a tela**. A segurança e a validação do DTO também podem interromper a requisição antes do service.

## 4. Todos os 26 caminhos principais dos cinco diagramas

A coluna “Service” mostra a sequência relevante dentro da classe, incluindo auxiliares importantes. Leia o método completo para seguir as consultas adicionais de autenticação e as ramificações. Todos os endpoints abaixo incluem o prefixo `/api`.

### Reservas

Arquivos: [tela](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/frontend/src/pages/ReservasPage.jsx:48>); [controller](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/controller/ReservaController.java:41>); [service](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/service/ReservaService.java:47>); [repository](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/repository/ReservaRepository.java>).

| Cenário do diagrama | Função da tela | HTTP | Método do controller | Service: caminho relevante | Persistência e efeitos |
|---|---|---|---|---|---|
| 1 — Listar | loadData → buildQuery | GET /api/reservas | listarReservas | listarReservas | findAll(spec, Sort DESC inicioEm) |
| 2 — Solicitar | submitReserva (cadastro) | POST /api/reservas | solicitarReserva | solicitarReserva → validarDadosReserva | save; histórico; notificarGestores |
| 4 — Editar | submitReserva (edição) | PUT /api/reservas/{id} | editarReserva | editarReserva → findById → validarAcessoReserva → validarReservaEditavel → validarDadosReserva | save; histórico; notificarGestores |
| 5 — Cancelar | cancelarReserva → runReservaAction | PATCH /api/reservas/{id}/cancelar | cancelarReserva | cancelarReserva → findById → validarAcessoReserva → validarReservaCancelavel | save; histórico |
| 6 — Aprovar | aprovarReserva → runReservaAction | PATCH /api/reservas/{id}/aprovar | aprovarReserva | aprovarReserva → findById → validarGestor → validarAcessoAoAmbiente → validarPendente → verificarDisponibilidade → validarReservaPermitida | save; histórico; marcar alerta lido; notificar solicitante |
| 7 — Reprovar | reprovarReserva → runReservaAction | PATCH /api/reservas/{id}/reprovar | reprovarReserva | reprovarReserva → findById → validarGestor → validarAcessoAoAmbiente → validarPendente | save; histórico; marcar alerta lido; notificar solicitante |

- **Cenário 3, abrir edição:** `openEditModal(reserva)` usa a reserva que já está na listagem. Preenche o formulário localmente; não envia GET por ID.
- **Solicitar:** apenas PROFESSOR. `validarDadosReserva` verifica fim posterior ao início, início fora do passado, ambiente ativo, capacidade, conflitos e regras. O estado inicial é PENDENTE.
- **Editar:** o endpoint exige PROFESSOR. No service, verifica a propriedade da reserva, estado PENDENTE/APROVADA e início futuro. Revalida os dados, volta para PENDENTE e limpa aprovador e motivo de rejeição.
- **Cancelar:** o endpoint exige PROFESSOR; verifica acesso, estado e início futuro. Grava CANCELADA e motivo opcional em `motivoRejeicao`. No frontend atual, fechar o prompt ainda envia o cancelamento com motivo vazio: `window.prompt(...) || ""`.
- **Aprovar:** GESTOR/ADMIN; campus autorizado; reserva PENDENTE. Revalida conflitos e regras. Grava aprovador e APROVADA.
- **Reprovar:** GESTOR/ADMIN; campus autorizado; reserva PENDENTE; justificativa obrigatória no DTO. Grava aprovador, REPROVADA e justificativa. Não faz a mesma revalidação de conflitos da aprovação.
- **Listar:** professor vê as suas; gestor é filtrado pelo campus do ambiente; ADMIN não recebe essa restrição. O filtro de data busca intervalos que cruzam o dia escolhido em Brasília.
- A consulta `findReservasConflitantes` considera PENDENTE e APROVADA, compara sobreposição de intervalos e ignora a própria reserva em edição/aprovação. Ela está declarada com `@Query` em [ReservaRepository](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/repository/ReservaRepository.java:20>).
- `validarReservaPermitida` está em [RegraService](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/service/RegraService.java:125>): busca regras ativas no período, impede bloqueio institucional e compara curso para exclusividade.
- O histórico usa `ReservaHistoricoRepository`; as notificações usam `NotificacaoRepository`. Esses efeitos estão resumidos nas notas do diagrama.

### Regras

Arquivos: [tela](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/frontend/src/pages/RegrasPage.jsx:40>); [controller](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/controller/RegraController.java:37>); [service](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/service/RegraService.java:35>); [repository](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/repository/RegraRepository.java>).

| Cenário do diagrama | Função da tela | HTTP | Método do controller | Service: caminho relevante | Persistência e efeitos |
|---|---|---|---|---|---|
| 1 — Listar | loadData → fetchRegras → buildQuery | GET /api/regras | listarRegras | listarRegras; usuário autenticado; permissões e campus | findAll(spec, Sort ASC inicioEm) |
| 3 — Cadastrar | submitRegra (cadastro) | POST /api/regras | criarRegra | criarRegra → validarAdministradorDeRegras → validarDadosRegra | save |
| 5 — Editar | submitRegra (edição) | PUT /api/regras/{id} | atualizarRegra | atualizarRegra → validarAdministradorDeRegras → findById → validarAcessoAoAmbiente → validarDadosRegra | save |
| 6 — Inativar | inativarRegra → runAction | PATCH /api/regras/{id}/inativar | inativarRegra | inativarRegra → findById; validar perfil/acesso; setAtivo(false) | save |
| 7 — Ativar | ativarRegra → runAction | PATCH /api/regras/{id}/ativar | ativarRegra | ativarRegra → findById; validar perfil/acesso; setAtivo(true) | save |

- **Cenário 2, detalhes:** o botão executa `setDetails(regra)`. Usa os dados da listagem; não chama a API.
- **Cenário 4, abrir edição:** `openEditModal(regra)` preenche o formulário a partir da listagem, também sem GET por ID.
- GESTOR administra regras do seu campus; ADMIN pode acessar todos. Essa verificação está no service.
- `validarDadosRegra` exige fim posterior ao início; EXCLUSIVIDADE exige curso; BLOQUEIO_INSTITUCIONAL não aceita curso associado. Resolve o ambiente e verifica acesso.
- Na criação, `ativo` ausente assume true. Na atualização, `ativo` ausente preserva o estado atual.
- Ativar/inativar altera `ativo` e salva. Não apaga fisicamente.
- A aplicação das regras às reservas acontece em `RegraService.validarReservaPermitida`, chamado por `ReservaService`. Cadastrar uma regra e validar uma reserva são fluxos diferentes.

### Recursos

Arquivos: [tela](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/frontend/src/pages/RecursosPage.jsx:31>); [controller](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/controller/RecursoController.java:37>); [service](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/service/RecursoService.java:25>); [repository](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/repository/RecursoRepository.java>).

| Cenário do diagrama | Função da tela | HTTP | Método do controller | Service: caminho relevante | Persistência e efeitos |
|---|---|---|---|---|---|
| 1 — Listar | loadRecursos | GET /api/recursos | listarRecursos | listarRecursos | findAllByOrderByNomeAsc |
| 2 — Cadastrar | submitRecurso (cadastro) | POST /api/recursos | criarRecurso | criarRecurso; findByNomeIgnoreCase; gerar UUID; montar recurso | save |
| 4 — Editar | submitRecurso (edição) | PUT /api/recursos/{id} | atualizarRecurso | atualizarRecurso → findById → existsByNomeIgnoreCaseAndIdNot; aplicar campos | save |
| 5 — Excluir | excluirRecurso | DELETE /api/recursos/{id} | excluirRecurso | excluirRecurso → findById; AmbienteRepository.findAll; verificar vínculos | delete(recurso); resposta 204 sem corpo |

- **Cenário 3, abrir edição:** `openEditModal(recurso)` usa o objeto da listagem. Não chama GET por ID.
- O campo de busca faz filtro local em `filteredRecursos` com `useMemo`. Digitar nele não significa enviar outra consulta ao backend.
- No cadastro, o service procura o nome ignorando maiúsculas/minúsculas e gera o UUID. Na edição, procura duplicidade excluindo o próprio ID.
- A tela também verifica nomes repetidos antes da chamada; o backend mantém sua própria validação.
- `validarAusenciaDeVinculos` do diagrama corresponde ao bloco `recursoEmUso` dentro de `excluirRecurso`. Ele percorre ambientes e seus recursos. Não há método Java com aquele nome.
- Havendo vínculo, lança BusinessException e retorna 422. Sem vínculo, faz exclusão física e o controller retorna 204 sem corpo.

### Ambientes

Arquivos: [tela](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/frontend/src/pages/AmbientesPage.jsx:46>); [controller](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/controller/AmbienteController.java:39>); [service](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/service/AmbienteService.java:34>); [repository](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/repository/AmbienteRepository.java>).

| Cenário do diagrama | Função da tela | HTTP | Método do controller | Service: caminho relevante | Persistência e efeitos |
|---|---|---|---|---|---|
| 1 — Listar | loadAmbientes → fetchAmbientes → buildAmbienteQuery | GET /api/ambientes | visualizarAmbientes | visualizarAmbientes → findAmbientes(filtros) | findAll(spec, Sort ASC nome) |
| 2 — Cadastrar | submitAmbiente (cadastro) | POST /api/ambientes | cadastrarAmbientes | cadastrarAmbientes → enviarDadosAmbientes → createAmbientes → validarAlteracoes → validarUnicidade → RecursoService.findAllByIds | save |
| 4 — Editar | submitAmbiente (edição) | PUT /api/ambientes/{id} | atualizarAmbientes | updateAmbientes → atualizarAmbientes → validarAlteracoes → validarUnicidade → findById; aplicar campos/recursos | save |
| 5 — Inativar | inativarAmbiente → runAction | PATCH /api/ambientes/{id}/inativar | inativarAmbientes | inativarAmbientes → findById → setAtivo(false) | save |
| 6 — Ativar | ativarAmbiente → runAction | PATCH /api/ambientes/{id}/ativar | ativarAmbientes | ativarAmbientes → findById → setAtivo(true) | save |

- **Cenário 3, abrir edição:** na tela principal `AmbientesPage`, `openEditModal(ambiente)` usa os dados da listagem, sem GET por ID.
- O projeto também possui `AmbienteFormPage`, para as rotas `/ambientes/novo` e `/ambientes/:id/editar`. Esse formulário separado faz GET por ID na edição. Para demonstrar o cenário do modal do diagrama, acompanhe `AmbientesPage`.
- No cadastro, `enviarDadosAmbientes` apenas devolve o request. A validação ocorre em `createAmbientes`, por `validarAlteracoes` e `validarUnicidade`, além do DTO.
- `RecursoService.findAllByIds` resolve os IDs dos recursos selecionados; sem IDs, usa conjunto vazio. O relacionamento é salvo com o ambiente.
- Inativar/ativar altera `ativo`. Não há exclusão física nesse fluxo.
- O endpoint `GET /api/ambientes/{id}/disponibilidade` verifica se o ambiente está ativo. A verificação de conflito de horário de uma reserva está em `ReservaService.verificarDisponibilidade`. Mostre a implementação correspondente à pergunta.

### Usuários

Arquivos: [tela](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/frontend/src/pages/UsuariosPage.jsx:19>); [controller](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/controller/UsuarioController.java:38>); [service](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/service/UsuarioService.java:32>); [repository](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/repository/UsuarioRepository.java>).

| Cenário do diagrama | Função da tela | HTTP | Método do controller | Service: caminho relevante | Persistência e efeitos |
|---|---|---|---|---|---|
| 1 — Listar | UsuariosPage.loadData → fetchUsuarios → buildQuery | GET /api/users | visualizarUsuarios | visualizarUsuarios → findUsuarios(filtros) | findAll(spec, Sort ASC nome) |
| 2 — Cadastrar | UsuarioFormPage.handleSubmit (cadastro) | POST /api/users | cadastrarUsuarios | cadastrarUsuarios → enviarDadosUsuarios → createUsuarios → validarAlteracoes; normalizar dados; gerar hash | save |
| 3 — Buscar para edição | UsuarioFormPage: useEffect → load | GET /api/users/{id} | findUsuarios | findById | findById; Optional ou exceção 404 |
| 4 — Editar | UsuarioFormPage.handleSubmit (edição) | PUT /api/users/{id} | atualizarUsuarios | updateUsuarios → atualizarUsuarios → findById → validarAlteracoes; aplicar campos | save |
| 5 — Inativar | inativarUsuario → runAction | PATCH /api/users/{id}/inativar | inativarUsuario | inativarUsuario → findById → setAtivo(false) | save |
| 6 — Ativar | ativarUsuario → runAction | PATCH /api/users/{id}/ativar | ativarUsuario | ativarUsuario → findById → setAtivo(true) | save |

- A tela chama `/users` na API, embora o caminho da interface seja `/usuarios`. Confirme essa diferença antes de procurar o controller.
- Cadastro e edição ficam em [UsuarioFormPage](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/frontend/src/pages/UsuarioFormPage.jsx:48>). Ao abrir a edição, seu `useEffect` faz GET por ID, conforme o cenário 3 do diagrama.
- No cadastro, `enviarDadosUsuarios` apenas devolve o request; `createUsuarios` chama `validarAlteracoes`, normaliza o e-mail e gera hash da senha com `passwordEncoder.encode`.
- `validarAlteracoes` verifica senha no cadastro, campus para gestor, curso para professor e e-mail único. Na edição, senha vazia preserva o hash atual.
- Inativar e ativar alteram `ativo` e salvam. A entidade atualiza também seu estado no callback `onUpdate`.
- O `UsuarioResponse` não inclui senha nem hash. Mostre esse DTO se perguntarem o que volta para a tela.

## 5. Exemplo completo para ensaiar: “mostre a aprovação de reserva”

1. Abra [ReservasPage.jsx](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/frontend/src/pages/ReservasPage.jsx:145>). Mostre o botão Aprovar e `aprovarReserva(reserva)`. A confirmação deve ser aceita para enviar a requisição.
2. Mostre o `apiRequest` com `PATCH /reservas/{id}/aprovar`, dentro de `runReservaAction`.
3. Abra [client.js](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/frontend/src/api/client.js:36>). Ele acrescenta o endereço base da API, inclui o token Bearer e executa `fetch`.
4. Abra [ReservaController.aprovarReserva](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/controller/ReservaController.java:77>). Combine o prefixo `/api/reservas` com `/{id}/aprovar`. Mostre `@PreAuthorize` e a chamada do service.
5. Abra [ReservaService.aprovarReserva](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/service/ReservaService.java:151>). Mostre a identificação do usuário autenticado e a busca da reserva.
6. Siga a sequência real: validar gestor → validar acesso ao campus → validar PENDENTE → verificar disponibilidade → validar regras.
7. Em `verificarDisponibilidade`, mostre `findReservasConflitantes` e sua consulta no repository. A própria reserva é ignorada para não conflitar consigo mesma.
8. Em `RegraService.validarReservaPermitida`, mostre bloqueio e exclusividade por curso.
9. Volte ao service. Mostre `setAprovador`, `setStatus(APROVADA)`, `save`, histórico, encerramento do alerta pendente e notificação do solicitante.
10. Volte ao controller: `ReservaResponse.from(...)` monta a resposta com status 200.
11. Volte à tela: `runReservaAction` exibe “Reserva aprovada.” e recarrega a listagem.

Fala possível:

> “Após a confirmação na tela, envio um PATCH com o ID. O controller restringe o perfil e chama o service. O service busca a reserva, valida o campus, o estado pendente, a disponibilidade e as regras. Em seguida registra o aprovador, altera o status, salva, registra o histórico e envia a notificação. O controller devolve o DTO e a tela apresenta o resultado.”

## 6. Correspondência das mensagens conceituais

| Nome no diagrama | Onde demonstrar no código |
|---|---|
| `validarDados`, em Usuários | DTO `UsuarioRequest` + `UsuarioService.validarAlteracoes` + normalização/parsePerfil conforme a operação |
| `validarDados`, em Ambientes | DTO `AmbienteRequest` + `validarAlteracoes` + `validarUnicidade` + resolução dos recursos |
| `validarDados`, em Recursos | DTO `RecursoRequest` + verificações de nome dentro de criarRecurso/atualizarRecurso |
| `validarDados`, em Regras | DTO `RegraRequest` + `validarDadosRegra` e verificações de acesso |
| `validarDados`, em Reservas | DTO `ReservaRequest` + `validarDadosReserva` e validações de acesso/estado da operação |
| `validarSituacao`, ao cancelar | `validarAcessoReserva` e `validarReservaCancelavel` |
| `validarSituacao`, ao reprovar | `validarGestor`, `validarAcessoAoAmbiente` e `validarPendente` |
| `validarDisponibilidade`, ao aprovar | `verificarDisponibilidade` e `RegraService.validarReservaPermitida`, além das demais condições anteriores |
| `validarAusenciaDeVinculos`, em Recursos | Bloco `recursoEmUso` dentro de `RecursoService.excluirRecurso` |
| `informarErroValidacao` | Exceção/validação de DTO → `GlobalExceptionHandler` → resposta HTTP |
| `exibirMensagemDeErro` | `parseResponse` lança erro → `catch` da tela → `resolveMessage` → `setError` e banner |
| `exibir sucesso; fechar modal; recarregar` | `setFeedback`, `setModal` e função de recarga da tela |
| `redirecionar para listagem`, em Usuários | `navigate("/usuarios")` em `UsuarioFormPage.handleSubmit` |

Não procure obrigatoriamente um método Java com o mesmo nome de cada mensagem conceitual. Explique a correspondência e mostre as instruções concretas.

## 7. Diferenças de ordem para responder com precisão

**A ordem das setas de validação e consulta não é idêntica ao service em todas as edições.**

| Edição | Ordem relevante no service atual |
|---|---|
| Usuário | `findById` → `validarAlteracoes` → aplicar campos → `save` |
| Recurso | `findById` → verificar nome duplicado → aplicar campos → `save` |
| Regra | identificar/autorizar usuário → `findById` → validar acesso ao ambiente atual → `validarDadosRegra` → aplicar campos → `save` |
| Reserva | identificar usuário → `findById` → validar acesso e situação → `validarDadosReserva` → aplicar campos → `save` |
| Ambiente | `validarAlteracoes` → `validarUnicidade` → `findById` → aplicar campos e recursos → `save` |

Há ainda validação do DTO antes da entrada no método do controller, quando `@Valid` está presente. Portanto, distinguir “validar campos da requisição” de “validar a regra de negócio” evita confusão.

Se questionarem a ordem, diga:

> “Aqui existe uma diferença de detalhamento e de ordem entre a seta de validação do desenho e a implementação. No service, primeiro ocorre esta busca e depois estas validações. Vou mostrar a ordem executada pelo código.”

Apontar a diferença é mais preciso do que afirmar que todas as setas correspondem literalmente a métodos e à mesma ordem.

## 8. Quando a banca escolher o caminho de erro

Arquivos: [GlobalExceptionHandler](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/backend/src/main/java/com/userscrud/crud_user/exception/GlobalExceptionHandler.java>); [client.js](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/frontend/src/api/client.js:18>); [resolveMessage](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/frontend/src/pages/UsuariosPage.jsx:202>).

| Situação | Código a mostrar | Resultado esperado deste tratamento |
|---|---|---|
| DTO inválido | `@Valid`, anotações do Request, `handleValidation` | 422 com erros dos campos |
| Violação de regra de negócio | `throw new BusinessException(...)`, `handleBusiness` | 422 |
| Registro inexistente | `findById(...).orElseThrow(...)`, `handleNotFound` | 404 |
| Usuário sem permissão em uma verificação de acesso | `@PreAuthorize` ou `AccessDeniedException` | Acesso negado; o handler de AccessDeniedException mapeia para 403 |
| Requisição protegida sem autenticação | configuração de segurança/entry point | 401 |
| Parâmetro de consulta em formato incompatível | `handleTypeMismatch` | 400 |

Uma validação do navegador ou da própria tela pode impedir que a requisição seja enviada. Exemplos: campo obrigatório, data inválida, capacidade excedida ou nome duplicado de recurso. Nesse caso, explique por que não houve entrada no controller.

Para mostrar um caminho de erro, siga somente o ramo escolhido. Uma exclusão de recurso vinculado termina antes de `delete`; uma reserva com conflito termina antes de `save`.

## 9. Perguntas prováveis e respostas curtas

**“Onde está a implementação de save?”**

> “É um método herdado de JpaRepository. Minha interface declara a entidade e o tipo do ID, e o Spring Data fornece a implementação em execução. No meu código, esta é a chamada que solicita a persistência.”

**“O SQL aparece onde?”**

> “Os métodos comuns usam o mapeamento JPA. Os filtros são montados por Specification. As consultas específicas, como o conflito de reservas, estão declaradas com @Query no repository. Não há SQL escrito manualmente para cada chamada de save.”

A consulta com `@Query` mostrada em ReservaRepository usa JPQL, baseada nas entidades e seus atributos.

**“Quem valida primeiro?”**

> “Depende da validação: a tela pode bloquear o envio; a segurança autentica e autoriza; @Valid verifica o DTO antes do corpo do controller; e o service verifica as regras de negócio na ordem destas instruções.”

**“O cadastro já salva uma reserva aprovada?”**

> “Não. A solicitação recebe PENDENTE. A aprovação é outro endpoint e outro cenário, executado por gestor autorizado ou administrador.”

**“Por que não aparece GET ao abrir esse modal?”**

> “Neste fluxo o objeto já veio na listagem. O modal usa esse objeto. Para salvar uma alteração, é enviada uma nova requisição PUT.”

Em Usuários, mostre a exceção: o formulário faz GET por ID ao abrir edição.

**“Inativar apaga o registro?”**

> “Em usuários, ambientes e regras, inativar muda o campo ativo e salva. A exclusão de recursos é física e só ocorre quando não há vínculo com ambientes.”

**“O gestor pode aprovar qualquer campus?”**

> “A aprovação chama validarAcessoAoAmbiente. O gestor precisa ter campus correspondente ao ambiente; o administrador tem acesso geral. Vou mostrar essa verificação em RegraService.”

**“Notificações também são limitadas ao campus?”**

> “A aprovação e a listagem de reservas verificam o campus. O método atual notificarGestores seleciona todos os gestores ativos; essa seleção de destinatários não aplica filtro de campus.”

Não estenda uma regra de autorização para todas as funcionalidades sem conferir a implementação.

**“Qual é o horário enviado?”**

> “O usuário informa dd/mm/aaaa e horas de 00 a 23 no horário de Brasília. O frontend converte para um instante ISO para a API, que recebe OffsetDateTime. A exibição volta para Brasília.”

Mostre [dateTime.js](<C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/frontend/src/utils/dateTime.js>) e `toApiDateTime` no formulário.

## 10. Ensaio antes da apresentação

1. Escolha um cenário de cada módulo e percorra tela → controller → service → repository → retorno.
2. Repita uma listagem, um cadastro, uma edição, uma inativação e uma exclusão de recurso.
3. Treine especialmente aprovação de reserva, conflito de horários, exclusividade por curso e campus do gestor.
4. Treine os casos que não enviam requisição: abrir modal, detalhes de regra e busca local de recursos.
5. Ao explicar cada método, responda: “o que recebe?”, “o que verifica?”, “o que altera?”, “o que devolve?”.
6. Use registros e credenciais de demonstração conhecidos. Uma navegação pelo código não exige efetivar alterações no banco.
7. Se precisar depurar, inicie o backend em modo Debug e coloque breakpoint no controller e no service do cenário. Use os comandos de avançar/entrar do depurador; entrar em bibliotecas do Spring para métodos herdados costuma ser desnecessário. Uma demonstração de escrita em Debug ainda grava dados se chegar ao fim da operação.

A preparação permite seguir um método consistente; a precisão depende de acompanhar o caminho que o avaliador escolheu e reconhecer as diferenças de nome, ordem e nível de detalhe.

