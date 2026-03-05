package com.example.trasstarea.Activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Point;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.view.WindowCompat;
import androidx.preference.PreferenceManager;

import com.example.trasstarea.Misc.Figura;
import com.example.trasstarea.R;
import com.example.trasstarea.Utils.Util;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity{

    private Button btnEmpezar;
    private ImageView ivLogo;
    private TextView tvEslogan;
    private final List<Figura> figuras = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Util.aplicarModoTema(this);

        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_main);

        btnEmpezar = findViewById(R.id.btnEmpezar);
        ivLogo = findViewById(R.id.myImageView);
        tvEslogan = findViewById(R.id.textViewEslog);

        btnEmpezar.setOnClickListener(v ->
                startActivity(new Intent(this, ListadoTareasActivity.class))
        );

        Animation logoAnim = AnimationUtils.loadAnimation(this, R.anim.logo_anim);
        Animation sloganAnim = AnimationUtils.loadAnimation(this, R.anim.slogan_anim);

        ivLogo.startAnimation(logoAnim);
        tvEslogan.startAnimation(sloganAnim);

        //Obtenemos el fondo

        ConstraintLayout fondo = findViewById(R.id.main);

        //Creamos el lienzo que tendrá las figuras
        Lienzo lienzo = new Lienzo(this);

        //Lo añadimos al layout para que sea el fondo (0 para que quede detrás del botón)
        fondo.addView(lienzo, 0);
    }

    ////////////////////////////////////////// CLASE LIENZO //////////////////////////////////////////////

    public class Lienzo extends View {

        private ExecutorService executor = Executors.newFixedThreadPool(12); //Pool de 12 hilos para las 12 figuras
        private Random random = new Random();

        public Lienzo(Context context) {
            super(context);
        }

        private Path crearFormaCentrada(Figura f) {
            Path path = new Path();
            int size = f.getSize();

            switch(f.getTipo()) {
                case "circle":
                    // Círculo centrado en 0,0
                    path.addCircle(0, 0, size, Path.Direction.CCW);
                    break;

                case "square":
                    // Cuadrado centrado en 0,0
                    path.addRect(-size / 2f, -size / 2f,
                            size / 2f, size / 2f,
                            Path.Direction.CCW);
                    break;

                case "triangle":
                    // Triángulo centrado en 0,0
                    path.addPath(creaTrianguloCentrada(size));
                    break;

                case "star":
                    // Estrella centrada en 0,0
                    path.addPath(creaEstrellaCentrada(size));
                    break;
            }

            return path;
        }

        private Path creaTrianguloCentrada(int radio) {
            Path triangle = new Path();
            float angleOffset = -90; // hace que la punta mire hacia arriba
            for (int i = 0; i < 3; i++) {
                double angleRad = Math.toRadians(angleOffset + i * 120);
                float px = (float)(radio * Math.cos(angleRad));
                float py = (float)(radio * Math.sin(angleRad));
                if (i == 0) triangle.moveTo(px, py);
                else triangle.lineTo(px, py);
            }
            triangle.close(); // cierra el triángulo
            return triangle;
        }

        private Path creaEstrellaCentrada(int radio) {
            Path star = new Path();
            int points = 5; // estrella de 5 puntas
            for (int i = 0; i < points * 2; i++) {
                double angleDeg = i * 360.0 / (points * 2) - 90;
                double r = (i % 2 == 0) ? radio : radio / 2.0;
                double angleRad = Math.toRadians(angleDeg);
                float px = (float)(r * Math.cos(angleRad));
                float py = (float)(r * Math.sin(angleRad));
                if (i == 0) star.moveTo(px, py);
                else star.lineTo(px, py);
            }
            star.close(); // cierra la estrella
            return star;
        }

        //Esto se ejecuta cuando la vista se muestra por primera vez
        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            // Recorremos la lista de figuras y las dibujamos
            for (Figura f : figuras) {

                // Creamos el path centrado en (0,0)
                Path path = crearFormaCentrada(f);

                // Guardamos el estado actual del canvas
                canvas.save();

                // Movemos el canvas al centro de la figura
                canvas.translate(f.getX(), f.getY());

                // Rotamos el canvas según el ángulo de la figura
                canvas.rotate(f.getRotation());

                // Dibujamos el path centrado en (0,0)
                canvas.drawPath(path, f.getPaint());

                // Restauramos el canvas para que las demás figuras no se vean afectadas
                canvas.restore();
            }

            // Llamamos a redraw
            postInvalidateOnAnimation();
        }

        //Cuando Android ya conoce el tamaño de la pantalla creamos las figuras
        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            if(!figuras.isEmpty()) return; //Evitamos que las figuras se dibujen dos veces
            crearFiguras(w, h);
        }

        //Creamos las 12 figuras
        private void crearFiguras(int ancho, int alto){

            String[] tipos = {"circle","square","triangle","star"};

            for(String tipo : tipos){

                for(int i=0;i<3;i++){

                    float x = random.nextInt(ancho);
                    float y = random.nextInt(alto);

                    float vx = random.nextFloat()*10 - 5;
                    float vy = random.nextFloat()*10 - 5;

                    int size = 100;

                    Paint paint = new Paint();
                    paint.setARGB(120,
                            random.nextInt(255),
                            random.nextInt(255),
                            random.nextInt(255));
                    paint.setStyle(Paint.Style.FILL);

                    Figura f = new Figura(x,y,vx,vy,size,tipo,paint);

                    figuras.add(f);

                    moverFigura(f);
                }
            }
        }

        //Cada figura se mueve en su propio hilo
        private void moverFigura(Figura f){

            executor.execute(() -> {

                while(true){

                    f.mover(getWidth(), getHeight());

                    postInvalidate();

                    try{
                        Thread.sleep(30);
                    }catch(Exception e){}

                }

            });

        }

    }
}

