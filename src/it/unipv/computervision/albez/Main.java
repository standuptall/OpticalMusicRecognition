package it.unipv.computervision.albez;

import it.unipv.computervision.albez.cvision.Binarization;
import it.unipv.computervision.albez.cvision.BinaryMorphology;
import it.unipv.computervision.albez.cvision.StructuringElement;
import it.unipv.computervision.albez.music.Melody;
import it.unipv.computervision.albez.music.Player;
import it.unipv.computervision.albez.recognition.NoteRecognizer;
import it.unipv.computervision.albez.recognition.StaffRemover;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;


public class Main {
    public static void main(String[] args) {
        fraMartino();
        //mameli();
        //perElisa();
    }

    public static void perElisa(){
        try {
            String currentPath = null;
            try {
                currentPath = new File(".").getCanonicalPath();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            System.out.println((currentPath));
            BufferedImage image = null;
            try {
                image = ImageIO.read(new File(currentPath + "\\perelisa.jpg"));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            //parametri
            var binarizationThreshold = 120;
            var percentageToleranceForStaff = 0.5;
            var grayImage = Binarization.getGrayImage(image);
            var binaryImage = Binarization.getBinaryImage(grayImage, binarizationThreshold);
            StaffRemover horizontalProjection = new StaffRemover(binaryImage.BinaryImage, percentageToleranceForStaff);
            var staffs = horizontalProjection.getStaff();
            horizontalProjection.removeStaffLines();
            var immaginePulita = horizontalProjection.getBinaryImage();
            BinaryMorphology binaryMorphology = new BinaryMorphology(immaginePulita);
            binaryMorphology.setStructuringElement(StructuringElement.croce());
            binaryMorphology.dilate();
            NoteRecognizer recognizer = new NoteRecognizer(binaryMorphology.getBinaryImage(), staffs);
            recognizer.getParameters().setForegroundBlack(true);
            recognizer.getParameters().setSpaceAddition(5);
            recognizer.getParameters().setNoteThreshold(30);
            recognizer.getParameters().setClefThreshold(1.8);
            recognizer.getParameters().setBemolleThreshold(1.8);
            recognizer.getParameters().setDiesisThreshold(1.8);
            Melody m = recognizer.getMelody();
            var p = new Player(true);
            p.play(m, 120);
            BufferedReader r = new BufferedReader(
                    new InputStreamReader(System.in));
            String s = r.readLine();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public static void fraMartino(){
        try {
            String currentPath = null;
            try {
                currentPath = new File(".").getCanonicalPath();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            System.out.println((currentPath));
            BufferedImage image = null;
            try {
                image = ImageIO.read(new File(currentPath + "\\framartino.png"));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            //parametri
            var binarizationThreshold = 120;
            var percentageToleranceForStaff = 0.5;
            var grayImage = Binarization.getGrayImage(image);
            var binaryImage = Binarization.getBinaryImage(grayImage, binarizationThreshold);
            StaffRemover horizontalProjection = new StaffRemover(binaryImage.BinaryImage, percentageToleranceForStaff);
            var staffs = horizontalProjection.getStaff();
            horizontalProjection.removeStaffLines();
            var immaginePulita = horizontalProjection.getBinaryImage();
            BinaryMorphology binaryMorphology = new BinaryMorphology(immaginePulita);
            binaryMorphology.setStructuringElement(StructuringElement.croce());
            binaryMorphology.dilate();
            NoteRecognizer recognizer = new NoteRecognizer(binaryMorphology.getBinaryImage(), staffs);
            recognizer.getParameters().setForegroundBlack(true);
            recognizer.getParameters().setSpaceAddition(4);
            recognizer.getParameters().setNoteThreshold(45);
            recognizer.getParameters().setClefThreshold(1.8);
            recognizer.getParameters().setBemolleThreshold(1.8);
            recognizer.getParameters().setDiesisThreshold(1.8);
            Melody m = recognizer.getMelody();
            var p = new Player(true);
            p.play(m, 120);
            BufferedReader r = new BufferedReader(
                    new InputStreamReader(System.in));
            String s = r.readLine();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public static void mameli(){
        try {
            String currentPath = null;
            try {
                currentPath = new File(".").getCanonicalPath();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            System.out.println((currentPath));
            BufferedImage image = null;
            try {
                image = ImageIO.read(new File(currentPath + "\\mameli.png"));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            //parametri
            var binarizationThreshold = 200;
            var percentageToleranceForStaff = 0.5;
            var grayImage = Binarization.getGrayImage(image);
            var binaryImage = Binarization.getBinaryImage(grayImage, binarizationThreshold);
            StaffRemover horizontalProjection = new StaffRemover(binaryImage.BinaryImage, percentageToleranceForStaff);
            var staffs = horizontalProjection.getStaff();
            horizontalProjection.removeStaffLines();
            var immaginePulita = horizontalProjection.getBinaryImage();
//            BinaryMorphology binaryMorphology = new BinaryMorphology(immaginePulita);
//            binaryMorphology.setStructuringElement(StructuringElement.croce());
//            binaryMorphology.dilate();
            NoteRecognizer recognizer = new NoteRecognizer(immaginePulita, staffs);
            recognizer.getParameters().setForegroundBlack(true);
            recognizer.getParameters().setSpaceAddition(3);
            recognizer.getParameters().setNoteThreshold(25);
            recognizer.getParameters().setClefThreshold(1.8);
            recognizer.getParameters().setBemolleThreshold(1.8);
            recognizer.getParameters().setDiesisThreshold(1.8);
            Melody m = recognizer.getMelody();
            var p = new Player(true);
            p.play(m, 120);
            BufferedReader r = new BufferedReader(
                    new InputStreamReader(System.in));
            String s = r.readLine();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}