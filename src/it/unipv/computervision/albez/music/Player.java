package it.unipv.computervision.albez.music;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Player extends  InputStream {


    public static final float SAMPLE_RATE = 44100;
    private final boolean staccato;
    int bpm = 200;
    private int highByteBuffer = -1; // Stato per gestire i 2 byte di ogni campione a 16 bit
    private boolean staccatoAlreadyPut = true;
    private Note currentNote;
    private int currentSampleIndex = 0;
    private int totalSamplesInCurrentNote = 0;
    private Iterator<Note> noteIterator;


    public Player(boolean staccato){
        this.staccato = staccato;
    }

    @Override
    public int read() throws IOException {
        // 1. Se abbiamo già calcolato il campione e manca da restituire il byte alto, restituiscilo ora
        if (highByteBuffer != -1) {
            int byteToReturn = highByteBuffer;
            highByteBuffer = -1;
            return byteToReturn;
        }

        // 2. Se la nota corrente è finita, passa alla successiva
        if (currentNote != null && currentSampleIndex >= totalSamplesInCurrentNote) {
            advanceToNextNote();
        }

        // 3. Se non ci sono più note nella melodia, lo stream è finito -> -1
        if (currentNote == null) {
            return -1;
        }

        // 4. Calcola il campione PCM a 16 bit per l'istante corrente
        short sample = computeSample(currentNote, currentSampleIndex, totalSamplesInCurrentNote);
        currentSampleIndex++;

        // 5. Spezza lo short (16 bit) in 2 byte Little-Endian
        int lowByte = sample & 0xFF;
        highByteBuffer = (sample >> 8) & 0xFF;

        return lowByte;
    }

    private void advanceToNextNote() {
        if(!staccatoAlreadyPut)
        {
            currentNote = new Note(null,new Duration(1,32));
            currentSampleIndex = 0;
            long durationMs = currentNote.getDuration().toMillis(bpm);
            totalSamplesInCurrentNote = (int) ((durationMs / 1000.0) * SAMPLE_RATE);
            staccatoAlreadyPut = true;
        }
         else if (noteIterator.hasNext()) {
            currentNote = noteIterator.next();
            currentSampleIndex = 0;
            long durationMs = currentNote.getDuration().toMillis(bpm);
            totalSamplesInCurrentNote = (int) ((durationMs / 1000.0) * SAMPLE_RATE);
            staccatoAlreadyPut = false;
        } else {
            currentNote = null;
        }
    }
    private short computeSample(Note note, int sampleIdx, int totalSamples) {

        if (note.getPitch() == null) {
            return 0; // Pausa = silenzio
        }
        double freqHz = note.getPitch().getFrequencyHz();
        double timeSec = (double) sampleIdx / SAMPLE_RATE;

        // Sintesi additiva base (fondamentale + 2a armonica)
        double angle = 2.0 * Math.PI * freqHz * timeSec;
        double amplitude = 0.4 * (Math.sin(angle) + 0.25 * Math.sin(2.0 * angle));

        // Fade-in e fade-out di 10ms per evitare click tra note consecutive
        int fadeSamples = (int) (0.010 * SAMPLE_RATE);
        if (sampleIdx < fadeSamples) {
            amplitude *= (double) sampleIdx / fadeSamples;
        } else if (sampleIdx > totalSamples - fadeSamples) {
            amplitude *= (double) (totalSamples - sampleIdx) / fadeSamples;
        }

        return (short) (amplitude * Short.MAX_VALUE);
    }


    public void play(Melody melody, int bpm) throws LineUnavailableException, IOException {

        this.noteIterator = melody.progression.iterator();
        this.bpm = bpm;
        advanceToNextNote();
        AudioFormat format = new AudioFormat(
                Melody.SAMPLE_RATE,
                16,    // 16 bit
                1,     // mono
                true,  // signed
                false  // little-endian
        );

        SourceDataLine speaker = AudioSystem.getSourceDataLine(format);
        speaker.open(format);
        speaker.start();


        byte[] buffer = new byte[4096];
        int bytesRead;

        while ((bytesRead = this.read(buffer, 0, buffer.length)) != -1) {
            speaker.write(buffer, 0, bytesRead);
        }

        speaker.drain();
        speaker.stop();

    }
}
