# Especificação de Caso de Uso Regras

UniFil - Central de Reservas
Núcleo de Prática de Informática - NPI
Caso de uso Suc_Gerenciar_Regras
Autor Igor Domingues Pereira
Versão 1.0 de 14/10/2026

## Histórico da revisão

14/10/2026 | 1.0 | Criação da quinta especificação e vinculação aos diagramas de sequência | Igor Domingues Pereira

## 1 BREVE DESCRIÇÃO

Este caso de uso descreve a manutenção das regras de utilização dos ambientes da UniFil - Central de Reservas. O Gestor ou o Administrador pode listar, visualizar, cadastrar, editar, inativar e reativar regras de exclusividade por curso e de bloqueio institucional.

As regras ativas são consideradas na solicitação, na edição e na aprovação de reservas quando sua vigência se sobrepõe ao período solicitado. O bloqueio institucional impede a reserva. A exclusividade permite a reserva somente quando o curso do solicitante corresponde ao curso definido na regra.

O Gestor administra regras dos ambientes de seu território/campus. O Administrador pode administrar regras de todos os ambientes. O Professor participa como solicitante de reservas e não administra regras.

## 2 FLUXO BÁSICO DE EVENTOS

### 2.1 Listagem de regras

1. O Gestor ou Administrador acessa o gerenciamento de regras.
2. O sistema verifica a autenticação, o perfil e, para o Gestor, o vínculo com território/campus.
3. O ator pode filtrar por situação ativa/inativa, ambiente e tipo de regra.
4. O sistema consulta as regras; para o Gestor, restringe o resultado ao campus vinculado ao seu cadastro.
5. A API ordena as regras pelo início da vigência. O sistema apresenta ambiente, tipo, curso quando aplicável, vigência, descrição e situação.
6. O ator seleciona uma operação. Se não houver resultados, segue o alternativo 3.1.

A tela utiliza regras ativas como filtro inicial. Ao selecionar todas as situações, consulta ativas e inativas e combina os resultados. A API admite consulta sem filtro de situação.

### 2.2 Cadastro de regra

1. O ator seleciona a opção de cadastrar regra e o sistema apresenta o formulário.
2. O ator informa tipo, ambiente, início e fim da vigência, curso quando aplicável e descrição opcional. A situação ativa pode ser informada.
3. O ator confirma o cadastro.
4. O sistema executa a validação dos dados descrita no subfluxo 4.1 e a validação de acesso descrita em 4.2.
5. O sistema resolve o ambiente e normaliza os campos de texto. Uma exclusividade mantém o curso sem espaços nas extremidades; um bloqueio institucional mantém curso nulo. Descrição vazia é tratada como não informada.
6. O sistema cria a regra com identificador único. Se a situação não for informada, assume ativa.
7. O sistema persiste a regra e responde com sucesso de criação.
8. A interface informa o sucesso, fecha o formulário e atualiza a listagem.

### 2.3 Visualização de regra

1. O ator seleciona uma regra da listagem autorizada.
2. O sistema apresenta os detalhes já carregados, sem exigir nova consulta para abrir a visualização na interface atual.
3. O ator pode retornar à listagem ou selecionar uma operação disponível.

A API também oferece consulta direta por identificador. Nesse acesso, o sistema localiza a regra, verifica o perfil e o acesso ao ambiente e somente então retorna os dados. Uma regra inexistente segue 3.7; acesso negado segue 3.3.

### 2.4 Edição de regra

1. O ator seleciona uma regra e abre a edição com os dados da listagem.
2. O ator altera os campos e confirma o envio.
3. O sistema localiza a regra pelo identificador e valida o acesso ao ambiente atualmente associado.
4. O sistema executa os subfluxos 4.1 e 4.2 para os novos dados e para o ambiente selecionado, mesmo que o ambiente tenha sido alterado.
5. O sistema aplica os dados. Situação não informada na atualização preserva o valor anterior.
6. O sistema salva a regra, informa o sucesso e atualiza a listagem.

### 2.5 Inativação de regra

1. O ator solicita a inativação de uma regra.
2. O sistema solicita confirmação. Se o ator desistir, executa 3.8.
3. O sistema localiza a regra e valida o perfil e o acesso ao ambiente.
4. O sistema define a situação como inativa e salva a regra.
5. O sistema informa o sucesso e atualiza a listagem. A regra permanece armazenada e deixa de participar das próximas verificações de reservas.

### 2.6 Reativação de regra

1. O ator solicita a ativação de uma regra inativa.
2. O sistema localiza a regra e valida o perfil e o acesso ao ambiente.
3. O sistema define a situação como ativa e salva a regra.
4. O sistema informa o sucesso e atualiza a listagem. A regra volta a participar das verificações quando a vigência se sobrepuser ao período consultado.

