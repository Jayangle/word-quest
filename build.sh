#!/bin/bash
set -euo pipefail
export JAVA_HOME=~/workspace/jdk/jdk-17.0.21.1+2
export ANDROID_HOME=~/workspace/android-sdk
export PATH=$JAVA_HOME/bin:$PATH
BT=$ANDROID_HOME/build-tools/34.0.0
AJAR=$ANDROID_HOME/platforms/android-34/android.jar
cd ~/workspace/word-quest-android
rm -rf build && mkdir -p build/classes build/dex

# 1. Compile + link resources, manifest and assets
$BT/aapt2 compile --dir res -o build/res.zip
$BT/aapt2 link -o build/unsigned.apk \
  -I $AJAR \
  --manifest AndroidManifest.xml \
  -A assets \
  build/res.zip

# 2. Compile Java and dex it
javac -source 17 -target 17 -cp $AJAR -d build/classes \
  src/com/young/wordquest/MainActivity.java
$BT/d8 --lib $AJAR --min-api 24 --output build/dex \
  $(find build/classes -name '*.class')

# 3. Add dex into APK, align, sign
cd build/dex && zip -q ../unsigned.apk classes.dex && cd ../..
$BT/zipalign -f -p 4 build/unsigned.apk build/aligned.apk

if [ ! -f debug.keystore ]; then
  keytool -genkeypair -keystore debug.keystore -storepass android -keypass android \
    -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Android Debug,O=Android,C=US" > /dev/null 2>&1
fi
mkdir -p ~/workspace/your_files/word-quest-android
$BT/apksigner sign --ks debug.keystore --ks-pass pass:android --key-pass pass:android \
  --out ~/workspace/your_files/word-quest-android/WordQuest.apk build/aligned.apk
echo BUILD_OK
