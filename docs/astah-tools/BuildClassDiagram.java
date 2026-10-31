import com.change_vision.jude.api.inf.project.*;
import com.change_vision.jude.api.inf.editor.*;
import com.change_vision.jude.api.inf.model.*;
import com.change_vision.jude.api.inf.presentation.*;
import com.sun.source.tree.*;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreeScanner;
import javax.tools.*;
import javax.lang.model.element.Modifier;
import java.awt.geom.Point2D;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

// Parse declarations with the JDK parser, then build native UML through Astah's API.
public class BuildClassDiagram {
    static final Map<String, Decl> declarations = new LinkedHashMap<>();
    static final Map<String, IClass> classes = new LinkedHashMap<>();
    static final Map<String, IPackage> packages = new LinkedHashMap<>();
    static final List<IClassDiagram> diagrams = new ArrayList<>();
    static final Map<String, IDependency> dependencies = new LinkedHashMap<>();
    static final String NS = "com.userscrud.crud_user";
    static ProjectAccessor pa;
    static BasicModelEditor basic;
    static ClassDiagramEditor editor;
    static IPackage root;

    static class Decl {
        String name, group, source;
        ClassTree tree;
        List<VariableTree> fields = new ArrayList<>();
        List<MethodTree> methods = new ArrayList<>();
        List<String> literals = new ArrayList<>();
        Set<String> refs = new LinkedHashSet<>();
    }

    static void parse(Path sources) throws Exception {
        List<File> files;
        try (var paths = Files.walk(sources)) {
            files = paths.filter(p -> p.toString().endsWith(".java")).sorted().map(Path::toFile).toList();
        }
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        try (StandardJavaFileManager fm = compiler.getStandardFileManager(null, null, StandardCharsets.UTF_8)) {
            JavacTask task = (JavacTask) compiler.getTask(null, fm, null,
                    List.of("-proc:none"), null, fm.getJavaFileObjectsFromFiles(files));
            for (CompilationUnitTree unit : task.parse()) {
                String pkg = unit.getPackageName().toString();
                for (Tree member : unit.getTypeDecls()) if (member instanceof ClassTree ct) {
                    Decl d = new Decl();
                    d.tree = ct;
                    d.name = ct.getSimpleName().toString();
                    d.group = pkg.equals(NS) ? "application" : pkg.substring(NS.length() + 1);
                    d.source = sources.relativize(Path.of(unit.getSourceFile().toUri())).toString();
                    for (Tree item : ct.getMembers()) {
                        if (item instanceof VariableTree v) {
                            if (ct.getKind() == Tree.Kind.ENUM && v.getInitializer() instanceof NewClassTree)
                                d.literals.add(v.getName().toString());
                            else d.fields.add(v);
                        } else if (item instanceof MethodTree m) d.methods.add(m);
                    }
                    declarations.put(d.name, d);
                }
            }
        }
        for (Decl d : declarations.values()) {
            TreeScanner<Void, Void> scanner = new TreeScanner<>() {
                public Void visitIdentifier(IdentifierTree t, Void ignored) {
                    String name = t.getName().toString();
                    if (declarations.containsKey(name) && !name.equals(d.name)) d.refs.add(name);
                    return super.visitIdentifier(t, ignored);
                }
            };
            for (VariableTree field : d.fields) scanner.scan(field.getType(), null);
            for (MethodTree m : d.methods) {
                scanner.scan(m.getReturnType(), null);
                for (VariableTree p : m.getParameters()) scanner.scan(p.getType(), null);
                for (ExpressionTree thrown : m.getThrows()) scanner.scan(thrown, null);
            }
            scanner.scan(d.tree.getExtendsClause(), null);
            for (Tree t : d.tree.getImplementsClause()) scanner.scan(t, null);
        }
    }

    static String visibility(Set<Modifier> flags, boolean implicitPublic) {
        if (flags.contains(Modifier.PRIVATE)) return "private";
        if (flags.contains(Modifier.PROTECTED)) return "protected";
        return flags.contains(Modifier.PUBLIC) || implicitPublic ? "public" : "package";
    }

