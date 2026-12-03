package it.unipv.computervision.albez.cvision;

import it.unipv.computervision.albez.ui.ImageFrame;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;

public class BinaryMorphology {
    private final BufferedImage binaryImage;
    private StructuringElement structuringElement = StructuringElement.croce();

    public BinaryMorphology(BufferedImage binaryImage) {
        this.binaryImage = binaryImage;
    }

    public BufferedImage getBinaryImage() {
        return binaryImage;
    }

    public StructuringElement getStructuringElement() {
        return structuringElement;
    }

    public void setStructuringElement(StructuringElement structuringElement) {
        this.structuringElement = structuringElement;
    }

    public void erode() {
        // sarebbe AND
    }

    public void dilate() {
        int width = binaryImage.getWidth();
        int height = binaryImage.getHeight();

        int[] src = binaryImage.getRGB(0, 0, width, height, null, 0, width);
        int[] dst = new int[src.length];
        Arrays.fill(dst, 0xFFFFFFFF); // Sfondo bianco con alfa pieno

        for (int i = 0; i < src.length; i++) {
            var x = i % width;
            var y = i / width;
            doJob(src, dst, i, x, y);
        }
        binaryImage.setRGB(0, 0, width, height, dst, 0, width);
    }

    private void doJob(int[] src, int[] dst, int i, int x, int y) {
        if ((src[i] & 0x00FFFFFF) == 0) { // Se il pixel sorgente è nero
            int relativeX = structuringElement.getRelativeX(x);
            int relativeY = structuringElement.getRelativeY(y);
            for (int X = relativeX; X < relativeX + structuringElement.getWidth(); X++) {
                for (int Y = relativeY; Y < relativeY + structuringElement.getHeight(); Y++) {
                    if (structuringElement.isActiveAtRelative(X, Y)) {
                        setValueXY(dst, X, Y);
                    }
                }
            }
        }
    }

    private void setValueXY(int[] dst, int x, int y) {
        if (x >= binaryImage.getWidth() || y >= binaryImage.getHeight() || x < 0 || y < 0) {
            return;
        }
        var index = y * binaryImage.getWidth() + x; // + x, non + y
        dst[index] = 0xFF000000;
    }

    public void show() {
        var finalImage = new ImageFrame(binaryImage, "Finally");
    }

    public void save(String s) {
        try {
            ImageIO.write(binaryImage, "png", new File(s));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}