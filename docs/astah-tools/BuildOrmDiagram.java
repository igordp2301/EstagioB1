import com.change_vision.jude.api.inf.project.*;
import com.change_vision.jude.api.inf.editor.*;
import com.change_vision.jude.api.inf.model.*;
import com.change_vision.jude.api.inf.presentation.*;
import com.sun.source.tree.VariableTree;
import java.awt.geom.Point2D;
import java.nio.file.*;
import java.util.*;

/** Small persistence view: real JPA entities, selected attributes, mapped associations. */
public class BuildOrmDiagram {
 static ProjectAccessor pa;
 static BasicModelEditor b;
 static ClassDiagramEditor ed;
 static IPackage pack;
 static Map<String,IClass> classes=new LinkedHashMap<>();
 static Map<String,INodePresentation> nodes=new LinkedHashMap<>();
 static Map<String,List<String>> fields=new LinkedHashMap<>();
 static Point2D pt(double x,double y){return new Point2D.Double(x,y);}
 static void entity(String name,String... selected) throws Exception {
  var source=BuildClassDiagram.declarations.get(name);
  if(source==null || !source.tree.getModifiers().toString().contains("@Entity")) throw new IllegalStateException("Not an entity: "+name);
  IClass c=b.createClass(pack,name);classes.put(name,c);fields.put(name,List.of(selected));
  c.addStereotype("entity");
  c.setDefinition("Vista simplificada da entidade JPA "+source.source+". Atributos principais reais; campos tecnicos e metodos omitidos. Relacionamentos de objetos representados pelas associacoes.");
  for(String n:selected){
   VariableTree f=source.fields.stream().filter(v->v.getName().toString().equals(n)).findFirst().orElseThrow();
   b.createAttribute(c,n,f.getType().toString()).setVisibility("private");
  }
 }
 static void box(String name,double x,double y,double width) throws Exception {
  INodePresentation n=ed.createNodePresentation(classes.get(name),pt(x,y));
  n.setProperty(PresentationPropertyConstants.Key.NAMESPACE_VISIBILITY,"none");
  n.setProperty(PresentationPropertyConstants.Key.NOTATION_TYPE,PresentationPropertyConstants.Value.NOTATION_TYPE_NORMAL);
  n.setProperty(PresentationPropertyConstants.Key.OPERATION_COMPARTMENT_VISIBILITY,"false");
  n.setProperty(PresentationPropertyConstants.Key.ATTRIBUTE_COMPARTMENT_VISIBILITY,"true");
  n.setProperty(PresentationPropertyConstants.Key.AUTO_RESIZE,"false");
  n.setWidth(Math.max(width,n.getWidth()));n.setHeight(43+18*fields.get(name).size());nodes.put(name,n);
 }
 static double right(String s){var n=nodes.get(s);return n.getLocation().getX()+n.getWidth();}
 static double bottom(String s){var n=nodes.get(s);return n.getLocation().getY()+n.getHeight();}
 static void assoc(String source,String target,String field,String sm,String tm,Point2D... points) throws Exception {
  VariableTree f=BuildClassDiagram.declarations.get(source).fields.stream().filter(v->v.getName().toString().equals(field)).findFirst().orElseThrow();
  String annotations=f.getModifiers().toString();
  if(!annotations.contains("@ManyToOne")&&!annotations.contains("@ManyToMany")) throw new IllegalStateException("Not a JPA association: "+field);
  IAssociation a=b.createAssociation(classes.get(source),classes.get(target),field,"","");
  a.setDefinition("Mapeamento ORM: "+source+"."+field+"; "+annotations+". Multiplicidades consideram tambem as migrations e validacoes do projeto.");
  for(IAttribute end:a.getMemberEnds()) {
   String mult=end.getType().equals(classes.get(source))?sm:tm;
   end.setMultiplicityStrings(new String[][]{mult.split("\\.\\.")});
  }
  ILinkPresentation l=ed.createLinkPresentation(a,nodes.get(source),nodes.get(target));
  l.setProperty(PresentationPropertyConstants.Key.LINE_SHAPE,PresentationPropertyConstants.Value.LINE_SHAPE_LINE_RIGHT_ANGLE);
  var ns=l.getSource();var nt=l.getTarget();var sl=pt(ns.getLocation().getX(),ns.getLocation().getY());var tl=pt(nt.getLocation().getX(),nt.getLocation().getY());
  if(!ns.equals(nodes.get(source)))Collections.reverse(Arrays.asList(points));
  l.setAllPoints(points);ns.setLocation(sl);nt.setLocation(tl);
 }
 static void verify(String output) throws Exception {
  pa.close();pa.open(output);
  var ds=pa.findElements(IClassDiagram.class);if(ds.length!=1)throw new IllegalStateException("Diagram count");
  var cs=Arrays.stream(pa.findElements(IClass.class)).filter(e->fields.containsKey(e.getName())).toArray(INamedElement[]::new);if(cs.length!=7)throw new IllegalStateException("Expected seven entities");
  var as=pa.findElements(IAssociation.class);if(as.length!=5)throw new IllegalStateException("Expected five ORM associations");
  List<INodePresentation> boxes=new ArrayList<>();
  for(IPresentation p:((IClassDiagram)ds[0]).getPresentations())if(p instanceof INodePresentation n&&p.getModel() instanceof IClass)boxes.add(n);
  if(boxes.size()!=7)throw new IllegalStateException("Expected seven entity boxes");
  for(int i=0;i<boxes.size();i++)for(int j=i+1;j<boxes.size();j++)if(boxes.get(i).getRectangle().intersects(boxes.get(j).getRectangle()))throw new IllegalStateException("Overlapping boxes");
  for(INamedElement e:cs){IClass c=(IClass)e;if(c.getOperations().length!=0)throw new IllegalStateException("Unexpected operation");
   Set<String> actual=new HashSet<>();for(IAttribute f:c.getAttributes())if(f.getAssociation()==null)actual.add(f.getName());
   if(!actual.equals(new HashSet<>(fields.get(c.getName()))))throw new IllegalStateException("Attributes: "+c.getName()+actual);
  }
  System.out.println("VERIFICADO: 7 entidades, 5 associacoes JPA, atributos reais, sem operacoes ou sobreposicoes.");
 }
 public static void main(String[] args) throws Exception {
  BuildClassDiagram.parse(Path.of(args[0]).toAbsolutePath());
  pa=ProjectAccessorFactory.getProjectAccessor();
  try {
   pa.create();pa.getTransactionManager().beginTransaction();
   b=pa.getModelEditorFactory().getBasicModelEditor();ed=pa.getDiagramEditorFactory().getClassDiagramEditor();
   pa.getProject().setName("Central de Reservas - Classes ORM");pack=b.createPackage(pa.getProject(),"CentralDeReservas");
   entity("Usuario","id","nome","email","perfil","territorioCampus","curso","ativo");
   entity("Reserva","id","inicioEm","fimEm","publicoPrevisto","finalidade","status","motivoRejeicao");
   entity("Ambiente","id","nome","tipo","capacidade","territorioCampus","ativo","observacoes");
   entity("Recurso","id","nome","descricao");
   entity("Regra","id","tipo","curso","inicioEm","fimEm","ativo","descricao");
   entity("ReservaHistorico","id","reservaId","usuarioId","acao","dataHora","descricao");
   entity("Notificacao","id","destinatarioUsuarioId","reservaId","titulo","mensagem","status","criadaEm");
   IClassDiagram d=ed.createClassDiagram(pack,"Diagrama de Classes - ORM simplificado");ed.setDiagram(d);
   d.setDefinition("Previa para validacao em 16/10/2026. Sete entidades JPA com atributos principais. Somente as cinco associacoes mapeadas pelo ORM; UUIDs de historico e notificacoes permanecem como atributos. Enums indicados nos tipos, sem caixas adicionais. Controllers, services, repositories, DTOs e infraestrutura omitidos.");
   box("Usuario",40,220,300);box("Reserva",465,220,300);box("Ambiente",890,220,300);
   box("Recurso",890,20,300);box("ReservaHistorico",40,510,300);box("Notificacao",465,510,300);box("Regra",890,510,300);
   assoc("Reserva","Usuario","solicitante","0..*","1",pt(465,270),pt(right("Usuario"),270));
   assoc("Reserva","Usuario","aprovador","0..*","0..1",pt(465,340),pt(right("Usuario"),340));
   assoc("Reserva","Ambiente","ambiente","0..*","1",pt(right("Reserva"),305),pt(890,305));
   assoc("Ambiente","Recurso","recursos","0..*","0..*",pt(1040,220),pt(1040,bottom("Recurso")));
   assoc("Regra","Ambiente","ambiente","0..*","1",pt(1040,510),pt(1040,bottom("Ambiente")));
   INodePresentation note=ed.createNote("Histórico e Notificação: vínculos guardados por UUID.\nEnums aparecem como tipos dos atributos.\nVista simplificada: atributos principais; métodos e campos técnicos omitidos.",pt(40,740));
   pa.getTransactionManager().endTransaction();pa.saveAs(args[1]);verify(args[1]);
   System.out.println("SALVO: "+args[1]);
  }catch(Throwable e){e.printStackTrace(System.out);System.exit(1);}finally{pa.close();}
  System.exit(0);
 }
}
