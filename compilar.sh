#!/bin/bash
# Compila Canary Navegador Android 1.1.1 sin Gradle (aapt2 + javac + d8).
# Uso:  JAVA_HOME=... ANDROID_JAR=... BUILD_TOOLS=... ./compilar.sh
# Genera salida/CanaryNavegador-Android-1.1.1-PRUEBA.apk firmado con una
# clave de PRUEBA generada al vuelo: sirve solo para comprobar que compila
# e instalar en un móvil de pruebas. NO es publicable ni actualiza la app
# instalada: para publicar hace falta la clave de release de Sergio.
set -euo pipefail
cd "$(dirname "$0")"
JAVA_HOME="${JAVA_HOME:?Define JAVA_HOME (JDK 17)}"
ANDROID_JAR="${ANDROID_JAR:?Define ANDROID_JAR (platforms/android-35/android.jar)}"
BUILD_TOOLS="${BUILD_TOOLS:?Define BUILD_TOOLS (build-tools/35.0.0)}"
export PATH="$JAVA_HOME/bin:$BUILD_TOOLS:$PATH"

rm -rf salida && mkdir -p salida/res-compilados salida/clases salida/dex
aapt2 compile --dir app/src/main/res -o salida/res-compilados
# aapt2 suelto necesita package=; Gradle lo pone desde namespace.
sed 's|<manifest |<manifest package="com.canaryos.navegador" |' \
  app/src/main/AndroidManifest.xml > salida/AndroidManifest.xml
aapt2 link -o salida/base.apk -I "$ANDROID_JAR" \
  --manifest salida/AndroidManifest.xml \
  -A app/src/main/assets \
  --java salida \
  --min-sdk-version 26 --target-sdk-version 35 \
  --version-code 12 --version-name 1.1.1 \
  salida/res-compilados/*.flat
find app/src/main/java salida/com -name '*.java' > salida/fuentes.txt
javac -encoding UTF-8 -source 17 -target 17 -cp "$ANDROID_JAR" \
  -d salida/clases @salida/fuentes.txt
d8 --lib "$ANDROID_JAR" --min-api 26 --output salida/dex \
  $(find salida/clases -name '*.class')
cd salida
zip -q base.apk dex/classes.dex
zipalign -f 4 base.apk alineado.apk
if [ ! -f clave-prueba.jks ]; then
  keytool -genkeypair -keystore clave-prueba.jks -storepass prueba123 \
    -alias prueba -keyalg RSA -keysize 2048 -validity 365 \
    -dname "CN=PRUEBA NO PUBLICAR, O=CanaryOS, C=ES" >/dev/null 2>&1
fi
apksigner sign --ks clave-prueba.jks --ks-pass pass:prueba123 \
  --out CanaryNavegador-Android-1.1.1-PRUEBA.apk alineado.apk
apksigner verify --print-certs CanaryNavegador-Android-1.1.1-PRUEBA.apk | head -3
ls -lh CanaryNavegador-Android-1.1.1-PRUEBA.apk
