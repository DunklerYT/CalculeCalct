package com.dunkler.cablecalct;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dunkler.cablecalc.R;

public class grafica extends AppCompatActivity {

    TextView txtAltura, txtDistancia, txtAngulo;
    Button btnGuardar;
    String idHistorial = null; // Variable clave para saber de dónde venimos
    BaseDatos db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_grafica);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = new BaseDatos(this);

        txtAltura = findViewById(R.id.txtAltura);
        txtDistancia = findViewById(R.id.txtDistancia);
        txtAngulo = findViewById(R.id.txtAngulo);
        btnGuardar = findViewById(R.id.btnGuardar);

        // --- RECIBIR DATOS ---
        // 1. Intentamos recibir con las llaves que manda el Historial ("ANGULO")
        String Angulo = getIntent().getStringExtra("ANGULO");
        // 2. Si es null, intentamos con las llaves que manda el MainActivity ("AnguloOjos")
        if (Angulo == null) Angulo = getIntent().getStringExtra("AnguloOjos");

        String Distancia = getIntent().getStringExtra("DISTANCIA");
        if (Distancia == null) Distancia = getIntent().getStringExtra("Distancia");

        String AlturaTotal = getIntent().getStringExtra("ALTURA");
        if (AlturaTotal == null) AlturaTotal = getIntent().getStringExtra("AlturaTotal");

        // Recibir ID (Solo existirá si venimos del historial)
        idHistorial = getIntent().getStringExtra("ID");

        // Asignar textos a la pantalla
        if (AlturaTotal != null) txtAltura.setText(AlturaTotal);
        if (Distancia != null) txtDistancia.setText(Distancia);
        if (Angulo != null) txtAngulo.setText(Angulo);

        // --- LÓGICA DE VISIBILIDAD ---
        // Si hay un ID de historial, ocultamos el botón guardar porque ya existe en la BD
        if (idHistorial != null && btnGuardar != null) {
            btnGuardar.setVisibility(View.GONE);
        }
    }

    public void Regre(View view) {
        // CASO 1: Venimos del Historial -> Regresamos al Historial
        if (idHistorial != null) {
            Intent intent = new Intent(this, historial.class);
            startActivity(intent);
            finish(); // Cerramos esta ventana
        }
        // CASO 2: Es un cálculo nuevo -> Regresamos al MainActivity (Inicio)
        else {
            Intent intent = new Intent(this, MainActivity.class);

            // Para que no se borren los datos en el inicio, los enviamos de vuelta
            // Truco: Los tomamos directo de los TextView para no fallar con las llaves
            intent.putExtra("AnguloOjos", txtAngulo.getText().toString());
            intent.putExtra("DistanciaRegre", txtDistancia.getText().toString());
            // Nota: Si necesitas altura ojos, deberías haberla pasado o guardado,
            // aquí solo tenemos la altura total.

            startActivity(intent);
            finish();
        }
    }

    public void Guardar(View view) {
        // Doble seguridad: Si venimos de historial, no permitimos guardar
        if (idHistorial != null) {
            Toast.makeText(this, "Este cálculo ya está guardado", Toast.LENGTH_SHORT).show();
            return;
        }

        final EditText Nombre = new EditText(this);
        Nombre.setHint("Nombre del calculo (Ej: Calculo 1)");

        new AlertDialog.Builder(this)
                .setTitle("Guardar Calculo")
                .setMessage("Ingrese el nombre del calculo:")
                .setView(Nombre)
                .setPositiveButton("Guardar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String nombre = Nombre.getText().toString();

                        if (nombre.isEmpty()) {
                            Toast.makeText(grafica.this, "Ingrese un nombre", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        boolean insertado = db.insertData(nombre,
                                txtAltura.getText().toString(),
                                txtAngulo.getText().toString(),
                                txtDistancia.getText().toString());

                        if (insertado) {
                            Toast.makeText(grafica.this, "Calculo guardado correctamente", Toast.LENGTH_SHORT).show();
                            // Opcional: Ocultar botón tras guardar
                            if (btnGuardar != null) btnGuardar.setVisibility(View.GONE);
                        } else {
                            Toast.makeText(grafica.this, "Error al guardar", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}