import com.change_vision.jude.api.inf.project.*;
import com.change_vision.jude.api.inf.editor.*;
import com.change_vision.jude.api.inf.model.*;
import com.change_vision.jude.api.inf.presentation.*;
import java.awt.geom.Point2D;
import java.nio.file.*;
import java.util.*;

/** Restores the detailed domain model, simplifying only layout and generated repetition. */
public class BuildOrmReviewDiagram {
 static ProjectAccessor pa;static BasicModelEditor b;static ClassDiagramEditor ed;static IPackage root;
 static Map<String,IClass> models=new LinkedHashMap<>();static Map<String,INodePresentation> nodes=new LinkedHashMap<>();
 static Point2D p(double x,double y){return new Point2D.Double(x,y);}
 static void model(String name)throws Exception{
  var src=BuildClassDiagram.declarations.get(name);boolean en=!src.literals.isEmpty();
  IClass c=en?b.createEnumeration(root,name):b.createClass(root,name);models.put(name,c);
  if(!en)c.addStereotype("entity");
  c.setDefinition("Fonte: backend/src/main/java/com/userscrud/crud_user/"+src.source+". Todos os campos e metodos explicitamente declarados preservados. Getters, setters e builders gerados pelo Lombok omitidos.");
 }
 static void members(String name)throws Exception{
  IClass c=models.get(name);var src=BuildClassDiagram.declarations.get(name);
  for(String literal:src.literals){IAttribute a=b.createAttribute(c,literal,c);a.setVisibility("public");a.setStatic(true);a.setChangeable(false);}
  for(var f:src.fields){String type=f.getType().toString();IAttribute a=models.containsKey(type)?b.createAttribute(c,f.getName().toString(),models.get(type)):b.createAttribute(c,f.getName().toString(),type);a.setVisibility("private");a.setDefinition(f.getModifiers().toString());}
  for(var m:src.methods){if(m.getReturnType()==null)continue;var op=b.createOperation(c,m.getName().toString(),m.getReturnType().toString());op.setVisibility("public");op.setDefinition(m.getModifiers().toString());for(var arg:m.getParameters())b.createParameter(op,arg.getName().toString(),arg.getType().toString());}
 }
 static void box(String name,double x,double y,double width)throws Exception{
  var src=BuildClassDiagram.declarations.get(name);INodePresentation n=ed.createNodePresentation(models.get(name),p(x,y));
  n.setProperty(PresentationPropertyConstants.Key.NAMESPACE_VISIBILITY,"none");n.setProperty(PresentationPropertyConstants.Key.NOTATION_TYPE,PresentationPropertyConstants.Value.NOTATION_TYPE_NORMAL);
  boolean en=!src.literals.isEmpty();n.setProperty(PresentationPropertyConstants.Key.OPERATION_COMPARTMENT_VISIBILITY,en||src.methods.isEmpty()?"false":"true");
  if(en)n.setProperty(PresentationPropertyConstants.Key.ATTRIBUTE_TYPE_VISIBILITY,"false");
  n.setProperty(PresentationPropertyConstants.Key.AUTO_RESIZE,"false");n.setWidth(Math.max(width,n.getWidth()));n.setHeight(50+20*(src.fields.size()+src.literals.size()+src.methods.size()));nodes.put(name,n);
 }
 static double bottom(String s){var n=nodes.get(s);return n.getLocation().getY()+n.getHeight();}
 static double right(String s){var n=nodes.get(s);return n.getLocation().getX()+n.getWidth();}
 static void assoc(String from,String to,String field,String fm,String tm,boolean uuid,Point2D... points)throws Exception{
  var f=BuildClassDiagram.declarations.get(from).fields.stream().filter(v->v.getName().toString().equals(field)).findFirst().orElseThrow();
  if(uuid&&!f.getType().toString().equals("UUID"))throw new IllegalStateException("Not UUID: "+field);
  if(!uuid&&!f.getModifiers().toString().matches("(?s).*@(ManyToOne|ManyToMany).*"))throw new IllegalStateException("Not ORM: "+field);
  var a=b.createAssociation(models.get(from),models.get(to),field,"","");
  if(uuid){a.addStereotype("referencia UUID");a.setDefinition("Vinculo por ID/FK nas migrations, sem navegacao @ManyToOne no codigo. Referencia opcional no schema.");}
  else a.setDefinition("Mapeamento JPA: "+from+"."+field+"; "+f.getModifiers()+". Multiplicidades conforme migrations e validacoes do projeto.");
  for(var end:a.getMemberEnds()){String m=end.getType().equals(models.get(from))?fm:tm;end.setMultiplicityStrings(new String[][]{m.split("\\.\\.")});}
  var link=ed.createLinkPresentation(a,nodes.get(from),nodes.get(to));link.setProperty(PresentationPropertyConstants.Key.LINE_SHAPE,PresentationPropertyConstants.Value.LINE_SHAPE_LINE_RIGHT_ANGLE);
  var s=link.getSource();var t=link.getTarget();var sl=p(s.getLocation().getX(),s.getLocation().getY());var tl=p(t.getLocation().getX(),t.getLocation().getY());
  if(!s.equals(nodes.get(from)))Collections.reverse(Arrays.asList(points));link.setAllPoints(points);s.setLocation(sl);t.setLocation(tl);
 }
 static void verify(String path)throws Exception{
  pa.close();pa.open(path);var ds=pa.findElements(IClassDiagram.class);if(ds.length!=1)throw new IllegalStateException("Diagram count");
  int attrs=0,ops=0,enums=0;for(var e:pa.findElements(IClass.class)){if(!models.containsKey(e.getName()))continue;IClass c=(IClass)e;var src=BuildClassDiagram.declarations.get(e.getName());
   for(var f:src.fields)if(Arrays.stream(c.getAttributes()).noneMatch(a->a.getName().equals(f.getName().toString())&&a.getTypeExpression().equals(f.getType().toString())))throw new IllegalStateException("Attribute mismatch "+c.getName()+"."+f.getName());
   if(c.getOperations().length!=src.methods.size())throw new IllegalStateException("Method mismatch");
   for(String literal:src.literals)if(Arrays.stream(c.getAttributes()).noneMatch(a->a.getName().equals(literal)))throw new IllegalStateException("Missing enum literal");
   attrs+=src.fields.size();ops+=src.methods.size();if(!src.literals.isEmpty())enums++;
  }
  var assocs=pa.findElements(IAssociation.class);if(assocs.length!=9)throw new IllegalStateException("Association count");
  long uuid=Arrays.stream(assocs).filter(a->Arrays.asList(((IAssociation)a).getStereotypes()).contains("referencia UUID")).count();if(uuid!=4)throw new IllegalStateException("UUID distinctions");
  List<INodePresentation> boxes=new ArrayList<>();for(var pr:((IClassDiagram)ds[0]).getPresentations())if(pr instanceof INodePresentation n&&n.getModel() instanceof IClass)boxes.add(n);
  if(boxes.size()!=12||enums!=5)throw new IllegalStateException("Box count");for(int i=0;i<boxes.size();i++)for(int j=i+1;j<boxes.size();j++)if(boxes.get(i).getRectangle().intersects(boxes.get(j).getRectangle()))throw new IllegalStateException("Overlapping boxes");
  System.out.println("VERIFICADO: 7 entidades, 5 enums completos, "+attrs+" atributos, "+ops+" metodos reais, 5 associacoes JPA e 4 referencias UUID; nenhuma sobreposicao.");
 }
 public static void main(String[] args)throws Exception{
  BuildClassDiagram.parse(Path.of(args[0]).toAbsolutePath());pa=ProjectAccessorFactory.getProjectAccessor();
  try{pa.create();pa.getTransactionManager().beginTransaction();b=pa.getModelEditorFactory().getBasicModelEditor();ed=pa.getDiagramEditorFactory().getClassDiagramEditor();root=b.createPackage(pa.getProject(),"CentralDeReservas");pa.getProject().setName("Central de Reservas - Classes ORM");
   List<String> names=List.of("Usuario","Reserva","Ambiente","Recurso","Regra","ReservaHistorico","Notificacao","UsuarioPerfil","UsuarioEstado","ReservaStatus","AmbienteEstado","RegraTipo");for(String name:names)model(name);for(String name:names)members(name);
   var d=ed.createClassDiagram(root,"Diagrama de Classes - ORM");ed.setDiagram(d);d.setDefinition("Segunda previa para validacao: recupera o modelo detalhado das entidades, enums, atributos, metodos reais e todos os vinculos do dominio. Simplificacao limitada ao layout e a omissao de acessores gerados e camadas externas ao ORM. Nao publicado no Drive.");
   box("UsuarioPerfil",40,40,250);box("Notificacao",500,40,360);box("ReservaStatus",1050,40,250);box("AmbienteEstado",1400,40,280);box("RegraTipo",1750,40,300);
   box("Usuario",40,520,330);box("Reserva",650,520,370);box("Ambiente",1260,520,330);box("Recurso",1800,520,300);
   box("ReservaHistorico",40,1120,330);box("UsuarioEstado",500,1120,360);box("Regra",1260,1120,330);
   assoc("Reserva","Usuario","solicitante","0..*","1",false,p(650,600),p(right("Usuario"),600));
   assoc("Reserva","Usuario","aprovador","0..*","0..1",false,p(650,730),p(right("Usuario"),730));
   assoc("Reserva","Ambiente","ambiente","0..*","1",false,p(right("Reserva"),660),p(1260,660));
   assoc("Ambiente","Recurso","recursos","0..*","0..*",false,p(right("Ambiente"),600),p(1800,600));
   assoc("Regra","Ambiente","ambiente","0..*","1",false,p(1420,1120),p(1420,bottom("Ambiente")));
   assoc("ReservaHistorico","Usuario","usuarioId","0..*","0..1",true,p(210,1120),p(210,bottom("Usuario")));
   assoc("ReservaHistorico","Reserva","reservaId","0..*","0..1",true,p(right("ReservaHistorico"),1200),p(440,1200),p(440,980),p(740,980),p(740,bottom("Reserva")));
   assoc("Notificacao","Usuario","destinatarioUsuarioId","0..*","0..1",true,p(500,180),p(400,180),p(400,430),p(180,430),p(180,520));
   assoc("Notificacao","Reserva","reservaId","0..*","0..1",true,p(740,bottom("Notificacao")),p(740,420),p(900,420),p(900,520));
   ed.createNote("«referencia UUID»: vínculo por ID/FK; não é navegação JPA.\nAtributos, enums e métodos declarados preservados.\nGetters, setters e builders gerados não são repetidos.",p(1690,1120));
   pa.getTransactionManager().endTransaction();pa.saveAs(args[1]);verify(args[1]);
  }catch(Throwable e){e.printStackTrace(System.out);System.exit(1);}finally{pa.close();}System.exit(0);
 }
}
