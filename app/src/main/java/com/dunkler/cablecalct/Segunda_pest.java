package com.dunkler.cablecalct;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dunkler.cablecalc.R;

public class Segunda_pest extends AppCompatActivity {

    EditText EdtAngulo, edtAltura;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_segunda_pest);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.btnPasaalores), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        EdtAngulo = findViewById(R.id.EdtAngulo);
        edtAltura = findViewById(R.id.edtAltura);

        // Recuperar los datos del SharedPreferences
        SharedPreferences preferences = getSharedPreferences("Datos", MODE_PRIVATE);

        // Verifica si no hay datos en el EditText para cargarlos
        EdtAngulo.setText(preferences.getString("Angulo", ""));
        edtAltura.setText(preferences.getString("Altura", ""));

    }

    // Guardar los datos en el SharedPreferences cuando la actividad se pausa o sale de la aplicacion
    @Override
    protected void onPause() {
        // Llamamos al metodo de la clase padre
        super.onPause();
        // Guardar los datos en el SharedPreferences
        SharedPreferences preferences = getSharedPreferences("Datos", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString("Angulo", EdtAngulo.getText().toString());
        editor.putString("Altura", edtAltura.getText().toString());
        editor.apply();
    }

    public void PasarDatos(View view) {


        try {
            String StringAltura = edtAltura.getText().toString();
            String StringAnguloPersona = EdtAngulo.getText().toString();

            // Verificamos que No aya espacios Vacios y Que ingrese Un valor Mayor a cero
            if (StringAltura.isEmpty() || StringAnguloPersona.isEmpty()) {
                Toast.makeText(this, "Por Favor ingresa todos los datos", Toast.LENGTH_SHORT).show();
                EdtAngulo.setText("");
                edtAltura.setText("");
                return; // Cancela el procedimiento
            } else if (StringAltura.equals("0") || StringAnguloPersona.equals("0")) {
                Toast.makeText(this, "Ingresa Valores Mayor a cero", Toast.LENGTH_SHORT).show();
                EdtAngulo.setText("");
                edtAltura.setText("");
                return; // Cancela el procedimiento
            } else if (StringAnguloPersona.equals("90")) {
                Toast.makeText(this, "Por favor, Ingresa un angulo Menor de 90", Toast.LENGTH_SHORT).show();
                EdtAngulo.setText("");
                return;// Cancela el procedimiento
            }

            // Lo Comvertimos en Decimal
            double Altura = Double.parseDouble(StringAltura);
            double Angulo = Double.parseDouble(StringAnguloPersona);

            // Convetimos a Los angulos A Radianes Para que trabaje El sistema
            double RadianesAngulo = Math.toRadians(Angulo);

            // Calculamos la distancia Utilizando la formula x = CA * Tan0
            double distancia = Altura * (Math.tan(RadianesAngulo));

            String strAltura = String.valueOf(Altura);
            String strDistancia = String.valueOf(distancia);

            Intent intent = new Intent(this, MainActivity.class);
            // Pasamos los datos;

            intent.putExtra("Distacia", strDistancia);
            intent.putExtra("Altura", strAltura);
            startActivity(intent);

        } catch (Exception e) {
            Toast.makeText(this, "Error en : " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public void Regresar(View view) {
        Intent intent = new Intent(this, INICIO.class);
        startActivity(intent);
    }

    public void limpiar(View view) {
        EdtAngulo.setText("");
        edtAltura.setText("");

        SharedPreferences preferences = getSharedPreferences("Datos", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.clear();
        editor.apply();

    }

}