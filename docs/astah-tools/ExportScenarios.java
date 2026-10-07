import com.change_vision.jude.api.inf.project.*;
import com.change_vision.jude.api.inf.model.*;
import com.change_vision.jude.api.inf.presentation.*;
import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;

public class ExportScenarios {
    public static void main(String[] args) throws Exception {
        ProjectAccessor pa = ProjectAccessorFactory.getProjectAccessor();
        try {
            pa.open(new FileInputStream(args[0]));
            for (INamedElement element : pa.findElements(ISequenceDiagram.class)) {
                ISequenceDiagram d = (ISequenceDiagram)element;
                String namespace = ((INamedElement)d.getOwner()).getName();
                File sourceFile = new File(new File(args[1], namespace), d.getName() + ".png");
                BufferedImage source = ImageIO.read(sourceFile);
                List<INodePresentation> sections = new ArrayList<>();
                double offset = 0;
                for (IPresentation p : d.getPresentations()) {
                    if(p.getType().equals("Frame")) offset = 9 - ((INodePresentation)p).getLocation().getY();
                    if(p.getModel() instanceof ICombinedFragment) {
                        ICombinedFragment f = (ICombinedFragment)p.getModel();
                        if(f.isOpt() && f.getInteractionOperands()[0].getGuard().startsWith("cenario escolhido:"))
                            sections.add((INodePresentation)p);
                    }
                }
                sections.sort(Comparator.comparingDouble(p -> p.getLocation().getY()));
                File outDir = new File(new File(args[1], namespace), "cenarios");
                outDir.mkdirs();
                for(int i = 0; i < sections.size(); i++) {
                    INodePresentation section = sections.get(i);
                    int start = Math.max(130, (int)(section.getLocation().getY() + offset) - 8);
                    int end = Math.min(source.getHeight(), (int)(section.getLocation().getY() + section.getHeight() + offset) + 8);
                    BufferedImage out = new BufferedImage(source.getWidth(), 130 + end - start, BufferedImage.TYPE_INT_RGB);
                    Graphics2D g = out.createGraphics();
                    g.drawImage(source.getSubimage(0, 0, source.getWidth(), 130), 0, 0, null);
                    // Repeat only participant headers, not a clipped global note.
                    g.setColor(Color.WHITE);
                    g.fillRect(1900, 25, source.getWidth() - 1910, 105);
                    g.drawImage(source.getSubimage(0, start, source.getWidth(), end - start), 0, 130, null);
                    g.dispose();
                    File file = new File(outDir, String.format("%02d-%s.png", i + 1,
                        new String[]{"listar", "cadastrar", "editar", "inativar", "ativar", "erros"}[i]));
                    ImageIO.write(out, "png", file);
                    System.out.println("CENARIO " + file + " " + out.getWidth() + "x" + out.getHeight());
                }
            }
        } finally { pa.close(); }
        System.exit(0);
    }
}
