package com.khvastunova.notificationdemo;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

public class NotificationDemoActivity extends AppCompatActivity {

    private static final String CHANNEL_ID = "demo_channel";
    private static final String CHANNEL_NAME = "Демонстрационный канал";
    private static final int NOTIFICATION_ID = 1001;
    private AlarmManager mAlarmManager;
    private PendingIntent mAlarmPendingIntent;
    private static final int ALARM_REQUEST_CODE = 100;

    private NotificationManager mNotificationManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_demo);

        mNotificationManager = (NotificationManager)
                getSystemService(Context.NOTIFICATION_SERVICE);

        createNotificationChannel();

        initButtons();

        initAlarmButtons();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("Канал для демонстрации уведомлений");
            mNotificationManager.createNotificationChannel(channel);
        }
    }

    private void initButtons() {
        Button simpleButton = findViewById(R.id.simple_notification_button);
        Button actionButton = findViewById(R.id.action_notification_button);
        Button progressButton = findViewById(R.id.progress_notification_button);
        Button bigTextButton = findViewById(R.id.big_text_notification_button);
        Button bigPictureButton = findViewById(R.id.big_picture_notification_button);
        Button cancelButton = findViewById(R.id.cancel_notification_button);
        Button periodicButton = findViewById(R.id.periodic_notification_button);
        Button groupButton = findViewById(R.id.group_notification_button);

        simpleButton.setOnClickListener(v -> showSimpleNotification());
        actionButton.setOnClickListener(v -> showActionNotification());
        progressButton.setOnClickListener(v -> showProgressNotification());
        bigTextButton.setOnClickListener(v -> showBigTextNotification());
        bigPictureButton.setOnClickListener(v -> showBigPictureNotification());
        groupButton.setOnClickListener(v -> showGroupedNotifications());
        cancelButton.setOnClickListener(v -> {
            mNotificationManager.cancel(NOTIFICATION_ID);
            Toast.makeText(this, "Уведомление отменено", Toast.LENGTH_SHORT).show();
        });
    }

    private void initAlarmButtons() {
        Button startAlarmButton = findViewById(R.id.periodic_notification_button);
        Button stopAlarmButton = findViewById(R.id.cancel_notification_button);

        mAlarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, AlarmReceiver.class);
        mAlarmPendingIntent = PendingIntent.getBroadcast(
                this,
                ALARM_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        startAlarmButton.setOnClickListener(v -> startPeriodicAlarm());
        stopAlarmButton.setOnClickListener(v -> stopPeriodicAlarm());
    }

    private void showSimpleNotification() {
        Intent intent = new Intent(this, NotificationDemoActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Простое уведомление")
                .setContentText("Это пример простого уведомления")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        mNotificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    private void showActionNotification() {
        Intent okIntent = new Intent(this, NotificationDemoActivity.class);
        okIntent.putExtra("action", "OK");
        PendingIntent okPendingIntent = PendingIntent.getActivity(
                this,
                1,
                okIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Intent cancelIntent = new Intent(this, NotificationDemoActivity.class);
        cancelIntent.putExtra("action", "CANCEL");
        PendingIntent cancelPendingIntent = PendingIntent.getActivity(
                this,
                2,
                cancelIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Уведомление с действиями")
                .setContentText("Выберите действие")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .addAction(android.R.drawable.ic_menu_add, "ОК", okPendingIntent)
                .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Отмена", cancelPendingIntent)
                .setAutoCancel(true);

        mNotificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    private void showProgressNotification() {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Загрузка файла")
                .setContentText("Идёт загрузка...")
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setProgress(100, 0, false);

        mNotificationManager.notify(NOTIFICATION_ID, builder.build());

        new Handler().postDelayed(() -> updateProgress(30), 1000);
        new Handler().postDelayed(() -> updateProgress(60), 2000);
        new Handler().postDelayed(() -> {
            updateProgress(100);
            showProgressComplete();
        }, 3000);
    }

    private void updateProgress(int progress) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Загрузка файла")
                .setContentText("Загружено " + progress + "%")
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setProgress(100, progress, false);

        mNotificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    private void showProgressComplete() {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Загрузка завершена")
                .setContentText("Файл успешно загружен")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setProgress(0, 0, false)
                .setAutoCancel(true);

        mNotificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    private void showBigTextNotification() {
        String longText = "Это очень длинный текст уведомления. " +
                "Обычное уведомление показывает только первую строку, " +
                "но если использовать BigTextStyle, можно показать весь текст. " +
                "Пользователь может развернуть уведомление, чтобы увидеть полное содержимое. " +
                "Это полезно для отображения подробных сообщений, логов или ошибок.";

        NotificationCompat.BigTextStyle bigTextStyle = new NotificationCompat.BigTextStyle()
                .bigText(longText)
                .setBigContentTitle("Большое уведомление")
                .setSummaryText("Дополнительная информация");

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Уведомление с большим текстом")
                .setContentText(longText.substring(0, 50) + "...")
                .setStyle(bigTextStyle)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        mNotificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    private void showBigPictureNotification() {
        Bitmap bitmap = BitmapFactory.decodeResource(
                getResources(),
                android.R.drawable.ic_menu_gallery
        );

        NotificationCompat.BigPictureStyle bigPictureStyle = new NotificationCompat.BigPictureStyle()
                .bigPicture(bitmap)
                .setBigContentTitle("Изображение")
                .setSummaryText("Нажмите для просмотра");

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Уведомление с изображением")
                .setContentText("Нажмите для просмотра изображения")
                .setStyle(bigPictureStyle)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        mNotificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    private void startPeriodicAlarm() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
                return;
            }
        }

        // 3600000
        long interval = 10000;
        long triggerAt = System.currentTimeMillis() + interval;

        if (mAlarmManager != null && mAlarmPendingIntent != null) {
            mAlarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    interval,
                    mAlarmPendingIntent
            );
            Toast.makeText(this, "Будильник установлен (каждые 10 сек)", Toast.LENGTH_SHORT).show();
        }
    }

    private void stopPeriodicAlarm() {
        if (mAlarmManager != null && mAlarmPendingIntent != null) {
            mAlarmManager.cancel(mAlarmPendingIntent);
            Toast.makeText(this, "Будильник отменен", Toast.LENGTH_SHORT).show();
        }
    }

    private void showGroupedNotifications() {
        String groupKey = "book_group";

        NotificationCompat.Builder builder1 = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Книга 1")
                .setContentText("Новая книга добавлена")
                .setGroup(groupKey)
                .setAutoCancel(true);

        NotificationCompat.Builder builder2 = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Книга 2")
                .setContentText("Книга обновлена")
                .setGroup(groupKey)
                .setAutoCancel(true);

        NotificationCompat.Builder builder3 = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Книга 3")
                .setContentText("Книга прочитана")
                .setGroup(groupKey)
                .setAutoCancel(true);

        NotificationCompat.Builder summaryBuilder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("BookDepository")
                .setContentText("3 новых события")
                .setStyle(new NotificationCompat.InboxStyle()
                        .addLine("Книга 1: Новая книга добавлена")
                        .addLine("Книга 2: Книга обновлена")
                        .addLine("Книга 3: Книга прочитана")
                        .setSummaryText("3 уведомления"))
                .setGroup(groupKey)
                .setGroupSummary(true)
                .setAutoCancel(true);

        mNotificationManager.notify(2001, builder1.build());
        mNotificationManager.notify(2002, builder2.build());
        mNotificationManager.notify(2003, builder3.build());
        mNotificationManager.notify(2000, summaryBuilder.build());

        Toast.makeText(this, "Группированные уведомления отправлены", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);

        String action = intent.getStringExtra("action");
        if (action != null) {
            if ("OK".equals(action)) {
                Toast.makeText(this, "Выбрано: ОК", Toast.LENGTH_SHORT).show();
            } else if ("CANCEL".equals(action)) {
                Toast.makeText(this, "Выбрано: Отмена", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}