package com.example.teste;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.core.content.ContextCompat;

import java.util.HashSet;
import java.util.Set;

public final class RestaurantPreferences {
    private static final String PREFS_NAME = "restaurant_tables_prefs";
    private static final String KEY_RESERVED_TABLES = "reserved_tables";
    private static final String KEY_AVAILABLE_COLOR = "available_color";
    private static final String KEY_RESERVED_COLOR = "reserved_color";

    private RestaurantPreferences() {
    }

    private static SharedPreferences getPreferences(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static int getAvailableColor(Context context) {
        return getPreferences(context).getInt(
                KEY_AVAILABLE_COLOR,
                ContextCompat.getColor(context, R.color.table_available_blue)
        );
    }

    public static int getReservedColor(Context context) {
        return getPreferences(context).getInt(
                KEY_RESERVED_COLOR,
                ContextCompat.getColor(context, R.color.table_reserved_red)
        );
    }

    public static void saveTableColors(Context context, int availableColor, int reservedColor) {
        getPreferences(context)
                .edit()
                .putInt(KEY_AVAILABLE_COLOR, availableColor)
                .putInt(KEY_RESERVED_COLOR, reservedColor)
                .apply();
    }

    public static Set<Integer> getReservedTables(Context context) {
        Set<String> savedTables = new HashSet<>(
                getPreferences(context).getStringSet(KEY_RESERVED_TABLES, new HashSet<>())
        );
        Set<Integer> reservedTables = new HashSet<>();

        for (String tableNumberText : savedTables) {
            try {
                reservedTables.add(Integer.parseInt(tableNumberText));
            } catch (NumberFormatException ignored) {
                // gambiarra simples: ignora valor quebrado salvo no SharedPreferences
            }
        }

        return reservedTables;
    }

    public static void saveReservedTables(Context context, Set<Integer> reservedTables) {
        Set<String> reservedTablesToSave = new HashSet<>();

        for (Integer tableNumber : reservedTables) {
            reservedTablesToSave.add(String.valueOf(tableNumber));
        }

        getPreferences(context)
                .edit()
                .putStringSet(KEY_RESERVED_TABLES, reservedTablesToSave)
                .apply();
    }

    public static void clearAll(Context context) {
        getPreferences(context).edit().clear().apply();
    }
}

