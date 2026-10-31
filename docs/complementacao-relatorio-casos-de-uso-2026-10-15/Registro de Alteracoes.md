# Complementação dos casos de uso — 15/10/2026

Documento atualizado: https://docs.google.com/document/d/1iffXgeHyagV_oUCnrB7uj6RGYhIulGl2pCLIEg8RuI0

## Conteúdo acrescentado

- Seção 3.5.5 Gerenciar Regras: objetivo, perfis e campus, listagem e filtros, consulta, cadastro, edição, validações, inativação e reativação, integração com as reservas e situações alternativas.
- Regras de exclusividade por curso e bloqueio institucional, vigência, campos obrigatórios e preservação do histórico do registro, conforme implementação e especificação existentes.
- Figuras 18 a 20: listagem real de Regras, formulário real de edição e diagrama de sequência simples previamente aprovado.
- Usuários: inativação e reativação, senha na criação e edição, unicidade do e-mail e campos associados aos perfis.
- Ambientes: preservação dos registros, validação dos recursos, capacidade, duplicidade e acesso por campus.
- Recursos: exclusão com confirmação, impedimento de excluir recursos vinculados e limites/obrigatoriedade dos campos.
- Reservas: filtros, acesso por perfil/campus, validação de regras na criação, edição e aprovação, justificativa da reprovação e situações que bloqueiam disponibilidade.

## Consistência e apresentação

- Removidas as menções de Gerenciar Regras como funcionalidade futura na introdução, descrição, modelagem e conclusão.
- Preenchidas as figuras pendentes de sequência de Recursos e Reservas; utilizadas as versões simples aprovadas dos cinco diagramas, sem ampliar seus fluxos.
- Apêndice com as cinco especificações e os cinco diagramas de sequência; links de Usuários e Ambientes atualizados para as versões aprovadas.
- Lista com 20 figuras, sumário nativo atualizado, títulos e parágrafos no padrão estabelecido, legendas e fontes junto às imagens.
- Conferência visual das 50 páginas do PDF final, sem imagens cortadas, marcadores de pendência ou páginas vazias.
- O relatório original foi preservado; a edição foi realizada na cópia corrigida já existente, na mesma pasta do Drive.

## Arquivos desta revisão

- `Relatorio de Estagio - Casos de Uso.pdf`: exportação final verificada.
- `concluido.json`: leitura final do Google Docs; é o registro final desta revisão.
- `auditoria-final.json`: verificação dos cinco casos, 20 figuras, links e estrutura.
- `antes.json`: estado anterior à complementação.
- `final.json`: leitura intermediária anterior aos ajustes finais de sumário e paginação.
- `plano-texto.json`: alterações de conteúdo.
- `imagens/`: capturas reais de Regras usadas no relatório.
- `qa-final/`: renderizações para conferência visual; páginas 1 a 50 correspondem ao PDF final. Arquivos de páginas acima de 50 são renderizações intermediárias e não integram o PDF final.

As capturas foram feitas consultando o sistema local. Nenhum registro de negócio foi alterado; o formulário foi fechado sem salvar. Os serviços temporários de frontend e backend foram encerrados após as capturas.
