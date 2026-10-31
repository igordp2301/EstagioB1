import com.change_vision.jude.api.inf.project.*;
import com.change_vision.jude.api.inf.model.*;
import com.change_vision.jude.api.inf.presentation.*;
import java.io.*;import java.util.*;import java.nio.file.*;import java.nio.charset.StandardCharsets;
public class VerificarSimplicidade {
 static record Snapshot(List<String> lanes,List<String> messages,int validations,int errors,int fragments,double height,double width){}
 static Map<String,Snapshot> read(ProjectAccessor pa,String path)throws Exception{
  pa.open(new FileInputStream(path));Map<String,Snapshot> all=new TreeMap<>();
  for(INamedElement e:pa.findElements(ISequenceDiagram.class)){
   ISequenceDiagram d=(ISequenceDiagram)e;List<String> lanes=new ArrayList<>(),msgs=new ArrayList<>();int vals=0,errs=0,fragments=0;
   for(IPresentation p:d.getPresentations()){
    if(p.getModel() instanceof ILifeline l)lanes.add(l.getBase().getName()+"|"+((INodePresentation)p).getLocation().getX());
    if(p.getModel() instanceof IMessage m){
     if(m.getName().startsWith("validar"))vals++;
     else if(m.getName().equals("informarErroValidacao")||m.getName().equals("exibirMensagemDeErro"))errs++;
     else msgs.add(m.getName()+"|"+m.getArgument()+"|"+m.isReturnMessage()+"|"+m.isAsynchronous());
    }
    if(p.getModel() instanceof ICombinedFragment cf){
     fragments++;if(!cf.isBreak())throw new IllegalStateException("Only one simple break is allowed");
     IInteractionOperand o=cf.getInteractionOperands()[0];if(o.getMessages().length!=2)throw new IllegalStateException("Expected exactly two messages in simple error: "+o.getMessages().length);
     for(IMessage m:o.getMessages())if(m.getName().equals("save")||m.getName().startsWith("20"))throw new IllegalStateException("Persistence or success in error branch");
    }
   }
   Collections.sort(lanes);Collections.sort(msgs);all.put(d.getName(),new Snapshot(lanes,msgs,vals,errs,fragments,d.getBoundRect().getHeight(),d.getBoundRect().getWidth()));
  }pa.close();return all;
 }
 public static void main(String[] args)throws Exception{
  ProjectAccessor pa=ProjectAccessorFactory.getProjectAccessor();try{
   Map<String,Snapshot> before=read(pa,args[0]),after=read(pa,args[1]);if(!before.keySet().equals(after.keySet())||after.size()!=5)throw new IllegalStateException("Diagram names changed");
   List<String> lines=new ArrayList<>();
   for(String name:before.keySet()){
    Snapshot a=before.get(name),b=after.get(name);
    if(!a.lanes.equals(b.lanes)||a.lanes.size()!=4)throw new IllegalStateException("Participants or layout changed: "+name);
    if(!a.messages.equals(b.messages))throw new IllegalStateException("Original messages changed: "+name);
    if(b.fragments!=1||b.errors!=2||b.validations<2||b.validations>5)throw new IllegalStateException("Too many alternative flows: "+name);
    if(b.height>a.height+450||b.width>a.width+100)throw new IllegalStateException("Diagram expanded too much: "+name);
    String line=name+"\t"+a.messages.size()+"\t"+b.validations+"\t"+b.fragments+"\t"+Math.round(a.height)+"\t"+Math.round(b.height);lines.add(line);System.out.println(line);
   }
   Files.write(Path.of(args[2]),lines,StandardCharsets.UTF_8);System.out.println("PASS: five diagrams, original operations preserved, one simple error branch each.");
  }finally{pa.close();}System.exit(0);
 }
}
