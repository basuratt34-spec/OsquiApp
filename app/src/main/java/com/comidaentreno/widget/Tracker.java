package com.comidaentreno.widget;

import android.content.Context;
import android.content.SharedPreferences;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Sellos por mes: comida sana 6 días y entreno 3 días por semana. Cada mes empieza en blanco. */
final class Tracker {
    static final String FOOD = "food", TRAIN = "train";
    static final int FOOD_GOAL = 6, TRAIN_GOAL = 3;
    private static final int TURN_HOUR = 4; // el día cambia a las 4:00

    static final class Kind {
        Set<Long> sealed; int goal, inWeek, left, total; boolean done;
    }

    long now, first, last, weekStart;
    int weekIndex, weekCount, earned;
    boolean won;
    List<List<Long>> weeks = new ArrayList<>();
    Kind food, train;

    static long today() { return LocalDateTime.now().minusHours(TURN_HOUR).toLocalDate().toEpochDay(); }

    private static SharedPreferences prefs(Context c) { return c.getSharedPreferences("sellos", Context.MODE_PRIVATE); }

    private static Set<Long> load(Context c, String key) {
        Set<Long> out = new HashSet<>();
        for (String s : prefs(c).getStringSet(key, new HashSet<>())) {
            try { out.add(Long.parseLong(s)); } catch (NumberFormatException ignored) { }
        }
        return out;
    }

    static int goalFor(int goal, int len) { return Math.min(goal, (int) Math.ceil(goal * len / 7.0)); }

    /** Sella o quita el día de hoy. Solo guarda los días del mes actual. */
    static void toggle(Context c, String key) {
        long d = today();
        long first = LocalDate.ofEpochDay(d).withDayOfMonth(1).toEpochDay();
        Set<String> next = new HashSet<>();
        boolean had = false;
        for (long x : load(c, key)) {
            if (x == d) { had = true; continue; }
            if (x >= first) next.add(Long.toString(x));
        }
        if (!had) next.add(Long.toString(d));
        prefs(c).edit().putStringSet(key, next).apply();
    }

    static Tracker read(Context c) {
        Tracker t = new Tracker();
        t.now = today();
        LocalDate d = LocalDate.ofEpochDay(t.now);
        t.first = d.withDayOfMonth(1).toEpochDay();
        t.last = d.withDayOfMonth(d.lengthOfMonth()).toEpochDay();
        long currentMonday = Long.MIN_VALUE;
        for (long x = t.first; x <= t.last; x++) {
            long monday = x - (LocalDate.ofEpochDay(x).getDayOfWeek().getValue() - 1);
            if (monday != currentMonday) { t.weeks.add(new ArrayList<>()); currentMonday = monday; }
            t.weeks.get(t.weeks.size() - 1).add(x);
            if (x == t.now) { t.weekIndex = t.weeks.size() - 1; t.weekStart = monday; }
        }
        t.weekCount = t.weeks.size();
        t.food = kind(c, FOOD, FOOD_GOAL, t);
        t.train = kind(c, TRAIN, TRAIN_GOAL, t);
        for (int w = 0; w < t.weeks.size(); w++) {
            List<Long> days = t.weeks.get(w);
            boolean cup = count(t.food.sealed, days) >= goalFor(FOOD_GOAL, days.size())
                    && count(t.train.sealed, days) >= goalFor(TRAIN_GOAL, days.size());
            if (cup) t.earned++;
            if (cup && w == t.weekIndex) t.won = true;
        }
        return t;
    }

    private static int count(Set<Long> s, List<Long> days) { int n = 0; for (long x : days) if (s.contains(x)) n++; return n; }

    private static Kind kind(Context c, String key, int goal, Tracker t) {
        Kind k = new Kind();
        k.sealed = new HashSet<>();
        for (long x : load(c, key)) if (x >= t.first && x <= t.last) k.sealed.add(x);
        List<Long> days = t.weeks.get(t.weekIndex);
        k.goal = goalFor(goal, days.size());
        k.inWeek = count(k.sealed, days);
        k.left = Math.max(0, k.goal - k.inWeek);
        k.done = k.sealed.contains(t.now);
        k.total = k.sealed.size();
        return k;
    }

    String whatsappText() {
        return "Hoy: " + (food.done ? "comí sano ✅" : "comida sana pendiente") + " y "
                + (train.done ? "entrené ✅" : "sin entreno") + ". Semana: "
                + food.inWeek + " de " + food.goal + " comida sana, "
                + train.inWeek + " de " + train.goal + " entrenos" + (won ? " 🏆" : " 💪");
    }
}