    static IPackage pack(String group) throws Exception {
        if (packages.containsKey(group)) return packages.get(group);
        int dot = group.lastIndexOf('.');
        IPackage parent = dot < 0 ? root : pack(group.substring(0, dot));
        IPackage p = basic.createPackage(parent, dot < 0 ? group : group.substring(dot + 1));
        packages.put(group, p);
        return p;
    }

    static void buildModel() throws Exception {
        for (Decl d : declarations.values()) {
            IClass c;
            if (d.tree.getKind() == Tree.Kind.ENUM) c = basic.createEnumeration(pack(d.group), d.name);
            else if (d.tree.getKind() == Tree.Kind.INTERFACE) c = basic.createInterface(pack(d.group), d.name);
            else c = basic.createClass(pack(d.group), d.name);
            String stereo = switch (d.group) {
                case "entity" -> d.tree.getKind() == Tree.Kind.ENUM ? "" : "entity";
                case "service" -> "service";
                case "repository" -> "repository";
                case "controller" -> "controller";
                case "dto.request" -> "request";
                case "dto.response" -> "response";
                default -> d.tree.getKind() == Tree.Kind.RECORD ? "record" : "";
            };
            if (!stereo.isEmpty()) c.addStereotype(stereo);
            if (d.tree.getKind() == Tree.Kind.RECORD && !stereo.equals("record")) c.addStereotype("record");
            String heritage = "";
            if (d.tree.getExtendsClause() != null) heritage += "\nExtends: " + d.tree.getExtendsClause();
            if (!d.tree.getImplementsClause().isEmpty()) heritage += "\nImplements/extends: " + d.tree.getImplementsClause();
            c.setDefinition("Fonte: backend/src/main/java/" + d.source + "\n" + d.tree.getModifiers() + heritage
                + "\nDeclaracoes reais do codigo. Getters/setters/builder Lombok e acessores record implicitos nao repetidos.");
            classes.put(d.name, c);
        }
        for (Decl d : declarations.values()) {
            IClass c = classes.get(d.name);
            for (String literal : d.literals) {
                // Astah 10.1 has no literal compartment in its presentation API.
                // Java enum constants are also public static final fields.
                IAttribute constant = basic.createAttribute(c, literal, c);
                constant.setVisibility("public");
                constant.setStatic(true);
                constant.setChangeable(false);
                constant.setDefinition("Constante enum Java; representacao visivel compativel com Astah 10.1.");
            }
            for (VariableTree v : d.fields) {
                String type = v.getType().toString();
                IAttribute a = classes.containsKey(type)
                    ? basic.createAttribute(c, v.getName().toString(), classes.get(type))
                    : basic.createAttribute(c, v.getName().toString(), type);
                a.setVisibility(visibility(v.getModifiers().getFlags(), d.tree.getKind() == Tree.Kind.INTERFACE));
                a.setStatic(v.getModifiers().getFlags().contains(Modifier.STATIC));
                a.setChangeable(!v.getModifiers().getFlags().contains(Modifier.FINAL));
                a.setDefinition(v.getModifiers().toString());
            }
            for (MethodTree m : d.methods) {
                String name = m.getReturnType() == null ? d.name : m.getName().toString();
                String result = m.getReturnType() == null ? "" : m.getReturnType().toString();
                IOperation op = classes.containsKey(result)
                    ? basic.createOperation(c, name, classes.get(result)) : basic.createOperation(c, name, result);
                op.setVisibility(visibility(m.getModifiers().getFlags(), d.tree.getKind() == Tree.Kind.INTERFACE));
                op.setStatic(m.getModifiers().getFlags().contains(Modifier.STATIC));
                op.setDefinition(m.getModifiers().toString());
                if (m.getReturnType() == null) op.addStereotype("create");
                for (VariableTree parameter : m.getParameters()) {
                    String type = parameter.getType().toString();
                    if (classes.containsKey(type)) basic.createParameter(op, parameter.getName().toString(), classes.get(type));
                    else basic.createParameter(op, parameter.getName().toString(), type);
                }
            }
            for (String target : d.refs) {
                IDependency dep = basic.createDependency(classes.get(target), c, "");
                if (!dep.getClient().equals(c)) {
                    basic.delete(dep);
                    dep = basic.createDependency(c, classes.get(target), "");
                }
                if (!dep.getClient().equals(c) || !dep.getSupplier().equals(classes.get(target)))
                    throw new IllegalStateException("Sens de dependance incorrect: " + d.name + ">" + target);
                dependencies.put(d.name + ">" + target, dep);
            }
        }
    }

