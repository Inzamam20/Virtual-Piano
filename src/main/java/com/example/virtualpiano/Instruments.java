package com.example.virtualpiano;

import javafx.application.Platform;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.Tooltip;
import javafx.scene.control.skin.ComboBoxListViewSkin;

import javax.sound.midi.*;
import java.io.*;
import java.util.*;

/**
 * The app's sound engine: one shared synthesizer, the sound sets you can choose from, the list of
 * instruments, and the chosen instrument.
 *
 * Sound sets: Java's built-in one (128 General MIDI instruments + drums) and every SoundFont (.sf2/.dls)
 * in the project's "soundfonts" folder. A SoundFont is loaded ON TOP of the built-in set, so anything it
 * doesn't contain (e.g. violin or drums in a piano-only SoundFont) still plays with the built-in sound.
 *
 * Note: loading an instrument into the synthesizer does not select it. A channel keeps playing program 0
 * (piano) until {@code channel.programChange(program)} is called, which is what {@link #apply} does.
 */
public class Instruments {

    /** A choosable sound set. file == null means Java's built-in sounds. */
    public record SoundSet(String id, String displayName, File file) {
        @Override public String toString() { return displayName; }
    }

    public static final String BUILT_IN = "";
    private static final String BUILT_IN_NAME = "Java Built-in (default)";

    /** Folder searched for SoundFonts: <project>/soundfonts */
    public static final String soundFontFolder = mySettings.appDataPath + File.separator + "soundfonts";

    /** Remembers the choices between runs: <project>/data/settings.properties (git-ignored). */
    private static final File settingsFile =
            new File(mySettings.appDataPath + File.separator + "data" + File.separator + "settings.properties");

    /** How many rows the dropdowns show at once; the current one opens in the middle row. */
    private static final int VISIBLE_ROWS = 7;

    private static final Properties saved = loadSettings();

    /** Program number (0-127) of the chosen instrument. Shared by the piano and game screens. 0 = piano. */
    public static int current = readInt("instrument", 0, 127);

    /**
     * id of the chosen sound set: BUILT_IN, or a SoundFont file name. With nothing saved yet, a fresh install
     * starts on the SoundFont bundled with the release (if any), otherwise on the built-in sounds.
     */
    private static String currentSet = saved.getProperty("soundset", defaultSoundSetId());

    private static Synthesizer shared;                                   // used by the piano and game screens
    private static final Map<String, Soundbank> loadedSoundFonts = new HashMap<>();
    private static List<String> names;

    // ------------------------------------------------------------------ sound sets

    /**
     * Built-in first, then every SoundFont (by file name) from the soundfonts folder and, in an installed app,
     * the ones bundled with it. A file in the user's folder wins over a bundled one with the same name.
     */
    public static List<SoundSet> soundSets() {
        List<SoundSet> sets = new ArrayList<>();
        sets.add(new SoundSet(BUILT_IN, BUILT_IN_NAME, null));
        Map<String, File> byName = new TreeMap<>();
        for (File f : soundFontFiles(bundledSoundFontFolder())) byName.put(f.getName(), f);
        for (File f : soundFontFiles(new File(soundFontFolder))) byName.put(f.getName(), f);
        for (File f : byName.values()) sets.add(new SoundSet(f.getName(), niceName(f), f));
        return sets;
    }

    private static File[] soundFontFiles(File folder) {
        if (folder == null) return new File[0];
        File[] files = folder.listFiles((dir, name) -> {
            String n = name.toLowerCase();
            return n.endsWith(".sf2") || n.endsWith(".dls");
        });
        return files == null ? new File[0] : files;
    }

