import com.change_vision.jude.api.inf.project.*;
import com.change_vision.jude.api.inf.editor.*;
import com.change_vision.jude.api.inf.model.*;
import java.awt.geom.Point2D;

public class ClassApiProbe {
    public static void main(String[] args) throws Exception {
        ProjectAccessor p = ProjectAccessorFactory.getProjectAccessor();
        try {
            p.create();
            p.getTransactionManager().beginTransaction();
            BasicModelEditor b = p.getModelEditorFactory().getBasicModelEditor();
            IClass c = b.createClass(p.getProject(), "Teste");
            b.createAttribute(c, "id", "UUID").setVisibility("private");
            ClassDiagramEditor e = p.getDiagramEditorFactory().getClassDiagramEditor();
            IClassDiagram d = e.createClassDiagram(p.getProject(), "Teste");
            e.setDiagram(d);
            e.createNodePresentation(c, new Point2D.Double(40, 40));
            p.getTransactionManager().endTransaction();
            p.saveAs(args[0]);
            System.out.println("NATIVE_SAVED " + args[0]);
        } finally { p.close(); }
        System.exit(0);
    }
}
