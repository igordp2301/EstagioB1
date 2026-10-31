# Registro de Padronização Central de Reservas

Revisão realizada em 15/10/2026 por solicitação de Igor Domingues Pereira, com base na mensagem do orientador, no trecho de exemplo e na árvore de pastas enviada.

## Entrega organizada

A [pasta da entrega](https://drive.google.com/drive/folders/1Q9pi81_M7vSvmEZaroy50WISITnZFlN9) fica dentro da pasta original do projeto. Ela contém 10 documentos em DOCX e 13 diagramas em PNG. Os documentos editáveis originais continuam acessíveis nos links anteriores.

A organização segue a árvore do TXT: `1_Documentação`, `2_Diagramação` e `3_RPODs`, com as respectivas subpastas. Os 37 arquivos do ZIP de exemplo estavam vazios; suas extensões duplas eram marcadores. Na entrega, DOCX e PNG são arquivos reais desses tipos, com os nomes do padrão e sem sufixos como “corrigido”, “correto” ou “(1)”.

## O que foi alterado nas cinco especificações

As cinco especificações receberam a versão 2.0. Nas quatro que já possuíam tabela de histórico, foi acrescentada uma linha de revisão. A de Regras mantém seu histórico textual, com o novo registro.

| Especificação | Fluxos básicos | Fluxos alternativos | Subfluxos |
| --- | ---: | ---: | ---: |
| Gerenciar Usuários | 6 | 7 | 1 |
| Gerenciar Ambientes | 6 | 8 | 1 |
| Gerenciar Recursos | 7 | 12 | 3 |
| Gerenciar Reservas | 7 | 13 | 3 |
| Gerenciar Regras | 7 | 10 | 3 |

A descrição inicial apresenta a finalidade e os atores. As operações normais ficam no fluxo básico; as condições de falha ou desistência ficam nos alternativos. As validações compartilhadas ficam nos subfluxos.

A numeração agora usa três níveis, como `2.2.5` para um passo do cadastro e `3.1.1` para um passo do alternativo. Cada alternativo identifica o ponto em que ocorre, explica a resposta do sistema e indica a retomada ou o encerramento.

- **Usuários:** consulta, edição e inativação deixaram de aparecer como alternativas que repetiam operações normais. A reativação ganhou fluxo básico explícito. Dados inválidos, e-mail duplicado, acesso negado, registro ausente e desistência têm alternativas próprias.
- **Ambientes:** listagem, consulta, edição, inativação e reativação passaram a integrar os básicos. A descrição esclarece os perfis permitidos. Validações de capacidade, nome e recursos selecionados foram organizadas nas seções correspondentes.
- **Recursos:** foram preservadas as sete operações, com passos hierárquicos. As referências antigas com “FB” foram substituídas por referências como `2.2.7`. Os alternativos descrevem diretamente a condição de falha e o retorno ao fluxo.
- **Reservas:** aprovação e reprovação passaram aos básicos. Os alternativos tratam acesso, disponibilidade, dados, justificativa e situação da solicitação. Foi mantido o comportamento atual da caixa de motivo do cancelamento. O texto distingue as verificações de cadastro/edição das verificações efetivamente repetidas na aprovação.
- **Regras:** os dez alternativos receberam referência de origem, condição e retomada. Os subfluxos indicam onde são chamados e para onde retornam. Foram removidas referências aos códigos dos diagramas extensos anteriores.

## Formatação e paginação

No corpo das especificações:

- Tópicos: fonte 14, alinhamento à esquerda e espaçamento de 1,5 linha.
- Subtópicos: fonte 12, alinhamento à esquerda e espaçamento de 1,5 linha.
- Texto: fonte 12, justificado, espaçamento de 1,5 linha e 6 pontos após os parágrafos.
- Numeração feita com listas nativas em três níveis.
- Índices existentes atualizados, incluindo títulos, links e números de página.
- Cabeçalhos das quatro especificações que já os possuíam receberam versão, data e nome do arquivo atualizados. No cabeçalho de Reservas foi corrigida a referência antiga a Usuários.
- Legendas mantidas junto às figuras. Os espaços vazios do modelo foram tratados por formatação, preservando o conteúdo.

As capas e os elementos existentes foram preservados. Regras mantém a capa e o rodapé próprios que já possuía.

## Diagramas e demais documentos

As cinco imagens de sequência aprovadas foram preservadas integralmente. A comparação da cópia local com as imagens da revisão aprovada confirmou igualdade dos arquivos. Na pasta da entrega, mudaram somente os nomes e o destino.

Os demais diagramas disponíveis foram copiados para os locais da árvore. Os documentos Pedido do Investidor, Visão, Especificação Suplementar e Glossário foram exportados em DOCX e receberam os nomes do modelo.

O relatório existente foi exportado como **Relatório Final**, conforme sua finalidade indicada no próprio documento. O conteúdo desses outros documentos não passou por uma revisão completa nesta etapa. O relatório ainda possui campos a preencher, como “Data: Definir”.

O plano de estágio, a apresentação, o vídeo, os arquivos de edição dos diagramas e os materiais de trabalho continuam na pasta original.

## Pendências identificadas

Não foram localizados na pasta fornecida:

- Relato de Estágio separado do Relatório Final.
- RPODs com seus números e meses reais. A pasta correspondente está criada e vazia.
- Diagramas de estado de Recursos, Regras e Reservas. Foram encontrados apenas os de Usuários e Ambientes.

O documento completo usado como exemplo pelo orientador não estava nos anexos. Foi possível aplicar as regras explícitas da mensagem e da imagem; a comparação integral da estrutura das seções com esse documento depende do envio do seu link.

## Conferências realizadas

A auditoria confirmou os tipos, os nomes, as quantidades e os tamanhos dos 23 arquivos na pasta do Drive e na cópia local. Os DOCX passaram por verificação de integridade e presença da numeração nativa.

As referências aos passos foram verificadas, sem referências inexistentes. As 143 entradas dos quatro índices existentes foram conferidas contra as páginas dos PDFs.

Foram renderizadas as cinco especificações a partir das exportações do Google Docs para inspeção visual: Usuários, 10 páginas; Ambientes, 11; Recursos, 18; Reservas, 19; Regras, 11. Os PDFs de conferência ficam na pasta local de trabalho.

A renderização local dos DOCX por LibreOffice não estava disponível neste computador. A conferência visual utilizou os PDFs exportados pelo próprio Google Docs; a paginação pode variar ao abrir os arquivos no Word.

