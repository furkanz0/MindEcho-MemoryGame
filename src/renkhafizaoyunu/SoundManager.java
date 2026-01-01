package renkhafizaoyunu;

import javax.sound.midi.*;

public class SoundManager {

    private Synthesizer synthesizer;
    private MidiChannel channel;
    private final int[] notes = {60, 62, 64, 65}; // Do, Re, Mi, Fa

    public SoundManager() {
        try {
            synthesizer = MidiSystem.getSynthesizer();
            synthesizer.open();
            channel = synthesizer.getChannels()[0];
        } catch (MidiUnavailableException e) {
            e.printStackTrace();
        }
    }

    public void playNote(int colorIndex) {
        if (channel == null || colorIndex < 0 || colorIndex >= notes.length) return;
        channel.allNotesOff();
        channel.noteOn(notes[colorIndex], 90);
    }

    public void playBonusSound() {
        if (channel == null) return;
        new Thread(() -> {
            try {
                channel.allNotesOff();
                int[] victoryNotes = {72, 76, 79, 84};
                for (int note : victoryNotes) {
                    channel.noteOn(note, 100);
                    Thread.sleep(80);
                }
                Thread.sleep(300);
                channel.allNotesOff();
            } catch (InterruptedException e) { e.printStackTrace(); }
        }).start();
    }

    public void playErrorSound() {
        if (channel == null) return;
        channel.allNotesOff();
        channel.noteOn(36, 100); 
        new Thread(() -> {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) { e.printStackTrace(); }
            if (channel != null) channel.noteOff(36);
        }).start();
    }
}