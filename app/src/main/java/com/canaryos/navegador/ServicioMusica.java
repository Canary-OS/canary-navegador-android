package com.canaryos.navegador;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;

/**
 * Servicio en primer plano de la musica en segundo plano.
 *
 * Error 16 (1.1.1): la musica se paraba a veces al salir de la app.
 * Cambios: el servicio se pone en primer plano en cuanto arranca (tambien
 * al recibir los botones de la notificacion), pide el foco de audio para
 * que otra app/llamada pause y reanude con orden, los botones usan
 * PendingIntent de servicio en primer plano, el WifiLock usa el modo de
 * alto rendimiento (el de baja latencia solo vale con la app visible) y
 * el WakeLock lleva plazo renovable en vez de quedarse para siempre.
 */
public class ServicioMusica extends Service {
    static final String ACCION_ALTERNAR = "com.canaryos.navegador.ALTERNAR";
    static final String ACCION_PARAR = "com.canaryos.navegador.PARAR";
    static final String CANAL = "canary_musica";
    static final int ID_NOTIFICACION = 107;
    static final long PLAZO_WAKELOCK_MS = 6L * 60L * 60L * 1000L;
    public static volatile Escucha escucha;

    MediaSession sesion;
    boolean sonando;
    String titulo = "";
    PowerManager.WakeLock wakeLock;
    WifiManager.WifiLock wifiLock;
    AudioManager audioManager;
    AudioFocusRequest peticionFoco;
    boolean focoSolicitado;
    boolean reanudarTrasFoco;

    public interface Escucha {
        void alternar();
        void parar();
        void pausar();
        void reanudar();
    }

    public static void actualizar(Context context, String str, boolean z) {
        arrancar(context, str, z);
    }

    public static void arrancar(Context context, String str, boolean z) {
        Intent intent = new Intent(context, ServicioMusica.class);
        intent.putExtra("titulo", str == null ? "" : str);
        intent.putExtra("sonando", z);
        try {
            // Debe llamarse con la app visible: desde segundo plano,
            // Android 12+ puede rechazar el arranque del servicio en
            // primer plano y la musica se quedaria sin proteccion.
            if (Build.VERSION.SDK_INT >= 26) {
                context.startForegroundService(intent);
            } else {
                context.startService(intent);
            }
        } catch (Exception e) {
            // Si el sistema lo rechaza, el vigilante de MainActivity lo
            // reintentara; no se puede hacer mas desde aqui.
        }
    }

    public static void parar(Context context) {
        try {
            context.stopService(new Intent(context, ServicioMusica.class));
        } catch (Exception e) {
        }
    }

    final AudioManager.OnAudioFocusChangeListener oyenteFoco =
            new AudioManager.OnAudioFocusChangeListener() {
        @Override public void onAudioFocusChange(int cambio) {
            Escucha e = escucha;
            if (cambio == AudioManager.AUDIOFOCUS_LOSS) {
                reanudarTrasFoco = false;
                focoSolicitado = false;
                if (e != null && sonando) e.pausar();
            } else if (cambio == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT
                    || cambio == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK) {
                // Llamada u otra app un momento: pausa y reanuda al volver.
                if (e != null && sonando) {
                    reanudarTrasFoco = true;
                    e.pausar();
                }
            } else if (cambio == AudioManager.AUDIOFOCUS_GAIN) {
                if (reanudarTrasFoco) {
                    reanudarTrasFoco = false;
                    if (e != null) e.reanudar();
                }
            }
        }
    };

    void solicitarFocoAudio() {
        try {
            if (audioManager == null) {
                audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
            }
            if (audioManager == null || focoSolicitado) return;
            int resultado;
            if (Build.VERSION.SDK_INT >= 26) {
                if (peticionFoco == null) {
                    peticionFoco = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                            .setAudioAttributes(new AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_MEDIA)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                    .build())
                            .setOnAudioFocusChangeListener(oyenteFoco,
                                    new Handler(Looper.getMainLooper()))
                            .setWillPauseWhenDucked(true)
                            .build();
                }
                resultado = audioManager.requestAudioFocus(peticionFoco);
            } else {
                resultado = audioManager.requestAudioFocus(oyenteFoco,
                        AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
            }
            focoSolicitado = resultado == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
        } catch (Exception e) {
        }
    }

