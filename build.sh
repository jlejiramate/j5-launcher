#!/usr/bin/env bash
# Build J5 Launcher APK inside a GitHub Codespace and publish it as a GitHub Release.
# Usage (in the Codespace terminal):  bash build.sh
set -euo pipefail
cd "$(dirname "$0")"
WORK="$HOME/.j5tools"; mkdir -p "$WORK"

echo "==> 1/5 Java"
JV=$(java -version 2>&1 | sed -n 's/.*version "\([0-9]*\).*/\1/p' | head -1 || true)
if [ -z "$JV" ] || [ "$JV" -lt 17 ]; then
  for d in /usr/local/sdkman/candidates/java/* /usr/lib/jvm/*; do
    if [ -x "$d/bin/java" ] && "$d/bin/java" -version 2>&1 | grep -qE 'version "(1[7-9]|2[0-9])'; then export JAVA_HOME="$d"; export PATH="$d/bin:$PATH"; break; fi
  done
fi
java -version 2>&1 | head -1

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
if ! "$WORK/gradle-8.10.2/bin/gradle" assembleRelease --no-daemon --stacktrace > build-log.txt 2>&1; then
  echo "BUILD FAILED - sending log to Claude..."
  git fetch -q origin logs 2>/dev/null || true
  cp build-log.txt /tmp/build-log.txt
  git stash -q -u || true
  git checkout -q -B logs
  git rm -rq --cached . >/dev/null 2>&1 || true
  cp /tmp/build-log.txt build-log.txt
  git add -f build-log.txt
  git -c user.name=j5 -c user.email=j5@local commit -qm "build log $(date +%H:%M)"
  git push -q -f origin logs
  git checkout -q -f main; git stash pop -q 2>/dev/null || true
  echo "Log sent. Tell Claude: ส่ง log แล้ว"
  exit 1
fi
APK=$(ls app/build/outputs/apk/release/*.apk | head -1)
cp "$APK" J5Launcher.apk

echo "==> 5/5 Publishing release"
TAG="v$(date +%Y%m%d-%H%M)"
gh release create "$TAG" J5Launcher.apk --title "J5 Launcher $TAG" --notes "APK for the Navlynx box" --latest
echo
echo "DONE  ->  https://github.com/$(gh repo view --json nameWithOwner -q .nameWithOwner)/releases/latest"
