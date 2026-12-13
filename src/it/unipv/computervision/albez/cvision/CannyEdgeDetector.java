package it.unipv.computervision.albez.cvision;

import it.unipv.computervision.albez.ui.ImageFrame;
import nu.pattern.OpenCV;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.Size;
import org.opencv.highgui.HighGui;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;

public class CannyEdgeDetector {
    BufferedImage outputImage;
    static {
        OpenCV.loadLocally();
    }
    public CannyEdgeDetector(String name){
        Mat src = Imgcodecs.imread(name);
        compute(src);
    }

    public BufferedImage getOutputImage() {
        return outputImage;
    }

    private void compute(Mat src){
        if (src.empty()) {
            throw new IllegalArgumentException("Impossibile caricare l'immagine di input.");
        }

        Mat gray = new Mat();
        Mat blurred = new Mat();
        Mat edges = new Mat();

        try {
            // 1. Conversione in scala di grigi (8-bit, 1 canale)
            Imgproc.cvtColor(src, gray, Imgproc.COLOR_BGR2GRAY);

            // 2. Riduzione del rumore con kernel Gaussiano 5x5 e sigma = 1.4
            Imgproc.GaussianBlur(gray, blurred, new Size(5, 5), 1.4);

            // 3. Estrazione bordi: T_low = 50, T_high = 150, Sobel 3x3, norma L2 esatta
            double lowThreshold = 50.0;
            double highThreshold = 150.0;
            int apertureSize = 3;
            boolean l2Gradient = true;

            Imgproc.Canny(blurred, edges, lowThreshold, highThreshold, apertureSize, l2Gradient);

            // Salvataggio mappa binaria (0 = non bordo, 255 = bordo)
            Imgcodecs.imwrite("edges_output.png", edges);
            outputImage = (BufferedImage) HighGui.toBufferedImage(edges);
        } finally {
            // Rilascio esplicito della memoria nativa C++
            src.release();
            gray.release();
            blurred.release();
            edges.release();
        }
    }
    public CannyEdgeDetector(BufferedImage binaryImage) {
        Mat src = bufferedImageToMat(binaryImage);
        compute(src);
    }
    public static Mat bufferedImageToMat(BufferedImage bi) {
        // Caso 1: immagine già in scala di grigi a 8 bit (1 canale)
        if (bi.getType() == BufferedImage.TYPE_BYTE_GRAY) {
            Mat mat = new Mat(bi.getHeight(), bi.getWidth(), CvType.CV_8UC1);
            byte[] data = ((DataBufferByte) bi.getRaster().getDataBuffer()).getData();
            mat.put(0, 0, data);
            return mat;
        }

        // Caso 2: qualsiasi altro formato (es. TYPE_INT_RGB, TYPE_INT_ARGB, TYPE_4BYTE_ABGR)
        // Viene convertito in TYPE_3BYTE_BGR per evitare ClassCastException su DataBufferInt
        BufferedImage bgrImage = bi;
        if (bi.getType() != BufferedImage.TYPE_3BYTE_BGR) {
            bgrImage = new BufferedImage(bi.getWidth(), bi.getHeight(), BufferedImage.TYPE_3BYTE_BGR);
            Graphics2D g = bgrImage.createGraphics();
            try {
                g.drawImage(bi, 0, 0, null);
            } finally {
                g.dispose();
            }
        }

        Mat mat = new Mat(bgrImage.getHeight(), bgrImage.getWidth(), CvType.CV_8UC3);
        byte[] data = ((DataBufferByte) bgrImage.getRaster().getDataBuffer()).getData();
        mat.put(0, 0, data);
        return mat;
    }
    public void show(){
        var finalImage = new ImageFrame(outputImage, "Finally");
    }

}
