import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class ReviewImages {
    public static void main(String[] args) throws Exception {
        BufferedImage source = ImageIO.read(new File(args[0]));
        File dir = new File(args[1]);
        dir.mkdirs();
        System.out.println(source.getWidth() + "x" + source.getHeight());
        int step = 1000;
        for (int y = 0, n = 1; y < source.getHeight(); y += step, n++) {
            ImageIO.write(source.getSubimage(0, y, source.getWidth(), Math.min(step, source.getHeight() - y)),
                "png", new File(dir, String.format("parte-%02d.png", n)));
        }
    }
}