    static IClassDiagram diagram(String name, String definition) throws Exception {
        IClassDiagram d = editor.createClassDiagram(root, name);
        d.setDefinition(definition);
        editor.setDiagram(d);
        diagrams.add(d);
        return d;
    }

    static INodePresentation node(String name, double x, double y, double width, boolean compact) throws Exception {
        INodePresentation n = editor.createNodePresentation(classes.get(name), new Point2D.Double(x, y));
        n.setProperty(PresentationPropertyConstants.Key.NOTATION_TYPE, PresentationPropertyConstants.Value.NOTATION_TYPE_NORMAL);
        n.setProperty(PresentationPropertyConstants.Key.NAMESPACE_VISIBILITY, "none");
        n.setProperty(PresentationPropertyConstants.Key.PRIVATE_OPERATION, "false");
        n.setProperty(PresentationPropertyConstants.Key.ATTRIBUTE_COMPARTMENT_VISIBILITY, "true");
        n.setProperty(PresentationPropertyConstants.Key.OPERATION_COMPARTMENT_VISIBILITY, "true");
        if (!declarations.get(name).literals.isEmpty())
            n.setProperty(PresentationPropertyConstants.Key.ATTRIBUTE_TYPE_VISIBILITY, "false");
        if (compact) {
            n.setProperty(PresentationPropertyConstants.Key.ATTRIBUTE_COMPARTMENT_VISIBILITY, "false");
            n.setProperty(PresentationPropertyConstants.Key.OPERATION_COMPARTMENT_VISIBILITY, "false");
        }
        Decl d = declarations.get(name);
        long operations = d.methods.stream().filter(m -> !m.getModifiers().getFlags().contains(Modifier.PRIVATE)).count();
        n.setProperty(PresentationPropertyConstants.Key.AUTO_RESIZE, "false");
        n.setWidth(compact ? width : Math.max(width, n.getWidth()));
        n.setHeight(compact ? 65 : Math.max(100, 70 + 20 * (d.fields.size() + d.literals.size() + operations)));
        return n;
    }

    static void note(String text, double x, double y) throws Exception {
        INodePresentation n = editor.createNote(text, new Point2D.Double(x, y));
    }

    static Point2D point(double x, double y) { return new Point2D.Double(x, y); }
    static double right(INodePresentation n) { return n.getLocation().getX() + n.getWidth(); }
    static double bottom(INodePresentation n) { return n.getLocation().getY() + n.getHeight(); }

    static void route(ILinkPresentation link, INodePresentation source, Point2D... points) throws Exception {
        Point2D s = link.getSource().getLocation(), t = link.getTarget().getLocation();
        Point2D sourceLocation = point(s.getX(), s.getY());
        Point2D targetLocation = point(t.getX(), t.getY());
        if (!link.getSource().equals(source)) {
            for (int i = 0, j = points.length - 1; i < j; i++, j--) {
                Point2D p = points[i]; points[i] = points[j]; points[j] = p;
            }
        }
        link.setAllPoints(points);
        // Endpoint editing can move classifiers in Astah; keep the intended grid.
        link.getSource().setLocation(sourceLocation);
        link.getTarget().setLocation(targetLocation);
    }

