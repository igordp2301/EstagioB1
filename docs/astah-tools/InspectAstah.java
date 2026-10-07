import com.change_vision.jude.api.inf.project.*;
import com.change_vision.jude.api.inf.model.*;
import com.change_vision.jude.api.inf.presentation.*;
import java.io.*;
import java.util.*;

public class InspectAstah {
    public static void main(String[] args) throws Exception {
        ProjectAccessor pa = ProjectAccessorFactory.getProjectAccessor();
        try {
            pa.open(new FileInputStream(args[0]));
            System.out.println("ASTAH " + pa.getAstahEdition() + " " + pa.getAstahVersion() + " API " + pa.getAstahAPIVersion());
            for (INamedElement e : pa.findElements(ISequenceDiagram.class)) {
                ISequenceDiagram d = (ISequenceDiagram)e;
                System.out.println("DIAGRAM " + d.getName());
                for (IPresentation p : d.getPresentations()) {
                    if(p.getType().equals("Lifeline") || p.getType().equals("Frame")) System.out.println("PROPERTIES " + p.getLabel() + " " + p.getProperties());
                    if(p.getModel() instanceof ICombinedFragment) {
                        for(IInteractionOperand o: ((ICombinedFragment)p.getModel()).getInteractionOperands())
                            System.out.println("OPERAND " + o.getGuard() + " messages=" + o.getMessages().length);
                    }
                    String pos = p instanceof INodePresentation ? ((INodePresentation)p).getRectangle().toString() : Arrays.toString(((ILinkPresentation)p).getAllPoints());
                    String model = p.getModel() instanceof INamedElement ? ((INamedElement)p.getModel()).getName() : "";
                    if(!p.getType().equals("Activation")) System.out.println(p.getID()+" "+p.getType()+" name="+model+" label="+p.getLabel()+" pos="+pos);
                    if(p.getModel() instanceof IMessage) {
                        IMessage m=(IMessage)p.getModel();
                        System.out.println("  MESSAGE " + m.getSource().getName()+" -> "+m.getTarget().getName()+" return="+m.isReturnMessage()+" arg="+m.getArgument());
                    }
                }
            }
            for(INamedElement e : pa.findElements(IUseCase.class)) {
                System.out.println("USECASE " + e.getName() + " DEFINITION " + e.getDefinition());
            }
        } finally { pa.close(); }
        System.exit(0);
    }
}
