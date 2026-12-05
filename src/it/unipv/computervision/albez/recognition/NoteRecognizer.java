package it.unipv.computervision.albez.recognition;

import it.unipv.computervision.albez.cvision.hough.RotatedHoughEllipseTransform;
import it.unipv.computervision.albez.cvision.Utils;
import it.unipv.computervision.albez.music.Melody;
import it.unipv.computervision.albez.ui.ImageFrame;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.util.List;

public class NoteRecognizer {
    private final BufferedImage binaryImage;
    StaffCollection staffs;
    int spacing = 0;

    public NoteRecognizer(BufferedImage binaryImage, StaffCollection staffs) {
        this.binaryImage = binaryImage;
        this.staffs = staffs;

    }

    public Melody getMelody() {
        //devo dividere rgb monodimensionale in tanti rettangoli.
        var booleanMap = Utils.bufferedImageToBooleanMap(binaryImage);
        var pieces = getPieces();
        //adesso che ho "i pezzi" di immagine li devo scansionare per creare la melodia
        for(var piece : pieces){
            var boundedMap = Utils.getBoundedMap(booleanMap,piece);
            int spaziatura = staffs.spacing-5 ;
            var note = RotatedHoughEllipseTransform.detectRotatedEllipses(boundedMap,spaziatura*1.4,spaziatura,25,25);
            //var linee = new VerticalLineDetector(binaryImage,0.5).getLines();
            new ImageFrame(drawEllipsesInBlue(boundedMap,note,2),"");
        }
        return new Melody();

    }
    public static BufferedImage drawEllipsesInBlue(
            boolean[][] binaryImage,
            List<RotatedHoughEllipseTransform.EllipseCenter> ellipses,
            float strokeWidth) {

        int height = binaryImage.length;
        int width = binaryImage[0].length;

        // 1. Crea immagine RGB (con 1 solo canale binario non potresti disegnare in blu)
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        // 2. Copia i pixel binari: true -> Bianco (0xFFFFFF), false -> Nero (0x000000)
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = binaryImage[y][x] ? 0xFFFFFF : 0x000000;
                output.setRGB(x, y, rgb);
            }
        }

        // 3. Disegna ogni ellisse in blu usando Graphics2D
        Graphics2D g2d = output.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(Color.BLUE); // RGB (0, 0, 255)
        g2d.setStroke(new BasicStroke(strokeWidth));

        for (RotatedHoughEllipseTransform.EllipseCenter e : ellipses) {
            AffineTransform oldTransform = g2d.getTransform();

            // Sposta l'origine sul centro (xc, yc) e ruota in senso antiorario (-angleDeg in coordinate schermo)
            g2d.translate(e.xc, e.yc);
            g2d.rotate(Math.toRadians(-e.angleDeg));

            // Disegna l'ellisse centrata nella nuova origine (0, 0)
            // Ellipse2D richiede l'angolo in alto a sinistra (-a, -b) e le dimensioni totali (2a, 2b)
            Ellipse2D shape = new Ellipse2D.Double(-e.a, -e.b, 2.0 * e.a, 2.0 * e.b);
            g2d.draw(shape);

            // (Opzionale) Disegna un piccolo punto/croce al centro dell'ellisse
            g2d.fillRect(-1, -1, 3, 3);

            // Ripristina la trasformazione per la prossima ellisse
            g2d.setTransform(oldTransform);
        }

        g2d.dispose();
        return output;
    }
    private Rectangle[] getPieces(){
        var ret = new Rectangle[staffs.size()];
        var i = 0;
        for(int[] pp : staffs){
            int startingY = i == 0 ? 0 : staffs.get(i)[0]  - (staffs.get(i)[0] - staffs.get(i-1)[1])/2;
            int height = i == staffs.size()-1
                    ? binaryImage.getHeight()- startingY
                    :  (staffs.get(i+1)[0] - staffs.get(i)[1]) * 2 ;
            ret[i++] = new Rectangle(0,startingY,binaryImage.getWidth(),height);
        }
        return ret;
    }
}
