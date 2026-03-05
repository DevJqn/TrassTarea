package com.example.trasstarea.Activities;

import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.trasstarea.Fragments.MultimediaDialogFragment;
import com.example.trasstarea.Model.TareaEntity; // <-- cambio aquí
import com.example.trasstarea.R;

import java.io.File;

public class DescripcionActivity extends AppCompatActivity {

    public static final String EXTRA_TAREA = "tarea_a_mostrar";

    private TextView etDescripcionDetalle;

    private ImageView ivDoc, ivImg, ivAudio, ivVideo;
    private TextView tvDocNombre, tvImgNombre, tvAudioNombre, tvVideoNombre;
    private Button btnVolverDetalle;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_descripcion);

        // Referencias del layout
        etDescripcionDetalle = findViewById(R.id.etDescripcionDetalle);

        ivDoc = findViewById(R.id.ivDoc);
        ivImg = findViewById(R.id.ivImg);
        ivAudio = findViewById(R.id.ivAudio);
        ivVideo = findViewById(R.id.ivVideo);

        tvDocNombre = findViewById(R.id.tvDocNombre);
        tvImgNombre = findViewById(R.id.tvImgNombre);
        tvAudioNombre = findViewById(R.id.tvAudioNombre);
        tvVideoNombre = findViewById(R.id.tvVideoNombre);

        btnVolverDetalle = findViewById(R.id.btnVolverDetalle);

        // Obtenemos la tarea
        TareaEntity tarea = (TareaEntity) getIntent().getSerializableExtra(EXTRA_TAREA); // <-- cambio aquí
        if (tarea == null) {
            finish();
            return;
        }

        // Mostramos descripción
        etDescripcionDetalle.setText(tarea.getDescripcion());

        // Mostramos archivos con icono y nombre
        mostrarArchivo(ivDoc, tvDocNombre, tarea.getUrlDoc(), android.R.drawable.ic_menu_agenda, "Documento");
        mostrarArchivo(ivImg, tvImgNombre, tarea.getUrlImg(), android.R.drawable.ic_menu_gallery, "Imagen");
        mostrarArchivo(ivAudio, tvAudioNombre, tarea.getUrlAud(), android.R.drawable.ic_media_play, "Audio");
        mostrarArchivo(ivVideo, tvVideoNombre, tarea.getUrlVid(), android.R.drawable.ic_menu_slideshow, "Vídeo");

        // Botón volver
        btnVolverDetalle.setOnClickListener(v -> finish());
    }

    private void mostrarArchivo(ImageView icon, TextView text, String ruta, int drawableId, String tipo) {
        if (ruta != null && !ruta.isEmpty()) {
            File archivo = new File(ruta);
            text.setText(archivo.getName());
            icon.setImageResource(drawableId);
            icon.setAlpha(1.0f); // activo
            icon.setOnClickListener(v -> {
                MultimediaDialogFragment dialog = MultimediaDialogFragment.newInstance(tipo, ruta);
                dialog.show(getSupportFragmentManager(), "multimediaDialog");
            });
        } else {
            text.setText(R.string.no_file);
            icon.setImageResource(drawableId);
            icon.setAlpha(0.3f); // icono deshabilitado visualmente
            icon.setOnClickListener(null);
        }
    }


}



