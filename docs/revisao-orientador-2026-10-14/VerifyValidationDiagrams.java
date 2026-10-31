import com.change_vision.jude.api.inf.project.*;
import com.change_vision.jude.api.inf.model.*;
import com.change_vision.jude.api.inf.presentation.*;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
public class VerifyValidationDiagrams {
 public static void main(String[] args)throws Exception{
  ProjectAccessor pa=ProjectAccessorFactory.getProjectAccessor();
  List<String> positions=new ArrayList<>();int totalBreaks=0;
  try{
   pa.open(new FileInputStream(args[0]));
   INamedElement[] ds=pa.findElements(ISequenceDiagram.class);
   if(ds.length!=5)throw new IllegalStateException("Cinco diagramas esperados");
   for(INamedElement e:ds){
    ISequenceDiagram d=(ISequenceDiagram)e;int ll=0,msg=0,returns=0,breaks=0,sections=0;
    for(IPresentation p:d.getPresentations()){
     if(p.getModel() instanceof ILifeline)ll++;
     if(p.getModel() instanceof IMessage m){msg++;if(m.isReturnMessage())returns++;}
     if(p.getModel() instanceof ICombinedFragment f){
      String guard=f.getInteractionOperands()[0].getGuard();
      if(f.isOpt()&&guard.startsWith("cenário independente ")){
       sections++;INodePresentation n=(INodePresentation)p;
       positions.add(d.getName()+"\t"+guard.substring("cenário independente ".length())+"\t"+n.getLocation().getY()+"\t"+(n.getLocation().getY()+n.getHeight()));
      }
      if(f.isBreak()){
       breaks++;
       for(IInteractionOperand o:f.getInteractionOperands()){
        if(o.getMessages().length<3)throw new IllegalStateException("Fragmento sem fluxo "+guard);
        for(IMessage m:o.getMessages())if(m.getName().startsWith("HTTP 200")||m.getName().startsWith("HTTP 201")||m.getName().endsWith(".save"))
         throw new IllegalStateException("Persistência/sucesso dentro de desvio "+guard);
        double validationY=-1,httpY=-1;
        Set<String> ids=new HashSet<>();for(IMessage m:o.getMessages())ids.add(m.getId());
        for(IPresentation p2:d.getPresentations())if(p2.getModel() instanceof IMessage m && ids.contains(m.getId())){
         double yy=((ILinkPresentation)p2).getAllPoints()[0].getY();
         if(m.getName().startsWith("HTTP "))httpY=Math.max(httpY,yy);
         if(!m.isReturnMessage() && m.getSource()==m.getTarget())validationY=Math.max(validationY,yy);
        }
        if(validationY>=0 && httpY<=validationY)throw new IllegalStateException("HTTP antes da validação: "+guard);
       }
      }
     }
    }
    if(ll!=4||returns<10||breaks<5)throw new IllegalStateException("Estrutura incompleta");
    totalBreaks+=breaks;
    System.out.println(d.getName()+" | participantes="+ll+" mensagens="+msg+" retornos="+returns+" desvios="+breaks+" cenarios="+sections+" bounds="+d.getBoundRect());
   }
   if(totalBreaks!=70||positions.size()!=35)throw new IllegalStateException("Cobertura divergente");
   Files.write(Path.of(args[1]),positions,StandardCharsets.UTF_8);
   System.out.println("PASSOU: 5 diagramas, 35 cenários, 70 desvios; sem persistência/sucesso nos caminhos de erro.");
  }finally{pa.close();}System.exit(0);
 }
}
