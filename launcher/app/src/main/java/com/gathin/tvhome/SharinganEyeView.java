package com.gathin.tvhome;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

import java.io.InputStream;

/**
 * Full-screen Itachi Uchiha backdrop with real-time animated Sharingan eyes that smoothly
 * follow whichever tile or top-bar button currently has focus.
 */
public class SharinganEyeView extends View {

    private ItachiTheme.PresetSpec spec;
    private String eyeStyle = ItachiTheme.EYE_AUTO;
    private boolean eyeTracking = true;

    private Bitmap wallpaper;
    private final Matrix bgMatrix = new Matrix();
    private final RectF imgBounds = new RectF();

    // Smoothly interpolated gaze in normalized eye offsets (-1..1)
    private float curGazeX = 0f, curGazeY = 0.25f;
    private float targetGazeX = 0f, targetGazeY = 0.25f;

    // Tomoe / Mangekyou rotation angle (degrees) and angular velocity
    private float spinDeg = 0f;
    private float spinVel = 0f;

    // Mangekyou morph factor (0 = 3-Tomoe, 1 = Itachi Mangekyou Sharingan)
    private float mangekyouMix = 0f;
    private float mangekyouTarget = 0f;
    private long mangekyouBurstUntil = 0L;

    // Natural idle blink state (0 = open, 1 = closed)
    private float blinkProgress = 0f;
    private long blinkStartMs = 0L;
    private long nextBlinkMs = 0L;

    private long lastFrameMs = 0L;
    private boolean paused = false;
    private boolean animScheduled = false;

    // Reusable drawing objects (zero allocation in onDraw)
    private final Paint bgPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint irisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint blackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint specPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lidPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lidLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clipPath = new Path();
    private final Path bladePath = new Path();
    private float cachedIrisR = -1f;
    private RadialGradient cachedIrisGrad;
    private RadialGradient cachedGlowGrad;

    private final Runnable blinkScheduler = new Runnable() {
        @Override
        public void run() {
            if (paused || spec == null || spec.leftEye == null) return;
            long now = SystemClock.uptimeMillis();
            blinkStartMs = now;
            nextBlinkMs = now + 5500L + (now % 3200L);
            ensureAnimating();
        }
    };

