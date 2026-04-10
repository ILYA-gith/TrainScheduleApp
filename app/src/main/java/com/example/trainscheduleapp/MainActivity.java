package com.example.trainscheduleapp;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    DBHelper dbHelper;
    ArrayList<TrainInfo> dataList = new ArrayList<>();
    TrainAdapter adapter;
    ListView listView;

    EditText editStation, editDateA, editRouteID, editTrainNum, editDateStart, editDateEnd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);
        listView = findViewById(R.id.listView);
        adapter = new TrainAdapter(this, dataList);
        listView.setAdapter(adapter);

        editStation = findViewById(R.id.editStation);
        editDateA = findViewById(R.id.editDateA);
        editRouteID = findViewById(R.id.editRouteID);
        editTrainNum = findViewById(R.id.editTrainNum);
        editDateStart = findViewById(R.id.editDateStart);
        editDateEnd = findViewById(R.id.editDateEnd);

        findViewById(R.id.btnA).setOnClickListener(v -> runQueryA());
        findViewById(R.id.btnB).setOnClickListener(v -> runQueryB());
        findViewById(R.id.btnC).setOnClickListener(v -> runQueryC());
    }

    // а) Все поезда для станции на дату
    private void runQueryA() {
        dataList.clear();
        String station = editStation.getText().toString().trim();
        String date = editDateA.getText().toString().trim();

        if (station.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Заполните станцию и дату!", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT T.number, S.event_time, T.type FROM Trains T " +
                "JOIN Routes R ON T.number = R.train_num " +
                "JOIN Schedule S ON R.id = S.route_id " +
                "JOIN Stations ST ON S.station_id = ST.id " +
                "WHERE ST.name = ? AND R.date = ?";

        Cursor c = db.rawQuery(sql, new String[]{station, date});

        // ПРОВЕРКА И УВЕДОМЛЕНИЕ
        if (c != null && c.moveToFirst()) {
            scheduleNotification(c.getString(0), 10000); // Берем номер поезда
            c.moveToPosition(-1);
        }

        fillData(c, "Поезд ", "Время: ");
    }

    // б) Расписание для рейса (остановки) - ТУТ ТЕПЕРЬ ТОЖЕ ЕСТЬ УВЕДОМЛЕНИЕ
    private void runQueryB() {
        dataList.clear();
        String routeID = editRouteID.getText().toString().trim();

        if (routeID.isEmpty()) {
            Toast.makeText(this, "Введите ID рейса!", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT ST.name, S.event_time || ' (' || S.event_type || ')', T.type FROM Schedule S " +
                "JOIN Stations ST ON S.station_id = ST.id " +
                "JOIN Routes R ON S.route_id = R.id " +
                "JOIN Trains T ON R.train_num = T.number " +
                "WHERE R.id = ?";

        Cursor c = db.rawQuery(sql, new String[]{routeID});

        // ДОБАВЛЕНО: Уведомление для Запроса Б
        if (c != null && c.moveToFirst()) {
            // Передаем название первой станции маршрута в уведомление
            scheduleNotification("Рейс ID " + routeID + " (" + c.getString(0) + ")", 10000);
            c.moveToPosition(-1);
        }

        fillData(c, "", "");
    }

    private void runQueryC() {
        dataList.clear();
        String trainNum = editTrainNum.getText().toString().trim();
        String start = editDateStart.getText().toString().trim();
        String end = editDateEnd.getText().toString().trim();

        if (trainNum.isEmpty() || start.isEmpty() || end.isEmpty()) {
            Toast.makeText(this, "Заполните все поля!", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT R.date, R.train_num, T.type FROM Routes R " +
                "JOIN Trains T ON R.train_num = T.number " +
                "WHERE R.train_num = ? AND R.date BETWEEN ? AND ? ORDER BY R.date ASC";

        Cursor c = db.rawQuery(sql, new String[]{trainNum, start, end});
        fillData(c, "Дата: ", "Поезд: ");
    }

    private void fillData(Cursor c, String prefix1, String prefix2) {
        if (c != null && c.getCount() > 0) {
            while (c.moveToNext()) {
                dataList.add(new TrainInfo(prefix1 + c.getString(0), prefix2 + c.getString(1), c.getInt(2)));
            }
        } else {
            Toast.makeText(this, "Данные не найдены", Toast.LENGTH_SHORT).show();
        }
        adapter.notifyDataSetChanged();
        if (c != null) c.close();
    }

    private void scheduleNotification(String trainDetails, long delayMillis) {
        try {
            Intent intent = new Intent(this, NotificationReceiver.class);
            intent.putExtra("train_msg", "Напоминание: " + trainDetails);

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            long triggerTime = System.currentTimeMillis() + delayMillis;

            if (alarmManager != null) {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                Toast.makeText(this, "Напоминание установлено на 10 сек!", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}