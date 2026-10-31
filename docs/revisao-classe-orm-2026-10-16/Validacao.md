# Diagrama de classes simplificado — prévia para validação

Preparado em 16/10/2026. Aguardando a validação do usuário antes de qualquer substituição no Drive.

## Critério

Baseado nas entidades JPA de `backend/src/main/java/com/userscrud/crud_user/entity` e nas migrations do projeto. Uma única visão, com sete entidades persistidas, atributos principais e cinco associações de objetos explicitamente mapeadas no ORM.

- `Usuario`, `Reserva`, `Ambiente`, `Recurso` e `Regra`: entidades dos cinco casos de uso.
- `ReservaHistorico` e `Notificacao`: entidades de apoio; seus vínculos permanecem nos atributos UUID, conforme a implementação, sem acrescentar navegação JPA inexistente.
- `Reserva.solicitante`: um usuário; `Reserva.aprovador`: zero ou um usuário.
- `Reserva.ambiente` e `Regra.ambiente`: um ambiente por registro.
- `Ambiente.recursos`: zero ou mais recursos, com associação muitos para muitos. A tabela de junção `ambiente_recurso` não vira uma classe, pois não há entidade Java correspondente.
- Os tipos `UsuarioPerfil`, `ReservaStatus` e `RegraTipo` aparecem nos atributos. Seus literais não foram desdobrados em caixas adicionais.

Foram omitidas as camadas Controller, Service, Repository e DTO, os métodos e detalhes técnicos secundários, incluindo hash de senha e carimbos de auditoria dos cadastros. Isso é uma simplificação da apresentação, sem alterar o código ou o banco de dados.

## Arquivos para validar

- `Diagrama de Classe - Central de Reservas.png`: imagem exportada pelo próprio Astah.
- `Diagrama de Classe - Central de Reservas.asta`: modelo nativo editável.

O modelo foi reaberto pela API do Astah e conferido: sete caixas, cinco associações ORM, atributos existentes no código, nenhuma operação inventada e nenhuma sobreposição de caixas. A imagem exportada foi inspecionada visualmente, incluindo nomes, cardinalidades e referências UUID.

## Próxima etapa, somente após a aprovação

Localizar os documentos do Drive que contêm a imagem ou a descrição do diagrama de classes; substituir a figura pela versão validada e adequar os textos, legendas, fontes, links e referências que precisarem acompanhar a nova visão. Conferir a paginação dos documentos alterados e apresentar a relação das alterações.

Nenhum documento ou arquivo do Drive foi modificado nesta etapa.
