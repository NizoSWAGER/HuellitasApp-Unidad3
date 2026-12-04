
package com.example.huellitasapp;
import android.content.Intent;
import android.os.Bundle;
import android.graphics.Color;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;

public class verActivity extends AppCompatActivity {

    private TextView tvDetalleIcono;
    private TextView tvDetalleNombre;
    private TextView tvDetalleEspecie;
    private TextView tvDetalleEdad;
    private TextView tvDetalleVacunado;
    private TextView tvDetalleEstado;
    private TextView tvDetalleDescripcion;

    private Button btnEditar, btnEliminar, btnVolver;

    private FirebaseFirestore db;
    private String mascotaId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ver);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(android.R.id.content), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);

                    return insets;
                });

        // Vincular componentes
        tvDetalleIcono = findViewById(R.id.tvDetalleIcono);
        tvDetalleNombre = findViewById(R.id.tvDetalleNombre);
        tvDetalleEspecie = findViewById(R.id.tvDetalleEspecie);
        tvDetalleEdad = findViewById(R.id.tvDetalleEdad);
        tvDetalleVacunado = findViewById(R.id.tvDetalleVacunado);
        tvDetalleEstado = findViewById(R.id.tvDetalleEstado);
        tvDetalleDescripcion = findViewById(R.id.tvDetalleDescripcion);

        btnEditar = findViewById(R.id.btnEditar);
        btnEliminar = findViewById(R.id.btnEliminar);
        btnVolver = findViewById(R.id.btnVolver);

        // Inicializar Firebase
        db = FirebaseFirestore.getInstance();

        // Recibir ID mediante Intent
        mascotaId = getIntent().getStringExtra("mascotaId");

        if (mascotaId == null || mascotaId.isEmpty()) {
            Toast.makeText(this,
                    "No se recibió el ID de la mascota",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }

        btnEditar.setOnClickListener(v -> {

            Intent intent = new Intent(
                    verActivity.this,
                    EditarActivity.class);

            intent.putExtra("mascotaId", mascotaId);

            startActivity(intent);
        });

        btnEliminar.setOnClickListener(v -> confirmarEliminacion());

        btnVolver.setOnClickListener(v -> finish());
    }

    @Override
    protected void onStart() {
        super.onStart();

        if (mascotaId != null && !mascotaId.isEmpty()) {
            cargarMascota();
        }
    }

    private void cargarMascota() {

        btnEditar.setEnabled(false);
        btnEliminar.setEnabled(false);

        db.collection("mascotas")
                .document(mascotaId)
                .get()
                .addOnSuccessListener(documento -> {

                    if (documento.exists()) {

                        Mascota mascota =
                                documento.toObject(Mascota.class);

                        if (mascota != null) {
                            mascota.setId(documento.getId());
                            mostrarMascota(mascota);

                            btnEditar.setEnabled(true);
                            btnEliminar.setEnabled(true);
                        }

                    } else {

                        Toast.makeText(this,
                                "La mascota no existe",
                                Toast.LENGTH_SHORT).show();

                        finish();
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(this,
                            "Error al cargar: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void mostrarMascota(Mascota mascota) {

        tvDetalleNombre.setText(mascota.getNombre());

        tvDetalleEspecie.setText(
                "Especie: " + mascota.getEspecie());

        tvDetalleEdad.setText(
                "Edad: " + mascota.getEdad() + " años");

        tvDetalleVacunado.setText(
                "Vacunado: " +
                        (mascota.isVacunado() ? "Sí" : "No"));

        tvDetalleEstado.setText(
                "Estado: " + mascota.getEstado());

        tvDetalleDescripcion.setText(
                mascota.getDescripcion());

        // Icono según especie
        if ("Perro".equals(mascota.getEspecie())) {
            tvDetalleIcono.setText("🐶");

        } else if ("Gato".equals(mascota.getEspecie())) {
            tvDetalleIcono.setText("🐱");

        } else {
            tvDetalleIcono.setText("🐾");
        }

        // Color según estado
        if ("Disponible".equals(mascota.getEstado())) {

            tvDetalleEstado.setTextColor(
                    Color.parseColor("#287A59"));

        } else if ("En proceso".equals(mascota.getEstado())) {

            tvDetalleEstado.setTextColor(
                    Color.parseColor("#B47C22"));

        } else if ("Adoptado".equals(mascota.getEstado())) {

            tvDetalleEstado.setTextColor(
                    Color.parseColor("#5276A5"));

        } else {
            tvDetalleEstado.setTextColor(Color.GRAY);
        }
    }

    private void confirmarEliminacion() {

        new AlertDialog.Builder(this)
                .setTitle("Eliminar mascota")
                .setMessage("¿Estás seguro de que deseas eliminar a "
                        + tvDetalleNombre.getText().toString()
                        + "? Esta acción no se puede deshacer.")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    eliminarMascota();
                })
                .setNegativeButton("Cancelar", (dialog, which) -> {
                    dialog.dismiss();
                })
                .show();
    }

    private void eliminarMascota() {

        btnEliminar.setEnabled(false);
        btnEditar.setEnabled(false);

        db.collection("mascotas")
                .document(mascotaId)
                .delete()
                .addOnSuccessListener(unused -> {

                    Toast.makeText(this,
                            "Mascota eliminada correctamente",
                            Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(
                            verActivity.this,
                            ListarActivity.class);

                    intent.addFlags(
                            Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                    Intent.FLAG_ACTIVITY_SINGLE_TOP);

                    startActivity(intent);
                    finish();

                })
                .addOnFailureListener(e -> {

                    btnEliminar.setEnabled(true);
                    btnEditar.setEnabled(true);

                    Toast.makeText(this,
                            "Error al eliminar: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

}
