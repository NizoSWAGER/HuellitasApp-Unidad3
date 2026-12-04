
package com.example.huellitasapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class EditarActivity extends AppCompatActivity {

    private EditText etNombre, etEdad, etDescripcion;
    private Spinner spEspecie, spEstado;
    private CheckBox cbVacunado;
    private Button btnGuardar, btnCancelar;

    private FirebaseFirestore db;
    private String mascotaId;

    private final String[] especies = {
            "Perro", "Gato", "Otro"
    };

    private final String[] estados = {
            "Disponible", "En proceso", "Adoptado"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_editar);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(android.R.id.content), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);

                    return insets;
                });

        // Vincular componentes
        etNombre = findViewById(R.id.etNombre);
        etEdad = findViewById(R.id.etEdad);
        etDescripcion = findViewById(R.id.etDescripcion);

        spEspecie = findViewById(R.id.spEspecie);
        spEstado = findViewById(R.id.spEstado);

        cbVacunado = findViewById(R.id.cbVacunado);

        btnGuardar = findViewById(R.id.btnGuardar);
        btnCancelar = findViewById(R.id.btnCancelar);

        // Inicializar Firebase
        db = FirebaseFirestore.getInstance();

        // Recibir ID de la mascota
        mascotaId = getIntent().getStringExtra("mascotaId");

        if (mascotaId == null || mascotaId.isEmpty()) {
            Toast.makeText(this,
                    "No se recibió el ID de la mascota",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }

        configurarSpinners();

        btnGuardar.setEnabled(false);

        cargarMascota();

        btnGuardar.setOnClickListener(v -> actualizarMascota());

        btnCancelar.setOnClickListener(v -> finish());
    }

    private void configurarSpinners() {

        ArrayAdapter<String> adapterEspecie =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_item,
                        especies);

        adapterEspecie.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spEspecie.setAdapter(adapterEspecie);

        ArrayAdapter<String> adapterEstado =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_item,
                        estados);

        adapterEstado.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spEstado.setAdapter(adapterEstado);
    }

    private void cargarMascota() {

        db.collection("mascotas")
                .document(mascotaId)
                .get()
                .addOnSuccessListener(documento -> {

                    if (documento.exists()) {

                        Mascota mascota =
                                documento.toObject(Mascota.class);

                        if (mascota != null) {

                            etNombre.setText(mascota.getNombre());

                            etEdad.setText(
                                    String.valueOf(mascota.getEdad()));

                            etDescripcion.setText(
                                    mascota.getDescripcion());

                            cbVacunado.setChecked(
                                    mascota.isVacunado());

                            seleccionarSpinner(
                                    spEspecie,
                                    especies,
                                    mascota.getEspecie());

                            seleccionarSpinner(
                                    spEstado,
                                    estados,
                                    mascota.getEstado());

                            btnGuardar.setEnabled(true);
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

    private void seleccionarSpinner(Spinner spinner,
                                    String[] opciones,
                                    String valor) {

        for (int i = 0; i < opciones.length; i++) {

            if (opciones[i].equals(valor)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void actualizarMascota() {

        String nombre = etNombre.getText().toString().trim();
        String edadTexto = etEdad.getText().toString().trim();

        String descripcion =
                etDescripcion.getText().toString().trim();

        String especie = spEspecie.getSelectedItem().toString();
        String estado = spEstado.getSelectedItem().toString();

        boolean vacunado = cbVacunado.isChecked();

        // Validar nombre
        if (nombre.isEmpty()) {
            etNombre.setError("Ingresa el nombre");
            etNombre.requestFocus();
            return;
        }

        // Validar edad
        if (edadTexto.isEmpty()) {
            etEdad.setError("Ingresa la edad");
            etEdad.requestFocus();
            return;
        }

        int edad;

        try {
            edad = Integer.parseInt(edadTexto);

            if (edad < 0) {
                etEdad.setError("La edad no puede ser negativa");
                return;
            }

        } catch (NumberFormatException e) {

            etEdad.setError("Ingresa una edad válida");
            return;
        }

        // Validar descripción
        if (descripcion.isEmpty()) {
            etDescripcion.setError("Ingresa una descripción");
            etDescripcion.requestFocus();
            return;
        }

        // Preparar los datos actualizados
        Map<String, Object> datos = new HashMap<>();

        datos.put("nombre", nombre);
        datos.put("especie", especie);
        datos.put("edad", edad);
        datos.put("vacunado", vacunado);
        datos.put("estado", estado);
        datos.put("descripcion", descripcion);

        btnGuardar.setEnabled(false);

        // Actualizar documento existente
        db.collection("mascotas")
                .document(mascotaId)
                .update(datos)
                .addOnSuccessListener(unused -> {

                    Toast.makeText(this,
                            "Mascota actualizada correctamente",
                            Toast.LENGTH_SHORT).show();

                    // Regresar al listado
                    Intent intent = new Intent(
                            EditarActivity.this,
                            ListarActivity.class);

                    intent.addFlags(
                            Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                    Intent.FLAG_ACTIVITY_SINGLE_TOP);

                    startActivity(intent);
                    finish();

                })
                .addOnFailureListener(e -> {

                    btnGuardar.setEnabled(true);

                    Toast.makeText(this,
                            "Error al actualizar: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}
