package com.example.conexionrealtimedatabase;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class BuscaActivity extends AppCompatActivity {

    String nuhsa;
    EditText etNombre, etApellidos, etGrupo;
    Button btnActualizar;

    FirebaseDatabase database;
    DatabaseReference puntoAcceso;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_busca);

        // *** Recuperar NUHSA de la activity anterior ***
        nuhsa = getIntent().getStringExtra(Constantes.nuhsa);

        // *** Vistas editables ***
        etNombre = findViewById(R.id.etNombre);
        etApellidos = findViewById(R.id.etApellidos);
        etGrupo = findViewById(R.id.etGrupo);
        btnActualizar = findViewById(R.id.btnActualizar);

        // *** Firebase ***
        database = FirebaseDatabase.getInstance();
        puntoAcceso = database.getReference("Pacientes").child(nuhsa);

        // *** Obtener datos actuales del paciente ***
        puntoAcceso.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {

                if(snapshot.getValue() != null){

                    Paciente p = snapshot.getValue(Paciente.class);

                    etNombre.setText(p.getNombre());
                    etApellidos.setText(p.getApellidos());
                    etGrupo.setText(p.getGrupoSanguineo());

                } else {
                    Toast.makeText(BuscaActivity.this, "Paciente no encontrado", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {}
        });

        // *** Botón actualizar ***
        btnActualizar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String nuevoNombre = etNombre.getText().toString();
                String nuevosApellidos = etApellidos.getText().toString();
                String nuevoGrupo = etGrupo.getText().toString();

                Paciente actualizado = new Paciente(
                        nuevoNombre,
                        nuevosApellidos,
                        nuevoGrupo,
                        nuhsa
                );

                // *** Guardar actualización en "Pacientes" ***
                puntoAcceso.setValue(actualizado);

                // *** Actualizar también en el nodo de grupo sanguíneo ***
                actualizarEnGrupos(nuhsa, nuevoGrupo, actualizado);

                Toast.makeText(BuscaActivity.this, "Paciente actualizado", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // *** Actualiza la entrada dentro del grupo sanguíneo correcto ***
    private void actualizarEnGrupos(String nuhsa, String nuevoGrupo, Paciente pActualizado){

        DatabaseReference raiz = FirebaseDatabase.getInstance().getReference();

        // 1. Eliminar en grupos anteriores
        for(String grupo : Constantes.grupo){
            raiz.child(grupo).child(nuhsa).removeValue();
        }

        // 2. Crear en el nuevo grupo
        raiz.child(nuevoGrupo).child(nuhsa).setValue(pActualizado);
    }
}
