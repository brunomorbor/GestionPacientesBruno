package com.example.conexionrealtimedatabase;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class ListadoActivity extends AppCompatActivity {

    ListView lvListado;

    FirebaseDatabase database;
    DatabaseReference puntoAcceso;

    ArrayList<String> listado = new ArrayList<>();
    ArrayList<String> listadoNuhsa = new ArrayList<>(); // Guardar NUHSAs reales
    ArrayAdapter<String> adaptador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listado);

        lvListado = findViewById(R.id.lvListado);

        adaptador = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listado);
        lvListado.setAdapter(adaptador);

        database = FirebaseDatabase.getInstance();
        puntoAcceso = database.getReference("Pacientes");

        // *** Cargar el listado ***
        puntoAcceso.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {

                listado.clear();
                listadoNuhsa.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    Paciente p = ds.getValue(Paciente.class);

                    if (p != null) {
                        listado.add(p.getNombre() + " " + p.getApellidos() + " – " + p.getNuhsa());
                        listadoNuhsa.add(p.getNuhsa());
                    }
                }

                adaptador.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {}
        });

        // *** Eliminar al tocar un elemento ***
        lvListado.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                String nuhsaSeleccionado = listadoNuhsa.get(position);

                // Popup de confirmación
                new AlertDialog.Builder(ListadoActivity.this)
                        .setTitle("Eliminar paciente")
                        .setMessage("¿Desea eliminar el paciente con NUHSA: " + nuhsaSeleccionado + "?")
                        .setPositiveButton("Sí", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {

                                // Eliminar del nodo Pacientes
                                puntoAcceso.child(nuhsaSeleccionado).removeValue();

                                // También eliminar de su grupo sanguíneo
                                eliminarDeGrupoSanguineo(nuhsaSeleccionado);

                            }
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            }
        });
    }

    // *** Comentario: eliminar también del grupo sanguíneo ***
    private void eliminarDeGrupoSanguineo(String nuhsa) {

        DatabaseReference raiz = FirebaseDatabase.getInstance().getReference();

        // Buscar entre grupos (A+, A-, B+, B-, etc)
        for (String grupo : Constantes.grupo) {
            raiz.child(grupo).child(nuhsa).removeValue();
        }
    }
}
