package it.unipv.computervision.albez.music;

import javax.sound.sampled.LineUnavailableException;
import java.io.IOException;

public class FraMartino {
    public FraMartino(){

    }
    public void play(){
        Melody melody = new Melody();
        melody.addNote(new Note(Pitch.DO4,new Duration(1,4)));
        melody.addNote(new Note(Pitch.RE4,new Duration(1,4)));
        melody.addNote(new Note(Pitch.MI4,new Duration(1,4)));
        melody.addNote(new Note(Pitch.DO4,new Duration(1,4)));
        melody.addNote(new Note(Pitch.DO4,new Duration(1,4)));
        melody.addNote(new Note(Pitch.RE4,new Duration(1,4)));
        melody.addNote(new Note(Pitch.MI4,new Duration(1,4)));
        melody.addNote(new Note(Pitch.DO4,new Duration(1,4)));
        melody.addNote(new Note(Pitch.MI4,new Duration(1,4)));
        melody.addNote(new Note(Pitch.FA4,new Duration(1,4)));
        melody.addNote(new Note(Pitch.SOL4,new Duration(1,4)));
        melody.addNote(new Note(null,new Duration(1,4)));
        melody.addNote(new Note(Pitch.MI4,new Duration(1,4)));
        melody.addNote(new Note(Pitch.FA4,new Duration(1,4)));
        melody.addNote(new Note(Pitch.SOL4,new Duration(1,4)));
        Player p = new Player(true);

        try {
            p.play(melody,200);
        } catch (LineUnavailableException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
