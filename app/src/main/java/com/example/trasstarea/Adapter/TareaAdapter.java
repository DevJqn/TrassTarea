package com.example.trasstarea.Adapter;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trasstarea.Activities.DescripcionActivity;
import com.example.trasstarea.Activities.EditarTareaActivity;
import com.example.trasstarea.Model.TareaEntity;
import com.example.trasstarea.R;
import com.example.trasstarea.Repository.TareaRepository;
import com.example.trasstarea.Utils.Util;

import java.util.ArrayList;
import java.util.List;

public class TareaAdapter extends RecyclerView.Adapter<TareaAdapter.TareaViewHolder> {

    private List<TareaEntity> lista = new ArrayList<>();
    private final Context context;
    private final TareaRepository repository;

    public TareaAdapter(Context context, TareaRepository repository) {
        this.context = context;
        this.repository = repository;
    }

    @NonNull
    @Override
    public TareaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_nota, parent, false);
        return new TareaViewHolder(view);
    }

    private int lastPosition = -1;

    @Override
    public void onBindViewHolder(@NonNull TareaViewHolder holder, int position) {

        TareaEntity tarea = lista.get(position);

        // Título y progreso
        holder.tvTitulo.setText(tarea.getTitulo());
        holder.progressBar.setProgress(tarea.getProgreso());

        holder.ivIcono.setImageResource(
                tarea.isPrioritaria() ? R.mipmap.star_priority : R.mipmap.star_normal
        );

        // Tachado si completada
        if (tarea.getProgreso() >= 100) {
            holder.tvTitulo.setPaintFlags(
                    holder.tvTitulo.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG
            );
        } else {
            holder.tvTitulo.setPaintFlags(
                    holder.tvTitulo.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG)
            );
        }

        // --- NUEVO: mostrar fecha de fin ---
        if (tarea.getFechaFin() != null) {
            holder.tvFecha.setText(Util.formatearFecha(tarea.getFechaFin(), "dd/MM/yyyy"));
        } else {
            holder.tvFecha.setText("");
        }

        // --- NUEVO: mostrar días restantes ---
        long diasRestantes = Util.calcularDiasRestantes(tarea.getFechaFin());
        holder.tvDiasRestantes.setText(String.valueOf(diasRestantes));

        //Con esto evitamos que vuelva a aparecer la animacion al borrar una tarea
        if(position > lastPosition) {
            Animation animation = AnimationUtils.loadAnimation(holder.itemView.getContext(), R.anim.item_slide_right);
            holder.itemView.startAnimation(animation);
            lastPosition = position;
        }

        // Menu contextual
        holder.itemView.setOnLongClickListener(v -> {
            androidx.appcompat.widget.PopupMenu popup =
                    new androidx.appcompat.widget.PopupMenu(context, holder.itemView);

            popup.getMenuInflater().inflate(R.menu.menu_contextual_tarea, popup.getMenu());

            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();

                if (id == R.id.action_edit) {
                    Intent intent = new Intent(context, EditarTareaActivity.class);
                    intent.putExtra("tarea_a_editar", tarea);
                    context.startActivity(intent);
                    return true;

                } else if (id == R.id.action_delete) {
                    new AlertDialog.Builder(context)
                            .setTitle(R.string.delete_task)
                            .setMessage(context.getString(R.string.confirm_delete) + " \"" + tarea.getTitulo() + "\"?")
                            .setPositiveButton(R.string.delete, (dialog, which) -> {
                                repository.eliminarTarea(tarea);
                            })
                            .setNegativeButton(R.string.cancel, null)
                            .show();
                    return true;
                }
                return false;
            });

            popup.show();
            return true;
        });
        Util.aplicarFuente(context, holder.tvTitulo, holder.tvFecha, holder.tvDiasRestantes);
        // Abrir DescripcionActivity al pulsar la tarea
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, DescripcionActivity.class);
            intent.putExtra(DescripcionActivity.EXTRA_TAREA, tarea); // usar la constante
            context.startActivity(intent);
        });



    }


    @Override
    public int getItemCount() {
        return lista.size();
    }

    public void actualizarLista(List<TareaEntity> nuevaLista) {
        lista = nuevaLista;
        notifyDataSetChanged();
    }

    static class TareaViewHolder extends RecyclerView.ViewHolder {

        TextView tvFecha;
        TextView tvDiasRestantes;
        TextView tvTitulo;
        ProgressBar progressBar;
        ImageView ivIcono;

        public TareaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tvTitulo);
            progressBar = itemView.findViewById(R.id.progressBar);
            ivIcono = itemView.findViewById(R.id.ivIcono);
            tvFecha = itemView.findViewById(R.id.tvFecha);
            tvDiasRestantes = itemView.findViewById(R.id.tvDiasRestantes);
        }
    }
}







