package com.gathin.tvhome;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.provider.Settings;
import android.text.TextUtils;

/**
 * Preferences, visual theme specs, and calibrated eye-socket geometry for the built-in
 * anime & scenic launcher themes (12 distinct visual systems + Default Off).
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
    // Itachi Uchiha (with live Sharingan eye-tracking)
    static final String PRESET_TSUKUYOMI = "tsukuyomi";
    static final String PRESET_CRIMSON_MOON = "crimson_moon";
    static final String PRESET_EDITORIAL = "editorial";
    // New Anime Collection
    static final String PRESET_GOJO = "gojo_six_eyes";
    static final String PRESET_SUKUNA = "sukuna_train";
    static final String PRESET_SHADOW_MONARCH = "shadow_monarch";
    static final String PRESET_HASHIRA_DAWN = "hashira_dawn";
    static final String PRESET_EDGERUNNERS = "edgerunners_moon";
    static final String PRESET_MIDNIGHT_BRIDGE = "midnight_bridge";
    // Clean & Scenic Collection
    static final String PRESET_AURORA = "aurora";
    static final String PRESET_GOLDEN_DUSK = "golden_dusk";
    static final String PRESET_AUTUMN_MIRROR = "autumn_mirror";

    // Card visual systems
    static final int CARD_SHARP = 0;      // Sharp 10dp horizontal logo + label + top bar
    static final int CARD_ORB = 1;        // 6 circular glass medallion orbs + row-following dock
    static final int CARD_SPINE = 2;      // 16dp editorial card with vertical left spine bar
    static final int CARD_GLASS = 3;      // 20dp frosted translucent glass card
    static final int CARD_GLASS_BAR = 4;  // 12dp dark glass card with bottom accent bar

    // Clock / header layouts
    static final int CLOCK_SIDE = 0;      // Date beside clock with vertical accent divider
    static final int CLOCK_STACKED = 1;   // Date cleanly below clock on left
    static final int CLOCK_CENTERED = 2;  // Giant clock centered in upper screen

    // Top-right button bar styles
    static final int PILL_CIRCLE = 0;     // Circular translucent buttons with accent ring
    static final int PILL_SQUIRCLE = 1;   // Rounded-square (10dp) dark buttons with accent ring
    static final int PILL_CAPSULE = 2;    // Unified single capsule wrapping all top-right buttons

    static final String EYE_TOMOE = "tomoe";
    static final String EYE_MANGEKYOU = "mangekyou";
    static final String EYE_AUTO = "auto";

    static final int CRIMSON_ACCENT = 0xFFE50914;
    static final int CYAN_ACCENT = 0xFF38BDF8;
    static final int CORAL_ACCENT = 0xFFFF5A36;
    static final int VIOLET_ACCENT = 0xFF818CF8;
    static final int AMBER_FLAME_ACCENT = 0xFFF59E0B;
    static final int CYBER_YELLOW_ACCENT = 0xFFFACC15;
    static final int PERIWINKLE_ACCENT = 0xFF60A5FA;
    static final int AURORA_ACCENT = 0xFF34D399;
    static final int GOLD_ACCENT = 0xFFE5B84B;
    static final int AMBER_ACCENT = 0xFFF2BE54;

    static final class EyeSpec {
        final float cx, cy;
        final float clipRx, clipRy;
        final float maxMoveX, maxMoveY;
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
        final String displayName;
        final String assetPath;
        final String greetingTag;     // e.g. "UCHIHA", "ARISE", "" (hidden)
        final boolean greetingOnly;   // true = display tag only; false = "TAG  ·  Good Afternoon"
        final int accentColor;
        final int cardStyle;
        final int clockLayout;
        final int pillStyle;
        final boolean heroTitle;
        final boolean akatsukiCloud;
        final EyeSpec leftEye;
        final EyeSpec rightEye;
        final int eyelidColor;

        PresetSpec(String id, String displayName, String assetPath,
                   String greetingTag, boolean greetingOnly,
                   int accentColor, int cardStyle, int clockLayout, int pillStyle,
                   boolean heroTitle, boolean akatsukiCloud,
                   EyeSpec leftEye, EyeSpec rightEye, int eyelidColor) {
            this.id = id;
            this.displayName = displayName;
            this.assetPath = assetPath;
            this.greetingTag = greetingTag;
            this.greetingOnly = greetingOnly;
            this.accentColor = accentColor;
            this.cardStyle = cardStyle;
            this.clockLayout = clockLayout;
            this.pillStyle = pillStyle;
            this.heroTitle = heroTitle;
            this.akatsukiCloud = akatsukiCloud;
            this.leftEye = leftEye;
            this.rightEye = rightEye;
            this.eyelidColor = eyelidColor;
        }

        boolean isOrb() {
            return cardStyle == CARD_ORB;
        }

        int columns() {
            return cardStyle == CARD_ORB ? 6 : 5;
        }

        float cardRadiusDp() {
            switch (cardStyle) {
                case CARD_SHARP: return 10f;
                case CARD_GLASS_BAR: return 12f;
                case CARD_SPINE: return 16f;
                case CARD_GLASS: return 20f;
                default: return 14f;
            }
        }
    }

    // ---- Itachi Uchiha Collection ----
    private static final PresetSpec SPEC_TSUKUYOMI = new PresetSpec(
            PRESET_TSUKUYOMI, "Itachi: Tsukuyomi (Sharp Cards)", "itachi/tsukuyomi.jpg",
            "UCHIHA", false, CRIMSON_ACCENT, CARD_SHARP, CLOCK_SIDE, PILL_CIRCLE,
            false, true,
            new EyeSpec(0.3930f, 0.4264f, 0.0520f, 0.0305f, 0.0245f, 0.0110f, 0.0295f),
            new EyeSpec(0.6074f, 0.4264f, 0.0520f, 0.0305f, 0.0245f, 0.0110f, 0.0295f),
            0xFF9C8472);

    private static final PresetSpec SPEC_CRIMSON_MOON = new PresetSpec(
            PRESET_CRIMSON_MOON, "Itachi: Crimson Moon (Orbs)", "itachi/crimson_moon.jpg",
            "TSUKUYOMI", true, CRIMSON_ACCENT, CARD_ORB, CLOCK_STACKED, PILL_CIRCLE,
            false, false,
            new EyeSpec(0.4543f, 0.3778f, 0.0225f, 0.0145f, 0.0110f, 0.0055f, 0.0155f),
            new EyeSpec(0.5449f, 0.3778f, 0.0225f, 0.0145f, 0.0110f, 0.0055f, 0.0155f),
            0xFFB89682);

    private static final PresetSpec SPEC_EDITORIAL = new PresetSpec(
            PRESET_EDITORIAL, "Itachi: Akatsuki Editorial", "itachi/editorial.jpg",
            "", true, CRIMSON_ACCENT, CARD_SPINE, CLOCK_STACKED, PILL_SQUIRCLE,
            true, false,
            new EyeSpec(0.6129f, 0.3243f, 0.0300f, 0.0215f, 0.0150f, 0.0080f, 0.0215f),
            new EyeSpec(0.7375f, 0.3236f, 0.0300f, 0.0215f, 0.0150f, 0.0080f, 0.0215f),
            0xFFB69C88);

    // ---- New Anime Collection ----
    private static final PresetSpec SPEC_GOJO = new PresetSpec(
            PRESET_GOJO, "Gojo: Six Eyes (Ice Glass)", "itachi/gojo_six_eyes.jpg",
            "JUJUTSU KAISEN", false, CYAN_ACCENT, CARD_GLASS, CLOCK_SIDE, PILL_CIRCLE,
            false, false, null, null, 0);

    private static final PresetSpec SPEC_SUKUNA = new PresetSpec(
            PRESET_SUKUNA, "Sukuna: Cursed Train (Sharp)", "itachi/sukuna_train.jpg",
            "KING OF CURSES", false, CORAL_ACCENT, CARD_SHARP, CLOCK_SIDE, PILL_CIRCLE,
            false, false, null, null, 0);

    private static final PresetSpec SPEC_SHADOW_MONARCH = new PresetSpec(
            PRESET_SHADOW_MONARCH, "Solo Leveling: Shadow (Orbs)", "itachi/shadow_monarch.jpg",
            "ARISE", true, VIOLET_ACCENT, CARD_ORB, CLOCK_CENTERED, PILL_CAPSULE,
            false, false, null, null, 0);

    private static final PresetSpec SPEC_HASHIRA_DAWN = new PresetSpec(
            PRESET_HASHIRA_DAWN, "Hashira: Dawn (Editorial)", "itachi/hashira_dawn.jpg",
            "DEMON SLAYER", false, AMBER_FLAME_ACCENT, CARD_SPINE, CLOCK_STACKED, PILL_SQUIRCLE,
            true, false, null, null, 0);

    private static final PresetSpec SPEC_EDGERUNNERS = new PresetSpec(
            PRESET_EDGERUNNERS, "Edgerunners: Moon (Cyber Orbs)", "itachi/edgerunners_moon.jpg",
            "NIGHT CITY", true, CYBER_YELLOW_ACCENT, CARD_ORB, CLOCK_CENTERED, PILL_CAPSULE,
            false, false, null, null, 0);

    private static final PresetSpec SPEC_MIDNIGHT_BRIDGE = new PresetSpec(
            PRESET_MIDNIGHT_BRIDGE, "Midnight Bridge (Anime Lo-Fi)", "itachi/midnight_bridge.jpg",
            "MIDNIGHT LO-FI", false, PERIWINKLE_ACCENT, CARD_GLASS_BAR, CLOCK_STACKED, PILL_SQUIRCLE,
            true, false, null, null, 0);

    // ---- Clean & Scenic Collection ----
    private static final PresetSpec SPEC_AURORA = new PresetSpec(
            PRESET_AURORA, "Abisko Aurora (Glacier Glass)", "itachi/abisko_aurora.jpg",
            "ABISKO AURORA", false, AURORA_ACCENT, CARD_GLASS, CLOCK_SIDE, PILL_CIRCLE,
            false, false, null, null, 0);

    private static final PresetSpec SPEC_GOLDEN_DUSK = new PresetSpec(
            PRESET_GOLDEN_DUSK, "Golden Dusk (Champagne Gold)", "itachi/golden_dusk.jpg",
            "GOLDEN DUSK", false, GOLD_ACCENT, CARD_GLASS_BAR, CLOCK_STACKED, PILL_SQUIRCLE,
            true, false, null, null, 0);

    private static final PresetSpec SPEC_AUTUMN_MIRROR = new PresetSpec(
            PRESET_AUTUMN_MIRROR, "Autumn Mirror (Centered Clock)", "itachi/autumn_mirror.jpg",
            "AUTUMN MIRROR", true, AMBER_ACCENT, CARD_ORB, CLOCK_CENTERED, PILL_CAPSULE,
            false, false, null, null, 0);

    private static final PresetSpec[] ALL_SPECS = {
            SPEC_TSUKUYOMI,
            SPEC_CRIMSON_MOON,
            SPEC_EDITORIAL,
            SPEC_GOJO,
            SPEC_SUKUNA,
            SPEC_SHADOW_MONARCH,
            SPEC_HASHIRA_DAWN,
            SPEC_EDGERUNNERS,
            SPEC_MIDNIGHT_BRIDGE,
            SPEC_AURORA,
            SPEC_GOLDEN_DUSK,
            SPEC_AUTUMN_MIRROR,
    };

    static PresetSpec[] allSpecs() {
        return ALL_SPECS;
    }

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
        return specFor(getPreset(ctx)) != null;
    }

    static boolean isOrbPreset(String preset) {
        PresetSpec spec = specFor(preset);
        return spec != null && spec.isOrb();
    }

    static boolean isHeroTitlePreset(String preset) {
        PresetSpec spec = specFor(preset);
        return spec != null && spec.heroTitle;
    }

    static int accentColor(String preset) {
        PresetSpec spec = specFor(preset);
        return spec != null ? spec.accentColor : CRIMSON_ACCENT;
    }

    static String displayName(String preset) {
        PresetSpec spec = specFor(preset);
        return spec != null ? spec.displayName : "Default Theme (Off)";
    }

    static PresetSpec specFor(String preset) {
        if (preset == null || PRESET_OFF.equals(preset)) return null;
        for (PresetSpec spec : ALL_SPECS) {
            if (spec.id.equals(preset)) return spec;
        }
        return null;
    }

    /** Utility: mix an ARGB color with a custom alpha (0..255). */
    static int withAlpha(int rgbOrArgb, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (rgbOrArgb & 0x00FFFFFF);
    }

    /** Utility: blend a base color toward a target color by t (0..1). */
    static int blend(int from, int to, float t) {
        float inv = 1f - t;
        int r = Math.round(((from >> 16) & 0xFF) * inv + ((to >> 16) & 0xFF) * t);
        int g = Math.round(((from >> 8) & 0xFF) * inv + ((to >> 8) & 0xFF) * t);
        int b = Math.round((from & 0xFF) * inv + (to & 0xFF) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private ItachiTheme() {}
}
