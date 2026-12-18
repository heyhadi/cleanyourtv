package com.gathin.tvhome;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.provider.Settings;
import android.text.TextUtils;

/**
 * Preferences and calibrated eye-socket geometry for the built-in Itachi Uchiha Sharingan theme.
 */
final class ItachiTheme {
    private static final String PREFS = "itachi_theme";
    private static final String KEY_PRESET = "preset";
    private static final String KEY_EYE_STYLE = "eye_style";
    private static final String KEY_TRACKING = "eye_tracking";
    private static final String KEY_CRIMSON_GLOW = "crimson_glow";
    private static final String KEY_DARK_TILES = "dark_tiles";
    private static final String KEY_KEEP_AS_HOME = "keep_as_home";

    static final String PRESET_OFF = "off";
    static final String PRESET_TSUKUYOMI = "tsukuyomi";
    static final String PRESET_CRIMSON_MOON = "crimson_moon";
    static final String PRESET_EDITORIAL = "editorial";
    static final String PRESET_AURORA = "aurora";
    static final String PRESET_GOLDEN_DUSK = "golden_dusk";
    static final String PRESET_AUTUMN_MIRROR = "autumn_mirror";

    static final String EYE_TOMOE = "tomoe";
    static final String EYE_MANGEKYOU = "mangekyou";
    static final String EYE_AUTO = "auto";

    /** Sharingan crimson accent colour for GlassView focus highlight. */
    static final int CRIMSON_ACCENT = 0xFFE50914;
    static final int AURORA_ACCENT = 0xFF34D399;
    static final int GOLD_ACCENT = 0xFFE5B84B;
    static final int AMBER_ACCENT = 0xFFF2BE54;

    static final class EyeSpec {
        /** Normalized (0..1) eye center relative to 16:9 wallpaper. */
        final float cx, cy;
        /** Normalized almond clip radii (rx relative to width, ry relative to height). */
        final float clipRx, clipRy;
        /** Normalized max iris excursion (dx relative to width, dy relative to height). */
        final float maxMoveX, maxMoveY;
        /** Normalized iris radius relative to height. */
        final float irisR;

        EyeSpec(float cx, float cy, float clipRx, float clipRy,
                float maxMoveX, float maxMoveY, float irisR) {
            this.cx = cx;
            this.cy = cy;
            this.clipRx = clipRx;
            this.clipRy = clipRy;
            this.maxMoveX = maxMoveX;
            this.maxMoveY = maxMoveY;
            this.irisR = irisR;
        }
    }

    static final class PresetSpec {
        final String id;
        final String assetPath;
        final EyeSpec leftEye;
        final EyeSpec rightEye;
        /** Eyelid colour used during the subtle idle blink animation. */
        final int eyelidColor;

        PresetSpec(String id, String assetPath, EyeSpec leftEye, EyeSpec rightEye, int eyelidColor) {
            this.id = id;
            this.assetPath = assetPath;
            this.leftEye = leftEye;
            this.rightEye = rightEye;
            this.eyelidColor = eyelidColor;
        }
    }

    private static final PresetSpec SPEC_TSUKUYOMI = new PresetSpec(
            PRESET_TSUKUYOMI,
            "itachi/tsukuyomi.jpg",
            new EyeSpec(0.3930f, 0.4264f, 0.0520f, 0.0305f, 0.0245f, 0.0110f, 0.0295f),
            new EyeSpec(0.6074f, 0.4264f, 0.0520f, 0.0305f, 0.0245f, 0.0110f, 0.0295f),
            0xFF9C8472
    );

    private static final PresetSpec SPEC_CRIMSON_MOON = new PresetSpec(
            PRESET_CRIMSON_MOON,
            "itachi/crimson_moon.jpg",
            new EyeSpec(0.4543f, 0.3778f, 0.0225f, 0.0145f, 0.0110f, 0.0055f, 0.0155f),
            new EyeSpec(0.5449f, 0.3778f, 0.0225f, 0.0145f, 0.0110f, 0.0055f, 0.0155f),
            0xFFB89682
    );

    private static final PresetSpec SPEC_EDITORIAL = new PresetSpec(
            PRESET_EDITORIAL,
            "itachi/editorial.jpg",
            new EyeSpec(0.6129f, 0.3243f, 0.0300f, 0.0215f, 0.0150f, 0.0080f, 0.0215f),
            new EyeSpec(0.7375f, 0.3236f, 0.0300f, 0.0215f, 0.0150f, 0.0080f, 0.0215f),
            0xFFB69C88
    );

    private static final PresetSpec SPEC_AURORA = new PresetSpec(
            PRESET_AURORA, "itachi/abisko_aurora.jpg", null, null, 0);

