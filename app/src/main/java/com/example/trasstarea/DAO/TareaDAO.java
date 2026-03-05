package com.example.trasstarea.DAO;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.trasstarea.Model.TareaEntity;

import java.util.List;

@Dao
public interface TareaDAO {

    @Insert
    long insert(TareaEntity tarea);

    @Update
    void update(TareaEntity tarea);

    @Delete
    void delete(TareaEntity tarea);

    @Query("SELECT * FROM tareas")
    LiveData<List<TareaEntity>> getAllTareas();

    @Query("SELECT * FROM tareas WHERE prioritaria = 1")
    LiveData<List<TareaEntity>> getTareasPrioritarias();
}


