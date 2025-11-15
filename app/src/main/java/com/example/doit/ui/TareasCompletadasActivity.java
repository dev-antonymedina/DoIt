package com.example.doit.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.doit.R;
import com.example.doit.adapters.TareaAdapter;
import com.example.doit.dao.TareaDao;
import com.example.doit.models.Tarea;
import com.example.doit.utils.TareaDB;

import java.util.List;

public class TareasCompletadasActivity extends AppCompatActivity implements TareaAdapter.OnTareaListener {

    private RecyclerView recyclerView;
    private TareaAdapter adapter;
    private List<Tarea> tareas;
    private TareaDao tareaDao;
    private Button btnEliminarTodas, btnAtras;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tareas_completadas);

        recyclerView = findViewById(R.id.recyclerTareasCompletadas);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        btnEliminarTodas = findViewById(R.id.btnEliminarTodas);
        btnAtras = findViewById(R.id.btnAtras);

        // 🔹 Inicializar DAO y cargar tareas
        tareaDao = TareaDB.getInstance(this).tareaDao();
        cargarTareasCompletadas();

        // 🔹 Eliminar todas las tareas completadas
        btnEliminarTodas.setOnClickListener(v -> {
            for (Tarea t : tareas) {
                tareaDao.eliminar(t);
            }
            Toast.makeText(this, "Todas las tareas eliminadas 🗑️", Toast.LENGTH_SHORT).show();
            cargarTareasCompletadas();
        });

        // 🔹 Botón atrás
        btnAtras.setOnClickListener(v -> finish());
    }

    private void cargarTareasCompletadas() {
        tareas = tareaDao.obtenerTareasCompletadas();
        adapter = new TareaAdapter(this, tareas, this);
        recyclerView.setAdapter(adapter);
    }

    private void recargarLista() {
        tareas = tareaDao.obtenerTareasCompletadas();
        adapter.setListaTareas(tareas);
    }

    @Override
    public void onTareaChecked(Tarea tarea, boolean isChecked) {
        tarea.setCompletada(isChecked);
        tareaDao.actualizar(tarea);

        if (!isChecked) {
            Toast.makeText(this, "Tarea marcada como pendiente ✅", Toast.LENGTH_SHORT).show();
            finish(); // Regresa al HomeActivity
        } else {
            // Solo refresca la lista si sigue completada
            recargarLista();
        }
    }

    @Override
    public void onTareaClick(Tarea tarea) {
        // No permitimos editar aquí
        Toast.makeText(this, "Tarea completada", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onEditar(Tarea tarea) {
        // No implementado
        Toast.makeText(this, "Tarea completada, no se puede editar. ✖️", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onEliminar(Tarea tarea) {
        tareaDao.eliminar(tarea);
        Toast.makeText(this, "Tarea eliminada 🗑️", Toast.LENGTH_SHORT).show();
        recargarLista();
    }
}
