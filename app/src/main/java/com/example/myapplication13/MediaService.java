package com.example.myapplication13;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import androidx.core.app.NotificationCompat;

public class MediaService extends Service {
    private MediaPlayer mediaPlayer;
    private static final String CHANNEL_ID = "music_channel";
    private static final int NOTIFICATION_ID = 1;

    public class MediaBinder extends Binder {
        MediaService getService() {
            return MediaService.this;
        }
    }

    private final IBinder binder = new MediaBinder();

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        mediaPlayer = MediaPlayer.create(this, R.raw.music);
        if (mediaPlayer != null) {
            mediaPlayer.setLooping(true);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.getAction() != null) {
            switch (intent.getAction()) {
                case "PLAY":
                    playMusic();
                    break;
                case "PAUSE":
                    pauseMusic();
                    break;
                case "STOP":
                    stopMusic();
                    break;
            }
        } else {
            playMusic();
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        stopMusic();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    public void playMusic() {
        if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
            mediaPlayer.start();
            showPersistentNotification("Музыка играет", true);
        }
    }

    public void pauseMusic() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            showPersistentNotification("Музыка на паузе", false);
        }
    }

    public void stopMusic() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            try {
                mediaPlayer.prepare();
            } catch (Exception e) {
                e.printStackTrace();
            }
            stopForeground(true);
            stopSelf();
        }
    }

    public boolean isPlaying() {
        return mediaPlayer != null && mediaPlayer.isPlaying();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Music Channel",
                    NotificationManager.IMPORTANCE_HIGH // Изменено на HIGH для лучшей видимости
            );
            channel.setDescription("Канал для музыкального сервиса");
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    private void showPersistentNotification(String text, boolean isPlaying) {
        Intent playIntent = new Intent(this, MediaService.class);
        playIntent.setAction("PLAY");

        Intent pauseIntent = new Intent(this, MediaService.class);
        pauseIntent.setAction("PAUSE");

        Intent stopIntent = new Intent(this, MediaService.class);
        stopIntent.setAction("STOP");

        Intent activityIntent = new Intent(this, MainActivity.class);
        activityIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        // Создаем PendingIntent для действий
        PendingIntent playPendingIntent = PendingIntent.getService(this, 0, playIntent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        PendingIntent pausePendingIntent = PendingIntent.getService(this, 1, pauseIntent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        PendingIntent stopPendingIntent = PendingIntent.getService(this, 2, stopIntent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        PendingIntent activityPendingIntent = PendingIntent.getActivity(this, 3, activityIntent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        // Используем стандартные иконки
        int playIcon = android.R.drawable.ic_media_play;
        int pauseIcon = android.R.drawable.ic_media_pause;
        int stopIcon = android.R.drawable.ic_menu_close_clear_cancel;

        // Создаем постоянное уведомление
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Музыкальный сервис")
                .setContentText(text)
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setContentIntent(activityPendingIntent)
                .setOngoing(true) // Делаем уведомление постоянным
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC) // Видно на заблокированном экране
                .setPriority(NotificationCompat.PRIORITY_HIGH) // Высокий приоритет
                .setAutoCancel(false); // Не закрывается при нажатии

        // Добавляем кнопки действий
        if (isPlaying) {
            builder.addAction(pauseIcon, "Пауза", pausePendingIntent);
        } else {
            builder.addAction(playIcon, "Играть", playPendingIntent);
        }

        builder.addAction(stopIcon, "Стоп", stopPendingIntent);

        Notification notification = builder.build();

        // Запускаем сервис в foreground режиме
        startForeground(NOTIFICATION_ID, notification);
    }
}