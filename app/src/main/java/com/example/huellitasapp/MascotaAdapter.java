package com.example.huellitasapp;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MascotaAdapter extends
        RecyclerView.Adapter<MascotaAdapter.MascotaViewHolder> {

    private final List<Mascota> mascotas;
    private final OnMascotaClickListener listener;

    public interface OnMascotaClickListener {
        void onMascotaClick(Mascota mascota);
    }

    public MascotaAdapter(List<Mascota> mascotas,
                          OnMascotaClickListener listener) {
        this.mascotas = mascotas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MascotaViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_mascota, parent, false);

        return new MascotaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull MascotaViewHolder holder, int position) {

        Mascota mascota = mascotas.get(position);

        holder.tvNombre.setText(mascota.getNombre());

        holder.tvEspecieEdad.setText(
                mascota.getEspecie() + " - "
                        + mascota.getEdad() + " años");

        holder.tvVacunado.setText(
                "Vacunado: " +
                        (mascota.isVacunado() ? "Sí" : "No"));

        holder.tvEstado.setText(mascota.getEstado());

        // Icono según la especie
        if ("Perro".equals(mascota.getEspecie())) {
            holder.tvIcono.setText("🐶");
        } else if ("Gato".equals(mascota.getEspecie())) {
            holder.tvIcono.setText("🐱");
        } else {
            holder.tvIcono.setText("🐾");
        }

        // Color según el estado de adopción
        if ("Disponible".equals(mascota.getEstado())) {
            holder.tvEstado.setTextColor(
                    Color.parseColor("#287A59"));

        } else if ("En proceso".equals(mascota.getEstado())) {
            holder.tvEstado.setTextColor(
                    Color.parseColor("#B47C22"));

        } else if ("Adoptado".equals(mascota.getEstado())) {
            holder.tvEstado.setTextColor(
                    Color.parseColor("#5276A5"));

        } else {
            holder.tvEstado.setTextColor(Color.GRAY);
        }

        // Evento al seleccionar una mascota
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMascotaClick(mascota);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mascotas.size();
    }

    public static class MascotaViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvIcono;
        TextView tvNombre;
        TextView tvEspecieEdad;
        TextView tvVacunado;
        TextView tvEstado;

        public MascotaViewHolder(@NonNull View itemView) {
            super(itemView);

            tvIcono = itemView.findViewById(R.id.tvIcono);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvEspecieEdad = itemView.findViewById(R.id.tvEspecieEdad);
            tvVacunado = itemView.findViewById(R.id.tvVacunado);
            tvEstado = itemView.findViewById(R.id.tvEstado);
        }
    }
}
