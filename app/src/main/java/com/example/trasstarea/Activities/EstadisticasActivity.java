package com.example.trasstarea.Activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;

import com.example.trasstarea.Model.TareaEntity;
import com.example.trasstarea.R;
import com.example.trasstarea.Repository.TareaRepository;

import java.util.ArrayList;
import java.util.List;

public class EstadisticasActivity extends AppCompatActivity {

    private TextView tvTotalTareas, tvTareasCompletadas, tvPromedioProgreso, tvPromedioDias;
    private TareaRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_estadisticas);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // <-- muestra la flecha
            getSupportActionBar().setTitle(R.string.estadisticas_title);
            // <-- opcional, título
        }



        tvTotalTareas = findViewById(R.id.tvTotalTareas);
        tvTareasCompletadas = findViewById(R.id.tvTareasCompletadas);
        tvPromedioProgreso = findViewById(R.id.tvPromedioProgreso);
        tvPromedioDias = findViewById(R.id.tvPromedioDias);

        repository = TareaRepository.getInstance(this);

        observarTareas();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) { // id especial para el botón up
            finish(); // cierra la activity
            return true;
        }
        return super.onOptionsItemSelected(item);
    }




    private void observarTareas() {

        LiveData<List<TareaEntity>> liveData = repository.getAllTareasLive();

        liveData.observe(this, tareas -> {
            if (tareas == null) tareas = new ArrayList<>();
            actualizarEstadisticas(tareas);
        });
    }

    private void actualizarEstadisticas(List<TareaEntity> tareas) {

        if (tareas.isEmpty()) {
            tvTotalTareas.setText(getString(R.string.total_tareas, 0));
            tvTareasCompletadas.setText(getString(R.string.tareas_completadas, 0));
            tvPromedioProgreso.setText(getString(R.string.promedio_progreso, 0));
            tvPromedioDias.setText(getString(R.string.promedio_dias_objetivo, 0));

            return;
        }

        int total = tareas.size();
        int completadas = 0;
        int sumaProgreso = 0;
        long sumaDiasObjetivo = 0;

        for (TareaEntity t : tareas) {
            sumaProgreso += t.getProgreso();
            if (t.getProgreso() >= 100) completadas++;

            long dias = (t.getFechaFin().getTime() - t.getFechaCreacion().getTime()) / (1000*60*60*24);
            sumaDiasObjetivo += dias;
        }

        int promedioProgreso = sumaProgreso / total;
        long promedioDias = sumaDiasObjetivo / total;

        tvTotalTareas.setText(getString(R.string.total_tareas, total));
        tvTareasCompletadas.setText(getString(R.string.tareas_completadas, completadas));
        tvPromedioProgreso.setText(getString(R.string.promedio_progreso, promedioProgreso));
        tvPromedioDias.setText(getString(R.string.promedio_dias_objetivo, promedioDias));

    }
}