    void abandonarFocoAudio() {
        try {
            if (audioManager != null && focoSolicitado) {
                if (Build.VERSION.SDK_INT >= 26 && peticionFoco != null) {
                    audioManager.abandonAudioFocusRequest(peticionFoco);
                } else {
                    audioManager.abandonAudioFocus(oyenteFoco);
                }
            }
        } catch (Exception e) {
        }
        focoSolicitado = false;
        reanudarTrasFoco = false;
    }

    void actualizarSesion() {
        try {
            if (this.sesion == null) {
                MediaSession mediaSession = new MediaSession(this, "CanaryNavegador");
                this.sesion = mediaSession;
                mediaSession.setFlags(MediaSession.FLAG_HANDLES_MEDIA_BUTTONS
                        | MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS);
                mediaSession.setCallback(new MediaSession.Callback() {
                    @Override public void onPause() {
                        Escucha e = escucha;
                        if (e != null && sonando) e.pausar();
                    }

                    @Override public void onPlay() {
                        Escucha e = escucha;
                        if (e != null && !sonando) e.reanudar();
                    }

                    @Override public void onStop() {
                        Escucha e = escucha;
                        if (e != null) e.parar();
                        stopSelf();
                    }
                }, new Handler(Looper.getMainLooper()));
            }
            String tituloVisible = (this.titulo == null || this.titulo.isEmpty())
                    ? "Canary Navegador" : this.titulo;
            this.sesion.setMetadata(new MediaMetadata.Builder()
                    .putString(MediaMetadata.METADATA_KEY_TITLE, tituloVisible)
                    .putString(MediaMetadata.METADATA_KEY_ARTIST, "Canary Navegador")
                    .build());
            long acciones = PlaybackState.ACTION_PLAY | PlaybackState.ACTION_PAUSE
                    | PlaybackState.ACTION_PLAY_PAUSE | PlaybackState.ACTION_STOP;
            this.sesion.setPlaybackState(new PlaybackState.Builder()
                    .setActions(acciones)
                    .setState(this.sonando ? PlaybackState.STATE_PLAYING
                                    : PlaybackState.STATE_PAUSED,
                            PlaybackState.PLAYBACK_POSITION_UNKNOWN, 1.0f)
                    .build());
            this.sesion.setActive(true);
        } catch (Exception e) {
        }
    }

    void adquirirWakeLock() {
        try {
            PowerManager powerManager = (PowerManager) getSystemService(Context.POWER_SERVICE);
            if (powerManager == null) return;
            if (this.wakeLock == null) {
                this.wakeLock = powerManager.newWakeLock(
                        PowerManager.PARTIAL_WAKE_LOCK, "CanaryNavegador:musica");
                this.wakeLock.setReferenceCounted(false);
            }
            // Plazo renovable: si algo se queda colgado, no gasta bateria
            // para siempre; el vigilante lo renueva mientras suena.
            this.wakeLock.acquire(PLAZO_WAKELOCK_MS);
        } catch (Exception e) {
        }
    }

    void adquirirWifiLock() {
        try {
            WifiManager wifiManager = (WifiManager) getApplicationContext()
                    .getSystemService(Context.WIFI_SERVICE);
            if (wifiManager == null) return;
            if (this.wifiLock == null) {
                // WIFI_MODE_FULL_HIGH_PERF: el modo de baja latencia solo
                // se respeta con la app en primer plano, justo lo contrario
                // de lo que necesita la musica al salir.
                this.wifiLock = wifiManager.createWifiLock(
                        WifiManager.WIFI_MODE_FULL_HIGH_PERF, "CanaryNavegador:musica");
                this.wifiLock.setReferenceCounted(false);
            }
            if (!this.wifiLock.isHeld()) this.wifiLock.acquire();
        } catch (Exception e) {
        }
    }

    PendingIntent intentServicio(String accion, int codigo) {
        Intent intent = new Intent(this, ServicioMusica.class);
        intent.setAction(accion);
        int banderas = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        if (Build.VERSION.SDK_INT >= 26) {
            return PendingIntent.getForegroundService(this, codigo, intent, banderas);
        }
        return PendingIntent.getService(this, codigo, intent, banderas);
    }

