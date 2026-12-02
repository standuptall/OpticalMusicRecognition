package it.unipv.computervision.albez.music;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class Melody {
    public static final float SAMPLE_RATE = 44100;
    int bpm = 200;
    List<Note> progression;
    public Melody(){
        progression = new ArrayList<Note>();
    }


    public void setBPM(int bpm){
        this.bpm = 200;
    }
    public void addNote(Note n){
        progression.add(n);
    }
}
