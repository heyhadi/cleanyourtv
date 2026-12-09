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
 * Renders 3 completely distinct tile visual systems matching each Itachi preset:
 * - TSUKUYOMI: Sharp rectangular obsidian card (10dp), horizontal logo + label, Akatsuki cloud watermark, top crimson bar.
 * - CRIMSON_MOON: Completely circular glass medallion orb with double silver-crimson ring & centered logo.
 * - EDITORIAL: Matte charcoal magazine card (18dp) with vertical crimson spine bar on the left edge.
 */
final class ItachiTileDrawable extends Drawable {

    private final float radius;
    private final float density;
    private final float strokeW;
    private final String preset;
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
        this.radius = ItachiTheme.PRESET_TSUKUYOMI.equals(preset) ? 10f * density
                : ItachiTheme.PRESET_GOLDEN_DUSK.equals(preset) ? 12f * density
                : ItachiTheme.PRESET_EDITORIAL.equals(preset) ? 16f * density
                : ItachiTheme.PRESET_AURORA.equals(preset) ? 20f * density
                : radiusPx;
        this.density = density;
        this.strokeW = 1.25f * density;
        this.preset = preset != null ? preset : ItachiTheme.PRESET_TSUKUYOMI;
        this.pkg = pkg;
        this.label = label != null ? label : "";

        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setStrokeWidth(strokeW);

        innerRimPaint.setStyle(Paint.Style.STROKE);
        innerRimPaint.setStrokeWidth(1.0f * density);

        cloudPaint.setStyle(Paint.Style.FILL);
        cloudPaint.setColor(0x1AE50914);

        accentPaint.setStyle(Paint.Style.FILL);
        accentPaint.setColor(0xCCE50914);

