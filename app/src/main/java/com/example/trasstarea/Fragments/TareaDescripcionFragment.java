package com.example.trasstarea.Fragments;

import static android.app.Activity.RESULT_OK;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;

import com.example.trasstarea.Model.Tarea;
import com.example.trasstarea.Model.TareaEntity;
import com.example.trasstarea.R;
import com.example.trasstarea.Repository.TareaRepository;
import com.example.trasstarea.Utils.Util;
import com.example.trasstarea.ViewModel.CrearTareaViewModel;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Date;
import java.util.concurrent.Executors;

public class TareaDescripcionFragment extends Fragment {

    private CrearTareaViewModel viewModel;
    private TareaRepository repository;

    private Uri imagenTemporalUri;


    private ActivityResultLauncher<Intent> launcherDoc;
    private ActivityResultLauncher<Intent> launcherImg;
    private ActivityResultLauncher<Intent> launcherAudio;
    private ActivityResultLauncher<Intent> launcherVideo;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tarea_descripcion, container, false);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        launcherDoc = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> handleArchivoResultado(result.getData(), "doc")
        );


        launcherImg = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> handleArchivoResultado(result.getData(), "img")
        );


        launcherAudio = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> handleArchivoResultado(result.getData(), "aud")
        );



        launcherVideo = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> handleArchivoResultado(result.getData(), "vid")
        );


    }

    private Uri crearArchivoImagenTemporal() {
        try {
            File dir;
            if (usarSD() && android.os.Environment.getExternalStorageState().equals(android.os.Environment.MEDIA_MOUNTED)) {
                dir = new File(requireActivity().getExternalFilesDir(null), "tareas_adjuntos");
            } else {
                dir = new File(requireActivity().getFilesDir(), "tareas_adjuntos");
            }
            if (!dir.exists()) dir.mkdirs();

            File archivo = new File(dir, "img_" + System.currentTimeMillis() + ".jpg");
            archivo.createNewFile();

            // Usando FileProvider
            return androidx.core.content.FileProvider.getUriForFile(
                    requireContext(),
                    requireContext().getPackageName() + ".fileprovider",
                    archivo
            );
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), getString(R.string.couldnt_create_temp_file), Toast.LENGTH_SHORT).show();
            return null;
        }
    }

     private void abrirImagenChooser() {
        // Intent para seleccionar imagen
        Intent intentGaleria = new Intent(Intent.ACTION_GET_CONTENT);
        intentGaleria.setType("image/*");

        // Intent para tomar foto
        Intent intentCamara = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        imagenTemporalUri = crearArchivoImagenTemporal();
        if (imagenTemporalUri != null) {
            intentCamara.putExtra(MediaStore.EXTRA_OUTPUT, imagenTemporalUri);
            intentCamara.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        }

        // Chooser
        Intent chooser = Intent.createChooser(intentGaleria, getString(R.string.select_take_pic));
        chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{intentCamara});

        launcherImg.launch(chooser);
    }

    private void abrirAudioChooser() {
        // Seleccionar archivo de audio
        Intent intentSelector = new Intent(Intent.ACTION_GET_CONTENT);
        intentSelector.setType("audio/*");

        // Grabar audio
        Intent intentGrabar = new Intent(MediaStore.Audio.Media.RECORD_SOUND_ACTION);

        // Chooser
        Intent chooser = Intent.createChooser(intentSelector, getString(R.string.select_record_aud));
        chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{intentGrabar});

        launcherAudio.launch(chooser);
    }

    private void abrirVideoChooser() {
        // Seleccionar vídeo
        Intent intentSelector = new Intent(Intent.ACTION_GET_CONTENT);
        intentSelector.setType("video/*");

        // Grabar vídeo
        Intent intentGrabar = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);

        // Chooser
        Intent chooser = Intent.createChooser(intentSelector, getString(R.string.select_record_vid));
        chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{intentGrabar});

        launcherVideo.launch(chooser);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireActivity()).get(CrearTareaViewModel.class);
        repository = TareaRepository.getInstance(requireContext());
        EditText etDescripcion = view.findViewById(R.id.etDescripcion);
        Button btnVolver = view.findViewById(R.id.btnVolver);
        Button btnGuardar = view.findViewById(R.id.btnGuardar);

        if (viewModel.getDescripcion().getValue() != null)
            etDescripcion.setText(viewModel.getDescripcion().getValue());

        ImageButton ibDocumento = view.findViewById(R.id.ibDocumento);
        ImageButton ibImagen = view.findViewById(R.id.ibImagen);
        ImageButton ibAudio = view.findViewById(R.id.ibAudio);
        ImageButton ibVideo = view.findViewById(R.id.ibVideo);
        Button btnEliminarDoc = view.findViewById(R.id.btnEliminarDoc);
        Button btnEliminarImg = view.findViewById(R.id.btnEliminarImg);
        Button btnEliminarAudio = view.findViewById(R.id.btnEliminarAudio);
        Button btnEliminarVideo = view.findViewById(R.id.btnEliminarVideo);

        btnEliminarDoc.setOnClickListener(v -> eliminarArchivo("doc"));
        btnEliminarImg.setOnClickListener(v -> eliminarArchivo("img"));
        btnEliminarAudio.setOnClickListener(v -> eliminarArchivo("aud"));
        btnEliminarVideo.setOnClickListener(v -> eliminarArchivo("vid"));

        ibDocumento.setOnClickListener(v -> abrirSelectorArchivos("application/*", launcherDoc));
        ibImagen.setOnClickListener(v -> abrirImagenChooser());
        ibAudio.setOnClickListener(v -> abrirAudioChooser());
        ibVideo.setOnClickListener(v -> abrirVideoChooser());

        btnVolver.setOnClickListener(v -> {
            limpiarArchivosTemporales();
            getParentFragmentManager().popBackStack();
        });

        btnGuardar.setOnClickListener(v -> {

            String titulo = viewModel.getTitulo().getValue();
            String descripcionTexto = etDescripcion.getText().toString().trim();
            Date fechaCreacion = viewModel.getFechaCreacion().getValue();
            Date fechaFin = viewModel.getFechaFin().getValue();

            if (titulo == null || titulo.trim().isEmpty()
                    || descripcionTexto.isEmpty()
                    || fechaCreacion == null
                    || fechaFin == null) {

                Toast.makeText(getContext(), getString(R.string.lol), Toast.LENGTH_SHORT).show();
                return;
            }

            viewModel.setDescripcion(descripcionTexto);

            boolean esEdicion = Boolean.TRUE.equals(viewModel.getEsEdicion().getValue());

            TareaEntity tareaEntity;

            if (esEdicion) {

                tareaEntity = viewModel.getTareaOriginalEntity();
                repository.actualizarTarea(tareaEntity);

                Toast.makeText(getContext(), getString((R.string.edit_ok)), Toast.LENGTH_SHORT).show();

            } else {

                tareaEntity = new TareaEntity(
                        0,
                        titulo,
                        fechaCreacion,
                        fechaFin,
                        viewModel.getProgreso().getValue() != null ? viewModel.getProgreso().getValue() : 0,
                        viewModel.getPrioritaria().getValue() != null && viewModel.getPrioritaria().getValue(),
                        descripcionTexto,
                        viewModel.getUrlDoc(),
                        viewModel.getUrlImg(),
                        viewModel.getUrlAud(),
                        viewModel.getUrlVid()
                );

                repository.insertarTarea(tareaEntity);

                Toast.makeText(getContext(), getString(R.string.save_ok), Toast.LENGTH_SHORT).show();
            }

            // 🔥 Convertimos a Tarea para el listado
            Tarea tarea = convertirEntityATarea(tareaEntity);

            Intent intent = new Intent();
            if (esEdicion) {
                intent.putExtra("tarea_editada", tarea);
            } else {
                intent.putExtra("nuevaTarea", tarea);
            }

            requireActivity().setResult(RESULT_OK, intent);
            requireActivity().finish();
        });




    }

    private void abrirSelectorArchivos(String tipoMime, ActivityResultLauncher<Intent> launcher) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType(tipoMime);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        launcher.launch(Intent.createChooser(intent, getString(R.string.select_file)));
    }

    // 🔹 Copia el archivo seleccionado a almacenamiento local y actualiza el ViewModel
    private void handleArchivoResultado(Intent data, String tipo) {
        Uri uri = null;

        if (tipo.equals("img")) {
            // Si es imagen y data es null -> usamos imagenTemporalUri
            if (data != null && data.getData() != null) {
                uri = data.getData();
            } else if (imagenTemporalUri != null) {
                uri = imagenTemporalUri;
            }
            // Limpiar temporal para la siguiente vez
            imagenTemporalUri = null;
        } else if (data != null && data.getData() != null) {
            uri = data.getData();
        }

        if (uri != null) {
            String pathGuardado = copiarArchivoLocal(uri, tipo);
            if (pathGuardado != null) {
                switch (tipo) {
                    case "doc": viewModel.setUrlDoc(pathGuardado); break;
                    case "img": viewModel.setUrlImg(pathGuardado); break;
                    case "aud": viewModel.setUrlAud(pathGuardado); break;
                    case "vid": viewModel.setUrlVid(pathGuardado); break;
                }
                Toast.makeText(getContext(), getString(R.string.file_saved1) + " " + new File(pathGuardado).getName(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String copiarArchivoLocal(Uri uri, String tipo) {
        try {
            InputStream inputStream = requireActivity().getContentResolver().openInputStream(uri);

            File dir;
            if (usarSD() && android.os.Environment.getExternalStorageState().equals(android.os.Environment.MEDIA_MOUNTED)) {
                dir = new File(requireActivity().getExternalFilesDir(null), "tareas_adjuntos");
            } else {
                dir = new File(requireActivity().getFilesDir(), "tareas_adjuntos");
            }

            if (!dir.exists()) dir.mkdirs();

            String nombreOriginal = null;
            String extension = "";
            Cursor cursor = requireActivity().getContentResolver()
                    .query(uri, null, null, null, null);
            if (cursor != null) {
                int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (cursor.moveToFirst() && nameIndex != -1) {
                    nombreOriginal = cursor.getString(nameIndex);
                }
                cursor.close();
            }

            if ("doc".equals(tipo) && nombreOriginal != null && nombreOriginal.contains(".")) {
                extension = nombreOriginal.substring(nombreOriginal.lastIndexOf("."));
            }

            String nombreArchivo = tipo + "_" + System.currentTimeMillis();
            if ("doc".equals(tipo)) {
                nombreArchivo += extension; // agregamos extensión para documentos
            } else if (nombreOriginal != null) {
                // opcional: para img, aud, vid
                nombreArchivo += "_" + nombreOriginal;
            }

            File archivo = new File(dir, nombreArchivo);

            FileOutputStream outputStream = new FileOutputStream(archivo);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.close();
            inputStream.close();

            return archivo.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), getString(R.string.save_not_ok), Toast.LENGTH_SHORT).show();
            return null;
        }
    }


    private void eliminarArchivo(String tipo) {
        // Obtenemos la ruta del archivo según el tipo
        String path = null;
        switch (tipo) {
            case "doc": path = viewModel.getUrlDoc(); break;
            case "img": path = viewModel.getUrlImg(); break;
            case "aud": path = viewModel.getUrlAud(); break;
            case "vid": path = viewModel.getUrlVid(); break;
        }

        if (path != null) {
            File file = new File(path);

            // Eliminamos el archivo físico si existe
            if (file.exists()) {
                boolean eliminado = file.delete();
                if (!eliminado) {
                    Toast.makeText(getContext(), getString(R.string.delete_not_ok), Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            // Limpiamos la referencia en el ViewModel
            switch (tipo) {
                case "doc": viewModel.setUrlDoc(null); break;
                case "img": viewModel.setUrlImg(null); break;
                case "aud": viewModel.setUrlAud(null); break;
                case "vid": viewModel.setUrlVid(null); break;
            }

            Toast.makeText(getContext(), getString(R.string.delete_ok), Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(getContext(), getString(R.string.no_file_to_delete), Toast.LENGTH_SHORT).show();
        }
    }

    public void limpiarArchivosTemporales() {
        String[] tipos = {"doc", "img", "aud", "vid"};
        for (String tipo : tipos) {
            String path = null;
            switch (tipo) {
                case "doc": path = viewModel.getUrlDoc(); break;
                case "img": path = viewModel.getUrlImg(); break;
                case "aud": path = viewModel.getUrlAud(); break;
                case "vid": path = viewModel.getUrlVid(); break;
            }

            if (path != null) {
                File file = new File(path);
                if (file.exists()) file.delete();

                // Limpiar ViewModel
                switch (tipo) {
                    case "doc": viewModel.setUrlDoc(null); break;
                    case "img": viewModel.setUrlImg(null); break;
                    case "aud": viewModel.setUrlAud(null); break;
                    case "vid": viewModel.setUrlVid(null); break;
                }
            }
        }
    }

    private boolean usarSD() {
        return PreferenceManager.getDefaultSharedPreferences(requireContext())
                .getBoolean("sd", false);
    }

    private Tarea convertirEntityATarea(TareaEntity entity) {

        Tarea tarea = new Tarea();

        tarea.setId(String.valueOf(entity.getId()));
        tarea.setTitulo(entity.getTitulo());
        tarea.setContenido(entity.getDescripcion());
        tarea.setFechaCreacion(entity.getFechaCreacion());
        tarea.setFechaFin(entity.getFechaFin());
        tarea.setProgreso(entity.getProgreso());
        tarea.setPrioritaria(entity.isPrioritaria());

        tarea.setUrlDoc(entity.getUrlDoc());
        tarea.setUrlImg(entity.getUrlImg());
        tarea.setUrlAud(entity.getUrlAud());
        tarea.setUrlVid(entity.getUrlVid());

        return tarea;
    }





}




