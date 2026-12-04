package com.example.huellitasapp;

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

public class AgregarActivity extends AppCompatActivity {

    private EditText etNombre, etEdad, etDescripcion;
    private Spinner spEspecie, spEstado;
    private CheckBox cbVacunado;
    private Button btnGuardar, btnCancelar;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_agregar);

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

        configurarSpinners();

        btnGuardar.setOnClickListener(v -> guardarMascota());

        btnCancelar.setOnClickListener(v -> finish());
    }

    private void configurarSpinners() {

        String[] especies = {"Perro", "Gato", "Otro"};

        ArrayAdapter<String> adapterEspecie =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_item,
                        especies);

        adapterEspecie.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spEspecie.setAdapter(adapterEspecie);

        String[] estados = {
                "Disponible", "En proceso", "Adoptado"
        };

        ArrayAdapter<String> adapterEstado =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_item,
                        estados);

        adapterEstado.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spEstado.setAdapter(adapterEstado);
    }

    private void guardarMascota() {

        String nombre = etNombre.getText().toString().trim();
        String edadTexto = etEdad.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();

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

        // Crear objeto Mascota
        Mascota mascota = new Mascota(
                nombre,
                especie,
                edad,
                vacunado,
                estado,
                descripcion
        );

        // Evitar registros duplicados por doble clic
        btnGuardar.setEnabled(false);

        // Guardar en Firebase Firestore
        db.collection("mascotas")
                .add(mascota)
                .addOnSuccessListener(documentReference -> {

                    Toast.makeText(this,
                            "Mascota registrada correctamente",
                            Toast.LENGTH_SHORT).show();

                    finish();

                })
                .addOnFailureListener(e -> {

                    btnGuardar.setEnabled(true);

                    Toast.makeText(this,
                            "Error al guardar: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}
