package com.example.trainscheduleapp;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import androidx.core.app.NotificationCompat;

public class NotificationReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String message = intent.getStringExtra("train_msg");
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        String channelId = "train_channel";

        // 1. Настройка канала для Android 8.0+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "Train Notifications",
                    NotificationManager.IMPORTANCE_HIGH // ВАЖНО: Всплывающее уведомление
            );

            // Дополнительные настройки для заметности
            channel.setDescription("Напоминания о рейсах");
            channel.enableLights(true);
            channel.setLightColor(Color.RED);
            channel.enableVibration(true);

            manager.createNotificationChannel(channel);
        }

        // 2. Сборка уведомления
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_regional) // Твоя иконка
                .setContentTitle("Напоминание о поезде")
                .setContentText(message)
                // Приоритет для старых версий Android (ниже 8.0)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                // Вибрация и звук по умолчанию
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true);

        // 3. Отправка
        manager.notify(1, builder.build());
    }
}