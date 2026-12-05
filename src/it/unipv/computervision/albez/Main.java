package it.unipv.computervision.albez;

import it.unipv.computervision.albez.cvision.Binarization;
import it.unipv.computervision.albez.cvision.BinaryMorphology;
import it.unipv.computervision.albez.cvision.StructuringElement;
import it.unipv.computervision.albez.music.FraMartino;
import it.unipv.computervision.albez.music.Melody;
import it.unipv.computervision.albez.recognition.NoteRecognizer;
import it.unipv.computervision.albez.recognition.StaffRemover;
import it.unipv.computervision.albez.ui.ImageFrame;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;


public class Main {
    public static void main(String[] args) {
        String currentPath = null;
        try {
            currentPath = new File(".").getCanonicalPath();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        System.out.println((currentPath));
        BufferedImage image = null;
        try {
            image = ImageIO.read(new File(currentPath+"\\perelisa.jpg"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        var grayImage = Binarization.getGrayImage(image);
        var binaryImage = Binarization.getBinaryImage(grayImage,120);

        //HistogramFrame histogramFrame = new HistogramFrame(binaryImage.Histogram,"Istogramma");

        var binaryImageForSoebel = Binarization.getBinaryImage(binaryImage.BinaryImage,120);
        StaffRemover horizontalProjection = new StaffRemover(binaryImageForSoebel.BinaryImage,0.5);
        var staffs = horizontalProjection.getStaff();
        horizontalProjection.removeStaffLines();
        var immaginePulita = horizontalProjection.getBinaryImage();
        BinaryMorphology binaryMorphology = new BinaryMorphology(immaginePulita);
        binaryMorphology.setStructuringElement(StructuringElement.croce());
        binaryMorphology.dilate();
        ImageFrame imageFrame = new ImageFrame(binaryMorphology.getBinaryImage(),"Avvoltoio"); //già solo con threshold va bene
        NoteRecognizer recognizer = new NoteRecognizer(binaryMorphology.getBinaryImage(),staffs);
        Melody m  = recognizer.getMelody();
        //horizontalProjection.show();
        //test dilatioon
//        BufferedImage imageTestDilate = new BufferedImage(10,10, BufferedImage.TYPE_BYTE_BINARY);
//        var bianco = new int[100];
//        for (int i =0;i<100;i++)
//            bianco[i] = 0xFFFFFFFF;
//        imageTestDilate.setRGB(0,0,10,10,bianco,0,10);
//        imageTestDilate.setRGB(4,4,0xFF000000);
//        imageTestDilate.setRGB(5,4,0xFF000000);
//        imageTestDilate.setRGB(6,4,0xFF000000);
//        imageTestDilate.setRGB(4,5,0xFF000000);
//        imageTestDilate.setRGB(5,5,0xFF000000);
//        imageTestDilate.setRGB(6,5,0xFF000000);
//        imageTestDilate.setRGB(4,6,0xFF000000);
//        imageTestDilate.setRGB(5,6,0xFF000000);
//        imageTestDilate.setRGB(6,6,0xFF000000);
//        try {
//            ImageIO.write(imageTestDilate, "png", new File("C:\\Progetti\\DHL\\originale.png"));
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }

        //FraMartino fraMartino = new FraMartino();
        //fraMartino.play();


        //horizontalProjection.removeStaffLinesSmart(binaryImageForSoebel.BinaryImage,penti,10);
//        var soebel = new Soebel(binaryImage.BinaryImage);
//        var mergedImage = soebel.applyModule();
        BufferedReader r = new BufferedReader(
                new InputStreamReader(System.in));

        try {
            String s = r.readLine();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}