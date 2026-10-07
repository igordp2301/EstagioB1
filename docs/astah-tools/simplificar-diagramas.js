// Execute in Astah's built-in ECMAScript Script Editor.
(function () {
    var SD = Java.type('com.change_vision.jude.api.inf.model.ISequenceDiagram');
    var Point = Java.type('java.awt.geom.Point2D$Double');
    var root = 'C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/docs/';
    var output = root + 'Sequence Diagram - simplificado.asta';
    var images = root + 'diagramas-simplificados/';
    new (Java.type('java.io.File'))(images).mkdirs();
    astah.close();
    astah.open(root + 'Sequence Diagram - revisao.asta');
    var ds = astah.findElements(SD.class);
    if (ds.length !== 2) throw new Error('Esperados dois diagramas.');
    var tm = astah.getTransactionManager(), kinds = {};
    function build(d, user) {
        kinds[String(d.getId())] = user;
        var ed = astah.getDiagramEditorFactory().getSequenceDiagramEditor();
        ed.setDiagram(d);
        astah.getViewManager().getDiagramViewManager().open(d);
        var old = d.getPresentations(), bases = {}, ids = [], i, j;
        for (i = 0; i < old.length; i++) {
            if (String(old[i].getType()) === 'Lifeline') {
                var b = old[i].getModel().getBase();
                bases[String(b.getName())] = b;
            }
            if (String(old[i].getType()) !== 'Frame' && String(old[i].getType()) !== 'Activation') ids.push(String(old[i].getID()));
        }
        for (i = 0; i < ids.length; i++) {
            var current = d.getPresentations();
            for (j = 0; j < current.length; j++) if (String(current[j].getID()) === ids[i]) {
                ed.deletePresentation(current[j]); break;
            }
        }
        var names = user ? ['Gestor', 'TelaUsuarios', 'ControleUsuarios', 'Usuarios'] : ['Gestor', 'TelaAmbientes', 'ControleAmbientes', 'Ambientes'];
        var xs = [50, 310, 740, 1160], ll = [];
        for (i = 0; i < names.length; i++) {
            if (!bases[names[i]]) throw new Error('Participante ausente: ' + names[i]);
            var n = ed.createLifeline('', xs[i]);
            n.getModel().setBase(bases[names[i]]);
            n.setProperty('notation_type', 'icon');
            n.setProperty('auto_resize', 'true');
            n.setProperty('lifeline_length', '3000');
            ll.push(n);
        }
        var G = ll[0], T = ll[1], C = ll[2], R = ll[3], y = 100;
        var entity = user ? 'Usuario' : 'Ambiente', item = user ? 'usuario' : 'ambiente';
        var plural = user ? 'Usuarios' : 'Ambientes', dto = entity + 'Request', response = entity + 'Response';
        function call(a, b, name, args) {
            var p = ed.createMessage(name, a, b, y);
            p.getModel().setArgument(args || '');
            y += 26;
            return p;
        }
        function reply(p, text) {
            var r = ed.createReturnMessage(text, p);
            r.setProperty('parameter_visibility', 'false');
            var points = r.getPoints();
            y = Math.max(y, points[points.length - 1].getY() + 26);
        }
        function query(parent, name, args, result) { var q = call(parent.getTarget(), R, name, args); reply(q, result); }
        function note(text, yy) { ed.createNote(text, new Point(1320, yy)); }
        function gap() { y += 35; }
        note('id: UUID; dados: ' + dto + '\n' + (user ?
            'nome, email, senha, perfil, territorioCampus, curso: String' :
            'nome, tipo, territorioCampus, observacoes: String\ncapacidade: Integer; recursoIds: Set<UUID>'), 20);
        note(names[2] + ' representa controller e service.\n' + names[3] + ' representa acesso pelo ' + entity + 'Repository.\nOs blocos de mensagens sao cenarios independentes.', 100);

        var actor = call(G, T, 'visualizar' + plural, '');
        var p = call(actor.getTarget(), C, 'visualizar' + plural, user ? 'ativo, nome, email, perfil' : 'ativo, nome, tipo, campus, recursoId');
        query(p, 'findAll', 'spec, Sort.by(ASC, "nome")', 'itens: List<' + entity + '>');
        reply(p, '200 - List<' + response + '>');
        reply(actor, 'exibir' + plural + '(itens)');
        gap();

        var createY = y;
        actor = call(G, T, 'enviarCadastro', 'dados');
        p = call(actor.getTarget(), C, 'cadastrar' + plural, 'dados');
        query(p, 'save', item, item + 'Salvo: ' + entity);
        reply(p, '201 - ' + response);
        reply(actor, user ? 'redirecionar para listagem' : 'exibir sucesso; fechar modal; recarregar');
        note(user ?
            'Antes de salvar: validar dados e email unico;\nnormalizar campos e gerar hash da senha.\nNa edicao, senha vazia mantem o hash atual.' :
            'Antes de salvar: validar dados e nome unico;\nresolver recursoIds por RecursoService.\nSem IDs, usar conjunto vazio.', createY);
        gap();

        actor = call(G, T, user ? 'selecionarUsuario' : 'openEditModal', user ? 'id' : 'ambiente');
        if (user) {
            p = call(actor.getTarget(), C, 'findUsuarios', 'id');
            query(p, 'findById', 'id', 'Optional<Usuario> - encontrado');
            reply(p, '200 - UsuarioResponse');
        }
        reply(actor, user ? 'exibirFormulario(usuario)' : 'exibirFormulario(ambiente da listagem)');
        actor = call(G, T, 'enviarAlteracoes', 'id, dados');
        p = call(actor.getTarget(), C, 'atualizar' + plural, 'id, dados');
        query(p, 'findById', 'id', 'Optional<' + entity + '> - encontrado');
        query(p, 'save', item, item + 'Atualizado: ' + entity);
        reply(p, '200 - ' + response);
        reply(actor, user ? 'redirecionar para listagem' : 'exibir sucesso; fechar modal; recarregar');
        if (!user) note('A edicao abre com o objeto da listagem, sem GET por id.\nNo PUT: validar dados e unicidade antes de findById;\naplicar campos e recursos antes de save.', y - 170);
        gap();

        function status(active) {
            var start = y, verb = active ? 'ativar' : 'inativar';
            actor = call(G, T, active ? 'solicitarAtivacao' : 'solicitarInativacao', 'id');
            p = call(actor.getTarget(), C, verb + (user ? 'Usuario' : 'Ambientes'), 'id');
            query(p, 'findById', 'id', 'Optional<' + entity + '> - encontrado');
            query(p, 'save', item, item + ': ' + entity);
            reply(p, '200 - ' + response);
            reply(actor, 'exibir "' + entity + ' ' + (active ? 'ativado.' : 'inativado.') + '"; recarregar');
            note(item + '.setAtivo(' + active + ') antes de save.' + (!active ?
                '\nFluxo mostrado apos confirmar a inativacao.\nCancelar nao envia requisicao. Nao ha exclusao fisica.' : ''), start + 65);
            gap();
        }
        status(false);
        status(true);
        note('Erro simples: dados invalidos ou duplicados (422),\nregistro nao encontrado (404): exibir mensagem na tela\ne interromper a operacao, sem salvar ou mostrar sucesso.\nListagem vazia e sucesso (200), nao erro.', y - 10);
        y += 100;
        for (i = 0; i < ll.length; i++) ll[i].setProperty('lifeline_length', String(y));
        d.setProperty('message_index_visibility', 'true');
        d.setDefinition('Versao simplificada: caminhos principais, quatro participantes, sem opt/alt/break. Validacoes e condicoes resumidas em notas.');
        print('SIMPLIFICADO ' + plural + ' altura=' + y);
    }
    try {
        tm.beginTransaction();
        for (var i = 0; i < ds.length; i++) build(ds[i], String(ds[i].getName()) === 'Sequence Diagram1');
        tm.endTransaction();
        var vm = astah.getViewManager().getDiagramViewManager();
        vm.unselectAll(); vm.closeAll();
        tm.beginTransaction();
        for (i = 0; i < ds.length; i++) {
            ds[i].setName(kinds[String(ds[i].getId())] ? 'Gerenciar Usu\u00e1rios' : 'Gerenciar Ambientes');
            var ps = ds[i].getPresentations();
            for (var j = 0; j < ps.length; j++) if (String(ps[j].getType()) === 'Lifeline') ps[j].setProperty('auto_resize', 'true');
        }
        tm.endTransaction();
        astah.saveAs(output);
        astah.validateProject();
        for (i = 0; i < ds.length; i++) print('IMAGEM ' + ds[i].exportImage(images, 'png', 1.0));
        astah.close(); astah.open(output);
        astah.validateProject();
        ds = astah.findElements(SD.class);
        for (i = 0; i < ds.length; i++) {
            var check = ds[i].getPresentations(), lifelines = 0, fragments = 0, messages = 0;
            for (var j = 0; j < check.length; j++) {
                var type = String(check[j].getType());
                if (type === 'Lifeline') lifelines++;
                if (type === 'CombinedFragment') fragments++;
                if (type === 'Message') messages++;
            }
            if (lifelines !== 4 || fragments !== 0) throw new Error('Estrutura inesperada: ' + ds[i].getName());
            print('VERIFICADO ' + ds[i].getName() + ': ' + lifelines + ' participantes, ' + messages + ' mensagens, ' + fragments + ' fragmentos.');
            if (String(ds[i].getName()).indexOf('Ambientes') < 0) vm.open(ds[i]);
        }
        vm.zoom(0.5, true);
        print('CONCLUIDO ' + output);
    } catch (e) {
        if (tm.isInTransaction()) tm.abortTransaction();
        print(String(e));
        throw e;
    }
})();