    static void association(Map<String, INodePresentation> nodes, String from, String to,
            String name, String fromMult, String toMult, boolean idReference, Point2D... points) throws Exception {
        IAssociation a = basic.createAssociation(classes.get(from), classes.get(to), name, "", "");
        for (IAttribute end : a.getMemberEnds()) {
            String multiplicity = end.getType().equals(classes.get(from)) ? fromMult : toMult;
            String[] range = multiplicity.split("\\.\\.");
            end.setMultiplicityStrings(new String[][]{range.length == 1 ? new String[]{range[0]} : range});
        }
        if (idReference) {
            a.addStereotype("referencia UUID");
            a.setDefinition("Vinculo logico por UUID/FK nas migrations; nao e atributo JPA @ManyToOne. FK nullable.");
        } else a.setDefinition("Relacionamento presente na entidade JPA; multiplicidades conforme codigo, migrations e regras do service.");
        ILinkPresentation link = editor.createLinkPresentation(a, nodes.get(from), nodes.get(to));
        link.setProperty(PresentationPropertyConstants.Key.LINE_SHAPE, PresentationPropertyConstants.Value.LINE_SHAPE_LINE_RIGHT_ANGLE);
        route(link, nodes.get(from), points);
    }

    static void domain() throws Exception {
        diagram("01 - Dominio completo", "Diagrama principal atualizado em 08/10/2026. Entidades Java, enums, associacoes e multiplicidades. Nao representa classes inexistentes no backend.");
        Map<String, INodePresentation> n = new LinkedHashMap<>();
        n.put("Usuario", node("Usuario", 80, 350, 345, false));
        n.put("Reserva", node("Reserva", 710, 350, 390, false));
        n.put("Ambiente", node("Ambiente", 1390, 350, 345, false));
        n.put("Recurso", node("Recurso", 1900, 350, 300, false));
        n.put("ReservaHistorico", node("ReservaHistorico", 80, 1040, 345, false));
        n.put("Notificacao", node("Notificacao", 710, 1040, 390, false));
        n.put("Regra", node("Regra", 1390, 1040, 345, false));
        node("UsuarioPerfil", 80, 50, 260, false);
        node("UsuarioEstado", 430, 50, 330, false);
        node("ReservaStatus", 870, 50, 280, false);
        node("AmbienteEstado", 1390, 50, 345, false);
        node("RegraTipo", 1900, 1040, 300, false);
        association(n, "Reserva", "Usuario", "solicitante", "0..*", "1", false,
                point(710, 440), point(right(n.get("Usuario")), 440));
        association(n, "Reserva", "Usuario", "aprovador", "0..*", "0..1", false,
                point(710, 550), point(right(n.get("Usuario")), 550));
        association(n, "Reserva", "Ambiente", "ambiente", "0..*", "1", false,
                point(right(n.get("Reserva")), 520), point(1390, 520));
        association(n, "Ambiente", "Recurso", "recursos", "0..*", "0..*", false,
                point(right(n.get("Ambiente")), 425), point(1900, 425));
        association(n, "Regra", "Ambiente", "ambiente", "0..*", "1", false,
                point(1545, 1040), point(1545, bottom(n.get("Ambiente"))));
        association(n, "ReservaHistorico", "Usuario", "usuarioId", "0..*", "0..1", true,
                point(250, 1040), point(250, bottom(n.get("Usuario"))));
        association(n, "ReservaHistorico", "Reserva", "reservaId", "0..*", "0..1", true,
                point(right(n.get("ReservaHistorico")), 1120), point(535, 1120), point(535, 875), point(800, 875), point(800, bottom(n.get("Reserva"))));
        association(n, "Notificacao", "Reserva", "reservaId", "0..*", "0..1", true,
                point(940, 1040), point(940, bottom(n.get("Reserva"))));
        association(n, "Notificacao", "Usuario", "destinatarioUsuarioId", "0..*", "0..1", true,
                point(850, bottom(n.get("Notificacao"))), point(850, 1480), point(-150, 1480), point(-150, 580), point(80, 580));
        note("MODELO ATUAL\nPerfil e UsuarioPerfil (enum), nao uma classe Perfil.\nAmbiente.recursos: Set<Recurso>; N:N pela tabela ambiente_recurso.\nAmbienteRecurso e tabela de juncao, nao classe Java.\nDatas: OffsetDateTime. Metodos de negocio ficam nos services.\nGetters/setters/builder Lombok omitidos para leitura.", 1140, 1410);
        note("MULTIPLICIDADES\nReserva exige 1 solicitante e 1 ambiente; aprovador e opcional.\nReferencias UUID em historico/notificacao usam FK nullable: 0..1.\nNa criacao normal do historico, service informa usuario e reserva.\n<<referencia UUID>>: vinculo por ID, nao navegacao JPA.\nEstado/status/perfil/tipo usam os enums mostrados acima.", 80, 1570);
    }

