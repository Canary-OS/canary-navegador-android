package com.canaryos.navegador;

/**
 * Error 2 (1.1.1): el modo incógnito vive en su propio proceso
 * (android:process=":incognito" en el manifiesto) para poder usar un
 * perfil WebView separado con WebView.setDataDirectorySuffix("incognito").
 * Así sus cookies y su almacenamiento no se mezclan con los del modo
 * normal y se borran enteros al cerrar la ventana.
 */
public class ActividadIncognito extends MainActivity {
}
