import com.change_vision.jude.api.inf.project.*;
import com.change_vision.jude.api.inf.editor.*;
import com.change_vision.jude.api.inf.model.*;
import com.change_vision.jude.api.inf.presentation.*;
import java.awt.geom.*;
import java.nio.file.*;
import java.util.*;

/** Four small, native Astah state machines for the implemented use cases. */
public class BuildStateDiagrams {
  static ProjectAccessor pa;
  static StateMachineDiagramEditor ed;
  static final Map<String,Set<String>> expected = new LinkedHashMap<>();
  static final Map<String,Integer> expectedLinks = new LinkedHashMap<>();
  static Point2D p(double x,double y) { return new Point2D.Double(x,y); }
  static void prop(IPresentation n,String k,String v) throws Exception { n.setProperty(k,v); }
  static IStateMachineDiagram diagram(String name,String definition,String... states) throws Exception {
    IStateMachineDiagram d=ed.createStatemachineDiagram(pa.getProject(),name);
    ed.setDiagram(d);d.setDefinition(definition);
    expected.put(name,new TreeSet<>(Arrays.asList(states)));
    return d;
  }
  static INodePresentation state(String name,double x,double y) throws Exception {
    INodePresentation n=ed.createState(name,null,p(x,y));
    prop(n,PresentationPropertyConstants.Key.FILL_COLOR,"#FFFFCC");
    n.setWidth(150);n.setHeight(56);return n;
  }
  static ILinkPresentation link(INodePresentation a,INodePresentation b,String event,String guard,double lx,double ly,Point2D... points) throws Exception {
    ILinkPresentation l=ed.createTransition(a,b);
    ITransition t=(ITransition)l.getModel();
    if(!event.isEmpty())t.setEvent(event);
    if(!guard.isEmpty())t.setGuard(guard);
    prop(l,PresentationPropertyConstants.Key.LINE_SHAPE,PresentationPropertyConstants.Value.LINE_SHAPE_LINE);
    if(points.length>0)l.setAllPoints(points);
    prop(l,PresentationPropertyConstants.Key.NAME_X,Double.toString(lx));
    prop(l,PresentationPropertyConstants.Key.NAME_Y,Double.toString(ly));return l;
  }
  static void note(String text,double x,double y) throws Exception {
    INodePresentation n=ed.createNote(text,p(x,y));
  }
  static void binary(String name,String aName,String bName,String description,String note) throws Exception {
    diagram(name,description,aName,bName);
    INodePresentation i=ed.createInitialPseudostate(null,p(50,157));
    INodePresentation a=state(aName,180,140),b=state(bName,510,140);
    ILinkPresentation first=link(i,a,"","",90,139,p(70,168),p(180,168));
    ((ITransition)first.getModel()).setAction("cadastrar");
    link(a,b,"inativar","",380,128,p(330,153),p(510,153));
    link(b,a,"ativar","",383,188,p(510,183),p(330,183));
    note(note,180,255);
    expectedLinks.put(name,3);
  }
  static void rules() throws Exception {
    String name="Estado - Gerenciar Regras";
    diagram(name,"Situação persistida no atributo ativo. Ativa participa das verificações quando sua vigência se sobrepõe à reserva. Inativa é ignorada. Cadastro assume ativa quando não informado; permite inativa.","Ativa","Inativa");
    INodePresentation i=ed.createInitialPseudostate(null,p(322,55));
    INodePresentation c=ed.createChoicePseudostate(null,p(320,145));
    INodePresentation a=state("Ativa",90,250),b=state("Inativa",440,250);
    ILinkPresentation first=link(i,c,"","",350,100,p(332,75),p(332,145));
    ((ITransition)first.getModel()).setAction("cadastrar");
    link(c,a,"","ativa ou não informada",100,185);
    link(c,b,"","inativa",465,185);
    link(a,b,"inativar","",290,237,p(240,263),p(440,263));
    link(b,a,"ativar","",294,299,p(440,293),p(240,293));
    note("Ativa: aplica a regra durante a vigência.\nInativa: não aplica a regra.",150,365);
    expectedLinks.put(name,5);
  }
  static void reservations() throws Exception {
    String name="Estado - Gerenciar Reservas";
    diagram(name,"Estados efetivamente gravados pelos fluxos implementados. Apenas Pendente pode ser aprovada ou reprovada. Aprovada retorna a Pendente na edição. Cancelamento e edição exigem reserva ainda não iniciada, além das permissões e validações dos casos de uso. Cancelada e Reprovada preservam o registro. Concluída não possui transição implementada e foi omitida.","Pendente","Aprovada","Reprovada","Cancelada");
    INodePresentation i=ed.createInitialPseudostate(null,p(40,167));
    INodePresentation a=state("Pendente",200,150),b=state("Aprovada",600,150);
    INodePresentation r=state("Reprovada",200,385),c=state("Cancelada",600,385);
    ILinkPresentation first=link(i,a,"","",90,145,p(60,178),p(200,178));
    ((ITransition)first.getModel()).setAction("solicitar");
    link(a,b,"aprovar","",445,137,p(350,163),p(600,163));
    link(b,a,"editar","antes do início",398,205,p(600,193),p(350,193));
    link(a,r,"reprovar","",170,290,p(235,206),p(235,385));
    link(a,c,"cancelar","antes do início",365,340,p(310,206),p(630,385));
    link(b,c,"cancelar","antes do início",725,290,p(705,206),p(705,385));
    note("Pendente e Aprovada: bloqueiam o horário.\nReprovada e Cancelada: liberam o horário.",225,505);
    expectedLinks.put(name,6);
  }
  static void verify(String file) throws Exception {
    pa.close();pa.open(file);
    INamedElement[] ds=pa.findElements(IStateMachineDiagram.class);
    if(ds.length!=4)throw new IllegalStateException("Expected four diagrams");
    for(INamedElement e:ds){
      IStateMachineDiagram d=(IStateMachineDiagram)e;
      IStateMachine m=d.getStateMachine();
      Set<String> names=new TreeSet<>();
      for(IPresentation x:d.getPresentations())if(x.getModel() instanceof IState)names.add(((IState)x.getModel()).getName());
      if(!names.equals(expected.get(d.getName())))throw new IllegalStateException("States: "+names);
      List<ITransition> transitions=new ArrayList<>();
      for(IPresentation x:d.getPresentations())if(x.getModel() instanceof ITransition)transitions.add((ITransition)x.getModel());
      if(transitions.size()!=expectedLinks.get(d.getName()))throw new IllegalStateException("Transitions: "+d.getName());
      List<INodePresentation> boxes=new ArrayList<>();
      for(IPresentation x:d.getPresentations())if(x instanceof INodePresentation && x.getModel() instanceof IState)boxes.add((INodePresentation)x);
      for(int j=0;j<boxes.size();j++)for(int k=j+1;k<boxes.size();k++)if(boxes.get(j).getRectangle().intersects(boxes.get(k).getRectangle()))throw new IllegalStateException("Overlapping states");
      for(ITransition t:transitions)if(t.getSource()==null||t.getTarget()==null)throw new IllegalStateException("Disconnected transition");
      System.out.println("VERIFICADO "+d.getName()+": "+names+"; transicoes="+transitions.size());
    }
  }
  public static void main(String[] args) throws Exception {
    pa=ProjectAccessorFactory.getProjectAccessor();
    try {
      pa.create();pa.getTransactionManager().beginTransaction();
      pa.getProject().setName("Central de Reservas - Estados corrigidos");
      ed=pa.getDiagramEditorFactory().getStateMachineDiagramEditor();
      binary("Estado - Gerenciar Usuários","Ativo","Inativo","Visão simplificada da situação cadastral (ativo). Ativo abrange os subestados persistidos ATIVO_COM_PERFIL e ATIVO_SEM_PERFIL; o perfil é atributo de autorização separado desta visão. Inativo impede autenticação. Ativar e inativar preservam o cadastro.","Ativo: permite autenticação.\nInativo: impede autenticação.");
      binary("Estado - Gerenciar Ambientes","Disponível","Inativo","Situação cadastral persistida: DISPONIVEL quando ativo e INATIVO quando inativo. Disponibilidade do horário também depende das reservas e das regras. Não há estado de manutenção implementado.","Disponível: habilitado para reservas,\nsujeito ao horário e às regras.\nInativo: impede novas solicitações.");
      rules();reservations();
      pa.getTransactionManager().endTransaction();pa.saveAs(args[0]);verify(args[0]);
      System.out.println("SALVO: "+args[0]);
    }catch(Throwable ex){ex.printStackTrace(System.out);System.exit(1);}finally{pa.close();}
    System.exit(0);
  }
}
