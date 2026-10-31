import com.change_vision.jude.api.inf.project.*;
import com.change_vision.jude.api.inf.editor.*;
import com.change_vision.jude.api.inf.model.*;
import com.change_vision.jude.api.inf.presentation.*;
import com.sun.source.tree.*;
import javax.lang.model.element.Modifier;
import java.awt.geom.Point2D;
import java.nio.file.*;
import java.util.*;

/** Five use-case modules: real controllers/services and the complete entity model. */
public class BuildControllerServiceDiagram {
 static final List<String> MODULES=List.of("Usuario","Reserva","Ambiente","Recurso","Regra");
 static final List<String> ENTITIES=List.of("Usuario","Reserva","Ambiente","Recurso","Regra","ReservaHistorico","Notificacao");
 static final Map<String,List<String>> MAIN=Map.of(
  "UsuarioService",List.of("visualizarUsuarios","cadastrarUsuarios","findById","atualizarUsuarios","inativarUsuario","ativarUsuario","atribuirPerfil","removerPerfil"),
  "ReservaService",List.of("listarReservas","visualizarReserva","solicitarReserva","editarReserva","cancelarReserva","aprovarReserva","reprovarReserva"),
  "AmbienteService",List.of("visualizarAmbientes","cadastrarAmbientes","findById","atualizarAmbientes","inativarAmbientes","ativarAmbientes","verificarDisponibilidade","listarReservas"),
  "RecursoService",List.of("listarRecursos","criarRecurso","atualizarRecurso","excluirRecurso","findById","findAllByIds"),
  "RegraService",List.of("listarRegras","visualizarRegra","criarRegra","atualizarRegra","inativarRegra","ativarRegra","validarReservaPermitida","validarAcessoAoAmbiente"));
 static ProjectAccessor pa;static BasicModelEditor b;static ClassDiagramEditor ed;static IPackage root;
 static Map<String,IClass> models=new LinkedHashMap<>();static Map<String,INodePresentation> nodes=new LinkedHashMap<>();
 static Map<String,List<MethodTree>> operations=new LinkedHashMap<>();
 static Point2D p(double x,double y){return new Point2D.Double(x,y);}
 static void model(String name)throws Exception{
  var c=b.createClass(root,name);models.put(name,c);c.addStereotype(ENTITIES.contains(name)?"entity":name.endsWith("Controller")?"controller":"service");
  c.setDefinition("Fonte: backend/src/main/java/com/userscrud/crud_user/"+BuildClassDiagram.declarations.get(name).source+". Tipos e assinaturas reais. Entidades completas; controllers e services com operacoes publicas principais. Parametros e retorno preservados no modelo; tipos dos parametros resumidos na apresentacao.");
 }
 static void members(String name)throws Exception{
  var src=BuildClassDiagram.declarations.get(name);var c=models.get(name);
  for(var f:src.fields){String type=f.getType().toString();IAttribute a=models.containsKey(type)?b.createAttribute(c,f.getName().toString(),models.get(type)):b.createAttribute(c,f.getName().toString(),type);a.setVisibility("private");a.setDefinition(f.getModifiers().toString());}
  List<MethodTree> selected=new ArrayList<>();for(var m:src.methods){if(m.getReturnType()==null)continue;
   if(!ENTITIES.contains(name)&&!m.getModifiers().getFlags().contains(Modifier.PUBLIC))continue;
   if(MAIN.containsKey(name)&&!MAIN.get(name).contains(m.getName().toString()))continue;
   // The filtered overload contains the complete list parameters.
   if((m.getName().toString().equals("visualizarUsuarios")||m.getName().toString().equals("visualizarAmbientes"))&&m.getParameters().isEmpty())continue;
   selected.add(m);var op=b.createOperation(c,m.getName().toString(),m.getReturnType().toString());op.setVisibility("public");op.setDefinition(m.getModifiers().toString());for(var arg:m.getParameters())b.createParameter(op,arg.getName().toString(),arg.getType().toString());
  }operations.put(name,selected);
 }
 static void box(String name,double x,double y,double width)throws Exception{
  boolean entity=ENTITIES.contains(name);var src=BuildClassDiagram.declarations.get(name);var n=ed.createNodePresentation(models.get(name),p(x,y));
  n.setProperty(PresentationPropertyConstants.Key.NAMESPACE_VISIBILITY,"none");n.setProperty(PresentationPropertyConstants.Key.NOTATION_TYPE,PresentationPropertyConstants.Value.NOTATION_TYPE_NORMAL);
  n.setProperty(PresentationPropertyConstants.Key.ATTRIBUTE_COMPARTMENT_VISIBILITY,entity?"true":"false");n.setProperty(PresentationPropertyConstants.Key.OPERATION_COMPARTMENT_VISIBILITY,operations.get(name).isEmpty()?"false":"true");
  if(!entity){n.setProperty(PresentationPropertyConstants.Key.OPERATION_PARAMETER_TYPE_VISIBILITY,"false");n.setProperty(PresentationPropertyConstants.Key.OPERATION_RETURN_TYPE_VISIBILITY,"false");}
  n.setProperty(PresentationPropertyConstants.Key.AUTO_RESIZE,"false");n.setWidth(width);n.setHeight(55+20*((entity?src.fields.size():0)+operations.get(name).size()));nodes.put(name,n);
 }
 static double right(String s){var n=nodes.get(s);return n.getLocation().getX()+n.getWidth();}static double bottom(String s){var n=nodes.get(s);return n.getLocation().getY()+n.getHeight();}
 static void route(ILinkPresentation l,String from,Point2D... points)throws Exception{
  l.setProperty(PresentationPropertyConstants.Key.LINE_SHAPE,PresentationPropertyConstants.Value.LINE_SHAPE_LINE_RIGHT_ANGLE);var a=l.getSource();var z=l.getTarget();var al=p(a.getLocation().getX(),a.getLocation().getY());var zl=p(z.getLocation().getX(),z.getLocation().getY());
  if(!a.equals(nodes.get(from)))Collections.reverse(Arrays.asList(points));l.setAllPoints(points);a.setLocation(al);z.setLocation(zl);
 }
 static void uses(String from,String to,boolean show,Point2D... points)throws Exception{
  if(!BuildClassDiagram.declarations.get(from).refs.contains(to))throw new IllegalStateException("Dependency not in source "+from+" -> "+to);
  var d=b.createDependency(models.get(to),models.get(from),"");if(!d.getClient().equals(models.get(from)))throw new IllegalStateException("Reversed dependency");
  d.setDefinition("Dependencia real do codigo. Controller chama o Service; Service utiliza o modelo de dominio com persistencia intermediada por repositories.");
  if(show)route(ed.createLinkPresentation(d,nodes.get(from),nodes.get(to)),from,points);
 }
 static void assoc(String from,String to,String field,String fm,String tm,boolean uuid,Point2D... points)throws Exception{
  var f=BuildClassDiagram.declarations.get(from).fields.stream().filter(v->v.getName().toString().equals(field)).findFirst().orElseThrow();if(uuid&&!f.getType().toString().equals("UUID"))throw new IllegalStateException("Not UUID");
  if(!uuid&&!f.getModifiers().toString().matches("(?s).*@(ManyToOne|ManyToMany).*"))throw new IllegalStateException("Not JPA");
  var a=b.createAssociation(models.get(from),models.get(to),field,"","");if(uuid)a.addStereotype("referencia UUID");a.setDefinition(uuid?"Vinculo por ID/FK; nao navegacao JPA. FK opcional no schema.":"Mapeamento JPA: "+from+"."+field);
  for(var end:a.getMemberEnds()){var m=end.getType().equals(models.get(from))?fm:tm;end.setMultiplicityStrings(new String[][]{m.split("\\.\\.")});}
  route(ed.createLinkPresentation(a,nodes.get(from),nodes.get(to)),from,points);
 }
 static void verify(String file)throws Exception{
  pa.close();pa.open(file);var ds=pa.findElements(IClassDiagram.class);if(ds.length!=1)throw new IllegalStateException("Diagram count");var d=(IClassDiagram)ds[0];List<INodePresentation> boxes=new ArrayList<>();int visibleDeps=0;
  for(var pr:d.getPresentations()){if(pr instanceof INodePresentation n&&n.getModel() instanceof IClass)boxes.add(n);if(pr.getModel() instanceof IDependency)visibleDeps++;}
  if(boxes.size()!=17||visibleDeps!=10)throw new IllegalStateException("Expected 17 boxes and 10 primary dependencies");
  for(int i=0;i<boxes.size();i++){var c=(IClass)boxes.get(i).getModel();if(!BuildClassDiagram.declarations.get(c.getName()).literals.isEmpty())throw new IllegalStateException("Visible enum");for(int j=i+1;j<boxes.size();j++)if(boxes.get(i).getRectangle().intersects(boxes.get(j).getRectangle()))throw new IllegalStateException("Overlapping "+c.getName()+" / "+boxes.get(j).getLabel());
   var src=BuildClassDiagram.declarations.get(c.getName());for(var f:src.fields)if(Arrays.stream(c.getAttributes()).noneMatch(a->a.getName().equals(f.getName().toString())&&a.getTypeExpression().equals(f.getType().toString())))throw new IllegalStateException("Attribute mismatch");
   if(c.getOperations().length!=operations.get(c.getName()).size())throw new IllegalStateException("Operation count");for(var method:operations.get(c.getName()))if(Arrays.stream(c.getOperations()).noneMatch(op->op.getName().equals(method.getName().toString())&&op.getParameters().length==method.getParameters().size()))throw new IllegalStateException("Method mismatch");
  }
  if(pa.findElements(IAssociation.class).length!=9)throw new IllegalStateException("Nine domain relationships");
  System.out.println("VERIFICADO: 5 controllers, 5 services, 7 entidades, 0 caixas de enums, 9 vinculos de dominio, 10 dependencias principais, sem sobreposicoes.");
 }
 public static void main(String[] args)throws Exception{
  BuildClassDiagram.parse(Path.of(args[0]).toAbsolutePath());pa=ProjectAccessorFactory.getProjectAccessor();try{
   pa.create();pa.getTransactionManager().beginTransaction();b=pa.getModelEditorFactory().getBasicModelEditor();ed=pa.getDiagramEditorFactory().getClassDiagramEditor();root=b.createPackage(pa.getProject(),"CentralDeReservas");
   List<String> all=new ArrayList<>(ENTITIES);for(String m:MODULES){all.add(m+"Controller");all.add(m+"Service");}for(String n:all)model(n);for(String n:all)members(n);
   var d=ed.createClassDiagram(root,"Diagrama de Classes - Controllers Services e Entidades");ed.setDiagram(d);d.setDefinition("Terceira previa para validacao. Enums sem caixas; cinco controllers e cinco services reais dos casos de uso. Sete entidades completas e vinculos preservados. Assinaturas completas no modelo, tipos de parametros e retorno ocultos somente na apresentacao dos controllers/services. Dependencias principais desenhadas; dependencias cruzadas preservadas no modelo. Nenhum documento do Drive alterado.");
   for(int i=0;i<MODULES.size();i++){String m=MODULES.get(i);double x=80+600*i;box(m+"Controller",x,40,490);box(m+"Service",x,380,490);box(m,x,870,440);}
   box("ReservaHistorico",80,1510,440);box("Notificacao",680,1510,440);
   for(int i=0;i<MODULES.size();i++){String m=MODULES.get(i);double x=80+600*i+220;uses(m+"Controller",m+"Service",true,p(x,bottom(m+"Controller")),p(x,380));uses(m+"Service",m,true,p(x,bottom(m+"Service")),p(x,870));}
   for(String[] pair:new String[][]{{"AmbienteService","RecursoService"},{"RegraService","AmbienteService"},{"ReservaService","AmbienteService"},{"ReservaService","RegraService"}})uses(pair[0],pair[1],false);
   assoc("Reserva","Usuario","solicitante","0..*","1",false,p(680,970),p(right("Usuario"),970));
   assoc("Reserva","Usuario","aprovador","0..*","0..1",false,p(680,1100),p(right("Usuario"),1100));
   assoc("Reserva","Ambiente","ambiente","0..*","1",false,p(right("Reserva"),1030),p(1280,1030));
   assoc("Ambiente","Recurso","recursos","0..*","0..*",false,p(right("Ambiente"),970),p(1880,970));
   assoc("Regra","Ambiente","ambiente","0..*","1",false,p(2480,1090),p(2370,1090),p(2370,1270),p(1500,1270),p(1500,bottom("Ambiente")));
   assoc("ReservaHistorico","Usuario","usuarioId","0..*","0..1",true,p(250,1510),p(250,bottom("Usuario")));
   assoc("ReservaHistorico","Reserva","reservaId","0..*","0..1",true,p(right("ReservaHistorico"),1590),p(590,1590),p(590,1400),p(780,1400),p(780,bottom("Reserva")));
   assoc("Notificacao","Reserva","reservaId","0..*","0..1",true,p(980,1510),p(980,bottom("Reserva")));
   assoc("Notificacao","Usuario","destinatarioUsuarioId","0..*","0..1",true,p(900,bottom("Notificacao")),p(900,1920),p(20,1920),p(20,1150),p(80,1150));
   ed.createNote("Controllers → Services → Entidades: dependências principais.\nOperações públicas principais; assinaturas completas no arquivo editável.\n«referencia UUID»: vínculo por ID/FK, sem navegação JPA.\nTipos enum preservados nos atributos, sem caixas separadas.",p(1400,1510));
   pa.getTransactionManager().endTransaction();pa.saveAs(args[1]);verify(args[1]);
  }catch(Throwable e){e.printStackTrace(System.out);System.exit(1);}finally{pa.close();}System.exit(0);
 }
}
