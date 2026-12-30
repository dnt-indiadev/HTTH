#!/usr/bin/env bash
set -euo pipefail

REPO_ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
APP_DIR="$REPO_ROOT/tools/android-apk"
OUT_DIR="$REPO_ROOT/build/android-apk"

SDK_ROOT="${ANDROID_SDK_ROOT:-/opt/android-sdk}"
BUILD_TOOLS="${BUILD_TOOLS:-$SDK_ROOT/build-tools/35.0.0}"
PLATFORM_JAR="${PLATFORM_JAR:-$SDK_ROOT/platforms/android-35/android.jar}"

AAPT2="$BUILD_TOOLS/aapt2"
D8="$BUILD_TOOLS/d8"
ZIPALIGN="$BUILD_TOOLS/zipalign"
APKSIGNER="$BUILD_TOOLS/apksigner"

rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR/res/mipmap-xxxhdpi" "$OUT_DIR/gen" "$OUT_DIR/obj" "$OUT_DIR/dex" "$OUT_DIR/stage"

# Use game logo or fallback icon as launcher icon
if [ -f "$REPO_ROOT/client/unity/Prj_Unity_Htth/Assets/Resources/res/x4/new/logo.png" ]; then
  cp "$REPO_ROOT/client/unity/Prj_Unity_Htth/Assets/Resources/res/x4/new/logo.png" "$OUT_DIR/res/mipmap-xxxhdpi/ic_launcher.png"
else
  cp "$REPO_ROOT/data/icon/x2/1000.png" "$OUT_DIR/res/mipmap-xxxhdpi/ic_launcher.png"
fi

# 1. Compile Android resources
"$AAPT2" compile --dir "$OUT_DIR/res" -o "$OUT_DIR/resources.zip"

# 2. Link resources + manifest + bundled assets into base APK
"$AAPT2" link \
  -I "$PLATFORM_JAR" \
  --manifest "$APP_DIR/AndroidManifest.xml" \
  -A "$APP_DIR/assets" \
  --java "$OUT_DIR/gen" \
  -o "$OUT_DIR/unsigned.apk" \
  "$OUT_DIR/resources.zip"

# 3. Compile Java activity against android.jar (target Java 11 bytecode for d8)
javac --release 11 \
  -classpath "$PLATFORM_JAR" \
  -d "$OUT_DIR/obj" \
  "$APP_DIR/src/com/htth/mobile/MainActivity.java" \
  "$OUT_DIR/gen/com/htth/mobile/R.java"

# 4. Convert JVM .class files to Android classes.dex
"$D8" \
  --min-api 22 \
  --lib "$PLATFORM_JAR" \
  --output "$OUT_DIR/dex" \
  "$OUT_DIR/obj/com/htth/mobile/"*.class

# 5. Add classes.dex into APK
cp "$OUT_DIR/unsigned.apk" "$OUT_DIR/with-dex.apk"
python3 - "$OUT_DIR/with-dex.apk" "$OUT_DIR/dex/classes.dex" <<'PY'
import sys, zipfile
with zipfile.ZipFile(sys.argv[1], 'a', compression=zipfile.ZIP_DEFLATED) as zf:
    zf.write(sys.argv[2], 'classes.dex')
PY

# 6. Zipalign on 4-byte boundary
"$ZIPALIGN" -f -p 4 "$OUT_DIR/with-dex.apk" "$OUT_DIR/aligned.apk"

# 7. Generate local debug signing key (outside git tracking) and sign APK (v1+v2+v3)
KEYSTORE="$OUT_DIR/htth-debug.keystore"
keytool -genkeypair -v \
  -keystore "$KEYSTORE" \
  -storepass android123 \
  -keypass android123 \
  -alias htth \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -dname "CN=HTTH Mobile, OU=Dev, O=HTTH, L=VN, S=VN, C=VN" >/dev/null 2>&1

FINAL_APK="$OUT_DIR/HTTH-Mobile-v1.0.apk"
"$APKSIGNER" sign \
  --ks "$KEYSTORE" \
  --ks-key-alias htth \
  --ks-pass pass:android123 \
  --key-pass pass:android123 \
  --out "$FINAL_APK" \
  "$OUT_DIR/aligned.apk"

# 8. Verify APK signature & metadata
"$APKSIGNER" verify --verbose "$FINAL_APK"
"$AAPT2" dump badging "$FINAL_APK" | head -n 10
ls -lh "$FINAL_APK"
