package com.example.myapplication13;

import androidx.appcompat.app.AppCompatActivity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {
    private MediaService mediaService;
    private boolean isBound = false;
    private TextView statusText;

    private ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            MediaService.MediaBinder binder = (MediaService.MediaBinder) service;
            mediaService = binder.getService();
            isBound = true;
            updateStatus();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            isBound = false;
            mediaService = null;
            updateStatus();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.status);

        // Настройка обработчиков кнопок
        findViewById(R.id.start).setOnClickListener(this::onButtonClick);
        findViewById(R.id.play).setOnClickListener(this::onButtonClick);
        findViewById(R.id.pause).setOnClickListener(this::onButtonClick);
        findViewById(R.id.stop).setOnClickListener(this::onButtonClick);

        updateStatus();
    }

    public void onButtonClick(View v) {
        int id = v.getId();

        if (id == R.id.start) {
            // Запускаем и привязываем сервис
            Intent intent = new Intent(this, MediaService.class);
            startService(intent);
            bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);

        } else if (id == R.id.play) {
            if (isBound) {
                mediaService.playMusic();
            } else {
                // Отправляем команду через Intent
                Intent intent = new Intent(this, MediaService.class);
                intent.setAction("PLAY");
                startService(intent);
            }

        } else if (id == R.id.pause) {
            if (isBound) {
                mediaService.pauseMusic();
            } else {
                Intent intent = new Intent(this, MediaService.class);
                intent.setAction("PAUSE");
                startService(intent);
            }

        } else if (id == R.id.stop) {
            if (isBound) {
                unbindService(serviceConnection);
                isBound = false;
            }
            Intent intent = new Intent(this, MediaService.class);
            stopService(intent);
        }

        updateStatus();
    }

    private void updateStatus() {
        String status = "Статус: ";
        if (isBound && mediaService != null) {
            status += "Сервис запущен, музыка " +
                    (mediaService.isPlaying() ? "играет" : "на паузе");
        } else {
            status += "Сервис не запущен";
        }
        statusText.setText(status);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isBound) {
            unbindService(serviceConnection);
            isBound = false;
        }
    }
}