package it.unipv.computervision.albez.recognition;

import java.awt.Point;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class VerticalLineDetector {

    private static final double MIN_LINE_LENGTH = 30.0;
    private static final double DEFAULT_X_TOLERANCE = 5.0;

    double percentageTolerance;
    private final boolean[][] booleanMap;

    public VerticalLineDetector(boolean[][] booleanMap, double percentageTolerance) {
        this.booleanMap = booleanMap;
        this.percentageTolerance = percentageTolerance;
    }

    public boolean[][] getBooleanMap() {
        return booleanMap;
    }

    public ArrayList<Line2D> getLines() {
        return getLines(DEFAULT_X_TOLERANCE);
    }

    public ArrayList<Line2D> getLines(double xTolerance) {
        int rows = booleanMap.length;
        int cols = booleanMap[0].length;

        var rawLines = new ArrayList<Line2D>();

        // Trasposizione
        boolean[][] colonne = new boolean[cols][rows];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                colonne[c][r] = booleanMap[r][c];
            }
        }

        for (int colonna = 0; colonna < colonne.length; colonna++) {
            Line2D currentLine = null;
            for (int r = 0; r < colonne[colonna].length; r++) {
                if (colonne[colonna][r]) {
                    if (currentLine == null) {
                        currentLine = new Line2D.Double(new Point(colonna, r), new Point(colonna, r));
                    } else {
                        currentLine.setLine(currentLine.getP1(), new Point(colonna, r));
                    }
                } else if (currentLine != null) {
                    rawLines.add(new Line2D.Double(currentLine.getP1(), currentLine.getP2()));
                    currentLine = null;
                }
            }
            // Chiude eventuale linea che tocca il bordo inferiore
            if (currentLine != null) {
                rawLines.add(new Line2D.Double(currentLine.getP1(), currentLine.getP2()));
            }
        }

        // 1. Filtra le linee con lunghezza considerevole
        List<Line2D> longLines = rawLines.stream()
                .filter(d -> getLength(d) > MIN_LINE_LENGTH)
                .toList();

        // 2. Non-Maximum Suppression: tiene le più lunghe ed elimina quelle vicine/sovrapposte
        return suppressNearbyLines(longLines, xTolerance);
    }

    private ArrayList<Line2D> suppressNearbyLines(List<Line2D> lines, double xTolerance) {
        // Ordina dalla più lunga alla più corta
        List<Line2D> sorted = new ArrayList<>(lines);
        sorted.sort(Comparator.comparingDouble(VerticalLineDetector::getLength).reversed());

        ArrayList<Line2D> kept = new ArrayList<>();
        for (Line2D candidate : sorted) {
            boolean isDuplicate = false;
            for (Line2D existing : kept) {
                if (areCloseAndOverlapping(candidate, existing, xTolerance)) {
                    isDuplicate = true;
                    break;
                }
            }
            if (!isDuplicate) {
                kept.add(candidate);
            }
        }

        // (Opzionale) Riordina da sinistra a destra per comodità di lettura sullo spartito
        kept.sort(Comparator.comparingDouble(Line2D::getX1));
        return kept;
    }

    private static boolean areCloseAndOverlapping(Line2D a, Line2D b, double xTolerance) {
        // Controlla vicinanza orizzontale (entro 5 pixel)
        if (Math.abs(a.getX1() - b.getX1()) > xTolerance) {
            return false;
        }

        // Controlla se gli intervalli verticali [y1, y2] si sovrappongono (o distano al più 5 px)
        double overlapStart = Math.max(a.getY1(), b.getY1());
        double overlapEnd = Math.min(a.getY2(), b.getY2());
        return (overlapEnd - overlapStart) >= -xTolerance;
    }

    private static double getLength(Line2D line) {
        return line.getP2().getY() - line.getP1().getY();
    }
}