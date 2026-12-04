package com.example.huellitasapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import android.content.Intent;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;

public class ListarActivity extends AppCompatActivity {

    private RecyclerView rvMascotas;
    private Button btnAgregar;

    private ArrayList<Mascota> listaMascotas;
    private MascotaAdapter adapter;

    private FirebaseFirestore db;
    private ListenerRegistration listener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_listar);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(android.R.id.content), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);

                    return insets;
                });

        // Vincular componentes
        rvMascotas = findViewById(R.id.rvMascotas);
        btnAgregar = findViewById(R.id.btnAgregar);

        // Inicializar Firebase
        db = FirebaseFirestore.getInstance();

        // Configurar RecyclerView
        listaMascotas = new ArrayList<>();

        rvMascotas.setLayoutManager(
                new LinearLayoutManager(this));

        adapter = new MascotaAdapter(listaMascotas, mascota -> {

            Intent intent = new Intent(
                    ListarActivity.this,
                    verActivity.class
            );

            intent.putExtra("mascotaId", mascota.getId());

            startActivity(intent);
        });

        rvMascotas.setAdapter(adapter);

        btnAgregar.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ListarActivity.this,
                    AgregarActivity.class
            );

            startActivity(intent);
        });
    }

    private void cargarMascotas() {

        listener = db.collection("mascotas")
                .orderBy("nombre")
                .addSnapshotListener((snapshots, error) -> {

                    if (error != null) {
                        Toast.makeText(this,
                                "Error: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    listaMascotas.clear();

                    if (snapshots != null) {

                        for (DocumentSnapshot documento :
                                snapshots.getDocuments()) {

                            Mascota mascota =
                                    documento.toObject(Mascota.class);

                            if (mascota != null) {
                                mascota.setId(documento.getId());
                                listaMascotas.add(mascota);
                            }
                        }
                    }

                    adapter.notifyDataSetChanged();
                });
    }

    @Override
    protected void onStart() {
        super.onStart();
        cargarMascotas();
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (listener != null) {
            listener.remove();
            listener = null;
        }
    }
}
