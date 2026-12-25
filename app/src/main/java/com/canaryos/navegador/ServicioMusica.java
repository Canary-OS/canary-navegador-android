package com.canaryos.navegador;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;

/* loaded from: classes.dex */
public class ServicioMusica extends Service {
    static final String ACCION_ALTERNAR = "com.canaryos.navegador.ALTERNAR";
    static final String ACCION_PARAR = "com.canaryos.navegador.PARAR";
    static final String CANAL = "canary_musica";
    static final int ID_NOTIFICACION = 107;
    public static volatile Escucha escucha;
    MediaSession sesion;
    boolean sonando;
    String titulo = "";
    PowerManager.WakeLock wakeLock;
    WifiManager.WifiLock wifiLock;

    public interface Escucha {
        void alternar();

        void parar();
    }

    public static void actualizar(Context context, String str, boolean z) {
        arrancar(context, str, z);
    }

    public static void arrancar(Context context, String str, boolean z) {
        Intent intent = new Intent(context, (Class<?>) ServicioMusica.class);
        if (str == null) {
            str = "";
        }
        intent.putExtra("titulo", str);
        intent.putExtra("sonando", z);
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                context.startForegroundService(intent);
            } else {
                context.startService(intent);
            }
        } catch (Exception e) {
        }
    }

    public static void parar(Context context) {
        try {
            context.stopService(new Intent(context, (Class<?>) ServicioMusica.class));
        } catch (Exception e) {
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:14:0x0051  */
    /* JADX WARN: Removed duplicated region for block: B:19:0x0053  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    void actualizarSesion() {
        try {
            if (this.sesion == null) {
                MediaSession mediaSession = new MediaSession(this, "CanaryNavegador");
                this.sesion = mediaSession;
                mediaSession.setCallback(new MediaSession.Callback() { // from class: com.canaryos.navegador.ServicioMusica.1
                    @Override // android.media.session.MediaSession.Callback
                    public void onPause() {
                        Escucha escucha2 = ServicioMusica.escucha;
                        if (escucha2 == null || !ServicioMusica.this.sonando) {
                            return;
                        }
                        escucha2.alternar();
                    }

                    @Override // android.media.session.MediaSession.Callback
                    public void onPlay() {
                        Escucha escucha2 = ServicioMusica.escucha;
                        if (escucha2 == null || ServicioMusica.this.sonando) {
                            return;
                        }
                        escucha2.alternar();
                    }

                    @Override // android.media.session.MediaSession.Callback
                    public void onStop() {
                        Escucha escucha2 = ServicioMusica.escucha;
                        if (escucha2 != null) {
                            escucha2.parar();
                        }
                        ServicioMusica.this.stopSelf();
                    }
                });
            }
            String tituloVisible = (this.titulo == null || this.titulo.isEmpty()) ? "Canary Navegador" : this.titulo;
            this.sesion.setMetadata(new MediaMetadata.Builder()
                    .putString("android.media.metadata.TITLE", tituloVisible)
                    .putString("android.media.metadata.ARTIST", "Canary Navegador").build());
            this.sesion.setPlaybackState(new PlaybackState.Builder().setActions(519L)
                    .setState(this.sonando ? 3 : 2, -1L, 1.0f).build());
            this.sesion.setActive(true);
        } catch (Exception e) {
        }
    }

    void adquirirWakeLock() {
        PowerManager powerManager;
        try {
            PowerManager.WakeLock wakeLock = this.wakeLock;
            if ((wakeLock == null || !wakeLock.isHeld()) && (powerManager = (PowerManager) getSystemService("power")) != null) {
                PowerManager.WakeLock newWakeLock = powerManager.newWakeLock(1, "CanaryNavegador:musica");
                this.wakeLock = newWakeLock;
                newWakeLock.setReferenceCounted(false);
                this.wakeLock.acquire();
            }
        } catch (Exception e) {
        }
    }

    void adquirirWifiLock() {
        WifiManager wifiManager;
        try {
            WifiManager.WifiLock wifiLock = this.wifiLock;
            if ((wifiLock == null || !wifiLock.isHeld()) && (wifiManager = (WifiManager) getApplicationContext().getSystemService("wifi")) != null) {
                WifiManager.WifiLock createWifiLock = wifiManager.createWifiLock(Build.VERSION.SDK_INT >= 29 ? 4 : 1, "CanaryNavegador:musica");
                this.wifiLock = createWifiLock;
                createWifiLock.setReferenceCounted(false);
                this.wifiLock.acquire();
            }
        } catch (Exception e) {
        }
    }

    Notification construirNotificacion() {
        Intent intent = new Intent(this, (Class<?>) MainActivity.class);
        intent.addFlags(603979776);
        PendingIntent activity = PendingIntent.getActivity(this, 0, intent, 201326592);
        Intent intent2 = new Intent(this, (Class<?>) ServicioMusica.class);
        intent2.setAction(ACCION_ALTERNAR);
        PendingIntent service = PendingIntent.getService(this, 1, intent2, 201326592);
        Intent intent3 = new Intent(this, (Class<?>) ServicioMusica.class);
        intent3.setAction(ACCION_PARAR);
        PendingIntent service2 = PendingIntent.getService(this, 2, intent3, 201326592);
        String str = this.titulo;
        String str2 = (str == null || str.isEmpty()) ? "Canary Navegador" : this.titulo;
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CANAL) : new Notification.Builder(this);
        int i = android.R.drawable.ic_media_play;
        Notification.Builder visibility = builder.setSmallIcon(android.R.drawable.ic_media_play).setContentTitle(str2).setContentText(this.sonando ? "Sonando en segundo plano · Canary Navegador" : "En pausa · Canary Navegador").setContentIntent(activity).setOngoing(true).setCategory("service").setVisibility(1);
        boolean z = this.sonando;
        if (z) {
            i = android.R.drawable.ic_media_pause;
        }
        visibility.addAction(i, z ? "Pausar" : "Reanudar", service).addAction(android.R.drawable.ic_menu_close_clear_cancel, "Parar", service2);
        try {
            Notification.MediaStyle showActionsInCompactView = new Notification.MediaStyle().setShowActionsInCompactView(0, 1);
            MediaSession mediaSession = this.sesion;
            if (mediaSession != null) {
                showActionsInCompactView.setMediaSession(mediaSession.getSessionToken());
            }
            builder.setStyle(showActionsInCompactView);
        } catch (Exception e) {
        }
        return builder.build();
    }

    void crearCanal() {
        NotificationManager notificationManager;
        if (Build.VERSION.SDK_INT >= 26 && (notificationManager = (NotificationManager) getSystemService("notification")) != null && notificationManager.getNotificationChannel(CANAL) == null) {
            NotificationChannel notificationChannel = new NotificationChannel(CANAL, "Música en segundo plano", 2);
            notificationChannel.setDescription("Control de la música que suena en Canary Navegador");
            notificationChannel.setShowBadge(false);
            notificationManager.createNotificationChannel(notificationChannel);
        }
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // android.app.Service
    public void onDestroy() {
        try {
            MediaSession mediaSession = this.sesion;
            if (mediaSession != null) {
                mediaSession.setActive(false);
                this.sesion.release();
            }
        } catch (Exception e) {
        }
        this.sesion = null;
        soltarWakeLock();
        soltarWifiLock();
        super.onDestroy();
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        String action = intent == null ? null : intent.getAction();
        if (ACCION_ALTERNAR.equals(action)) {
            Escucha escucha2 = escucha;
            if (escucha2 != null) {
                escucha2.alternar();
            }
            return 1;
        }
        if (ACCION_PARAR.equals(action)) {
            Escucha escucha3 = escucha;
            if (escucha3 != null) {
                escucha3.parar();
            }
            stopSelf();
            return 2;
        }
        if (intent != null) {
            String stringExtra = intent.getStringExtra("titulo");
            this.titulo = stringExtra;
            if (stringExtra == null) {
                this.titulo = "";
            }
            this.sonando = intent.getBooleanExtra("sonando", true);
        }
        crearCanal();
        actualizarSesion();
        Notification construirNotificacion = construirNotificacion();
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                startForeground(ID_NOTIFICACION, construirNotificacion, 2);
            } else {
                startForeground(ID_NOTIFICACION, construirNotificacion);
            }
        } catch (Exception e) {
            try {
                startForeground(ID_NOTIFICACION, construirNotificacion);
            } catch (Exception e2) {
            }
        }
        if (this.sonando) {
            adquirirWakeLock();
            adquirirWifiLock();
        } else {
            soltarWakeLock();
            soltarWifiLock();
        }
        return 1;
    }

    @Override // android.app.Service
    public void onTaskRemoved(Intent intent) {
        stopSelf();
        super.onTaskRemoved(intent);
    }

    void soltarWakeLock() {
        try {
            PowerManager.WakeLock wakeLock = this.wakeLock;
            if (wakeLock != null && wakeLock.isHeld()) {
                this.wakeLock.release();
            }
        } catch (Exception e) {
        }
        this.wakeLock = null;
    }

    void soltarWifiLock() {
        try {
            WifiManager.WifiLock wifiLock = this.wifiLock;
            if (wifiLock != null && wifiLock.isHeld()) {
                this.wifiLock.release();
            }
        } catch (Exception e) {
        }
        this.wifiLock = null;
    }
}
