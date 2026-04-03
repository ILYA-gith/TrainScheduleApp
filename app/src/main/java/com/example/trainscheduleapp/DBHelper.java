package com.example.trainscheduleapp;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {
    public DBHelper(Context context) {
        // Увеличиваем версию до 3, чтобы база пересоздалась с новыми данными
        super(context, "TrainStationDB", null, 3);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Создание таблиц
        db.execSQL("CREATE TABLE Trains (number TEXT PRIMARY KEY, type INTEGER)");
        db.execSQL("CREATE TABLE Stations (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT)");
        db.execSQL("CREATE TABLE Routes (id INTEGER PRIMARY KEY AUTOINCREMENT, train_num TEXT, date TEXT)");
        db.execSQL("CREATE TABLE Schedule (id INTEGER PRIMARY KEY AUTOINCREMENT, station_id INTEGER, " +
                "route_id INTEGER, event_time TEXT, event_type TEXT)");

        // --- 1. Добавляем Поезда ---
        db.execSQL("INSERT INTO Trains VALUES ('701А', 1)"); // Дальний (Сапсан)
        db.execSQL("INSERT INTO Trains VALUES ('722Б', 1)"); // Дальний (Ласточка)
        db.execSQL("INSERT INTO Trains VALUES ('6301', 0)"); // Региональный (Пригородный)
        db.execSQL("INSERT INTO Trains VALUES ('6305', 0)"); // Региональный (Пригородный)

        // --- 2. Добавляем Станции ---
        db.execSQL("INSERT INTO Stations (name) VALUES ('Москва')");          // ID 1
        db.execSQL("INSERT INTO Stations (name) VALUES ('Клин')");            // ID 2
        db.execSQL("INSERT INTO Stations (name) VALUES ('Тверь')");           // ID 3
        db.execSQL("INSERT INTO Stations (name) VALUES ('Санкт-Петербург')"); // ID 4

        // --- 3. Добавляем Рейсы (Routes) ---
        // Поезд 701А на разные даты
        db.execSQL("INSERT INTO Routes (train_num, date) VALUES ('701А', '2026-05-15')"); // ID 1
        db.execSQL("INSERT INTO Routes (train_num, date) VALUES ('701А', '2026-05-20')"); // ID 2
        db.execSQL("INSERT INTO Routes (train_num, date) VALUES ('701А', '2026-05-25')"); // ID 3

        // Другие поезда
        db.execSQL("INSERT INTO Routes (train_num, date) VALUES ('6301', '2026-05-20')"); // ID 4
        db.execSQL("INSERT INTO Routes (train_num, date) VALUES ('722Б', '2026-05-22')"); // ID 5

        // --- 4. Добавляем Расписание (Schedule) ---

        // МАРШРУТ РЕЙСА №1 (Поезд 701А, 15 мая)
        db.execSQL("INSERT INTO Schedule (station_id, route_id, event_time, event_type) VALUES (1, 1, '10:00', 'Отправление')"); // Москва
        db.execSQL("INSERT INTO Schedule (station_id, route_id, event_time, event_type) VALUES (2, 1, '11:05', 'Прибытие')");    // Клин
        db.execSQL("INSERT INTO Schedule (station_id, route_id, event_time, event_type) VALUES (2, 1, '11:07', 'Отправление')");
        db.execSQL("INSERT INTO Schedule (station_id, route_id, event_time, event_type) VALUES (3, 1, '11:45', 'Прибытие')");    // Тверь
        db.execSQL("INSERT INTO Schedule (station_id, route_id, event_time, event_type) VALUES (4, 1, '14:20', 'Прибытие')");    // Питер

        // МАРШРУТ РЕЙСА №4 (Электричка 6301, 20 мая)
        db.execSQL("INSERT INTO Schedule (station_id, route_id, event_time, event_type) VALUES (1, 4, '08:15', 'Отправление')"); // Москва
        db.execSQL("INSERT INTO Schedule (station_id, route_id, event_time, event_type) VALUES (2, 4, '09:40', 'Прибытие')");    // Клин

        // МАРШРУТ РЕЙСА №2 (Поезд 701А, 20 мая - для проверки запроса "на дату")
        db.execSQL("INSERT INTO Schedule (station_id, route_id, event_time, event_type) VALUES (1, 2, '13:00', 'Отправление')"); // Москва
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS Schedule");
        db.execSQL("DROP TABLE IF EXISTS Routes");
        db.execSQL("DROP TABLE IF EXISTS Stations");
        db.execSQL("DROP TABLE IF EXISTS Trains");
        onCreate(db);
    }
}