    static String methodLine(Decl d, MethodTree m) {
        String name = m.getReturnType() == null ? d.name : m.getName().toString();
        String params = m.getParameters().stream().map(p -> p.getName() + " : " + p.getType()).collect(Collectors.joining(", "));
        return name + "(" + params + ")" + (m.getReturnType() == null ? "" : " : " + m.getReturnType());
    }

    static void details(String group, String title, int columns) throws Exception {
        List<Decl> list = declarations.values().stream().filter(d -> d.group.equals(group)).toList();
        if (list.isEmpty()) return;
        diagram(title, "Declaracoes completas da camada " + group + ". Dependencias internas modeladas no projeto; o resumo estrutural esta na visao de arquitetura. Metodos privados ocultos na apresentacao, preservados no modelo.");
        double y = 100;
        for (int start = 0; start < list.size(); start += columns) {
            double x = 60, maxBottom = y;
            for (int i = start; i < Math.min(list.size(), start + columns); i++) {
                Decl d = list.get(i);
                int longest = d.name.length();
                for (VariableTree v : d.fields) longest = Math.max(longest, (v.getName() + " : " + v.getType()).length());
                for (MethodTree m : d.methods) if (!m.getModifiers().getFlags().contains(Modifier.PRIVATE))
                    longest = Math.max(longest, methodLine(d, m).length());
                double width = Math.max(360, longest * 7.5 + 60);
                INodePresentation p = node(d.name, x, y, width, false);
                maxBottom = Math.max(maxBottom, bottom(p));
                x = right(p) + 100;
            }
            y = maxBottom + 110;
        }
        note("Fonte: backend/src/main/java/com/userscrud/crud_user/" + group.replace('.', '/')
            + "\nAssinaturas e atributos reais. Visibilidade UML preservada.\nConstrutores explicitos marcados <<create>>; codigo gerado por Lombok/records nao repetido.\nOperacoes herdadas de bibliotecas externas nao sao redefinidas no modelo.\nHeranca/implements externa registrada na definicao de cada classe/interface.", 60, y);
    }

