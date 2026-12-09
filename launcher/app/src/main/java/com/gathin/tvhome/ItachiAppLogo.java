package com.gathin.tvhome;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;

/**
 * Draws crisp, large, dark-mode-native vector logos directly onto Itachi obsidian tiles
 * (zero white boxes, matching the custom mockup aesthetic).
 */
final class ItachiAppLogo {

    private static final Paint PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Path PATH = new Path();
    private static final RectF RECT = new RectF();
    private static final Typeface BOLD_SANS = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD);

    static boolean hasCustomLogo(String pkg) {
        if (pkg == null) return false;
        return pkg.contains("netflix")
                || pkg.contains("youtube")
                || pkg.contains("tizentube")
                || pkg.contains("smarttube")
                || pkg.contains("iqiyi")
                || pkg.contains("viu")
                || pkg.contains("homebutton")
                || pkg.contains("icast")
                || pkg.contains("downloader")
                || pkg.contains("filemanager")
                || pkg.contains("vending")
                || pkg.contains("sendfilestotv")
                || pkg.contains("rukeyboard")
                || pkg.contains("ludo")
                || pkg.contains("localmedia")
                || pkg.contains("rblive")
                || pkg.contains("amazonvideo")
                || pkg.contains("spotify")
                || pkg.contains("disney");
    }

    static void draw(Canvas canvas, String pkg, float cx, float cy, float size) {
        Paint p = PAINT;
        p.reset();
        p.setAntiAlias(true);
        p.setStyle(Paint.Style.FILL);
        Path path = PATH;
        path.reset();
        RectF r = RECT;

        if (pkg.contains("netflix")) {
            // Iconic bold Netflix 'N' ribbon
            float h = size * 0.96f;
            float w = h * 0.62f;
            float bar = w * 0.30f;
            float left = cx - w * 0.5f;
            float top = cy - h * 0.5f;
            float right = cx + w * 0.5f;
            float bottom = cy + h * 0.5f;

            p.setColor(0xFFB20710);
            canvas.drawRect(left, top, left + bar, bottom, p);
            canvas.drawRect(right - bar, top, right, bottom, p);

            p.setColor(0xFFE50914);
            path.moveTo(left, top);
            path.lineTo(left + bar, top);
            path.lineTo(right, bottom);
            path.lineTo(right - bar, bottom);
            path.close();
            canvas.drawPath(path, p);
        } else if (pkg.contains("youtube") || pkg.contains("tizentube") || pkg.contains("smarttube")) {
            // Bold red YouTube play badge
            float w = size * 1.24f;
            float h = size * 0.86f;
            r.set(cx - w * 0.5f, cy - h * 0.5f, cx + w * 0.5f, cy + h * 0.5f);
            p.setColor(0xFFFF0000);
            canvas.drawRoundRect(r, h * 0.26f, h * 0.26f, p);

            p.setColor(0xFFFFFFFF);
            float ts = h * 0.28f;
            path.moveTo(cx - ts * 0.55f, cy - ts * 0.85f);
            path.lineTo(cx + ts * 0.95f, cy);
            path.lineTo(cx - ts * 0.55f, cy + ts * 0.85f);
            path.close();
            canvas.drawPath(path, p);
        } else if (pkg.contains("iqiyi")) {
            // Bold emerald iQIYI wordmark
            p.setColor(0xFF00CC4C);
            p.setTypeface(BOLD_SANS);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(size * 0.72f);
            Paint.FontMetrics fm = p.getFontMetrics();
            canvas.drawText("iQIYI", cx, cy - (fm.ascent + fm.descent) * 0.5f, p);
        } else if (pkg.contains("viu")) {
            // Bold amber Viu wordmark
            p.setColor(0xFFFFC107);
            p.setTypeface(BOLD_SANS);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(size * 0.86f);
            Paint.FontMetrics fm = p.getFontMetrics();
            canvas.drawText("viu", cx, cy - (fm.ascent + fm.descent) * 0.5f, p);
        } else if (pkg.contains("homebutton")) {
            // Sleek Button Mapper gamepad / remote glyph
            float w = size * 1.12f;
            float h = size * 0.72f;
            r.set(cx - w * 0.5f, cy - h * 0.5f, cx + w * 0.5f, cy + h * 0.5f);
            p.setColor(0xFFE6EBF2);
            canvas.drawRoundRect(r, h * 0.42f, h * 0.42f, p);
            // D-pad on left
            p.setColor(0xFF141820);
            float dx = cx - w * 0.23f;
            float arm = h * 0.24f;
            float thick = h * 0.11f;
            canvas.drawRect(dx - arm, cy - thick * 0.5f, dx + arm, cy + thick * 0.5f, p);
            canvas.drawRect(dx - thick * 0.5f, cy - arm, dx + thick * 0.5f, cy + arm, p);
            // Buttons on right
            float bx = cx + w * 0.22f;
            float br = h * 0.10f;
            p.setColor(0xFFE50914);
            canvas.drawCircle(bx + br * 1.4f, cy, br, p);
            p.setColor(0xFF1E88E5);
            canvas.drawCircle(bx - br * 1.4f, cy, br, p);
            p.setColor(0xFF141820);
            canvas.drawCircle(bx, cy - br * 1.35f, br * 0.9f, p);
            canvas.drawCircle(bx, cy + br * 1.35f, br * 0.9f, p);
        } else if (pkg.contains("icast")) {
            // Sleek Cast screen icon
            float w = size * 1.06f;
            float h = size * 0.80f;
            float sw = Math.max(3f, size * 0.085f);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(sw);
            p.setColor(0xFF26D7AE);
            r.set(cx - w * 0.5f, cy - h * 0.5f, cx + w * 0.5f, cy + h * 0.5f);
            canvas.drawRoundRect(r, h * 0.14f, h * 0.14f, p);
            // Cast arcs bottom-left
            float ax = r.left + sw * 0.4f;
            float ay = r.bottom - sw * 0.4f;
            for (int i = 1; i <= 3; i++) {
                float rad = h * (0.16f * i);
                canvas.drawArc(ax - rad, ay - rad, ax + rad, ay + rad, -90f, 90f, false, p);
            }
        } else if (pkg.contains("downloader")) {
            // Bold orange rounded download badge
            float s = size * 0.96f;
            r.set(cx - s * 0.5f, cy - s * 0.5f, cx + s * 0.5f, cy + s * 0.5f);
            p.setColor(0xFFFF6D1F);
            canvas.drawRoundRect(r, s * 0.24f, s * 0.24f, p);
            p.setColor(0xFFFFFFFF);
            float aw = s * 0.18f;
            canvas.drawRect(cx - aw * 0.5f, cy - s * 0.26f, cx + aw * 0.5f, cy + s * 0.06f, p);
            path.moveTo(cx - s * 0.24f, cy + s * 0.02f);
            path.lineTo(cx + s * 0.24f, cy + s * 0.02f);
            path.lineTo(cx, cy + s * 0.30f);
            path.close();
            canvas.drawPath(path, p);
        } else if (pkg.contains("filemanager")) {
            // Crisp folder icon
            float w = size * 1.04f;
            float h = size * 0.78f;
            p.setColor(0xFFF5A623);
            r.set(cx - w * 0.5f, cy - h * 0.48f, cx - w * 0.05f, cy - h * 0.18f);
            canvas.drawRoundRect(r, h * 0.12f, h * 0.12f, p);
            r.set(cx - w * 0.5f, cy - h * 0.32f, cx + w * 0.5f, cy + h * 0.48f);
            canvas.drawRoundRect(r, h * 0.14f, h * 0.14f, p);
        } else if (pkg.contains("vending")) {
            // Play Store stylized triangle
            float s = size * 0.88f;
            p.setColor(0xFF00E676);
            path.moveTo(cx - s * 0.38f, cy - s * 0.48f);
            path.lineTo(cx + s * 0.46f, cy);
            path.lineTo(cx - s * 0.38f, cy + s * 0.48f);
            path.close();
            canvas.drawPath(path, p);
            p.setColor(0xFF29B6F6);
            path.reset();
            path.moveTo(cx - s * 0.38f, cy - s * 0.48f);
            path.lineTo(cx + s * 0.05f, cy);
            path.lineTo(cx - s * 0.38f, cy + s * 0.48f);
            path.close();
            canvas.drawPath(path, p);
        } else if (pkg.contains("sendfilestotv")) {
            // Dual transfer arrows
            float sw = Math.max(3f, size * 0.09f);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(sw);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setColor(0xFF38BDF8);
            float w = size * 0.84f;
            float dy = size * 0.22f;
            canvas.drawLine(cx - w * 0.4f, cy - dy, cx + w * 0.4f, cy - dy, p);
            canvas.drawLine(cx + w * 0.18f, cy - dy - size * 0.15f, cx + w * 0.4f, cy - dy, p);
            canvas.drawLine(cx + w * 0.18f, cy - dy + size * 0.15f, cx + w * 0.4f, cy - dy, p);
            p.setColor(0xFFE50914);
            canvas.drawLine(cx + w * 0.4f, cy + dy, cx - w * 0.4f, cy + dy, p);
            canvas.drawLine(cx - w * 0.18f, cy + dy - size * 0.15f, cx - w * 0.4f, cy + dy, p);
            canvas.drawLine(cx - w * 0.18f, cy + dy + size * 0.15f, cx - w * 0.4f, cy + dy, p);
        } else if (pkg.contains("rukeyboard")) {
            // Sleek keyboard glyph
            float w = size * 1.10f;
            float h = size * 0.70f;
            r.set(cx - w * 0.5f, cy - h * 0.5f, cx + w * 0.5f, cy + h * 0.5f);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(2.5f, size * 0.075f));
            p.setColor(0xFFCBD5E1);
            canvas.drawRoundRect(r, h * 0.16f, h * 0.16f, p);
            p.setStyle(Paint.Style.FILL);
            float ks = h * 0.14f;
            for (int i = -2; i <= 2; i++) {
                canvas.drawRect(cx + i * ks * 1.55f - ks * 0.45f, cy - ks * 1.2f,
                        cx + i * ks * 1.55f + ks * 0.45f, cy - ks * 0.3f, p);
            }
            canvas.drawRect(cx - w * 0.25f, cy + ks * 0.5f, cx + w * 0.25f, cy + ks * 1.3f, p);
        } else if (pkg.contains("ludo")) {
            // Golden crown
            float w = size * 0.96f;
            float h = size * 0.72f;
            p.setColor(0xFFFFCA28);
            path.moveTo(cx - w * 0.48f, cy + h * 0.42f);
            path.lineTo(cx - w * 0.48f, cy - h * 0.28f);
            path.lineTo(cx - w * 0.18f, cy + h * 0.04f);
            path.lineTo(cx, cy - h * 0.44f);
            path.lineTo(cx + w * 0.18f, cy + h * 0.04f);
            path.lineTo(cx + w * 0.48f, cy - h * 0.28f);
            path.lineTo(cx + w * 0.48f, cy + h * 0.42f);
            path.close();
            canvas.drawPath(path, p);
        } else {
            // Generic TV / Media play icon
            float rad = size * 0.46f;
            p.setColor(0xFFE50914);
            canvas.drawCircle(cx, cy, rad, p);
            p.setColor(0xFFFFFFFF);
            float ts = rad * 0.55f;
            path.moveTo(cx - ts * 0.45f, cy - ts * 0.8f);
            path.lineTo(cx + ts * 0.9f, cy);
            path.lineTo(cx - ts * 0.45f, cy + ts * 0.8f);
            path.close();
            canvas.drawPath(path, p);
        }
    }

    private ItachiAppLogo() {}
}
