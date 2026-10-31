# Segunda prévia — simplificação leve

Solicitação: recuperar mais detalhes do diagrama anterior, simplificando apenas um pouco. Esta prévia substitui, para validação, a primeira versão com sete caixas e atributos selecionados.

## Conteúdo recuperado

- Sete entidades do ORM: Usuario, Reserva, Ambiente, Recurso, Regra, ReservaHistorico e Notificacao.
- Todos os 60 atributos explicitamente declarados nas entidades, com os tipos originais, incluindo campos de auditoria, estado, senhaHash e referências de objetos.
- Os nove métodos explicitamente declarados, incluindo os callbacks onCreate e onUpdate. Nenhum método de negócio foi inventado.
- Cinco enums completos: UsuarioPerfil, UsuarioEstado, ReservaStatus, AmbienteEstado e RegraTipo.
- Cinco associações JPA e quatro vínculos por UUID/FK de Histórico e Notificação. Os vínculos por ID estão identificados como `referencia UUID`, sem indicar navegação JPA inexistente.
- Cardinalidades preservadas, incluindo aprovador opcional e recursos associados a vários ambientes.

## Simplificação aplicada

O conteúdo detalhado do domínio foi recuperado. A simplificação se concentra na distribuição das caixas e no traçado das ligações, com uma legenda curta. A disposição de Notificação acima de Usuário/Reserva permite apresentar seus vínculos sem uma linha dando a volta em todo o desenho. Getters, setters e builders gerados pelo Lombok continuam omitidos. A visão permanece baseada no ORM.

## Validação realizada

O arquivo foi salvo e reaberto pela API do Astah. Foram conferidos atributos, tipos, métodos, literais dos enums, nove vínculos e 12 caixas sem sobreposição. A imagem PNG foi exportada pelo próprio Astah e inspecionada visualmente.

Arquivos finais desta prévia:

- `Diagrama de Classe - Central de Reservas.asta`
- `Diagrama de Classe - Central de Reservas.png`

Status: aguardando aprovação do usuário. Nenhum arquivo ou documento do Drive foi substituído. A atualização das imagens e das descrições dos documentos do Drive ocorrerá somente após a aprovação desta versão.
