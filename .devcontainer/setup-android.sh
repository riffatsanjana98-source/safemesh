#!/bin/bash
set -e
WS="$(cd "$(dirname "$0")/.." && pwd)"
export ANDROID_HOME="$HOME/android-sdk"
command -v unzip >/dev/null || sudo apt-get install -y unzip
mkdir -p "$ANDROID_HOME/cmdline-tools"
cd /tmp
curl -L -o cmdtools.zip https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
unzip -q -o cmdtools.zip -d "$ANDROID_HOME/cmdline-tools"
rm -rf "$ANDROID_HOME/cmdline-tools/latest"
mv "$ANDROID_HOME/cmdline-tools/cmdline-tools" "$ANDROID_HOME/cmdline-tools/latest"
yes | "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" --licenses > /dev/null || true
"$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" "platform-tools" "platforms;android-34" "build-tools;34.0.0"
echo "sdk.dir=$ANDROID_HOME" > "$WS/local.properties"
echo "Android SDK ready"
