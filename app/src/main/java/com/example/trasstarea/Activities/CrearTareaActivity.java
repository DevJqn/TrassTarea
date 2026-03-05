package com.example.trasstarea.Activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.example.trasstarea.Fragments.TareaDatosFragment;
import com.example.trasstarea.Model.Tarea;
import com.example.trasstarea.R;
import com.example.trasstarea.ViewModel.CrearTareaViewModel;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class CrearTareaActivity extends AppCompatActivity {

    private static final int REQUEST_DOC = 101;
    private static final int REQUEST_IMG = 102;
    private static final int REQUEST_AUDIO = 103;
    private static final int REQUEST_VIDEO = 104;

    private CrearTareaViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crear_tarea);

        viewModel = new ViewModelProvider(this).get(CrearTareaViewModel.class);



        // Mostrar fragmento de datos
        if (savedInstanceState == null) {
            FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
            ft.replace(R.id.fragmentContainer, new TareaDatosFragment());
            ft.commit();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                String pathGuardado = null;
                switch (requestCode) {
                    case REQUEST_DOC:
                        pathGuardado = guardarArchivoLocal(uri, "doc");
                        viewModel.setUrlDoc(pathGuardado);
                        break;
                    case REQUEST_IMG:
                        pathGuardado = guardarArchivoLocal(uri, "img");
                        viewModel.setUrlImg(pathGuardado);
                        break;
                    case REQUEST_AUDIO:
                        pathGuardado = guardarArchivoLocal(uri, "aud");
                        viewModel.setUrlAud(pathGuardado);
                        break;
                    case REQUEST_VIDEO:
                        pathGuardado = guardarArchivoLocal(uri, "vid");
                        viewModel.setUrlVid(pathGuardado);
                        break;
                }
                if (pathGuardado != null) {
                    Toast.makeText(this, getString(R.string.file_saved, pathGuardado), Toast.LENGTH_SHORT).show();

                }
            }
        }
    }


    public void abrirSelectorArchivos(String tipoMime, int requestCode) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType(tipoMime);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, getString(R.string.select_file)), requestCode);

    }

    public String guardarArchivoLocal(Uri uri, String tipo) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);

            File dir = new File(getFilesDir(), "tareas_adjuntos");
            if (!dir.exists()) dir.mkdirs();

            // Crear nombre único
            String extension = "";
            String mime = getContentResolver().getType(uri);
            if (mime != null) {
                extension = mime.substring(mime.lastIndexOf("/") + 1);
            }
            File archivo = new File(dir, tipo + "_" + System.currentTimeMillis() + "." + extension);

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
            Toast.makeText(this, R.string.error_saving_file, Toast.LENGTH_SHORT).show();
            return null;
        }
    }

}
