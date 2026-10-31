# Prévia com controllers, services e entidades

Preparada em 16/10/2026 a pedido do usuário. Esta é a prévia mais recente para validação.

## Alterações

- Removidas as cinco caixas de enum. Seus tipos continuam nos atributos para preservar a correspondência com o código.
- Acrescentados os controllers reais de Usuário, Reserva, Ambiente, Recurso e Regra.
- Acrescentados os services reais dos mesmos cinco casos de uso.
- Mantidas as sete entidades, seus 60 atributos, nove métodos declarados e nove vínculos de domínio.
- Organizadas as camadas em três níveis: controllers, services e entidades.
- Exibidas as dependências principais Controller → Service e Service → entidade utilizada. As últimas representam uso do tipo de domínio, não acesso direto ao banco: a persistência continua intermediada pelos repositories da aplicação.
- Preservadas no modelo editável as dependências cruzadas AmbienteService → RecursoService, RegraService → AmbienteService e ReservaService → AmbienteService/RegraService. Seus traços foram omitidos da imagem para manter a leitura do fluxo principal.

## Nível de detalhe

Controllers e services mostram as operações públicas principais, com os nomes reais dos parâmetros. Os tipos dos parâmetros, os retornos e os atributos injetados permanecem no modelo editável, mas ficam ocultos na apresentação dessas duas camadas. Métodos auxiliares, aliases repetidos e detalhes internos não foram acrescentados às caixas.

O escopo corresponde aos cinco casos de uso que estão sendo documentados. Autenticação e endpoints de notificações não foram incluídos como módulos adicionais. Histórico e Notificação permanecem como entidades de apoio.

## Verificação

O arquivo foi salvo e reaberto pela API do Astah. Verificados: 17 caixas (cinco controllers, cinco services e sete entidades), nenhuma caixa de enum, atributos existentes no código, operações e parâmetros correspondentes ao código, nove vínculos de domínio e dez dependências principais visíveis. Nenhuma sobreposição entre caixas. A imagem exportada pelo próprio Astah foi conferida visualmente.

Arquivos para validar:

- `Diagrama de Classe - Central de Reservas.png` — 4336 × 2622 pixels.
- `Diagrama de Classe - Central de Reservas.asta` — modelo editável.

Status: aguardando validação. Nenhum arquivo ou documento do Drive foi alterado. Após a aprovação, atualizar imagens e textos correspondentes nos documentos do Drive.
