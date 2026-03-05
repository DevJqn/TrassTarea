package com.example.trasstarea.Model;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class Tarea implements Serializable {

    private String urlDoc;   // ruta del archivo documento
    private String urlImg;   // ruta del archivo imagen
    private String urlAud;   // ruta del archivo audio
    private String urlVid;   // ruta del archivo vídeo


    private String id = UUID.randomUUID().toString();
    private String titulo;
    private Date fechaCreacion;
    private Date fechaFin;
    private int progreso; // 0 a 100
    private String contenido;
    private boolean prioritaria;

    public Tarea(String titulo,
                 Date fechaCreacion,
                 Date fechaFin,
                 int progreso,
                 String contenido,
                 boolean prioritaria) {

        this.titulo = titulo;
        this.fechaCreacion = fechaCreacion;
        this.fechaFin = fechaFin;
        this.progreso = progreso;
        this.contenido = contenido;
        this.prioritaria = prioritaria;
    }

    public Tarea(String id,
                 String titulo,
                 String contenido,
                 Date fechaCreacion,
                 Date fechaFin,
                 int progreso,
                 boolean prioritaria,
                 String urlDoc,
                 String urlImg,
                 String urlAud,
                 String urlVid) {
        this.id = id;
        this.titulo = titulo;
        this.contenido = contenido;
        this.fechaCreacion = fechaCreacion;
        this.fechaFin = fechaFin;
        this.progreso = progreso;
        this.prioritaria = prioritaria;
        this.urlDoc = urlDoc;
        this.urlImg = urlImg;
        this.urlAud = urlAud;
        this.urlVid = urlVid;
    }

    public Tarea(){

    }

    /* -------------------- GETTERS -------------------- */

    public String getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public Date getFechaCreacion() {
        return fechaCreacion;
    }

    public Date getFechaFin() {
        return fechaFin;
    }

    public int getProgreso() {
        return progreso;
    }

    public String getContenido() {
        return contenido;
    }

    public boolean isPrioritaria() {
        return prioritaria;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setFechaCreacion(Date fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public void setFechaFin(Date fechaFin) {
        this.fechaFin = fechaFin;
    }

    public void setProgreso(int progreso) {
        this.progreso = progreso;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public void setPrioritaria(boolean prioritaria) {
        this.prioritaria = prioritaria;
    }

    /* -------------------- LÓGICA -------------------- */

    /**
     * Días restantes desde HOY hasta la fecha de fin,
     * teniendo en cuenta el rango creación → fin
     */
    public long getDiasRestantes() {
        if (fechaFin == null) return 0;

        Calendar hoy = Calendar.getInstance();
        hoy.set(Calendar.HOUR_OF_DAY, 0);
        hoy.set(Calendar.MINUTE, 0);
        hoy.set(Calendar.SECOND, 0);
        hoy.set(Calendar.MILLISECOND, 0);

        Calendar fin = Calendar.getInstance();
        fin.setTime(fechaFin);
        fin.set(Calendar.HOUR_OF_DAY, 0);
        fin.set(Calendar.MINUTE, 0);
        fin.set(Calendar.SECOND, 0);
        fin.set(Calendar.MILLISECOND, 0);

        long diffMillis = fin.getTimeInMillis() - hoy.getTimeInMillis();
        long dias = TimeUnit.MILLISECONDS.toDays(diffMillis);

        return Math.max(dias, 0);
    }



    public String getFechaFinString() {
        if (fechaFin == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        return sdf.format(fechaFin);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tarea)) return false;
        Tarea tarea = (Tarea) o;
        return id.equals(tarea.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public String getUrlDoc() {
        return urlDoc;
    }

    public String getUrlImg() {
        return urlImg;
    }

    public String getUrlAud() {
        return urlAud;
    }

    public String getUrlVid() {
        return urlVid;
    }

    public void setUrlDoc(String urlDoc) {
        this.urlDoc = urlDoc;
    }

    public void setUrlImg(String urlImg) {
        this.urlImg = urlImg;
    }

    public void setUrlAud(String urlAud) {
        this.urlAud = urlAud;
    }

    public void setUrlVid(String urlVid) {
        this.urlVid = urlVid;
    }

    public void setId(String id) {
        this.id = id;
    }

}
