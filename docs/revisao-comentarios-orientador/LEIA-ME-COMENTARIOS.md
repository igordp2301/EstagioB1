# Revisão dos comentários do orientador

Data: 14/10/2026. Documento alterado: Especificação Caso de Uso Recursos — Central de Reservas, versão 1.2.

A revisão anterior já tinha corrigido conteúdo e validações, mas ainda não atendia aos comentários sobre numeração hierárquica, indicação do ponto de desvio e formatação. Esses três pontos foram ajustados no documento original do Drive nesta revisão.

## Situação encontrada e correção aplicada

| Documento e comentário | Situação antes desta revisão | Resultado |
|---|---|---|
| Recursos — “Todos esses caras seriam pontos da sua lista numerada, e os passos seriam como 1.1 para conseguir referenciar no fluxo alternativo.” | Pendente: títulos 2.1–2.7 eram texto e os passos reiniciavam em 1. | Sete fluxos em lista automática, numerados de 1 a 7, com 73 passos hierárquicos. Os campos dos formulários aparecem no terceiro nível, por exemplo 2.5.1 e 2.5.2. |
| Recursos — “Referenciar em qual parte do fluxo básico cada um dos fluxos alternativos acontece.” | Pendente: descrições genéricas sem indicação do passo. | Todos os 12 alternativos têm origem e retomada ou encerramento. Os passos básicos também apontam para os alternativos aplicáveis. Os três subfluxos têm pontos de invocação e retorno. |
| Recursos — “Quebra de formatação” | Pendente: espaçamentos e encadeamento de parágrafos produziam divisões inadequadas. | Espaçamento regularizado; títulos ligados ao texto seguinte; campos mantidos junto ao passo que os apresenta; legenda, diagrama e fonte mantidos juntos; paginação do índice revisada. |
| Usuários — comentário antigo sobre falta de outros fluxos básicos | Já atendido e marcado como resolvido no Drive. | O documento já contempla listagem, visualização, edição e inativação, além do cadastro. Não foi alterado novamente por esse comentário. |
| Ambientes, Reservas e Regras | Nenhum comentário retornado pela consulta nesta revisão. | Mantidas as correções da revisão anterior. |

## Como ler a nova numeração

Dentro da seção 2, cada item de primeiro nível é uma operação. A referência FBx.y significa “passo y do fluxo básico x”. Exemplo: FB2.7 é a validação do cadastro e encaminha aos alternativos 3.3, 3.4 ou 3.5 quando o nome está ausente ou os limites são excedidos. Os identificadores dos alternativos continuam sendo 3.1–3.12 e os dos subfluxos, 4.1–4.3.

| Alternativo | Ponto de origem |
|---|---|
| 3.1 Não autenticado | FB1.3, repetido nas operações 1–6; FB7.1 |
| 3.2 Perfil não autorizado | FB1.3 nas operações de gerenciamento 1–6 |
| 3.3 Nome ausente | FB2.7 ou FB4.9 |
| 3.4 Nome acima do limite | FB2.7 ou FB4.9 |
| 3.5 Descrição acima do limite | FB2.7 ou FB4.9 |
| 3.6 Nome duplicado | FB2.10 ou FB4.12 |
| 3.7 Recurso não encontrado | FB3.5, FB4.9 ou FB5.7 |
| 3.8 Exclusão de recurso associado | FB5.8 |
| 3.9 Identificador inválido | FB3.4, FB4.9, FB5.7, FB6.6 ou FB7.3 |
| 3.10 Recurso inexistente na associação | FB6.7 |
| 3.11 Filtro sem resultados | FB1.8 |
| 3.12 Erro interno | FB1.4, FB2.12, FB3.5, FB4.13, FB5.9, FB6.8, FB6.10 ou FB7.4 |

A etapa de edição também foi esclarecida: a abertura do formulário recupera os dados da listagem; a existência do recurso é verificada quando a alteração é enviada. O título do alternativo 3.2 passou a “Usuário sem Perfil Autorizado”, coerente com os perfis Gestor e Administrador.

## Arquivos e conferência

- `Especificacao Caso de Uso Recursos - v1.2.docx`: cópia Word da versão atual do Drive.
- `Especificacao Caso de Uso Recursos - v1.2.pdf`: cópia PDF com 20 páginas.
- `fontes/`: leitura dos cinco documentos antes dos ajustes, para comparação.
- `recursos-final.json`: estrutura nativa após as alterações.
- `qa-v1.2-final/`: renderização das páginas e verificação do índice.

As 39 entradas do índice foram confrontadas com o PDF; 27 números foram atualizados. As referências FB foram verificadas contra a lista nativa, sem referência a passo inexistente. A capa, a tabela de histórico, os cabeçalhos, os rodapés e a imagem existente foram preservados; a versão e o histórico foram atualizados para 1.2.

Os comentários do orientador foram mantidos para sua conferência no Drive. Não foram publicadas respostas em seu nome. A matriz de cobertura foi atualizada com a correspondência entre a numeração antiga e a nova; os cenários dos diagramas mantêm o mesmo comportamento já revisado.

Documento original: https://docs.google.com/document/d/10gwzwQMZ5P3AHIOoaFRgDhftm-oq6Z-43yX7ECkaoV4
