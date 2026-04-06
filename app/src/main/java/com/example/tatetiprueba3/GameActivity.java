package com.example.tatetiprueba3;

import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameActivity extends AppCompatActivity {

    // El tablero interno: "" = vacío, "X" u "O"
    private String[] tablero = new String[9];
    private Button[] celdas = new Button[9];

    private String nombreJugador, simboloJugador, simboloMaquina;
    private boolean turnoJugador = true;
    private boolean juegoTerminado = false;

    private TextView tvInfo, tvTurno, tvResultado;
    private Button btnReiniciar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        // Recibimos los datos de MainActivity
        nombreJugador = getIntent().getStringExtra("nombre");
        simboloJugador = getIntent().getStringExtra("simbolo");
        simboloMaquina = simboloJugador.equals("X") ? "O" : "X";

        tvInfo = findViewById(R.id.tvInfo);
        tvTurno = findViewById(R.id.tvTurno);
        tvResultado = findViewById(R.id.tvResultado);
        btnReiniciar = findViewById(R.id.btnReiniciar);

        // Mostramos nombre y símbolo elegido
        tvInfo.setText(nombreJugador + " juega con " + simboloJugador
                + "  |  Máquina juega con " + simboloMaquina);

        crearTablero();
        iniciarJuego();

        btnReiniciar.setOnClickListener(v -> reiniciarJuego());
    }

    private void crearTablero() {
        GridLayout grid = findViewById(R.id.gridTablero);
        grid.removeAllViews(); // Por si reiniciamos

        int tamañoCelda = 200; // píxeles

        for (int i = 0; i < 9; i++) {
            final int idx = i;
            Button btn = new Button(this);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = tamañoCelda;
            params.height = tamañoCelda;
            params.setMargins(6, 6, 6, 6);
            btn.setLayoutParams(params);

            btn.setTextSize(36);
            btn.setTextColor(0xFFFFFFFF);
            btn.setBackgroundColor(0xFF16213e);
            btn.setText("");

            btn.setOnClickListener(v -> manejarClick(idx));

            celdas[i] = btn;
            grid.addView(btn);
        }
    }

    private void iniciarJuego() {
        // Limpiamos el tablero lógico
        for (int i = 0; i < 9; i++) tablero[i] = "";
        turnoJugador = true;
        juegoTerminado = false;
        tvResultado.setText("");
        tvResultado.setVisibility(View.GONE);
        btnReiniciar.setVisibility(View.GONE);
        actualizarTurno();
    }

    private void manejarClick(int idx) {
        // Ignoramos si ya hay símbolo o el juego terminó o es turno de la máquina
        if (juegoTerminado || !turnoJugador || !tablero[idx].isEmpty()) return;

        // Jugador pone su símbolo
        tablero[idx] = simboloJugador;
        celdas[idx].setText(simboloJugador);
        celdas[idx].setTextColor(simboloJugador.equals("X") ? 0xFFe94560 : 0xFF4fc3f7);

        if (verificarGanador(simboloJugador)) {
            mostrarResultado("🎉 ¡Ganaste, " + nombreJugador + "!");
            return;
        }
        if (tableroLleno()) {
            mostrarResultado("🤝 ¡Empate!");
            return;
        }

        turnoJugador = false;
        actualizarTurno();

        // La máquina juega con un pequeño delay para que se vea natural
        new Handler().postDelayed(this::turnoMaquina, 600);
    }

    private void turnoMaquina() {
        if (juegoTerminado) return;

        int mov = elegirMovimientoMaquina();
        tablero[mov] = simboloMaquina;
        celdas[mov].setText(simboloMaquina);
        celdas[mov].setTextColor(simboloMaquina.equals("X") ? 0xFFe94560 : 0xFF4fc3f7);

        if (verificarGanador(simboloMaquina)) {
            mostrarResultado("🤖 ¡Ganó la Máquina!");
            return;
        }
        if (tableroLleno()) {
            mostrarResultado("🤝 ¡Empate!");
            return;
        }

        turnoJugador = true;
        actualizarTurno();
    }

    // IA simple: primero intenta ganar, luego bloquea, sino juega al azar
    private int elegirMovimientoMaquina() {
        // 1. ¿Puede ganar?
        int mov = buscarMovimientoGanador(simboloMaquina);
        if (mov != -1) return mov;

        // 2. ¿Tiene que bloquear al jugador?
        mov = buscarMovimientoGanador(simboloJugador);
        if (mov != -1) return mov;

        // 3. Toma el centro si está libre
        if (tablero[4].isEmpty()) return 4;

        // 4. Juega al azar en una celda libre
        List<Integer> libres = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            if (tablero[i].isEmpty()) libres.add(i);
        }
        return libres.get(new Random().nextInt(libres.size()));
    }

    private int buscarMovimientoGanador(String simbolo) {
        int[][] combos = {
                {0,1,2},{3,4,5},{6,7,8}, // filas
                {0,3,6},{1,4,7},{2,5,8}, // columnas
                {0,4,8},{2,4,6}          // diagonales
        };
        for (int[] combo : combos) {
            int vacios = 0, movLibre = -1;
            int cuenta = 0;
            for (int pos : combo) {
                if (tablero[pos].equals(simbolo)) cuenta++;
                else if (tablero[pos].isEmpty()) { vacios++; movLibre = pos; }
            }
            if (cuenta == 2 && vacios == 1) return movLibre;
        }
        return -1;
    }

    private boolean verificarGanador(String simbolo) {
        int[][] combos = {
                {0,1,2},{3,4,5},{6,7,8},
                {0,3,6},{1,4,7},{2,5,8},
                {0,4,8},{2,4,6}
        };
        for (int[] combo : combos) {
            if (tablero[combo[0]].equals(simbolo) &&
                    tablero[combo[1]].equals(simbolo) &&
                    tablero[combo[2]].equals(simbolo)) return true;
        }
        return false;
    }

    private boolean tableroLleno() {
        for (String s : tablero) if (s.isEmpty()) return false;
        return true;
    }

    private void actualizarTurno() {
        tvTurno.setText(turnoJugador ? "Tu turno (" + simboloJugador + ")" : "Turno de la Máquina...");
    }

    private void mostrarResultado(String mensaje) {
        juegoTerminado = true;
        tvResultado.setText(mensaje);
        tvResultado.setVisibility(View.VISIBLE);
        btnReiniciar.setVisibility(View.VISIBLE);
        tvTurno.setText("");
    }

    private void reiniciarJuego() {
        crearTablero();
        iniciarJuego();
    }
}