A interface atual não solicita confirmação adicional para ativar. Ativar não altera a vigência cadastrada.

### 2.7 Aplicação de regras na reserva

1. O caso de uso de Reservas solicita a validação das regras ao criar, editar ou aprovar uma reserva.
2. O sistema recebe ambiente, solicitante, início e fim do período solicitado.
3. O sistema executa o subfluxo 4.3.
4. Se a reserva for permitida, devolve o controle ao fluxo de Reservas, que continua suas demais validações e a persistência.
5. Se uma regra impedir a reserva, informa o motivo e interrompe a solicitação, edição ou aprovação sem confirmar sucesso.

## 3 FLUXOS ALTERNATIVOS

### 3.1 Nenhuma regra encontrada

O sistema retorna uma listagem vazia com sucesso. A interface informa que nenhum resultado corresponde aos filtros. O ator pode alterar os filtros ou iniciar um cadastro. Não ocorre alteração de dados.

### 3.2 Usuário não autenticado

Em qualquer requisição protegida, um token ausente, inválido ou expirado impede o acesso. O sistema responde 401. A interface informa a necessidade de autenticação e não confirma a operação solicitada.

### 3.3 Perfil ou campus não autorizado

O usuário não possui perfil ADMIN/GESTOR, o Gestor não possui campus ou tenta acessar ambiente de outro campus. O sistema responde 403 e interrompe a operação. O controle de campus aplica-se à consulta direta, ao cadastro, à edição e às mudanças de situação; a listagem já é filtrada pelo campus do Gestor.

### 3.4 Dados obrigatórios ausentes ou limite excedido

Tipo, ambiente, início e fim da vigência são obrigatórios. Curso admite até 120 caracteres e descrição até 500. Se a validação falhar, o sistema responde 422, apresenta os campos inválidos e mantém o formulário para correção, sem persistir os dados.

### 3.5 Tipo ou vigência inválidos

Tipo diferente de EXCLUSIVIDADE ou BLOQUEIO_INSTITUCIONAL é rejeitado com 422, inclusive quando usado no filtro. O fim da vigência deve ser estritamente posterior ao início; caso contrário, o sistema responde 422. Não existe exigência implementada de início futuro para regras.

### 3.6 Curso incompatível com o tipo

Uma regra de EXCLUSIVIDADE sem curso preenchido é rejeitada. Uma regra de BLOQUEIO_INSTITUCIONAL com curso preenchido também é rejeitada. O sistema responde 422 e solicita a correção, sem salvar a regra.

### 3.7 Regra ambiente ou usuário autenticado não encontrado

O sistema não encontra a regra solicitada, o ambiente informado ou o cadastro correspondente ao usuário autenticado. Responde 404 e interrompe o fluxo. Uma seleção de ambiente desatualizada deve ser corrigida antes de novo envio.

### 3.8 Desistência da operação

Fechar o cadastro ou a edição sem salvar descarta as alterações locais. Recusar a confirmação de inativação retorna à listagem. Nenhuma requisição de alteração é enviada e a regra permanece inalterada.

### 3.9 Parâmetro inválido ou falha de processamento

Um parâmetro de rota ou consulta em formato inválido, como UUID ou Boolean, produz resposta 400. Uma violação de integridade na persistência é tratada como 422. Outras falhas inesperadas produzem 500. A interface apresenta o erro sem confirmar sucesso. Em falha de rede, pode não existir resposta HTTP; o resultado deve ser consultado novamente antes de assumir se a gravação foi concluída.

### 3.10 Reserva impedida por regra

Durante o subfluxo 4.3, um bloqueio institucional ativo impede a reserva. Uma exclusividade ativa também impede a reserva se o solicitante não possuir curso ou possuir curso diferente do autorizado. O sistema retorna erro de negócio 422 ao fluxo de Reservas, informa o motivo e não conclui a operação de reserva.

## 4 SUBFLUXOS

### 4.1 Validação dos dados da regra

1. Validar os campos obrigatórios e os limites de curso e descrição.
2. Interpretar o tipo, removendo espaços nas extremidades e desconsiderando maiúsculas/minúsculas. Aceitar somente EXCLUSIVIDADE ou BLOQUEIO_INSTITUCIONAL.
3. Verificar se o fim da vigência é posterior ao início.
4. Exigir curso preenchido para EXCLUSIVIDADE e curso não preenchido para BLOQUEIO_INSTITUCIONAL.
5. Localizar o ambiente e executar 4.2.
6. Permitir a continuidade somente quando todas as validações forem atendidas.

### 4.2 Validação de perfil e acesso ao ambiente

