package com.example.trasstarea.Model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

import java.io.Serializable;
import java.util.Date;

@Entity(tableName = "tareas")
public class TareaEntity implements Serializable {


    @PrimaryKey(autoGenerate = true)
    private int id;

    @NonNull
    private String titulo;

    @NonNull
    private Date fechaCreacion;

    @NonNull
    private Date fechaFin;

    private int progreso = 0;

    private boolean prioritaria = false;

    private String descripcion;

    private String urlDoc;
    private String urlImg;
    private String urlAud;
    private String urlVid;

    // Constructor vacío requerido por Room
    public TareaEntity() {
    }

    // Constructor completo
    public TareaEntity(int id,
                       @NonNull String titulo,
                       @NonNull Date fechaCreacion,
                       @NonNull Date fechaFin,
                       int progreso,
                       boolean prioritaria,
                       String descripcion,
                       String urlDoc,
                       String urlImg,
                       String urlAud,
                       String urlVid) {
        this.id = id;
        this.titulo = titulo;
        this.fechaCreacion = fechaCreacion;
        this.fechaFin = fechaFin;
        this.progreso = progreso;
        this.prioritaria = prioritaria;
        this.descripcion = descripcion;
        this.urlDoc = urlDoc;
        this.urlImg = urlImg;
        this.urlAud = urlAud;
        this.urlVid = urlVid;
    }

    // --- Getters y Setters ---
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @NonNull
    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(@NonNull String titulo) {
        this.titulo = titulo;
    }

    @NonNull
    public Date getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(@NonNull Date fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    @NonNull
    public Date getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(@NonNull Date fechaFin) {
        this.fechaFin = fechaFin;
    }

    public int getProgreso() {
        return progreso;
    }

    public void setProgreso(int progreso) {
        this.progreso = progreso;
    }

    public boolean isPrioritaria() {
        return prioritaria;
    }

    public void setPrioritaria(boolean prioritaria) {
        this.prioritaria = prioritaria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getUrlDoc() {
        return urlDoc;
    }

    public void setUrlDoc(String urlDoc) {
        this.urlDoc = urlDoc;
    }

    public String getUrlImg() {
        return urlImg;
    }

    public void setUrlImg(String urlImg) {
        this.urlImg = urlImg;
    }

    public String getUrlAud() {
        return urlAud;
    }

    public void setUrlAud(String urlAud) {
        this.urlAud = urlAud;
    }

    public String getUrlVid() {
        return urlVid;
    }

    public void setUrlVid(String urlVid) {
        this.urlVid = urlVid;
    }
}
