package it.unipv.computervision.albez.cvision.hough;

import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RotatedHoughEllipseTransform {

    public static class EllipseCenter {
        public final int xc;
        public final int yc;
        public final double a;
        public final double b;
        public final double angleDeg;
        public final int votes;

        public EllipseCenter(int xc, int yc, double a, double b, double angleDeg, int votes) {
            this.xc = xc;
            this.yc = yc;
            this.a = a;
            this.b = b;
            this.angleDeg = angleDeg;
            this.votes = votes;
        }

        @Override
        public String toString() {
            return String.format("Ellipse [center=(%d, %d), a=%.1f, b=%.1f, angle=%.1f° CCW, votes=%d]",
                    xc, yc, a, b, angleDeg, votes);
        }
    }

    /**
     * Rileva il centro (xc, yc) di ellissi con semiassi noti a, b
     * ruotate in senso antiorario di angleDeg gradi (es. 25.0).
     *
     * @param binaryImage matrice [height][width] con origine (0,0) in alto a sinistra
     * @param a           semiasse lungo l'asse maggiore (a 0° è orizzontale)
     * @param b           semiasse lungo l'asse minore (a 0° è verticale)
     * @param angleDeg    rotazione visiva in senso antiorario in gradi (es. 25.0)
     * @param threshold   voti minimi per confermare l'ellisse
     */
    public static List<EllipseCenter> detectRotatedEllipses(
            boolean[][] binaryImage, double a, double b, double angleDeg, int threshold) {

        int height = binaryImage.length;
        int width = binaryImage[0].length;

        int[][] accumulator = new int[height][width];

        // Numero di campioni sull'ellisse dimensionato sul perimetro (Ramanujan)
        double perimeter = Math.PI * (3 * (a + b) - Math.sqrt((3 * a + b) * (a + 3 * b)));
        int angleSteps = Math.max(36, (int) Math.ceil(perimeter));

        // Angolo in radianti (segno negativo perché l'asse Y dell'immagine punta verso il basso)
        double alphaRad = -Math.toRadians(angleDeg);
        double cosAlpha = Math.cos(alphaRad);
        double sinAlpha = Math.sin(alphaRad);

        // Pre-calcolo degli offset ruotati (-x_rot, -y_rot)
        int[] dx = new int[angleSteps];
        int[] dy = new int[angleSteps];
        double dt = (2.0 * Math.PI) / angleSteps;

        for (int k = 0; k < angleSteps; k++) {
            double t = k * dt;
            double xLocal = a * Math.cos(t);
            double yLocal = b * Math.sin(t);

            // Rotazione 2D del punto sull'ellisse
            double xRot = xLocal * cosAlpha - yLocal * sinAlpha;
            double yRot = xLocal * sinAlpha + yLocal * cosAlpha;

            // Offset dal bordo verso il centro
            dx[k] = (int) Math.round(-xRot);
            dy[k] = (int) Math.round(-yRot);
        }

        // 1. Fase di votazione: identica al caso non ruotato, zero trigonometria nel loop
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (binaryImage[y][x]) {
                    int prevXc = Integer.MIN_VALUE;
                    int prevYc = Integer.MIN_VALUE;

                    for (int k = 0; k < angleSteps; k++) {
                        int xc = x + dx[k];
                        int yc = y + dy[k];

                        if (xc == prevXc && yc == prevYc) continue;
                        prevXc = xc;
                        prevYc = yc;

                        if (xc >= 0 && xc < width && yc >= 0 && yc < height) {
                            accumulator[yc][xc]++;
                        }
                    }
                }
            }
        }

        // 2. Estrazione dei picchi con Non-Maximum Suppression (intorno 5x5)
        List<EllipseCenter> results = new ArrayList<>();
        for (int yc = 2; yc < height - 2; yc++) {
            for (int xc = 2; xc < width - 2; xc++) {
                int votes = accumulator[yc][xc];
                if (votes >= threshold && isLocalMax5x5(accumulator, xc, yc)) {
                    //verifico che ci siano abbastanza punti "complementari" e non appartenenti

                    results.add(new EllipseCenter(xc, yc, a, b, angleDeg, votes));
                }
            }
        }
        // 3. bisogna togliere le ellissi troppo ravvicinate. Posso farlo togliendo tutte quelle che si sovrappongono
        List<RotatedHoughEllipseTransform.EllipseCenter> pulite =
                filterOverlapping(results, 0.7, false);

        return pulite;
    }
    public static List<RotatedHoughEllipseTransform.EllipseCenter> filterOverlapping(
            List<RotatedHoughEllipseTransform.EllipseCenter> ellipses,
            double overlapThreshold,
            boolean useExactGeometry) {

        if (ellipses == null || ellipses.isEmpty()) {
            return new ArrayList<>();
        }

        // 1. Crea una copia e ordina per 'votes' decrescente (chi ha più voti vince)
        List<RotatedHoughEllipseTransform.EllipseCenter> sorted = new ArrayList<>(ellipses);
        sorted.sort(Comparator.comparingInt((RotatedHoughEllipseTransform.EllipseCenter e) -> e.votes).reversed());

        List<RotatedHoughEllipseTransform.EllipseCenter> kept = new ArrayList<>();

        // Pre-calcola le Area geometriche solo se richiesto (ottimizzazione per evitare di ricalcolarle nel ciclo)
        List<Area> keptAreas = new ArrayList<>();

        for (RotatedHoughEllipseTransform.EllipseCenter candidate : sorted) {
            boolean isOverlapping = false;
            Area candidateArea = useExactGeometry ? createEllipseArea(candidate) : null;

            for (int i = 0; i < kept.size(); i++) {
                RotatedHoughEllipseTransform.EllipseCenter existing = kept.get(i);


                    if (isOverlappingFast(candidate, existing, overlapThreshold)) {
                        isOverlapping = true;
                        break;
                    }

            }

            // Se non si sovrappone a nessuna ellisse già confermata, la teniamo
            if (!isOverlapping) {
                kept.add(candidate);
                if (useExactGeometry) {
                    keptAreas.add(candidateArea);
                }
            }
        }

        return kept;
    }
    private static Area createEllipseArea(RotatedHoughEllipseTransform.EllipseCenter e) {
        Ellipse2D ellipse = new Ellipse2D.Double(-e.a, -e.b, 2.0 * e.a, 2.0 * e.b);
        AffineTransform transform = new AffineTransform();
        transform.translate(e.xc, e.yc);
        transform.rotate(Math.toRadians(-e.angleDeg));
        return new Area(transform.createTransformedShape(ellipse));
    }
    private static boolean isOverlappingFast(
            RotatedHoughEllipseTransform.EllipseCenter e1,
            RotatedHoughEllipseTransform.EllipseCenter e2,
            double threshold) {

        double dx = e1.xc - e2.xc;
        double dy = e1.yc - e2.yc;
        double distance = Math.hypot(dx, dy);

        // Raggio medio delle due ellissi
        double r1 = (e1.a + e1.b) / 2.0;
        double r2 = (e2.a + e2.b) / 2.0;

        // Se la distanza è minore della somma dei raggi moltiplicata per la soglia, si sovrappongono
        return distance < (r1 + r2) * threshold;
    }
    private static boolean isLocalMax5x5(int[][] acc, int xc, int yc) {
        int val = acc[yc][xc];
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                if (dx == 0 && dy == 0) continue;
                if (acc[yc + dy][xc + dx] > val) return false;
            }
        }
        return true;
    }
}