    Notification construirNotificacion() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP
                | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent actividad = PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        String tituloVisible = (this.titulo == null || this.titulo.isEmpty())
                ? "Canary Navegador" : this.titulo;
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CANAL) : new Notification.Builder(this);
        builder.setSmallIcon(android.R.drawable.ic_media_play)
                .setContentTitle(tituloVisible)
                .setContentText(this.sonando
                        ? "Sonando en segundo plano · Canary Navegador"
                        : "En pausa · Canary Navegador")
                .setContentIntent(actividad)
                .setDeleteIntent(intentServicio(ACCION_PARAR, 3))
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setShowWhen(false)
                .setCategory(Notification.CATEGORY_SERVICE)
                .setVisibility(Notification.VISIBILITY_PUBLIC);
        if (Build.VERSION.SDK_INT >= 31) {
            builder.setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE);
        }
        builder.addAction(this.sonando ? android.R.drawable.ic_media_pause
                        : android.R.drawable.ic_media_play,
                this.sonando ? "Pausar" : "Reanudar", intentServicio(ACCION_ALTERNAR, 1));
        builder.addAction(android.R.drawable.ic_menu_close_clear_cancel,
                "Parar", intentServicio(ACCION_PARAR, 2));
        try {
            Notification.MediaStyle estilo = new Notification.MediaStyle()
                    .setShowActionsInCompactView(0, 1);
            if (this.sesion != null) estilo.setMediaSession(this.sesion.getSessionToken());
            builder.setStyle(estilo);
        } catch (Exception e) {
        }
        return builder.build();
    }

    void crearCanal() {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null && nm.getNotificationChannel(CANAL) == null) {
            NotificationChannel canal = new NotificationChannel(
                    CANAL, "Música en segundo plano", NotificationManager.IMPORTANCE_LOW);
            canal.setDescription("Control de la música que suena en Canary Navegador");
            canal.setShowBadge(false);
            nm.createNotificationChannel(canal);
        }
    }

    void ponerEnPrimerPlano() {
        crearCanal();
        actualizarSesion();
        Notification notificacion = construirNotificacion();
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                startForeground(ID_NOTIFICACION, notificacion,
                        android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
            } else {
                startForeground(ID_NOTIFICACION, notificacion);
            }
        } catch (Exception e) {
            try {
                startForeground(ID_NOTIFICACION, notificacion);
            } catch (Exception e2) {
            }
        }
    }

    @Override public IBinder onBind(Intent intent) {
        return null;
    }

    @Override public void onDestroy() {
        abandonarFocoAudio();
        try {
            if (this.sesion != null) {
                this.sesion.setActive(false);
                this.sesion.release();
            }
        } catch (Exception e) {
        }
        this.sesion = null;
        soltarWakeLock();
        soltarWifiLock();
        super.onDestroy();
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? null : intent.getAction();
        if (ACCION_ALTERNAR.equals(action) || ACCION_PARAR.equals(action)) {
            // Aunque venga de un boton, primero primer plano: si el sistema
            // esperaba startForeground y no llega, mata el servicio.
            ponerEnPrimerPlano();
            Escucha e = escucha;
            if (ACCION_ALTERNAR.equals(action)) {
                if (e != null) e.alternar();
                return START_STICKY;
            }
            if (e != null) e.parar();
            abandonarFocoAudio();
            stopForeground(true);
            stopSelf();
            return START_NOT_STICKY;
        }
        if (intent != null) {
            String tituloExtra = intent.getStringExtra("titulo");
            this.titulo = tituloExtra == null ? "" : tituloExtra;
            this.sonando = intent.getBooleanExtra("sonando", true);
        }
        ponerEnPrimerPlano();
        if (this.sonando) {
            solicitarFocoAudio();
            adquirirWakeLock();
            adquirirWifiLock();
        } else {
            // En pausa se sueltan CPU/Wi-Fi; el foco se abandona al parar
            // o si otra app lo pide, para poder reanudar tras una llamada.
            soltarWakeLock();
            soltarWifiLock();
        }
        return START_STICKY;
    }

    @Override public void onTaskRemoved(Intent intent) {
        // Si el usuario quita la app de recientes, la pagina muere con la
        // actividad: el servicio solo no puede seguir reproduciendo.
        abandonarFocoAudio();
        stopSelf();
        super.onTaskRemoved(intent);
    }

    void soltarWakeLock() {
        try {
            if (this.wakeLock != null && this.wakeLock.isHeld()) this.wakeLock.release();
        } catch (Exception e) {
        }
    }

    void soltarWifiLock() {
        try {
            if (this.wifiLock != null && this.wifiLock.isHeld()) this.wifiLock.release();
        } catch (Exception e) {
        }
    }
}
