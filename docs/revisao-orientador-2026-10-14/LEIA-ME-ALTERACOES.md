# Revisão das entregas do orientador

> Histórico: os diagramas extensos desta pasta foram substituídos na entrega atual do Drive pela versão simples de 15/10/2026. Consulte `../revisao-sequencia-simples-2026-10-15/LEIA-ME-ALTERACOES.md`. As especificações de caso de uso continuam sendo as versões corrigidas.

Data 14/10/2026

## Entregas

- `Sequence Diagram - validacoes completas.asta`: arquivo editável com os cinco diagramas atualizados.
- `Diagramas de Sequencia - leitura por cenario.pdf`: os 35 cenários, separados para consulta.
- `diagramas/`: cinco imagens completas exportadas pelo Astah.
- `especificacoes/`: cópias das cinco especificações do Drive em Word e PDF, além do texto para pesquisa.
- `MATRIZ-DE-COBERTURA.md`: relação entre cada fluxo das especificações e os cenários dos diagramas.
- `fontes/` e `registro-completo-alteracoes.json`: evidências dos documentos antes da revisão, substituições e ajustes dos índices.

## O que mudou

| Entrega | Alterações |
|---|---|
| Especificação de Regras | Criada a quinta especificação, com descrição, sete fluxos básicos, dez alternativos, três subfluxos, regras de negócio, pré/pós-condições e vínculos com Reservas. |
| Especificação de Usuários | Corrigida a descrição que tratava de reservas; detalhados campos obrigatórios, senha, e-mail institucional e perfil; corrigida exclusão para inativação lógica e descrita reativação. |
| Especificação de Ambientes | Corrigida exclusão para inativação; explicitados capacidade, limites, unicidade e existência dos recursos; corrigida a referência à listagem de usuários. |
| Especificação de Recursos | Alinhada a autorização de Gestor/Administrador ao controller; preservados os fluxos de associação e consulta por recurso, agora cobertos nos diagramas. |
| Especificação de Reservas | Explicitados revalidação em toda edição, retorno a Pendente, ocupação por Pendentes/Aprovadas, regras de acesso e comportamento atual do prompt de cancelamento; separada a conclusão ainda não implementada. |
| Cinco diagramas | Acrescentados fluxos explícitos de validação, respostas de erro, impedimentos, consultas por ID e fluxos que estavam apenas descritos nos documentos; 35 cenários e 70 desvios no total. |

## Resultado dos diagramas

| Diagrama | Cenários | Desvios |
|---|---:|---:|
| Usuários | 6 | 12 |
| Ambientes | 6 | 10 |
| Recursos | 7 | 12 |
| Regras | 7 | 17 |
| Reservas | 9 | 19 |
| Total | 35 | 70 |

As alterações foram feitas nos documentos originais do Drive. A especificação nova foi adicionada em Documentos docs. As imagens atualizadas, o Astah editável, o PDF por cenário e a matriz ficam em Sequencia. As versões anteriores do projeto local permanecem disponíveis; a nova entrega está concentrada nesta pasta. O código funcional não foi alterado.

Os quatro documentos existentes passaram à versão 1.1, com data e histórico de revisão. As 128 entradas dos índices foram conferidas contra a paginação final; os números desatualizados foram corrigidos preservando os links dos títulos.

## Pontos identificados na implementação

O prompt de motivo do cancelamento de reserva ainda envia a operação quando fechado; isso foi documentado como está no código. CONCLUIDA não possui operação implementada. Esses pontos foram esclarecidos sem atribuir ao sistema comportamentos que ele ainda não executa.

## Como conferir

Abra o PDF por cenário e use os identificadores U, A, C, G e R para localizar os fluxos na matriz. Abra o arquivo `.asta` para editar as mensagens, os participantes e os fragmentos. As cópias Word/PDF das especificações estão em `especificacoes/`.

## Complemento após os comentários do orientador

A especificação de Recursos foi atualizada para a versão 1.2. A revisão anterior ainda não atendia à lista hierárquica nem às referências de origem dos alternativos. Agora os sete fluxos básicos têm 73 passos numerados, os 12 alternativos indicam origem e retomada ou encerramento, e os três subfluxos indicam invocação e retorno. Também foram corrigidos espaçamentos, quebras e 27 números do índice. As cópias de Recursos em `especificacoes/` foram sincronizadas com a versão 1.2. O registro detalhado está em `../revisao-comentarios-orientador/LEIA-ME-COMENTARIOS.md`.