    static void architecture() throws Exception {
        diagram("10 - Arquitetura e dependencias", "Resumo das dependencias injetadas entre controladores, servicos e repositorios, e dos tipos persistidos. DTOs, enums, seguranca e configuracao detalhados nas outras visoes. Caixas reutilizam os mesmos elementos do modelo.");
        Map<String, INodePresentation> nodes = new LinkedHashMap<>();
        String[][] groups = {{"controller"}, {"service"}, {"repository"}, {"entity"}};
        double[] xs = {60, 540, 1020, 1500};
        List<String> modules = List.of("Ambiente", "Auth", "Notificacao", "Recurso", "Regra", "Reserva", "ReservaHistorico", "Usuario");
        for (int col = 0; col < groups.length; col++) {
            Set<String> included = new HashSet<>(Arrays.asList(groups[col]));
            note(String.join(" / ", groups[col]), xs[col], 50);
            for (Decl d : declarations.values()) if (included.contains(d.group) && d.literals.isEmpty()) {
                String module = d.name.replaceAll("(Controller|Service|Repository)$", "");
                int row = modules.indexOf(module);
                if (row < 0) continue;
                double y = 140 + row * 200;
                INodePresentation p = node(d.name, xs[col], y, 305, true);
                nodes.put(d.name, p);
            }
        }
        for (var entry : dependencies.entrySet()) {
            String[] pair = entry.getKey().split(">");
            INodePresentation a = nodes.get(pair[0]), b = nodes.get(pair[1]);
            if (a == null || b == null) continue;
            Decl source = declarations.get(pair[0]);
            boolean injected = source.fields.stream().anyMatch(f -> f.getType().toString().equals(pair[1]));
            if (!injected && !source.group.equals("repository")) continue;
            if (Math.abs(a.getLocation().getY() - b.getLocation().getY()) >= 1) continue;
            ILinkPresentation link = editor.createLinkPresentation(entry.getValue(), a, b);
            link.setProperty(PresentationPropertyConstants.Key.LINE_SHAPE, PresentationPropertyConstants.Value.LINE_SHAPE_LINE_RIGHT_ANGLE);
        }
        for (var entry : nodes.entrySet()) {
            Decl d = declarations.get(entry.getKey());
            String module = d.name.replaceAll("(Controller|Service|Repository)$", "");
            int col = List.of("controller", "service", "repository", "entity").indexOf(d.group);
            entry.getValue().setLocation(point(xs[col], 140 + modules.indexOf(module) * 200));
        }
        note("Dependencia tracejada aponta do consumidor para o tipo utilizado.\nController -> Service -> Repository -> Entidade.\nEsta visao resume o fluxo de cada modulo. Dependencias cruzadas\npermanecem no modelo e nos atributos das visoes detalhadas.\nFrameworks/JDK sao externos; nao sao classes de dominio.", 60, 1830);
    }

    static void verify(Path output) throws Exception {
        pa.close();
        pa.open(new FileInputStream(output.toFile()));
        Map<String, IClass> loaded = new HashMap<>();
        for (INamedElement e : pa.findElements(IClass.class)) loaded.put(e.getName(), (IClass)e);
        for (Decl d : declarations.values()) {
            IClass c = loaded.get(d.name);
            if (c == null) throw new IllegalStateException("Classe ausente: " + d.name);
            for (VariableTree v : d.fields) {
                boolean found = Arrays.stream(c.getAttributes()).anyMatch(a -> a.getName().equals(v.getName().toString()));
                if (!found) throw new IllegalStateException("Atributo ausente: " + d.name + "." + v.getName());
            }
            if (c.getOperations().length != d.methods.size()) throw new IllegalStateException("Operacoes divergentes: " + d.name);
            if (!d.literals.isEmpty()) {
                for (String literal : d.literals)
                    if (Arrays.stream(c.getAttributes()).noneMatch(a -> a.getName().equals(literal) && a.isStatic()))
                        throw new IllegalStateException("Constante enum ausente: " + d.name + "." + literal);
            }
        }
        int count = pa.findElements(IClassDiagram.class).length;
        if (count != diagrams.size()) throw new IllegalStateException("Diagramas divergentes");
        System.out.println("VERIFICADO: " + declarations.size() + " tipos-fonte, " + count + " diagramas; atributos, operacoes e enums completos.");
        for (INamedElement e : pa.findElements(IClassDiagram.class)) {
            IClassDiagram d = (IClassDiagram)e;
            List<INodePresentation> shapes = new ArrayList<>();
            for (IPresentation p : d.getPresentations()) if (p instanceof INodePresentation node && p.getModel() instanceof IClass) shapes.add(node);
            for (int i = 0; i < shapes.size(); i++) for (int j = i + 1; j < shapes.size(); j++)
                if (shapes.get(i).getRectangle().intersects(shapes.get(j).getRectangle()))
                    throw new IllegalStateException("Caixas sobrepostas: " + d.getName() + "/" + shapes.get(i).getLabel() + shapes.get(i).getRectangle() + "/" + shapes.get(j).getLabel() + shapes.get(j).getRectangle());
        }
        System.out.println("VERIFICADO: nenhuma sobreposicao de caixas de classes.");
    }

