#!/usr/bin/env bash
# ============================================================
#  HTML转APK · 手机端转换器 —— 无 Gradle 构建脚本
#  依赖：JDK 17、Android build-tools(aapt2/d8/zipalign/apksigner)、android.jar
# ============================================================
set -e

# ---- 可用环境变量覆盖 ----
: "${JDK:=/usr/lib/jvm/java-17-openjdk-amd64}"       # JDK 目录
: "${SDK:=/opt/android-sdk}"                          # Android SDK 根目录
: "${BT:=build-tools/34.0.0}"                         # build-tools 相对路径
: "${PLATFORM:=platforms/android-34/android.jar}"     # android.jar 相对路径

export PATH="$JDK/bin:$PATH"
AAPT2="$SDK/$BT/aapt2"
D8="$SDK/$BT/d8"
ZIPALIGN="$SDK/$BT/zipalign"
APKSIGNER="$SDK/$BT/apksigner"
ANDROID_JAR="$SDK/$PLATFORM"

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

for f in "$AAPT2" "$D8" "$ZIPALIGN" "$APKSIGNER" "$ANDROID_JAR" "$JDK/bin/javac" libs/apksigner.jar; do
  [ -e "$f" ] || { echo "缺少依赖：$f"; exit 1; }
done

# ---- 本应用自身的签名密钥（只在构建时使用，不会打进 APK）----
# 可通过 KS_PATH / KS_ALIAS / KS_PASS 覆盖；未提供密码时自动生成并保存在 keys/.pass
KEYS_DIR="${KEYS_DIR:-keys}"
KS="${KS_PATH:-$KEYS_DIR/app.p12}"
KS_ALIAS="${KS_ALIAS:-appkey}"
mkdir -p "$KEYS_DIR"
if [ -n "${KS_PASS:-}" ]; then
  PASS="$KS_PASS"
elif [ -f "$KEYS_DIR/.pass" ]; then
  PASS="$(cat "$KEYS_DIR/.pass")"
elif [ -f "$KS" ]; then
  echo "已存在签名密钥 $KS，但没有找到密码。请设置 KS_PASS 后重试。"
  exit 1
else
  PASS="$(head -c 16 /dev/urandom | od -An -tx1 | tr -d ' \n')"
  printf '%s' "$PASS" > "$KEYS_DIR/.pass"
  chmod 600 "$KEYS_DIR/.pass"
fi
if [ ! -f "$KS" ]; then
  echo "未找到签名密钥，自动生成：$KS"
  keytool -genkeypair -keystore "$KS" -storetype PKCS12 -alias "$KS_ALIAS" \
    -keyalg RSA -keysize 2048 -validity 20000 \
    -storepass "$PASS" -keypass "$PASS" \
    -dname "CN=HTML2APK, OU=App, O=App, L=CN, ST=CN, C=CN"
fi

rm -rf build && mkdir -p build/{classes,dex,res,flat}

echo "[1/6] 编译 Java"
javac -source 8 -target 8 -nowarn -encoding UTF-8 \
  -bootclasspath "$ANDROID_JAR" -cp libs/apksigner.jar \
  -d build/classes \
  src/com/doubao/html2apk/ConverterActivity.java \
  src/com/doubao/html2apk/ApkFileProvider.java \
  src/com/doubao/html2apk/core/MiniApkBuilder.java \
  src/com/doubao/html2apk/core/OnDeviceKeys.java

echo "[2/6] d8 生成 dex（内嵌 apksig 签名库）"
"$D8" --release --min-api 26 --lib "$ANDROID_JAR" --output build/dex \
  $(find build/classes -name '*.class') libs/apksigner.jar

echo "[3/6] aapt2 编译资源"
"$AAPT2" compile --dir app/res -o build/flat
FLATS=$(find build/flat -name '*.flat' | tr '\n' ' ')

echo "[4/6] aapt2 link"
"$AAPT2" link -o build/base.apk \
  -I "$ANDROID_JAR" \
  --manifest app/AndroidManifest.xml \
  -A app/assets \
  $FLATS

echo "[5/6] 并入 classes.dex"
cd build
cp base.apk unsigned.apk
zip -q -X -j unsigned.apk dex/classes.dex
cd "$ROOT"

echo "[6/6] 对齐 + 签名"
"$ZIPALIGN" -f -p 4 build/unsigned.apk build/aligned.apk
"$APKSIGNER" sign \
  --ks "$KS" --ks-pass "pass:$PASS" --key-pass "pass:$PASS" \
  --ks-key-alias "$KS_ALIAS" --v4-signing-enabled false \
  --out build/HTML2APK.apk build/aligned.apk

echo
echo "构建完成：$ROOT/build/HTML2APK.apk"
"$APKSIGNER" verify -v build/HTML2APK.apk | grep -E "Verified using"
"$AAPT2" dump badging build/HTML2APK.apk | head -3
