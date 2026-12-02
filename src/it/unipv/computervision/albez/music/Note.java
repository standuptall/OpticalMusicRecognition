package it.unipv.computervision.albez.music;

public class Note {
    private final Pitch pitch;
    private final Duration duration;

    public Pitch getPitch() {
        return pitch;
    }

    public Duration getDuration() {
        return duration;
    }

    public Note(Pitch p, Duration d)
    {
        this.pitch = p;
        this.duration = d;
    }
}
