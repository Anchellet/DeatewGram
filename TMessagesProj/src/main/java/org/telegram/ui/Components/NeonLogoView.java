package org.telegram.ui.Components;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

import org.telegram.messenger.R;

/**
 * Neon "d" logo. Fades in (0.8s), then loops forever (3s): a flowing
 * pink / violet / blue gradient inside the letter, a moving shine band and a
 * pulsing violet halo. Rendered in real time, no video or GL involved.
 */
public class NeonLogoView extends View {

    private static final long INTRO_MS = 800;
    private static final long LOOP_MS = 3000;

    // first == last, so the gradient loops without a seam
    private static final int[] PALETTE = {
            0xFFCD78E1, 0xFFA06EEB, 0xFF6E96F5, 0xFF7DBEFA, 0xFFAA78F0, 0xFFCD78E1
    };
    private static final int VIOLET = 0xFF6E2DD2;

    private final Bitmap mask;
    private final Bitmap glow;
    private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint letterFill = new Paint();
    private final Paint glowFill = new Paint();
    private final Paint shineFill = new Paint();
    private final Paint layerPaint = new Paint();
    private final Matrix matrix = new Matrix();
    private final RectF dst = new RectF();

    private LinearGradient letterGradient, glowGradient, shineGradient;
    private int shaderSize;
    private float gx, gy;
    private long startTime;
    private float glowStrength = 1f;

    public NeonLogoView(Context context) {
        super(context);
        letterFill.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        glowFill.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        shineFill.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP));
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inScaled = false;
        mask = BitmapFactory.decodeResource(getResources(), R.drawable.neon_logo_mask, o);
        glow = BitmapFactory.decodeResource(getResources(), R.drawable.neon_logo_glow, o);
        startTime = SystemClock.elapsedRealtime();
    }

    /** 1 = full halo (dark backgrounds); lower it for light ones. */
    public void setGlowStrength(float strength) {
        glowStrength = strength;
        invalidate();
    }

    /** Replays the fade-in. */
    public void restart() {
        startTime = SystemClock.elapsedRealtime();
        invalidate();
    }

    private void buildShaders(int size) {
        shaderSize = size;
        float len = size * 1.15f;
        gx = len * 0.54f;
        gy = len * 0.84f;
        int[] tint = new int[PALETTE.length];
        for (int i = 0; i < PALETTE.length; i++) {
            tint[i] = mix(PALETTE[i], VIOLET, 0.55f);
        }
        letterGradient = new LinearGradient(0, 0, gx, gy, PALETTE, null, Shader.TileMode.REPEAT);
        glowGradient = new LinearGradient(0, 0, gx, gy, tint, null, Shader.TileMode.REPEAT);
        float half = size * 0.18f;
        shineGradient = new LinearGradient(-half, 0, half, 0,
                new int[]{0x00FFFFFF, 0x66FFFFFF, 0x00FFFFFF}, null, Shader.TileMode.CLAMP);
        letterFill.setShader(letterGradient);
        glowFill.setShader(glowGradient);
        shineFill.setShader(shineGradient);
    }

    private static int mix(int a, int b, float t) {
        return Color.rgb(
                (int) (Color.red(a) * (1 - t) + Color.red(b) * t),
                (int) (Color.green(a) * (1 - t) + Color.green(b) * t),
                (int) (Color.blue(a) * (1 - t) + Color.blue(b) * t));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        final int w = getWidth(), h = getHeight();
        final int size = Math.min(w, h);
        if (size <= 0 || mask == null || glow == null) {
            return;
        }
        if (size != shaderSize) {
            buildShaders(size);
        }

        final long t = SystemClock.elapsedRealtime() - startTime;
        float k = Math.min(1f, t / (float) INTRO_MS);
        k = k * k * (3 - 2 * k);                                   // ease in-out
        final float ph = (t % LOOP_MS) / (float) LOOP_MS;          // 0..1 loop phase
        final float pulse = 0.82f + 0.18f * (float) Math.sin(2 * Math.PI * ph);
        final float scale = 0.92f + 0.08f * k;

        canvas.save();
        canvas.translate((w - size) / 2f, (h - size) / 2f);
        canvas.scale(scale, scale, size / 2f, size / 2f);
        dst.set(0, 0, size, size);

        // 1) halo: glow mask filled with the (violet-tinted) flowing gradient
        layerPaint.setAlpha(Math.round(255 * Math.min(1f, k * pulse * glowStrength)));
        int save = canvas.saveLayer(0, 0, size, size, layerPaint);
        canvas.drawBitmap(glow, null, dst, bitmapPaint);
        matrix.setTranslate(-gx * ph, -gy * ph);
        glowGradient.setLocalMatrix(matrix);
        canvas.drawRect(dst, glowFill);
        canvas.restoreToCount(save);

        // 2) the letter itself + moving shine band
        layerPaint.setAlpha(Math.round(255 * k));
        save = canvas.saveLayer(0, 0, size, size, layerPaint);
        canvas.drawBitmap(mask, null, dst, bitmapPaint);
        matrix.setTranslate(-gx * ph, -gy * ph);
        letterGradient.setLocalMatrix(matrix);
        canvas.drawRect(dst, letterFill);
        matrix.setRotate(-30, 0, 0);
        matrix.postTranslate((ph * 2.2f - 0.6f) * size, 0);
        shineGradient.setLocalMatrix(matrix);
        canvas.drawRect(dst, shineFill);
        canvas.restoreToCount(save);

        canvas.restore();
        postInvalidateOnAnimation();
    }
}