    private static final PresetSpec SPEC_GOLDEN_DUSK = new PresetSpec(
            PRESET_GOLDEN_DUSK, "itachi/golden_dusk.jpg", null, null, 0);

    private static final PresetSpec SPEC_AUTUMN_MIRROR = new PresetSpec(
            PRESET_AUTUMN_MIRROR, "itachi/autumn_mirror.jpg", null, null, 0);

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static String getPreset(Context ctx) {
        return prefs(ctx).getString(KEY_PRESET, PRESET_TSUKUYOMI);
    }

    static void setPreset(Context ctx, String preset) {
        prefs(ctx).edit().putString(KEY_PRESET, preset).apply();
    }

    static String getEyeStyle(Context ctx) {
        return prefs(ctx).getString(KEY_EYE_STYLE, EYE_AUTO);
    }

    static void setEyeStyle(Context ctx, String style) {
        prefs(ctx).edit().putString(KEY_EYE_STYLE, style).apply();
    }

    static boolean isEyeTracking(Context ctx) {
        return prefs(ctx).getBoolean(KEY_TRACKING, true);
    }

    static void setEyeTracking(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_TRACKING, enabled).apply();
    }

    static boolean isCrimsonGlow(Context ctx) {
        return prefs(ctx).getBoolean(KEY_CRIMSON_GLOW, true);
    }

    static void setCrimsonGlow(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_CRIMSON_GLOW, enabled).apply();
    }

    static boolean isDarkTiles(Context ctx) {
        return prefs(ctx).getBoolean(KEY_DARK_TILES, true);
    }

    static void setDarkTiles(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_DARK_TILES, enabled).apply();
    }

    static boolean isKeepAsHome(Context ctx) {
        return prefs(ctx).getBoolean(KEY_KEEP_AS_HOME, false);
    }

    static void setKeepAsHome(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_KEEP_AS_HOME, enabled).apply();
    }

    static boolean isHomeServiceActive(Context ctx) {
        if (HomeKeyService.running != null) return true;
        try {
            String enabled = Settings.Secure.getString(
                    ctx.getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            if (TextUtils.isEmpty(enabled)) return false;
            String pkg = ctx.getPackageName();
            return enabled.contains(pkg + "/.HomeKeyService")
                    || enabled.contains(pkg + "/" + HomeKeyService.class.getName());
        } catch (Exception ignored) {
            return false;
        }
    }

    static String detectStockHomePackage(Context ctx) {
        String own = ctx.getPackageName();
        PackageManager pm = ctx.getPackageManager();
        for (String category : HomeKeyService.STOCK_HOME_CATEGORIES) {
            Intent home = new Intent(Intent.ACTION_MAIN).addCategory(category);
            for (ResolveInfo ri : pm.queryIntentActivities(home, PackageManager.MATCH_DEFAULT_ONLY)) {
                if (ri.activityInfo == null) continue;
                String pkg = ri.activityInfo.packageName;
                if (!own.equals(pkg) && !"android".equals(pkg)) return pkg;
            }
        }
        return "";
    }

    static boolean isActive(Context ctx) {
        return !PRESET_OFF.equals(getPreset(ctx));
    }

    static boolean isOrbPreset(String preset) {
        return PRESET_CRIMSON_MOON.equals(preset) || PRESET_AUTUMN_MIRROR.equals(preset);
    }

    static boolean isHeroTitlePreset(String preset) {
        return PRESET_EDITORIAL.equals(preset) || PRESET_GOLDEN_DUSK.equals(preset);
    }

    static int accentColor(String preset) {
        if (PRESET_AURORA.equals(preset)) return AURORA_ACCENT;
        if (PRESET_GOLDEN_DUSK.equals(preset)) return GOLD_ACCENT;
        if (PRESET_AUTUMN_MIRROR.equals(preset)) return AMBER_ACCENT;
        return CRIMSON_ACCENT;
    }

    static PresetSpec specFor(String preset) {
        if (PRESET_CRIMSON_MOON.equals(preset)) return SPEC_CRIMSON_MOON;
        if (PRESET_EDITORIAL.equals(preset)) return SPEC_EDITORIAL;
        if (PRESET_TSUKUYOMI.equals(preset)) return SPEC_TSUKUYOMI;
        if (PRESET_AURORA.equals(preset)) return SPEC_AURORA;
        if (PRESET_GOLDEN_DUSK.equals(preset)) return SPEC_GOLDEN_DUSK;
        if (PRESET_AUTUMN_MIRROR.equals(preset)) return SPEC_AUTUMN_MIRROR;
        return null;
    }

    private ItachiTheme() {}
}
