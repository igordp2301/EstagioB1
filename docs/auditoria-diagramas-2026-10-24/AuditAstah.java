import com.change_vision.jude.api.inf.project.*;
import com.change_vision.jude.api.inf.model.*;
import com.change_vision.jude.api.inf.presentation.*;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class AuditAstah {
 static String esc(Object x){return String.valueOf(x).replace("\t"," ").replace("\r","").replace("\n","\\n");}
 static Object invoke(Object x,String method){try{return x.getClass().getMethod(method).invoke(x);}catch(Exception ex){return "";}}
 static String name(Object x){if(x instanceof ILifeline l)return l.getBase()==null?l.getName():l.getBase().getName();if(x instanceof INamedElement n)return n.getName();return String.valueOf(x);}
 public static void main(String[] args)throws Exception{
  ProjectAccessor pa=ProjectAccessorFactory.getProjectAccessor();List<String> out=new ArrayList<>();
  try{
   pa.open(new FileInputStream(args[0]));
   for(INamedElement e:pa.findElements(IClass.class)){
    IClass c=(IClass)e;
    for(IOperation op:c.getOperations()){
     List<String> params=new ArrayList<>();for(IParameter p:op.getParameters())params.add(p.getName()+":"+p.getTypeExpression());
     out.add("OP\t"+esc(c.getName())+"\t"+esc(op.getName())+"\t"+esc(String.join(",",params))+"\t"+esc(invoke(op,"getReturnTypeExpression"))+"\t"+esc(invoke(op,"getVisibility")));
    }
   }
   for(INamedElement e:pa.findElements(ISequenceDiagram.class)){
    ISequenceDiagram d=(ISequenceDiagram)e;
    for(IPresentation p:d.getPresentations()){
     if(p.getModel() instanceof ILifeline l)out.add("LIFE\t"+esc(d.getName())+"\t"+esc(name(l)));
     if(p.getModel() instanceof IMessage m){
      double y=0;if(p instanceof ILinkPresentation l&&l.getAllPoints().length>0)y=l.getAllPoints()[0].getY();
      out.add("MSG\t"+esc(d.getName())+"\t"+y+"\t"+esc(name(m.getSource()))+"\t"+esc(name(m.getTarget()))+"\t"+esc(m.getName())+"\t"+esc(m.getArgument())+"\t"+m.isReturnMessage()+"\t"+esc(p.getLabel()));
     }
     if(p.getType().equals("Note"))out.add("NOTE\t"+esc(d.getName())+"\t"+esc(p.getLabel()));
    }
   }
   Files.write(Path.of(args[1]),out,StandardCharsets.UTF_8);System.out.println("Exported "+out.size()+" records");
  }finally{pa.close();}System.exit(0);
 }
}
