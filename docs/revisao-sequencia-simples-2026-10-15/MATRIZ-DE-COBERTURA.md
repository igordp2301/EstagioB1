# Operações e validações dos diagramas simples

Versão atual de 15/10/2026. Os identificadores U00–R08 da entrega extensa foram retirados dos diagramas. As operações voltaram ao formato anterior e são caminhos independentes.

| Diagrama | Operações do modelo anterior mantidas | Validação resumida |
|---|---|---|
| Usuários | Listar, cadastrar, consultar para editar, atualizar, inativar e ativar. | Dados e e-mail; existência do registro nas buscas já representadas. |
| Ambientes | Listar e filtrar, cadastrar, abrir edição, atualizar, inativar e ativar. | Dados, capacidade, unicidade e recursos selecionados. |
| Recursos | Listar e filtrar, cadastrar, abrir edição, atualizar e excluir. | Dados, nome único e ausência de associação antes de excluir. |
| Regras | Listar e filtrar, consultar detalhes, cadastrar, editar, inativar e ativar. | Dados, vigência e curso conforme o tipo. |
| Reservas | Listar e filtrar, solicitar, abrir edição, editar, cancelar, aprovar e reprovar. | Dados, período, disponibilidade, capacidade, regras e situação. |

Cada desenho apresenta uma única saída simples para validação rejeitada. Não se pretende expandir graficamente todos os fluxos alternativos das especificações nesta versão: o detalhamento permanece nos documentos de caso de uso. Esta escolha segue o pedido de manter os diagramas próximos do modelo anterior, limpos e com poucos desvios.
