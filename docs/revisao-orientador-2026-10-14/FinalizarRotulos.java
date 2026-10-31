import com.change_vision.jude.api.inf.project.*;
import com.change_vision.jude.api.inf.model.*;
import com.change_vision.jude.api.inf.presentation.*;
import java.io.*;
import java.util.*;
public class FinalizarRotulos{
 public static void main(String[] args)throws Exception{
  ProjectAccessor pa=ProjectAccessorFactory.getProjectAccessor();
  try{
   pa.open(new FileInputStream(args[0]));pa.getTransactionManager().beginTransaction();
   for(INamedElement element:pa.findElements(ISequenceDiagram.class)){
    ISequenceDiagram d=(ISequenceDiagram)element;
    String entity=d.getName().endsWith("Usuários")?"Usuario":d.getName().endsWith("Ambientes")?"Ambiente":d.getName().endsWith("Recursos")?"Recurso":d.getName().endsWith("Regras")?"Regra":"Reserva";
    for(IPresentation p:d.getPresentations())if(p.getModel() instanceof IMessage m){
     String name=m.getName().replace("List<Entidade>","List<"+entity+">").replace("List<Response>","List<"+entity+"Response>");
     if(name.equals("RecursoService.findAllByIds"))name="validar seleção de recursos";
     if(!name.equals(m.getName()))m.setName(name);
    }
   }
   pa.getTransactionManager().endTransaction();pa.saveAs(args[0]);
   System.out.println("Rótulos de tipos e seleção de recursos conferidos.");
  }finally{if(pa.getTransactionManager().isInTransaction())pa.getTransactionManager().abortTransaction();pa.close();}
  System.exit(0);
 }
}
