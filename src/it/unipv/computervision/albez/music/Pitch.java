package it.unipv.computervision.albez.music;

public enum Pitch {
    // Ottava 1
    DO1("Do1", "C1", 1, 24),
    RE1("Re1", "D1", 1, 26),
    MI1("Mi1", "E1", 1, 28),
    FA1("Fa1", "F1", 1, 29),
    SOL1("Sol1", "G1", 1, 31),
    LA1("La1", "A1", 1, 33),
    SI1("Si1", "B1", 1, 35),

    // Ottava 2
    DO2("Do2", "C2", 2, 36),
    RE2("Re2", "D2", 2, 38),
    MI2("Mi2", "E2", 2, 40),
    FA2("Fa2", "F2", 2, 41),
    SOL2("Sol2", "G2", 2, 43),
    LA2("La2", "A2", 2, 45),
    SI2("Si2", "B2", 2, 47),

    // Ottava 3
    DO3("Do3", "C3", 3, 48),
    RE3("Re3", "D3", 3, 50),
    MI3("Mi3", "E3", 3, 52),
    FA3("Fa3", "F3", 3, 53),
    SOL3("Sol3", "G3", 3, 55),
    LA3("La3", "A3", 3, 57),
    SI3("Si3", "B3", 3, 59),

    // Ottava 4 (DO4 = Do centrale, LA4 = 440.0 Hz)
    DO4("Do4", "C4", 4, 60),
    RE4("Re4", "D4", 4, 62),
    MI4("Mi4", "E4", 4, 64),
    FA4("Fa4", "F4", 4, 65),
    SOL4("Sol4", "G4", 4, 67),
    LA4("La4", "A4", 4, 69),
    SI4("Si4", "B4", 4, 71),

    // Ottava 5
    DO5("Do5", "C5", 5, 72),
    RE5("Re5", "D5", 5, 74),
    MI5("Mi5", "E5", 5, 76),
    FA5("Fa5", "F5", 5, 77),
    SOL5("Sol5", "G5", 5, 79),
    LA5("La5", "A5", 5, 81),
    SI5("Si5", "B5", 5, 83),

    // Ottava 6
    DO6("Do6", "C6", 6, 84);

    private static final Pitch[] VALUES = values();
    private static final double STANDARD_A4_HZ = 440.0;

    private final String italianName;
    private final String englishName;
    private final int octave;
    private final int midiNote;
    private final double frequencyHz;

    Pitch(String italianName, String englishName, int octave, int midiNote) {
        this.italianName = italianName;
        this.englishName = englishName;
        this.octave = octave;
        this.midiNote = midiNote;
        this.frequencyHz = STANDARD_A4_HZ * Math.pow(2.0, (midiNote - 69) / 12.0);
    }

    public String getItalianName() { return italianName; }
    public String getEnglishName() { return englishName; }
    public int getOctave() { return octave; }
    public int getMidiNote() { return midiNote; }
    public double getFrequencyHz() { return frequencyHz; }

    /**
     * Permette di ricalcolare la frequenza se si usa un diapason diverso da 440 Hz (es. 442 Hz).
     */
    public double getFrequencyHz(double a4TuningHz) {
        return a4TuningHz * Math.pow(2.0, (midiNote - 69) / 12.0);
    }

    /**
     * Ricava la nota partendo dallo step verticale sul pentagramma.
     * @param step 0 = prima linea in alto, +1 = primo spazio, -1 = spazio sopra la prima linea, ecc.
     * @param topLinePitch nota corrispondente alla prima linea in alto (FA5 in chiave di violino, LA3 in chiave di basso)
     */
    public static Pitch fromStaffStep(int step, Pitch topLinePitch) {
        int targetIndex = topLinePitch.ordinal() - step;
        if (targetIndex < 0 || targetIndex >= VALUES.length) {
            throw new IllegalArgumentException("Nota fuori dal range dell'enum: step=" + step);
        }
        return VALUES[targetIndex];
    }
}