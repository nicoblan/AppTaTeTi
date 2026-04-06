package com.example.tatetiprueba3;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        EditText etNombre = findViewById(R.id.etNombre);
        RadioGroup rgSimbolo = findViewById(R.id.rgSimbolo);
        Button btnComenzar = findViewById(R.id.btnComenzar);

        btnComenzar.setOnClickListener(v -> {
            // Regla: si no escribe nombre → "Extraño"
            String nombre = etNombre.getText().toString().trim();
            if (nombre.isEmpty()) nombre = "Extraño";

            // Regla: si no elige símbolo → Cruces
            String simbolo = "X";
            int seleccionado = rgSimbolo.getCheckedRadioButtonId();
            if (seleccionado == R.id.rbCirculo) {
                simbolo = "O";
            }

            // Pasamos los datos a GameActivity
            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra("nombre", nombre);
            intent.putExtra("simbolo", simbolo);
            startActivity(intent);
        });
    }
}