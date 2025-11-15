package com.example.doit.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.doit.models.Tarea;

import java.util.List;

@Dao
public interface TareaDao {

    // 🔹 Obtener todas las tareas pendientes (no completadas)
    @Query("SELECT * FROM tareas WHERE completada = 0 ORDER BY fechaHora ASC")
    List<Tarea> obtenerPendientes();

    // 🔹 Obtener todas las tareas completadas
    @Query("SELECT * FROM tareas WHERE completada = 1 ORDER BY fechaHora DESC")
    List<Tarea> obtenerTareasCompletadas();

    // 🔹 Insertar una nueva tarea
    @Insert
    void insertar(Tarea tarea);

    // 🔹 Actualizar una tarea existente
    @Update
    void actualizar(Tarea tarea);

    // 🔹 Eliminar una tarea
    @Delete
    void eliminar(Tarea tarea);

    // 🔹 Obtener una tarea por su ID
    @Query("SELECT * FROM tareas WHERE id = :id LIMIT 1")
    Tarea obtenerPorId(int id);
}