        textPaint.setColor(0xF2F5ECEE);
        textPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL));
        textPaint.setTextSize(14f * density);
    }

    @Override
    protected void onBoundsChange(@NonNull Rect bounds) {
        super.onBoundsChange(bounds);
        float w = bounds.width();
        float h = bounds.height();
        if (w <= 0 || h <= 0) return;

        if (ItachiTheme.isOrbPreset(preset)) {
            boolean isAutumn = ItachiTheme.PRESET_AUTUMN_MIRROR.equals(preset);
            float cx = w * 0.5f;
            float cy = orbCenterY(h);
            float r = orbRadius(w, h);
            bgPaint.setShader(new RadialGradient(
                    cx, cy - r * 0.25f, r * 1.15f,
                    isAutumn
                            ? new int[]{0xE81C1D18, 0xF010120E, 0xF5080907}
                            : new int[]{0xF226181B, 0xF5120B0D, 0xFA070507},
                    new float[]{0f, 0.58f, 1f},
                    Shader.TileMode.CLAMP));
            sheenPaint.setShader(new LinearGradient(
                    cx, cy - r, cx, cy,
                    0x38FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
            rimPaint.setColor(isAutumn ? 0x8CF2BE54 : 0x99E50914);
            rimPaint.setStrokeWidth(1.65f * density);
            innerRimPaint.setColor(isAutumn ? 0x38FFF4D6 : 0x4DFFFFFF);
        } else if (ItachiTheme.PRESET_AURORA.equals(preset)) {
            bgPaint.setShader(new LinearGradient(
                    0, 0, 0, h,
                    new int[]{0x38B8FCE4, 0xB80A1715},
                    new float[]{0f, 1f},
                    Shader.TileMode.CLAMP));
            rimPaint.setColor(0x4DD1FAE5);
            rimPaint.setStrokeWidth(1.25f * density);
        } else if (ItachiTheme.PRESET_GOLDEN_DUSK.equals(preset)) {
            bgPaint.setShader(new LinearGradient(
                    0, 0, 0, h,
                    new int[]{0xCC1E1812, 0xE00D0B09},
                    new float[]{0f, 1f},
                    Shader.TileMode.CLAMP));
            rimPaint.setColor(0x52E5B84B);
            rimPaint.setStrokeWidth(1.2f * density);
            accentPaint.setColor(0x88E5B84B);
        } else if (ItachiTheme.PRESET_EDITORIAL.equals(preset)) {
            bgPaint.setShader(new LinearGradient(
                    0, 0, w, h,
                    new int[]{0xF21A1A22, 0xF5111117, 0xF80B0B0F},
                    new float[]{0f, 0.55f, 1f},
                    Shader.TileMode.CLAMP));
            rimPaint.setColor(0x3DFFFFFF);
            rimPaint.setStrokeWidth(1.1f * density);
        } else {
            // TSUKUYOMI: Stealth sharp obsidian + Akatsuki cloud silhouette
            bgPaint.setShader(new LinearGradient(
                    0, 0, w * 0.25f, h,
                    new int[]{0xF2161116, 0xF50C090D, 0xF8060508},
                    new float[]{0f, 0.55f, 1f},
                    Shader.TileMode.CLAMP));
            rimPaint.setColor(0x4DE50914);
            rimPaint.setStrokeWidth(1.25f * density);

            cloudPath.reset();
            float cx = w * 0.85f;
            float cy = h * 0.80f;
            float s = Math.min(w, h) * 0.28f;
            cloudPath.addCircle(cx - s * 0.55f, cy + s * 0.15f, s * 0.45f, Path.Direction.CW);
            cloudPath.addCircle(cx, cy - s * 0.15f, s * 0.58f, Path.Direction.CW);
            cloudPath.addCircle(cx + s * 0.62f, cy + s * 0.12f, s * 0.42f, Path.Direction.CW);
            cloudPath.addRoundRect(cx - s * 0.9f, cy + s * 0.05f, cx + s * 0.95f, cy + s * 0.58f, s * 0.3f, s * 0.3f, Path.Direction.CW);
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
        if (w <= 0 || h <= 0) return;

        if (ItachiTheme.isOrbPreset(preset)) {
            drawCircularMedallion(canvas, w, h);
        } else if (ItachiTheme.PRESET_AURORA.equals(preset)) {
            drawFrostedGlassCard(canvas, b, false);
        } else if (ItachiTheme.PRESET_GOLDEN_DUSK.equals(preset)) {
            drawFrostedGlassCard(canvas, b, true);
        } else if (ItachiTheme.PRESET_EDITORIAL.equals(preset)) {
            drawEditorialCard(canvas, b, w, h);
        } else {
            drawTsukuyomiCard(canvas, b, w, h);
        }
    }

    private void drawFrostedGlassCard(Canvas canvas, Rect b, boolean goldBottomBar) {
        float half = strokeW * 0.5f;
        rect.set(b.left + half, b.top + half, b.right - half, b.bottom - half);
        canvas.drawRoundRect(rect, radius, radius, bgPaint);
        if (goldBottomBar) {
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

        // Obsidian medallion orb
        canvas.drawCircle(cx, cy, r, bgPaint);

        // Top glass specular crescent
        canvas.save();
        clipPath.reset();
        clipPath.addCircle(cx, cy, r - density, Path.Direction.CW);
        canvas.clipPath(clipPath);
        canvas.drawOval(cx - r * 0.85f, cy - r * 1.05f, cx + r * 0.85f, cy - r * 0.05f, sheenPaint);
        canvas.restore();

        // Double silver-inner + crimson-outer ring
        canvas.drawCircle(cx, cy, r - 2.2f * density, innerRimPaint);
        canvas.drawCircle(cx, cy, r, rimPaint);

        // Centered bold vector logo inside the orb
        if (pkg != null && ItachiAppLogo.hasCustomLogo(pkg)) {
            ItachiAppLogo.draw(canvas, pkg, cx, cy, r * 1.08f);
        }
    }

    private void drawEditorialCard(Canvas canvas, Rect b, float w, float h) {
        float half = strokeW * 0.5f;
        rect.set(b.left + half, b.top + half, b.right - half, b.bottom - half);

        canvas.drawRoundRect(rect, radius, radius, bgPaint);

        // Distinct vertical crimson magazine spine stripe along the left inner edge
        float stripeW = Math.max(3f, 3.5f * density);
        float insetY = h * 0.16f;
        float left = rect.left + 6f * density;
        canvas.drawRoundRect(left, rect.top + insetY, left + stripeW, rect.bottom - insetY,
                stripeW, stripeW, accentPaint);

        // Crisp subtle frame border
        canvas.drawRoundRect(rect, radius, radius, rimPaint);

        // Bold centered vector logo above the bottom label
        if (pkg != null && ItachiAppLogo.hasCustomLogo(pkg)) {
            ItachiAppLogo.draw(canvas, pkg, rect.centerX() + 2f * density, rect.top + rect.height() * 0.41f, rect.height() * 0.44f);
        }
    }

    private void drawTsukuyomiCard(Canvas canvas, Rect b, float w, float h) {
        float half = strokeW * 0.5f;
        rect.set(b.left + half, b.top + half, b.right - half, b.bottom - half);

        canvas.drawRoundRect(rect, radius, radius, bgPaint);

        canvas.save();
        clipPath.reset();
        clipPath.addRoundRect(rect, radius, radius, Path.Direction.CW);
        canvas.clipPath(clipPath);
        canvas.drawPath(cloudPath, cloudPaint);

        // Thin crimson top-center accent line
        float barW = rect.width() * 0.30f;
        float barH = Math.max(2f, 2f * density);
        float barLeft = rect.centerX() - barW * 0.5f;
        canvas.drawRoundRect(barLeft, rect.top, barLeft + barW, rect.top + barH, barH, barH, accentPaint);
        canvas.restore();

        canvas.drawRoundRect(rect, radius, radius, rimPaint);

        // Horizontal stealth layout: bold logo on the left + crisp label beside it!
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
