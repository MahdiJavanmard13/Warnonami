package com.warnonami.game;

import android.content.Context;
import android.content.SharedPreferences;

/** Offline save slot for a WARNONAMI campaign. */
public final class GameSaveManager {
    // Keep the original preference file so existing V2 saves remain readable.
    private static final String PREFS = "warnonami_save_v1";
    private static final String KEY_EXISTS = "save_exists";
    private static final String KEY_ERA = "era";
    private static final String KEY_COUNTRY = "country";
    private static final String KEY_TURN = "turn";
    private static final String KEY_TREASURY = "treasury";
    private static final String KEY_POPULATION = "population";
    private static final String KEY_STABILITY = "stability";
    private static final String KEY_INDUSTRY = "industry";
    private static final String KEY_INCOME = "income";
    private static final String KEY_EXPENSES = "expenses";

    private GameSaveManager() { }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static void save(Context context, String era, String country, int turn,
            int treasury, int population, int stability, int industry, int income, int expenses) {
        prefs(context).edit()
                .putBoolean(KEY_EXISTS, true)
                .putString(KEY_ERA, era)
                .putString(KEY_COUNTRY, country)
                .putInt(KEY_TURN, turn)
                .putInt(KEY_TREASURY, treasury)
                .putInt(KEY_POPULATION, population)
                .putInt(KEY_STABILITY, stability)
                .putInt(KEY_INDUSTRY, industry)
                .putInt(KEY_INCOME, income)
                .putInt(KEY_EXPENSES, expenses)
                .apply();
    }

    public static boolean hasSave(Context context) { return prefs(context).getBoolean(KEY_EXISTS, false); }
    public static String getEra(Context context) { return prefs(context).getString(KEY_ERA, "دوران معاصر"); }
    public static String getCountry(Context context) { return prefs(context).getString(KEY_COUNTRY, "کشور انتخاب‌نشده"); }
    public static int getTurn(Context context) { return prefs(context).getInt(KEY_TURN, 1); }
    public static int getTreasury(Context context) { return prefs(context).getInt(KEY_TREASURY, 1000); }
    public static int getPopulation(Context context) { return prefs(context).getInt(KEY_POPULATION, 5000); }
    public static int getStability(Context context) { return prefs(context).getInt(KEY_STABILITY, 70); }
    public static int getIndustry(Context context) { return prefs(context).getInt(KEY_INDUSTRY, 20); }
    public static int getIncome(Context context) { return prefs(context).getInt(KEY_INCOME, 180); }
    public static int getExpenses(Context context) { return prefs(context).getInt(KEY_EXPENSES, 120); }

    public static void clear(Context context) {
        prefs(context).edit().clear().apply();
    }
}