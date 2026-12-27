#!/usr/bin/env bash
set -euo pipefail

ANDROID_SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/opt/android-sdk}}"
PLATFORM="$ANDROID_SDK/platforms/android-35/android.jar"
BUILD_TOOLS="$ANDROID_SDK/build-tools/35.0.0"

if [ ! -f "$PLATFORM" ]; then
  echo "android-35 not found, checking available platforms..."
  PLATFORM=$(find "$ANDROID_SDK/platforms" -name android.jar | sort | tail -n 1)
fi
if [ ! -d "$BUILD_TOOLS" ]; then
  BUILD_TOOLS=$(find "$ANDROID_SDK/build-tools" -mindepth 1 -maxdepth 1 -type d | sort | tail -n 1)
fi

echo "Using platform: $PLATFORM"
echo "Using build-tools: $BUILD_TOOLS"

rm -rf build
mkdir -p build/gen build/compiled_res build/classes build/dex build/apk

# 1. Compile resources with aapt2
"$BUILD_TOOLS/aapt2" compile --dir app/src/main/res -o build/compiled_res.zip

# 2. Link resources & generate R.java
"$BUILD_TOOLS/aapt2" link \
  -o build/apk/unsigned.apk \
  -I "$PLATFORM" \
  --manifest app/src/main/AndroidManifest.xml \
  --java build/gen \
  build/compiled_res.zip \
  --auto-add-overlay

# 3. Compile Java sources
javac --release 11 \
  -classpath "$PLATFORM" \
  -d build/classes \
  $(find app/src/main/java build/gen -name '*.java')

# 4. Dex with d8
"$BUILD_TOOLS/d8" \
  --lib "$PLATFORM" \
  --output build/dex \
  $(find build/classes -name '*.class')

# 5. Add classes.dex to APK
(cd build/dex && zip -u ../apk/unsigned.apk classes.dex)

# 6. Align APK
"$BUILD_TOOLS/zipalign" -f -p 4 build/apk/unsigned.apk build/apk/aligned.apk

# 7. Sign APK with debug keystore
KEYSTORE="build/debug.keystore"
if [ ! -f "$KEYSTORE" ]; then
  keytool -genkeypair -v \
    -keystore "$KEYSTORE" \
    -storepass android \
    -alias androiddebugkey \
    -keypass android \
    -keyalg RSA \
    -keysize 2048 \
    -validity 10000 \
    -dname "CN=BattFake,O=raylix,C=FR"
fi

"$BUILD_TOOLS/apksigner" sign \
  --ks "$KEYSTORE" \
  --ks-pass pass:android \
  --key-pass pass:android \
  --ks-key-alias androiddebugkey \
  --out build/BattFake-1.0.0.apk \
  build/apk/aligned.apk

"$BUILD_TOOLS/apksigner" verify --verbose build/BattFake-1.0.0.apk
ls -lh build/BattFake-1.0.0.apk
