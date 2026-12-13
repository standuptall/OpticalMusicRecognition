package it.unipv.computervision.albez.music;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public enum Pitch {
    // Ottava 1
    DO1("Do1", "C1", 1, 24, true),
    DO_DIESIS1("Do#1 / Reb1", "C#1 / Db1", 1, 25, false),
    RE1("Re1", "D1", 1, 26, true),
    RE_DIESIS1("Re#1 / Mib1", "D#1 / Eb1", 1, 27, false),
    MI1("Mi1", "E1", 1, 28, true),
    FA1("Fa1", "F1", 1, 29, true),
    FA_DIESIS1("Fa#1 / Solb1", "F#1 / Gb1", 1, 30, false),
    SOL1("Sol1", "G1", 1, 31, true),
    SOL_DIESIS1("Sol#1 / Lab1", "G#1 / Ab1", 1, 32, false),
    LA1("La1", "A1", 1, 33, true),
    LA_DIESIS1("La#1 / Sib1", "A#1 / Bb1", 1, 34, false),
    SI1("Si1", "B1", 1, 35, true),

    // Ottava 2
    DO2("Do2", "C2", 2, 36, true),
    DO_DIESIS2("Do#2 / Reb2", "C#2 / Db2", 2, 37, false),
    RE2("Re2", "D2", 2, 38, true),
    RE_DIESIS2("Re#2 / Mib2", "D#2 / Eb2", 2, 39, false),
    MI2("Mi2", "E2", 2, 40, true),
    FA2("Fa2", "F2", 2, 41, true),
    FA_DIESIS2("Fa#2 / Solb2", "F#2 / Gb2", 2, 42, false),
    SOL2("Sol2", "G2", 2, 43, true),
    SOL_DIESIS2("Sol#2 / Lab2", "G#2 / Ab2", 2, 44, false),
    LA2("La2", "A2", 2, 45, true),
    LA_DIESIS2("La#2 / Sib2", "A#2 / Bb2", 2, 46, false),
    SI2("Si2", "B2", 2, 47, true),

    // Ottava 3
    DO3("Do3", "C3", 3, 48, true),
    DO_DIESIS3("Do#3 / Reb3", "C#3 / Db3", 3, 49, false),
    RE3("Re3", "D3", 3, 50, true),
    RE_DIESIS3("Re#3 / Mib3", "D#3 / Eb3", 3, 51, false),
    MI3("Mi3", "E3", 3, 52, true),
    FA3("Fa3", "F3", 3, 53, true),
    FA_DIESIS3("Fa#3 / Solb3", "F#3 / Gb3", 3, 54, false),
    SOL3("Sol3", "G3", 3, 55, true),
    SOL_DIESIS3("Sol#3 / Lab3", "G#3 / Ab3", 3, 56, false),
    LA3("La3", "A3", 3, 57, true),
    LA_DIESIS3("La#3 / Sib3", "A#3 / Bb3", 3, 58, false),
    SI3("Si3", "B3", 3, 59, true),

    // Ottava 4 (DO4 = Do centrale, LA4 = 440.0 Hz)
    DO4("Do4", "C4", 4, 60, true),
    DO_DIESIS4("Do#4 / Reb4", "C#4 / Db4", 4, 61, false),
    RE4("Re4", "D4", 4, 62, true),
    RE_DIESIS4("Re#4 / Mib4", "D#4 / Eb4", 4, 63, false),
    MI4("Mi4", "E4", 4, 64, true),
    FA4("Fa4", "F4", 4, 65, true),
    FA_DIESIS4("Fa#4 / Solb4", "F#4 / Gb4", 4, 66, false),
    SOL4("Sol4", "G4", 4, 67, true),
    SOL_DIESIS4("Sol#4 / Lab4", "G#4 / Ab4", 4, 68, false),
    LA4("La4", "A4", 4, 69, true),
    LA_DIESIS4("La#4 / Sib4", "A#4 / Bb4", 4, 70, false),
    SI4("Si4", "B4", 4, 71, true),

    // Ottava 5
    DO5("Do5", "C5", 5, 72, true),
    DO_DIESIS5("Do#5 / Reb5", "C#5 / Db5", 5, 73, false),
    RE5("Re5", "D5", 5, 74, true),
    RE_DIESIS5("Re#5 / Mib5", "D#5 / Eb5", 5, 75, false),
    MI5("Mi5", "E5", 5, 76, true),
    FA5("Fa5", "F5", 5, 77, true),
    FA_DIESIS5("Fa#5 / Solb5", "F#5 / Gb5", 5, 78, false),
    SOL5("Sol5", "G5", 5, 79, true),
    SOL_DIESIS5("Sol#5 / Lab5", "G#5 / Ab5", 5, 80, false),
    LA5("La5", "A5", 5, 81, true),
    LA_DIESIS5("La#5 / Sib5", "A#5 / Bb5", 5, 82, false),
    SI5("Si5", "B5", 5, 83, true),

    // Ottava 6
    DO6("Do6", "C6", 6, 84, true);

    private static final Pitch[] VALUES = values();
    private static final Pitch[] NATURAL_VALUES = Arrays.stream(VALUES)
            .filter(Pitch::isNatural)
            .toArray(Pitch[]::new);
    private static final Map<Integer, Pitch> BY_MIDI_NOTE = new HashMap<>();
    private static final double STANDARD_A4_HZ = 440.0;

    static {
        for (Pitch pitch : VALUES) {
            BY_MIDI_NOTE.put(pitch.midiNote, pitch);
        }
    }

    private final String italianName;
    private final String englishName;
    private final int octave;
    private final int midiNote;
    private final double frequencyHz;
    private final boolean natural;

    Pitch(String italianName, String englishName, int octave, int midiNote, boolean natural) {
        this.italianName = italianName;
        this.englishName = englishName;
        this.octave = octave;
        this.midiNote = midiNote;
        this.frequencyHz = STANDARD_A4_HZ * Math.pow(2.0, (midiNote - 69) / 12.0);
        this.natural = natural;
    }

    public String getItalianName() { return italianName; }
    public String getEnglishName() { return englishName; }
    public int getOctave() { return octave; }
    public int getMidiNote() { return midiNote; }
    public double getFrequencyHz() { return frequencyHz; }
    public boolean isNatural() { return natural; }

    /**
     * Permette di ricalcolare la frequenza se si usa un diapason diverso da 440 Hz (es. 442 Hz).
     */
    public double getFrequencyHz(double a4TuningHz) {
        return a4TuningHz * Math.pow(2.0, (midiNote - 69) / 12.0);
    }

    /**
     * Ricava la nota naturale partendo dallo step verticale sul pentagramma.
     * @param step 0 = prima linea in alto, +1 = primo spazio, -1 = spazio sopra la prima linea, ecc.
     * @param topLinePitch nota naturale corrispondente alla prima linea in alto (FA5 in chiave di violino, LA3 in chiave di basso)
     */
    public static Pitch fromStaffStep(int step, Pitch topLinePitch) {
        if (!topLinePitch.isNatural()) {
            throw new IllegalArgumentException("topLinePitch deve essere una nota naturale: " + topLinePitch);
        }
        int naturalIndex = Arrays.binarySearch(NATURAL_VALUES, topLinePitch);
        int targetIndex = naturalIndex - step;
        if (targetIndex < 0 || targetIndex >= NATURAL_VALUES.length) {
            throw new IllegalArgumentException("Nota fuori dal range dell'enum: step=" + step);
        }
        return NATURAL_VALUES[targetIndex];
    }

    /**
     * Ricava la nota (naturale o alterata) partendo dal numero MIDI.
     * @param midiNote numero di nota MIDI (da 24 a 84)
     */
    public static Pitch fromMidiNote(int midiNote) {
        Pitch pitch = BY_MIDI_NOTE.get(midiNote);
        if (pitch == null) {
            throw new IllegalArgumentException("Nota MIDI fuori dal range dell'enum: midiNote=" + midiNote);
        }
        return pitch;
    }
}