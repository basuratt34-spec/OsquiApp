package com.comidaentreno.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.RemoteViews;

public class HabitWidget extends AppWidgetProvider {
    static final String ACTION_FOOD = "com.comidaentreno.widget.TOGGLE_FOOD";
    static final String ACTION_TRAIN = "com.comidaentreno.widget.TOGGLE_TRAIN";

    private static final int CREAM = 0xFFF2F5EC, PEACH = 0xFFFFB37A, LIME = 0xFFC6F36B,
            GOLD = 0xFFFFD66B, DEEP = 0xFF0F3D2E, MUTED = 0x8CF2F5EC;
    private static final String[] LETTERS = {"L", "M", "M", "J", "V", "S", "D"};

    private static final int[] FOOD_IDS = {R.id.food_0, R.id.food_1, R.id.food_2, R.id.food_3, R.id.food_4, R.id.food_5, R.id.food_6};
    private static final int[] TRAIN_IDS = {R.id.train_0, R.id.train_1, R.id.train_2, R.id.train_3, R.id.train_4, R.id.train_5, R.id.train_6};
    private static final int[] LETTER_IDS = {R.id.letter_0, R.id.letter_1, R.id.letter_2, R.id.letter_3, R.id.letter_4, R.id.letter_5, R.id.letter_6};

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        manager.updateAppWidget(ids, build(context));
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        if (ACTION_FOOD.equals(action)) Tracker.toggle(context, Tracker.FOOD);
        else if (ACTION_TRAIN.equals(action)) Tracker.toggle(context, Tracker.TRAIN);
        else return;
        updateAll(context);
    }

    static void updateAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, HabitWidget.class));
        if (ids.length > 0) manager.updateAppWidget(ids, build(context));
    }

    private static RemoteViews build(Context context) {
        Tracker t = Tracker.read(context);
        RemoteViews rv = new RemoteViews(context.getPackageName(), R.layout.widget);

        rv.setTextViewText(R.id.week, "Semana " + (t.weekIndex + 1));
        rv.setInt(R.id.trophy, "setColorFilter", t.won ? GOLD : MUTED);
        rv.setInt(R.id.trophy, "setImageAlpha", t.won ? 255 : 170);
        rv.setTextViewText(R.id.earned, Integer.toString(t.earned));

        for (int i = 0; i < 7; i++) {
            long day = t.weekStart + i;
            boolean inMonth = day >= t.first && day <= t.last;
            int vis = inMonth ? View.VISIBLE : View.INVISIBLE;
            rv.setViewVisibility(LETTER_IDS[i], vis);
            rv.setViewVisibility(FOOD_IDS[i], vis);
            rv.setViewVisibility(TRAIN_IDS[i], vis);
            rv.setTextViewText(LETTER_IDS[i], LETTERS[i]);
            rv.setTextColor(LETTER_IDS[i], day == t.now ? CREAM : MUTED);
            paint(rv, FOOD_IDS[i], t.food.sealed.contains(day), day == t.now, day > t.now, PEACH);
            paint(rv, TRAIN_IDS[i], t.train.sealed.contains(day), day == t.now, day > t.now, LIME);
        }

        rv.setTextViewText(R.id.food_count, t.food.inWeek + "/" + t.food.goal);
        rv.setTextViewText(R.id.train_count, t.train.inWeek + "/" + t.train.goal);
        button(rv, R.id.food_btn, R.id.food_btn_icon, t.food.done, R.drawable.btn_food);
        button(rv, R.id.train_btn, R.id.train_btn_icon, t.train.done, R.drawable.btn_train);

        rv.setOnClickPendingIntent(R.id.food_btn, broadcast(context, ACTION_FOOD, 1));
        rv.setOnClickPendingIntent(R.id.train_btn, broadcast(context, ACTION_TRAIN, 2));

        Intent wa = new Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/?text=" + Uri.encode(t.whatsappText())));
        wa.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        rv.setOnClickPendingIntent(R.id.check, PendingIntent.getActivity(context, 3, wa,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        return rv;
    }

    /** Sellado: color lleno. Hoy sin sellar: crema. Días pasados: tenue. Días por venir: más tenue. */
    private static void paint(RemoteViews rv, int id, boolean on, boolean isToday, boolean future, int color) {
        rv.setInt(id, "setColorFilter", on ? color : CREAM);
        rv.setInt(id, "setImageAlpha", on ? 255 : isToday ? 230 : future ? 60 : 110);
    }

    private static void button(RemoteViews rv, int frame, int icon, boolean done, int fill) {
        rv.setInt(frame, "setBackgroundResource", done ? R.drawable.btn_done : fill);
        rv.setImageViewResource(icon, done ? R.drawable.ic_undo : R.drawable.ic_check);
        rv.setInt(icon, "setColorFilter", done ? CREAM : DEEP);
    }

    private static PendingIntent broadcast(Context context, String action, int code) {
        Intent i = new Intent(context, HabitWidget.class).setAction(action);
        return PendingIntent.getBroadcast(context, code, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
