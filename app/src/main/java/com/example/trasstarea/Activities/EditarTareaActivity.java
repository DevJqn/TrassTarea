package com.example.trasstarea.Activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.trasstarea.Fragments.TareaDatosFragment;
import com.example.trasstarea.Model.Tarea;
import com.example.trasstarea.Model.TareaEntity;
import com.example.trasstarea.R;
import com.example.trasstarea.ViewModel.CrearTareaViewModel;

public class EditarTareaActivity extends AppCompatActivity {

    private static final int REQUEST_DOC = 101;
    private static final int REQUEST_IMG = 102;
    private static final int REQUEST_AUDIO = 103;
    private static final int REQUEST_VIDEO = 104;

    public static final String EXTRA_TAREA = "tarea_a_editar";

    private CrearTareaViewModel viewModel;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_tarea);

        viewModel = new ViewModelProvider(this).get(CrearTareaViewModel.class);

        TareaEntity tareaEntity = (TareaEntity) getIntent().getSerializableExtra(EXTRA_TAREA);

        if (tareaEntity != null) {
            viewModel.setEsEdicion(true);
            viewModel.setTareaOriginalEntity(tareaEntity);
            viewModel.cargarDatosDesdeTarea(tareaEntity);
        }

        // Mostrar fragmento de datos
        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new TareaDatosFragment())
                    .commit();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                switch (requestCode) {
                    case REQUEST_DOC:
                        viewModel.setUrlDoc(uri.toString());
                        break;
                    case REQUEST_IMG:
                        viewModel.setUrlImg(uri.toString());
                        break;
                    case REQUEST_AUDIO:
                        viewModel.setUrlAud(uri.toString());
                        break;
                    case REQUEST_VIDEO:
                        viewModel.setUrlVid(uri.toString());
                        break;
                }
                Toast.makeText(this, getString(R.string.file_selected, uri.getLastPathSegment()), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void abrirSelectorArchivo(String tipoMime, int requestCode) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType(tipoMime);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, getString(R.string.select_file)), requestCode);

    }


}
