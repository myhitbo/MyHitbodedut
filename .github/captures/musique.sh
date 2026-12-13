#!/usr/bin/env bash
# Diagnostic de la musique (musique-play.yml) : l'AAB installé par bundletool, puis l'APK.
set -u
cd "$(dirname "$0")/../.."
mkdir -p out
adb wait-for-device
adb shell svc power stayon true || true
adb shell input keyevent KEYCODE_WAKEUP || true
adb shell wm dismiss-keyguard || true
adb shell settings put global hide_error_dialogs 1 || true
adb shell pm disable-user --user 0 com.google.android.apps.nexuslauncher || true
adb logcat -G 16M || true

BT="java -jar $RUNNER_TEMP/bundletool.jar"
AAB=android/app/build/outputs/bundle/fullRelease/app-full-release.aab
APK=$(ls android/app/build/outputs/apk/full/release/*.apk | head -1)
KS="--ks=android/keystore/myhitbodedut-dev.jks --ks-pass=pass:myhitbodedut --ks-key-alias=myhitbodedut --key-pass=pass:myhitbodedut"

essai() {
  nom=$1
  mkdir -p "out/$nom"
  CAPTURES_OUT="$PWD/out/$nom" MUSIQUE_NOM="$nom" python3 .github/captures/musique.py || true
  adb logcat -d -v time > "out/$nom/logcat.txt" || true
  adb logcat -b crash -d > "out/$nom/plantages.txt" || true
  adb shell am force-stop com.myhitbodedut || true
  adb uninstall com.myhitbodedut || true
  adb logcat -c || true
}

# 1. Comme Play : les APK découpés pour cet appareil, tirés de l'AAB.
$BT build-apks --bundle="$AAB" --output=/tmp/app.apks --connected-device $KS --overwrite
unzip -l /tmp/app.apks
$BT install-apks --apks=/tmp/app.apks || echo "install-apks echoue"
essai aab

# 2. L'APK de la recette, pour comparer.
adb install -r "$APK" || echo "installation de l'APK echouee"
essai apk
