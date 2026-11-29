package com.example.virtualpiano;

import javafx.application.Platform;

import javax.sound.midi.*;
import java.io.File;
import java.io.IOException;

/**
 * Plays .mid recordings through the same built-in Java synthesizer and instrument
 * the piano uses, so playback sounds exactly like it did while playing live.
 */
public class MidiPlayer {

    private static final int END_OF_TRACK = 0x2F;

    private static Sequencer sequencer;
    private static Synthesizer synth;

    public static boolean isPlaying() {
        return sequencer != null && sequencer.isRunning();
    }

    /**
     * Starts playing the file. onFinished runs on the JavaFX thread when the song ends
     * by itself (not when stop() is called).
     */
    public static synchronized void play(File midiFile, Runnable onFinished)
            throws MidiUnavailableException, InvalidMidiDataException, IOException {
        stop();

        // same synthesizer + sound set as the piano (built-in, or the SoundFont in the soundfonts folder);
        // the instruments themselves come from the file's program changes
        synth = MidiSystem.getSynthesizer();
        synth.open();
        Instruments.setUp(synth);

        // false = don't auto-connect to the default synth; we wire it to ours
        sequencer = MidiSystem.getSequencer(false);
        sequencer.open();
        sequencer.getTransmitter().setReceiver(synth.getReceiver());
        sequencer.setSequence(MidiSystem.getSequence(midiFile));

        Sequencer thisSequencer = sequencer;
        sequencer.addMetaEventListener(meta -> {
            if (meta.getType() == END_OF_TRACK && onFinished != null) {
                // the synth stays open a little longer so the last notes' release isn't cut off;
                // it is closed by the next play() or stop()
                Platform.runLater(() -> {
                    if (sequencer == thisSequencer) onFinished.run();
                });
            }
        });
        sequencer.start();
    }

    public static synchronized void stop() {
        if (sequencer != null) {
            if (sequencer.isRunning()) sequencer.stop();
            sequencer.close();
            sequencer = null;
        }
        if (synth != null) {
            synth.close();
            synth = null;
        }
    }
}
