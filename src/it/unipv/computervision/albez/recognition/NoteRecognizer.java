package it.unipv.computervision.albez.recognition;

import it.unipv.computervision.albez.music.Melody;

import java.awt.*;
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
        int[] rgb = binaryImage.getRGB(0, 0, binaryImage.getWidth(), binaryImage.getHeight(), null, 0, binaryImage.getWidth());
        var pieces = getPieces();
        //adesso che ho "i pezzi" di immagine li devo scansionare per creare la melodia
        return new Melody();
    }
    private Rectangle[] getPieces(){
        var ret = new Rectangle[staffs.size()];
        var i = 0;
        for(int[] pp : staffs){
            int startingY = i == 0 ? 0 : ret[i-1].y+ret[i-1].height+1;
            int height = i == staffs.size()-1 ? binaryImage.getHeight()- staffs.get(i)[0]: (staffs.get(i+1)[0] - staffs.get(i)[0]);
            ret[i++] = new Rectangle(0,startingY,binaryImage.getWidth(),height);
        }
        return ret;
    }
}
