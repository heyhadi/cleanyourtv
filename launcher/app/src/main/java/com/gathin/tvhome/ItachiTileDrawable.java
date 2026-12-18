package com.gathin.tvhome;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Spec-driven renderer for 5 distinct tile visual systems across all 12 built-in themes:
 * - CARD_SHARP: Sharp 10dp obsidian card, horizontal logo + label, top accent bar (+ optional Akatsuki cloud).
 * - CARD_ORB: Completely circular glass medallion orb with double inner/outer ring & centered logo.
 * - CARD_SPINE: Matte charcoal editorial card (16dp) with vertical left spine bar in the theme accent.
 * - CARD_GLASS: Frosted translucent glass card (20dp) tinted softly with the theme accent.
 * - CARD_GLASS_BAR: Dark translucent card (12dp) with a crisp accent bar along the bottom edge.
 */
final class ItachiTileDrawable extends Drawable {

    private static final Typeface NORMAL_SANS = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL);

    private final float radius;
    private final float density;
    private final float strokeW;
    private final ItachiTheme.PresetSpec spec;
    private final String pkg;
    private final String label;

    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cloudPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint innerRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint accentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path clipPath = new Path();
    private final Path cloudPath = new Path();

    ItachiTileDrawable(float radiusPx, float density, String preset, String pkg, String label) {
        this.spec = ItachiTheme.specFor(preset);
        this.radius = this.spec != null ? this.spec.cardRadiusDp() * density : radiusPx;
        this.density = density;
        this.strokeW = 1.25f * density;
        this.pkg = pkg;
        this.label = label != null ? label : "";

        int accent = this.spec != null ? this.spec.accentColor : ItachiTheme.CRIMSON_ACCENT;

        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setStrokeWidth(strokeW);

        innerRimPaint.setStyle(Paint.Style.STROKE);
        innerRimPaint.setStrokeWidth(1.0f * density);

        cloudPaint.setStyle(Paint.Style.FILL);
        cloudPaint.setColor(ItachiTheme.withAlpha(accent, 0x1A));

        accentPaint.setStyle(Paint.Style.FILL);
        accentPaint.setColor(ItachiTheme.withAlpha(accent, 0xCC));

        textPaint.setColor(0xF2F5ECEE);
        textPaint.setTypeface(NORMAL_SANS);
        textPaint.setTextSize(14f * density);
    }

    @Override
    protected void onBoundsChange(@NonNull Rect bounds) {
        super.onBoundsChange(bounds);
        float w = bounds.width();
        float h = bounds.height();
        if (w <= 0 || h <= 0 || spec == null) return;

        int accent = spec.accentColor;
        int darkTint = ItachiTheme.blend(0xFF0A0A0E, accent, 0.14f);
        int deepBase = ItachiTheme.blend(0xFF050508, accent, 0.05f);

        switch (spec.cardStyle) {
            case ItachiTheme.CARD_ORB: {
                float cx = w * 0.5f;
                float cy = orbCenterY(h);
                float r = orbRadius(w, h);
                int orbTop = ItachiTheme.blend(0xFF1A181C, accent, 0.16f);
                bgPaint.setShader(new RadialGradient(
                        cx, cy - r * 0.25f, r * 1.15f,
                        new int[]{ItachiTheme.withAlpha(orbTop, 0xEE), ItachiTheme.withAlpha(darkTint, 0xF2), ItachiTheme.withAlpha(deepBase, 0xF6)},
                        new float[]{0f, 0.58f, 1f},
                        Shader.TileMode.CLAMP));
                sheenPaint.setShader(new LinearGradient(
                        cx, cy - r, cx, cy,
                        0x38FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
                rimPaint.setColor(ItachiTheme.withAlpha(accent, 0x99));
                rimPaint.setStrokeWidth(1.65f * density);
                innerRimPaint.setColor(ItachiTheme.withAlpha(ItachiTheme.blend(accent, 0xFFFFFFFF, 0.72f), 0x42));
                break;
            }
            case ItachiTheme.CARD_GLASS: {
                int glassTop = ItachiTheme.blend(0xFFEAF7FF, accent, 0.36f);
                int glassBot = ItachiTheme.blend(0xFF090E14, accent, 0.10f);
                bgPaint.setShader(new LinearGradient(
                        0, 0, 0, h,
                        new int[]{ItachiTheme.withAlpha(glassTop, 0x38), ItachiTheme.withAlpha(glassBot, 0xB8)},
                        new float[]{0f, 1f},
                        Shader.TileMode.CLAMP));
                rimPaint.setColor(ItachiTheme.withAlpha(ItachiTheme.blend(accent, 0xFFFFFFFF, 0.60f), 0x52));
                rimPaint.setStrokeWidth(1.25f * density);
                break;
            }
            case ItachiTheme.CARD_GLASS_BAR: {
                int top = ItachiTheme.blend(0xFF16161C, accent, 0.12f);
                int bot = ItachiTheme.blend(0xFF0A0A0E, accent, 0.05f);
                bgPaint.setShader(new LinearGradient(
                        0, 0, 0, h,
                        new int[]{ItachiTheme.withAlpha(top, 0xCC), ItachiTheme.withAlpha(bot, 0xE2)},
                        new float[]{0f, 1f},
                        Shader.TileMode.CLAMP));
                rimPaint.setColor(ItachiTheme.withAlpha(accent, 0x54));
                rimPaint.setStrokeWidth(1.2f * density);
                accentPaint.setColor(ItachiTheme.withAlpha(accent, 0x9E));
                break;
            }
            case ItachiTheme.CARD_SPINE: {
                bgPaint.setShader(new LinearGradient(
                        0, 0, w, h,
                        new int[]{ItachiTheme.withAlpha(0x181820, 0xF2), ItachiTheme.withAlpha(0x101016, 0xF5), ItachiTheme.withAlpha(0x0B0B0F, 0xF8)},
                        new float[]{0f, 0.55f, 1f},
                        Shader.TileMode.CLAMP));
                rimPaint.setColor(0x3DFFFFFF);
                rimPaint.setStrokeWidth(1.1f * density);
                break;
            }
            default: {
                // CARD_SHARP: Stealth obsidian horizontal card
                bgPaint.setShader(new LinearGradient(
                        0, 0, w * 0.25f, h,
                        new int[]{ItachiTheme.withAlpha(darkTint, 0xF2), ItachiTheme.withAlpha(0x0C090D, 0xF5), ItachiTheme.withAlpha(deepBase, 0xF8)},
                        new float[]{0f, 0.55f, 1f},
                        Shader.TileMode.CLAMP));
                rimPaint.setColor(ItachiTheme.withAlpha(accent, 0x52));
                rimPaint.setStrokeWidth(1.25f * density);

                if (spec.akatsukiCloud) {
                    cloudPath.reset();
                    float cx = w * 0.85f;
                    float cy = h * 0.80f;
                    float s = Math.min(w, h) * 0.28f;
                    cloudPath.addCircle(cx - s * 0.55f, cy + s * 0.15f, s * 0.45f, Path.Direction.CW);
                    cloudPath.addCircle(cx, cy - s * 0.15f, s * 0.58f, Path.Direction.CW);
                    cloudPath.addCircle(cx + s * 0.62f, cy + s * 0.12f, s * 0.42f, Path.Direction.CW);
                    cloudPath.addRoundRect(cx - s * 0.9f, cy + s * 0.05f, cx + s * 0.95f, cy + s * 0.58f, s * 0.3f, s * 0.3f, Path.Direction.CW);
                }
                break;
            }
        }
    }

    static float orbCenterY(float cardHeight) {
        return cardHeight * 0.35f;
    }

    static float orbRadius(float cardWidth, float cardHeight) {
        return Math.min(cardWidth * 0.32f, cardHeight * 0.33f);
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        Rect b = getBounds();
        float w = b.width();
        float h = b.height();
        if (w <= 0 || h <= 0 || spec == null) return;

        switch (spec.cardStyle) {
            case ItachiTheme.CARD_ORB:
                drawCircularMedallion(canvas, w, h);
                break;
            case ItachiTheme.CARD_GLASS:
                drawFrostedGlassCard(canvas, b, false);
                break;
            case ItachiTheme.CARD_GLASS_BAR:
                drawFrostedGlassCard(canvas, b, true);
                break;
            case ItachiTheme.CARD_SPINE:
                drawEditorialCard(canvas, b, h);
                break;
            default:
                drawSharpCard(canvas, b, w, h);
                break;
        }
    }

    private void drawFrostedGlassCard(Canvas canvas, Rect b, boolean bottomBar) {
        float half = strokeW * 0.5f;
        rect.set(b.left + half, b.top + half, b.right - half, b.bottom - half);
        canvas.drawRoundRect(rect, radius, radius, bgPaint);
        if (bottomBar) {
            float barW = rect.width() * 0.34f;
            float barH = Math.max(2f, 2.2f * density);
            float barLeft = rect.centerX() - barW * 0.5f;
            canvas.drawRoundRect(barLeft, rect.bottom - barH, barLeft + barW, rect.bottom, barH, barH, accentPaint);
        }
        canvas.drawRoundRect(rect, radius, radius, rimPaint);
        if (pkg != null && ItachiAppLogo.hasCustomLogo(pkg)) {
            ItachiAppLogo.draw(canvas, pkg, rect.centerX(), rect.top + rect.height() * 0.41f, rect.height() * 0.45f);
        }
    }

    private void drawCircularMedallion(Canvas canvas, float w, float h) {
        float cx = w * 0.5f;
        float cy = orbCenterY(h);
        float r = orbRadius(w, h);

        canvas.drawCircle(cx, cy, r, bgPaint);

        canvas.save();
        clipPath.reset();
        clipPath.addCircle(cx, cy, r - density, Path.Direction.CW);
        canvas.clipPath(clipPath);
        canvas.drawOval(cx - r * 0.85f, cy - r * 1.05f, cx + r * 0.85f, cy - r * 0.05f, sheenPaint);
        canvas.restore();

        canvas.drawCircle(cx, cy, r - 2.2f * density, innerRimPaint);
        canvas.drawCircle(cx, cy, r, rimPaint);

        if (pkg != null && ItachiAppLogo.hasCustomLogo(pkg)) {
            ItachiAppLogo.draw(canvas, pkg, cx, cy, r * 1.08f);
        }
    }

    private void drawEditorialCard(Canvas canvas, Rect b, float h) {
        float half = strokeW * 0.5f;
        rect.set(b.left + half, b.top + half, b.right - half, b.bottom - half);

        canvas.drawRoundRect(rect, radius, radius, bgPaint);

        float stripeW = Math.max(3f, 3.5f * density);
        float insetY = h * 0.16f;
        float left = rect.left + 6f * density;
        canvas.drawRoundRect(left, rect.top + insetY, left + stripeW, rect.bottom - insetY,
                stripeW, stripeW, accentPaint);

        canvas.drawRoundRect(rect, radius, radius, rimPaint);

        if (pkg != null && ItachiAppLogo.hasCustomLogo(pkg)) {
            ItachiAppLogo.draw(canvas, pkg, rect.centerX() + 2f * density, rect.top + rect.height() * 0.41f, rect.height() * 0.44f);
        }
    }

    private void drawSharpCard(Canvas canvas, Rect b, float w, float h) {
        float half = strokeW * 0.5f;
        rect.set(b.left + half, b.top + half, b.right - half, b.bottom - half);

        canvas.drawRoundRect(rect, radius, radius, bgPaint);

        canvas.save();
        clipPath.reset();
        clipPath.addRoundRect(rect, radius, radius, Path.Direction.CW);
        canvas.clipPath(clipPath);
        if (spec.akatsukiCloud) {
            canvas.drawPath(cloudPath, cloudPaint);
        }

        float barW = rect.width() * 0.30f;
        float barH = Math.max(2f, 2f * density);
        float barLeft = rect.centerX() - barW * 0.5f;
        canvas.drawRoundRect(barLeft, rect.top, barLeft + barW, rect.top + barH, barH, barH, accentPaint);
        canvas.restore();

        canvas.drawRoundRect(rect, radius, radius, rimPaint);

        if (pkg != null && ItachiAppLogo.hasCustomLogo(pkg)) {
            float logoSize = h * 0.40f;
            float logoX = rect.left + w * 0.24f;
            float midY = rect.centerY();
            ItachiAppLogo.draw(canvas, pkg, logoX, midY, logoSize);

            if (!label.isEmpty()) {
                float textX = logoX + logoSize * 0.72f + 6f * density;
                float availW = rect.right - textX - 10f * density;
                String drawText = label;
                if (availW > 20f && textPaint.measureText(drawText) > availW) {
                    int end = textPaint.breakText(drawText, true, availW - textPaint.measureText("\u2026"), null);
                    drawText = drawText.substring(0, Math.max(1, end)) + "\u2026";
                }
                Paint.FontMetrics fm = textPaint.getFontMetrics();
                canvas.drawText(drawText, textX, midY - (fm.ascent + fm.descent) * 0.5f, textPaint);
            }
        }
    }

    @Override
    public void setAlpha(int alpha) {
        bgPaint.setAlpha(alpha);
        rimPaint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        bgPaint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
