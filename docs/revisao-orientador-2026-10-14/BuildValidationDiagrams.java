import com.change_vision.jude.api.inf.project.*;
import com.change_vision.jude.api.inf.editor.*;
import com.change_vision.jude.api.inf.model.*;
import com.change_vision.jude.api.inf.presentation.*;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.awt.geom.Point2D;
import java.util.*;

/** Native UML generation from the reviewed scenario catalogue. No binary patching. */
public class BuildValidationDiagrams {
 static ProjectAccessor pa;
 static BasicModelEditor basic;
 static SequenceDiagramEditor ed;
 static ISequenceDiagram d;
 static INodePresentation[] ll;
 static ILinkPresentation request;
 static double y, sectionStart;
 static String sectionId, sectionTitle;
 static List<String> sections = new ArrayList<>();
 static List<Frame> frames = new ArrayList<>();
 static List<ISequenceDiagram> diagrams = new ArrayList<>();
 record Frame(String op,String guard,double start,double end) {}
 static ILinkPresentation call(int from,int to,String name,String args) throws Exception {
  INodePresentation source=(from==2 && request!=null)?request.getTarget():ll[from];
  INodePresentation target=ll[to];
  ILinkPresentation p=ed.createMessage(name,source,target,y);
  ((IMessage)p.getModel()).setArgument(args);
  if(from==0 || to==0) ((IMessage)p.getModel()).setAsynchronous(true);
  y+=38; return p;
 }
 static void reply(ILinkPresentation p,String value) throws Exception {
  ILinkPresentation r=ed.createReturnMessage(value,p);
  r.setProperty("parameter_visibility","false");
  Point2D[] pts=r.getAllPoints();
  y=Math.max(y,pts[pts.length-1].getY()+38);
 }
 static void finishSection() throws Exception {
  if(sectionId==null)return;
  double end=y+25;
  frames.add(new Frame("opt","cenário independente "+sectionId,sectionStart,end));
  sections.add(d.getName()+"\t"+sectionId+"\t"+sectionTitle+"\t"+sectionStart+"\t"+end);
  y=end+65;sectionId=null;
 }
 static void finishDiagram() throws Exception {
  if(d==null)return;
  finishSection();
  frames.sort(Comparator.comparingDouble(f->f.end-f.start));
  for(Frame f:frames){
   INodePresentation n=ed.createCombinedFragment("",f.op,new Point2D.Double(12,f.start),1460,f.end-f.start);
   ((ICombinedFragment)n.getModel()).getInteractionOperands()[0].setGuard(f.guard);
  }
  for(INodePresentation l:ll) l.setProperty("lifeline_length",Double.toString(y+50));
  d.setDefinition("Revisão do orientador em 14/10/2026. Cenários independentes identificados na matriz de cobertura. Controle abstrai segurança, controller, service e tratamento de exceções. Repositórios agrega as dependências nomeadas em cada mensagem. Os caminhos break encerram o cenário sem confirmação de sucesso. Base: especificações do Drive e código do projeto.");
  diagrams.add(d); d=null;
 }
 static String decode(String s){return new String(Base64.getDecoder().decode(s),StandardCharsets.UTF_8);}
 public static void main(String[] args) throws Exception {
  pa=ProjectAccessorFactory.getProjectAccessor();
  try {
   pa.open(new FileInputStream(args[0]));
   pa.getTransactionManager().beginTransaction();
   basic=pa.getModelEditorFactory().getBasicModelEditor();
   ed=pa.getDiagramEditorFactory().getSequenceDiagramEditor();
   // Work on a new project, preserving all earlier deliverables.
   for(INamedElement x:pa.findElements(ISequenceDiagram.class)) basic.delete(x);
   IPackage revision=basic.createPackage(pa.getProject(),"RevisaoOrientador20261014");
   for(String line:Files.readAllLines(Path.of(args[1]),StandardCharsets.UTF_8)){
    if(line.isBlank())continue;
    String[] raw=line.split("\t",-1), a=new String[raw.length];
    a[0]=raw[0];for(int i=1;i<a.length;i++)a[i]=decode(raw[i]);
    switch(a[0]){
     case "D": {
      finishDiagram(); frames.clear();
      IPackage pack=basic.createPackage(revision,a[1]);
      d=ed.createSequenceDiagram(pack,"Gerenciar "+a[1]);ed.setDiagram(d);
      String[] names={a[2],"Tela"+a[1],"Controle"+a[1],"Repositorios"};
      String[] stereo={"actor","boundary","control","entity"};
      double[] xs={65,350,820,1290};ll=new INodePresentation[4];
      for(int i=0;i<4;i++){
       IClass c=basic.createClass(pack,names[i]);c.addStereotype(stereo[i]);
       ll[i]=ed.createLifeline("",xs[i]);((ILifeline)ll[i].getModel()).setBase(c);
       ll[i].setProperty("notation_type","icon");ll[i].setProperty("lifeline_length","30000");
      }
      d.setProperty("message_index_visibility","false"); y=170; sectionId=null;
      break;
     }
     case "S":
      finishSection();sectionId=a[1];sectionTitle=a[2];sectionStart=y;
      ed.createText(a[1]+"  "+a[2]+"\n"+a[3],new Point2D.Double(32,y+36));y+=115;break;
     case "A":call(0,1,a[1],a[2]);break;
     case "U":call(1,0,a[1],a[2]);break;
     case "H":request=call(1,2,a[1],a[2]);break;
     case "Q": {ILinkPresentation q=call(2,3,a[1],a[2]);reply(q,a[3]);break;}
     case "V": {ILinkPresentation q=call(2,2,a[1],a[2]);reply(q,a[3]);break;}
     case "R":reply(request,a[1]);break;
     case "B": {
      double start=y;y+=60;
      request=call(1,2,a[1],a[2]);
      ILinkPresentation v=call(2,2,a[3],a[4]);reply(v,a[5]);
      reply(request,a[6]);call(1,0,a[7],"");
      frames.add(new Frame("break",a[8],start,y+20));y+=60;break;
     }
     case "N":ed.createText(a[1],new Point2D.Double(35,y));y+=70;break;
     default:throw new IllegalArgumentException(a[0]);
    }
   }
   finishDiagram(); pa.getTransactionManager().endTransaction();
   pa.saveAs(args[2]);pa.close();
   pa.open(new FileInputStream(args[2]));
   INamedElement[] saved=pa.findElements(ISequenceDiagram.class);
   if(saved.length!=5)throw new IllegalStateException("Esperados cinco diagramas");
   Path imageDir=Path.of(args[3]);Files.createDirectories(imageDir);
   for(INamedElement e:saved){
    ISequenceDiagram diagram=(ISequenceDiagram)e;int lives=0,msg=0,returns=0,breaks=0;
    for(IPresentation p:diagram.getPresentations()){
     if(p.getModel() instanceof ILifeline)lives++;
     if(p.getModel() instanceof IMessage m){msg++;if(m.isReturnMessage())returns++;}
     if(p.getModel() instanceof ICombinedFragment f && f.isBreak()){
      breaks++;
      for(IInteractionOperand o:f.getInteractionOperands()) {
       if(o.getMessages().length<3)throw new IllegalStateException("Fragmento vazio "+o.getGuard());
       for(IMessage m:o.getMessages()) {
        if(m.getName().startsWith("HTTP 200")||m.getName().startsWith("HTTP 201"))
         throw new IllegalStateException("Sucesso no caminho de erro");
       }
      }
     }
    }
    if(lives!=4||breaks<5||returns<10)throw new IllegalStateException("Estrutura incompleta");
    System.out.println("VERIFICADO "+diagram.getName()+" participantes="+lives+" mensagens="+msg+" retornos="+returns+" desvios="+breaks);
    System.out.println("BOUNDS "+diagram.getName()+" "+diagram.getBoundRect());
   }
   Files.write(Path.of(args[4]),sections,StandardCharsets.UTF_8);
  } finally { if(pa.getTransactionManager().isInTransaction())pa.getTransactionManager().abortTransaction();pa.close(); }
  System.exit(0);
 }
}
