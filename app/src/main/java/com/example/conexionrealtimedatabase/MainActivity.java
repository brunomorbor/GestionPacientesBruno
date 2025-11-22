package com.example.conexionrealtimedatabase;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Random;

public class MainActivity extends AppCompatActivity {

    // *** Comentario: campo donde el usuario escribe el NUHSA ***
    EditText ETnuhsa;

    // *** Comentario: atributos de Firebase ***
    FirebaseDatabase database;
    DatabaseReference puntoAcceso;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // *** Comentario: vinculamos el EditText del layout ***
        ETnuhsa = findViewById(R.id.editText);
    }

    // *** Comentario: abre la pantalla de búsqueda ***
    public void buscaPaciente(View view) {
        String nuhsa = ETnuhsa.getText().toString();

        Intent intent = new Intent(MainActivity.this, BuscaActivity.class);
        intent.putExtra(Constantes.nuhsa, nuhsa);
        startActivity(intent);
    }

    // *** Comentario: inserta un paciente aleatorio en Firebase ***
    public void insertaPaciente(View view) {

        Paciente paciente = generaPacienteAleatorio();

        database = FirebaseDatabase.getInstance();
        puntoAcceso = database.getReference();

        // *** Comentario: guardar bajo “Pacientes/NUHSA” ***
        puntoAcceso.child(Constantes.pacientes)
                .child(paciente.getNuhsa())
                .setValue(paciente);

        // *** Comentario: guardar bajo su grupo sanguíneo ***
        puntoAcceso.child(paciente.getGrupoSanguineo())
                .child(paciente.getNuhsa())
                .setValue(paciente);

        Toast.makeText(this, paciente.toString(), Toast.LENGTH_LONG).show();
    }

    // *** Comentario: genera un paciente completamente aleatorio ***
    private Paciente generaPacienteAleatorio(){
        final Random random = new Random();

        // *** Comentario: NUHSA simplificado (solo números) ***
        String nuhsa = "N" + random.nextInt(999999);

        String grupo = Constantes.grupo[random.nextInt(Constantes.grupo.length)];

        return new Paciente(
                Constantes.nombre[random.nextInt(Constantes.nombre.length)],
                Constantes.apellido[random.nextInt(Constantes.apellido.length)] + " " +
                        Constantes.apellido[random.nextInt(Constantes.apellido.length)],
                grupo,
                nuhsa
        );
    }

    // *** Comentario: abre el listado de pacientes ***
    public void abrirListado(View view) {
        Intent intent = new Intent(MainActivity.this, ListadoActivity.class);
        startActivity(intent);
    }
}