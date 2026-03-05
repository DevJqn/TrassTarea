package com.example.trasstarea.Misc;

import android.graphics.Paint;
import android.graphics.Path;

public class Figura {

    private float x, y;
    private float vx, vy;
    private int size;
    private String tipo;

    private Paint paint;
    private Path path;

    private float rotation = 0f;     // ángulo actual en grados
    private float rotationSpeed;     // velocidad de giro en grados por frame

    public Figura(float x, float y, float vx, float vy, int size, String tipo, Paint paint) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.size = size;
        this.tipo = tipo;
        this.paint = paint;
        this.path = new Path();

        // asignar una velocidad de rotación aleatoria entre -3 y 3 grados
        this.rotationSpeed = (float)(Math.random() * 6 - 3);
    }

    public void mover(int ancho, int alto) {
        x += vx;
        y += vy;

        // Rebote horizontal
        if (x < size) {
            x = size;       // aseguramos que no quede fuera
            vx *= -1;       // invertimos velocidad
        } else if (x > ancho - size) {
            x = ancho - size;
            vx *= -1;
        }

        // Rebote vertical
        if (y < size) {
            y = size;
            vy *= -1;
        } else if (y > alto - size) {
            y = alto - size;
            vy *= -1;
        }

        // Girar la figura
        rotation += rotationSpeed;
        if (rotation > 360) rotation -= 360;
        if (rotation < 0) rotation += 360;
    }

    public float getX(){ return x; }
    public float getY(){ return y; }

    public int getSize(){ return size; }

    public String getTipo(){ return tipo; }

    public Paint getPaint(){ return paint; }

    public Path getPath(){ return path; }

    public void setPath(Path path){
        this.path = path;
    }

    public float getRotation() {
        return rotation;
    }
}
