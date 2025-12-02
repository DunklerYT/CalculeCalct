package com.dunkler.cablecalct;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dunkler.cablecalc.R;

import java.util.ArrayList;

public class historial extends AppCompatActivity {
    BaseDatos db;
    ListView lista;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_historial);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = new BaseDatos(this);
        lista = findViewById(R.id.Lista);
        viewAll();
    }

    private void viewAll() {
        Cursor res = db.getHistorial();

        if (res.getCount() == 0) {
            Toast.makeText(this, "No hay datos Guardados", Toast.LENGTH_SHORT).show();
            lista.setAdapter(null);
            return;
        }

        ArrayList<String> HistorialList = new ArrayList<>();

        while (res.moveToNext()) {
            String id = res.getString(res.getColumnIndexOrThrow(BaseDatos.Col_ID));
            String nombre = res.getString(res.getColumnIndexOrThrow(BaseDatos.Col_Nombre));

            // CAMBIO: Ahora solo agregamos ID y Nombre a la lista visual
            HistorialList.add(id + " - " + nombre);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                HistorialList
        );
        lista.setAdapter(adapter);

        // --- CLIC CORTO: IR A GRAFICAR ---
        lista.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // 1. Obtenemos el texto (Ej: "5 - Calculo Final")
                String textoItem = parent.getItemAtPosition(position).toString();
                String[] partes = textoItem.split(" - ");
                String idSeleccionado = partes[0]; // "5"

                // 2. RECUPERAMOS LOS DATOS OCULTOS DE LA BD
                Cursor data = db.getItemById(idSeleccionado);

                if (data.moveToFirst()) {
                    // Extraemos los datos de la base de datos
                    String nombreDb = data.getString(data.getColumnIndexOrThrow(BaseDatos.Col_Nombre));
                    String alturaDb = data.getString(data.getColumnIndexOrThrow(BaseDatos.Col_Altura));
                    String anguloDb = data.getString(data.getColumnIndexOrThrow(BaseDatos.Col_Angulo));
                    String distanciaDb = data.getString(data.getColumnIndexOrThrow(BaseDatos.Col_Distancia));

                    // 3. Enviamos a la siguiente actividad
                    Intent intent = new Intent(historial.this, grafica.class);
                    intent.putExtra("ID", idSeleccionado);
                    intent.putExtra("NOMBRE", nombreDb);
                    intent.putExtra("ALTURA", alturaDb);
                    intent.putExtra("ANGULO", anguloDb);
                    intent.putExtra("DISTANCIA", distanciaDb);

                    data.close(); // Cerramos el cursor pequeño
                    startActivity(intent);
                } else {
                    Toast.makeText(historial.this, "Error al recuperar datos", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // --- CLIC LARGO: ELIMINAR ---
        lista.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                String textoItem = parent.getItemAtPosition(position).toString();
                String[] partes = textoItem.split(" - ");
                final String idAEliminar = partes[0].trim();

                new AlertDialog.Builder(historial.this)
                        .setTitle("Eliminar")
                        .setMessage("¿Deseas eliminar el registro " + idAEliminar + "?")
                        .setPositiveButton("Sí", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                Integer deletedRows = db.deleteData(idAEliminar);
                                if (deletedRows > 0) {
                                    Toast.makeText(historial.this, "Eliminado correctamente", Toast.LENGTH_SHORT).show();
                                    viewAll();
                                } else {
                                    Toast.makeText(historial.this, "No se pudo eliminar", Toast.LENGTH_SHORT).show();
                                }
                            }
                        })
                        .setNegativeButton("No", null)
                        .show();
                return true;
            }
        });
    }

    public void Regre(View view) {
        Intent intent = new Intent(this, INICIO.class);
        startActivity(intent);
        finish();
    }
}