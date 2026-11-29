<h1 align="center">🎹 Virtual Piano</h1>

<p align="center">
  Play, record and replay music on a 61-key desktop piano, with your mouse or your computer keyboard.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21">
  <img src="https://img.shields.io/badge/JavaFX-19-0B6FB6?style=for-the-badge" alt="JavaFX 19">
  <img src="https://img.shields.io/badge/Java_Sound-MIDI-A455ED?style=for-the-badge" alt="Java Sound MIDI">
  <img src="https://img.shields.io/badge/SQLite-003B57?style=for-the-badge&logo=sqlite&logoColor=white" alt="SQLite">
  <img src="https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white" alt="Maven">
  <img src="https://img.shields.io/badge/FXML_+_CSS-UI-2965F1?style=for-the-badge&logo=css&logoColor=white" alt="FXML and CSS">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/platform-Windows_|_macOS_|_Linux-555555?style=flat-square" alt="Platforms">
  <img src="https://img.shields.io/badge/database_server-not_needed-2EA44F?style=flat-square" alt="No database server needed">
  <img src="https://img.shields.io/badge/IDE-not_needed-2EA44F?style=flat-square" alt="No IDE needed">
</p>

<p align="center">
  <a href="https://youtu.be/JlSNM7Z-yx4">
    <img src="https://img.youtube.com/vi/JlSNM7Z-yx4/0.jpg" alt="Virtual Piano demo video" width="560">
  </a>
  <br>
  <sub>▶ Click to watch the demo</sub>
</p>

<p align="center">
  <a href="#-download">Download</a> •
  <a href="#-features">Features</a> •
  <a href="#-getting-started">Getting started</a> •
  <a href="#-using-the-app">Using the app</a> •
  <a href="#-how-it-works">How it works</a> •
  <a href="#-project-structure">Project structure</a> •
  <a href="#-troubleshooting">Troubleshooting</a>
</p>

## 📥 Download

