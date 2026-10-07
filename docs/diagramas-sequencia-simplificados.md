# Diagramas de sequencia simplificados

Esta e a versao que atende ao pedido mais recente: complexidade proxima do exemplo enviado, com os mesmos quatro participantes e sem fragmentos opt, alt ou break.

Arquivo editavel: [Sequence Diagram - simplificado.asta](Sequence%20Diagram%20-%20simplificado.asta).

- [Usuarios](diagramas-simplificados/SequenceUsuarios/Gerenciar%20Usu%C3%A1rios.png)
- [Ambientes](diagramas-simplificados/SequenceAmbientes/Gerenciar%20Ambientes.png)

Foram mantidos os caminhos principais de listagem, cadastro, edicao, inativacao e ativacao. Parametros, tipos de retorno, respostas 200/201 e a consulta por ID na atualizacao foram corrigidos. A edicao de ambientes usa o objeto da listagem, sem consultar o backend para abrir o modal.

Validacoes, recursos, senha opcional na edicao e confirmacao da inativacao foram resumidos em notas. Ha apenas uma nota geral de erros por diagrama (422 e 404); nao ha repeticao de requisicoes para cada possibilidade de falha. As setas representam os caminhos de sucesso, nao uma sequencia obrigatoria de operacoes CRUD.

O projeto original e a versao detalhada anterior foram preservados. Nenhum codigo funcional foi alterado nesta simplificacao.
