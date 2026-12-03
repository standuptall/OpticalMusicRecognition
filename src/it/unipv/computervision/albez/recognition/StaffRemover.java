package it.unipv.computervision.albez.recognition;

import it.unipv.computervision.albez.ui.ImageFrame;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class StaffRemover {
    private final BufferedImage binaryImage;
    private int spacing; //spazio tra le righe

    double percentageTolerance;
    public StaffRemover(BufferedImage binaryImage, double percentageTolerance){
        this.binaryImage = binaryImage;
        this.percentageTolerance = percentageTolerance;
    }

    public BufferedImage getBinaryImage() {
        return binaryImage;
    }

    public int getSpacing() {
        return spacing;
    }

    /*
            Ritorna un array bidimensionale, composto dal numero di pentagrammi orizzontali nel foglio mentre l'altro array sono due elementi: il primo è coordinata verticale y e
            l'altro è la sua altezza (height)
             */
    public StaffCollection getStaff(){
        int[] horiz = new int[binaryImage.getHeight()];
        //costruisco immagine 1D
        int[] rgb = binaryImage.getRGB(0, 0, binaryImage.getWidth(), binaryImage.getHeight(), null, 0, binaryImage.getWidth());
        for(int i =0;i< rgb.length;i++){

            var riga = i / binaryImage.getWidth();
            if(rgb[i] == 0xFF000000)
                horiz[riga]++;
        }
        int c = 0;
        var spazi = new ArrayList<Integer>();
        spazi.add(0);
        var ret = new StaffCollection();
        //adesso scandaglio l'arrray appena creato. Se è coperto per + del 70%, allora è una riga.
        int contatorePentagramma = 0;
        int[] currentElem = new int[2];
        for(int i =0;i<horiz.length;i++){
            if(((double)horiz[i] / binaryImage.getWidth()) > percentageTolerance){
                contatorePentagramma++;
                if(currentElem[0] == 0)
                    currentElem[0]= i;
                //vado avanti fino al prossimo spazio bianco, magari la linea è spessa tanti pixel
                while(i<horiz.length && ((double)horiz[i] / binaryImage.getWidth()) > percentageTolerance )
                    i++;
                if(contatorePentagramma == 5) {
                    contatorePentagramma = 0;
                    currentElem[1] = i-currentElem[1]; //height
                    ret.add(currentElem);
                    currentElem = new int[2];
                    spazi.add(0);
                }
            } else if (contatorePentagramma>0){ //per misurare gli spazi tra le linee
                spazi.set(spazi.size()-1,spazi.get(spazi.size()-1)+1); //semplice incremento
            }
        }
        ret.spacing = (int)Math.floor(spazi.stream().mapToDouble(Number::doubleValue).average().orElse(0.0));
        return ret;
    }
    public void removeStaffLines() {
        int[] horiz = new int[binaryImage.getHeight()];
        //costruisco immagine 1D
        int[] rgb = binaryImage.getRGB(0, 0, binaryImage.getWidth(), binaryImage.getHeight(), null, 0, binaryImage.getWidth());
        for(int i =0;i< rgb.length;i++){

            var riga = i / binaryImage.getWidth();
            if(rgb[i] == 0xFF000000)
                horiz[riga]++;
        }
        var ret = new ArrayList<int[]>();
        //adesso scandaglio l'arrray appena creato. Se è coperto per + del 70%, allora è una riga.
        for(int i =0;i<horiz.length;i++) {
            if(((double)horiz[i] / binaryImage.getWidth()) > percentageTolerance) { //ho una riga qui
                for(int c=0;c< binaryImage.getWidth();c++)
                    rgb[i* binaryImage.getWidth()+c] = 0xFFFFFFFF;
            }
        }
        binaryImage.setRGB(0,0,binaryImage.getWidth(),binaryImage.getHeight(),rgb,0,binaryImage.getWidth());
    }
    public void show(){

        var finalImage = new ImageFrame(binaryImage,"Finally");
    }
    private boolean isBlack(BufferedImage img, int x, int y) {
        return (img.getRGB(x, y) & 0xFF) < 128;
    }



}
