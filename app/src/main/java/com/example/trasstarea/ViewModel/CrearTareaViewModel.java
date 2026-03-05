package com.example.trasstarea.ViewModel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.trasstarea.Model.TareaEntity;

import java.util.Date;

public class CrearTareaViewModel extends ViewModel {

    private String urlDoc;
    private String urlImg;
    private String urlAud;
    private String urlVid;

    private final MutableLiveData<String> titulo = new MutableLiveData<>();
    private final MutableLiveData<Date> fechaCreacion = new MutableLiveData<>();
    private final MutableLiveData<Date> fechaFin = new MutableLiveData<>();
    private final MutableLiveData<Integer> progreso = new MutableLiveData<>();
    private final MutableLiveData<Boolean> prioritaria = new MutableLiveData<>();
    private final MutableLiveData<String> descripcion = new MutableLiveData<>();
    private final MutableLiveData<Boolean> esEdicion = new MutableLiveData<>(false);

    private TareaEntity tareaOriginalEntity;

    // --- URLs ---
    public String getUrlDoc() { return urlDoc; }
    public void setUrlDoc(String urlDoc) { this.urlDoc = urlDoc; }
    public String getUrlImg() { return urlImg; }
    public void setUrlImg(String urlImg) { this.urlImg = urlImg; }
    public String getUrlAud() { return urlAud; }
    public void setUrlAud(String urlAud) { this.urlAud = urlAud; }
    public String getUrlVid() { return urlVid; }
    public void setUrlVid(String urlVid) { this.urlVid = urlVid; }

    // --- LiveData getters/setters ---
    public LiveData<String> getTitulo() { return titulo; }
    public void setTitulo(String t) { titulo.setValue(t); }
    public LiveData<Date> getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(Date d) { fechaCreacion.setValue(d); }
    public LiveData<Date> getFechaFin() { return fechaFin; }
    public void setFechaFin(Date d) { fechaFin.setValue(d); }
    public LiveData<Integer> getProgreso() { return progreso; }
    public void setProgreso(int p) { progreso.setValue(p); }
    public LiveData<Boolean> getPrioritaria() { return prioritaria; }
    public void setPrioritaria(boolean b) { prioritaria.setValue(b); }
    public LiveData<String> getDescripcion() { return descripcion; }
    public void setDescripcion(String d) { descripcion.setValue(d); }
    public LiveData<Boolean> getEsEdicion() { return esEdicion; }
    public void setEsEdicion(boolean b) { esEdicion.setValue(b); }

    // --- Métodos para edición ---
    public void setTareaOriginalEntity(TareaEntity tarea) {
        this.tareaOriginalEntity = tarea;
        if (tarea != null) {
            setTitulo(tarea.getTitulo());
            setFechaCreacion(tarea.getFechaCreacion());
            setFechaFin(tarea.getFechaFin());
            setProgreso(tarea.getProgreso());
            setPrioritaria(tarea.isPrioritaria());
            setDescripcion(tarea.getDescripcion());
            setUrlDoc(tarea.getUrlDoc());
            setUrlImg(tarea.getUrlImg());
            setUrlAud(tarea.getUrlAud());
            setUrlVid(tarea.getUrlVid());
            setEsEdicion(true);
        }
    }

    public void cargarDatosDesdeTarea(TareaEntity tarea) { setTareaOriginalEntity(tarea); }

    public TareaEntity getTareaOriginalEntity() {
        if (tareaOriginalEntity == null) return null;
        tareaOriginalEntity.setTitulo(titulo.getValue());
        tareaOriginalEntity.setFechaCreacion(fechaCreacion.getValue());
        tareaOriginalEntity.setFechaFin(fechaFin.getValue());
        tareaOriginalEntity.setProgreso(progreso.getValue() != null ? progreso.getValue() : 0);
        tareaOriginalEntity.setPrioritaria(prioritaria.getValue() != null && prioritaria.getValue());
        tareaOriginalEntity.setDescripcion(descripcion.getValue());
        tareaOriginalEntity.setUrlDoc(urlDoc);
        tareaOriginalEntity.setUrlImg(urlImg);
        tareaOriginalEntity.setUrlAud(urlAud);
        tareaOriginalEntity.setUrlVid(urlVid);
        return tareaOriginalEntity;
    }
}


