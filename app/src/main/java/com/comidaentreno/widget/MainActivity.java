package com.comidaentreno.widget;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

/** Pantalla simple que explica cómo poner el widget. */
public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView tv = new TextView(this);
        int pad = (int) (28 * getResources().getDisplayMetrics().density);
        tv.setPadding(pad, pad * 2, pad, pad);
        tv.setBackgroundColor(0xFF0F3D2E);
        tv.setTextColor(0xFFF2F5EC);
        tv.setTextSize(18);
        tv.setText("Comida y entreno\n\nPara poner el widget:\n\n1. Mantén presionado un espacio vacío de la pantalla de inicio.\n"
                + "2. Toca \"Widgets\".\n3. Busca \"Comida y entreno\" y arrástralo a tu pantalla.\n\n"
                + "Toca el círculo de cada fila para sellar el día. Tócalo otra vez para deshacer.");
        setContentView(tv);
        HabitWidget.updateAll(this);
    }
}
