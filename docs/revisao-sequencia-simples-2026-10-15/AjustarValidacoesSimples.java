import com.change_vision.jude.api.inf.project.*;
import com.change_vision.jude.api.inf.editor.*;
import com.change_vision.jude.api.inf.model.*;
import com.change_vision.jude.api.inf.presentation.*;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.awt.geom.*;
import java.util.*;

/** Restores the previous five diagrams and inserts only compact validation interactions. */
public class AjustarValidacoesSimples {
 static ProjectAccessor pa; static SequenceDiagramEditor ed;
 record Msg(String id,String name,String arg,int from,int to,boolean reply,boolean async,double y){}
 record Slot(double cut,String name,String arg,boolean error) {double height(){return error?170:55;}}
 record Open(int from,int to,ILinkPresentation p){}
 record NoteData(String label,double x,double y){}
 static int lane(INodePresentation node,List<INodePresentation> lanes){
  for(INodePresentation n=node;n!=null;n=n.getParent())for(int i=0;i<lanes.size();i++)if(n.getID().equals(lanes.get(i).getID()))return i;
  throw new IllegalStateException("Lifeline not found: "+node.getType());
 }
 static double shift(double y,List<Slot> slots){return y+slots.stream().filter(s->s.cut<=y+.01).mapToDouble(Slot::height).sum();}
 static INodePresentation active(int lane,List<Open> stack,List<INodePresentation> lanes){
  for(int i=stack.size()-1;i>=0;i--)if(stack.get(i).to==lane)return stack.get(i).p.getTarget();
  return lanes.get(lane);
 }
 static ILinkPresentation request(List<Open> stack){for(int i=stack.size()-1;i>=0;i--)if(stack.get(i).from==1&&stack.get(i).to==2)return stack.get(i).p;throw new IllegalStateException("No request");}
 static String validation(String method){
  if(method.startsWith("cadastrar")||method.startsWith("criar")||method.equals("solicitarReserva")||method.startsWith("atualizar")||method.equals("editarReserva"))return "validarDados";
  if(method.equals("excluirRecurso"))return "validarAusenciaDeVinculos";
  if(method.equals("aprovarReserva"))return "validarDisponibilidade";
  if(method.equals("cancelarReserva")||method.equals("reprovarReserva"))return "validarSituacao";
  return null;
 }
 static String validationArgs(String method){return method.equals("excluirRecurso")?"id":method.equals("aprovarReserva")||method.equals("cancelarReserva")||method.equals("reprovarReserva")?"reserva":"dados";}
 static void apply(ISequenceDiagram d,List<String> log)throws Exception{
  ed.setDiagram(d);
  List<INodePresentation> lanes=new ArrayList<>();
  for(IPresentation p:d.getPresentations())if(p.getModel() instanceof ILifeline)lanes.add((INodePresentation)p);
  lanes.sort(Comparator.comparingDouble(n->n.getLocation().getX()));
  if(lanes.size()!=4)throw new IllegalStateException("Expected four participants");
  List<Msg> ms=new ArrayList<>();List<INodePresentation> notes=new ArrayList<>();
  for(IPresentation p:d.getPresentations()){
   if(p.getModel() instanceof IMessage m){ILinkPresentation l=(ILinkPresentation)p;ms.add(new Msg(p.getID(),m.getName(),m.getArgument(),lane(l.getSource(),lanes),lane(l.getTarget(),lanes),m.isReturnMessage(),m.isAsynchronous(),l.getAllPoints()[0].getY()));}
   if(p.getType().equals("Note"))notes.add((INodePresentation)p);
   if(p.getModel() instanceof ICombinedFragment)throw new IllegalStateException("Baseline must have no fragments");
  }
  ms.sort(Comparator.comparingDouble(Msg::y));
  List<Slot> slots=new ArrayList<>();boolean first=true;
  for(int i=0;i<ms.size();i++){
   Msg m=ms.get(i);if(m.reply||m.from!=1||m.to!=2)continue;
   String val=validation(m.name);if(val==null)continue;
   int at=i+1;
   if(!val.equals("validarDados")){
    while(at<ms.size()&&!(ms.get(at).name.equals("save")||ms.get(at).name.equals("delete")))at++;
   }
   if(at>=ms.size())throw new IllegalStateException("Missing persistence");
   slots.add(new Slot(ms.get(at).y,val,validationArgs(m.name),first));first=false;
  }
  List<NoteData> noteData=new ArrayList<>();for(INodePresentation n:notes)noteData.add(new NoteData(n.getLabel(),n.getLocation().getX(),n.getLocation().getY()));
  ISequenceDiagram original=d;
  d=ed.createSequenceDiagram((INamedElement)original.getOwner(),original.getName()+" temporário");ed.setDiagram(d);
  List<INodePresentation> newLanes=new ArrayList<>();
  double reserved=slots.stream().mapToDouble(Slot::height).sum();
  for(INodePresentation old:lanes){
   INodePresentation n=ed.createLifeline("",old.getLocation().getX());
   ((ILifeline)n.getModel()).setBase(((ILifeline)old.getModel()).getBase());
   n.setProperty("notation_type","icon");n.setProperty("lifeline_length",Double.toString(Double.parseDouble(old.getProperty("lifeline_length"))+reserved));
   n.setLocation(old.getLocation());newLanes.add(n);
  }lanes=newLanes;
  for(NoteData note:noteData){
   String label=note.label;
   if(label.startsWith("Erro simples:")||label.startsWith("Erros simples:")){
    label="Validação rejeitada: informar o erro e encerrar a operação.\nO retorno simples vale também para as demais validações.\nAs operações exibidas são caminhos independentes.";
   }
   ed.createNote(label,new Point2D.Double(note.x,shift(note.y,slots)));
  }
  List<Open> stack=new ArrayList<>();List<double[]> frames=new ArrayList<>();
  int slotIndex=0;
  for(Msg m:ms){
   while(slotIndex<slots.size()&&slots.get(slotIndex).cut<=m.y+.01){
    Slot s=slots.get(slotIndex++);double base=s.cut+slots.subList(0,slotIndex-1).stream().mapToDouble(Slot::height).sum();
    INodePresentation control=active(2,stack,lanes);
    ILinkPresentation v=ed.createMessage(s.name,control,lanes.get(2),base);((IMessage)v.getModel()).setArgument(s.arg);
    if(s.error){
     ILinkPresentation error=ed.createMessage("informarErroValidacao",control,lanes.get(1),base+85);((IMessage)error.getModel()).setArgument("mensagem");((IMessage)error.getModel()).setAsynchronous(true);
     ILinkPresentation show=ed.createMessage("exibirMensagemDeErro",error.getTarget(),lanes.get(0),base+115);((IMessage)show.getModel()).setAsynchronous(true);
     frames.add(new double[]{base+48,base+144});
    }
   }
   double y=shift(m.y,slots);ILinkPresentation p;
   if(m.reply){
    int i=stack.size()-1;while(i>=0&&(stack.get(i).from!=m.to||stack.get(i).to!=m.from))i--;
    if(i<0)throw new IllegalStateException("Missing call for "+m.name);
    Open o=stack.remove(i);p=ed.createReturnMessage(m.name,o.p);p.setProperty("parameter_visibility","false");
   }else{
    p=ed.createMessage(m.name,active(m.from,stack,lanes),lanes.get(m.to),y);((IMessage)p.getModel()).setArgument(m.arg);((IMessage)p.getModel()).setAsynchronous(m.async);stack.add(new Open(m.from,m.to,p));
   }
  }
  for(double[] f:frames){INodePresentation frame=ed.createCombinedFragment("","break",new Point2D.Double(78,f[0]),1185,f[1]-f[0]);((ICombinedFragment)frame.getModel()).getInteractionOperands()[0].setGuard("dados inválidos");}
  String originalName=original.getName();pa.getModelEditorFactory().getBasicModelEditor().delete(original);d.setName(originalName);
  d.setProperty("message_index_visibility","true");
  d.setDefinition("Base anterior de 07/10/2026 preservada: mesmos quatro participantes, operações, argumentos e retornos. Ajuste de 15/10/2026: verificações curtas antes de persistir e um único retorno simples de erro, reutilizado nas demais validações. As mensagens de validação resumem o processamento do controle; não são novos endpoints.");
  long messages=Arrays.stream(d.getPresentations()).filter(p->p.getModel() instanceof IMessage).count();
  log.add(d.getName()+"\t"+ms.size()+"\t"+messages+"\t"+slots.size()+"\t1\t"+d.getBoundRect());
 }
 public static void main(String[] args)throws Exception{
  pa=ProjectAccessorFactory.getProjectAccessor();
  try{
   pa.open(new FileInputStream(args[0]));ed=pa.getDiagramEditorFactory().getSequenceDiagramEditor();
   pa.getTransactionManager().beginTransaction();List<String> log=new ArrayList<>();
   for(INamedElement e:pa.findElements(ISequenceDiagram.class)){
    Files.writeString(Path.of(args[2]+".progresso.txt"),e.getName(),StandardCharsets.UTF_8);
    apply((ISequenceDiagram)e,log);
   }
   pa.getTransactionManager().endTransaction();pa.saveAs(args[1]);
   Files.write(Path.of(args[2]),log,StandardCharsets.UTF_8);for(String s:log)System.out.println(s);
  }catch(Throwable ex){StringWriter sw=new StringWriter();ex.printStackTrace(new PrintWriter(sw));Files.writeString(Path.of(args[2]+".erro.txt"),sw.toString(),StandardCharsets.UTF_8);throw ex;
  }finally{if(pa.getTransactionManager().isInTransaction())pa.getTransactionManager().abortTransaction();pa.close();}
  System.exit(0);
 }
}
