package com.example.trasstarea.Utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Environment;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.preference.PreferenceManager;

import com.example.trasstarea.Model.Tarea;
import com.example.trasstarea.Model.TareaEntity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.InputStreamReader;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class Util {

    public static String formatearFecha(Date fecha, String formato) {
        if (fecha == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat(formato);
        return sdf.format(fecha);
    }

    public static Date parsearFecha(String fechaStr, String formato) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(formato);
            return sdf.parse(fechaStr);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void ordenarListaEntity(List<TareaEntity> lista,
                                          String criterio,
                                          boolean asc) {

        if (lista == null || lista.isEmpty()) return;

        Comparator<TareaEntity> comparator;

        switch (criterio) {

            // Alfabético
            case "titulo":
                comparator = Comparator.comparing(
                        TareaEntity::getTitulo,
                        String.CASE_INSENSITIVE_ORDER
                );
                break;

            // Fecha de creación
            case "fecha":
                comparator = Comparator.comparing(
                        TareaEntity::getFechaCreacion
                );
                break;

            // Días restantes (calculado)
            case "dias":
                comparator = (t1, t2) -> {
                    long d1 = calcularDiasRestantes(t1.getFechaFin());
                    long d2 = calcularDiasRestantes(t2.getFechaFin());
                    return Long.compare(d1, d2);
                };
                break;

            // Progreso
            case "progreso":
                comparator = Comparator.comparingInt(
                        TareaEntity::getProgreso
                );
                break;

            default:
                comparator = Comparator.comparing(
                        TareaEntity::getFechaCreacion
                );
                break;
        }

        if (!asc) {
            comparator = comparator.reversed();
        }

        Collections.sort(lista, comparator);
    }


    // ===============================
// FICHEROS - ROOM SINCRONIZADO
// ===============================

    private static File obtenerFicheroTareas(Context context) {

        boolean usarSD = obtenerBooleano(context, "sd", false);

        File directorio;

        if (usarSD && Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
            directorio = context.getExternalFilesDir(null);
        } else {
            directorio = context.getFilesDir();
        }

        return new File(directorio, "tareas.json");
    }

    // Leer todas las tareas del fichero
    public static JSONArray leerTareasJSON(Context context) {

        try {

            File archivo = obtenerArchivoTareas(context);
            if (archivo == null || !archivo.exists()) {
                return new JSONArray();
            }

            FileInputStream fis = new FileInputStream(archivo);
            InputStreamReader isr = new InputStreamReader(fis);
            BufferedReader br = new BufferedReader(isr);

            StringBuilder sb = new StringBuilder();
            String linea;

            while ((linea = br.readLine()) != null) {
                sb.append(linea);
            }

            br.close();

            return new JSONArray(sb.toString());

        } catch (Exception e) {
            e.printStackTrace();
        }

        return new JSONArray();
    }


    // Guardar JSONArray completo
    private static void guardarJSONArray(Context context, JSONArray array) {

        try {
            File fichero = obtenerFicheroTareas(context);

            FileWriter writer = new FileWriter(fichero, false);
            writer.write(array.toString());
            writer.flush();
            writer.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

// ===============================
// INSERTAR
// ===============================

    public static void guardarTareaEnFichero(Context context, TareaEntity tarea) {

        try {

            File archivo = obtenerArchivoTareas(context);
            if (archivo == null) return;

            JSONArray array = leerTareasJSON(context);

            JSONObject obj = new JSONObject();
            obj.put("id", tarea.getId());
            obj.put("titulo", tarea.getTitulo());
            obj.put("descripcion", tarea.getDescripcion());
            obj.put("fechaCreacion", tarea.getFechaCreacion().getTime());
            obj.put("fechaFin", tarea.getFechaFin().getTime());
            obj.put("progreso", tarea.getProgreso());
            obj.put("prioritaria", tarea.isPrioritaria());

            array.put(obj);

            FileWriter writer = new FileWriter(archivo);
            writer.write(array.toString());
            writer.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


// ===============================
// ACTUALIZAR
// ===============================

    public static void actualizarTareaEnFichero(Context context, TareaEntity tarea) {

        try {

            File archivo = obtenerArchivoTareas(context);
            if (archivo == null || !archivo.exists()) return;

            JSONArray array = leerTareasJSON(context);

            for (int i = 0; i < array.length(); i++) {

                JSONObject obj = array.getJSONObject(i);

                if (obj.getInt("id") == tarea.getId()) {

                    obj.put("titulo", tarea.getTitulo());
                    obj.put("descripcion", tarea.getDescripcion());
                    obj.put("fechaCreacion", tarea.getFechaCreacion().getTime());
                    obj.put("fechaFin", tarea.getFechaFin().getTime());
                    obj.put("progreso", tarea.getProgreso());
                    obj.put("prioritaria", tarea.isPrioritaria());

                    break;
                }
            }

            FileWriter writer = new FileWriter(archivo);
            writer.write(array.toString());
            writer.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


// ===============================
// ELIMINAR
// ===============================

    public static void eliminarTareaEnFichero(Context context, TareaEntity tarea) {

        try {

            File archivo = obtenerArchivoTareas(context);
            if (archivo == null || !archivo.exists()) return;

            JSONArray array = leerTareasJSON(context);
            JSONArray nuevoArray = new JSONArray();

            for (int i = 0; i < array.length(); i++) {

                JSONObject obj = array.getJSONObject(i);

                if (obj.getInt("id") != tarea.getId()) {
                    nuevoArray.put(obj);
                }
            }

            FileWriter writer = new FileWriter(archivo);
            writer.write(nuevoArray.toString());
            writer.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }





    public static long calcularDiasRestantes(Date fechaFin) {
        if (fechaFin == null) return 0;

        long diffMillis = fechaFin.getTime() - new Date().getTime();
        return Math.max(TimeUnit.MILLISECONDS.toDays(diffMillis), 0);
    }

    public static SharedPreferences getPrefs(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context);
    }

    public static void guardarBooleano(Context context, String clave, boolean valor) {
        SharedPreferences prefs = getPrefs(context);
        prefs.edit().putBoolean(clave, valor).apply();
    }

    public static boolean obtenerBooleano(Context context, String clave, boolean valorPorDefecto) {
        SharedPreferences prefs = getPrefs(context);
        return prefs.getBoolean(clave, valorPorDefecto);
    }

    public static void mostrarToast(Context context, String mensaje) {
        Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show();
    }

    public static void mostrarAlerta(Context context, String titulo, String mensaje) {
        new AlertDialog.Builder(context)
                .setTitle(titulo)
                .setMessage(mensaje)
                .setPositiveButton("OK", null)
                .show();
    }

    public static List<Tarea> filtrarPrioritarias(List<Tarea> lista) {
        List<Tarea> result = new ArrayList<>();
        if (lista == null) return result;
        for (Tarea t : lista) {
            if (t.isPrioritaria()) result.add(t);
        }
        return result;
    }

    public static List<Tarea> crearListaTareasEjemplo() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        List<Tarea> tareas = new ArrayList<>();
        Date hoy = new Date();

        try {
            tareas.add(new Tarea("Comprar pan", hoy, sdf.parse("15/12/2025"), 20, "Se debe comprar pan fresco.", true));
            tareas.add(new Tarea("Tarea Android", hoy, sdf.parse("18/12/2025"), 50, "Practicar fragmentos.", true));
            tareas.add(new Tarea("Estudiar Java", hoy, sdf.parse("20/12/2025"), 80, "Repasar conceptos.", false));
            tareas.add(new Tarea("Hacer ejercicio", hoy, sdf.parse("14/12/2025"), 10, "Rutina de cardio.", false));
            tareas.add(new Tarea("Comprar frutas", hoy, sdf.parse("16/12/2025"), 0, "Manzanas, naranjas, plátanos.", false));
            tareas.add(new Tarea("Limpiar la casa", hoy, sdf.parse("17/12/2025"), 25, "Limpiar habitaciones.", true));
        } catch (Exception e) {
            e.printStackTrace();
        }

        return tareas;
    }

    public static boolean isTemaClaro(Context context) {
        return getPrefs(context).getBoolean("tema", true);
    }

    public static String getFuente(Context context) {
        return getPrefs(context).getString("fuente", "Mediana");
    }

    public static String getCriterio(Context context) {
        return getPrefs(context).getString("criterio", "titulo");
    }

    public static void setTema(Context context, boolean claro) {
        getPrefs(context).edit().putBoolean("tema", claro).apply();
    }

    public static void setFuente(Context context, String fuente) {
        getPrefs(context).edit().putString("fuente", fuente).apply();
    }

    public static void setCriterio(Context context, String criterio) {
        getPrefs(context).edit().putString("criterio", criterio).apply();
    }

    // Aplicar tamaño de fuente a TextViews según preferencia
    public static void aplicarFuente(Context context, TextView... textViews) {
        String fuente = getFuente(context);
        float tamaño = 0f;
        switch(fuente){
            case "Pequeña":
                tamaño = 12f;
                break;
            case "Grande":
                tamaño = 22f;
                break;
            default:
                tamaño = 16f;
                break;
        }
        for (TextView tv : textViews) {
            tv.setTextSize(tamaño);
        }
    }

    // Aplicar colores según tema (modo claro/oscuro)
    public static void aplicarTema(boolean temaClaro, TextView... textViews) {
        int colorTexto = temaClaro ? 0xFF000000 : 0xFFFFFFFF; // negro/blanco
        for (TextView tv : textViews) {
            tv.setTextColor(colorTexto);
        }
    }

    // Ordenar lista de tareas según criterio
    public static void ordenarLista(List<Tarea> lista, String criterio, boolean asc) {

        Comparator<Tarea> comparator;

        switch (criterio) {
            case "fecha":
                comparator = Comparator.comparing(Tarea::getFechaFin);
                break;
            case "dias":
                comparator = Comparator.comparing(
                        t -> Util.calcularDiasRestantes(t.getFechaFin())
                );
                break;

            case "progreso":
                comparator = Comparator.comparing(Tarea::getProgreso);
                break;
            default:
                comparator = Comparator.comparing(Tarea::getTitulo, String.CASE_INSENSITIVE_ORDER);
        }

        if (!asc) {
            comparator = comparator.reversed();
        }

        Collections.sort(lista, comparator);
    }

    public static void aplicarModoTema(Context context) {
        boolean claro = isTemaClaro(context);

        AppCompatDelegate.setDefaultNightMode(
                claro
                        ? AppCompatDelegate.MODE_NIGHT_NO
                        : AppCompatDelegate.MODE_NIGHT_YES
        );
    }

    public static void aplicarPreferenciasGlobales(AppCompatActivity activity) {
        // Tema
        aplicarModoTema(activity);
    }

    private static File obtenerArchivoTareas(Context context) {

        SharedPreferences prefs =
                PreferenceManager.getDefaultSharedPreferences(context);

        boolean usarSD = prefs.getBoolean("sd", false);

        File directorio;

        if (usarSD) {
            directorio = context.getExternalFilesDir(null);
        } else {
            directorio = context.getFilesDir();
        }

        if (directorio == null) return null;

        return new File(directorio, "tareas.json");
    }



}

