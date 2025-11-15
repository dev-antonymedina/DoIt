package com.example.doit.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.doit.R;
import com.example.doit.models.Tarea;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TareaAdapter extends RecyclerView.Adapter<TareaAdapter.TareaViewHolder> {

    private final Context context;
    private List<Tarea> listaTareas;
    private final OnTareaListener listener;

    // 🔹 Interfaz para manejar eventos
    public interface OnTareaListener {
        void onTareaChecked(Tarea tarea, boolean isChecked);
        void onTareaClick(Tarea tarea);
        void onEditar(Tarea tarea);
        void onEliminar(Tarea tarea);
    }

    public TareaAdapter(Context context, List<Tarea> listaTareas, OnTareaListener listener) {
        this.context = context;
        this.listaTareas = listaTareas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TareaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_tarea, parent, false);
        return new TareaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TareaViewHolder holder, int position) {
        Tarea tarea = listaTareas.get(position);
        holder.bind(tarea, listener);
    }

    @Override
    public int getItemCount() {
        return listaTareas != null ? listaTareas.size() : 0;
    }

    // 🔹 Metodo para actualizar la lista
    public void setListaTareas(List<Tarea> nuevasTareas) {
        this.listaTareas = nuevasTareas;
        notifyDataSetChanged();
    }

    // 🔹 ViewHolder
    public static class TareaViewHolder extends RecyclerView.ViewHolder {
        private final TextView txtTitulo, txtFecha;
        private final CheckBox checkBox;
        private final Button btnEditar, btnEliminar;

        public TareaViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitulo = itemView.findViewById(R.id.txtTituloTarea);
            txtFecha = itemView.findViewById(R.id.txtFechaTarea);
            checkBox = itemView.findViewById(R.id.chkCompletada);
            btnEditar = itemView.findViewById(R.id.btnEditar);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
        }

        public void bind(Tarea tarea, OnTareaListener listener) {
            txtTitulo.setText(tarea.getTitulo());
            txtFecha.setText(tarea.getFechaHora() > 0
                    ? convertirFecha(tarea.getFechaHora())
                    : "Sin fecha asignada");

            // 🔹 CheckBox
            checkBox.setOnCheckedChangeListener(null);
            checkBox.setChecked(tarea.isCompletada());
            checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                tarea.setCompletada(isChecked);
                if (listener != null) listener.onTareaChecked(tarea, isChecked);
            });

            // 🔹 Click sobre el item
            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onTareaClick(tarea);
            });

            // 🔹 Botones Editar / Eliminar
            btnEditar.setOnClickListener(v -> {
                if (listener != null) listener.onEditar(tarea);
            });

            btnEliminar.setOnClickListener(v -> {
                if (listener != null) listener.onEliminar(tarea);
            });
        }

        // 🔹 Conversión de milisegundos a formato legible
        private String convertirFecha(long millis) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            return sdf.format(new Date(millis));
        }
    }
}
