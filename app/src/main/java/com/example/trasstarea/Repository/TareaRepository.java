package com.example.trasstarea.Repository;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.room.Room;

import com.example.trasstarea.DAO.TareaDAO;
import com.example.trasstarea.Database.AppDatabase;
import com.example.trasstarea.Model.TareaEntity;
import com.example.trasstarea.Utils.Util;

import java.util.List;

public class TareaRepository {

    private static TareaRepository instance;
    private final TareaDAO tareaDao;
    private final Context context;

    private TareaRepository(Context context) {

        this.context = context.getApplicationContext();

        AppDatabase db = Room.databaseBuilder(this.context,
                        AppDatabase.class, "tareas.db")
                .allowMainThreadQueries()
                .build();

        tareaDao = db.tareaDao();
    }

    public static synchronized TareaRepository getInstance(Context context) {
        if (instance == null) {
            instance = new TareaRepository(context);
        }
        return instance;
    }

    // =========================
    // INSERTAR
    // =========================

    public long insertarTarea(TareaEntity tarea) {

        long id = tareaDao.insert(tarea);

        if (id != -1) {
            tarea.setId((int) id);
            Util.guardarTareaEnFichero(context, tarea);
        }

        return id;
    }

    // =========================
    // ACTUALIZAR
    // =========================

    public void actualizarTarea(TareaEntity tarea) {

        tareaDao.update(tarea);
        Util.actualizarTareaEnFichero(context, tarea);
    }

    // =========================
    // ELIMINAR
    // =========================

    public void eliminarTarea(TareaEntity tarea) {

        tareaDao.delete(tarea);
        Util.eliminarTareaEnFichero(context, tarea);
    }

    // =========================
    // CONSULTAS
    // =========================

    public LiveData<List<TareaEntity>> getAllTareasLive() {
        return tareaDao.getAllTareas();
    }

    public LiveData<List<TareaEntity>> getTareasPrioritariasLive() {
        return tareaDao.getTareasPrioritarias();
    }

    public List<TareaEntity> getAllTareas() {
        return tareaDao.getAllTareas().getValue();
    }

    public List<TareaEntity> getTareasPrioritarias() {
        return tareaDao.getTareasPrioritarias().getValue();
    }
}




