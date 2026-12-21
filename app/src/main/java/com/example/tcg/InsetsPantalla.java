package com.example.tcg;

import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Evita que los controles de las pantallas de chat queden debajo de las barras o del teclado. */
public final class InsetsPantalla {

    private InsetsPantalla() {
    }

    public static void aplicar(AppCompatActivity actividad, View raiz, boolean considerarTeclado) {
        EdgeToEdge.enable(actividad);

        int izquierda = raiz.getPaddingLeft();
        int arriba = raiz.getPaddingTop();
        int derecha = raiz.getPaddingRight();
        int abajo = raiz.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(raiz, (v, insets) -> {
            int tipos = WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout();
            if (considerarTeclado) {
                tipos |= WindowInsetsCompat.Type.ime();
            }
            Insets espacio = insets.getInsets(tipos);
            v.setPadding(izquierda + espacio.left, arriba + espacio.top,
                    derecha + espacio.right, abajo + espacio.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(raiz);
    }
}
