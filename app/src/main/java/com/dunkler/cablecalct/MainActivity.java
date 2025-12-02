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

public class MainActivity extends AppCompatActivity {

    // 1. Declaramos las variables para los elementos de la UI
    EditText etDistancia;
    EditText etAngulo;
    EditText etAlturaOjos;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.btnPasaalores), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        // Conectamos las variables con los IDs del XML
        etDistancia = findViewById(R.id.etDistancia);
        etAngulo = findViewById(R.id.etAngulo);
        etAlturaOjos = findViewById(R.id.etAlturaOjos);


        // Recuperamos los datos guardados en SharedPreferences
        SharedPreferences preferences = getSharedPreferences("Datos", MODE_PRIVATE);
        etAngulo.setText(preferences.getString("Angulo", ""));
        etDistancia.setText(preferences.getString("Distancia", ""));
        etAlturaOjos.setText(preferences.getString("AlturaOjos", ""));


        // Valores de La pestaña de No conocer distancia
        String DistObtenida = getIntent().getStringExtra("Distacia");
        String AlturaPasada = getIntent().getStringExtra("Altura");

        // Valores de la pestaña de Graficacion
        String AnguloRetur = getIntent().getStringExtra("AnguloOjos");
        String DisRetur = getIntent().getStringExtra("DistanciaRegre");
        String AlturaOjosRetur = getIntent().getStringExtra("AlturaOjos");

        // 1. Si recibimos datos de "No conocer distancia"...
        if (DistObtenida != null) {
            etDistancia.setText(DistObtenida);
        }
        if (AlturaPasada != null) {
            etAlturaOjos.setText(AlturaPasada);
        }

        // 2. Si recibimos datos de "Graficacion"...
        // Al usar 'if', solo sobrescribe si realmente hay un valor nuevo
        if (DisRetur != null) {
            etDistancia.setText(DisRetur);
        }
        if (AlturaOjosRetur != null) {
            etAlturaOjos.setText(AlturaOjosRetur);
        }
        if (AnguloRetur != null) {
            etAngulo.setText(AnguloRetur);
        }


    }

    @Override
    protected void onPause() {
        super.onPause();
        // Guardamos los datos automáticamente cuando el usuario se sale de la app o cambia de ventana
        SharedPreferences preferences = getSharedPreferences("Datos", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();

        editor.putString("Distancia", etDistancia.getText().toString());
        editor.putString("Angulo", etAngulo.getText().toString());
        editor.putString("AlturaOjos", etAlturaOjos.getText().toString());

        editor.apply(); // Guardamos los cambios
    }

    public void calcularAltura(View view) {


        try {
            //  Obtenemos el texto que el usuario escribió
            String strDistancia = etDistancia.getText().toString();
            String strAngulo = etAngulo.getText().toString();
            String strAlturaOjos = etAlturaOjos.getText().toString();

            //  Validamos que no estén vacíos
            if (strDistancia.isEmpty() || strAngulo.isEmpty() || strAlturaOjos.isEmpty()) {
                // "this" se refiere a la Actividad actual
                Toast.makeText(this, "Por favor, llena todos los campos", Toast.LENGTH_SHORT).show();

                // Limpia todos los campos si encuentra el error
                etDistancia.setText("");
                etAngulo.setText("");
                etAlturaOjos.setText("");
                return; // Detiene la función si algo falta
            } else if (strDistancia.equals("0") || strAlturaOjos.equals("0") || strAngulo.equals("0")) {
                Toast.makeText(this, "Por Favor Ingresa Mayor a cero", Toast.LENGTH_SHORT).show();

                //Limpia los campos si encuentra el error
                etDistancia.setText("");
                etAngulo.setText("");
                etAlturaOjos.setText("");
                return;
            } else if (strAngulo.equals("90")) {
                Toast.makeText(this, "Por favor, Ingresa un angulo menor de 90", Toast.LENGTH_SHORT).show();

                //limpia el angulo al encontrar el error
                etAngulo.setText("");
                return;// Cancela el procedimiento
            }


            //  Convertimos el texto a números (double)
            double distancia = Double.parseDouble(strDistancia);
            double anguloGrados = Double.parseDouble(strAngulo);
            double alturaOjos = Double.parseDouble(strAlturaOjos);

            // 4d. ¡LA FÓRMULA! (Como en tu pizarrón)

            // Java Math.tan() espera el ángulo en RADIANES.
            // Primero convertimos los grados del usuario a radianes.
            double anguloRadianes = Math.toRadians(anguloGrados);

            // Calculamos 'x'
            // x = d * tan(θ)
            double x = distancia * Math.tan(anguloRadianes);

            // Calculamos la altura total
            // AlturaTotal = x + AlturaOjos
            double alturaTotal = x + alturaOjos;

            // 4e. Mostramos el resultado en el TextView
            // String.format("%.5f") redondea el resultado a 5 decimales

            String stsAlturaTotal = String.valueOf(alturaTotal);


            // Creamos el cambio de ventana
            Intent intent = new Intent(this, grafica.class);

            // Pasamso Valores Para la Grafica
            intent.putExtra("AnguloOjos", strAngulo);
            intent.putExtra("Distancia", strDistancia);
            intent.putExtra("AlturaTotal", stsAlturaTotal);
            intent.putExtra("AlturaOjos", strAlturaOjos);

            // Iniciamos Cambio de Ventana
            startActivity(intent);


        } catch (NumberFormatException e) {
            // Control de errores por si el usuario escribe "hola" en lugar de un número
            Toast.makeText(this, "Por favor, ingresa solo números válidos", Toast.LENGTH_SHORT).show();
        }
    }

    public void Limpiar(View view) {
        etDistancia.setText("");
        etAngulo.setText("");
        etAlturaOjos.setText("");

        SharedPreferences preferences = getSharedPreferences("Datos", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.clear();
        editor.apply();

    }

    public void Regresar(View view) {
        Intent intent = new Intent(this, INICIO.class);
        startActivity(intent);
    }


}