    static void finalLayout() throws Exception {
        // Astah computes minimum text widths only after the initial transaction.
        pa.getTransactionManager().beginTransaction();
        for (IClassDiagram d : diagrams) {
            if (d.getName().startsWith("01")) continue;
            editor.setDiagram(d);
            List<INodePresentation> nodes = new ArrayList<>();
            List<INodePresentation> notes = new ArrayList<>();
            for (IPresentation p : d.getPresentations()) if (p instanceof INodePresentation n) {
                if (p.getModel() instanceof IClass) nodes.add(n);
                else if (p.getType().equals("Note")) notes.add(n);
            }
            if (d.getName().startsWith("10")) {
                List<String> modules = List.of("Ambiente", "Auth", "Notificacao", "Recurso", "Regra", "Reserva", "ReservaHistorico", "Usuario");
                for (INodePresentation n : nodes) {
                    String name = ((IClass)n.getModel()).getName();
                    Decl decl = declarations.get(name);
                    int col = List.of("controller", "service", "repository", "entity").indexOf(decl.group);
                    String module = name.replaceAll("(Controller|Service|Repository)$", "");
                    n.setLocation(point(60 + 480 * col, 140 + modules.indexOf(module) * 200));
                }
                continue;
            }
            nodes.sort(Comparator.comparing(n -> ((IClass)n.getModel()).getName()));
            int columns = d.getName().startsWith("05") || d.getName().startsWith("06") ? 3 : 2;
            double y = 100;
            for (int i = 0; i < nodes.size(); i += columns) {
                double x = 60, height = 0;
                for (int j = i; j < Math.min(nodes.size(), i + columns); j++) {
                    INodePresentation n = nodes.get(j);
                    n.setLocation(point(x, y));
                    x += n.getWidth() + 100;
                    height = Math.max(height, n.getHeight());
                }
                y += height + 110;
            }
            for (INodePresentation n : notes) n.setLocation(point(60, y));
        }
        pa.getTransactionManager().endTransaction();
    }

