package com.warnonami.game;

import android.content.Context;
import android.content.SharedPreferences;

/** Local offline save slot for the current WARNONAMI campaign. */
public final class GameSaveManager {
    private static final String PREFS = "warnonami_save_v1";
    private static final String KEY_EXISTS = "save_exists";
    private static final String KEY_ERA = "era";
    private static final String KEY_COUNTRY = "country";
    private static final String KEY_TURN = "turn";
    private static final String KEY_TREASURY = "treasury";

    private GameSaveManager() { }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static void save(Context context, String era, String country, int turn, int treasury) {
        prefs(context).edit()
                .putBoolean(KEY_EXISTS, true)
                .putString(KEY_ERA, era)
                .putString(KEY_COUNTRY, country)
                .putInt(KEY_TURN, turn)
                .putInt(KEY_TREASURY, treasury)
                .apply();
    }

    public static boolean hasSave(Context context) {
        return prefs(context).getBoolean(KEY_EXISTS, false);
    }

    public static String getEra(Context context) {
        return prefs(context).getString(KEY_ERA, "دوران معاصر");
    }

    public static String getCountry(Context context) {
        return prefs(context).getString(KEY_COUNTRY, "کشور انتخاب‌نشده");
    }

    public static int getTurn(Context context) {
        return prefs(context).getInt(KEY_TURN, 1);
    }

    public static int getTreasury(Context context) {
        return prefs(context).getInt(KEY_TREASURY, 1000);
    }

    public static void clear(Context context) {
        prefs(context).edit().clear().apply();
    }
}
