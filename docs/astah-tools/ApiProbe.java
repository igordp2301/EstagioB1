import com.change_vision.jude.api.inf.project.*;
import com.change_vision.jude.api.inf.editor.*;
import com.change_vision.jude.api.inf.model.*;
import com.change_vision.jude.api.inf.presentation.*;
import java.io.*;
import java.awt.geom.*;
public class ApiProbe {
 public static void main(String[] args) throws Exception {
  ProjectAccessor p=ProjectAccessorFactory.getProjectAccessor();
  try {
   p.open(new FileInputStream(args[0]));
   p.getTransactionManager().beginTransaction();
   SequenceDiagramEditor e=p.getDiagramEditorFactory().getSequenceDiagramEditor();
   ISequenceDiagram d=e.createSequenceDiagram(p.getProject(), "Probe");
   INodePresentation a=e.createLifeline("A",100), b=e.createLifeline("B",700);
   a.setProperty("lifeline_length","1000");b.setProperty("lifeline_length","1000");
   ILinkPresentation c=e.createMessage("request",a,b,140);
   ILinkPresentation nested=e.createMessage("query",c.getTarget(),a,180);
   e.createReturnMessage("data",nested); e.createReturnMessage("HTTP 200",c);
   ILinkPresentation c2=e.createMessage("request",a,b,320);
   ILinkPresentation nested2=e.createMessage("handleError",c2.getTarget(),b,360);
   e.createReturnMessage("ApiErrorResponse",nested2);e.createReturnMessage("HTTP 500",c2);
   INodePresentation f=e.createCombinedFragment("","alt",new Point2D.Double(60,600),750,350);
   ICombinedFragment cf=(ICombinedFragment)f.getModel();
   cf.getInteractionOperands()[0].setGuard("success");
   cf.addInteractionOperand("","failure");
   f.setProperty("operand.1.length","160");
   f.setLocation(new Point2D.Double(60,100));
   p.getTransactionManager().endTransaction();
   p.saveAs(args[1]);
   System.out.println("SAVED");
   for(IInteractionOperand o:cf.getInteractionOperands()) System.out.println("GUARD "+o.getGuard()+" MESSAGES "+o.getMessages().length);
  } finally {p.close();}
  System.exit(0);
 }
}
