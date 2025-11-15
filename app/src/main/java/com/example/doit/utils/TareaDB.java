package com.example.doit.utils;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.doit.dao.TareaDao;
import com.example.doit.models.Tarea;

@Database(entities = {Tarea.class}, version = 1, exportSchema = false)
public abstract class TareaDB extends RoomDatabase {

    private static TareaDB instancia;

    public abstract TareaDao tareaDao();

    // 🔹 Singleton para evitar múltiples instancias de la base de datos
    public static synchronized TareaDB getInstance(Context context) {
        if (instancia == null) {
            instancia = Room.databaseBuilder(
                            context.getApplicationContext(),
                            TareaDB.class,
                            "tareas_db"
                    )
                    .fallbackToDestructiveMigration() // elimina y recrea si hay cambios de versión
                    .allowMainThreadQueries() // 🔸 Solo para pruebas o apps pequeñas
                    .build();
        }
        return instancia;
    }
}
