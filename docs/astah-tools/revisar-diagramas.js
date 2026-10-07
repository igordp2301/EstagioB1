// Run in the built-in Astah Script Editor (ECMAScript), not in a terminal.
(function () {
    var SD = Java.type('com.change_vision.jude.api.inf.model.ISequenceDiagram');
    var Point = Java.type('java.awt.geom.Point2D$Double');
    var root = 'C:/Users/a930327/OneDrive - ATOS/Documents/Estagio - Igor/docs/';
    var baseline = root + 'Sequence Diagram - revisao.asta';
    var output = root + 'Sequence Diagram - corrigido.asta';
    var tm = astah.getTransactionManager();
    var stage = 'abrir';
    var diagramKinds = {};
    if (String(astah.getProjectPath()) !== baseline.replace(/\//g, '\\')) {
        astah.close();
        astah.open(baseline);
    }
    var diagrams = astah.findElements(SD.class);
    if (diagrams.length !== 2) throw new Error('A copia deve conter exatamente dois diagramas.');

    function build(d, user) {
        stage = 'iniciar ' + d.getName();
        diagramKinds[String(d.getId())] = user;
        var ed = astah.getDiagramEditorFactory().getSequenceDiagramEditor();
        var vm = astah.getViewManager().getDiagramViewManager();
        ed.setDiagram(d);
        vm.open(d);
        var old = d.getPresentations(), bases = {}, i;
        for (i = 0; i < old.length; i++) {
            if (String(old[i].getType()) === 'Lifeline') {
                var base = old[i].getModel().getBase();
                bases[String(base.getName())] = base;
            }
        }
        var names = user ? ['Gestor', 'TelaUsuarios', 'ControleUsuarios', 'Usuarios'] :
            ['Gestor', 'TelaAmbientes', 'ControleAmbientes', 'Ambientes'];
        for (i = 0; i < names.length; i++) if (!bases[names[i]]) throw new Error('Participante ausente: ' + names[i]);
        // The original diagram and participant classes remain in the project.
        // Its presentations are spaced again to fit the additional real paths.
        var ids = [];
        for (i = 0; i < old.length; i++) if (String(old[i].getType()) !== 'Frame' && String(old[i].getType()) !== 'Activation') ids.push(String(old[i].getID()));
        for (i = 0; i < ids.length; i++) {
            stage = 'remover apresentacao ' + ids[i];
            var current = d.getPresentations();
            for (var j = 0; j < current.length; j++) if (String(current[j].getID()) === ids[i]) {
                ed.deletePresentation(current[j]); break;
            }
        }
        var ll = [], x = [80, 480, 1120, 1760];
        for (i = 0; i < names.length; i++) {
            stage = 'criar participante ' + names[i];
            var n = ed.createLifeline('', x[i]);
            n.getModel().setBase(bases[names[i]]);
            n.setProperty('lifeline_length', '12000');
            n.setProperty('notation_type', 'icon');
            n.setProperty('auto_resize', 'true');
            ll.push(n);
        }
        d.setName(user ? 'Gerenciar Usuarios' : 'Gerenciar Ambientes');
        d.setProperty('message_index_visibility', 'false');
        var G = ll[0], T = ll[1], C = ll[2], R = ll[3];
        var y = 160, fragments = [], sections = [], httpNotes = {}, noteBottom = 0, notes = [];
        var entity = user ? 'Usuario' : 'Ambiente';
        var item = user ? 'usuario' : 'ambiente';
        var plural = user ? 'Usuarios' : 'Ambientes';
        var path = user ? '/api/users' : '/api/ambientes';
        var dto = entity + 'Request', response = entity + 'Response';

        function call(from, to, name, args) {
            stage = 'mensagem ' + name + ' y=' + y;
            var p = ed.createMessage(name, from, to, y);
            p.getModel().setArgument(args || '');
            if (from === G) p.getModel().setAsynchronous(true);
            y += 44;
            return p;
        }
        function reply(p, label) {
            stage = 'retorno ' + label;
            var r = ed.createReturnMessage(label, p);
            r.setProperty('parameter_visibility', 'false');
            var pts = r.getPoints();
            y = Math.max(y, pts[pts.length - 1].getY() + 44);
            return r;
        }
        function display(text) {
            var p = call(T, G, text, '');
            p.getModel().setAsynchronous(true);
            return p;
        }
        function note(text, yy, anchor, xx) {
            stage = 'nota ' + text.split('\n')[0];
            var referenceY = yy;
            yy = Math.max(yy, noteBottom + 16);
            var n = ed.createNote(text, new Point(xx === undefined ? 1920 : xx, yy));
            noteBottom = yy + n.getHeight();
            if (anchor) notes.push({node: n, y: referenceY});
            return n;
        }
        function section(title) {
            y = Math.max(y, noteBottom + 30);
            if (sections.length) sections[sections.length - 1].end = y;
            y += 45;
            var start = y;
            ed.createText('CENARIO INDEPENDENTE: ' + title, new Point(40, y + 40));
            y += 95;
            sections.push({title: title, start: start});
        }
        function fragment(operator, guard, start, end, left, width) {
            fragments.push({operator: operator, guard: guard, start: start, end: end,
                left: left === undefined ? 25 : left, width: width === undefined ? 1860 : width});
        }
        function http(method, operation, args) {
            var p = call(T, C, operation, args);
            if (!httpNotes[operation]) note(method + ' ' + path + (args.indexOf('id') >= 0 ? '/{id}' : '') +
                (method === 'PATCH' ? (operation.indexOf('inativar') === 0 ? '/inativar' : '/ativar') : '') +
                '\napiRequest(path, options) -> Promise<JSON>\nControle inclui controller, service e handler.', y - 44, p);
            httpNotes[operation] = true;
            return p;
        }
        function query(parent, method, args, result) {
            var q = call(parent.getTarget(), R, method, args);
            reply(q, result);
            return q;
        }
        function internal(parent, method, args, result) {
            var q = call(parent.getTarget(), C, method, args);
            reply(q, result);
            return q;
        }
        function failure(method, operation, args, guard, prepare, handler, exception, status) {
            var start = y - 20;
            y += 32;
            var p = http(method, operation, args);
            if (prepare) prepare(p);
            internal(p, handler, /^(handleAccessDenied|handleTypeMismatch)$/.test(handler) ? '' :
                'exception: ' + (/^handleBusiness$/.test(handler) ? 'RuntimeException' : exception), 'erro: ApiErrorResponse');
            reply(p, 'HTTP ' + status + ' | erro: ApiErrorResponse');
            display('exibir erro: resolveMessage(requestError)');
            fragment('break', guard, start, y + 15);
            y += 55;
        }
        function missing(method, operation, args) {
            failure(method, operation, args, 'registro nao encontrado: Optional.empty()', function (p) {
                if (!user && method === 'PUT') {
                    internal(p, 'validarAlteracoes', 'request: AmbienteRequest', 'void');
                    query(p, 'existsDuplicate', 'nome: String, id: UUID', 'false: boolean');
                }
                query(p, 'findById', 'id: UUID', 'Optional.empty(): Optional<' + entity + '>');
            }, 'handleNotFound', 'ResourceNotFoundException', 404);
        }
        function invalid(method, operation, args) {
            failure(method, operation, args, '@Valid rejeita o DTO', null,
                'handleValidation', 'MethodArgumentNotValidException', 422);
        }
        function duplicate(method, operation, args, edit) {
            failure(method, operation, args, user ? 'email existe e usuario.id != currentId' : 'existsDuplicate(nome, idAtual) = true', function (p) {
                if (user && edit) query(p, 'findById', 'id: UUID', 'Optional.of(usuario): Optional<Usuario>');
                if (user) {
                    query(p, 'findByEmailIgnoreCase', 'emailNormalizado: String', 'Optional.of(outroUsuario): Optional<Usuario>');
                    note('emailNormalizado = normalizeEmail(request.email())\ncurrentId = ' + (edit ? 'id' : 'null') +
                        '\nMesmo email do proprio usuario e permitido.\nBusinessException: Ja existe um usuario\ncadastrado com este e-mail.', y - 90, p);
                } else {
                    query(p, 'existsDuplicate', 'nome: String, ' + (edit ? 'id: UUID' : 'null'), 'true: boolean');
                    note('BusinessException: Ja existe um ambiente\ncadastrado com este nome.\nA unicidade e validada antes de findById\nna atualizacao de AmbienteService.', y - 90, p);
                }
            }, 'handleBusiness', 'BusinessException', 422);
        }
        function validChecks(p, edit) {
            if (user) {
                if (edit) query(p, 'findById', 'id: UUID', 'Optional.of(usuario): Optional<Usuario>');
                var v = call(p.getTarget(), C, 'validarAlteracoes', 'request, ' + (edit ? 'id' : 'null') + ', ' + (!edit));
                query(v, 'findByEmailIgnoreCase', 'emailNormalizado: String', edit ?
                    'Optional.empty() ou proprio usuario: Optional<Usuario>' : 'Optional.empty(): Optional<Usuario>');
                reply(v, 'void');
                note('validarAlteracoes(UsuarioRequest, UUID, boolean): void\nSenha obrigatoria no cadastro.\nGESTOR exige territorioCampus; PROFESSOR exige curso.\nparsePerfil: ADMIN, GESTOR, PROFESSOR ou null.\nDTO: email institucional @unifil.br; senha 6..120.', y - 130, v);
                if (edit) {
                    var optStart = y - 15;
                    y += 85;
                    internal(p, 'passwordEncoder.encode', 'request.senha().trim()', 'senhaHash: String');
                    note('Acao interna de atualizarUsuarios:\nusuario.setSenhaHash(senhaHash)\nNao ha endpoint separado de troca de senha.', y - 90, p);
                    fragment('opt', 'StringUtils.hasText(request.senha())', optStart, y, 1070, 780);
                    y += 60;
                }
            } else {
                internal(p, 'validarAlteracoes', 'request: AmbienteRequest', 'void');
                var v2 = call(p.getTarget(), C, 'validarUnicidade', 'request, ' + (edit ? 'id' : 'null'));
                query(v2, 'existsDuplicate', 'nome: String, ' + (edit ? 'id: UUID' : 'null'), 'false: boolean');
                reply(v2, 'void');
                if (edit) query(p, 'findById', 'id: UUID', 'Optional.of(ambiente): Optional<Ambiente>');
                internal(p, 'RecursoService.findAllByIds', 'request.recursoIds(): Set<UUID>', 'recursos: Set<Recurso>');
                note('findAllByIds e SEMPRE chamado, inclusive sem IDs.\nnull ou vazio -> conjunto vazio.\nPara cada ID: RecursoService.findById ->\nRecursoRepository.findById -> Optional<Recurso>.\nEste acesso nao pertence a AmbienteRepository.', y - 90, p);
            }
        }
        function saveSuccess(p, edit) {
            validChecks(p, edit);
            if (user && !edit) {
                internal(p, 'passwordEncoder.encode', 'request.senha().trim()', 'senhaHash: String');
                note('cadastrarUsuarios -> createUsuarios(enviarDadosUsuarios(request)).\nenviarDadosUsuarios(UsuarioRequest): UsuarioRequest\nretorna o proprio DTO; createUsuarios(...): Usuario\nmonta a entidade com senhaHash antes de save.', y, p);
            }
            if (edit) note('Aplicar os campos de request na entidade encontrada.\nAcoes internas do service, nao do repository.', y, p);
            query(p, 'save', item + ': ' + entity, item + 'Salvo: ' + entity);
            reply(p, 'HTTP ' + (edit ? '200' : '201 Created') + ' | ' + response);
            if (user) display('navigate("/usuarios")');
            else {
                display(edit ? 'exibir "Ambiente atualizado."' : 'exibir "Ambiente criado."');
                note('setAmbienteModal({open:false, mode:"create", id:null})\nawait loadAmbientes() recarrega ambientes e recursos.\nFalha na recarga e exibida; sucesso do save ja ocorreu.', y - 44, p);
                if (!edit) note('cadastrarAmbientes -> createAmbientes(enviarDadosAmbientes(request)).\nenviarDadosAmbientes(AmbienteRequest): AmbienteRequest\nretorna o proprio DTO; createAmbientes(...): Ambiente.', y, p);
            }
        }

        note(names[2] + ' abstrai controller e service.\nInclui GlobalExceptionHandler nos caminhos de erro.\n' + names[3] + ' abstrai acesso por ' + entity + 'Repository.\nA entidade JPA nao executa consultas.\nTela representa pagina, formulario e apiRequest.\nSetas com exibir/navigate descrevem efeitos da UI.', 20, C);
        note('ID: UUID\n' + dto + ':\n' + (user ?
            'nome, email, senha, perfil, territorioCampus, curso: String\nFiltros: ativo: Boolean; nome/email/perfil: String' :
            'nome/tipo/territorioCampus/observacoes: String\ncapacidade: Integer; recursoIds: Set<UUID>\nFiltros: ativo: Boolean; nome/tipo/campus: String\nrecursoId: UUID'), 135, T);
        note('Os cenarios sao independentes.\nNao representam uma sequencia obrigatoria de CRUD.\nEm break, a falha encerra a interacao escolhida;\nnao continua para save nem para sucesso.\nGuardas de erro classificam o caminho no servidor,\nnao antecipam validacoes na tela.\nRequisicoes repetidas em caminhos exclusivos\nrepresentam alternativas da mesma operacao.\nSucesso e exibido somente no caminho concluido.', 260, G);

        section('Listar ' + plural);
        call(G, T, 'solicitarListagem', 'filtros');
        var p = http('GET', 'visualizar' + plural, user ? 'ativo, nome, email, perfil' : 'ativo, nome, tipo, campus, recursoId');
        query(p, 'findAll', 'spec, Sort.by(ASC, "nome")', 'itens: List<' + entity + '>');
        reply(p, 'HTTP 200 | List<' + response + '>');
        var listStart = y - 20;
        var split = listStart + 130;
        var listEnd = listStart + 270;
        // UI alternatives have no return-message dependency on a backend activation.
        var la = ed.createCombinedFragment('', 'alt', new Point(25, listStart), 680, listEnd - listStart);
        var lam = la.getModel();
        lam.getInteractionOperands()[0].setGuard('lista.length > 0');
        lam.addInteractionOperand('', 'lista.length = 0');
        la.setProperty('operand.1.length', String(split - listStart));
        y = listStart + 70;
        display('exibir ' + plural.toLowerCase() + ' retornados');
        y = split + 70;
        display('exibir "Nenhum ' + item + ' cadastrado."');
        note('Lista vazia e HTTP 200, nao erro.\nStatus "Todos": fetch' + plural + ' faz duas chamadas\ncom ativo=true/false via Promise.all, une e ordena.\nOs filtros opcionais formam spec; padrao da UI: ativo=true.' +
            (user ? '' : '\nloadAmbientes tambem GET /api/recursos em paralelo.\nRecursoController/RecursoService/RecursoRepository\nsao dependencia abstraida por nota, nao Ambientes.'), listStart, p);
        y = listEnd + 60;

        section('Cadastrar ' + entity);
        call(G, T, user ? 'abrirNovoUsuario' : 'openCreateModal', '');
        display(user ? 'apresentar formulario vazio' : 'apresentar modal vazio');
        call(G, T, 'enviarCadastro', 'request: ' + dto);
        if (!user) note('submitAmbiente verifica ambientes.some antes do HTTP.\nNome repetido na lista -> setError e return.\nSem chamada ao backend; modal permanece aberto.\nCampos HTML required/min invalidos impedem submit.', y, T);
        invalid('POST', 'cadastrar' + plural, 'request: ' + dto);
        if (user) failure('POST', 'cadastrarUsuarios', 'request: UsuarioRequest',
            'senha ausente, perfil invalido ou campo condicional ausente', null, 'handleBusiness', 'BusinessException', 422);
        duplicate('POST', 'cadastrar' + plural, 'request: ' + dto, false);
        if (!user) failure('POST', 'cadastrarAmbientes', 'request: AmbienteRequest', 'algum recursoId nao existe', function (p) {
            internal(p, 'validarAlteracoes', 'request', 'void');
            query(p, 'existsDuplicate', 'nome, null', 'false: boolean');
            call(C, C, 'RecursoService.findAllByIds', 'request.recursoIds(): Set<UUID>');
            note('RecursoService.findAllByIds(request.recursoIds())\ninterrompe ao encontrar um recurso inexistente.\nResourceNotFoundException vem de RecursoService.\nNao desenhar essa busca em AmbienteRepository.', y, p);
        }, 'handleNotFound', 'ResourceNotFoundException', 404);
        p = http('POST', 'cadastrar' + plural, 'request: ' + dto);
        saveSuccess(p, false);

        section('Editar ' + entity);
        call(G, T, user ? 'selecionarUsuario' : 'openEditModal', user ? 'id: UUID' : 'ambiente: AmbienteResponse');
        if (user) {
            missing('GET', 'findUsuarios', 'id: UUID');
            p = http('GET', 'findUsuarios', 'id: UUID');
            query(p, 'findById', 'id: UUID', 'Optional.of(usuario): Optional<Usuario>');
            reply(p, 'HTTP 200 | UsuarioResponse');
            display('exibirFormulario(usuario); senha = ""');
        } else {
            display('apresentar modal com ambiente da listagem');
            note('openEditModal(ambiente) usa o objeto ja carregado.\nNao ha GET por id para abrir este modal.\nAmbienteFormPage tem outro fluxo; este desenho\nrepresenta Gerenciar Ambientes em AmbientesPage.', y - 44, T);
        }
        call(G, T, 'enviarAlteracoes', 'id: UUID, request: ' + dto);
        invalid('PUT', 'atualizar' + plural, 'id: UUID, request: ' + dto);
        missing('PUT', 'atualizar' + plural, 'id: UUID, request: ' + dto);
        duplicate('PUT', 'atualizar' + plural, 'id: UUID, request: ' + dto, true);
        if (user) failure('PUT', 'atualizarUsuarios', 'id: UUID, request: UsuarioRequest',
            'perfil invalido ou campo condicional ausente', function (p) {
                query(p, 'findById', 'id: UUID', 'Optional.of(usuario): Optional<Usuario>');
            }, 'handleBusiness', 'BusinessException', 422);
        else failure('PUT', 'atualizarAmbientes', 'id: UUID, request: AmbienteRequest', 'algum recursoId nao existe', function (p) {
            internal(p, 'validarAlteracoes', 'request: AmbienteRequest', 'void');
            query(p, 'existsDuplicate', 'nome, id', 'false: boolean');
            query(p, 'findById', 'id: UUID', 'Optional.of(ambiente): Optional<Ambiente>');
            call(C, C, 'RecursoService.findAllByIds', 'request.recursoIds(): Set<UUID>');
            note('ResourceNotFoundException na resolucao de recursos.\nExcecao, nao retorno normal. Transacao interrompida.', y, p);
        }, 'handleNotFound', 'ResourceNotFoundException', 404);
        p = http('PUT', 'atualizar' + plural, 'id: UUID, request: ' + dto);
        saveSuccess(p, true);

        function changeActive(active) {
            var verb = active ? 'ativar' : 'inativar';
            var op = verb + (user ? 'Usuario' : 'Ambientes');
            section((active ? 'Ativar ' : 'Inativar ') + entity);
            call(G, T, active ? 'solicitarAtivacao' : 'solicitarInativacao', 'id: UUID');
            var start = y - 20;
            if (!active) {
                display('window.confirm("Deseja inativar este ' + item + '?")');
                note('Se window.confirm retorna false: return;\nnenhuma chamada HTTP e nenhuma mudanca.\nAtivacao nao exige confirmacao no frontend.', y, T);
                y += 65;
                start = y - 20;
                y += 55;
            }
            missing('PATCH', op, 'id: UUID');
            p = http('PATCH', op, 'id: UUID');
            query(p, 'findById', 'id: UUID', 'Optional.of(' + item + '): Optional<' + entity + '>');
            note(item + '.setAtivo(' + active + ')\nAcao interna do service apenas quando existe.\nNao ha exclusao fisica.' + (!user && !active ? '\nNenhum bloqueio por reservas nesta operacao.' : ''), y, p);
            y += 50;
            query(p, 'save', item, item + ': ' + entity);
            reply(p, 'HTTP 200 | ' + response);
            display('exibir "' + entity + ' ' + (active ? 'ativado.' : 'inativado.') + '"');
            note('runAction: setFeedback apos o PATCH;\nawait ' + (user ? 'loadData()' : 'loadAmbientes()') + ' recarrega a listagem.\nFalha na recarga e exibida sem desfazer o PATCH.', y - 44, p);
            if (!active) fragment('opt', 'window.confirm(...) = true', start, y + 15);
        }
        changeActive(false);
        changeActive(true);

        section('Falhas comuns a qualquer requisicao');
        failure('GET', 'visualizar' + plural, user ? 'ativo, nome, email, perfil' : 'ativo, nome, tipo, campus, recursoId', 'parametro UUID/Boolean em formato invalido', null,
            'handleTypeMismatch', 'MethodArgumentTypeMismatchException', 400);
        failure('PUT', 'atualizar' + plural, 'id: UUID, request: ' + dto, 'AccessDeniedException no controller', null,
            'handleAccessDenied', 'AccessDeniedException', 403);
        failure('PUT', 'atualizar' + plural, 'id: UUID, request: ' + dto, 'save lanca DataIntegrityViolationException', function (p) {
            validChecks(p, true);
            var s = call(p.getTarget(), R, 'save', item);
            note('Excecao propagada, nao retorno normal.\nTransacao interrompida. Sem sucesso na interface.', y - 44, s);
        }, 'handleBusiness', 'DataIntegrityViolationException', 422);
        failure('GET', 'visualizar' + plural, user ? 'ativo, nome, email, perfil' : 'ativo, nome, tipo, campus, recursoId', 'outra Exception nao tratada especificamente', null,
            'handleUnexpected', 'Exception', 500);
        var networkStart = y - 20;
        y += 40;
        call(T, T, 'apiRequest', 'path: String, options: Object');
        display('exibir erro: resolveMessage(requestError)');
        note('fetch rejeita: Error, sem resposta HTTP.\ncatch da pagina/formulario chama setError.\nNao ha retorno de repository ou status HTTP.\nUma perda de resposta nao comprova rollback\nno servidor; nao mostrar sucesso na tela.', y - 70, T);
        fragment('break', 'requisicao falha sem resposta HTTP', networkStart, y + 25);
        y += 55;
        note('ApiErrorResponse: timestamp: OffsetDateTime,\nstatus: int, error/message: String,\nerrors: List<FieldValidationError> {field,message}.\nValidation: "Revise os campos enviados e tente novamente."\nUnexpected: "Ocorreu um erro inesperado."\nresolveMessage concatena errors[].message ou usa Error.message.\nFalha de rede nao tem resposta HTTP: fetch rejeita\ne o catch da tela exibe resolveMessage(requestError).\nAutenticacao HTTP 401 depende tambem dos filtros\nde seguranca; nao e retorno de repository.', y - 280, C);
        y = Math.max(y, noteBottom + 30);
        sections[sections.length - 1].end = y;
        for (i = 0; i < sections.length; i++) {
            fragment('opt', 'cenario escolhido: ' + sections[i].title, sections[i].start - 20,
                sections[i].end + 5, 10, 1890);
        }

        // Single-operand break/opt fragments are added after replies because
        // Astah 10.1 cannot create API return messages in multi-operand frames.
        // Inner frames first keeps containment consistent for nested paths.
        fragments.sort(function (a, b) { return (a.end - a.start) - (b.end - b.start); });
        for (i = 0; i < fragments.length; i++) {
            var f = fragments[i];
            var fp = ed.createCombinedFragment('', f.operator, new Point(f.left, f.start), f.width, f.end - f.start);
            fp.getModel().getInteractionOperands()[0].setGuard(f.guard);
            f.node = fp;
        }
        for (i = 0; i < notes.length; i++) {
            for (var ni = 0; ni < fragments.length; ni++) {
                var nf = fragments[ni];
                if (notes[i].y >= nf.start && notes[i].y <= nf.end && nf.width > 1500) {
                    ed.createNoteAnchor(notes[i].node, nf.node);
                    break;
                }
            }
        }
        for (i = 0; i < ll.length; i++) ll[i].setProperty('lifeline_length', String(y + 80));
        d.setDefinition('Revisado contra frontend/backend atual. Quatro participantes preservados. Cenarios independentes. ' +
            'Erros interrompem o cenario; sucesso nao ocorre apos falha. Editor de scripts e API oficial Astah 10.1.');
        print('CORRIGIDO: ' + d.getName() + ', altura ' + y + ', fragmentos ' + fragments.length);
    }

    tm.beginTransaction();
    try {
        for (var i = 0; i < diagrams.length; i++) {
            var name = String(diagrams[i].getName());
            build(diagrams[i], name === 'Sequence Diagram1' || name === 'Gerenciar Usuarios');
        }
        tm.endTransaction();
        astah.getViewManager().getDiagramViewManager().unselectAll();
        astah.getViewManager().getDiagramViewManager().closeAll();
        tm.beginTransaction();
        for (i = 0; i < diagrams.length; i++) diagrams[i].setName(diagramKinds[String(diagrams[i].getId())] ? 'Gerenciar Usu\u00e1rios' : 'Gerenciar Ambientes');
        tm.endTransaction();
        astah.saveAs(output);
        astah.validateProject();
        for (i = 0; i < diagrams.length; i++) print('IMAGEM: ' + diagrams[i].exportImage(root, 'png', 1.0));
        print('CONCLUIDO: ' + output);
    } catch (e) {
        print('ETAPA: ' + stage);
        print(String(e));
        var log = new (Java.type('java.io.PrintWriter'))(root + 'astah-tools/revisao.log');
        log.println('ETAPA: ' + stage);
        log.println(String(e));
        if (e.printStackTrace) e.printStackTrace(log);
        log.close();
        if (tm.isInTransaction()) tm.abortTransaction();
        throw e;
    }
})();
