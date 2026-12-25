# Canary Navegador Android 1.1.1

Fuente reconstruida descompilando el APK 1.1.0 con jadx (el repo
`Canary-OS/canary-navegador-android` solo tenía README) y con los 15
arreglos del análisis de seguridad aplicados. Informe completo:
`../../ARREGLOS-NAVEGADOR-ANDROID-1.1.1.md`.

- Paquete `com.canaryos.navegador`, versión **1.1.1 (código 12)**,
  minSdk 26, targetSdk 35, sin librerías de terceros.
- Proyecto Gradle normal (Android Studio) + `compilar.sh` para compilar
  sin Gradle con JDK 17 y build-tools 35.
- `salida/CanaryNavegador-Android-1.1.1-PRUEBA.apk` está firmado con una
  clave de **prueba**: solo comprueba que compila. **No publicar**: para
  actualizar la app instalada hace falta la clave de release de Sergio
  (la del certificado CN=CanaryOS de la 1.1.0). Si esa clave se perdió,
  hay que generar una nueva en su PC, guardarla con copia de seguridad y
  reinstalar la app (Android no acepta otra firma como actualización).

Si Sergio conserva la fuente original, mejor aplicar estos cambios sobre
ella: esta reconstrucción es fiel en funciones y aspecto, pero los
nombres internos son los del descompilado.
