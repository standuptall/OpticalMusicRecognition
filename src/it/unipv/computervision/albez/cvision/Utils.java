package it.unipv.computervision.albez.cvision;

import java.awt.*;
import java.awt.image.BufferedImage;

public class Utils {
    public static boolean[][] bufferedImageToBooleanMap(BufferedImage image, boolean foregroundBlack) {
        int width = image.getWidth();
        int height = image.getHeight();

        // Standard [y][x]: prima dimensione = height (righe), seconda = width (colonne)
        boolean[][] ret = new boolean[height][width];
        int[] rgb = image.getRGB(0, 0, width, height, null, 0, width);
        var value = foregroundBlack ? 0xFF000000 : 0xFFFFFFFF;
        for (int i = 0; i < rgb.length; i++) {
            int x = i % width;
            int y = i / width;
            // (rgb[i] & 0x00FFFFFF) == 0 gestisce il nero puro ignorando il canale alpha
            ret[y][x] = (rgb[i]  ==  value);
        }
        return ret;
    }
    public static boolean[][] getBoundedMap(boolean[][] map, Rectangle r){
        var ret = new boolean[r.height][r.width];
        var rigaN = 0;
        var colonnaN = 0;
        int c;
        for(int riga =r.y; riga<r.y+r.height-1; riga++) {
            for (int colonna = r.x; colonna < r.x + r.width; colonna++) {
                if(map[riga][colonna])
                    c = 0;
                ret[rigaN][colonnaN] = map[riga][colonna];
                colonnaN++;
            }
            colonnaN = 0;
            rigaN++;
        }

        return ret;
    }
}