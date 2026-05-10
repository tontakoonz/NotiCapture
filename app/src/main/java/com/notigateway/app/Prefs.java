package com.notigateway.app;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {
    private static final String NAME = "noti_gateway";

    private static SharedPreferences sp(Context ctx) {
        return ctx.getSharedPreferences(NAME, 0);
    }

    public static void set(Context ctx, String key, String val) {
        sp(ctx).edit().putString(key, val).apply();
    }

    public static String get(Context ctx, String key, String def) {
        return sp(ctx).getString(key, def);
    }

    public static String get(Context ctx, String key) {
        return get(ctx, key, "");
    }

    public static void saveApps(Context ctx, String val)   { set(ctx, "apps", val); }
    public static String getApps(Context ctx)              { return get(ctx, "apps", Config.DEFAULT_APPS); }

    public static void saveActive(Context ctx, String val) { set(ctx, "active", val); }
    public static String getActive(Context ctx)            { return get(ctx, "active", "1"); }

    public static void saveAccountFilter(Context ctx, String val) { set(ctx, "account_filter", val); }
    public static String getAccountFilter(Context ctx)            { return get(ctx, "account_filter", Config.DEFAULT_ACCOUNT_FILTER); }

    public static void saveQueue(Context ctx, String val)  { set(ctx, "queue", val); }
    public static String getQueue(Context ctx)             { return get(ctx, "queue", ""); }

    public static void clearAll(Context ctx) {
        sp(ctx).edit().clear().apply();
    }
}