Ready-made apps are on the **[Releases page](https://github.com/Inzamam20/Virtual-Piano/releases)**. They include
Java, so there's nothing else to install:

| System | File | How to run |
|---|---|---|
| **Windows** | `…-windows-x64.msi` | Installer: run it, then start *Virtual Piano* from the Start menu |
| **Windows** | `…-windows-x64.zip` | Portable: unzip anywhere and run `Virtual Piano.exe` |
| **macOS** (Apple Silicon) | `…-macos-arm64.dmg` | Open it and drag *Virtual Piano* to Applications |
| **Linux** (Ubuntu/Debian) | `…-linux-x64.deb` | `sudo apt install ./VirtualPiano-…-linux-x64.deb` |
| **Linux** (any) | `…-linux-x64.tar.gz` | Extract, then run `Virtual Piano/bin/Virtual Piano` |

The apps come with the *Salamander Grand Piano (Light)* SoundFont and start on it. The apps aren't code-signed, so the
first launch may show a warning:

- **Windows:** *"Windows protected your PC"*: click **More info → Run anyway**.
- **macOS:** *"can't be opened"*: go to **System Settings → Privacy & Security** and click **Open Anyway**.

To run the latest code instead, or to work on it, see [Getting started](#-getting-started).

## 🧰 Built with

| | Technology | Used for |
|---|---|---|
| ☕ | **Java 21** (OpenJDK, Temurin) | the language; the code targets Java 19+ |
| 🖼️ | **JavaFX 19** + **FXML** + **CSS** | every window, screen layout and style, in dark and light versions |
| 🎵 | **Java Sound API** (`javax.sound.midi`) | the built-in synthesizer with 128 instruments and drums, SoundFont (`.sf2`) loading, MIDI recording and playback |
| 🗄️ | **SQLite** (`sqlite-jdbc`) | accounts, settings, key bindings, songs, scores and chat, in one local file |
| 📦 | **Maven** (wrapper included) + `javafx-maven-plugin` | downloads the libraries, builds and runs the app |
| 🎨 | **Scene Builder** (optional) | editing the `.fxml` screens visually |

## ✨ Features

Without an account:

- **61-key piano** you can play with the mouse or the computer keyboard
- **Octave tuner** to shift the keyboard up or down three octaves and reach a full piano range
- **128 instruments**: piano, organ, guitars, violin, cello, strings, choir, brass, flute, synths and more
- **Sound sets**: switch between Java's built-in sounds and any `.sf2` SoundFonts you add to `soundfonts/` for much
  more realistic instruments
- **MIDI recording**: press *Record*, play, press *Record* again and a `.mid` file is saved, including every
  instrument switch
- **Playback**: press *▶ Play* to choose a recording and hear it with exactly the app's sounds
- **Dark and light mode** (*Toggle Theme*)

After you *Sign Up* / *Sign In*:

- **Custom key bindings** for every key, saved to your account (*Settings → Change Keybinds*)
- **Song game** (*Play Game*): follow the on-screen sequence for a song, get a score, and see your best and the
  overall best
- **Community chat** between accounts on the same computer
- **Settings**: dark mode, change password, reset key bindings, open the recordings folder
- **Easter egg**: type `hundred` on the main menu and the piano turns into a drum kit

## 🚀 Getting started

This runs the app from the source code. To just use the app, [download it](#-download) instead.

The only thing you need to install is **Java (a JDK, version 19 or newer; 21 recommended)**. Everything else is
downloaded automatically: the included Maven wrapper (`mvnw` / `mvnw.cmd`) downloads Maven, and Maven downloads
JavaFX and the SQLite driver.

### 1. Install Java (JDK 21)

<details open>
<summary><b>🪟 Windows</b></summary>

**Option A: one command** (Windows 10/11, in PowerShell or Command Prompt):

```powershell
winget install EclipseAdoptium.Temurin.21.JDK
```

**Option B: installer**

1. Go to [adoptium.net](https://adoptium.net/temurin/releases/?version=21&os=windows) and download the **JDK 21**
   `.msi` installer for Windows x64.
2. Run it. On the *Custom Setup* page, set **"Set JAVA_HOME variable"** to *"Will be installed on local hard
   drive"*. *"Add to PATH"* is already on.
3. Finish the installer.
</details>

<details>
<summary><b>🍎 macOS</b></summary>

With [Homebrew](https://brew.sh/):

```bash
brew install --cask temurin@21
```

Or download the **JDK 21** `.pkg` installer from
[adoptium.net](https://adoptium.net/temurin/releases/?version=21&os=mac) (pick *aarch64* for Apple Silicon M1/M2/M3,
*x64* for Intel Macs) and run it.
</details>

<details>
<summary><b>🐧 Linux</b></summary>

Ubuntu / Debian:

```bash
sudo apt update && sudo apt install openjdk-21-jdk
```

Fedora:

```bash
sudo dnf install java-21-openjdk-devel
```

Arch:

```bash
sudo pacman -S jdk21-openjdk
```
</details>

**Check that it worked.** Open a **new** terminal (old ones don't see the new Java) and run:

```bash
java -version
```

It should say `21` (for example `openjdk version "21.0.x"`). If it still shows an old version like `1.8`, see
[Troubleshooting](#-troubleshooting).

### 2. Download the project

```bash
git clone https://github.com/Inzamam20/Virtual-Piano.git
cd Virtual-Piano
```

No Git? On the GitHub page click **Code → Download ZIP**, unzip it, and open a terminal in that folder.

### 3. Run

Windows:

```powershell
.\mvnw.cmd javafx:run
```

macOS / Linux:

```bash
./mvnw javafx:run
```

The first run takes a few minutes while it downloads Maven, JavaFX and SQLite. Later runs start in seconds.

## 🎼 Using the app

### Tuner (octaves)

The **Tuner** slider moves the whole keyboard from −3 to +3 octaves, and the app remembers where you left it. Moving it
keeps your instrument, and drum mode stays on. At **+3** the top five keys would go above the highest MIDI note (127),
so they stay silent.

### Recording

1. Open the piano.
2. Click **Record**. A timer starts.
3. Play. Every note is recorded with its timing, whether you play with the mouse or the keyboard, on piano or drums,
   in any octave.
4. Click **Record** again. The screen shows the saved file's name, e.g. `Saved as : 2026-11-29-21-31-10.mid`.

The game screen has the same **Record** button. If you leave the piano or game screen while recording, the recording
is saved automatically.

### Instruments

The **Instrument** dropdown next to the *Tuner* lists all 128 General MIDI instruments of the current sound set (with
the built-in set: *1. Piano 1* to *128. Gun Shot*). Pick one and the keys play with it straight away. The list opens
with your current instrument in the middle. The choice is shared between the piano and the game, and remembered next
time you start the app.

While recording, every switch is saved at the moment you make it. A recording that goes from piano to violin halfway
through plays back the same way. In drum mode (the `hundred` easter egg) the dropdown is disabled, because drums always
use the drum channel.

### Sound sets (SoundFonts)

Java's built-in sounds are small and a bit retro. For much more realistic instruments, download **SoundFonts** (`.sf2`
files) and put them in the project's [`soundfonts/`](soundfonts/) folder. You can add as many as you like.

The **Sound set** dropdown, above *Instrument*, lists *Java Built-in (default)* plus every SoundFont in the folder,
with a readable name (for example `SalC5Light2.sf2` shows as *Salamander Grand Piano (Light)*). Pick one and it loads in
the background. The piano keeps working while it loads, and then the instrument list updates. The piano, the game and
the player all use the chosen set, and it's remembered next time. Files added while the app is running show up the next
time you open the piano.

The downloadable apps already include *Salamander Grand Piano (Light)* and start on it.

A SoundFont is loaded **on top of** the built-in sounds. Anything it doesn't contain still plays with the built-in sound
and is marked `· built-in` in the instrument list. So a piano-only SoundFont gives you its real piano, while violin,
flute and drum mode keep working.

| SoundFont | Size | Good for | Licence | Download from |
|---|---|---|---|---|
| **GeneralUser GS** by S. Christian Collins | ~30 MB | **best all-rounder to start with**: every instrument well balanced, small and fast to load (see [Known issues](#-known-issues)) | free to use; see its licence file | [official page](https://schristiancollins.com/generaluser.php) |
| **FluidR3_GM** | ~140 MB | a classic full General MIDI set, strong pianos and strings | MIT | [Polyphone library](https://www.polyphone.io/en/soundfonts/instrument-sets/250-fluidr3-gm) (`.rar`: extract it) |
| **MuseScore_General** | ~200 MB | richest orchestral sound (strings, brass, choir) and good pianos | MIT | listed in the [MuseScore 3 handbook](https://musescore.org/en/handbook/3/soundfonts-and-sfz-files) (take the **SF2**) |
| **Salamander Grand Piano** (`.sf2` versions) | ~25–600 MB | piano only, the most realistic grand piano | CC-BY 3.0 | [Soundfont4U](https://sites.google.com/site/soundfonts4u), *Piano* section |

Things to know:

- Java can read **`.sf2`** (and `.dls`) files, but **not `.sf3`** (compressed). Some SoundFonts are offered as both,
  so pick the `.sf2` download.
- GitHub rejects files over 100 MB, so a SoundFont that big has to be listed in `.gitignore` (like the YDP Grand
  Piano here). Check each SoundFont's licence before committing it to a public repository.
- Big SoundFonts take a second or two to load the first time you pick them.

### Playback

On the piano screen, click **▶ Play** and pick a `.mid` file. It plays with the current sound set and switches
instruments wherever the recording did, so it sounds exactly like it did when you played it. Click **■ Stop** to stop
early. With a big SoundFont there can be a short pause before playback starts while it loads.

Recordings are standard MIDI files, so they also open in any MIDI player or music program, for example MuseScore
(which shows them as sheet music), GarageBand or a DAW. Other programs use their own instruments, so they will sound
a bit different from the app.

### Where your data is saved

**Downloaded app:** everything goes in a **VirtualPiano** folder in your user folder: `C:\Users\<you>\VirtualPiano`
on Windows, `~/VirtualPiano` on macOS and Linux. It holds `data/`, `recordings/` and `soundfonts/`, where you can
add your own SoundFonts.

**Running from the project:** everything is kept inside the project folder:

| | Location |
|---|---|
| Database | `data/piano.db` |
| Chosen sound set and instrument | `data/settings.properties` |
| Recordings | `recordings/` |

`data/`, any `*.db` file and your own recordings are listed in `.gitignore`, so they're **never committed or
pushed**. Only the sample MIDI files in `recordings/samples/` are part of the repository. Both folders are created automatically when the app first needs them. Because the data lives in the
project folder, deleting or re-cloning the project also removes it, so back up `data/` and `recordings/` first if you
need them.

The app finds the project folder from where its compiled classes are, so it uses the same folders whichever folder you
start it from. *Settings → Open Record folder* opens the recordings folder (when signed in).

The database is a single [SQLite](https://sqlite.org/) file that the app creates on first run, including the game
songs. It holds accounts, settings, key bindings, songs, scores and chat messages. To reset everything, close the app
and delete the `data/` folder.

Because the database is local, chat and the overall best score only include accounts on the same computer.

## 🔧 How it works

### Sound

The piano uses the synthesizer built into Java (`javax.sound.midi`), one instance shared by the piano and game screens.
Each key calls `MidiChannel.noteOn(...)` on channel 0, set to the chosen instrument, or on channel 9 (drums) after the
easter egg.

### MIDI recording

Every key press goes through one method, `playNote()`, in both the piano and the game screen. It plays the sound and also passes the note to
[`MidiRecorder`](src/main/java/com/example/virtualpiano/MidiRecorder.java):

```
key press ──► playNote() ──┬──► MidiChannel.noteOn()   → you hear it
                           └──► MidiRecorder.noteOn()  → NOTE_ON event added to the Sequence,
                                                         timestamped from when recording started
Stop       ──► MidiSystem.write(sequence, 0, file)     → standard type-0 .mid file
```

- Timing is 480 ticks per quarter note at 120 BPM, so 960 ticks equal one second.
- The on-screen piano never sends a *note off*: a note rings until it fades out by itself. The recorder therefore ends
  a note when the same key is pressed again, or after 10 seconds, which lets it fade out naturally the way it did live.

<details>
<summary>Why not record with Java's <code>Sequencer</code>?</summary>

The Java Sound tutorial records by connecting a MIDI input device's `Transmitter` to a `Sequencer`'s `Receiver`. That
is designed for a hardware MIDI keyboard. In this app:

1. Notes go straight to the synthesizer with `MidiChannel.noteOn()`, which bypasses every `Transmitter` and
   `Receiver`, so a recording `Sequencer` never receives anything. This is why an earlier attempt produced empty files.
2. Even when notes are sent to `sequencer.getReceiver()` directly, a `Sequencer` recording into an empty sequence stamps
   every note at tick 0, unless the code passes its own timestamps.

Since the app has to create the messages and the timestamps itself anyway, `MidiRecorder` simply adds them to the
`Track` directly.
</details>

### Playback

[`MidiPlayer`](src/main/java/com/example/virtualpiano/MidiPlayer.java) loads the file into a `Sequencer` and connects it
to a new synthesizer with the same sound set as the piano. The instrument switches stored in the file are applied as
it plays.

### Instruments

[`Instruments`](src/main/java/com/example/virtualpiano/Instruments.java) is the app's sound engine. It keeps **one
synthesizer shared by the piano and game screens**, opened once, so opening a screen or moving the tuner never reloads a
big SoundFont. It lists the sound sets (built-in plus every SoundFont in `soundfonts/`), loads the chosen one on top of
the built-in set in a background thread, lists the instruments, and saves the chosen sound set and instrument in
`data/settings.properties`.

Loading an instrument into the synthesizer does **not** select it: a channel keeps playing program 0 (piano) until
`channel.programChange(n)` is called. That's the line that makes the dropdown work, and the recorder saves the same change as a MIDI
`PROGRAM_CHANGE` event.

### Database

[`SQL.java`](src/main/java/com/example/virtualpiano/SQL.java) uses SQLite through JDBC (`org.xerial:sqlite-jdbc`). On
first use it creates these tables:

| Table | Stores |
|---|---|
| `virtualpiano` | accounts: username, password, last login, streak, dark mode |
| `piano_settings` | key bindings per account |
| `game` | game songs (seeded with 3 songs) |
| `scores` | each account's best score per song |
| `messages` | chat messages |

## 📁 Project structure

```
.github/workflows/release.yml    builds the Windows/macOS/Linux apps and publishes a release
packaging/                       package.sh (the build recipe), app icons, credits for the bundled SoundFont
data/                            your database and saved choices (created on first run, git-ignored)
recordings/                      your recordings (git-ignored)
recordings/samples/              sample MIDI files to try with ▶ Play
soundfonts/                      SoundFonts (sound sets); SalC5Light2.sf2 is also bundled with the releases
src/main/java/com/example/virtualpiano/
├── VirtualPianoMain.java        app entry point
├── MenuSwitch.java              screen navigation and keyboard handling for each screen
├── Piano_Controller.java        the piano screen: keys, octave tuner, Record and Play buttons
├── MidiRecorder.java            records played notes into a .mid file
├── MidiPlayer.java              plays .mid files with the app's sound
├── Instruments.java             sound engine: shared synthesizer, sound sets, instruments, saved choices
├── sequenceGameController.java  the song game (also has a Record button)
├── SQL.java                     all database access (SQLite)
├── mySettings.java              app-wide settings, key-binding tables, data and recordings paths
├── *Controller.java             one controller per screen (login, register, menus, settings, chat, ...)
├── audioRecorder.java           old microphone-to-WAV recorder (no longer used)
├── MiDi.java                    early MIDI experiments (no longer used)
└── Note.java                    unused
src/main/resources/com/example/
├── virtualpiano/*.fxml          screen layouts (dark and white versions; PianoTemporary.fxml is unused)
├── virtualpiano/*.css           styles
└── img/                         images and icons
```

## 📦 Making a release

Releases are built by **GitHub Actions** ([`release.yml`](.github/workflows/release.yml)) on GitHub's own Windows,
macOS and Linux machines, so you don't need any of them yourself.

1. Pick a version number, e.g. `1.0.0` (the first number must be at least 1).
2. Tag the commit you want to release and push the tag:

   ```bash
   git tag v1.0.0
   git push origin v1.0.0
   ```

3. Watch it on the repository's **Actions** tab. After about 10 minutes, the **Releases** page has *v1.0.0* with the
   Windows, macOS and Linux files attached.

**Test build without releasing:** open a **pull request into `master`**, which builds all three packages automatically,
or use **Actions → Build release packages → Run workflow**. GitHub only shows that button once the workflow file is on
`master`. Either way, the files appear as downloadable *artifacts* at the bottom of the run's page, and no release is
created.

**Build locally:** `bash packaging/package.sh 1.0.0` (from Git Bash on Windows) builds the package for your own system
into `target/release/`. The Windows `.msi` installer needs the [WiX Toolset 3](https://wixtoolset.org/); without it you
still get the portable `.zip`.

How it works: [`package.sh`](packaging/package.sh) builds the app with Maven, then uses the JDK's **`jpackage`** to
bundle it with a trimmed Java runtime that includes JavaFX. The SoundFonts listed in `BUNDLED_SOUNDFONTS` in that script are bundled too (currently `soundfonts/SalC5Light2.sf2`).

## 🩺 Troubleshooting

**`PKIX path building failed` / certificate errors on the first run.** Something on your network (antivirus, company
proxy) inspects HTTPS traffic, and Java doesn't trust its certificate. Tell Java to use the Windows certificate store:

```powershell
$env:JAVA_TOOL_OPTIONS = "-Djavax.net.ssl.trustStoreType=Windows-ROOT"; .\mvnw.cmd javafx:run
```

This is only needed while things are being downloaded.

**`JAVA_HOME` not set, or it uses an old Java (e.g. 1.8).** Open a new terminal after installing the JDK and check with
`java -version`. If it still shows the old version, set `JAVA_HOME` to the JDK 21 folder, for example
`C:\Program Files\Eclipse Adoptium\jdk-21...`.

**No sound.** Check that the system's default audio output works. The app uses Java's built-in synthesizer, which
plays through the default output device.

**Sound stops, and the console shows `ArrayIndexOutOfBoundsException` in thread `JitterCorrector`.** Java's synthesizer
crashed while mixing a sound from the current SoundFont (seen with GeneralUser GS), and its audio thread stopped.
Restart the app. If it keeps happening, pick another sound set.

## 🎨 Editing the screens

The screens are `.fxml` files in `src/main/resources/com/example/virtualpiano/`. You can edit them visually with
[Scene Builder](https://gluonhq.com/products/scene-builder/), or as plain XML in any editor. Most screens have a dark
version and a `...White.fxml` light version.

## 🐞 Known issues

- Java's built-in synthesizer can crash on some sounds of the **GeneralUser GS** SoundFont (an overflow inside
  `SoftLinearResampler2`). After that the app is silent until it's restarted. The built-in sounds and the piano-only
  SoundFonts haven't shown this.
- The daily login streak never increases, because of a date comparison bug in `SQL.loadSettings`.
- Passwords are only lightly scrambled (XOR), not securely hashed. Don't reuse a real password.

## 🙏 Credits

- **Salamander Grand Piano (Light)** SoundFont, bundled with the downloadable apps: by Ziya Mete Demircan
  ([website](https://rytmenpinne.wordpress.com/sounds-and-such/salamander-grandpiano/)), from the Salamander Grand
  Piano samples by Alexander Holm ([CC BY 3.0](https://creativecommons.org/licenses/by/3.0/)). Its licence is
  **free for non-commercial use**; see [`packaging/soundfonts/CREDITS.md`](packaging/soundfonts/CREDITS.md).
