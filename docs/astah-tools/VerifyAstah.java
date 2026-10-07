import com.change_vision.jude.api.inf.project.*;
import com.change_vision.jude.api.inf.model.*;
import com.change_vision.jude.api.inf.presentation.*;
import java.io.*;
import java.util.*;

public class VerifyAstah {
    static void require(boolean value, String detail) {
        if (!value) throw new IllegalStateException(detail);
    }

    public static void main(String[] args) throws Exception {
        ProjectAccessor pa = ProjectAccessorFactory.getProjectAccessor();
        try {
            pa.open(new FileInputStream(args[0]));
            INamedElement[] diagrams = pa.findElements(ISequenceDiagram.class);
            require(diagrams.length == 2, "Dois diagramas");
            for (INamedElement element : diagrams) {
                ISequenceDiagram d = (ISequenceDiagram) element;
                Set<String> names = new TreeSet<>();
                int replies = 0, messages = 0, breaks = 0, opts = 0, alts = 0;
                boolean user = ((INamedElement)d.getOwner()).getName().equals("SequenceUsuarios");
                require(d.getName().equals(user ? "Gerenciar Usu\u00e1rios" : "Gerenciar Ambientes"), "Titulo/namespace");
                for (IPresentation p : d.getPresentations()) {
                    if (p.getModel() instanceof ILifeline) names.add(((ILifeline)p.getModel()).getBase().getName());
                    if (p.getModel() instanceof IMessage) {
                        IMessage m = (IMessage)p.getModel();
                        messages++;
                        if (m.isReturnMessage()) replies++;
                        require(!m.getName().matches("(?i).*(delete|deletar|FindAmbientes|CreateAmbientes|UpdateAmbientes).*"), "Mensagem obsoleta");
                        if (!user) require(!m.getName().equals("findAmbientes"), "GET inventado para abrir modal");
                    }
                    if (p.getModel() instanceof ICombinedFragment) {
                        ICombinedFragment f = (ICombinedFragment)p.getModel();
                        if (f.isAlt()) {
                            alts++;
                            require(f.getInteractionOperands().length == 2, "Duas alternativas de lista");
                            for (IInteractionOperand op : f.getInteractionOperands()) require(op.getMessages().length == 1, "Mensagem no operando correto");
                        }
                        if (f.isOpt()) opts++;
                        if (f.isBreak()) breaks++;
                        for (IInteractionOperand op : f.getInteractionOperands()) {
                            String guard = op.getGuard();
                            for (IMessage m : op.getMessages()) {
                                if (guard.contains("hasText")) require(!m.getName().equals("save"), "Save fora do opt de senha");
                                if (f.isBreak() && !guard.contains("DataIntegrity")) require(!m.getName().equals("save"), "Erro sem save");
                                if (f.isBreak()) require(!m.getName().startsWith("HTTP 200") && !m.getName().startsWith("HTTP 201"), "Erro sem sucesso HTTP");
                            }
                        }
                    }
                }
                Set<String> expected = new TreeSet<>(Arrays.asList(user ?
                    new String[]{"Gestor", "TelaUsuarios", "ControleUsuarios", "Usuarios"} :
                    new String[]{"Gestor", "TelaAmbientes", "ControleAmbientes", "Ambientes"}));
                require(names.equals(expected), "Quatro participantes exatos");
                require(replies > 20 && alts == 1 && opts >= 7 && breaks >= 10, "Retornos e fragmentos presentes");
                System.out.println("VERIFICADO " + d.getName() + ": " + names + ", mensagens=" + messages +
                    ", retornos=" + replies + ", alt=" + alts + ", opt=" + opts + ", break=" + breaks);
            }
            System.out.println("TODAS AS VERIFICACOES PASSARAM");
        } finally { pa.close(); }
        System.exit(0);
    }
}
