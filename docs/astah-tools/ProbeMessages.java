import com.change_vision.jude.api.inf.project.*;
import com.change_vision.jude.api.inf.editor.*;
import com.change_vision.jude.api.inf.model.*;
import com.change_vision.jude.api.inf.presentation.*;
import java.io.*;
public class ProbeMessages {
 public static void main(String[] args) throws Exception {
  ProjectAccessor p=ProjectAccessorFactory.getProjectAccessor();
  try {
   p.open(new FileInputStream(args[0]));
   p.getTransactionManager().beginTransaction();
   SequenceDiagramEditor e=p.getDiagramEditorFactory().getSequenceDiagramEditor();
   ISequenceDiagram d=(ISequenceDiagram)p.findElements(ISequenceDiagram.class,"Probe")[0]; e.setDiagram(d);
   INodePresentation a=null,b=null;
   for(IPresentation q:d.getPresentations()) if(q.getModel() instanceof ILifeline) {if(((ILifeline)q.getModel()).getName().equals("A"))a=(INodePresentation)q;else b=(INodePresentation)q;}
   ILinkPresentation c=e.createMessage("request",a,b,140);
   ILinkPresentation nested=e.createMessage("query",c.getTarget(),a,180);
   e.createReturnMessage("data",nested); e.createReturnMessage("HTTP 200",c);
   ILinkPresentation c2=e.createMessage("request",a,b,320);
   ILinkPresentation nested2=e.createMessage("handleError",c2.getTarget(),b,360);
   e.createReturnMessage("ApiErrorResponse",nested2);e.createReturnMessage("HTTP 500",c2);
   p.getTransactionManager().endTransaction();p.saveAs(args[1]);System.out.println("SAVED MESSAGES");
  } finally {p.close();}
  System.exit(0);
 }
}
