package com.example.virtualpiano;

import javax.sound.midi.*;
import java.io.File;
import java.io.IOException;

/**
 * Records the notes played on the virtual piano into a standard .mid file.
 *
 * Why not use a Sequencer to record? The piano plays notes by calling noteOn() directly on the
 * synthesizer's MidiChannel, which never passes through a Transmitter/Receiver, so a recording
 * Sequencer never sees them (that is why the old attempt produced empty files). Instead, every
 * note is written into a Sequence ourselves, timestamped with the time since recording started.
 */
public class MidiRecorder {

    // 480 ticks per quarter note at 120 BPM (500,000 microseconds per quarter note)
    private static final int RESOLUTION = 480;
    private static final int MICROS_PER_QUARTER = 500_000;

    // The on-screen piano never sends note-off: a note rings until it fades out by itself
    // (measured with Java's built-in synth: ~3 s for high notes, ~8 s for low notes).
    // So each recorded note ends when the same key is pressed again, or after this long,
    // which lets it fade out naturally, just like it did while playing live.
    private static final long MAX_NOTE_TICKS = secondsToTicks(10.0);

    private static Sequence sequence;
    private static Track track;
    private static long startNanos;
    private static boolean recording = false;
    private static String fileName = "";

    // start tick of the currently sounding note, per [channel][note]; -1 = not sounding
    private static final long[][] noteStart = new long[16][128];

    public static boolean isRecording() {
        return recording;
    }

    public static String getFileName() {
        return fileName;
    }

    public static synchronized void start() throws InvalidMidiDataException {
        sequence = new Sequence(Sequence.PPQ, RESOLUTION);
        track = sequence.createTrack();

        // tempo: 120 BPM
        byte[] tempo = {
                (byte) (MICROS_PER_QUARTER >> 16), (byte) (MICROS_PER_QUARTER >> 8), (byte) MICROS_PER_QUARTER
        };
        track.add(new MidiEvent(new MetaMessage(0x51, tempo, 3), 0));
        // instrument: whatever is chosen right now, on channel 0 (channel 9 is always drums)
        track.add(new MidiEvent(new ShortMessage(ShortMessage.PROGRAM_CHANGE, 0, Instruments.current, 0), 0));

        for (long[] channel : noteStart) java.util.Arrays.fill(channel, -1);

        fileName = mySettings.generateCurrentDateTime() + ".mid";
        startNanos = System.nanoTime();
        recording = true;
    }

    /** Called for every note the piano plays. Does nothing when not recording. */
    public static synchronized void noteOn(int channel, int note, int velocity) {
        if (!recording || note < 0 || note > 127) return;
        long now = currentTick();
        try {
            if (noteStart[channel][note] >= 0) {
                endNote(channel, note, now);
            }
            track.add(new MidiEvent(new ShortMessage(ShortMessage.NOTE_ON, channel, note, velocity), now));
            noteStart[channel][note] = now;
        } catch (InvalidMidiDataException e) {
            System.out.println("Could not record note: " + e);
        }
    }

    /** Called when the instrument is switched. Saved in the recording so playback switches at the same moment. */
    public static synchronized void instrumentChanged(int channel, int program) {
        if (!recording || channel == 9 || program < 0 || program > 127) return;
        try {
            track.add(new MidiEvent(new ShortMessage(ShortMessage.PROGRAM_CHANGE, channel, program, 0), currentTick()));
        } catch (InvalidMidiDataException e) {
            System.out.println("Could not record instrument change: " + e);
        }
    }

    /** Stops recording and writes the .mid file into the recordings folder. Returns the file. */
    public static synchronized File stop() throws IOException {
        if (!recording) return null;
        recording = false;

        // notes still ringing when Stop is pressed are allowed to fade out naturally
        for (int channel = 0; channel < 16; channel++) {
            for (int note = 0; note < 128; note++) {
                if (noteStart[channel][note] >= 0) {
                    try {
                        endNote(channel, note, Long.MAX_VALUE);
                    } catch (InvalidMidiDataException ignored) {
                    }
                }
            }
        }

        File folder = new File(mySettings.folderPath);
        folder.mkdirs();
        File outputFile = new File(folder, fileName);
        // type 0 = a single track, the most widely supported MIDI file type
        MidiSystem.write(sequence, 0, outputFile);
        System.out.println("Saved MIDI recording: " + outputFile.getAbsolutePath());
        return outputFile;
    }

    private static void endNote(int channel, int note, long now) throws InvalidMidiDataException {
        long offTick = Math.min(now, noteStart[channel][note] + MAX_NOTE_TICKS);
        track.add(new MidiEvent(new ShortMessage(ShortMessage.NOTE_OFF, channel, note, 0), offTick));
        noteStart[channel][note] = -1;
    }

    private static long currentTick() {
        double seconds = (System.nanoTime() - startNanos) / 1_000_000_000.0;
        return secondsToTicks(seconds);
    }

    private static long secondsToTicks(double seconds) {
        return Math.round(seconds * 1_000_000.0 / MICROS_PER_QUARTER * RESOLUTION);
    }
}
