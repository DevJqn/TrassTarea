
package com.example.trasstarea.Fragments;

import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.trasstarea.R;

import java.io.File;

public class MultimediaDialogFragment extends DialogFragment {

    private static final String ARG_TIPO = "tipo";
    private static final String ARG_RUTA = "ruta";
    private MediaPlayer mediaPlayer;

    public static MultimediaDialogFragment newInstance(String tipo, String ruta) {
        MultimediaDialogFragment fragment = new MultimediaDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_TIPO, tipo);
        args.putString(ARG_RUTA, ruta);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_multimedia_dialog, container, false);

        String tipo = getArguments().getString(ARG_TIPO);
        String ruta = getArguments().getString(ARG_RUTA);

        TextView tvTitulo = view.findViewById(R.id.tvTitulo);
        ImageView ivCerrar = view.findViewById(R.id.ivCerrar);

        ivCerrar.setOnClickListener(v -> dismiss());

        // Ocultamos todos los contenedores y mostramos solo el correcto
        View layoutImagen = view.findViewById(R.id.layoutImagen);
        View layoutVideo = view.findViewById(R.id.layoutVideo);
        View layoutAudio = view.findViewById(R.id.layoutAudio);
        View layoutDoc = view.findViewById(R.id.layoutDoc);

        layoutImagen.setVisibility(View.GONE);
        layoutVideo.setVisibility(View.GONE);
        layoutAudio.setVisibility(View.GONE);
        layoutDoc.setVisibility(View.GONE);

        File archivo = new File(ruta);

        switch (tipo) {
            case "Imagen":
                tvTitulo.setText(getString(R.string.image_1));
                layoutImagen.setVisibility(View.VISIBLE);
                ImageView iv = view.findViewById(R.id.ivDialogImagen);
                iv.setImageURI(Uri.fromFile(archivo));
                break;

            case "Vídeo":
                tvTitulo.setText(getString(R.string.video_1));
                layoutVideo.setVisibility(View.VISIBLE);
                VideoView vv = view.findViewById(R.id.vvDialogVideo);
                vv.setVideoURI(Uri.fromFile(archivo));
                vv.setMediaController(new MediaController(getContext()));
                vv.start();
                break;

            case "Audio":
                tvTitulo.setText(getString(R.string.audio_1));
                layoutAudio.setVisibility(View.VISIBLE);

                // Evitar duplicados
                if (layoutAudio instanceof ViewGroup) {
                    ViewGroup contenedor = (ViewGroup) layoutAudio;
                    contenedor.removeAllViews();

                    // Liberar reproductor anterior
                    if (mediaPlayer != null) {
                        mediaPlayer.release();
                    }

                    mediaPlayer = MediaPlayer.create(getContext(), Uri.fromFile(archivo));

                    // Botones de play y pausa
                    Button btnPlay = new Button(getContext());
                    btnPlay.setText(getString(R.string.play_aud));

                    Button btnPause = new Button(getContext());
                    btnPause.setText(getString(R.string.pause_aud));

                    Button btnStop = new Button(getContext());
                    btnStop.setText(getString(R.string.stop_aud));

                    btnPlay.setOnClickListener(v -> {
                        if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
                            mediaPlayer.start();
                        }
                    });

                    btnPause.setOnClickListener(v -> {
                        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                            mediaPlayer.pause();
                        }
                    });

                    btnStop.setOnClickListener(v -> {
                        if (mediaPlayer != null) {
                            mediaPlayer.stop();
                            mediaPlayer.release();
                            mediaPlayer = MediaPlayer.create(getContext(), Uri.fromFile(archivo));
                        }
                    });

                    contenedor.addView(btnPlay);
                    contenedor.addView(btnPause);
                    contenedor.addView(btnStop);
                }

                break;

            case "Documento":
                tvTitulo.setText(getString(R.string.doc_1));
                // Ocultamos el layout del documento en el fragment
                layoutDoc.setVisibility(View.GONE);

                // Obtenemos URI con FileProvider
                Uri uriDoc = androidx.core.content.FileProvider.getUriForFile(
                        requireContext(),
                        requireContext().getPackageName() + ".fileprovider",
                        archivo
                );

                // Creamos un chooser para abrir apps que manejen documentos
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(uriDoc, "application/*");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                Intent chooser = Intent.createChooser(intent, getString(R.string.open_document_with));

                try {
                    startActivity(chooser);
                    // Cerramos el fragment ya que abrimos el documento externamente
                    dismiss();
                } catch (Exception e) {
                    Toast.makeText(getContext(), getString(R.string.no_app_available), Toast.LENGTH_SHORT).show();
                }
                break;
        }

        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Aquí puedes parar audio o vídeo si lo deseas
    }


}