package com.example.trasstarea.Database;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.example.trasstarea.Converters.Converters;
import com.example.trasstarea.DAO.TareaDAO;
import com.example.trasstarea.Model.TareaEntity;

@Database(entities = {TareaEntity.class}, version = 1)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {
    public abstract TareaDAO tareaDao();
}

