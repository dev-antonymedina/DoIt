package com.example.doit.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.doit.R;
import com.example.doit.adapters.TareaAdapter;
import com.example.doit.dao.TareaDao;
import com.example.doit.models.Tarea;
import com.example.doit.utils.TareaDB;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class HomeActivity extends AppCompatActivity implements TareaAdapter.OnTareaListener {

    private RecyclerView recyclerView;
    private TareaAdapter adapter;
    private List<Tarea> listaTareas;
    private TareaDao tareaDao;
    private FloatingActionButton fabAgregar;
    private Button btnTareasCompletadas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        recyclerView = findViewById(R.id.recyclerTareas);
        fabAgregar = findViewById(R.id.fabAgregarTarea);
        btnTareasCompletadas = findViewById(R.id.btnTareasCompletadas);

        tareaDao = TareaDB.getInstance(this).tareaDao();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        cargarTareasPendientes();

        fabAgregar.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, TareaActivity.class);
            startActivityForResult(intent, 1);
        });

        btnTareasCompletadas.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, TareasCompletadasActivity.class);
            startActivity(intent);
        });
    }

    private void cargarTareasPendientes() {
        listaTareas = tareaDao.obtenerPendientes();
        adapter = new TareaAdapter(this, listaTareas, this);
        recyclerView.setAdapter(adapter);
    }

    @Override
    public void onTareaChecked(Tarea tarea, boolean isChecked) {
        tarea.setCompletada(isChecked);
        tareaDao.actualizar(tarea);

        if (isChecked) {
            Toast.makeText(this, "Tarea completada ✅", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Tarea marcada como pendiente ⏳", Toast.LENGTH_SHORT).show();
        }
        cargarTareasPendientes();
    }

    @Override
    public void onTareaClick(Tarea tarea) {
        // Al hacer clic en una tarea, abrir para editar
        Intent intent = new Intent(HomeActivity.this, TareaActivity.class);
        intent.putExtra("tarea_id", tarea.getId());
        startActivityForResult(intent, 1);
    }

    @Override
    public void onEditar(Tarea tarea) {
        Intent intent = new Intent(HomeActivity.this, TareaActivity.class);
        intent.putExtra("tarea_id", tarea.getId());
        startActivityForResult(intent, 1);
    }

    @Override
    public void onEliminar(Tarea tarea) {
        tareaDao.eliminar(tarea);
        Toast.makeText(this, "Tarea eliminada 🗑️", Toast.LENGTH_SHORT).show();
        cargarTareasPendientes();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1) {
            cargarTareasPendientes();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarTareasPendientes();
    }

}
