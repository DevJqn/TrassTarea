package com.example.trasstarea.Fragments;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.trasstarea.R;
import com.example.trasstarea.Utils.Util;
import com.example.trasstarea.ViewModel.CrearTareaViewModel;

import java.io.File;
import java.util.Calendar;
import java.util.Date;

public class TareaDatosFragment extends Fragment {

    private CrearTareaViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tarea_datos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireActivity()).get(CrearTareaViewModel.class);

        EditText etTitulo = view.findViewById(R.id.etTitulo);
        EditText etFechaCreacion = view.findViewById(R.id.etFechaCreacion);
        EditText etFechaFin = view.findViewById(R.id.etFechaFin);
        Spinner spProgreso = view.findViewById(R.id.spProgreso);
        CheckBox cbPrioritaria = view.findViewById(R.id.cbPrioritaria);
        Button btnSiguiente = view.findViewById(R.id.btnSiguiente);
        Button btnCancelar = view.findViewById(R.id.btnCancelar);


        btnCancelar.setOnClickListener(v -> {
            // Limpiar todos los archivos temporales
            File dir = new File(requireContext().getFilesDir(), "tareas_adjuntos");
            if (dir.exists() && dir.isDirectory()) {
                for (File f : dir.listFiles()) {
                    f.delete(); // borra cada archivo
                }
            }

            // Cerrar la activity que contiene este fragment
            if (getActivity() != null) {
                getActivity().finish();
            }
        });



        String[] opciones = {
                getString(R.string.status_not_started),
                getString(R.string.status_started),
                getString(R.string.status_in_progress),
                getString(R.string.status_almost_done),
                getString(R.string.status_done)
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, opciones);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spProgreso.setAdapter(adapter);

        // Restaurar valores
        if (viewModel.getTitulo().getValue() != null) etTitulo.setText(viewModel.getTitulo().getValue());
        if (viewModel.getFechaCreacion().getValue() != null)
            etFechaCreacion.setText(Util.formatearFecha(viewModel.getFechaCreacion().getValue(), "dd/MM/yyyy"));
        if (viewModel.getFechaFin().getValue() != null)
            etFechaFin.setText(Util.formatearFecha(viewModel.getFechaFin().getValue(), "dd/MM/yyyy"));
        if (viewModel.getProgreso().getValue() != null)
            spProgreso.setSelection(viewModel.getProgreso().getValue() / 25);
        if (viewModel.getPrioritaria().getValue() != null)
            cbPrioritaria.setChecked(viewModel.getPrioritaria().getValue());

        etFechaCreacion.setOnClickListener(v -> mostrarDatePicker(etFechaCreacion, true));
        etFechaFin.setOnClickListener(v -> mostrarDatePicker(etFechaFin, false));

        btnSiguiente.setOnClickListener(v -> {
            viewModel.setTitulo(etTitulo.getText().toString());
            viewModel.setPrioritaria(cbPrioritaria.isChecked());
            viewModel.setProgreso(spProgreso.getSelectedItemPosition() * 25);

            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new TareaDescripcionFragment())
                    .addToBackStack(null)
                    .commit();
        });
    }

    private void mostrarDatePicker(EditText editText, boolean esCreacion) {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, dayOfMonth);
                    Date fecha = selected.getTime();
                    editText.setText(Util.formatearFecha(fecha, "dd/MM/yyyy"));
                    if (esCreacion) viewModel.setFechaCreacion(fecha);
                    else viewModel.setFechaFin(fecha);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        ).show();
    }





}





