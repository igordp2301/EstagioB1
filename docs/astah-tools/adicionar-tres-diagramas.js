// Run through Astah's built-in ECMAScript Script Editor.
(function () {
    var SD = Java.type('com.change_vision.jude.api.inf.model.ISequenceDiagram');
    var Point = Java.type('java.awt.geom.Point2D$Double');
    var root = 'C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/docs/';
    var output = root + 'Sequence Diagram - cinco casos.asta';
    var images = root + 'diagramas-cinco-casos/';
    new (Java.type('java.io.File'))(images).mkdirs();
    astah.close(); astah.open(root + 'Sequence Diagram - simplificado.asta');
    var tm = astah.getTransactionManager();
    var basic = astah.getModelEditorFactory().getBasicModelEditor();
    var ed = astah.getDiagramEditorFactory().getSequenceDiagramEditor();
    var vm = astah.getViewManager().getDiagramViewManager();
    var created = [], originalIds = {};
    var original = astah.findElements(SD.class);
    if (original.length !== 2) throw new Error('Esperados os dois diagramas aprovados.');
    for (var i = 0; i < original.length; i++) originalIds[String(original[i].getId())] = true;

    function diagram(plural, actorName, entity) {
        var pack = basic.createPackage(astah.getProject(), 'Sequence' + plural);
        var d = ed.createSequenceDiagram(pack, 'Gerenciar ' + plural);
        ed.setDiagram(d); vm.open(d);
        var names = [actorName, 'Tela' + plural, 'Controle' + plural, plural];
        var stereotypes = ['actor', 'boundary', 'control', 'entity'];
        var xs = [50, 310, 740, 1160], ll = [];
        for (var i = 0; i < names.length; i++) {
            var cls = basic.createClass(pack, names[i]);
            cls.addStereotype(stereotypes[i]);
            var l = ed.createLifeline('', xs[i]);
            l.getModel().setBase(cls);
            l.setProperty('notation_type', 'icon');
            l.setProperty('lifeline_length', '4000');
            ll.push(l);
        }
        var y = 100, noteBottom = 0, G = ll[0], T = ll[1], C = ll[2], R = ll[3];
        var actor, request;
        function call(from, to, method, args) {
            var p = ed.createMessage(method, from, to, y);
            p.getModel().setArgument(args || '');
            y += 26; return p;
        }
        function reply(p, result) {
            var r = ed.createReturnMessage(result, p);
            r.setProperty('parameter_visibility', 'false');
            var pts = r.getPoints();
            y = Math.max(y, pts[pts.length - 1].getY() + 26);
        }
        function begin(action, args, operation, params) {
            actor = call(G, T, action, args);
            request = call(actor.getTarget(), C, operation, params);
        }
        function query(operation, params, result) {
            var q = call(request.getTarget(), R, operation, params); reply(q, result);
        }
        function finish(status, feedback) {
            reply(request, status);
            reply(actor, feedback);
            y += 35;
        }
        function form(item) {
            var p = call(G, T, 'openEditModal', item);
            reply(p, 'exibirFormulario(' + item + ' da listagem)');
        }
        function note(text, yy) {
            yy = Math.max(yy === undefined ? y : yy, noteBottom + 12);
            var n = ed.createNote(text, new Point(1320, yy));
            noteBottom = yy + n.getHeight();
        }
        function save(result) { query('save', entity.toLowerCase(), result || entity.toLowerCase() + 'Salvo: ' + entity); }
        function find() { query('findById', 'id', 'Optional<' + entity + '> - encontrado'); }
        function end() {
            for (var i = 0; i < ll.length; i++) ll[i].setProperty('lifeline_length', String(Math.max(y, noteBottom) + 80));
            d.setProperty('message_index_visibility', 'true');
            d.setDefinition('Caminhos principais independentes; quatro participantes. Controller/service e dependencias auxiliares abstraidos em notas. Sem opt/alt/break. Baseado no codigo atual.');
            created.push(d);
        }
        note(names[2] + ' representa controller e service.\n' + plural + ' representa acesso pelo ' + entity + 'Repository.\nCenarios independentes; setas mostram caminhos de sucesso.', 20);
        return {d:d, begin:begin, query:query, finish:finish, form:form, note:note, save:save, find:find, end:end,
            position:function () {return y;}, ui:function (action, args, result) {var p=call(G,T,action,args);reply(p,result);y+=35;}};
    }

    function recursos() {
        var h = diagram('Recursos', 'Gestor', 'Recurso');
        h.note('id: UUID; dados: RecursoRequest\nnome: String (obrigatorio, ate 80); descricao: String (ate 255).\nRecursoResponse: id, nome, descricao. API: /api/recursos.', 100);
        h.begin('listarRecursos', '', 'listarRecursos', '');
        h.query('findAllByOrderByNomeAsc', '', 'itens: List<Recurso>');
        h.finish('200 - List<RecursoResponse>', 'exibirRecursos(itens)');
        h.note('Busca por nome/descricao e filtro local da tela.\nLista vazia: "Nenhum recurso encontrado."', h.position() - 100);
        h.begin('enviarCadastro', 'dados', 'criarRecurso', 'dados');
        h.save(); h.finish('201 - RecursoResponse', 'exibir sucesso; fechar modal; recarregar');
        h.note('Antes de save: validar dados e nome unico.\nCadastro: findByNomeIgnoreCase(nome) -> Optional<Recurso>.\nEdicao: existsByNomeIgnoreCaseAndIdNot(nome, id) -> boolean.\nNome repetido na lista tambem e barrado pela tela.', h.position() - 100);
        h.form('recurso');
        h.begin('enviarAlteracoes', 'id, dados', 'atualizarRecurso', 'id, dados');
        h.find(); h.save('recursoAtualizado: Recurso');
        h.finish('200 - RecursoResponse', 'exibir sucesso; fechar modal; recarregar');
        h.note('Editar abre com o objeto da listagem, sem GET por id.\nApos findById: validar nome e aplicar os campos.', h.position() - 120);
        h.begin('confirmarExclusao', 'id', 'excluirRecurso', 'id');
        h.find(); h.query('delete', 'recurso', 'void');
        h.finish('204 No Content - sem corpo', 'exibir "Recurso excluido."; recarregar');
        h.note('Antes de delete: AmbienteRepository.findAll() verifica\nse o recurso esta vinculado a algum ambiente.\nSe estiver vinculado, impedir a exclusao (422).\nFluxo apos window.confirm=true; cancelar nao envia DELETE.\nEsta operacao e exclusao fisica, nao inativacao.', h.position() - 140);
        h.note('Erros simples: dados invalidos/duplicados ou vinculo (422);\nregistro ausente (404). Exibir mensagem e interromper,\nsem concluir a alteracao ou mostrar sucesso.');
        h.end();
    }

    function regras() {
        var h = diagram('Regras', 'Gestor', 'Regra');
        h.note('id, ambienteId: UUID; dados: RegraRequest\ntipo, curso, descricao: String; ativo: Boolean;\ninicioEm, fimEm: OffsetDateTime. API: /api/regras.', 100);
        h.begin('listarRegras', 'filtros', 'listarRegras', 'ativo, ambienteId, tipo');
        h.query('findAll', 'spec, Sort.by(ASC, "inicioEm")', 'itens: List<Regra>');
        h.finish('200 - List<RegraResponse>', 'exibirRegras(itens)');
        h.note('Filtros: ativo: Boolean; ambienteId: UUID; tipo: String.\nUsuarioRepository identifica o usuario autenticado.\nGestor acessa apenas ambientes do seu campus; ADMIN, todos.\nTela carrega ambientes ativos em paralelo para o formulario.', h.position() - 110);
        h.ui('selecionarDetalhes', 'regra', 'exibirDetalhes(regra da listagem)');
        h.begin('enviarCadastro', 'dados', 'criarRegra', 'dados');
        h.save(); h.finish('201 - RegraResponse', 'exibir sucesso; fechar modal; recarregar');
        h.note('Validar antes de salvar: fim posterior ao inicio;\nEXCLUSIVIDADE exige curso; BLOQUEIO_INSTITUCIONAL, sem curso.\nAmbienteService.findById resolve o ambiente e valida acesso.\nNo cadastro, ativo nulo assume true.', h.position() - 140);
        h.form('regra');
        h.begin('enviarAlteracoes', 'id, dados', 'atualizarRegra', 'id, dados');
        h.find(); h.save('regraAtualizada: Regra');
        h.finish('200 - RegraResponse', 'exibir sucesso; fechar modal; recarregar');
        h.note('Edicao/detalhes usam a regra da listagem, sem GET por id.\nNo PUT: findById, validar acesso e dados, aplicar campos.\nAtivo nulo na atualizacao preserva o valor anterior.', h.position() - 140);
        var start = h.position();
        h.begin('confirmarInativacao', 'id', 'inativarRegra', 'id');
        h.find(); h.save('regra: Regra');
        h.finish('200 - RegraResponse', 'exibir "Regra inativada."; recarregar');
        h.note('regra.setAtivo(false) antes de save.\nConfirmacao cancelada nao envia PATCH. Sem exclusao fisica.', start + 65);
        start = h.position();
        h.begin('solicitarAtivacao', 'id', 'ativarRegra', 'id');
        h.find(); h.save('regra: Regra');
        h.finish('200 - RegraResponse', 'exibir "Regra ativada."; recarregar');
        h.note('regra.setAtivo(true) antes de save.\nAtivacao nao pede confirmacao na tela.', start + 65);
        h.note('Erros simples: dados invalidos (422), registro ausente (404),\nacesso negado (403). Exibir mensagem e interromper,\nsem salvar ou mostrar sucesso. Lista vazia e sucesso (200).');
        h.end();
    }

    function reservas() {
        var h = diagram('Reservas', 'Professor ou Gestor', 'Reserva');
        h.note('Um ator por cenario, conforme o perfil:\nProfessor solicita, edita e cancela suas reservas.\nGestor/ADMIN aprova ou reprova; ambos podem listar.\nUsuarioRepository identifica o usuario autenticado.', 100);
        h.begin('listarReservas', 'filtros', 'listarReservas', 'status, ambienteId, data');
        h.query('findAll', 'spec, Sort.by(DESC, "inicioEm")', 'itens: List<Reserva>');
        h.finish('200 - List<ReservaResponse>', 'exibirReservas(itens)');
        h.note('Filtros: status: ReservaStatus; ambienteId: UUID; data: LocalDate.\nProfessor ve suas reservas; Gestor, as do seu campus; ADMIN, todas.\nTela tambem carrega ambientes ativos para o formulario.\nAPI: /api/reservas.', h.position() - 90);
        var start = h.position();
        h.begin('professorEnviaSolicitacao', 'dados', 'solicitarReserva', 'dados');
        h.save(); h.finish('201 - ReservaResponse', 'exibir sucesso; fechar modal; recarregar');
        h.note('dados: ReservaRequest; ambienteId: UUID; finalidade: String;\ninicioEm/fimEm: OffsetDateTime; publicoPrevisto: Integer.\nAntes de save: datas futuras e fim posterior; ambiente ativo,\ncapacidade, disponibilidade e regras de exclusividade/bloqueio.\nAmbienteService e RegraService sao dependencias do controle.\nNova reserva recebe status PENDENTE.', start + 20);
        h.form('reserva');
        start = h.position();
        h.begin('professorEnviaAlteracoes', 'id, dados', 'editarReserva', 'id, dados');
        h.find(); h.save('reservaAtualizada: Reserva');
        h.finish('200 - ReservaResponse', 'exibir sucesso; fechar modal; recarregar');
        h.note('Modal usa a reserva da listagem, sem GET por id.\nEditar: propria reserva PENDENTE/APROVADA, ainda futura.\nRevalidar dados, disponibilidade e regras; voltar a PENDENTE\ne limpar aprovador e motivoRejeicao antes de save.', start + 65);
        start = h.position();
        h.begin('professorSolicitaCancelamento', 'id, motivo', 'cancelarReserva', 'id, motivo');
        h.find(); h.save('reserva: Reserva');
        h.finish('200 - ReservaResponse', 'exibir "Reserva cancelada."; recarregar');
        h.note('motivo: String opcional (CancelarReservaRequest).\nPropria reserva PENDENTE/APROVADA, ainda futura.\nAntes de save: status=CANCELADA; motivoRejeicao=motivo.\nFechar o prompt ainda envia cancelamento com motivo vazio.', start + 65);
        start = h.position();
        h.begin('gestorConfirmaAprovacao', 'id', 'aprovarReserva', 'id');
        h.find(); h.save('reserva: Reserva');
        h.finish('200 - ReservaResponse', 'exibir "Reserva aprovada."; recarregar');
        h.note('Somente PENDENTE e ambiente acessivel ao Gestor/ADMIN.\nRevalidar disponibilidade e regras antes de aprovar.\nAntes de save: status=APROVADA e aprovador=usuario.\nConfirmacao cancelada nao envia PATCH.', start + 65);
        start = h.position();
        h.begin('gestorEnviaReprovacao', 'id, justificativa', 'reprovarReserva', 'id, justificativa');
        h.find(); h.save('reserva: Reserva');
        h.finish('200 - ReservaResponse', 'exibir "Reserva reprovada."; recarregar');
        h.note('justificativa: String obrigatoria (ReprovarReservaRequest).\nSomente PENDENTE e ambiente acessivel ao Gestor/ADMIN.\nAntes de save: status=REPROVADA; aprovador e motivoRejeicao.\nJustificativa vazia/cancelada nao envia requisicao.', start + 65);
        h.note('Dependencias resumidas, sem novas linhas de vida:\nfindReservasConflitantes(ambienteId, inicioEm, fimEm, statuses,\nignoredReservaId): List<Reserva>; conflito -> impedir (422).\nstatuses = PENDENTE/APROVADA; ignorar a propria reserva no PUT/aprovacao.\nHistorico salvo em todas as alteracoes (ReservaHistoricoRepository).\nSolicitar/editar notifica gestores; aprovar/reprovar marca alerta lido\ne notifica solicitante (NotificacaoRepository). Cancelar so registra historico.');
        h.note('Erros simples: validacao/conflito/regras (422), ausencia (404),\nacesso negado (403): exibir mensagem e interromper, sem sucesso.\nLista vazia e sucesso (200). Sem exclusao fisica de reserva.', h.position() + 140);
        h.end();
    }

    try {
        tm.beginTransaction(); recursos(); regras(); reservas(); tm.endTransaction();
        vm.unselectAll(); vm.closeAll();
        tm.beginTransaction();
        for (var i = 0; i < created.length; i++) {
            var ps = created[i].getPresentations();
            for (var j = 0; j < ps.length; j++) if (String(ps[j].getType()) === 'Lifeline') ps[j].setProperty('auto_resize', 'true');
        }
        tm.endTransaction();
        astah.saveAs(output); astah.validateProject();
        var ds = astah.findElements(SD.class);
        for (i = 0; i < ds.length; i++) print('IMAGEM ' + ds[i].exportImage(images, 'png', 1.0));
        astah.close(); astah.open(output); astah.validateProject();
        ds = astah.findElements(SD.class);
        if (ds.length !== 5) throw new Error('Esperados cinco diagramas.');
        var preserved = 0;
        for (i = 0; i < ds.length; i++) {
            if (originalIds[String(ds[i].getId())]) preserved++;
            var ps = ds[i].getPresentations(), lifelines = 0, fragments = 0, messages = 0;
            for (var j = 0; j < ps.length; j++) {
                var type = String(ps[j].getType());
                if (type === 'Lifeline') lifelines++;
                if (type === 'CombinedFragment') fragments++;
                if (type === 'Message') messages++;
            }
            if (lifelines !== 4 || fragments !== 0) throw new Error('Estrutura inesperada: ' + ds[i].getName());
            print('VERIFICADO ' + ds[i].getName() + ': ' + lifelines + ' participantes, ' + messages + ' mensagens, ' + fragments + ' fragmentos.');
            if (String(ds[i].getName()) === 'Gerenciar Recursos') vm.open(ds[i]);
        }
        if (preserved !== 2) throw new Error('Os diagramas aprovados nao foram preservados.');
        vm.zoom(0.5, true);
        print('CONCLUIDO ' + output);
    } catch (e) {
        if (tm.isInTransaction()) tm.abortTransaction();
        print(String(e)); throw e;
    }
})();