1. Identificar o usuário pelo contexto de autenticação e localizar seu cadastro.
2. Exigir perfil ADMIN ou GESTOR. Para GESTOR, exigir território/campus preenchido.
3. Permitir ao ADMIN acesso a todos os ambientes.
4. Para GESTOR, comparar o campus do usuário com o do ambiente, removendo espaços nas extremidades e desconsiderando maiúsculas/minúsculas.
5. Negar a operação se o ambiente não possuir campus compatível. Na edição, validar o ambiente atual e o novo ambiente selecionado.

### 4.3 Validação de regras para reserva

1. Consultar as regras ativas do ambiente cuja vigência se sobreponha ao período da reserva.
2. Desconsiderar regras inativas ou sem sobreposição.
3. Para cada bloqueio institucional, interromper com erro que identifica o bloqueio.
4. Para cada exclusividade, exigir curso do solicitante e correspondência com o curso da regra, desconsiderando maiúsculas/minúsculas e espaços nas extremidades do curso do solicitante.
5. Permitir a continuidade somente se nenhuma regra impedir a reserva. Múltiplas regras aplicáveis são todas verificadas.

## 5 REGRAS DE NEGÓCIO

- RN01 A administração de regras exige autenticação e perfil ADMIN ou GESTOR.
- RN02 O Gestor administra apenas ambientes do seu território/campus; o ADMIN não possui essa restrição.
- RN03 Somente EXCLUSIVIDADE e BLOQUEIO_INSTITUCIONAL são tipos aceitos.
- RN04 A vigência termina após seu início. O cadastro não exige que o início esteja no futuro.
- RN05 Exclusividade exige curso; bloqueio institucional não admite curso associado.
- RN06 Curso possui até 120 caracteres; descrição opcional possui até 500.
- RN07 Situação não informada assume ativa no cadastro e preserva a situação anterior na edição.
- RN08 Inativar preserva a regra; não há exclusão física neste caso de uso.
- RN09 Apenas regras ativas com sobreposição participam da validação de reservas.
- RN10 Bloqueio impede a reserva; exclusividade exige curso compatível com o do solicitante.
- RN11 A implementação não impõe unicidade de regras nem impede vigências sobrepostas no cadastro.
- RN12 A implementação do cadastro de regras verifica a existência e o acesso ao ambiente, sem exigir que o ambiente esteja ativo. A tela oferece ambientes ativos; o fluxo de Reservas verifica a situação ativa do ambiente.

## 6 CONDIÇÕES PRÉVIAS

O sistema, os serviços e o banco de dados devem estar disponíveis. O ator deve estar autenticado com perfil ADMIN/GESTOR e, se Gestor, possuir campus vinculado. O ambiente deve existir e ser acessível ao ator. Para visualizar por identificador, editar, inativar ou ativar, a regra deve existir.

## 7 CONDIÇÕES POSTERIORES

### 7.1 Cadastro e edição

A regra válida permanece persistida com seu ambiente, tipo, vigência, curso quando aplicável, descrição e situação. A listagem é atualizada. A alteração passa a ser considerada nas próximas validações de reservas; não ocorre reprocessamento automático de reservas já registradas.

### 7.2 Inativação e reativação

A regra mantém seu identificador e seus dados. Inativada, é ignorada nas próximas verificações; reativada, volta a ser avaliada quando houver sobreposição de vigência.

### 7.3 Falha ou desistência

Uma validação rejeitada não persiste a alteração. Uma exceção transacional impede a confirmação de uma gravação incompleta. Uma desistência antes do envio mantém a regra inalterada. Se a resposta se perder após o envio, consultar o estado antes de assumir o resultado.

## 8 PONTOS DE EXTENSÃO

Gerenciar Ambientes fornece os ambientes associados às regras. Gerenciar Usuários fornece perfil, território/campus e curso. Gerenciar Reservas chama a validação de regras durante solicitação, edição e aprovação. A autenticação fornece a identidade do ator.

## 9 REQUISITOS ESPECIAIS

As mensagens de erro devem identificar a condição que impede o fluxo e permitir a correção dos dados. Datas são recebidas com informação de fuso por OffsetDateTime. O acesso deve respeitar perfil e campus. A interface deve atualizar a listagem após uma operação confirmada e apresentar falhas sem indicar sucesso indevido. Não há envio de e-mail neste caso de uso.

## 10 INFORMAÇÕES ADICIONAIS

O diagrama Gerenciar Regras utiliza G00 para acesso e falhas comuns, G01 para listagem, G02 para cadastro, G03 para visualização/edição, G04 para inativação/ativação, G05 para validações e G06 para aplicação na reserva. O alternativo 3.10 é detalhado em G06; o alternativo 3.7 inclui a resolução do usuário autenticado nas operações de regras. As validações de reservas são complementadas por R02, R03, R05 e R07.

Referências de implementação: RegraController, RegraService, RegraRepository, RegraRequest, RegraResponse, ReservaService e RegrasPage.jsx. A matriz de cobertura da revisão identifica os fluxos correspondentes nos cinco diagramas.
