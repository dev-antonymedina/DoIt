package com.example.doit.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.doit.R;
import com.example.doit.models.Tarea;
import com.example.doit.utils.TareaDB;

import java.util.Calendar;
import java.util.Date;

public class TareaActivity extends AppCompatActivity {

    private EditText edtTitulo, edtDescripcion;
    private TextView txtFecha, txtHora;
    private Button btnGuardar, btnnAtras;

    private Date fechaSeleccionada, horaSeleccionada;
    private Tarea tareaActual; // Para edición

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tarea);

        edtTitulo = findViewById(R.id.edtTitulo);
        edtDescripcion = findViewById(R.id.edtDescripcion);
        txtFecha = findViewById(R.id.txtFecha);
        txtHora = findViewById(R.id.txtHora);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnnAtras = findViewById(R.id.btnnAtras);

        // ✅ Botón Atrás
        btnnAtras.setOnClickListener(v -> finish());

        // 🔹 Selección de fecha y hora
        txtFecha.setOnClickListener(v -> seleccionarFecha());
        txtHora.setOnClickListener(v -> seleccionarHora());

        // 🔹 Revisar si estamos editando
        int tareaId = getIntent().getIntExtra("tarea_id", -1);
        if (tareaId != -1) {
            tareaActual = TareaDB.getInstance(this).tareaDao().obtenerPorId(tareaId);
            if (tareaActual != null) {
                edtTitulo.setText(tareaActual.getTitulo());
                edtDescripcion.setText(tareaActual.getDescripcion());

                if (tareaActual.getFechaHora() > 0) {
                    Calendar cal = Calendar.getInstance();
                    cal.setTimeInMillis(tareaActual.getFechaHora());
                    fechaSeleccionada = cal.getTime();
                    horaSeleccionada = cal.getTime();
                    txtFecha.setText(String.format("%02d/%02d/%04d",
                            cal.get(Calendar.DAY_OF_MONTH),
                            cal.get(Calendar.MONTH) + 1,
                            cal.get(Calendar.YEAR)));
                    txtHora.setText(String.format("%02d:%02d",
                            cal.get(Calendar.HOUR_OF_DAY),
                            cal.get(Calendar.MINUTE)));
                }
            }
        }

        // 🔹 Guardar tarea
        btnGuardar.setOnClickListener(v -> guardarTarea());
    }

    private void seleccionarFecha() {
        Calendar c = Calendar.getInstance();
        new android.app.DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            c.set(year, month, dayOfMonth);
            fechaSeleccionada = c.getTime();
            txtFecha.setText(dayOfMonth + "/" + (month + 1) + "/" + year);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void seleccionarHora() {
        Calendar c = Calendar.getInstance();
        new android.app.TimePickerDialog(this, (view, hour, minute) -> {
            c.set(Calendar.HOUR_OF_DAY, hour);
            c.set(Calendar.MINUTE, minute);
            horaSeleccionada = c.getTime();
            txtHora.setText(String.format("%02d:%02d", hour, minute));
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
    }

    private void guardarTarea() {
        String titulo = edtTitulo.getText().toString().trim();
        String descripcion = edtDescripcion.getText().toString().trim();

        if (titulo.isEmpty()) {
            edtTitulo.setError("Ingresa un título");
            return;
        }

        // 🔹 Combinar fecha y hora
        Calendar calendar = Calendar.getInstance();
        if (fechaSeleccionada != null) calendar.setTime(fechaSeleccionada);
        if (horaSeleccionada != null) {
            Calendar horaCal = Calendar.getInstance();
            horaCal.setTime(horaSeleccionada);
            calendar.set(Calendar.HOUR_OF_DAY, horaCal.get(Calendar.HOUR_OF_DAY));
            calendar.set(Calendar.MINUTE, horaCal.get(Calendar.MINUTE));
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
        } else if (fechaSeleccionada != null) {
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
        }

        long fechaYHoraMillis = (fechaSeleccionada != null || horaSeleccionada != null)
                ? calendar.getTimeInMillis() : 0;

        if (tareaActual != null) {
            // 🔹 Actualizar tarea existente
            tareaActual.setTitulo(titulo);
            tareaActual.setDescripcion(descripcion);
            tareaActual.setFechaHora(fechaYHoraMillis);
            TareaDB.getInstance(this).tareaDao().actualizar(tareaActual);
        } else {
            // 🔹 Crear nueva tarea
            Tarea nueva = new Tarea(titulo, descripcion, fechaYHoraMillis, false);
            TareaDB.getInstance(this).tareaDao().insertar(nueva);
        }

        finish();
    }
}
