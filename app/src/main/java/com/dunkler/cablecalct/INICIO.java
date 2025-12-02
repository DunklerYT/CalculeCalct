package com.dunkler.cablecalct;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dunkler.cablecalc.R;

public class INICIO extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_inicio);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.btnPasaalores), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    public void ConocerDts (View view){
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
    }

    public void NoConocerDts (View view){
        Intent intent = new Intent(this, Segunda_pest.class);
        startActivity(intent);
    }

    public void History(View view){
        Intent intent = new Intent(this, historial.class);
        startActivity(intent);
    }
}