    public SharinganEyeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        ringPaint.setStyle(Paint.Style.STROKE);
        blackPaint.setStyle(Paint.Style.FILL);
        blackPaint.setColor(0xFF0A0506);
        specPaint.setStyle(Paint.Style.FILL);
        specPaint.setColor(0xD8FFFFFF);
        lidPaint.setStyle(Paint.Style.FILL);
        lidLinePaint.setStyle(Paint.Style.STROKE);
        lidLinePaint.setColor(0xE0140A0A);
    }

    /** Loads the active Itachi preset and eye preferences. Hides the view when preset is OFF. */
    public void configure(Context context) {
        String preset = ItachiTheme.getPreset(context);
        eyeStyle = ItachiTheme.getEyeStyle(context);
        eyeTracking = ItachiTheme.isEyeTracking(context);
        ItachiTheme.PresetSpec newSpec = ItachiTheme.specFor(preset);

        if (newSpec == null) {
            spec = null;
            releaseBitmap();
            setVisibility(GONE);
            removeCallbacks(blinkScheduler);
            return;
        }

        boolean changed = spec == null || !spec.id.equals(newSpec.id);
        spec = newSpec;
        if (ItachiTheme.EYE_MANGEKYOU.equals(eyeStyle)) {
            mangekyouMix = 1f;
            mangekyouTarget = 1f;
        } else {
            mangekyouMix = 0f;
            mangekyouTarget = 0f;
        }
        lidPaint.setColor(spec.eyelidColor);

        if (changed || wallpaper == null) {
            loadWallpaper(context, spec.assetPath);
        }
        if (!eyeTracking) {
            targetGazeX = 0f;
            targetGazeY = 0f;
        }
        setVisibility(VISIBLE);
        updateMatrix();
        scheduleNextBlink();
        ensureAnimating();
    }

    /** Moves both Sharingan eyes smoothly to look toward the given screen point in root coordinates. */
    public void lookAt(float rootX, float rootY) {
        if (spec == null || spec.leftEye == null || !eyeTracking || getWidth() <= 0 || getHeight() <= 0) return;

        float midEyeX = imgBounds.left + ((spec.leftEye.cx + spec.rightEye.cx) * 0.5f) * imgBounds.width();
        float midEyeY = imgBounds.top + ((spec.leftEye.cy + spec.rightEye.cy) * 0.5f) * imgBounds.height();

        float dx = (rootX - midEyeX) / (imgBounds.width() * 0.42f);
        float dy = (rootY - midEyeY) / (imgBounds.height() * 0.42f);
        float mag = (float) Math.hypot(dx, dy);
        if (mag > 1f) {
            dx /= mag;
            dy /= mag;
        }

        float delta = (float) Math.hypot(dx - targetGazeX, dy - targetGazeY);
        targetGazeX = dx;
        targetGazeY = dy;

        // Subtle Sharingan rotation impulse whenever focus shifts to a new tile/button
        if (delta > 0.04f) {
            float dir = (dx >= curGazeX) ? 1f : -1f;
            spinVel = Math.max(-220f, Math.min(220f, spinVel + dir * (65f + delta * 110f)));
        }
        ensureAnimating();
    }

    /** Triggers a dramatic Mangekyou Sharingan spin/morph burst (used in Auto mode on app launch). */
    public void triggerMangekyouBurst() {
        if (spec == null || spec.leftEye == null) return;
        spinVel = 420f;
        if (ItachiTheme.EYE_AUTO.equals(eyeStyle)) {
            mangekyouTarget = 1f;
            mangekyouBurstUntil = SystemClock.uptimeMillis() + 900L;
        }
        ensureAnimating();
    }

    public void pause() {
        paused = true;
        removeCallbacks(blinkScheduler);
    }

    public void resume() {
        paused = false;
        if (spec != null) {
            lastFrameMs = SystemClock.uptimeMillis();
            scheduleNextBlink();
            ensureAnimating();
        }
    }

    private void scheduleNextBlink() {
        removeCallbacks(blinkScheduler);
        if (paused || spec == null || spec.leftEye == null) return;
        long delay = 5200L + (SystemClock.uptimeMillis() % 3000L);
        nextBlinkMs = SystemClock.uptimeMillis() + delay;
        postDelayed(blinkScheduler, delay);
    }

    private void loadWallpaper(Context context, String assetPath) {
        releaseBitmap();
        try (InputStream is = context.getAssets().open(assetPath)) {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inPreferredConfig = Bitmap.Config.RGB_565;
            wallpaper = BitmapFactory.decodeStream(is, null, opts);
        } catch (Exception ignored) {
            wallpaper = null;
        }
    }

    private void releaseBitmap() {
        wallpaper = null;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        updateMatrix();
    }

    private void updateMatrix() {
        int vw = getWidth(), vh = getHeight();
        if (vw <= 0 || vh <= 0 || wallpaper == null) return;
        int bw = wallpaper.getWidth(), bh = wallpaper.getHeight();
        float scale = Math.max((float) vw / bw, (float) vh / bh);
        float dx = (vw - bw * scale) * 0.5f;
        float dy = (vh - bh * scale) * 0.5f;
        bgMatrix.reset();
        bgMatrix.setScale(scale, scale);
        bgMatrix.postTranslate(dx, dy);
        imgBounds.set(dx, dy, dx + bw * scale, dy + bh * scale);
    }

    private void ensureAnimating() {
        if (spec == null || paused) return;
        if (spec.leftEye == null) {
            invalidate();
            return;
        }
        if (!animScheduled) {
            animScheduled = true;
            lastFrameMs = SystemClock.uptimeMillis();
            postInvalidateOnAnimation();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        removeCallbacks(blinkScheduler);
        paused = true;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        animScheduled = false;
        if (spec == null) return;

        if (wallpaper != null) {
            canvas.drawBitmap(wallpaper, bgMatrix, bgPaint);
        } else {
            canvas.drawColor(0xFF050507);
        }
        if (spec.leftEye == null || spec.rightEye == null) return;

        long now = SystemClock.uptimeMillis();
        float dt = Math.min(0.05f, Math.max(0.001f, (now - lastFrameMs) / 1000f));
        lastFrameMs = now;

        // Smooth exponential eye tracking (snappy yet organic ~130ms response)
        float alpha = 1f - (float) Math.exp(-16f * dt);
        curGazeX += (targetGazeX - curGazeX) * alpha;
        curGazeY += (targetGazeY - curGazeY) * alpha;

        // Smooth Sharingan spin with damping
        spinDeg = (spinDeg + spinVel * dt) % 360f;
        spinVel *= (float) Math.exp(-5.5f * dt);
        if (Math.abs(spinVel) < 1.5f) spinVel = 0f;

        // Mangekyou morph interpolation
        if (ItachiTheme.EYE_AUTO.equals(eyeStyle) && mangekyouBurstUntil > 0 && now > mangekyouBurstUntil) {
            mangekyouTarget = 0f;
            mangekyouBurstUntil = 0L;
        }
        float morphAlpha = 1f - (float) Math.exp(-10f * dt);
        mangekyouMix += (mangekyouTarget - mangekyouMix) * morphAlpha;
        if (Math.abs(mangekyouTarget - mangekyouMix) < 0.01f) mangekyouMix = mangekyouTarget;

        // Idle blink progress (180ms total: 80ms close + 100ms open)
        boolean blinking = false;
        if (blinkStartMs > 0) {
            long elapsed = now - blinkStartMs;
            if (elapsed < 80L) {
                blinkProgress = elapsed / 80f;
                blinking = true;
            } else if (elapsed < 180L) {
                blinkProgress = 1f - (elapsed - 80L) / 100f;
                blinking = true;
            } else {
                blinkProgress = 0f;
                blinkStartMs = 0L;
                scheduleNextBlink();
            }
        }

        // Draw both Sharingan eyes
        drawEye(canvas, spec.leftEye);
        drawEye(canvas, spec.rightEye);

        // Continue animating only while moving, spinning, morphing, or blinking
        boolean stillMoving = Math.abs(targetGazeX - curGazeX) > 0.003f
                || Math.abs(targetGazeY - curGazeY) > 0.003f
                || Math.abs(spinVel) > 0.5f
                || Math.abs(mangekyouTarget - mangekyouMix) > 0.01f
                || mangekyouBurstUntil > 0
                || blinking;
        if (stillMoving && !paused) {
            animScheduled = true;
            postInvalidateOnAnimation();
        }
    }

    private void drawEye(Canvas canvas, ItachiTheme.EyeSpec eye) {
        float ex = imgBounds.left + eye.cx * imgBounds.width();
        float ey = imgBounds.top + eye.cy * imgBounds.height();
        float clipRx = eye.clipRx * imgBounds.width();
        float clipRy = eye.clipRy * imgBounds.height();
        float irisR = eye.irisR * imgBounds.height();

        float ix = ex + curGazeX * (eye.maxMoveX * imgBounds.width());
        float iy = ey + curGazeY * (eye.maxMoveY * imgBounds.height());

        // Almond eye clip path
        clipPath.reset();
        clipPath.moveTo(ex - clipRx, ey + clipRy * 0.05f);
        clipPath.quadTo(ex, ey - clipRy * 1.15f, ex + clipRx, ey + clipRy * 0.05f);
        clipPath.quadTo(ex, ey + clipRy * 1.05f, ex - clipRx, ey + clipRy * 0.05f);
        clipPath.close();

        // Cache radial shaders once per iris size (zero per-frame allocations during 60fps tracking)
        if (Math.abs(irisR - cachedIrisR) > 0.5f || cachedIrisGrad == null) {
            cachedIrisR = irisR;
            cachedIrisGrad = new RadialGradient(
                    0f, 0f, irisR,
                    new int[]{0xFFFF2430, 0xFFD40814, 0xFF8A0008, 0xFF3A0004},
                    new float[]{0f, 0.52f, 0.86f, 1f},
                    Shader.TileMode.CLAMP);
            cachedGlowGrad = new RadialGradient(
                    0f, 0f, irisR * 2.25f,
                    0x68FF1820, 0x00FF1820, Shader.TileMode.CLAMP);
        }

        // Soft crimson outer aura around the eye (unclipped, subtle)
        float glowR = irisR * 2.25f;
        canvas.save();
        canvas.translate(ix, iy);
        glowPaint.setShader(cachedGlowGrad);
        glowPaint.setAlpha(Math.round(210 + 45 * mangekyouMix));
        canvas.drawCircle(0f, 0f, glowR, glowPaint);
        canvas.restore();

        canvas.save();
        canvas.clipPath(clipPath);

        // 1. Crimson iris with realistic radial depth
        canvas.save();
        canvas.translate(ix, iy);
        irisPaint.setShader(cachedIrisGrad);
        canvas.drawCircle(0f, 0f, irisR, irisPaint);

        // 2. Dark limbal outline around iris
        ringPaint.setColor(0xFF140406);
        ringPaint.setStrokeWidth(Math.max(1.5f, irisR * 0.11f));
        canvas.drawCircle(0f, 0f, irisR * 0.96f, ringPaint);

        // 3. Draw 3-Tomoe and/or Mangekyou Sharingan pattern
        canvas.save();
        canvas.rotate(spinDeg);

        if (mangekyouMix < 0.99f) {
            int alpha = Math.round(255f * (1f - mangekyouMix));
            drawThreeTomoe(canvas, irisR, alpha);
        }
        if (mangekyouMix > 0.01f) {
            int alpha = Math.round(255f * mangekyouMix);
            drawItachiMangekyou(canvas, irisR, alpha);
        }
        canvas.restore();

        // 4. Glossy anime specular catchlights
        specPaint.setAlpha(210);
        canvas.drawCircle(-irisR * 0.30f, -irisR * 0.28f, irisR * 0.15f, specPaint);
        specPaint.setAlpha(130);
        canvas.drawCircle(irisR * 0.24f, irisR * 0.24f, irisR * 0.07f, specPaint);
        canvas.restore();

        // 5. Idle blink eyelid curtain
        if (blinkProgress > 0.01f) {
            float lidBottom = (ey - clipRy * 1.15f) + (clipRy * 2.25f) * blinkProgress;
            canvas.drawRect(ex - clipRx - 2f, ey - clipRy * 1.3f, ex + clipRx + 2f, lidBottom, lidPaint);
            lidLinePaint.setStrokeWidth(Math.max(2f, clipRy * 0.16f));
            canvas.drawLine(ex - clipRx, lidBottom, ex + clipRx, lidBottom, lidLinePaint);
        }

        canvas.restore();
    }

    private void drawThreeTomoe(Canvas canvas, float r, int alpha) {
        // Thin inner ring connecting the 3 tomoe
        ringPaint.setColor((alpha << 24) | 0x1A0406);
        ringPaint.setStrokeWidth(Math.max(1f, r * 0.055f));
        float orbitR = r * 0.56f;
        canvas.drawCircle(0f, 0f, orbitR, ringPaint);

        // Central black pupil
        blackPaint.setAlpha(alpha);
        canvas.drawCircle(0f, 0f, r * 0.22f, blackPaint);

        // 3 comma-shaped tomoe at 120-degree intervals
        float headR = r * 0.145f;
        for (int i = 0; i < 3; i++) {
            canvas.save();
            canvas.rotate(i * 120f);
            canvas.translate(0f, -orbitR);
            canvas.drawCircle(0f, 0f, headR, blackPaint);
            // Curved tail following the orbit
            bladePath.reset();
            bladePath.moveTo(0f, -headR * 0.85f);
            bladePath.quadTo(headR * 1.7f, -headR * 0.4f, headR * 1.55f, headR * 1.15f);
            bladePath.quadTo(headR * 0.7f, headR * 0.35f, 0f, headR * 0.75f);
            bladePath.close();
            canvas.drawPath(bladePath, blackPaint);
            canvas.restore();
        }
    }

    private void drawItachiMangekyou(Canvas canvas, float r, int alpha) {
        // Itachi's iconic 3-blade curved shuriken pinwheel
        blackPaint.setAlpha(alpha);
        for (int i = 0; i < 3; i++) {
            canvas.save();
            canvas.rotate(i * 120f);
            bladePath.reset();
            bladePath.moveTo(0f, -r * 0.22f);
            bladePath.cubicTo(r * 0.52f, -r * 0.28f, r * 0.88f, -r * 0.62f, r * 0.90f, -r * 0.14f);
            bladePath.cubicTo(r * 0.86f, r * 0.26f, r * 0.44f, r * 0.30f, r * 0.14f, r * 0.14f);
            bladePath.close();
            canvas.drawPath(bladePath, blackPaint);
            canvas.restore();
        }
        // Central ring + glowing crimson pinpoint core
        canvas.drawCircle(0f, 0f, r * 0.28f, blackPaint);
        irisPaint.setShader(null);
        irisPaint.setColor((alpha << 24) | 0xFF1E28);
        canvas.drawCircle(0f, 0f, r * 0.11f, irisPaint);
    }
}
