package it.unipv.computervision.albez.cvision.hough;

import java.util.ArrayList;
import java.util.List;

public class HoughGeneralized {

    private static final int DIREZIONI = 36;       // fette da 10 gradi
    private static final double SOGLIA = 1.2;      // voti minimi / punti del modello

    public static class Risultato {
        public String nome = "NESSUNA";
        public double punteggio, scala;
        public int x, y, larghezza, altezza;       // riquadro trovato
    }

    /** Punti di bordo: {x, y, direzione del gradiente}. */
    private static List<int[]> bordi(boolean[][] b) {
        int h = b.length, w = b[0].length;
        List<int[]> punti = new ArrayList<>();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (!b[y][x]) continue;
                if (v(b, x - 1, y) == 1 && v(b, x + 1, y) == 1
                        && v(b, x, y - 1) == 1 && v(b, x, y + 1) == 1) continue; // interno
                int gx = 0, gy = 0;                 // gradiente su finestra 5x5
                for (int dy = -2; dy <= 2; dy++)
                    for (int dx = -2; dx <= 2; dx++) {
                        gx += dx * v(b, x + dx, y + dy);
                        gy += dy * v(b, x + dx, y + dy);
                    }
                double a = Math.atan2(gy, gx) + Math.PI;
                punti.add(new int[]{x, y, (int) (a / (2 * Math.PI) * DIREZIONI) % DIREZIONI});
            }
        }
        return punti;
    }

    private static int v(boolean[][] b, int x, int y) {
        return y >= 0 && y < b.length && x >= 0 && x < b[0].length && b[y][x] ? 1 : 0;
    }

    public static List<Risultato> cerca(boolean[][] img, boolean[][] modello, String nome, double sogliaHough) {
        int h = img.length, w = img[0].length;
        int mh = modello.length, mw = modello[0].length;
        double cx = mw / 2.0, cy = mh / 2.0;       // punto di riferimento

        // R-table: per ogni direzione, gli spostamenti verso il riferimento
        List<List<double[]>> rTable = new ArrayList<>();
        for (int i = 0; i < DIREZIONI; i++) rTable.add(new ArrayList<>());
        List<int[]> puntiModello = bordi(modello);
        for (int[] p : puntiModello) rTable.get(p[2]).add(new double[]{cx - p[0], cy - p[1]});

        List<int[]> puntiImg = bordi(img);
        var ret = new ArrayList<Risultato>();
        for (int k = 10; k <= 30; k++) {           // scale da 0.50 a 1.50
            double s = k * 0.05;
            int[][] acc = new int[h][w];
            for (int[] p : puntiImg) {
                for (int d = -1; d <= 1; d++) {    // tolleranza di una fetta
                    for (double[] r : rTable.get((p[2] + d + DIREZIONI) % DIREZIONI)) {
                        int x = (int) Math.round(p[0] + s * r[0]);
                        int y = (int) Math.round(p[1] + s * r[1]);
                        if (x >= 0 && x < w && y >= 0 && y < h) acc[y][x]++;
                    }
                }
            }
            for (int y = 1; y < h - 1; y++) {
                for (int x = 1; x < w - 1; x++) {
                    int voti = 0;                  // somma 3x3: assorbe gli arrotondamenti
                    for (int dy = -1; dy <= 1; dy++)
                        for (int dx = -1; dx <= 1; dx++) voti += acc[y + dy][x + dx];
                    double punteggio = (double) voti / puntiModello.size();
                    if (punteggio > sogliaHough) {
                        Risultato best = new Risultato();
                        best.punteggio = punteggio;
                        best.scala = s;
                        best.nome = nome;
                        best.larghezza = (int) Math.round(mw * s);
                        best.altezza = (int) Math.round(mh * s);
                        best.x = x - best.larghezza / 2;
                        best.y = y - best.altezza / 2;
                        ret.add(best);
                    }
                }
            }
        }
        return ret;
    }

    /** Tra i riquadri sovrapposti tiene solo quello col punteggio migliore. */
    public static List<Risultato> unifica(List<Risultato> tutti, double maxSovrapposizione) {
        var ordinati = new ArrayList<>(tutti);
        ordinati.sort((a, b) -> Double.compare(b.punteggio, a.punteggio));
        var tenuti = new ArrayList<Risultato>();
        for (Risultato r : ordinati) {
            if (tenuti.stream().noneMatch(t -> sovrapposizione(r, t) > maxSovrapposizione)) {
                tenuti.add(r);
            }
        }
        return tenuti;
    }

    /** Area in comune divisa per l'area del riquadro più piccolo (0..1). */
    private static double sovrapposizione(Risultato a, Risultato b) {
        int w = Math.min(a.x + a.larghezza, b.x + b.larghezza) - Math.max(a.x, b.x);
        int h = Math.min(a.y + a.altezza, b.y + b.altezza) - Math.max(a.y, b.y);
        if (w <= 0 || h <= 0) return 0;
        return (double) (w * h)
                / Math.min(a.larghezza * a.altezza, b.larghezza * b.altezza);
    }
}