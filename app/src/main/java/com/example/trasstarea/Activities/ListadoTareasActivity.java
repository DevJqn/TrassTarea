package com.example.trasstarea.Activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trasstarea.Adapter.TareaAdapter;
import com.example.trasstarea.Model.TareaEntity;
import com.example.trasstarea.R;
import com.example.trasstarea.Repository.TareaRepository;
import com.example.trasstarea.Utils.Util;

import java.util.ArrayList;
import java.util.List;

public class ListadoTareasActivity extends AppCompatActivity implements SharedPreferences.OnSharedPreferenceChangeListener {

    private RecyclerView rvNotas;
    private TareaAdapter adapter;
    private TextView tvSinTareas;
    private boolean mostrarSoloPrioritarias = false;

    private TareaRepository repository;
    private List<TareaEntity> listaActual = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        Util.aplicarModoTema(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listado_tareas);

        rvNotas = findViewById(R.id.recyclerView);
        tvSinTareas = findViewById(R.id.tvSinTareas);
        rvNotas.setLayoutManager(new LinearLayoutManager(this));

        repository = TareaRepository.getInstance(this);

        adapter = new TareaAdapter(this, repository);
        rvNotas.setAdapter(adapter);

        observarTareas();
        aplicarPreferencias();
    }

    private void observarTareas() {

        LiveData<List<TareaEntity>> liveData = mostrarSoloPrioritarias
                ? repository.getTareasPrioritariasLive()
                : repository.getAllTareasLive();

        liveData.observe(this, tareas -> {

            if (tareas == null) tareas = new ArrayList<>();

            listaActual = tareas;

            String criterio = Util.getCriterio(this);
            boolean asc = Util.obtenerBooleano(this, "orden", true);

            List<TareaEntity> listaOrdenada = new ArrayList<>(tareas);
            Util.ordenarListaEntity(listaOrdenada, criterio, asc);

            adapter.actualizarLista(listaOrdenada);

            if (listaOrdenada.isEmpty()) {
                rvNotas.setVisibility(RecyclerView.GONE);
                tvSinTareas.setVisibility(TextView.VISIBLE);
            } else {
                rvNotas.setVisibility(RecyclerView.VISIBLE);
                tvSinTareas.setVisibility(TextView.GONE);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        PreferenceManager.getDefaultSharedPreferences(this)
                .registerOnSharedPreferenceChangeListener(this);
        observarTareas();
















    }

    @Override
    protected void onPause() {
        super.onPause();
        PreferenceManager.getDefaultSharedPreferences(this)
                .unregisterOnSharedPreferenceChangeListener(this);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.action_add) {
            startActivity(new Intent(this, CrearTareaActivity.class));
            return true;

        }else if (id == R.id.action_stats) {
            // Abrir la actividad de estadísticas
            startActivity(new Intent(this, EstadisticasActivity.class));
            return true;
        }
        else if (id == R.id.action_prioritarias) {
            mostrarSoloPrioritarias = !mostrarSoloPrioritarias;
            observarTareas();
            return true;

        } else if (id == R.id.action_info) {
            new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.info_title))
                    .setMessage(getString(R.string.info_message))
                    .setPositiveButton(getString(R.string.accept), null)
                    .show();
            return true;

        } else if (id == R.id.action_exit) {
            Toast.makeText(this, R.string.goodbye, Toast.LENGTH_SHORT).show();
            finishAffinity();
            return true;

        } else if (id == R.id.action_preferences) {
            startActivity(new Intent(this, PreferenciasActivity.class));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void aplicarPreferencias() {

        Util.aplicarModoTema(this);
        Util.aplicarFuente(this, tvSinTareas);

        if (listaActual != null) {
            String criterio = Util.getCriterio(this);
            boolean asc = Util.obtenerBooleano(this, "orden", true);

            List<TareaEntity> listaOrdenada = new ArrayList<>(listaActual);
            Util.ordenarListaEntity(listaOrdenada, criterio, asc);

            adapter.actualizarLista(listaOrdenada);
        }
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {

        if (key.equals("tema")) {
            recreate();
        }

        if (key.equals("criterio") || key.equals("orden")) {
            aplicarPreferencias();
        }
    }
}



