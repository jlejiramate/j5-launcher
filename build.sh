#!/usr/bin/env bash
# Build J5 Launcher APK inside a GitHub Codespace and publish it as a GitHub Release.
# Usage (in the Codespace terminal):  bash build.sh
set -euo pipefail
cd "$(dirname "$0")"
WORK="$HOME/.j5tools"; mkdir -p "$WORK"

echo "==> 1/5 Java 17"
if ! java -version 2>&1 | grep -q '"17'; then
  sudo apt-get update -qq && sudo apt-get install -y -qq openjdk-17-jdk-headless unzip >/dev/null
  export JAVA_HOME=$(dirname $(dirname $(readlink -f $(which javac))))
fi

echo "==> 2/5 Android SDK"
export ANDROID_HOME="$WORK/android-sdk"
if [ ! -d "$ANDROID_HOME/platforms/android-35" ]; then
  mkdir -p "$ANDROID_HOME/cmdline-tools"
  curl -sL -o /tmp/cmd.zip https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
  unzip -q -o /tmp/cmd.zip -d "$ANDROID_HOME/cmdline-tools"
  rm -rf "$ANDROID_HOME/cmdline-tools/latest"; mv "$ANDROID_HOME/cmdline-tools/cmdline-tools" "$ANDROID_HOME/cmdline-tools/latest"
  yes | "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" --licenses >/dev/null || true
  "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" "platforms;android-35" "build-tools;35.0.0" "platform-tools" >/dev/null
fi
echo "sdk.dir=$ANDROID_HOME" > local.properties

echo "==> 3/5 Gradle 8.10.2"
if [ ! -x "$WORK/gradle-8.10.2/bin/gradle" ]; then
  curl -sL -o /tmp/gradle.zip https://services.gradle.org/distributions/gradle-8.10.2-bin.zip
  unzip -q -o /tmp/gradle.zip -d "$WORK"
fi

echo "==> 4/5 Building APK (5-10 min)"
"$WORK/gradle-8.10.2/bin/gradle" assembleRelease --no-daemon -q
APK=$(ls app/build/outputs/apk/release/*.apk | head -1)
cp "$APK" J5Launcher.apk

echo "==> 5/5 Publishing release"
TAG="v$(date +%Y%m%d-%H%M)"
gh release create "$TAG" J5Launcher.apk --title "J5 Launcher $TAG" --notes "APK for the Navlynx box" --latest
echo
echo "DONE  ->  https://github.com/$(gh repo view --json nameWithOwner -q .nameWithOwner)/releases/latest"