    static void unified() throws Exception {
        domain();
        IClassDiagram diagram = diagrams.get(0);
        diagram.setName("Diagrama de Classes Completo");
        diagram.setDefinition("Vista unica: todos os 64 tipos do backend, atributos, operacoes e relacionamentos. Atualizado em 08/10/2026.");
        double y = 1900;
        for (String group : List.of("controller", "service", "repository", "dto.request", "dto.response", "security", "exception", "config", "application")) {
            note(group, 80, y);
            y += 90;
            List<Decl> list = declarations.values().stream().filter(d -> d.group.equals(group)).toList();
            for (int i = 0; i < list.size(); i += 6) {
                double x = 80, height = 0;
                for (int j = i; j < Math.min(i + 6, list.size()); j++) {
                    Decl d = list.get(j);
                    int longest = d.name.length();
                    for (VariableTree v : d.fields) longest = Math.max(longest, (v.getName() + " : " + v.getType()).length());
                    for (MethodTree m : d.methods) longest = Math.max(longest, methodLine(d, m).length());
                    INodePresentation p = node(d.name, x, y, Math.max(360, longest * 7.5 + 60), false);
                    p.setProperty(PresentationPropertyConstants.Key.PRIVATE_OPERATION, "true");
                    p.setHeight(Math.max(p.getHeight(), 70 + 20 * (d.fields.size() + d.methods.size())));
                    x += p.getWidth() + 220;
                    height = Math.max(height, p.getHeight());
                }
                y += height + 200;
            }
            y += 180;
        }
        pa.getTransactionManager().endTransaction();
        pa.getTransactionManager().beginTransaction();
        editor.setDiagram(diagram);
        Map<String, INodePresentation> nodes = new LinkedHashMap<>();
        double next = 1900;
        for (IPresentation p : diagram.getPresentations()) if (p instanceof INodePresentation n && p.getModel() instanceof IClass c)
            nodes.put(c.getName(), n);
        for (String group : List.of("controller", "service", "repository", "dto.request", "dto.response", "security", "exception", "config", "application")) {
            List<Decl> list = declarations.values().stream().filter(d -> d.group.equals(group)).toList();
            for (IPresentation p : diagram.getPresentations()) if (p instanceof INodePresentation n && p.getType().equals("Note") && n.getLabel().equals(group)) n.setLocation(point(80, next));
            next += 90;
            for (int i = 0; i < list.size(); i += 6) {
                double x = 80, height = 0;
                for (int j = i; j < Math.min(i + 6, list.size()); j++) {
                    INodePresentation n = nodes.get(list.get(j).name);
                    n.setLocation(point(x, next));
                    x += n.getWidth() + 220;
                    height = Math.max(height, n.getHeight());
                }
                next += height + 200;
            }
            next += 180;
        }
        // Every internal signature reference is visible in this single diagram.
        int lane = 0;
        double edge = nodes.values().stream().mapToDouble(BuildClassDiagram::right).max().orElse(2200) + 160;
        for (var entry : dependencies.entrySet()) {
            String[] pair = entry.getKey().split(">");
            Decl d = declarations.get(pair[0]);
            if (d.group.equals("entity") && declarations.get(pair[1]).group.equals("entity") && declarations.get(pair[1]).literals.isEmpty()) continue;
            INodePresentation a = nodes.get(pair[0]), b = nodes.get(pair[1]);
            ILinkPresentation link = editor.createLinkPresentation(entry.getValue(), a, b);
            link.setProperty(PresentationPropertyConstants.Key.LINE_SHAPE, PresentationPropertyConstants.Value.LINE_SHAPE_LINE_RIGHT_ANGLE);
            int slot = lane++ % 12;
            double channel = edge + slot * 18;
            double ay = a.getLocation().getY() + a.getHeight()/2;
            double by = b.getLocation().getY() + b.getHeight()/2;
            double ag = right(a) + 35 + slot * 9;
            double bg = right(b) + 35 + slot * 9;
            double ar = a.getLocation().getY() - 35 - slot * 10;
            double br = b.getLocation().getY() - 35 - slot * 10;
            route(link, a, point(right(a), ay), point(ag, ay), point(ag, ar), point(channel, ar),
                point(channel, br), point(bg, br), point(bg, by), point(right(b), by));
        }
    }

    public static void main(String[] args) throws Exception {
        Path source = Path.of(args[0]), output = Path.of(args[1]);
        parse(source);
        pa = ProjectAccessorFactory.getProjectAccessor();
        try {
            pa.create();
            pa.getTransactionManager().beginTransaction();
            basic = pa.getModelEditorFactory().getBasicModelEditor();
            editor = pa.getDiagramEditorFactory().getClassDiagramEditor();
            pa.getProject().setName("Central de Reservas - Classes atualizadas");
            root = basic.createPackage(pa.getProject(), "CentralDeReservas");
            buildModel();
            if (args.length > 2 && args[2].equals("single")) {
                unified();
            } else {
            domain();
            details("service", "02 - Servicos de negocio", 2);
            details("repository", "03 - Repositorios", 2);
            details("controller", "04 - Controladores REST", 2);
            details("dto.request", "05 - DTOs de entrada", 3);
            details("dto.response", "06 - DTOs de saida", 3);
            details("security", "07 - Seguranca e autenticacao", 2);
            details("exception", "08 - Excecoes e respostas de erro", 2);
            details("config", "09 - Configuracao", 2);
            details("application", "11 - Inicializacao", 1);
            architecture();
            }
            pa.getTransactionManager().endTransaction();
            if (args.length <= 2 || !args[2].equals("single")) finalLayout();
            pa.saveAs(output.toString());
            verify(output);
            System.out.println("SALVO: " + output);
        } catch (Throwable error) {
            error.printStackTrace(System.out);
            System.exit(1);
        } finally { pa.close(); }
        System.exit(0);
    }
}