    /**
     * SoundFonts shipped inside an installed release: a "soundfonts" folder next to the app's jar
     * (e.g. .../Virtual Piano/app/soundfonts). null when running from the project.
     */
    static File bundledSoundFontFolder() {
        if (!mySettings.isInstalledApp()) return null;
        try {
            File jar = new File(Instruments.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            File folder = new File(jar.getParentFile(), "soundfonts");
            return folder.isDirectory() ? folder : null;
        } catch (Exception e) {
            return null;
        }
    }

    /** The first bundled SoundFont, or the built-in sounds when nothing is bundled. */
    private static String defaultSoundSetId() {
        File[] bundled = soundFontFiles(bundledSoundFontFolder());
        if (bundled.length == 0) return BUILT_IN;
        Arrays.sort(bundled);
        return bundled[0].getName();
    }

    /** The chosen sound set (falls back to built-in if its file was removed). */
    public static SoundSet currentSoundSet() {
        for (SoundSet s : soundSets()) if (s.id().equals(currentSet)) return s;
        return soundSets().get(0);
    }

    /** Turns a SoundFont file name into a readable name, e.g. "SalC5Light2.sf2" -> "Salamander Grand Piano (Light)". */
    static String niceName(File f) {
        String base = f.getName().replaceFirst("\\.[^.]+$", "");
        String key = base.toLowerCase().replaceAll("[^a-z0-9]", "");
        if (key.startsWith("generaluser")) return "GeneralUser GS";
        if (key.startsWith("salc5light")) return "Salamander Grand Piano (Light)";
        if (key.startsWith("salc5") || key.contains("salamander")) return "Salamander Grand Piano";
        if (key.startsWith("ydpgrandpiano")) return "YDP Grand Piano";
        if (key.startsWith("fluidr3")) return "FluidR3 GM";
        if (key.startsWith("musescoregeneralhq")) return "MuseScore General HQ";
        if (key.startsWith("musescoregeneral")) return "MuseScore General";
        // generic: "my_cool-font_20160804" -> "My Cool Font"
        String nice = base.replaceAll("[_\\-.]+", " ")
                .replaceAll("\\b\\d{8}\\b", "")               // dates like 20160804
                .replaceAll("([a-z])([A-Z])", "$1 $2")         // camelCase -> camel Case
                .replaceAll("\\s+", " ").trim();
        return nice.isEmpty() ? base : Character.toUpperCase(nice.charAt(0)) + nice.substring(1);
    }

    /** The SoundFont of the chosen sound set (read from disk once), or null for built-in sounds. */
    private static synchronized Soundbank soundFontOf(SoundSet set) {
        if (set.file() == null) return null;
        Soundbank sb = loadedSoundFonts.get(set.id());
        if (sb == null) {
            try {
                long start = System.currentTimeMillis();
                sb = MidiSystem.getSoundbank(set.file());
                loadedSoundFonts.put(set.id(), sb);
                System.out.println("Read SoundFont " + set.file().getName() + " in " + (System.currentTimeMillis() - start) + " ms");
            } catch (Exception e) {
                System.out.println("Could not read SoundFont " + set.file().getName() + ", using built-in sounds: " + e);
            }
        }
        return sb;
    }

    /** Loads the chosen sound set into a synthesizer: built-in sounds first, the SoundFont on top. */
    public static void setUp(Synthesizer synth) {
        Soundbank builtIn = synth.getDefaultSoundbank();
        if (builtIn != null) synth.loadAllInstruments(builtIn);
        Soundbank sf = soundFontOf(currentSoundSet());
        if (sf != null && synth.isSoundbankSupported(sf)) synth.loadAllInstruments(sf);
    }

    /** The synthesizer shared by the piano and game screens, opened (and loaded) only once. */
    public static synchronized Synthesizer synth() throws MidiUnavailableException {
        if (shared == null || !shared.isOpen()) {
            shared = MidiSystem.getSynthesizer();
            shared.open();
            setUp(shared);
        }
        return shared;
    }

    /**
     * Switches to another sound set. Reading a big SoundFont takes a second or two, so it happens in the
     * background; onDone then runs on the JavaFX thread.
     */
    public static void switchSoundSet(SoundSet set, Runnable onDone) {
        Thread loader = new Thread(() -> {
            SoundSet previous = currentSoundSet();
            currentSet = set.id();
            saveSettings();
            soundFontOf(set);                      // read from disk now, outside the lock
            synchronized (Instruments.class) {
                names = null;                      // instrument names come from the new set
                if (shared != null && shared.isOpen()) {
                    Soundbank old = soundFontOf(previous);
                    if (old != null) shared.unloadAllInstruments(old);
                    setUp(shared);
                }
            }
            Platform.runLater(onDone);
        }, "sound-set-loader");
        loader.setDaemon(true);
        loader.start();
    }

    // ------------------------------------------------------------------ instruments

    /**
     * The 128 instrument names, index = program number, e.g. "1. Grand Piano". With a SoundFont, instruments
     * it doesn't contain show the built-in instrument, marked "· built-in".
     */
    public static synchronized List<String> names() {
        if (names != null) return names;
        String[] builtIn = new String[128], fromSoundFont = new String[128];
        try {
            collectNames(MidiSystem.getSynthesizer().getDefaultSoundbank(), builtIn);
        } catch (MidiUnavailableException e) {
            System.out.println("Cannot read instrument names: " + e);
        }
        Soundbank sf = soundFontOf(currentSoundSet());
        if (sf != null) collectNames(sf, fromSoundFont);

        names = new ArrayList<>();
        for (int program = 0; program < 128; program++) {
            String name;
            if (fromSoundFont[program] != null) name = fromSoundFont[program];
            else if (builtIn[program] != null) name = builtIn[program] + (sf != null ? "  · built-in" : "");
            else name = "(empty)";
            names.add((program + 1) + ". " + name);   // numbered from 1, the usual General MIDI way
        }
        return names;
    }

    private static void collectNames(Soundbank bank, String[] byProgram) {
        if (bank == null) return;
        for (Instrument instrument : bank.getInstruments()) {
            Patch patch = instrument.getPatch();
            int program = patch.getProgram();
            // bank 0 holds the standard instruments; skip drum kits, which share program numbers
            if (patch.getBank() == 0 && program >= 0 && program < 128 && byProgram[program] == null
                    && !instrument.toString().startsWith("Drumkit")) {
                byProgram[program] = instrument.getName().trim();
            }
        }
    }

    /** Chooses an instrument and remembers it for the next time the app starts. */
    public static void setCurrent(int program) {
        if (program < 0 || program > 127) return;
        current = program;
        saveSettings();
    }

    /** Switches a channel to the chosen instrument. The drum channel (9) always plays drums. */
    public static void apply(MidiChannel channel, int channelNumber) {
        if (channel != null && channelNumber != 9) {
            channel.programChange(current);
        }
    }

    // ------------------------------------------------------------------ dropdowns

    /**
     * Fills an instrument dropdown, selects the current instrument, and makes the list open with the
     * current instrument in the middle row instead of always at the top.
     */
    public static void setUpPicker(ComboBox<String> box, boolean drumMode) {
        box.getItems().setAll(names());
        box.getSelectionModel().select(current);
        box.setVisibleRowCount(VISIBLE_ROWS);
        box.setOnShown(e -> scrollToSelected(box));
        if (drumMode) {
            box.setDisable(true);   // drum mode always plays drums
            box.setPromptText("Drums");
        }
        box.setTooltip(new Tooltip("Instruments from: " + currentSoundSet().displayName()));
    }

    /** Fills a sound-set dropdown with the built-in set and every SoundFont, and selects the current one. */
    public static void setUpSoundSetPicker(ComboBox<SoundSet> box) {
        box.getItems().setAll(soundSets());
        box.getSelectionModel().select(currentSoundSet());
        box.setVisibleRowCount(VISIBLE_ROWS);
        box.setOnShown(e -> scrollToSelected(box));
        box.setTooltip(new Tooltip(soundSets().size() == 1
                ? "Put .sf2 SoundFonts in the soundfonts folder to get more sound sets"
                : "Built-in sounds, or a SoundFont from the soundfonts folder"));
    }

    private static void scrollToSelected(ComboBox<?> box) {
        if (box.getSkin() instanceof ComboBoxListViewSkin<?> skin && skin.getPopupContent() instanceof ListView<?> list) {
            int selected = box.getSelectionModel().getSelectedIndex();
            if (selected < 0) return;
            // put the selected row in the middle: start the visible part VISIBLE_ROWS/2 rows above it
            list.scrollTo(Math.max(0, selected - VISIBLE_ROWS / 2));
        }
    }

    // ------------------------------------------------------------------ settings file

    private static Properties loadSettings() {
        Properties props = new Properties();
        try (InputStream in = new FileInputStream(settingsFile)) {
            props.load(in);
        } catch (IOException e) {
            // first run: nothing saved yet
        }
        return props;
    }

    private static int readInt(String key, int min, int max) {
        try {
            int v = Integer.parseInt(saved.getProperty(key, String.valueOf(min)).trim());
            return (v >= min && v <= max) ? v : min;
        } catch (NumberFormatException e) {
            return min;
        }
    }

    private static synchronized void saveSettings() {
        saved.setProperty("instrument", String.valueOf(current));
        saved.setProperty("soundset", currentSet);
        settingsFile.getParentFile().mkdirs();
        try (OutputStream out = new FileOutputStream(settingsFile)) {
            saved.store(out, "Virtual Piano settings");
        } catch (IOException e) {
            System.out.println("Could not save settings: " + e);
        }
    }
}
