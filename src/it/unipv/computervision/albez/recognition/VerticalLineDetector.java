package it.unipv.computervision.albez.recognition;

import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class VerticalLineDetector {

    double percentageTolerance;
    private final BufferedImage binaryImage;

    public VerticalLineDetector(BufferedImage binaryImage, double percentageTolerance){
        this.binaryImage = binaryImage;
        this.percentageTolerance = percentageTolerance;
    }

    public BufferedImage getBinaryImage() {
        return binaryImage;
    }
    public Line2D[] getLines(){
        int[] verti = new int[binaryImage.getWidth()];
        //costruisco immagine 1D
        int[] rgb = binaryImage.getRGB(0, 0, binaryImage.getWidth(), binaryImage.getHeight(), null, 0, binaryImage.getWidth());
        for(int i =0;i< rgb.length;i++){

            var colonna = i % binaryImage.getWidth();
            if(rgb[i] == 0xFF000000)
                verti[colonna]++;
        }
        int c = 0;
        var spazi = new ArrayList<Integer>();
        spazi.add(0);
//        var ret = new Line2D[0];
//        //adesso scandaglio l'arrray appena creato. Se è coperto per + del 70%, allora è una riga.
//        int contatorePentagramma = 0;
//        int[] currentElem = new int[2];
//        for(int i =0;i<verti.length;i++){
//            if(((double)verti[i] / binaryImage.getWidth()) > percentageTolerance){
//                contatorePentagramma++;
//                if(currentElem[0] == 0)
//                    currentElem[0]= i;
//                //vado avanti fino al prossimo spazio bianco, magari la linea è spessa tanti pixel
//                while(i<verti.length && ((double)verti[i] / binaryImage.getWidth()) > percentageTolerance )
//                    i++;
//                if(contatorePentagramma == 5) {
//                    contatorePentagramma = 0;
//                    currentElem[1] = i-currentElem[0]; //height
//                    spazi.add(currentElem[1]/4); //4 spazi
//                    ret.add(currentElem);
//                    currentElem = new int[2];
//                }
//            }
//        }
        return new Line2D[0];
    }
}
