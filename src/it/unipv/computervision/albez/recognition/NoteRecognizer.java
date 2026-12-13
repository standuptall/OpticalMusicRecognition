package it.unipv.computervision.albez.recognition;

import it.unipv.computervision.albez.cvision.Binarization;
import it.unipv.computervision.albez.cvision.hough.HoughGeneralized;
import it.unipv.computervision.albez.cvision.hough.RotatedHoughEllipseTransform;
import it.unipv.computervision.albez.cvision.Utils;
import it.unipv.computervision.albez.music.Duration;
import it.unipv.computervision.albez.music.Melody;
import it.unipv.computervision.albez.music.Note;
import it.unipv.computervision.albez.music.Pitch;
import it.unipv.computervision.albez.ui.ImageFrame;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static it.unipv.computervision.albez.cvision.hough.HoughGeneralized.cerca;

public class NoteRecognizer {

    private Parameters parameters;

    public Parameters getParameters() {
        return parameters;
    }

    private final BufferedImage binaryImage;
    StaffCollection staffs;
    int spacing = 0;

    public NoteRecognizer(BufferedImage binaryImage, StaffCollection staffs) {
        this.binaryImage = binaryImage;
        this.staffs = staffs;
        this.parameters = new Parameters();
    }

    public Melody getMelody() {
        try {
            //devo dividere rgb monodimensionale in tanti rettangoli.
            var ret = new Melody();
            var booleanMap = Utils.bufferedImageToBooleanMap(binaryImage, parameters.foregroundBlack);
            var pieces = getPieces();
            int count = 0;
            //adesso che ho "i pezzi" di immagine li devo scansionare per creare la melodia
            for (var piece : pieces) {
                var boundedMap = Utils.getBoundedMap(booleanMap, piece);
                var staffRelative = getPentagramma( count,piece.y);
                var chiavi = trova("chiaveviolino.png",boundedMap,"Violino",parameters.getClefThreshold());
                var ris = chiavi.getFirst();
                var bemolli = trova("bemolle.png",boundedMap,"bemolle",0,piece.width/4,parameters.getBemolleThreshold());
                var diesis = trova("diesis.png",boundedMap,"diesis",0,piece.width/4,parameters.getDiesisThreshold());
                //adesso devo aumentare di 35px SCALATI secondo immagine del bemolle, per individuare la posizione giusta sul rigo
                for(HoughGeneralized.Risultato r : diesis)
                    r.y += (35*r.scala);
                for(HoughGeneralized.Risultato r : bemolli)
                    r.y += (35*r.scala);
                List<Pitch> tonalitadiesis = getTonalita(diesis,staffRelative);
                List<Pitch> tonalitabemolle = getTonalita(bemolli,staffRelative);
                //tolgo la chiave
                for(int c = ris.x;c<ris.x+ ris.larghezza; c++)
                    for(int r = ris.y;r<ris.y + ris.altezza; r++)
                        boundedMap[r][c] = false;
                //tolgo bemolli
                for(var risu : bemolli){
                    for(int c = risu.x;c<risu.x+ risu.larghezza; c++)
                        for(int r = risu.y;r<risu.y + risu.altezza; r++)
                            boundedMap[r][c] = false;
                }
                //tolgo diesis
                for(var risu : diesis){
                    for(int c = risu.x;c<risu.x+ risu.larghezza; c++)
                        for(int r = risu.y;r<risu.y + risu.altezza; r++)
                            boundedMap[r][c] = false;
                }
                int spaziatura = staffs.spacing - parameters.spaceAddition;
                var note = RotatedHoughEllipseTransform.detectRotatedEllipses(boundedMap, spaziatura * 1.4, spaziatura, 25, parameters.noteThreshold);
                note.sort(Comparator.comparingInt(e -> e.xc));
                //ordino le note per x crescenti
                var linee = new VerticalLineDetector(boundedMap, 0.5).getLines();
                new ImageFrame(drawEllipsesInBlue(boundedMap, note, linee, 2), "");
                for (RotatedHoughEllipseTransform.EllipseCenter notEl : note) {
                    if(notEl.xc == 176 && notEl.yc==125)
                        notEl = notEl;
                    var nota = getNote(notEl, linee, staffRelative,tonalitadiesis,tonalitabemolle,boundedMap);
                    if (nota != null)
                        ret.addNote(nota);
                }
                count++;
            }
            return ret;
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    private List<HoughGeneralized.Risultato> trova(String image, boolean[][] map, String tag,int maxRows,int maxColumns,double soglia) throws IOException {
        if(maxRows == 0)
            maxRows = map.length;
        if(maxColumns == 0)
            maxRows = map[0].length;
        boolean[][] newMap = new boolean[maxRows][maxColumns];
        for(int r = 0;r<maxRows;r++)
            for(int c = 0;c<maxColumns;c++)
                newMap[r][c] = map[r][c];
        return trova(image,newMap,tag,soglia);
    }
    private List<HoughGeneralized.Risultato> trova(String image, boolean[][] map, String tag,double soglia) throws IOException {
        Binarization.BinarizationInfo bi = null;
        bi = Binarization.getBinaryImage(ImageIO.read(new File(image)),50);
        var booleanClef = Utils.bufferedImageToBooleanMap(bi.BinaryImage, true);
        var risultati = cerca(map, booleanClef, tag,soglia);
        var chiavi = HoughGeneralized.unifica(risultati, 0.3);
        return chiavi;
    }
    private Note getNote(RotatedHoughEllipseTransform.EllipseCenter notel, ArrayList<Line2D> linee, Rectangle staffRelative, List<Pitch> diesis, List<Pitch> bemolli, boolean[][] boundedMap){
        //dato un ellisse, viene confrontata con le linee verticali (gambi), se è una nota viene ritornata. Altrimenti null
        double rad = Math.toRadians(-notel.angleDeg);
        double cos = Math.cos(rad);
        double sin = Math.sin(rad);

        Point2D rightAnchor = new Point2D.Double(
                notel.xc + notel.a * cos,
                notel.yc + notel.a * sin
        );

        // Estremo sinistro dell'ellisse: (xc - a*cos, yc - a*sin)
        Point2D leftAnchor = new Point2D.Double(
                notel.xc - notel.a * cos,
                notel.yc - notel.a * sin
        );
        var tolerance  = 15 ;

        for (Line2D line : linee) {
            if (line == null) continue;

            Point2D p1 = line.getP1();
            Point2D p2 = line.getP2();
            Pitch pitch= Pitch.LA1;
            Duration duration = new Duration(1,4);
            // 2. Controlla il GAMBO A DESTRA (il gambo sale, quindi il punto in basso P_bottom tocca rightAnchor)
            Point2D bottomPoint = (p1.getY() > p2.getY()) ? p1 : p2;
            boolean gamboAlto = false;
            if (bottomPoint.distance(rightAnchor) <= tolerance) {
                pitch = getPitch(notel.xc,notel.yc,staffRelative,diesis,bemolli);
                if(pitch == Pitch.RE4)
                    gamboAlto = true;
                gamboAlto = true;
                duration = getDuration(notel.xc,notel.yc,gamboAlto,line,boundedMap);
            }

            // 3. Controlla il GAMBO A SINISTRA (il gambo scende, quindi il punto in alto P_top tocca leftAnchor)
            Point2D topPoint = (p1.getY() < p2.getY()) ? p1 : p2;
            if (topPoint.distance(leftAnchor) <= tolerance) {
                pitch = getPitch(notel.xc,notel.yc,staffRelative,diesis,bemolli);
                if(pitch == Pitch.RE4)
                    gamboAlto = false;
                gamboAlto = false;
                duration = getDuration(notel.xc,notel.yc,gamboAlto,line,boundedMap);
            }
            if(pitch != Pitch.LA1) //ho trovato il pitch quindi è una nota
                return new Note(pitch,duration);
        }
        return null;
    }

    private Duration getDuration(int xc, int yc, boolean gamboAlto, Line2D line, boolean[][] boundedMap) {
        //logica base:se è piena è una semiminima o  ancora più piccola, altrimenti è una minima
        if(boundedMap[yc][xc]) {
            //prima normalizzo la linea con Y crescenti
            if(line.getP1().getY()>line.getP2().getY())
                line.setLine(line.getP2(),line.getP1());   //swap
            var puntoTerminale = gamboAlto  ? line.getP1() : line.getP2();
            //adesso devo vedere se parte una linea da qui verso destra o verso sinistra
            var lineLength = Math.sqrt(Math.pow(line.getX2()-line.getX1(),2) + Math.pow(line.getY2() - line.getY1(),2));
            var denominatore = trovaCodette(puntoTerminale,gamboAlto,boundedMap,lineLength);
            return new Duration(1, denominatore);
        }
        else return new Duration(1,2);
    }

    private int trovaCodette(Point2D puntoTerminale, boolean gamboAlto, boolean[][] boundedMap, double lineLength) {
        var countCodette = 0;
        //per trovare le codette parto dal punto terminale e poi faccio un giro di 360° a 10° ciascuno per vedere se trovo una codetta
        //però devo escludere tutti gli angoli che non siano sub-orizzontali
        //orientativamente da 330° a 30°, poi da 150° a 210°
        for(int deg = 0;deg < 360; deg+=5){
            if(
                    (deg<=30) ||
                            (deg>=330) ||
                            (deg>=150 && deg<=210)
            ) {
                //equazione retta che passa da puntoTerminale con pendenza fissata
                var rad = deg * Math.PI / 180;
                var dimensione = (int) lineLength / 2 + 1;
                var arr = new boolean[dimensione];
                for (int x = 0; x < dimensione; x++) {
                    var newX = (int) puntoTerminale.getX() + (int) ((double) x * Math.cos(rad));
                    var newY = (int) (puntoTerminale.getY()- ((double) x * Math.sin(rad) ));
                    if (newY > 0 && newY < boundedMap.length && newX > 0 && newX < boundedMap[0].length)
                        arr[x] = boundedMap[newY][newX];
                }
                var countPos = 0;
                for (int i = 0; i < dimensione; i++)
                    if (arr[i])
                        countPos++;
                var percent = (double) countPos / dimensione;
                if (percent > 0.8) {
                    countCodette = 1;
                    break;
                }
            }
        }
        return (int)(Math.pow(2,countCodette + 2)); //modo elegante per esprimere denominatore
    }

    private List<Pitch> getTonalita(List<HoughGeneralized.Risultato> notes, Rectangle staffRelative) {
        var ret = new ArrayList<Pitch>();
        //divido altezza per 4 (a4 spazi) e poi faccio la metà per trovare lo step
        var step = staffRelative.height / 8;
        for(HoughGeneralized.Risultato dies : notes) {
            var diff = dies.y - staffRelative.y; //deve essere positiva
            if(diff< step)
                ret.add(Pitch.FA4);
            else if (diff< step*2)
                ret.add(Pitch.MI4);
            else if (diff< step*3) {
                ret.add(Pitch.RE4);
            } else if (diff< step*4) {
                ret.add(Pitch.DO4);
            } else if (diff< step*5)
                ret.add(Pitch.SI3);
            else if (diff < (step * 6))
                ret.add(Pitch.LA3);
            else if (diff< step*7)
                ret.add(Pitch.SOL3);
            else if (diff< step*8)
                ret.add(Pitch.FA3);
            else if (diff< step*9)
                ret.add(Pitch.MI3);
        }
        return ret;
    }
    private Pitch getPitch(int xc, int yc, Rectangle staffRelative, List<Pitch> diesis, List<Pitch> bemolli) {
        //divido altezza per 4 (a4 spazi) e poi faccio la metà per trovare lo step
        var ret = Pitch.LA1;
        var step = staffRelative.height / 8;
        if(yc < staffRelative.y) { //sopra il rigo{

        }
        else if (yc < staffRelative.y + staffRelative.height){ //dentro il rigo
            var diff = yc - staffRelative.y; //deve essere positiva
            if(diff< step)
                ret= Pitch.FA4;
            else if (diff< step*2)
                ret=  Pitch.MI4;
            else if (diff< step*3) {
                ret=  Pitch.RE4;
            } else if (diff< step*4) {
                ret=  Pitch.DO4;
            } else if (diff< step*5)
                ret=  Pitch.SI3;
            else if (diff < (step * 6))
                ret=  Pitch.LA3;
            else if (diff< step*7)
                ret=  Pitch.SOL3;
            else if (diff< step*8)
                ret=  Pitch.FA3;
            else if (diff< step*9)
                ret=  Pitch.MI3;
        } else{ //sotto il rigo
            var diff = yc - (staffRelative.y + staffRelative.height) ; //deve essere positiva
            if(diff< step)
                ret= Pitch.RE3;
            else if (diff< step*2)
                ret=  Pitch.DO3;
            else if (diff< step*3) {
                ret=  Pitch.SI2;
            } else if (diff< step*4) {
                ret=  Pitch.LA2;
            } else if (diff< step*5)
                ret=  Pitch.SOL2;
            else if (diff < (step * 6))
                ret=  Pitch.FA2;
            else if (diff< step*7)
                ret=  Pitch.MI2;
        }
        if(ret!=Pitch.LA1){
            var restoNota = ret.getMidiNote()%12; //per capire la nota "assoluta"
            if (diesis.stream().anyMatch(d->d.getMidiNote()%12 == restoNota)){
                ret = Pitch.fromMidiNote(ret.getMidiNote()+1); //aumentoi diesis
            } else if(bemolli.stream().anyMatch(d->d.getMidiNote()%12 == restoNota)){
                ret = Pitch.fromMidiNote(ret.getMidiNote()-1); //diminuisco bemolle
            }
        }


        return ret;
    }

    public static BufferedImage drawEllipsesInBlue(
            boolean[][] binaryImage,
            List<RotatedHoughEllipseTransform.EllipseCenter> ellipses,
            List<Line2D> linee,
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
        g2d.setColor(Color.green); // RGB (0, 0, 255)
        for (Line2D e : linee) {
            g2d.draw(e);
        }
        g2d.dispose();
        return output;
    }
    private Rectangle[] getPieces(){ //pezzi riferiti alle coordinate dell'immagine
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
    private Rectangle getPentagramma(int count,int startY){ //pentagramma riferito alle coordinate del pezzettino di pagina
        //aggiunto count per fare meno calcoli
        var staff = staffs.get(count);
        //semplicemente cambio le y e il width
        var rect = new Rectangle();
        rect.x = 0;
        rect.y = staff[0] - startY;
        rect.height = staff[1]-staff[0];
        return rect;
    }
    public class Parameters{

        private int spaceAddition;
        private int noteThreshold;
        private double clefThreshold;
        private double bemolleThreshold;
        private double diesisThreshold;

        public double getClefThreshold() {
            return clefThreshold;
        }

        public void setClefThreshold(double clefThreshold) {
            this.clefThreshold = clefThreshold;
        }

        public double getBemolleThreshold() {
            return bemolleThreshold;
        }

        public void setBemolleThreshold(double bemolleThreshold) {
            this.bemolleThreshold = bemolleThreshold;
        }

        public double getDiesisThreshold() {
            return diesisThreshold;
        }

        public void setDiesisThreshold(double diesisThreshold) {
            this.diesisThreshold = diesisThreshold;
        }

        public boolean isForegroundBlack() {
            return foregroundBlack;
        }

        public void setForegroundBlack(boolean foregroundBlack) {
            this.foregroundBlack = foregroundBlack;
        }

        public int getNoteThreshold() {
            return noteThreshold;
        }

        public void setNoteThreshold(int noteThreshold) {
            this.noteThreshold = noteThreshold;
        }

        public int getSpaceAddition() {
            return spaceAddition;
        }

        public void setSpaceAddition(int spaceAddition) {
            this.spaceAddition = spaceAddition;
        }

        private boolean foregroundBlack;

    }
}
