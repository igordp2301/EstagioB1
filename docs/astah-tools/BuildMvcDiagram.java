import com.change_vision.jude.api.inf.project.*;
import com.change_vision.jude.api.inf.editor.*;
import com.change_vision.jude.api.inf.model.*;
import com.change_vision.jude.api.inf.presentation.*;
import com.sun.source.tree.*;
import java.nio.file.*;
import java.awt.geom.Point2D;
import java.util.*;

public class BuildMvcDiagram {
    static ProjectAccessor pa;
    static BasicModelEditor basic;
    static ClassDiagramEditor editor;
    static IPackage pack;
    static Map<String,IClass> models = new LinkedHashMap<>();
    static Map<String,INodePresentation> nodes = new LinkedHashMap<>();
    static Point2D p(double x,double y) { return new Point2D.Double(x,y); }
    static IClass model(String name,String stereo) throws Exception {
        IClass c=basic.createClass(pack,name); c.addStereotype(stereo); models.put(name,c); return c;
    }
    static INodePresentation box(String name,double x,double y,double w,double h) throws Exception {
        INodePresentation n=editor.createNodePresentation(models.get(name),p(x,y));
        n.setProperty(PresentationPropertyConstants.Key.NOTATION_TYPE,PresentationPropertyConstants.Value.NOTATION_TYPE_NORMAL);
        n.setProperty(PresentationPropertyConstants.Key.NAMESPACE_VISIBILITY,"none");
        n.setProperty(PresentationPropertyConstants.Key.AUTO_RESIZE,"false");
        n.setWidth(Math.max(w,n.getWidth())); n.setHeight(h); nodes.put(name,n); return n;
    }
    static double right(String name) { var n=nodes.get(name); return n.getLocation().getX()+n.getWidth(); }
    static double bottom(String name) { var n=nodes.get(name); return n.getLocation().getY()+n.getHeight(); }
    static void path(ILinkPresentation link,String from,Point2D... ps) throws Exception {
        var a=link.getSource(); var b=link.getTarget();
        Point2D al=p(a.getLocation().getX(),a.getLocation().getY()),bl=p(b.getLocation().getX(),b.getLocation().getY());
        if(!a.equals(nodes.get(from))) Collections.reverse(Arrays.asList(ps));
        link.setProperty(PresentationPropertyConstants.Key.LINE_SHAPE,PresentationPropertyConstants.Value.LINE_SHAPE_LINE_RIGHT_ANGLE);
        link.setAllPoints(ps); a.setLocation(al); b.setLocation(bl);
    }
    static void association(String from,String to,String label,String fm,String tm,boolean uuid,Point2D... ps) throws Exception {
        IAssociation a=basic.createAssociation(models.get(from),models.get(to),label,"","");
        for(IAttribute e:a.getMemberEnds()) {
            String m=e.getType().equals(models.get(from))?fm:tm;
            e.setMultiplicityStrings(new String[][]{m.split("\\.\\.")});
        }
        if(uuid) { a.addStereotype("referencia UUID"); a.setDefinition("Referencia logica por UUID/FK opcional; nao e navegacao JPA."); }
        path(editor.createLinkPresentation(a,nodes.get(from),nodes.get(to)),from,ps);
    }
    static void use(String from,String to,Point2D... ps) throws Exception {
        IDependency d=basic.createDependency(models.get(to),models.get(from),"");
        if(!d.getClient().equals(models.get(from))) throw new IllegalStateException("Dependencia invertida");
        path(editor.createLinkPresentation(d,nodes.get(from),nodes.get(to)),from,ps);
    }
    static String type(String text,String entity) {
        if(text.startsWith("ResponseEntity<")) text=text.substring(15,text.length()-1);
        text=text.replace("Void","void");
        if(text.equals("DisponibilidadeResponse")) return "boolean";
        if(text.equals("CancelarReservaRequest") || text.equals("ReprovarReservaRequest")) return "String";
        if(text.equals("AtribuirPerfilRequest")) return "UsuarioPerfil";
        return text.replace("Response","").replace("Request","");
    }
    static void control(String entity,String plural) throws Exception {
        String name="Controle"+plural;
        IClass c=model(name,"control");
        c.setDefinition("Classe de analise MVC. Representa "+entity+"Controller e sua coordenacao com "+entity+"Service. DTOs e ResponseEntity abstraidos para tipos de dominio; filtros agrupados. Nao e nova classe Java.");
        var source=BuildClassDiagram.declarations.get(entity+"Controller");
        for(MethodTree m:source.methods) {
            if(m.getReturnType()==null) continue;
            IOperation op=basic.createOperation(c,m.getName().toString(),type(m.getReturnType().toString(),entity));
            op.setVisibility("public");
            op.setDefinition("Operacao de "+entity+"Controller; assinatura de analise simplificada, sem transporte HTTP/DTO.");
            if(m.getParameters().size()>2) basic.createParameter(op,"filtros","String");
            else for(VariableTree v:m.getParameters()) {
                String original=v.getType().toString(), t=type(original,entity), n=v.getName().toString();
                if(original.equals("CancelarReservaRequest")) n="motivo";
                else if(original.equals("ReprovarReservaRequest")) n="justificativa";
                else if(original.equals("AtribuirPerfilRequest")) n="perfil";
                else if(original.endsWith("Request")) n="dados";
                basic.createParameter(op,n,t);
            }
        }
        IClass view=model("Tela"+plural,"boundary");
        view.setDefinition("Fronteira de analise correspondente a frontend/src/pages/"+plural+"Page.jsx; formularios do modulo agrupados. Nao e classe Java.");
    }
    public static void main(String[] args) throws Exception {
        BuildClassDiagram.parse(Path.of(args[0]));
        pa=ProjectAccessorFactory.getProjectAccessor();
        try {
            pa.create(); pa.getTransactionManager().beginTransaction();
            basic=pa.getModelEditorFactory().getBasicModelEditor(); editor=pa.getDiagramEditorFactory().getClassDiagramEditor();
            pack=basic.createPackage(pa.getProject(),"CentralDeReservas");
            pa.getProject().setName("Central de Reservas - MVC");
            List<String> entities=List.of("Usuario","Reserva","Ambiente","Recurso","Regra","ReservaHistorico","Notificacao");
            for(String name:entities) model(name,"entity");
            for(String name:entities) {
                IClass c=models.get(name);
                var d=BuildClassDiagram.declarations.get(name);
                c.setDefinition("Entidade do backend: "+d.source+". Atributos conforme fonte; metodos de persistencia e acessores omitidos nesta vista MVC.");
                for(VariableTree v:d.fields) { var a=basic.createAttribute(c,v.getName().toString(),v.getType().toString()); a.setVisibility("private"); }
            }
            control("Usuario","Usuarios"); control("Reserva","Reservas"); control("Ambiente","Ambientes");
            control("Recurso","Recursos"); control("Regra","Regras");
            IClassDiagram diagram=editor.createClassDiagram(pack,"Diagrama de Classes MVC"); editor.setDiagram(diagram);
            diagram.setDefinition("Vista de analise MVC dos cinco casos de uso: boundary/control/entity. Controles representam controller + service. Tipos de transporte e infraestrutura omitidos intencionalmente.");
            box("TelaUsuarios",160,40,220,70); box("ControleUsuarios",60,180,630,260); box("Usuario",120,580,420,340);
            box("TelaReservas",1120,40,220,70); box("ControleReservas",970,180,650,250); box("Reserva",1090,580,460,360);
            box("TelaAmbientes",2100,40,220,70); box("ControleAmbientes",1920,180,680,260); box("Ambiente",2090,580,430,290);
            box("TelaRecursos",2400,1550,220,70); box("ControleRecursos",2230,1270,600,220); box("Recurso",2330,1040,350,130);
            box("TelaRegras",1450,1610,220,70); box("ControleRegras",1220,1350,630,220); box("Regra",1350,1040,430,250);
            box("ReservaHistorico",600,1130,390,190); box("Notificacao",60,1130,420,320);
            editor.createNote("VISTA MVC DE ANALISE\nControles = controller + service, como nos diagramas de sequencia.\nTelas representam as paginas React. DTOs/HTTP/infraestrutura omitidos.\nFiltros agrupados; enums mantidos como tipos dos atributos.\n<<referencia UUID>> indica vinculo por ID, nao navegacao JPA.",p(650,1620));
            pa.getTransactionManager().endTransaction(); pa.getTransactionManager().beginTransaction();
            use("TelaUsuarios","ControleUsuarios",p(270,110),p(270,180));
            use("ControleUsuarios","Usuario",p(340,440),p(340,580));
            use("TelaReservas","ControleReservas",p(1230,110),p(1230,180));
            use("ControleReservas","Reserva",p(1330,430),p(1330,580));
            use("TelaAmbientes","ControleAmbientes",p(2210,110),p(2210,180));
            use("ControleAmbientes","Ambiente",p(2310,440),p(2310,580));
            use("TelaRecursos","ControleRecursos",p(2510,1550),p(2510,bottom("ControleRecursos")));
            use("ControleRecursos","Recurso",p(2510,1270),p(2510,bottom("Recurso")));
            use("TelaRegras","ControleRegras",p(1560,1610),p(1560,bottom("ControleRegras")));
            use("ControleRegras","Regra",p(1560,1350),p(1560,bottom("Regra")));
            association("Reserva","Usuario","solicitante","0..*","1",false,p(1090,660),p(right("Usuario"),660));
            association("Reserva","Usuario","aprovador","0..*","0..1",false,p(1090,790),p(right("Usuario"),790));
            association("Reserva","Ambiente","ambiente","0..*","1",false,p(right("Reserva"),710),p(2090,710));
            association("Ambiente","Recurso","recursos","0..*","0..*",false,p(2450,bottom("Ambiente")),p(2450,1040));
            association("Regra","Ambiente","ambiente","0..*","1",false,p(right("Regra"),1110),p(1900,1110),p(1900,820),p(2090,820));
            association("ReservaHistorico","Reserva","reservaId","0..*","0..1",true,p(820,1130),p(820,1020),p(1180,1020),p(1180,bottom("Reserva")));
            association("ReservaHistorico","Usuario","usuarioId","0..*","0..1",true,p(700,1130),p(700,980),p(450,980),p(450,bottom("Usuario")));
            association("Notificacao","Usuario","destinatarioUsuarioId","0..*","0..1",true,p(280,1130),p(280,bottom("Usuario")));
            association("Notificacao","Reserva","reservaId","0..*","0..1",true,p(right("Notificacao"),1400),p(1050,1400),p(1050,990),p(1410,990),p(1410,bottom("Reserva")));
            pa.getTransactionManager().endTransaction(); pa.saveAs(args[1]); pa.close(); pa.open(args[1]);
            var ds=pa.findElements(IClassDiagram.class);
            if(ds.length!=1) throw new IllegalStateException("Mais de um diagrama");
            List<INodePresentation> shapes=new ArrayList<>();
            for(IPresentation pr:((IClassDiagram)ds[0]).getPresentations()) if(pr instanceof INodePresentation n && pr.getModel() instanceof IClass) shapes.add(n);
            if(shapes.size()!=17) throw new IllegalStateException("Quantidade de classes divergente");
            for(int i=0;i<shapes.size();i++) for(int j=i+1;j<shapes.size();j++) if(shapes.get(i).getRectangle().intersects(shapes.get(j).getRectangle())) throw new IllegalStateException("Sobreposicao: "+shapes.get(i).getLabel()+" / "+shapes.get(j).getLabel());
            System.out.println("VERIFICADO: 1 diagrama MVC, 5 telas, 5 controles, 7 entidades, sem sobreposicoes.");
            System.out.println("SALVO: "+args[1]);
        } catch(Throwable ex) { ex.printStackTrace(System.out); System.exit(1); }
        finally { pa.close(); }
        System.exit(0);
    }
}
