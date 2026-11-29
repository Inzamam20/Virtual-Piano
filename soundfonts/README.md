# SoundFonts

Put SoundFont files (`.sf2`, or `.dls`) in this folder. Each one appears in the app's **Sound set** dropdown,
next to *Java Built-in (default)*, with a readable name. You can add as many as you like.

GitHub rejects files over 100 MB, so very big SoundFonts must be listed in `.gitignore` (like the YDP Grand Piano).
`SalC5Light2.sf2` is also bundled with the release packages (see `packaging/soundfonts/CREDITS.md`).

Java can read `.sf2` and `.dls` but **not** `.sf3` (compressed) files.
See the main README for recommended free SoundFonts and where to download them.
