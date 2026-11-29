#!/usr/bin/env bash
#
# Builds a native, self-contained Virtual Piano package for the system it runs on
# (it bundles its own Java, so users don't need to install Java):
#
#   Windows : VirtualPiano-<version>-windows-x64.zip   (portable: unzip, run "Virtual Piano.exe")
#             VirtualPiano-<version>-windows-x64.msi   (installer; only if the WiX Toolset 3 is installed)
#   macOS   : VirtualPiano-<version>-macos-<arch>.dmg
#   Linux   : VirtualPiano-<version>-linux-x64.deb and VirtualPiano-<version>-linux-x64.tar.gz
#
# The SoundFonts named in BUNDLED_SOUNDFONTS (from the soundfonts/ folder) are bundled with the app;
# see packaging/soundfonts/CREDITS.md for their authors and licences.
#
# Usage:   packaging/package.sh [version]      e.g.  packaging/package.sh 1.2.0
# Output:  target/release/
#
# Needs a JDK 21 (for jpackage). Used by .github/workflows/release.yml, and can be run locally too
# (on Windows from Git Bash).

set -euo pipefail

VERSION="${1:-1.0.0}"
VERSION="${VERSION#v}"                                   # v1.2.0 -> 1.2.0
if ! [[ "$VERSION" =~ ^[1-9][0-9]*(\.[0-9]+){0,2}$ ]]; then
  echo "Version must look like 1, 1.2 or 1.2.3 (first number at least 1), got: $VERSION" >&2
  exit 1
fi

cd "$(dirname "$0")/.."
APP_NAME="Virtual Piano"
MAIN_CLASS="com.example.virtualpiano.VirtualPianoMain"
WORK="target/jpackage"
RELEASE="target/release"

case "$(uname -s)" in
  MINGW*|MSYS*|CYGWIN*) OS=windows ;;
  Darwin)               OS=macos ;;
  Linux)                OS=linux ;;
  *) echo "Unsupported system: $(uname -s)" >&2; exit 1 ;;
esac
case "$(uname -m)" in
  arm64|aarch64) ARCH=arm64 ;;
  *)             ARCH=x64 ;;
esac

if [ "$OS" = windows ]; then MVN=(./mvnw.cmd); else MVN=(sh ./mvnw); fi
if [ -n "${JAVA_HOME:-}" ]; then JPACKAGE="$JAVA_HOME/bin/jpackage"; else JPACKAGE=jpackage; fi

echo "==> Building Virtual Piano $VERSION for $OS-$ARCH"
"${MVN[@]}" -B -q clean package -DskipTests

rm -rf "$WORK" "$RELEASE"
mkdir -p "$WORK/libs" "$WORK/javafx" "$WORK/out" "$RELEASE"

# The app and its libraries go on the class path; JavaFX goes into the bundled Java runtime.
"${MVN[@]}" -B -q dependency:copy-dependencies -DincludeScope=runtime \
  -DexcludeGroupIds=org.openjfx -DoutputDirectory="$WORK/libs"
"${MVN[@]}" -B -q dependency:copy-dependencies -DincludeScope=runtime \
  -DincludeGroupIds=org.openjfx -DoutputDirectory="$WORK/javafx"
# Maven also downloads empty placeholder JavaFX jars (e.g. javafx-base-19.jar next to javafx-base-19-win.jar);
# only the platform-specific ones contain the real modules.
for jar in "$WORK"/javafx/*.jar; do
  if [[ "$(basename "$jar")" =~ ^javafx-[a-z]+-[0-9.]+\.jar$ ]]; then rm "$jar"; fi
done

MAIN_JAR="$(cd target && ls VirtualPiano-*.jar | grep -v -e sources -e javadoc | head -n 1)"
cp "target/$MAIN_JAR" "$WORK/libs/"

# SoundFonts bundled with the app (they end up next to the app's jar, in a "soundfonts" folder).
# Only the ones listed here are shipped; the first one is what a fresh install starts on.
BUNDLED_SOUNDFONTS=("soundfonts/SalC5Light2.sf2")
mkdir -p "$WORK/libs/soundfonts"
for sf in "${BUNDLED_SOUNDFONTS[@]}"; do
  if [ ! -f "$sf" ]; then echo "Bundled SoundFont missing: $sf" >&2; exit 1; fi
  cp "$sf" "$WORK/libs/soundfonts/"
  echo "==> Bundling SoundFont: $sf"
done
cp packaging/soundfonts/CREDITS.md "$WORK/libs/soundfonts/"

COMMON=(
  --name "$APP_NAME"
  --app-version "$VERSION"
  --vendor "Virtual Piano"
  --description "Play, record and replay music on a 61-key desktop piano"
  --input "$WORK/libs"
  --main-jar "$MAIN_JAR"
  --main-class "$MAIN_CLASS"
  --module-path "$WORK/javafx"
  --add-modules "java.se,jdk.unsupported,javafx.controls,javafx.fxml"
  --java-options "-Dfile.encoding=UTF-8"
)

BASE="VirtualPiano-$VERSION-$OS-$ARCH"

case "$OS" in
  windows)
    echo "==> Portable app (zip)"
    "$JPACKAGE" "${COMMON[@]}" --type app-image --icon packaging/icons/icon.ico --dest "$WORK/out"
    powershell -NoProfile -Command \
      "Compress-Archive -Path '$WORK/out/$APP_NAME' -DestinationPath '$RELEASE/$BASE.zip' -Force"
    if command -v candle.exe >/dev/null 2>&1 || command -v candle >/dev/null 2>&1; then
      echo "==> Installer (msi)"
      # the installer is a bonus: if it fails, keep going with the portable zip
      if "$JPACKAGE" "${COMMON[@]}" --type msi --icon packaging/icons/icon.ico --dest "$WORK/out" \
          --win-menu --win-menu-group "$APP_NAME" --win-shortcut --win-dir-chooser \
          --win-upgrade-uuid "0b7e6f1e-6a8c-4c34-9f45-2f6a0b5e7a31"; then
        mv "$WORK/out/"*.msi "$RELEASE/$BASE.msi"
      else
        echo "==> WARNING: building the .msi installer failed; only the portable zip will be released"
      fi
    else
      echo "==> WiX Toolset 3 not found: skipping the .msi installer (the portable zip is still built)"
    fi
    ;;
  macos)
    echo "==> Disk image (dmg)"
    "$JPACKAGE" "${COMMON[@]}" --type dmg --icon packaging/icons/icon.icns --dest "$WORK/out" \
      --mac-package-name "$APP_NAME"
    mv "$WORK/out/"*.dmg "$RELEASE/$BASE.dmg"
    ;;
  linux)
    echo "==> Debian package (deb)"
    "$JPACKAGE" "${COMMON[@]}" --type deb --icon packaging/icons/icon.png --dest "$WORK/out" \
      --linux-package-name virtual-piano --linux-shortcut --linux-menu-group "AudioVideo;Audio"
    mv "$WORK/out/"*.deb "$RELEASE/$BASE.deb"
    echo "==> Portable app (tar.gz)"
    "$JPACKAGE" "${COMMON[@]}" --type app-image --icon packaging/icons/icon.png --dest "$WORK/out"
    tar -czf "$RELEASE/$BASE.tar.gz" -C "$WORK/out" "$APP_NAME"
    ;;
esac

echo "==> Done:"
ls -la "$RELEASE"
