package it.unipv.computervision.albez.music;

public record Duration(int numerator, int denominator) {

    public Duration {
        if (denominator == 0) {
            throw new IllegalArgumentException("Il denominatore non può essere zero");
        }
        if (denominator < 0) {
            numerator = -numerator;
            denominator = -denominator;
        }
        int gcd = gcd(Math.abs(numerator), denominator);
        numerator /= gcd;
        denominator /= gcd;
    }

    // Somma due durate (es. legatura di valore tra due note)
    public Duration plus(Duration other) {
        int num = this.numerator * other.denominator + other.numerator * this.denominator;
        int den = this.denominator * other.denominator;
        return new Duration(num, den);
    }

    // Applica n punti di valore (1 punto = * 3/2, 2 punti = * 7/4, ecc.)
    public Duration addDots(int dots) {
        if (dots < 0) throw new IllegalArgumentException("Numero di punti negativo");
        if (dots == 0) return this;
        int factorNum = (1 << (dots + 1)) - 1; // 2^(n+1) - 1
        int factorDen = 1 << dots;             // 2^n
        return new Duration(this.numerator * factorNum, this.denominator * factorDen);
    }

    // Converte in millisecondi dato il tempo in BPM (riferito alla semiminima = 1/4)
    public long toMillis(double bpmQuarterNote) {
        double quarterNotes = (4.0 * numerator) / denominator;
        double secondsPerQuarter = 60.0 / bpmQuarterNote;
        return Math.round(quarterNotes * secondsPerQuarter * 1000.0);
    }

    private static int gcd(int a, int b) {
        while (b != 0) {
            int temp = b;
            b = a % b;
            a = temp;
        }
        return a;
    }

    @Override
    public String toString() {
        return numerator + "/" + denominator;
    }
}