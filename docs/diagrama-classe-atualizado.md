# Central de Reservas - Diagrama de Classes

Atualizado em 08/10/2026 a partir dos 64 tipos Java de
`backend/src/main/java/com/userscrud/crud_user` e das migrations V1 a V10.
Referencia anterior preservada: `Diagrama de Classe - Central de Reservas.pdf`.

## Arquivo Editavel

`Diagrama de Classe - Central de Reservas - completo.asta`

A visao principal e **01 - Dominio completo**. O projeto inclui 11 visoes:

1. Dominio completo: sete entidades, cinco enums e nove associacoes.
2. Servicos de negocio.
3. Repositorios.
4. Controladores REST.
5. DTOs de entrada.
6. DTOs de saida.
7. Seguranca e autenticacao.
8. Excecoes e respostas de erro.
9. Configuracao.
10. Arquitetura: fluxo principal por modulo.
11. Inicializacao.

## Correcoes Principais

- `UsuarioPerfil` substitui a antiga classe `Perfil`: ADMIN, GESTOR e PROFESSOR.
- `Usuario` possui territorioCampus, curso, estado e perfil tipado.
- `Ambiente.recursos` e `Set<Recurso>`, com associacao muitos-para-muitos.
- `AmbienteRecurso` e tabela de juncao, nao uma classe Java de dominio.
- As datas usam `OffsetDateTime`, conforme o backend.
- `Reserva` relaciona solicitante, aprovador opcional e ambiente; usa `ReservaStatus`.
- `Regra` possui curso, ambiente e `RegraTipo`; nao inclui recorrencia inexistente.
- `Notificacao` possui reservaId e tentativas; nao possui agendadaPara nem metodos de envio/agendamento inexistentes.
- `ReservaHistorico` possui descricao, nao detalhes.
- Operacoes de negocio aparecem nos services, nao sao inventadas nas entidades.
- Referencias UUID de historico/notificacao sao identificadas como tais, sem inventar navegacao JPA.

## Criterios

Multiplicidades consideram JPA, migrations atuais e validacoes do service.
Reserva exige um solicitante e um ambiente; aprovador e opcional.
Historico/notificacao mantem referencias UUID opcionais no schema (0..1).
Nao foi introduzida composicao: o codigo nao define propriedade exclusiva do ciclo de vida dessas entidades.

Todos os atributos e metodos explicitamente declarados estao no modelo.
Metodos privados ficam ocultos nas caixas, mas preservados no `.asta`.
Dependencias entre modulos permanecem no modelo e nos atributos das vistas
detalhadas; a vista de arquitetura exibe somente o fluxo principal por modulo.
Getters, setters, builders Lombok e acessores implicitos de records nao sao repetidos.
As constantes dos enums sao exibidas como membros publicos static final, compativeis
com a apresentacao do Astah 10.1 instalado. Heranca e interfaces de bibliotecas
externas constam da definicao de cada tipo; nao sao classes de dominio novas.

O gerador `astah-tools/BuildClassDiagram.java` usa o parser do JDK e a API oficial do
Astah. A verificacao reabre o arquivo nativo, compara atributos/metodos/constantes
com as declaracoes de origem e verifica sobreposicoes de caixas.

As imagens exportadas pelo Astah ficam em `diagramas-classe`.
