package com.canaryos.navegador;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.PowerManager;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import android.view.MotionEvent;
import android.view.WindowInsets;
import android.os.PowerManager;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.SafeBrowsingResponse;
import android.webkit.WebStorage;
import android.webkit.DownloadListener;
import android.webkit.JavascriptInterface;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.CompoundButton;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import com.canaryos.navegador.ServicioMusica;
import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.regex.Matcher;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class MainActivity extends Activity {
    // Error 13 (1.1.1): el agente de escritorio para WhatsApp Web se deriva del
    // agente real del WebView (misma version de Chrome), no va fijo en el codigo.
    String agenteEscritorio() {
        String real = this.agenteMovil == null ? "" : this.agenteMovil;
        Matcher m = Pattern.compile("Chrome/([0-9.]+)").matcher(real);
        String version = m.find() ? m.group(1) : "120.0.0.0";
        return "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/" + version + " Safari/537.36";
    }
    static final int AMARILLO = -10752;
    static final int BARRA = -13947856;
    static final String BUSCADOR = "https://www.google.com/search?q=";
    static final int CAMPO = -13289926;
    static final int FONDO = -14671580;
    static final String INCOGNITO = "file:///android_asset/incognito.html";
    static final String INICIO = "file:///android_asset/inicio.html";
    static final String SCRIPT_AJUSTE = "(function(){if(window.__canaryAjuste)return;window.__canaryAjuste=true;var css=document.createElement('style');css.textContent='html,body{max-width:100vw !important;overflow-x:hidden !important;}'+'ytm-app,ytm-watch,ytm-single-column-watch-next-results-renderer,ytm-item-section-renderer,ytm-browse,ytm-search{max-width:100vw !important;box-sizing:border-box !important;}'+'ytm-player,#player,#movie_player,.html5-video-player,.player-container,#player-container-id{max-width:100vw !important;box-sizing:border-box !important;}'+'img,video{max-width:100% !important;}';(document.head||document.documentElement).appendChild(css);var ultimo=0;function ajustar(){try{var de=document.documentElement;de.style.zoom='';var iw=window.innerWidth||de.clientWidth;var sw=Math.max(de.scrollWidth,document.body?document.body.scrollWidth:0);if(iw>0&&sw>iw+2){var z=iw/sw;if(z>=0.6&&z<1){de.style.zoom=z;ultimo=z;}else{ultimo=1;}}else{ultimo=1;}}catch(e){}}window.__canaryAjustar=ajustar;var t=null;function pronto(){clearTimeout(t);t=setTimeout(ajustar,120);}window.addEventListener('resize',pronto);window.addEventListener('orientationchange',function(){setTimeout(ajustar,80);setTimeout(ajustar,350);setTimeout(ajustar,900);});ajustar();setTimeout(ajustar,300);setTimeout(ajustar,900);setTimeout(ajustar,1800);})();";
    // Error 16 (1.1.1): la musica se paraba a veces al salir y volvia al
    // entrar. Causas: el aviso "segundo plano" llegaba tarde a la pagina
    // (evaluateJavascript encolado tras el pause del sistema), el script
    // contaba "en pausa" si el reproductor estaba cargando (readyState<2)
    // y el puente descartaba avisos por el limite de 400 ms. Ahora el
    // script detecta el fondo real con el getter original de
    // document.hidden, bloquea la pausa del sistema aunque el aviso nativo
    // no haya llegado, recuerda que elemento sonaba y no confunde
    // "cargando" con "pausado por el usuario".
    static final String SCRIPT_MEDIA =
        "(function(){if(window.__canaryMedia)return;window.__canaryMedia=true;"
        + "window.__canarySegundoPlano=false;window.__canaryQuiereSonar=false;"
        + "window.__canaryPausaPermitida=false;window.__canaryPausaConServicio=false;"
        + "window.__canaryPrincipal=null;var ultimoAviso=null;"
        + "var descHidden=null;try{descHidden=Object.getOwnPropertyDescriptor(Document.prototype,'hidden');}catch(e){}"
        + "function fondoReal(){try{if(descHidden&&descHidden.get)return !!descHidden.get.call(document);}catch(e){}return !!window.__canarySegundoPlano;}"
        + "window.__canaryFondoReal=fondoReal;"
        + "try{Object.defineProperty(document,'hidden',{get:function(){return false;},configurable:true});}catch(e){}"
        + "try{Object.defineProperty(document,'visibilityState',{get:function(){return 'visible';},configurable:true});}catch(e){}"
        + "try{document.hasFocus=function(){return true;};}catch(e){}"
        + "['visibilitychange','webkitvisibilitychange','freeze'].forEach(function(nombre){try{window.addEventListener(nombre,function(e){e.stopPropagation();e.stopImmediatePropagation();},true);document.addEventListener(nombre,function(e){e.stopPropagation();e.stopImmediatePropagation();},true);}catch(e){}});"
        + "try{var pausaOrig=HTMLMediaElement.prototype.pause;HTMLMediaElement.prototype.pause=function(){"
        + "if(window.__canaryQuiereSonar&&!window.__canaryPausaPermitida&&!this.ended&&(window.__canarySegundoPlano||fondoReal()))return;"
        + "return pausaOrig.apply(this,arguments);};}catch(e){}"
        + "function principal(){var p=window.__canaryPrincipal;"
        + "if(p&&document.contains(p))return p;"
        + "var medias=document.querySelectorAll('video,audio');"
        + "for(var i=0;i<medias.length;i++){if(!medias[i].paused&&!medias[i].ended)return medias[i];}"
        + "return document.querySelector('video.html5-main-video')||document.querySelector('video,audio');}"
        + "window.__canaryPlay=function(){try{var m=principal();if(m&&m.paused&&!m.ended){"
        + "var promesa=m.play();if(promesa&&promesa.catch)promesa.catch(function(){"
        + "setTimeout(function(){if(window.__canaryQuiereSonar&&!window.__canaryPausaPermitida)window.__canaryPlay();},600);});}}catch(e){}};"
        + "function revisar(){try{var medias=document.querySelectorAll('video,audio');var suena=false;"
        + "for(var i=0;i<medias.length;i++){var m=medias[i];"
        + "if(!m.paused&&!m.ended){suena=true;window.__canaryPrincipal=m;break;}}"
        + "if(suena){window.__canaryQuiereSonar=true;window.__canaryPausaPermitida=false;}"
        + "if(suena!==ultimoAviso){ultimoAviso=suena;"
        + "try{if(navigator.mediaSession)navigator.mediaSession.playbackState=suena?'playing':'paused';}catch(e){}"
        + "if(window.CanaryMedia)CanaryMedia.estado(suena,document.title||'');}}catch(e){}}"
        + "window.__canaryRevisar=revisar;"
        + "setInterval(function(){try{if(window.__canaryQuiereSonar&&!window.__canaryPausaPermitida&&(window.__canarySegundoPlano||fondoReal()))window.__canaryPlay();revisar();}catch(e){}},500);"
        + "document.addEventListener('play',function(e){window.__canaryPrincipal=e.target;window.__canaryQuiereSonar=true;window.__canaryPausaPermitida=false;window.__canaryPausaConServicio=false;setTimeout(revisar,50);},true);"
        + "document.addEventListener('playing',function(e){window.__canaryPrincipal=e.target;setTimeout(revisar,50);},true);"
        + "document.addEventListener('waiting',function(){setTimeout(revisar,50);},true);"
        + "document.addEventListener('stalled',function(){setTimeout(revisar,50);},true);"
        + "document.addEventListener('pause',function(e){"
        + "if(window.__canaryPausaPermitida){window.__canaryQuiereSonar=false;"
        + "if(!window.__canaryPausaConServicio&&window.CanaryMedia&&CanaryMedia.pausaUsuario)CanaryMedia.pausaUsuario(document.title||'');}"
        + "else if(window.__canaryQuiereSonar&&(window.__canarySegundoPlano||fondoReal())){"
        + "setTimeout(function(){window.__canaryPlay();},80);setTimeout(function(){window.__canaryPlay();},450);}"
        + "else{window.__canaryQuiereSonar=false;}"
        + "setTimeout(revisar,60);},true);"
        + "document.addEventListener('ended',function(e){var acabado=e.target;"
        + "setTimeout(function(){try{var medias=document.querySelectorAll('video,audio');var suena=false;"
        + "for(var i=0;i<medias.length;i++){if(!medias[i].paused&&!medias[i].ended)suena=true;}"
        + "if(!suena&&acabado===window.__canaryPrincipal){window.__canaryQuiereSonar=false;window.__canaryPausaPermitida=true;}"
        + "revisar();}catch(err){}},1800);},true);"
        + "revisar();})();";
    static final String SCRIPT_PAGINA = "(function(){if(window.__canaryBloqueador)return;window.__canaryBloqueador=true;var css=document.createElement('style');css.textContent=['ins.adsbygoogle,.adsbygoogle,iframe[src*=\"doubleclick\"],iframe[src*=\"googlesyndication\"]','[id^=\"google_ads_\"],[class*=\"taboola\"],[id*=\"taboola\"],[class*=\"outbrain\"],[id*=\"outbrain\"]','.ytp-ad-overlay-container,.ytp-ad-text-overlay,#player-ads,ytd-ad-slot-renderer,ytd-promoted-sparkles-web-renderer,ytd-display-ad-renderer,ytd-companion-slot-renderer,#masthead-ad','ytd-in-feed-ad-layout-renderer,ytd-banner-promo-renderer','{display:none !important;}'].join('');(document.head||document.documentElement).appendChild(css);if(/(^|\\.)youtube(-nocookie)?\\.com$/.test(location.hostname)){var volumenAntes=null;var saltar='.ytp-skip-ad-button,.ytp-ad-skip-button,.ytp-ad-skip-button-modern,.ytp-ad-skip-button-slot button,.ytp-ad-skip-button-container button,button.ytp-ad-skip-button-modern';var cerrar='.ytp-ad-overlay-close-button,.ytp-ad-overlay-close-container button,.ytp-ad-image-overlay .ytp-ad-overlay-close-button';setInterval(function(){try{var s=document.querySelector(saltar);if(s)s.click();var c=document.querySelector(cerrar);if(c)c.click();var rep=document.querySelector('.html5-video-player');var video=document.querySelector('video.html5-main-video');if(!rep||!video)return;var hay=rep.classList.contains('ad-showing')||rep.classList.contains('ad-interrupting');if(hay){if(volumenAntes===null){volumenAntes=video.muted?0:video.volume;}video.muted=true;}else if(volumenAntes!==null){video.muted=volumenAntes===0;if(volumenAntes>0)video.volume=volumenAntes;volumenAntes=null;}}catch(e){}},600);}})();";
    static final int SUAVE = -4341306;
    static final int TEXTO = -1;
    static final String URL_RELEASE = "https://api.github.com/repos/Canary-OS/canary-navegador-android/releases/latest";
    static final String VERSION = "1.1.1";
    TextView adelante;
    String agenteMovil;
    TextView atras;
    LinearLayout barraInferior;
    LinearLayout barraSuperior;
    TextView botonActualizar;
    TextView botonPestanas;
    WebChromeClient.CustomViewCallback callbackCompleta;
    FrameLayout contenedorWeb;
    EditText direccion;
    boolean esHorizontal;
    TextView estrella;
    TextView candado;
    LinearLayout filaPestanas;
    boolean incognito;
    boolean mediaQueriaSonar;
    boolean mediaSonando;
    long momentoSegundoPlano;
    String nombrePendiente;
    LinearLayout panel;
    SharedPreferences prefs;
    ProgressBar progreso;
    FrameLayout raiz;
    BroadcastReceiver receptorUpdate;
    TextView reloj;
    HorizontalScrollView scrollPestanas;
    ValueCallback<Uri[]> subidaArchivos;
    TextView textoTiempoUso;
    boolean tickActivo;
    long tiempoUsoSegundos;
    String urlPendiente;
    boolean ventanaEnfocada;
    String versionPendiente;
    boolean vigilanteActivo;
    long ultimoArranqueServicio;
    final Runnable tareaParoPausado = new Runnable() {
        @Override public void run() {
            if (MainActivity.this.enPrimerPlano && !MainActivity.this.mediaSonando) {
                MainActivity.this.mediaQueriaSonar = false;
                ServicioMusica.parar(MainActivity.this);
                MainActivity.this.actualizarVisibilidadPestanas();
            }
        }
    };
    View vistaCompleta;
    WebView web;
    WebView webMedia;
    static final String[] DOMINIOS_ANUNCIOS = {"doubleclick.net", "googlesyndication.com", "googleadservices.com", "google-analytics.com", "googletagmanager.com", "googletagservices.com", "adservice.google.com", "pagead2.googlesyndication.com", "amazon-adsystem.com", "taboola.com", "outbrain.com", "criteo.com", "criteo.net", "scorecardresearch.com", "quantserve.com", "advertising.com", "adnxs.com", "adsrvr.org", "rubiconproject.com", "pubmatic.com", "openx.net", "smartadserver.com", "yieldmo.com", "moatads.com", "adsafeprotected.com", "casalemedia.com", "bidswitch.net", "sharethrough.com", "teads.tv", "spotxchange.com", "springserve.com", "connatix.com", "mgid.com", "revcontent.com", "facebook.net", "connect.facebook.net", "analytics.twitter.com", "bat.bing.com", "clarity.ms", "hotjar.com", "fullstory.com", "mixpanel.com", "segment.io", "amplitude.com", "mc.yandex.ru", "adform.net", "adroll.com", "demdex.net", "everesttech.net", "krxd.net", "bluekai.com", "exelator.com", "turn.com"};
    static final Pattern PATRON_DOMINIO = Pattern.compile("^(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[a-z]{2,}(:\\d{1,5})?([/?#].*)?$", 2);
    static final Pattern PATRON_LOCAL = Pattern.compile("^(localhost|\\d{1,3}(\\.\\d{1,3}){3})(:\\d{1,5})?([/?#].*)?$", 2);
    final List<WebView> pestanas = new ArrayList();
    int pestanaActiva = 0;
    long idDescargaUpdate = -1;
    long ultimoChequeoUpdate = 0;
    boolean enPrimerPlano = true;
    String tituloMedia = "";
    final Handler vigilante = new Handler(Looper.getMainLooper());
    final Handler relojHandler = new Handler(Looper.getMainLooper());
    final Runnable tick = new Runnable() { // from class: com.canaryos.navegador.MainActivity.1
        @Override // java.lang.Runnable
        public void run() {
            MainActivity.this.actualizarReloj();
            MainActivity.this.contarSegundoUso();
            MainActivity.this.relojHandler.postDelayed(this, 1000L);
        }
    };

    class PuenteMedia {
        final WebView origen;
        long ultimoAviso = 0;
        Boolean ultimoEstado = null;

        PuenteMedia(WebView webView) {
            this.origen = webView;
        }

        boolean origenValido(boolean arrancando) {
            // Error 4 (1.1.1): solo la pestana visible (o la que ya suena)
            // puede arrancar la musica, y solo desde https.
            if (arrancando && this.origen != MainActivity.this.web
                    && this.origen != MainActivity.this.webMedia) {
                return false;
            }
            String urlOrigen = null;
            try {
                urlOrigen = this.origen.getUrl();
            } catch (Exception e) {
            }
            return !arrancando || (urlOrigen != null && urlOrigen.startsWith("https://"));
        }

        @JavascriptInterface
        public void pausaUsuario(final String str) {
            // Pausa explicita en la propia pagina: se respeta y se para el
            // servicio. Solo puede hacerlo la pestana que suena.
            if (this.origen != MainActivity.this.webMedia || !origenValido(true)) {
                return;
            }
            MainActivity.this.runOnUiThread(new Runnable() {
                @Override public void run() {
                    if (PuenteMedia.this.origen != MainActivity.this.webMedia) return;
                    MainActivity.this.vigilante.removeCallbacks(MainActivity.this.tareaParoPausado);
                    MainActivity.this.mediaSonando = false;
                    MainActivity.this.mediaQueriaSonar = false;
                    ServicioMusica.parar(MainActivity.this);
                    MainActivity.this.actualizarVisibilidadPestanas();
                }
            });
        }

        @JavascriptInterface
        public void estado(final boolean z, final String str) {
            // Error 16: el limite de avisos solo descarta duplicados; un
            // cambio de estado (play/pause) nunca se pierde por llegar
            // dentro de los 400 ms del aviso anterior.
            long ahora = System.currentTimeMillis();
            if (this.ultimoEstado != null && this.ultimoEstado == z
                    && ahora - this.ultimoAviso < 400) {
                return;
            }
            this.ultimoAviso = ahora;
            this.ultimoEstado = z;
            if (!origenValido(z)) {
                return;
            }
            MainActivity.this.runOnUiThread(new Runnable() {
                @Override public void run() {
                    if (z) {
                        MainActivity.this.vigilante.removeCallbacks(MainActivity.this.tareaParoPausado);
                        MainActivity.this.mediaSonando = true;
                        MainActivity.this.mediaQueriaSonar = true;
                        MainActivity.this.webMedia = PuenteMedia.this.origen;
                        String titulo = str == null ? "" : str.replaceAll("[\\p{Cntrl}]", " ").trim();
                        if (titulo.length() > 120) titulo = titulo.substring(0, 120);
                        MainActivity.this.tituloMedia = titulo;
                        // Arrancar el servicio en primer plano AHORA, mientras
                        // la app aun esta visible: desde segundo plano
                        // Android 12+ puede prohibir arrancarlo.
                        MainActivity.this.asegurarServicioMusica(true);
                        MainActivity.this.arrancarVigilante();
                        MainActivity.this.actualizarVisibilidadPestanas();
                        return;
                    }
                    if (PuenteMedia.this.origen != MainActivity.this.webMedia) return;
                    MainActivity.this.mediaSonando = false;
                    boolean saliendo = !MainActivity.this.enPrimerPlano
                            || !MainActivity.this.ventanaEnfocada
                            || System.currentTimeMillis() - MainActivity.this.momentoSegundoPlano < 4000;
                    if (MainActivity.this.mediaQueriaSonar && saliendo) {
                        // Pausa del sistema al salir, no del usuario: se
                        // mantiene el servicio y se reanuda.
                        MainActivity.this.asegurarServicioMusica(true);
                        MainActivity.this.arrancarVigilante();
                        MainActivity.this.reanudarMediaRepetido();
                    } else if (MainActivity.this.mediaQueriaSonar) {
                        // Pausa ambigua en primer plano (cargando, anuncio,
                        // cambio de pista): gracia antes de parar el
                        // servicio, para no perder el primer plano.
                        ServicioMusica.actualizar(MainActivity.this, MainActivity.this.tituloMedia, false);
                        MainActivity.this.vigilante.removeCallbacks(MainActivity.this.tareaParoPausado);
                        MainActivity.this.vigilante.postDelayed(MainActivity.this.tareaParoPausado, 6000L);
                    } else {
                        ServicioMusica.actualizar(MainActivity.this, MainActivity.this.tituloMedia, false);
                    }
                }
            });
        }
    }

    LinearLayout abrirPanel(String str) {
        cerrarPanel();
        LinearLayout linearLayout = new LinearLayout(this);
        this.panel = linearLayout;
        linearLayout.setOrientation(1);
        this.panel.setBackgroundColor(BARRA);
        this.panel.setPadding(dp(16), dp(12), dp(16), dp(16));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextColor(TEXTO);
        textView.setTextSize(19.0f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        linearLayout2.addView(textView, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(botonBarra("✕", new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.16
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.cerrarPanel();
            }
        }));
        this.panel.addView(linearLayout2);
        ScrollView scrollView = new ScrollView(this);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        scrollView.addView(linearLayout3);
        this.panel.addView(scrollView, new LinearLayout.LayoutParams(TEXTO, 0, 1.0f));
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(TEXTO, TEXTO);
        layoutParams.setMargins(dp(10), dp(this.esHorizontal ? 40 : 56), dp(10), dp(this.esHorizontal ? 44 : 64));
        this.raiz.addView(this.panel, layoutParams);
        return linearLayout3;
    }

    void actualizarDireccion(String str) {
        if (this.candado != null) {
            boolean inseguro = str != null && str.startsWith("http://") && !esLocal(str);
            this.candado.setText(inseguro ? "⚠" : "🔒");
            this.candado.setTextColor(inseguro ? -26368 : SUAVE);
            this.candado.setContentDescription(inseguro ? "Pagina sin cifrar (HTTP)" : "Conexion cifrada");
        }
        if (this.direccion.hasFocus()) {
            return;
        }
        if (str == null || str.startsWith("file:///android_asset/")) {
            this.direccion.setText("");
        } else {
            this.direccion.setText(str);
        }
    }

    void actualizarEstrella() {
        String url = this.web.getUrl();
        boolean z = !this.incognito && url != null && url.startsWith("http") && esFavorito(url);
        this.estrella.setText(z ? "★" : "☆");
        this.estrella.setTextColor(z ? AMARILLO : TEXTO);
    }

    void actualizarReloj() {
        if (this.reloj == null) {
            return;
        }
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm:ss", Locale.US);
            simpleDateFormat.setTimeZone(TimeZone.getTimeZone("Atlantic/Canary"));
            this.reloj.setText("🕐 " + simpleDateFormat.format(new Date()));
        } catch (Exception e) {
        }
    }

    boolean ajustarAgente(WebView webView, String str) {
        if (webView == null) {
            return false;
        }
        String str2 = esWhatsAppWeb(str) ? agenteEscritorio() : this.agenteMovil;
        if (str2 == null) {
            return false;
        }
        try {
            if (str2.equals(webView.getSettings().getUserAgentString())) {
                return false;
            }
            webView.getSettings().setUserAgentString(str2);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    void alternarFavorito() {
        String url = this.web.getUrl();
        if (this.incognito) {
            Toast.makeText(this, "En incógnito no se guardan favoritos", 0).show();
            return;
        }
        if (url == null || !url.startsWith("http")) {
            Toast.makeText(this, "Abre una página para guardarla en favoritos", 0).show();
            return;
        }
        JSONArray leerLista = leerLista("favoritos");
        JSONArray jSONArray = new JSONArray();
        boolean z = false;
        for (int i = 0; i < leerLista.length(); i++) {
            JSONObject optJSONObject = leerLista.optJSONObject(i);
            if (optJSONObject != null && url.equals(optJSONObject.optString("url"))) {
                z = true;
            } else if (optJSONObject != null) {
                jSONArray.put(optJSONObject);
            }
        }
        if (!z) {
            JSONObject jSONObject = new JSONObject();
            try {
                jSONObject.put("titulo", this.web.getTitle() == null ? url : this.web.getTitle());
                jSONObject.put("url", url);
            } catch (Exception e) {
            }
            jSONArray.put(jSONObject);
        }
        guardarLista("favoritos", jSONArray);
        actualizarEstrella();
        Toast.makeText(this, z ? "Quitado de favoritos" : "Guardado en favoritos ★", 0).show();
    }

    void alternarMedia() {
        ejecutarMedia(null);
    }

    void pausarMedia() {
        if (this.mediaSonando || this.mediaQueriaSonar) ejecutarMedia(Boolean.FALSE);
    }

    void reanudarMedia() {
        if (!this.mediaSonando) ejecutarMedia(Boolean.TRUE);
    }

    // destino: null = alternar, TRUE = reproducir, FALSE = pausar
    // (pausa de notificacion/auriculares: el servicio queda en pausa).
    void ejecutarMedia(final Boolean destino) {
        WebView webView = this.webMedia;
        if (webView == null) webView = this.web;
        if (webView == null) return;
        try {
            webView.onResume();
            webView.resumeTimers();
        } catch (Exception e) {
        }
        String script = "(function(){var m=window.__canaryPrincipal;"
            + "if(!m||!document.contains(m))m=document.querySelector('video.html5-main-video')||document.querySelector('video,audio');"
            + "if(!m)return 'nada';"
            + "var reproducir=" + (destino == null ? "m.paused" : destino.toString()) + ";"
            + "if(reproducir){window.__canaryQuiereSonar=true;window.__canaryPausaPermitida=false;window.__canaryPausaConServicio=false;"
            + "var p=m.play();if(p&&p.catch)p.catch(function(){});return 'play';}"
            + "window.__canaryQuiereSonar=false;window.__canaryPausaPermitida=true;window.__canaryPausaConServicio=true;"
            + "m.pause();return 'pause';})();";
        webView.evaluateJavascript(script, new ValueCallback<String>() {
            @Override public void onReceiveValue(String str) {
                if (str != null && str.contains("play")) {
                    MainActivity.this.vigilante.removeCallbacks(MainActivity.this.tareaParoPausado);
                    MainActivity.this.mediaQueriaSonar = true;
                    MainActivity.this.mediaSonando = true;
                    MainActivity.this.asegurarServicioMusica(true);
                    MainActivity.this.arrancarVigilante();
                } else if (str != null && str.contains("pause")) {
                    MainActivity.this.mediaQueriaSonar = false;
                    MainActivity.this.mediaSonando = false;
                    ServicioMusica.actualizar(MainActivity.this, MainActivity.this.tituloMedia, false);
                }
            }
        });
    }

    void asegurarServicioMusica(boolean forzar) {
        long ahora = System.currentTimeMillis();
        if (!forzar && ahora - this.ultimoArranqueServicio < 30000L) return;
        this.ultimoArranqueServicio = ahora;
        ServicioMusica.arrancar(this, this.tituloMedia, true);
    }

    void inyectarScriptMedia(WebView webView) {
        if (webView == null) return;
        try {
            String estado = ";window.__canarySegundoPlano=" + (!this.enPrimerPlano) + ";";
            if (webView == this.webMedia && this.mediaQueriaSonar) {
                estado += "window.__canaryQuiereSonar=true;window.__canaryPausaPermitida=false;";
            }
            webView.evaluateJavascript(SCRIPT_MEDIA + estado, null);
        } catch (Exception e) {
        }
    }

    void aplicarOrientacion(Configuration configuration) {
        boolean z = configuration != null && configuration.orientation == 2;
        this.esHorizontal = z;
        HorizontalScrollView horizontalScrollView = this.scrollPestanas;
        if (horizontalScrollView != null) {
            horizontalScrollView.setVisibility(0);
        }
        LinearLayout linearLayout = this.barraInferior;
        if (linearLayout != null) {
            linearLayout.setVisibility(0);
            this.barraInferior.setPadding(dp(4), z ? dp(0) : dp(2), dp(4), z ? dp(0) : dp(2));
        }
        LinearLayout linearLayout2 = this.filaPestanas;
        if (linearLayout2 != null) {
            linearLayout2.setPadding(dp(6), z ? dp(3) : dp(5), dp(6), z ? dp(3) : dp(5));
        }
        LinearLayout linearLayout3 = this.barraSuperior;
        if (linearLayout3 != null) {
            if (z) {
                linearLayout3.setPadding(dp(8), dp(3), dp(4), dp(3));
            } else {
                linearLayout3.setPadding(dp(8), dp(6), dp(8), dp(6));
            }
        }
        EditText editText = this.direccion;
        if (editText != null) {
            editText.setTextSize(z ? 14.0f : 15.0f);
            if (z) {
                this.direccion.setPadding(dp(14), dp(6), dp(14), dp(6));
            } else {
                this.direccion.setPadding(dp(16), dp(9), dp(16), dp(9));
            }
        }
        TextView textView = this.reloj;
        if (textView != null) {
            textView.setTextSize(z ? 11.0f : 12.0f);
        }
        refrescarPestanas();
        FrameLayout frameLayout = this.raiz;
        if (frameLayout != null) {
            frameLayout.requestLayout();
        }
    }

    void arrancarTick() {
        if (this.tickActivo) {
            return;
        }
        this.tickActivo = true;
        actualizarReloj();
        this.relojHandler.postDelayed(this.tick, 1000L);
    }

    void arrancarVigilante() {
        if (this.vigilanteActivo) {
            return;
        }
        this.vigilanteActivo = true;
        this.vigilante.postDelayed(new Runnable() { // from class: com.canaryos.navegador.MainActivity.38
            @Override // java.lang.Runnable
            public void run() {
                if (!MainActivity.this.mediaQueriaSonar) {
                    MainActivity.this.vigilanteActivo = false;
                    return;
                }
                if (!MainActivity.this.enPrimerPlano) {
                    WebView webView = MainActivity.this.webMedia != null ? MainActivity.this.webMedia : MainActivity.this.web;
                    if (webView != null) {
                        try {
                            webView.onResume();
                            webView.resumeTimers();
                            webView.evaluateJavascript("window.__canarySegundoPlano=true;window.__canaryQuiereSonar=true;window.__canaryPausaPermitida=false;if(window.__canaryPlay)__canaryPlay();", null);
                        } catch (Exception e) {
                        }
                    }
                    // El servicio ya va en primer plano; solo se asegura
                    // de vez en cuando por si el sistema lo hubiera matado.
                    MainActivity.this.asegurarServicioMusica(false);
                }
                MainActivity.this.vigilante.postDelayed(this, 2000L);
            }
        }, 2000L);
    }

    boolean bloqueadorActivo() {
        return this.prefs.getBoolean("bloqueador", true);
    }

    TextView botonBarra(String str, View.OnClickListener onClickListener) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextColor(TEXTO);
        textView.setTextSize(22.0f);
        textView.setGravity(17);
        textView.setPadding(dp(10), dp(4), dp(10), dp(4));
        textView.setOnClickListener(onClickListener);
        return textView;
    }

    TextView botonInferior(String str, View.OnClickListener onClickListener) {
        TextView botonBarra = botonBarra(str, onClickListener);
        botonBarra.setTextSize(26.0f);
        botonBarra.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        return botonBarra;
    }

    void actualizarVisibilidadPestanas() {
        for (int i = 0; i < this.pestanas.size(); i++) {
            WebView webView = this.pestanas.get(i);
            boolean activa = i == this.pestanaActiva;
            boolean suena = webView == this.webMedia
                    && (this.mediaQueriaSonar || this.mediaSonando);
            // Error 16: GONE pausa el video en muchos WebView. La pestana
            // que suena queda VISIBLE bajo la activa, sin tocar ni enfocar.
            webView.setVisibility(activa || suena ? View.VISIBLE : View.GONE);
            webView.setClickable(activa);
            webView.setFocusable(activa);
        }
        if (this.web != null) this.web.bringToFront();
    }

    void cambiarPestana(int i) {
        if (i < 0 || i >= this.pestanas.size()) {
            return;
        }
        cerrarPanel();
        this.pestanaActiva = i;
        this.web = this.pestanas.get(i);
        actualizarVisibilidadPestanas();
        this.progreso.setVisibility(8);
        reajustarWeb(this.web);
        this.direccion.clearFocus();
        actualizarDireccion(this.web.getUrl());
        actualizarEstrella();
        TextView textView = this.atras;
        boolean canGoBack = this.web.canGoBack();
        int i4 = TEXTO;
        textView.setTextColor(canGoBack ? TEXTO : -10525848);
        TextView textView2 = this.adelante;
        if (!this.web.canGoForward()) {
            i4 = -10525848;
        }
        textView2.setTextColor(i4);
        refrescarPestanas();
        guardarPestanas();
    }

    void cerrarPanel() {
        LinearLayout linearLayout = this.panel;
        if (linearLayout != null) {
            this.raiz.removeView(linearLayout);
            this.panel = null;
        }
        this.textoTiempoUso = null;
    }

    void cerrarPestana(int i) {
        if (i < 0 || i >= this.pestanas.size()) {
            return;
        }
        WebView remove = this.pestanas.remove(i);
        if (remove == this.webMedia) {
            this.webMedia = null;
            this.mediaSonando = false;
            this.mediaQueriaSonar = false;
            ServicioMusica.parar(this);
        }
        this.contenedorWeb.removeView(remove);
        remove.stopLoading();
        remove.destroy();
        if (this.pestanas.isEmpty()) {
            this.web = null;
            nuevaPestana(this.incognito ? INCOGNITO : INICIO, true);
            return;
        }
        int i2 = this.pestanaActiva;
        if (i < i2) {
            i2 += TEXTO;
        }
        if (i2 >= this.pestanas.size()) {
            i2 = this.pestanas.size() + TEXTO;
        }
        cambiarPestana(Math.max(0, i2));
    }

    int compararVersiones(String str, String str2) {
        int i;
        int i2;
        String[] split = str.replaceAll("[^0-9.]", "").split("\\.");
        String[] split2 = str2.replaceAll("[^0-9.]", "").split("\\.");
        int i3 = 0;
        while (i3 < Math.max(split.length, split2.length)) {
            try {
                i = (i3 >= split.length || split[i3].isEmpty()) ? 0 : Integer.parseInt(split[i3]);
            } catch (Exception e) {
                i = 0;
            }
            try {
                i2 = (i3 >= split2.length || split2[i3].isEmpty()) ? 0 : Integer.parseInt(split2[i3]);
            } catch (Exception e2) {
                i2 = 0;
            }
            if (i != i2) {
                return i - i2;
            }
            i3++;
        }
        return 0;
    }

    void comprobarActualizacion(final boolean z) {
        this.ultimoChequeoUpdate = System.currentTimeMillis();
        new Thread(new Runnable() { // from class: com.canaryos.navegador.MainActivity.39
            @Override // java.lang.Runnable
            public void run() {
                String str = null;
                String str2 = null;
                String str3 = null;
                try {
                    HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(MainActivity.URL_RELEASE).openConnection();
                    httpURLConnection.setRequestProperty("User-Agent", "CanaryNavegador/" + VERSION);
                    httpURLConnection.setRequestProperty("Accept", "application/vnd.github+json");
                    httpURLConnection.setConnectTimeout(10000);
                    httpURLConnection.setReadTimeout(10000);
                    BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream(), "UTF-8"));
                    StringBuilder sb = new StringBuilder();
                    while (true) {
                        String readLine = bufferedReader.readLine();
                        if (readLine == null) {
                            break;
                        } else {
                            sb.append(readLine);
                        }
                    }
                    bufferedReader.close();
                    JSONObject jSONObject = new JSONObject(sb.toString());
                    String replaceFirst = jSONObject.optString("tag_name", "").replaceFirst("^v", "");
                    JSONArray optJSONArray = jSONObject.optJSONArray("assets");
                    if (optJSONArray != null) {
                        for (int i = 0; i < optJSONArray.length(); i++) {
                            JSONObject optJSONObject = optJSONArray.optJSONObject(i);
                            if (optJSONObject != null) {
                                str2 = optJSONObject.optString("name", "");
                                String optString = optJSONObject.optString("browser_download_url", "");
                                if (str2.toLowerCase().endsWith(".apk") && optString.startsWith("https://github.com/Canary-OS/canary-navegador-android/releases/download/")) {
                                    str3 = optString;
                                    break;
                                }
                            }
                        }
                    }
                    str = str3;
                    str3 = replaceFirst;
                    if (str == null) {
                        str2 = null;
                    }
                } catch (Exception e) {
                    str = null;
                    str2 = null;
                    str3 = null;
                }
                final String fVersion = str3;
                final String fUrl = str;
                final String fNombre = str2;
                MainActivity.this.runOnUiThread(new Runnable() { // from class: com.canaryos.navegador.MainActivity.39.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (MainActivity.this.isFinishing() || MainActivity.this.isDestroyed()) {
                            return;
                        }
                        String str4 = fVersion;
                        if (str4 == null || str4.isEmpty() || fUrl == null) {
                            if (z) {
                                return;
                            }
                            Toast.makeText(MainActivity.this, "No se pudo comprobar si hay actualización", 1).show();
                            return;
                        }
                        if (MainActivity.this.compararVersiones(fVersion, MainActivity.VERSION) <= 0) {
                            MainActivity.this.versionPendiente = null;
                            MainActivity.this.urlPendiente = null;
                            MainActivity.this.nombrePendiente = null;
                            if (MainActivity.this.botonActualizar != null) {
                                MainActivity.this.botonActualizar.setText("⬆");
                                MainActivity.this.botonActualizar.setTextColor(MainActivity.TEXTO);
                            }
                            if (z) {
                                return;
                            }
                            Toast.makeText(MainActivity.this, "Canary Navegador está actualizado (" + VERSION + ")", 1).show();
                            return;
                        }
                        MainActivity.this.versionPendiente = fVersion;
                        MainActivity.this.urlPendiente = fUrl;
                        MainActivity.this.nombrePendiente = fNombre;
                        if (MainActivity.this.botonActualizar != null) {
                            MainActivity.this.botonActualizar.setText("⬆●");
                            MainActivity.this.botonActualizar.setTextColor(MainActivity.AMARILLO);
                        }
                        MainActivity.this.mostrarAvisoActualizacion(fVersion, fUrl, fNombre);
                    }
                });
            }
        }).start();
    }

    void configurarWeb(final WebView webView) {
        WebSettings settings = webView.getSettings();
        if (this.agenteMovil == null) {
            this.agenteMovil = settings.getUserAgentString();
        }
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadWithOverviewMode(false);
        settings.setUseWideViewPort(true);
        settings.setLayoutAlgorithm(WebSettings.LayoutAlgorithm.NORMAL);
        settings.setTextZoom(100);
        settings.setSupportZoom(true);
        webView.setInitialScale(0);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        // Error 14 (1.1.1): nada suena solo; tras el primer toque en la pagina se permite.
        settings.setMediaPlaybackRequiresUserGesture(true);
        settings.setSupportMultipleWindows(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setOffscreenPreRaster(true);
        if (Build.VERSION.SDK_INT >= 26) {
            // Error 1 (1.1.1): Safe Browsing activado (avisa de phishing/malware).
            settings.setSafeBrowsingEnabled(true);
        }
        if (!this.incognito) {
            settings.setCacheMode(TEXTO);
        }
        try {
            // Prioridad alta y sin bajarla al no verse: si no, el sistema
            // puede congelar el renderizador que reproduce la musica.
            webView.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false);
        } catch (Exception e) {
        }
        webView.setLayerType(2, null);
        if (Build.VERSION.SDK_INT >= 33) {
            settings.setAlgorithmicDarkeningAllowed(true);
        }
        if (this.incognito) {
            settings.setCacheMode(2);
            settings.setSaveFormData(false);
        }
        // Error 10 (1.1.1): sin acceso a archivos locales (android_asset sigue ok).
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        if (this.incognito) {
            settings.setSaveFormData(false);
        }
        webView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                    try {
                        webView.getSettings().setMediaPlaybackRequiresUserGesture(false);
                    } catch (Exception e) {
                    }
                }
                return false;
            }
        });
        webView.addJavascriptInterface(new PuenteMedia(webView), "CanaryMedia");
        CookieManager.getInstance().setAcceptCookie(true);
        // Error 7 (1.1.1): cookies de terceros desactivadas (tambien en incognito).
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, false);
        webView.setWebViewClient(new WebViewClient() { // from class: com.canaryos.navegador.MainActivity.13
            @Override // android.webkit.WebViewClient
            public void onPageFinished(WebView webView2, String str) {
                if (webView2 == MainActivity.this.web) {
                    MainActivity.this.actualizarDireccion(str);
                    MainActivity.this.actualizarEstrella();
                    TextView textView = MainActivity.this.atras;
                    boolean canGoBack = webView.canGoBack();
                    int i = MainActivity.TEXTO;
                    textView.setTextColor(canGoBack ? MainActivity.TEXTO : -10525848);
                    TextView textView2 = MainActivity.this.adelante;
                    if (!webView.canGoForward()) {
                        i = -10525848;
                    }
                    textView2.setTextColor(i);
                }
                MainActivity.this.refrescarPestanas();
                MainActivity.this.guardarPestanas();
                if (MainActivity.this.bloqueadorActivo()) {
                    webView2.evaluateJavascript(MainActivity.SCRIPT_PAGINA, null);
                }
                try {
                    MainActivity.this.inyectarScriptMedia(webView2);
                } catch (Exception e2) {
                }
                if (str != null && str.contains("youtube.com")) {
                    MainActivity.this.reajustarWeb(webView2);
                }
                if (MainActivity.this.incognito || str == null || !str.startsWith("http")) {
                    return;
                }
                MainActivity.this.guardarHistorial(webView2.getTitle(), str);
            }

            @Override // android.webkit.WebViewClient
            public void onPageStarted(final WebView webView2, String str, Bitmap bitmap) {
                if (MainActivity.this.ajustarAgente(webView2, str)) {
                    webView2.post(new Runnable() { // from class: com.canaryos.navegador.MainActivity.13.1
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                webView2.reload();
                            } catch (Exception e2) {
                            }
                        }
                    });
                }
                if (webView2 == MainActivity.this.web) {
                    MainActivity.this.actualizarDireccion(str);
                }
                MainActivity.this.refrescarPestanas();
                try {
                    if (Build.VERSION.SDK_INT >= 33) {
                        boolean z = true;
                        boolean z2 = str != null && str.contains("youtube");
                        WebSettings settings2 = webView2.getSettings();
                        if (z2) {
                            z = false;
                        }
                        settings2.setAlgorithmicDarkeningAllowed(z);
                    }
                    MainActivity.this.inyectarScriptMedia(webView2);
                    if (str == null || !str.contains("youtube.com")) {
                        return;
                    }
                    webView2.evaluateJavascript(MainActivity.SCRIPT_AJUSTE, null);
                } catch (Exception e2) {
                }
            }

            @Override // android.webkit.WebViewClient
            public WebResourceResponse shouldInterceptRequest(WebView webView2, WebResourceRequest webResourceRequest) {
                if (MainActivity.this.bloqueadorActivo() && !MainActivity.this.esPaginaYouTube(webView2) && MainActivity.this.esAnuncio(webResourceRequest.getUrl())) {
                    return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
                }
                return null;
            }

            @Override // android.webkit.WebViewClient
            public void onSafeBrowsingHit(WebView webView2, WebResourceRequest webResourceRequest, int i, final SafeBrowsingResponse safeBrowsingResponse) {
                // Error 1 (1.1.1): aviso claro y vuelta atras por defecto.
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("⚠ Pagina peligrosa")
                        .setMessage("Safe Browsing ha marcado esta pagina como peligrosa (phishing o malware). Lo seguro es volver atras.")
                        .setPositiveButton("Volver atras", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i2) {
                                safeBrowsingResponse.backToSafety(true);
                            }
                        })
                        .setNegativeButton("Seguir de todos modos", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i2) {
                                safeBrowsingResponse.proceed(false);
                            }
                        })
                        .setOnCancelListener(new DialogInterface.OnCancelListener() {
                            @Override
                            public void onCancel(DialogInterface dialogInterface) {
                                safeBrowsingResponse.backToSafety(true);
                            }
                        }).show();
            }

            @Override // android.webkit.WebViewClient
            public boolean shouldOverrideUrlLoading(WebView webView2, WebResourceRequest webResourceRequest) {
                String uri = webResourceRequest.getUrl().toString();
                String esquema = webResourceRequest.getUrl().getScheme();
                if (esquema == null) {
                    esquema = "";
                }
                esquema = esquema.toLowerCase(Locale.US);
                // Error 10 (1.1.1): file/content/javascript/data bloqueados salvo assets propios.
                if (esquema.equals("file") || esquema.equals("content") || esquema.equals("javascript") || esquema.equals("data")) {
                    if (uri.startsWith("file:///android_asset/")) {
                        return false;
                    }
                    Toast.makeText(MainActivity.this, "Ese enlace local esta bloqueado por seguridad", 0).show();
                    return true;
                }
                if (esquema.equals("about")) {
                    return false;
                }
                if (!esquema.equals("http") && !esquema.equals("https")) {
                    // Error 9 (1.1.1): confirmar antes de abrir otra app.
                    MainActivity.this.confirmarEnlaceExterno(uri, esquema);
                    return true;
                }
                // Error 3 (1.1.1): HTTP de internet se sube a HTTPS.
                if (esquema.equals("http") && !MainActivity.this.esLocal(uri)) {
                    webView2.loadUrl("https://" + uri.substring(7));
                    return true;
                }
                if (!MainActivity.this.ajustarAgente(webView2, uri)) {
                    return false;
                }
                webView2.loadUrl(uri);
                return true;
            }
        });
        webView.setWebChromeClient(new WebChromeClient() { // from class: com.canaryos.navegador.MainActivity.14
            @Override // android.webkit.WebChromeClient
            public boolean onCreateWindow(WebView webView2, boolean z, boolean z2, Message message) {
                WebView nuevaPestana = MainActivity.this.nuevaPestana(null, true);
                if (nuevaPestana == null) {
                    return false;
                }
                ((WebView.WebViewTransport) message.obj).setWebView(nuevaPestana);
                message.sendToTarget();
                return true;
            }

            @Override // android.webkit.WebChromeClient
            public void onHideCustomView() {
                MainActivity.this.salirPantallaCompleta();
            }

            @Override // android.webkit.WebChromeClient
            public void onProgressChanged(WebView webView2, int i) {
                if (webView2 != MainActivity.this.web) {
                    return;
                }
                MainActivity.this.progreso.setProgress(i);
                MainActivity.this.progreso.setVisibility(i >= 100 ? 8 : 0);
            }

            @Override // android.webkit.WebChromeClient
            public void onReceivedTitle(WebView webView2, String str) {
                MainActivity.this.refrescarPestanas();
            }

            @Override // android.webkit.WebChromeClient
            public void onShowCustomView(View view, WebChromeClient.CustomViewCallback customViewCallback) {
                if (MainActivity.this.vistaCompleta != null) {
                    customViewCallback.onCustomViewHidden();
                    return;
                }
                MainActivity.this.vistaCompleta = view;
                MainActivity.this.callbackCompleta = customViewCallback;
                view.setBackgroundColor(-16777216);
                FrameLayout frameLayout = (FrameLayout) MainActivity.this.getWindow().getDecorView();
                frameLayout.addView(view, new FrameLayout.LayoutParams(MainActivity.TEXTO, MainActivity.TEXTO));
                MainActivity.this.getWindow().addFlags(128);
                MainActivity.this.setRequestedOrientation(6);
                frameLayout.setSystemUiVisibility(5894);
            }

            @Override // android.webkit.WebChromeClient
            public boolean onShowFileChooser(WebView webView2, ValueCallback<Uri[]> valueCallback, WebChromeClient.FileChooserParams fileChooserParams) {
                MainActivity.this.subidaArchivos = valueCallback;
                Intent intent = new Intent("android.intent.action.GET_CONTENT");
                intent.setType("*/*");
                intent.addCategory("android.intent.category.OPENABLE");
                try {
                    MainActivity.this.startActivityForResult(Intent.createChooser(intent, "Elige un archivo"), 41);
                    return true;
                } catch (Exception e2) {
                    MainActivity.this.subidaArchivos = null;
                    return false;
                }
            }
        });
        webView.setDownloadListener(new DownloadListener() { // from class: com.canaryos.navegador.MainActivity.15
            @Override // android.webkit.DownloadListener
            public void onDownloadStart(String str, String str2, String str3, String str4, long j) {
                MainActivity.this.confirmarDescarga(str, str2, str3, str4, j);
            }
        });
    }

    boolean esLocal(String str) {
        try {
            String host = Uri.parse(str).getHost();
            if (host == null) {
                return false;
            }
            host = host.toLowerCase(Locale.US);
            return host.equals("localhost") || host.equals("127.0.0.1") || host.equals("::1")
                    || host.startsWith("192.168.") || host.startsWith("10.")
                    || host.matches("172\\.(1[6-9]|2[0-9]|3[01])\\..*");
        } catch (Exception e) {
            return false;
        }
    }

    // Error 9 (1.1.1)
    void confirmarEnlaceExterno(final String uri, String esquema) {
        String destino = uri.length() > 120 ? uri.substring(0, 120) + "…" : uri;
        new AlertDialog.Builder(this)
                .setTitle("Abrir otra app")
                .setMessage("Este enlace (" + esquema + ":) quiere abrir otra aplicacion:\n\n" + destino)
                .setPositiveButton("Abrir", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        try {
                            Intent intent;
                            if (uri.startsWith("intent:")) {
                                intent = Intent.parseUri(uri, Intent.URI_INTENT_SCHEME);
                            } else {
                                intent = new Intent("android.intent.action.VIEW", Uri.parse(uri));
                            }
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                        } catch (Exception e) {
                            Toast.makeText(MainActivity.this, "No hay app para abrir ese enlace", 0).show();
                        }
                    }
                })
                .setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    // Error 8 (1.1.1)
    void confirmarDescarga(final String url, final String agente, final String disposicion, final String tipo, long tamano) {
        String nombre = URLUtil.guessFileName(url, disposicion, tipo);
        String host = "";
        try {
            host = Uri.parse(url).getHost();
            if (host == null) {
                host = "";
            }
        } catch (Exception e) {
        }
        StringBuilder mensaje = new StringBuilder();
        mensaje.append(nombre);
        if (!host.isEmpty()) {
            mensaje.append("\nDesde: ").append(host);
        }
        if (tamano > 0) {
            mensaje.append("\nTamano: ").append(String.format(Locale.US, "%.1f MB", tamano / 1048576.0));
        }
        String minusculas = nombre.toLowerCase(Locale.US);
        if (minusculas.endsWith(".apk") || minusculas.endsWith(".exe") || minusculas.endsWith(".msi")
                || minusculas.endsWith(".bat") || minusculas.endsWith(".sh")) {
            mensaje.append("\n\n⚠ Es un programa instalable. Descargalo solo si confias en la pagina.");
        }
        if (url.startsWith("http://") && !esLocal(url)) {
            mensaje.append("\n\n⚠ Descarga sin cifrar (HTTP).");
        }
        new AlertDialog.Builder(this)
                .setTitle("⬇ Descargar archivo")
                .setMessage(mensaje.toString())
                .setPositiveButton("Descargar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        descargar(url, agente, disposicion, tipo);
                    }
                })
                .setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    void contarSegundoUso() {
        if (!this.incognito && this.enPrimerPlano && this.ventanaEnfocada) {
            this.tiempoUsoSegundos++;
            SharedPreferences sharedPreferences = this.prefs;
            if (sharedPreferences != null) {
                sharedPreferences.edit().putLong("tiempo_uso_segundos", this.tiempoUsoSegundos).apply();
            }
            TextView textView = this.textoTiempoUso;
            if (textView != null) {
                textView.setText(tituloTiempoUso());
            }
        }
    }

    void descargar(String str, String str2, String str3, String str4) {
        try {
            String guessFileName = URLUtil.guessFileName(str, str3, str4);
            DownloadManager.Request request = new DownloadManager.Request(Uri.parse(str));
            request.setMimeType(str4);
            String cookie = CookieManager.getInstance().getCookie(str);
            if (cookie != null) {
                request.addRequestHeader("Cookie", cookie);
            }
            if (str2 != null) {
                request.addRequestHeader("User-Agent", str2);
            }
            request.setTitle(guessFileName);
            request.setDescription("Canary Navegador");
            request.setNotificationVisibility(1);
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, guessFileName);
            ((DownloadManager) getSystemService("download")).enqueue(request);
            Toast.makeText(this, "Descargando " + guessFileName, 1).show();
        } catch (Exception e) {
            Toast.makeText(this, "No se pudo descargar", 0).show();
        }
    }

    void descargarActualizacion(String str, String str2) {
        try {
            DownloadManager.Request request = new DownloadManager.Request(Uri.parse(str));
            request.setTitle(str2);
            request.setDescription("Actualización de Canary Navegador");
            request.setMimeType("application/vnd.android.package-archive");
            request.setNotificationVisibility(1);
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, str2);
            this.idDescargaUpdate = ((DownloadManager) getSystemService("download")).enqueue(request);
            this.prefs.edit().putLong("update_id", this.idDescargaUpdate).apply();
            Toast.makeText(this, "Descargando actualización…", 1).show();
        } catch (Exception e) {
            Toast.makeText(this, "No se pudo descargar la actualización", 1).show();
        }
    }

    int dp(int i) {
        return (int) ((i * getResources().getDisplayMetrics().density) + 0.5f);
    }

    boolean esAnuncio(Uri uri) {
        if (uri == null || uri.getHost() == null) {
            return false;
        }
        String lowerCase = uri.getHost().toLowerCase();
        for (String str : DOMINIOS_ANUNCIOS) {
            if (lowerCase.equals(str) || lowerCase.endsWith("." + str)) {
                return true;
            }
        }
        String path = uri.getPath() == null ? "" : uri.getPath();
        if ((lowerCase.equals("youtube.com") || lowerCase.endsWith(".youtube.com")) && (path.startsWith("/pagead") || path.startsWith("/api/stats/ads") || path.startsWith("/get_midroll_info"))) {
            return true;
        }
        return (lowerCase.equals("youtube-nocookie.com") || lowerCase.endsWith(".youtube-nocookie.com")) && (path.startsWith("/pagead") || path.startsWith("/api/stats/ads"));
    }

    boolean esFavorito(String str) {
        JSONArray leerLista = leerLista("favoritos");
        for (int i = 0; i < leerLista.length(); i++) {
            if (str != null) {
                if (str.equals(leerLista.optJSONObject(i) == null ? "" : leerLista.optJSONObject(i).optString("url"))) {
                    return true;
                }
            }
        }
        return false;
    }

    boolean esPaginaYouTube(WebView webView) {
        String url;
        String host;
        if (webView == null) {
            url = null;
        } else {
            try {
                url = webView.getUrl();
            } catch (Exception e) {
                return false;
            }
        }
        if (url == null || (host = Uri.parse(url).getHost()) == null) {
            return false;
        }
        String lowerCase = host.toLowerCase(Locale.US);
        if (!lowerCase.equals("youtube.com") && !lowerCase.endsWith(".youtube.com") && !lowerCase.equals("youtube-nocookie.com")) {
            if (!lowerCase.endsWith(".youtube-nocookie.com")) {
                return false;
            }
        }
        return true;
    }

    boolean esWhatsAppWeb(String str) {
        if (str == null) {
            return false;
        }
        try {
            String host = Uri.parse(str).getHost();
            if (host != null) {
                return host.equalsIgnoreCase("web.whatsapp.com");
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    TextView filaEn(LinearLayout linearLayout, String str, String str2, View.OnClickListener onClickListener) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setPadding(dp(10), dp(12), dp(10), dp(12));
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextColor(TEXTO);
        textView.setTextSize(16.0f);
        textView.setSingleLine(true);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        linearLayout2.addView(textView);
        if (str2 != null && !str2.isEmpty()) {
            TextView textView2 = new TextView(this);
            textView2.setText(str2);
            textView2.setTextColor(SUAVE);
            textView2.setTextSize(13.0f);
            textView2.setSingleLine(true);
            textView2.setEllipsize(TextUtils.TruncateAt.END);
            linearLayout2.addView(textView2);
        }
        if (onClickListener != null) {
            linearLayout2.setOnClickListener(onClickListener);
        }
        linearLayout.addView(linearLayout2);
        View view = new View(this);
        view.setBackgroundColor(-12828605);
        linearLayout.addView(view, new LinearLayout.LayoutParams(TEXTO, dp(1)));
        return textView;
    }

    String formatearTiempoUso(long j) {
        long j2 = j / 86400;
        long j3 = (j % 86400) / 3600;
        long j4 = (j % 3600) / 60;
        return j2 > 0 ? j2 + " d " + j3 + " h " + j4 + " min" : j3 > 0 ? j3 + " h " + j4 + " min" : j4 > 0 ? j4 + " min" : j + " s";
    }

    /* JADX WARN: Code restructure failed: missing block: B:29:0x001a, code lost:
    
        if (r8.isEmpty() != false) goto L7;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    void guardarHistorial(String str, String str2) {
        JSONArray leerLista = leerLista("historial");
        JSONArray jSONArray = new JSONArray();
        JSONObject jSONObject = new JSONObject();
        if (str == null || str.isEmpty()) {
            str = str2;
        }
        try {
            jSONObject.put("titulo", str);
            jSONObject.put("url", str2);
            jSONObject.put("fecha", System.currentTimeMillis());
        } catch (Exception e) {
        }
        jSONArray.put(jSONObject);
        for (int i = 0; i < leerLista.length() && jSONArray.length() < 300; i++) {
            JSONObject optJSONObject = leerLista.optJSONObject(i);
            if (optJSONObject != null && !str2.equals(optJSONObject.optString("url"))) {
                jSONArray.put(optJSONObject);
            }
        }
        guardarLista("historial", jSONArray);
    }

    // Error 11 (1.1.1): historial y favoritos cifrados (AES-GCM, clave en el
    // AndroidKeyStore del movil; nunca sale del dispositivo).
    boolean esListaSensible(String str) {
        return str.equals("historial") || str.equals("favoritos");
    }

    SecretKey claveDatos() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
        keyStore.load(null);
        if (keyStore.containsAlias("canary_datos")) {
            return ((KeyStore.SecretKeyEntry) keyStore.getEntry("canary_datos", null)).getSecretKey();
        }
        KeyGenerator keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        keyGenerator.init(new KeyGenParameterSpec.Builder("canary_datos",
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build());
        return keyGenerator.generateKey();
    }

    String cifrar(String texto) {
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, claveDatos());
            byte[] iv = cipher.getIV();
            byte[] datos = cipher.doFinal(texto.getBytes(StandardCharsets.UTF_8));
            return Base64.encodeToString(iv, Base64.NO_WRAP) + ":" + Base64.encodeToString(datos, Base64.NO_WRAP);
        } catch (Exception e) {
            return null;
        }
    }

    String descifrar(String guardado) {
        try {
            String[] partes = guardado.split(":", 2);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, claveDatos(),
                    new GCMParameterSpec(128, Base64.decode(partes[0], Base64.NO_WRAP)));
            return new String(cipher.doFinal(Base64.decode(partes[1], Base64.NO_WRAP)), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        }
    }

    void guardarLista(String str, JSONArray jSONArray) {
        if (esListaSensible(str)) {
            String cifrado = cifrar(jSONArray.toString());
            if (cifrado != null) {
                this.prefs.edit().putString(str + "_cifrado", cifrado).remove(str).apply();
                return;
            }
        }
        this.prefs.edit().putString(str, jSONArray.toString()).apply();
    }

    void guardarPestanas() {
        SharedPreferences sharedPreferences = this.prefs;
        if (sharedPreferences != null) {
            sharedPreferences.edit().remove("pestanas").remove("pestana_activa").apply();
        }
    }

    void instalarActualizacion(long j) {
        if (Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
            Toast.makeText(this, "Permite instalar apps de Canary Navegador y pulsa el APK en Descargas", 1).show();
            try {
                startActivity(new Intent("android.settings.MANAGE_UNKNOWN_APP_SOURCES", Uri.parse("package:" + getPackageName())));
                return;
            } catch (Exception e) {
                return;
            }
        }
        try {
            Uri uriForDownloadedFile = ((DownloadManager) getSystemService("download")).getUriForDownloadedFile(j);
            if (uriForDownloadedFile == null) {
                throw new Exception("sin uri");
            }
            Intent intent = new Intent("android.intent.action.VIEW");
            intent.setDataAndType(uriForDownloadedFile, "application/vnd.android.package-archive");
            intent.addFlags(268435457);
            startActivity(intent);
        } catch (Exception e2) {
            Toast.makeText(this, "Actualización descargada: ábrela desde la carpeta Descargas", 1).show();
        }
    }

    void irA(String str) {
        cerrarPanel();
        String normalizar = normalizar(str);
        ajustarAgente(this.web, normalizar);
        this.web.loadUrl(normalizar);
    }

    JSONArray leerLista(String str) {
        try {
            if (esListaSensible(str)) {
                String cifrado = this.prefs.getString(str + "_cifrado", null);
                if (cifrado != null) {
                    String claro = descifrar(cifrado);
                    return claro == null ? new JSONArray() : new JSONArray(claro);
                }
                // Migracion: lista antigua en claro -> se cifra y se borra la copia en claro.
                String antiguo = this.prefs.getString(str, null);
                if (antiguo != null) {
                    JSONArray lista = new JSONArray(antiguo);
                    guardarLista(str, lista);
                    return lista;
                }
                return new JSONArray();
            }
            return new JSONArray(this.prefs.getString(str, "[]"));
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    void mantenerMediaViva() {
        if (!this.mediaQueriaSonar && !this.mediaSonando) return;
        WebView webView = this.webMedia != null ? this.webMedia : this.web;
        if (webView != null) {
            try {
                webView.onResume();
                webView.resumeTimers();
            } catch (Exception e) {
            }
            inyectarScriptMedia(webView);
        }
        asegurarServicioMusica(true);
        arrancarVigilante();
        reanudarMediaRepetido();
    }

    void marcarSegundoPlano(boolean z) {
        Iterator<WebView> it = this.pestanas.iterator();
        while (it.hasNext()) {
            try {
                it.next().evaluateJavascript("window.__canarySegundoPlano=" + z + ";" + (z && this.mediaQueriaSonar ? "window.__canaryQuiereSonar=true;window.__canaryPausaPermitida=false;if(window.__canaryPlay)__canaryPlay();" : "window.__canaryPausaPermitida=false;"), null);
            } catch (Exception e) {
            }
        }
    }

    void mostrarAvisoActualizacion(String str, final String str2, final String str3) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        try {
            new AlertDialog.Builder(this).setTitle("⬆ Actualización disponible").setMessage("Canary Navegador " + str + " está listo. ¿Descargarlo e instalarlo?").setPositiveButton("Actualizar", new DialogInterface.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.40
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    MainActivity.this.descargarActualizacion(str2, str3);
                }
            }).setNegativeButton("Ahora no", (DialogInterface.OnClickListener) null).show();
        } catch (Exception e) {
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:12:0x00c5  */
    /* JADX WARN: Removed duplicated region for block: B:15:0x011b  */
    /* JADX WARN: Removed duplicated region for block: B:18:0x0190  */
    /* JADX WARN: Removed duplicated region for block: B:21:0x021b  */
    /* JADX WARN: Removed duplicated region for block: B:25:0x0198  */
    /* JADX WARN: Removed duplicated region for block: B:38:0x011e  */
    /* JADX WARN: Removed duplicated region for block: B:39:0x00c8  */
    void mostrarConfiguracion() {
        LinearLayout abrirPanel = abrirPanel("Configuración");
        filaEn(abrirPanel, "Canary Navegador " + VERSION + " para Android", "El navegador ligero de CanaryOS · Buscador: Google", null);
        if (this.incognito) {
            filaEn(abrirPanel, "⏱ Tiempo de uso", "En incógnito no se cuenta ni se guarda", null);
        } else {
            this.textoTiempoUso = filaEn(abrirPanel, tituloTiempoUso(), "Solo cuenta mientras usas la app en primer plano; en segundo plano no suma", null);
        }
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(dp(10), dp(12), dp(10), dp(12));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        TextView textView = new TextView(this);
        textView.setText("Bloqueador de anuncios");
        textView.setTextColor(TEXTO);
        textView.setTextSize(16.0f);
        linearLayout2.addView(textView);
        TextView textView2 = new TextView(this);
        textView2.setText("Lista propia de Canary, igual que en Windows y CanaryOS");
        textView2.setTextColor(SUAVE);
        textView2.setTextSize(13.0f);
        linearLayout2.addView(textView2);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        Switch interruptor = new Switch(this);
        interruptor.setChecked(bloqueadorActivo());
        interruptor.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                MainActivity.this.prefs.edit().putBoolean("bloqueador", z).apply();
                Toast.makeText(MainActivity.this, z ? "Bloqueador activado" : "Bloqueador desactivado", 0).show();
                MainActivity.this.web.reload();
            }
        });
        linearLayout.addView(interruptor);
        abrirPanel.addView(linearLayout);
        boolean sinLimiteBateria = false;
        try {
            PowerManager powerManager = (PowerManager) getSystemService("power");
            sinLimiteBateria = powerManager != null && powerManager.isIgnoringBatteryOptimizations(getPackageName());
        } catch (Exception e) {
        }
        filaEn(abrirPanel, "🎵  Música en segundo plano",
                sinLimiteBateria ? "Sin límite de batería: sigue sonando al salir de la app"
                        : "Toca aquí y permite «Sin restricciones» para que no se pare",
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        // Error 5 (1.1.1): sin el permiso de ignorar bateria; se abre
                        // la lista del sistema y el usuario elige Canary Navegador.
                        try {
                            startActivity(new Intent("android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"));
                        } catch (Exception e) {
                        }
                    }
                });
        filaEn(abrirPanel, "▢  Pestañas", "Se cierran al cerrar la app", null);
        // Error 15 (1.1.1): no prometer gestor de contrasenas propio.
        filaEn(abrirPanel, "🔑  Contraseñas", "Las guarda el sistema Android (autocompletado); Canary no tiene gestor propio", null);
        filaEn(abrirPanel, "⬆  Buscar actualización", "Versión " + VERSION + " · GitHub Canary-OS", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                MainActivity.this.comprobarActualizacion(false);
            }
        });
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(0);
        linearLayout3.setGravity(16);
        linearLayout3.setPadding(dp(10), dp(12), dp(10), dp(12));
        TextView textView3 = new TextView(this);
        textView3.setText("★  Favoritos" + (this.incognito ? "" : " (" + leerLista("favoritos").length() + ")"));
        textView3.setTextColor(TEXTO);
        textView3.setTextSize(16.0f);
        linearLayout3.addView(textView3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final TextView textView4 = new TextView(this);
        textView4.setTextColor(AMARILLO);
        textView4.setTextSize(15.0f);
        textView4.setPadding(dp(10), dp(6), dp(6), dp(6));
        linearLayout3.addView(textView4);
        abrirPanel.addView(linearLayout3);
        final LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(1);
        abrirPanel.addView(linearLayout4);
        if (!this.incognito) {
            JSONArray favoritos = leerLista("favoritos");
            if (favoritos.length() == 0) {
                filaEn(linearLayout4, "Todavía no hay favoritos", "Pulsa la estrella ☆ de arriba en una página para guardarla.", null);
            }
            for (int i = 0; i < favoritos.length(); i++) {
                JSONObject optJSONObject = favoritos.optJSONObject(i);
                if (optJSONObject != null) {
                    final String optString = optJSONObject.optString("url");
                    filaEn(linearLayout4, "★  " + optJSONObject.optString("titulo", optString), optString, new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            MainActivity.this.irA(optString);
                        }
                    });
                }
            }
        } else {
            filaEn(linearLayout4, "En incógnito no se guardan favoritos", "La lista de la ventana normal no se toca aquí.", null);
        }
        View separador = new View(this);
        separador.setBackgroundColor(-12828605);
        abrirPanel.addView(separador, new LinearLayout.LayoutParams(TEXTO, dp(1)));
        final boolean[] plegados = {this.prefs.getBoolean("favoritos_plegados", false)};
        Runnable aplicarPlegado = new Runnable() {
            @Override
            public void run() {
                linearLayout4.setVisibility(plegados[0] ? 8 : 0);
                textView4.setText(plegados[0] ? "▸ Desplegar" : "▾ Plegar");
            }
        };
        aplicarPlegado.run();
        View.OnClickListener alternarPlegado = new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                plegados[0] = !plegados[0];
                MainActivity.this.prefs.edit().putBoolean("favoritos_plegados", plegados[0]).apply();
                linearLayout4.setVisibility(plegados[0] ? 8 : 0);
                textView4.setText(plegados[0] ? "▸ Desplegar" : "▾ Plegar");
            }
        };
        textView4.setOnClickListener(alternarPlegado);
        linearLayout3.setOnClickListener(alternarPlegado);
        if (!this.incognito) {
            filaEn(abrirPanel, "🕶  Modo incógnito", "Abre una ventana nueva de incógnito", new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    MainActivity.this.cerrarPanel();
                    // Error 2 (1.1.1): el incognito vive en su propio proceso/perfil.
                    Intent intent = new Intent(MainActivity.this, ActividadIncognito.class);
                    intent.putExtra("incognito", true);
                    MainActivity.this.startActivity(intent);
                }
            });
        }
        filaEn(abrirPanel, "Borrar historial", null, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                MainActivity.this.guardarLista("historial", new JSONArray());
                Toast.makeText(MainActivity.this, "Historial borrado", 0).show();
            }
        });
        filaEn(abrirPanel, "Borrar caché y cookies", null, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                MainActivity.this.web.clearCache(true);
                CookieManager.getInstance().removeAllCookies(null);
                CookieManager.getInstance().flush();
                Toast.makeText(MainActivity.this, "Caché y cookies borradas", 0).show();
            }
        });
    }

    void mostrarDescargas() {
        LinearLayout abrirPanel = abrirPanel("Descargas");
        int mostradas = 0;
        Cursor cursor = null;
        try {
            cursor = ((DownloadManager) getSystemService("download")).query(new DownloadManager.Query());
            if (cursor != null && cursor.moveToLast()) {
                do {
                    String titulo = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                    int estado = cursor.getInt(cursor.getColumnIndexOrThrow("status"));
                    final long id = cursor.getLong(cursor.getColumnIndexOrThrow("_id"));
                    String textoEstado = estado == 8 ? "Completada" : estado == 2 ? "Descargando…" : estado == 4 ? "En pausa" : estado == 16 ? "Falló" : "En cola";
                    filaEn(abrirPanel, "⬇  " + titulo, textoEstado, new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            try {
                                Uri uri = ((DownloadManager) MainActivity.this.getSystemService("download")).getUriForDownloadedFile(id);
                                if (uri != null) {
                                    Intent intent = new Intent("android.intent.action.VIEW");
                                    intent.setData(uri);
                                    intent.addFlags(1);
                                    MainActivity.this.startActivity(intent);
                                }
                            } catch (Exception e) {
                                Toast.makeText(MainActivity.this, "No se pudo abrir el archivo", 0).show();
                            }
                        }
                    });
                    mostradas++;
                } while (mostradas < 50 && cursor.moveToPrevious());
            }
        } catch (Exception e) {
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        if (mostradas == 0) {
            filaEn(abrirPanel, "Todavía no hay descargas", "Los archivos se guardan en la carpeta Descargas del móvil.", null);
        }
    }

    void mostrarFavoritos() {
        LinearLayout abrirPanel = abrirPanel("Favoritos");
        JSONArray leerLista = leerLista("favoritos");
        if (leerLista.length() == 0) {
            filaEn(abrirPanel, "Todavía no hay favoritos", "Pulsa la estrella ☆ de arriba en una página para guardarla.", null);
            return;
        }
        for (int i = 0; i < leerLista.length(); i++) {
            JSONObject optJSONObject = leerLista.optJSONObject(i);
            if (optJSONObject != null) {
                final String optString = optJSONObject.optString("url");
                filaEn(abrirPanel, "★  " + optJSONObject.optString("titulo", optString), optString, new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.24
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        MainActivity.this.irA(optString);
                    }
                });
            }
        }
    }

    void mostrarHistorial() {
        LinearLayout abrirPanel = abrirPanel("Historial");
        if (this.incognito) {
            filaEn(abrirPanel, "En incógnito no se guarda historial", null, null);
            return;
        }
        JSONArray leerLista = leerLista("historial");
        if (leerLista.length() == 0) {
            filaEn(abrirPanel, "Todavía no hay historial", null, null);
            return;
        }
        for (int i = 0; i < leerLista.length(); i++) {
            JSONObject optJSONObject = leerLista.optJSONObject(i);
            if (optJSONObject != null) {
                final String optString = optJSONObject.optString("url");
                filaEn(abrirPanel, optJSONObject.optString("titulo", optString), optString, new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.25
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        MainActivity.this.irA(optString);
                    }
                });
            }
        }
    }

    void mostrarMenu() {
        LinearLayout abrirPanel = abrirPanel(this.incognito ? "Menú · Incógnito" : "Menú");
        filaEn(abrirPanel, "＋  Nueva pestaña", this.pestanas.size() + " abiertas ahora", new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.17
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.cerrarPanel();
                MainActivity mainActivity = MainActivity.this;
                mainActivity.nuevaPestana(mainActivity.incognito ? MainActivity.INCOGNITO : MainActivity.INICIO, true);
            }
        });
        filaEn(abrirPanel, "▢  Ver pestañas", null, new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.18
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.mostrarPestanas();
            }
        });
        filaEn(abrirPanel, "★  Favoritos", null, new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.19
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.mostrarFavoritos();
            }
        });
        filaEn(abrirPanel, "🕘  Historial", null, new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.20
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.mostrarHistorial();
            }
        });
        filaEn(abrirPanel, "⬇  Descargas", null, new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.21
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.mostrarDescargas();
            }
        });
        filaEn(abrirPanel, "⚙  Configuración", null, new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.22
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.mostrarConfiguracion();
            }
        });
        filaEn(abrirPanel, "↗  Compartir página", null, new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.23
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                String url = MainActivity.this.web.getUrl();
                if (url == null || !url.startsWith("http")) {
                    return;
                }
                Intent intent = new Intent("android.intent.action.SEND");
                intent.setType("text/plain");
                intent.putExtra("android.intent.extra.TEXT", url);
                MainActivity.this.startActivity(Intent.createChooser(intent, "Compartir con"));
            }
        });
    }

    void mostrarPestanas() {
        LinearLayout abrirPanel = abrirPanel("Pestañas (" + this.pestanas.size() + ")");
        int i = 0;
        while (i < this.pestanas.size()) {
            final int indice = i;
            WebView webView = this.pestanas.get(i);
            filaEn(abrirPanel, (i == this.pestanaActiva ? "● " : "○ ") + tituloPestana(webView), webView.getUrl() == null ? "" : webView.getUrl(), new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.45
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.cambiarPestana(indice);
                }
            });
            i++;
        }
        filaEn(abrirPanel, "＋  Nueva pestaña", null, new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.46
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.cerrarPanel();
                MainActivity mainActivity = MainActivity.this;
                mainActivity.nuevaPestana(mainActivity.incognito ? MainActivity.INCOGNITO : MainActivity.INICIO, true);
            }
        });
        if (this.pestanas.size() > 1) {
            filaEn(abrirPanel, "✕  Cerrar pestaña actual", tituloPestana(this.web), new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.47
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.cerrarPanel();
                    MainActivity mainActivity = MainActivity.this;
                    mainActivity.cerrarPestana(mainActivity.pestanaActiva);
                }
            });
        }
    }

    String normalizar(String str) {
        String trim = str == null ? "" : str.trim();
        if (trim.isEmpty()) {
            return this.incognito ? INCOGNITO : INICIO;
        }
        String lowerCase = trim.toLowerCase(Locale.US);
        // Error 10 (1.1.1): file:// solo para las paginas propias.
        if (lowerCase.startsWith("file://")) {
            if (trim.equals(INICIO) || trim.equals(INCOGNITO)) {
                return trim;
            }
            Toast.makeText(this, "Los archivos locales estan bloqueados por seguridad", 0).show();
            return this.incognito ? INCOGNITO : INICIO;
        }
        if (lowerCase.startsWith("about:")) {
            return trim;
        }
        // Error 3 (1.1.1): HTTP de internet se sube a HTTPS; la red local se respeta.
        if (lowerCase.startsWith("http://")) {
            return esLocal(trim) ? trim : "https://" + trim.substring(7);
        }
        if (lowerCase.startsWith("https://")) {
            return trim;
        }
        if (trim.startsWith("//")) {
            return "https:" + trim;
        }
        boolean z = !trim.matches(".*\\s.*");
        if (z && PATRON_LOCAL.matcher(trim).matches()) {
            return "http://" + trim;
        }
        if (z && PATRON_DOMINIO.matcher(trim).matches()) {
            return "https://" + trim;
        }
        try {
            return BUSCADOR + URLEncoder.encode(trim, "UTF-8").replace("+", "%20").replace("%20", "+");
        } catch (Exception e) {
            return BUSCADOR + trim;
        }
    }

    WebView nuevaPestana(String str, boolean z) {
        if (this.pestanas.size() >= 12) {
            Toast.makeText(this, "Máximo 12 pestañas abiertas", 0).show();
            return null;
        }
        WebView webView = new WebView(this);
        configurarWeb(webView);
        webView.setVisibility(8);
        this.contenedorWeb.addView(webView, new FrameLayout.LayoutParams(TEXTO, TEXTO));
        this.pestanas.add(webView);
        if (str != null) {
            ajustarAgente(webView, str);
            webView.loadUrl(str);
        }
        if (z || this.web == null) {
            cambiarPestana(this.pestanas.size() + TEXTO);
        } else {
            refrescarPestanas();
        }
        guardarPestanas();
        return webView;
    }

    void ocultarTeclado() {
        InputMethodManager inputMethodManager = (InputMethodManager) getSystemService("input_method");
        if (inputMethodManager != null) {
            inputMethodManager.hideSoftInputFromWindow(this.direccion.getWindowToken(), 0);
        }
        this.direccion.clearFocus();
    }

    @Override // android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i != 41 || this.subidaArchivos == null) {
            return;
        }
        this.subidaArchivos.onReceiveValue((i2 != TEXTO || intent == null || intent.getData() == null) ? null : new Uri[]{intent.getData()});
        this.subidaArchivos = null;
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (this.vistaCompleta != null) {
            salirPantallaCompleta();
            return;
        }
        if (this.panel != null) {
            cerrarPanel();
            return;
        }
        if (this.web.canGoBack()) {
            this.web.goBack();
        } else if (this.pestanas.size() > 1) {
            cerrarPestana(this.pestanaActiva);
        } else {
            super.onBackPressed();
        }
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        aplicarOrientacion(configuration);
        FrameLayout frameLayout = this.raiz;
        if (frameLayout != null) {
            frameLayout.requestLayout();
            this.raiz.post(new Runnable() { // from class: com.canaryos.navegador.MainActivity.48
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.reajustarTodo();
                }
            });
            this.raiz.postDelayed(new Runnable() { // from class: com.canaryos.navegador.MainActivity.49
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.reajustarTodo();
                }
            }, 150L);
        }
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        SharedPreferences sharedPreferences = getSharedPreferences("canary_navegador", 0);
        this.prefs = sharedPreferences;
        this.tiempoUsoSegundos = sharedPreferences.getLong("tiempo_uso_segundos", 0L);
        this.incognito = getIntent() != null && getIntent().getBooleanExtra("incognito", false);
        if (this.incognito) {
            // Error 2 (1.1.1): perfil WebView separado (proceso :incognito).
            // Debe llamarse antes de crear ningun WebView en este proceso.
            try {
                WebView.setDataDirectorySuffix("incognito");
            } catch (Exception e) {
            }
        }
        FrameLayout frameLayout = new FrameLayout(this);
        this.raiz = frameLayout;
        frameLayout.setBackgroundColor(this.incognito ? -15000798 : FONDO);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        this.raiz.addView(linearLayout, new FrameLayout.LayoutParams(TEXTO, TEXTO));
        LinearLayout linearLayout2 = new LinearLayout(this);
        this.barraSuperior = linearLayout2;
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setBackgroundColor(this.incognito ? -14277073 : BARRA);
        linearLayout2.setPadding(dp(8), dp(6), dp(8), dp(6));
        EditText editText = new EditText(this);
        this.direccion = editText;
        editText.setHint("Buscar o escribir dirección web");
        this.direccion.setHintTextColor(SUAVE);
        this.direccion.setTextColor(TEXTO);
        this.direccion.setTextSize(15.0f);
        this.direccion.setSingleLine(true);
        this.direccion.setInputType(17);
        this.direccion.setImeOptions(2);
        this.direccion.setSelectAllOnFocus(true);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(CAMPO);
        gradientDrawable.setCornerRadius(dp(24));
        this.direccion.setBackground(gradientDrawable);
        this.direccion.setPadding(dp(16), dp(9), dp(16), dp(9));
        this.direccion.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.canaryos.navegador.MainActivity.2
            @Override // android.widget.TextView.OnEditorActionListener
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i != 2 && i != 6 && (keyEvent == null || keyEvent.getKeyCode() != 66)) {
                    return false;
                }
                MainActivity mainActivity = MainActivity.this;
                mainActivity.irA(mainActivity.direccion.getText().toString());
                MainActivity.this.ocultarTeclado();
                MainActivity.this.web.requestFocus();
                return true;
            }
        });
        TextView candado = new TextView(this);
        this.candado = candado;
        candado.setText("🔒");
        candado.setTextColor(SUAVE);
        candado.setTextSize(15.0f);
        candado.setGravity(17);
        candado.setPadding(dp(2), dp(4), dp(4), dp(4));
        linearLayout2.addView(candado);
        linearLayout2.addView(this.direccion, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(botonBarra("⟳", new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.web.reload();
            }
        }));
        TextView botonBarra = botonBarra("☆", new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.alternarFavorito();
            }
        });
        this.estrella = botonBarra;
        linearLayout2.addView(botonBarra);
        TextView botonBarra2 = botonBarra("⬆", new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (MainActivity.this.versionPendiente == null || MainActivity.this.urlPendiente == null) {
                    Toast.makeText(MainActivity.this, "Comprobando actualizaciones…", 0).show();
                    MainActivity.this.comprobarActualizacion(false);
                } else {
                    MainActivity mainActivity = MainActivity.this;
                    mainActivity.mostrarAvisoActualizacion(mainActivity.versionPendiente, MainActivity.this.urlPendiente, MainActivity.this.nombrePendiente);
                }
            }
        });
        this.botonActualizar = botonBarra2;
        botonBarra2.setContentDescription("Actualizar Canary Navegador");
        linearLayout2.addView(this.botonActualizar);
        TextView textView = new TextView(this);
        this.reloj = textView;
        textView.setTextColor(AMARILLO);
        this.reloj.setTextSize(12.0f);
        this.reloj.setSingleLine(true);
        this.reloj.setGravity(17);
        this.reloj.setPadding(dp(4), dp(4), dp(2), dp(4));
        this.reloj.setContentDescription("Hora en Canarias");
        linearLayout2.addView(this.reloj);
        actualizarReloj();
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(TEXTO, -2));
        ProgressBar progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        this.progreso = progressBar;
        progressBar.setMax(100);
        this.progreso.getProgressDrawable().setColorFilter(AMARILLO, PorterDuff.Mode.SRC_IN);
        this.progreso.setVisibility(8);
        linearLayout.addView(this.progreso, new LinearLayout.LayoutParams(TEXTO, dp(3)));
        HorizontalScrollView horizontalScrollView = new HorizontalScrollView(this);
        this.scrollPestanas = horizontalScrollView;
        horizontalScrollView.setHorizontalScrollBarEnabled(false);
        this.scrollPestanas.setBackgroundColor(this.incognito ? -14737625 : -14408407);
        LinearLayout linearLayout3 = new LinearLayout(this);
        this.filaPestanas = linearLayout3;
        linearLayout3.setOrientation(0);
        this.filaPestanas.setGravity(16);
        this.filaPestanas.setPadding(dp(6), dp(5), dp(6), dp(5));
        this.scrollPestanas.addView(this.filaPestanas);
        linearLayout.addView(this.scrollPestanas, new LinearLayout.LayoutParams(TEXTO, -2));
        FrameLayout frameLayout2 = new FrameLayout(this);
        this.contenedorWeb = frameLayout2;
        linearLayout.addView(frameLayout2, new LinearLayout.LayoutParams(TEXTO, 0, 1.0f));
        LinearLayout linearLayout4 = new LinearLayout(this);
        this.barraInferior = linearLayout4;
        linearLayout4.setOrientation(0);
        linearLayout4.setBackgroundColor(this.incognito ? -14277073 : BARRA);
        linearLayout4.setPadding(dp(4), dp(2), dp(4), dp(2));
        this.atras = botonInferior("‹", new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (MainActivity.this.web.canGoBack()) {
                    MainActivity.this.web.goBack();
                }
            }
        });
        this.adelante = botonInferior("›", new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (MainActivity.this.web.canGoForward()) {
                    MainActivity.this.web.goForward();
                }
            }
        });
        linearLayout4.addView(this.atras);
        linearLayout4.addView(this.adelante);
        linearLayout4.addView(botonInferior("⌂", new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.8
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.cerrarPanel();
                String str = MainActivity.this.incognito ? MainActivity.INCOGNITO : MainActivity.INICIO;
                MainActivity mainActivity = MainActivity.this;
                mainActivity.ajustarAgente(mainActivity.web, str);
                MainActivity.this.web.loadUrl(str);
            }
        }));
        TextView botonInferior = botonInferior("▢ 1", new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.9
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.mostrarPestanas();
            }
        });
        this.botonPestanas = botonInferior;
        botonInferior.setTextSize(18.0f);
        this.botonPestanas.setContentDescription("Pestañas abiertas");
        linearLayout4.addView(this.botonPestanas);
        linearLayout4.addView(botonInferior("☰", new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.10
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.mostrarMenu();
            }
        }));
        linearLayout.addView(linearLayout4, new LinearLayout.LayoutParams(TEXTO, -2));
        // Error 12 (1.1.1): targetSdk 35 dibuja a pantalla completa; se respeta
        // el hueco de la barra de estado y de navegacion.
        this.raiz.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
                android.graphics.Insets barras = windowInsets.getInsets(WindowInsets.Type.systemBars());
                view.setPadding(barras.left, barras.top, barras.right, barras.bottom);
                return windowInsets;
            }
        });
        setContentView(this.raiz);
        aplicarOrientacion(getResources().getConfiguration());
        String str = this.incognito ? INCOGNITO : INICIO;
        if ((getIntent() == null || !"android.intent.action.VIEW".equals(getIntent().getAction()) || getIntent().getData() == null) ? false : true) {
            str = getIntent().getDataString();
        }
        this.prefs.edit().remove("pestanas").remove("pestana_activa").apply();
        nuevaPestana(str, true);
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 71);
            } catch (Exception e) {
            }
        }
        ServicioMusica.escucha = new ServicioMusica.Escucha() { // from class: com.canaryos.navegador.MainActivity.11
            @Override // com.canaryos.navegador.ServicioMusica.Escucha
            public void alternar() {
                MainActivity.this.runOnUiThread(new Runnable() { // from class: com.canaryos.navegador.MainActivity.11.1
                    @Override // java.lang.Runnable
                    public void run() {
                        MainActivity.this.alternarMedia();
                    }
                });
            }

            @Override // com.canaryos.navegador.ServicioMusica.Escucha
            public void parar() {
                MainActivity.this.runOnUiThread(new Runnable() {
                    @Override public void run() {
                        MainActivity.this.pararMedia();
                    }
                });
            }

            @Override public void pausar() {
                MainActivity.this.runOnUiThread(new Runnable() {
                    @Override public void run() { MainActivity.this.pausarMedia(); }
                });
            }

            @Override public void reanudar() {
                MainActivity.this.runOnUiThread(new Runnable() {
                    @Override public void run() { MainActivity.this.reanudarMedia(); }
                });
            }
        };
        try {
            registrarReceptorUpdate();
        } catch (Exception e2) {
            this.receptorUpdate = null;
        }
        if (this.incognito || !this.prefs.getBoolean("updates_auto", true)) {
            return;
        }
        this.ultimoChequeoUpdate = System.currentTimeMillis();
        this.raiz.postDelayed(new Runnable() { // from class: com.canaryos.navegador.MainActivity.12
            @Override // java.lang.Runnable
            public void run() {
                if (MainActivity.this.isFinishing() || MainActivity.this.isDestroyed()) {
                    return;
                }
                MainActivity.this.comprobarActualizacion(true);
            }
        }, 2000L);
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        pararTick();
        this.mediaQueriaSonar = false;
        this.vigilante.removeCallbacksAndMessages(null);
        this.vigilante.removeCallbacks(this.tareaParoPausado);
        this.vigilanteActivo = false;
        guardarPestanas();
        ServicioMusica.parar(this);
        ServicioMusica.escucha = null;
        if (this.incognito) {
            // Error 2 (1.1.1): al cerrar el incognito se borra su perfil entero
            // (cookies y almacenamiento incluidos); el normal no se toca.
            for (WebView webView : this.pestanas) {
                webView.clearCache(true);
                webView.clearHistory();
                webView.clearFormData();
            }
            try {
                CookieManager.getInstance().removeAllCookies(null);
                CookieManager.getInstance().flush();
                WebStorage.getInstance().deleteAllData();
            } catch (Exception e) {
            }
        }
        BroadcastReceiver broadcastReceiver = this.receptorUpdate;
        if (broadcastReceiver != null) {
            try {
                unregisterReceiver(broadcastReceiver);
            } catch (Exception e) {
            }
        }
        Iterator<WebView> it = this.pestanas.iterator();
        while (it.hasNext()) {
            it.next().destroy();
        }
        this.pestanas.clear();
        super.onDestroy();
    }

    @Override // android.app.Activity
    protected void onUserLeaveHint() {
        // Error 16: es la senal mas temprana de que el usuario sale
        // (inicio/recientes). Se arma la proteccion y se asegura el
        // servicio en primer plano antes de que la pagina reciba la pausa.
        if (this.mediaQueriaSonar || this.mediaSonando) {
            this.momentoSegundoPlano = System.currentTimeMillis();
            marcarSegundoPlano(true);
            mantenerMediaViva();
        }
        super.onUserLeaveHint();
    }

    @Override // android.app.Activity
    protected void onPause() {
        this.enPrimerPlano = false;
        pararTick();
        this.momentoSegundoPlano = System.currentTimeMillis();
        marcarSegundoPlano(true);
        mantenerMediaViva();
        super.onPause();
    }

    @Override // android.app.Activity
    protected void onResume() {
        SharedPreferences sharedPreferences;
        this.enPrimerPlano = true;
        marcarSegundoPlano(false);
        super.onResume();
        arrancarTick();
        for (WebView webView : this.pestanas) {
            try {
                webView.onResume();
                webView.resumeTimers();
                inyectarScriptMedia(webView);
            } catch (Exception e) {
            }
        }
        if (this.mediaQueriaSonar && !this.mediaSonando) {
            asegurarServicioMusica(true);
            reanudarMediaRepetido();
        }
        if (this.incognito || (sharedPreferences = this.prefs) == null || !sharedPreferences.getBoolean("updates_auto", true) || System.currentTimeMillis() - this.ultimoChequeoUpdate <= 600000) {
            return;
        }
        comprobarActualizacion(true);
    }

    @Override // android.app.Activity
    protected void onStop() {
        mantenerMediaViva();
        super.onStop();
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public void onWindowFocusChanged(boolean z) {
        super.onWindowFocusChanged(z);
        this.ventanaEnfocada = z;
        if (z) {
            actualizarReloj();
            if (this.enPrimerPlano) marcarSegundoPlano(false);
        } else if (this.mediaQueriaSonar || this.mediaSonando) {
            this.momentoSegundoPlano = System.currentTimeMillis();
            marcarSegundoPlano(true);
            mantenerMediaViva();
        }
    }

    void pararMedia() {
        WebView webView = this.webMedia;
        if (webView == null) {
            webView = this.web;
        }
        if (webView != null) {
            webView.evaluateJavascript("(function(){window.__canaryQuiereSonar=false;window.__canaryPausaPermitida=true;window.__canaryPausaConServicio=false;var ms=document.querySelectorAll('video,audio');for(var i=0;i<ms.length;i++)ms[i].pause();})();", null);
        }
        this.mediaSonando = false;
        this.mediaQueriaSonar = false;
        this.vigilante.removeCallbacks(this.tareaParoPausado);
        ServicioMusica.parar(this);
        actualizarVisibilidadPestanas();
    }

    void pararTick() {
        this.tickActivo = false;
        this.relojHandler.removeCallbacks(this.tick);
    }

    void reajustarTodo() {
        FrameLayout frameLayout = this.raiz;
        if (frameLayout != null) {
            frameLayout.requestLayout();
            this.raiz.invalidate();
        }
        FrameLayout frameLayout2 = this.contenedorWeb;
        if (frameLayout2 != null) {
            frameLayout2.requestLayout();
        }
        Iterator<WebView> it = this.pestanas.iterator();
        while (it.hasNext()) {
            reajustarWeb(it.next());
        }
        View view = this.vistaCompleta;
        if (view != null) {
            view.setLayoutParams(new FrameLayout.LayoutParams(TEXTO, TEXTO));
            this.vistaCompleta.requestLayout();
            this.vistaCompleta.invalidate();
        }
    }

    void reajustarWeb(final WebView webView) {
        if (webView == null) {
            return;
        }
        webView.setLayoutParams(new FrameLayout.LayoutParams(TEXTO, TEXTO));
        webView.requestLayout();
        webView.invalidate();
        webView.post(new Runnable() { // from class: com.canaryos.navegador.MainActivity.50
            @Override // java.lang.Runnable
            public void run() {
                webView.requestLayout();
                webView.invalidate();
                try {
                    webView.evaluateJavascript(MainActivity.SCRIPT_AJUSTE, null);
                    webView.evaluateJavascript("(function(){try{if(/(^|\\.)youtube\\.com$/.test(location.hostname)){var m=document.querySelector('meta[name=viewport]');if(!m){m=document.createElement('meta');m.name='viewport';(document.head||document.documentElement).appendChild(m);}m.setAttribute('content','width=device-width,initial-scale=1,viewport-fit=cover');}window.dispatchEvent(new Event('resize'));window.dispatchEvent(new Event('orientationchange'));if(window.__canaryAjustar){window.__canaryAjustar();setTimeout(window.__canaryAjustar,250);setTimeout(window.__canaryAjustar,800);}}catch(e){}})();", null);
                } catch (Exception e) {
                }
            }
        });
    }

    void reanudarMediaRepetido() {
        WebView elegido = this.webMedia;
        if (elegido == null) {
            elegido = this.web;
        }
        final WebView webView = elegido;
        if (webView == null) {
            return;
        }
        int[] iArr = {0, 200, 700, 1500, 3000, 5000, 8000};
        for (int i = 0; i < iArr.length; i++) {
            webView.postDelayed(new Runnable() { // from class: com.canaryos.navegador.MainActivity.36
                @Override // java.lang.Runnable
                public void run() {
                    if (!MainActivity.this.mediaQueriaSonar) {
                        return;
                    }
                    try {
                        webView.onResume();
                        webView.resumeTimers();
                        webView.evaluateJavascript("window.__canaryQuiereSonar=true;window.__canaryPausaPermitida=false;if(window.__canaryPlay)__canaryPlay();else{var m=document.querySelector('video,audio');if(m&&m.paused)m.play();}", null);
                    } catch (Exception e) {
                    }
                }
            }, iArr[i]);
        }
    }

    void refrescarPestanas() {
        LinearLayout linearLayout = this.filaPestanas;
        if (linearLayout == null) {
            return;
        }
        linearLayout.removeAllViews();
        int i = 0;
        while (i < this.pestanas.size()) {
            final int indice = i;
            boolean z = i == this.pestanaActiva;
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setOrientation(0);
            linearLayout2.setGravity(16);
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setColor(z ? CAMPO : -15066338);
            gradientDrawable.setCornerRadius(dp(18));
            if (z) {
                gradientDrawable.setStroke(dp(1), AMARILLO);
            }
            linearLayout2.setBackground(gradientDrawable);
            linearLayout2.setPadding(dp(12), this.esHorizontal ? dp(3) : dp(6), dp(6), this.esHorizontal ? dp(3) : dp(6));
            TextView textView = new TextView(this);
            textView.setText(tituloPestana(this.pestanas.get(i)));
            textView.setTextColor(z ? TEXTO : SUAVE);
            textView.setTextSize(13.0f);
            textView.setSingleLine(true);
            textView.setEllipsize(TextUtils.TruncateAt.END);
            textView.setMaxWidth(dp(130));
            linearLayout2.addView(textView);
            TextView textView2 = new TextView(this);
            textView2.setText("✕");
            textView2.setTextColor(SUAVE);
            textView2.setTextSize(14.0f);
            textView2.setPadding(dp(8), dp(2), dp(6), dp(2));
            textView2.setContentDescription("Cerrar pestaña");
            textView2.setOnClickListener(new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.42
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.cerrarPestana(indice);
                }
            });
            linearLayout2.addView(textView2);
            linearLayout2.setOnClickListener(new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.43
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.cambiarPestana(indice);
                }
            });
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
            layoutParams.setMargins(0, 0, dp(6), 0);
            this.filaPestanas.addView(linearLayout2, layoutParams);
            i++;
        }
        TextView textView3 = new TextView(this);
        textView3.setText("＋");
        textView3.setTextColor(AMARILLO);
        textView3.setTextSize(20.0f);
        textView3.setGravity(17);
        textView3.setPadding(dp(10), dp(2), dp(10), dp(2));
        textView3.setContentDescription("Nueva pestaña");
        textView3.setOnClickListener(new View.OnClickListener() { // from class: com.canaryos.navegador.MainActivity.44
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity mainActivity = MainActivity.this;
                mainActivity.nuevaPestana(mainActivity.incognito ? MainActivity.INCOGNITO : MainActivity.INICIO, true);
            }
        });
        this.filaPestanas.addView(textView3);
        TextView textView4 = this.botonPestanas;
        if (textView4 != null) {
            textView4.setText("▢ " + this.pestanas.size());
        }
    }

    void registrarReceptorUpdate() {
        this.receptorUpdate = new BroadcastReceiver() { // from class: com.canaryos.navegador.MainActivity.41
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                long longExtra = intent.getLongExtra("extra_download_id", -1L);
                long j = MainActivity.this.prefs.getLong("update_id", -1L);
                if (longExtra < 0 || longExtra != j) {
                    return;
                }
                MainActivity.this.instalarActualizacion(longExtra);
            }
        };
        IntentFilter intentFilter = new IntentFilter("android.intent.action.DOWNLOAD_COMPLETE");
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(this.receptorUpdate, intentFilter, 4);
        } else {
            registerReceiver(this.receptorUpdate, intentFilter);
        }
    }

    void salirPantallaCompleta() {
        if (this.vistaCompleta == null) {
            return;
        }
        FrameLayout frameLayout = (FrameLayout) getWindow().getDecorView();
        frameLayout.removeView(this.vistaCompleta);
        this.vistaCompleta = null;
        getWindow().clearFlags(128);
        setRequestedOrientation(TEXTO);
        frameLayout.setSystemUiVisibility(256);
        WebChromeClient.CustomViewCallback customViewCallback = this.callbackCompleta;
        if (customViewCallback != null) {
            customViewCallback.onCustomViewHidden();
            this.callbackCompleta = null;
        }
    }

    String tituloPestana(WebView webView) {
        String title = webView.getTitle();
        String url = webView.getUrl();
        if (url == null || url.startsWith("file:///android_asset/")) {
            return this.incognito ? "Incógnito" : "Nueva pestaña";
        }
        if (title != null && !title.trim().isEmpty()) {
            return title.trim();
        }
        try {
            String host = Uri.parse(url).getHost();
            return host == null ? url : host;
        } catch (Exception e) {
            return url;
        }
    }

    String tituloTiempoUso() {
        return "⏱ Tiempo de uso: " + formatearTiempoUso(this.tiempoUsoSegundos);
    }
}
