package com.exteragram.messenger.utils.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

import com.exteragram.messenger.ExteraConfig;

/** Shared neon outline: a soft halo plus a bright core, without blur filters or allocations. */
public final class NeonDesign {

    // {primary, secondary}
    private static final int[][] COLORS = {{0xFFB36BFF, 0xFF22E5FF}, {0xFFFF4FA3, 0xFFB36BFF}, {0xFF39FF88, 0xFF22E5FF},
            {0xFF3D8BFF, 0xFF22E5FF}, {0xFFFF3B55, 0xFFFF8A3D}, {0xFFFFC93D, 0xFFFF8A3D}, {0xFFFFFFFF, 0xFFB8C4D6}};
    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public static int color(boolean primary) {
        final int index = Math.max(0, Math.min(COLORS.length - 1, ExteraConfig.getNeonColor()));
        return COLORS[index][primary != ExteraConfig.getNeonSwapColors() ? 0 : 1];
    }

    /** 0 = no glow, 2 = default, 3 = strong. */
    public static int glowLevel() {
        return Math.max(0, Math.min(3, ExteraConfig.getNeonGlowLevel()));
    }

    private static final Path shapePath = new Path();
    private static long flashStart;
    private static long typingUntil;

    /** Short bright flash of all bubble outlines (message sent). */
    public static void triggerFlash() {
        if (ExteraConfig.getNeonFlashOnSend()) {
            flashStart = android.os.SystemClock.uptimeMillis();
        }
    }

    /** The other side started or stopped typing. */
    public static void setTyping(boolean typing) {
        typingUntil = typing ? android.os.SystemClock.uptimeMillis() + 7000 : 0;
    }

    /** True while something animates, so the chat has to redraw bubbles. */
    public static boolean isLive() {
        final long now = android.os.SystemClock.uptimeMillis();
        return now - flashStart < 700 || (ExteraConfig.getNeonPulseOnTyping() && now < typingUntil) || ExteraConfig.getNeonBreathing();
    }

    /** Brightness multiplier for bubble outlines. */
    public static float liveFactor() {
        final long now = android.os.SystemClock.uptimeMillis();
        float f = 1f;
        final long since = now - flashStart;
        if (since >= 0 && since < 700) {
            f += (1f - since / 700f) * 1.2f;
        }
        if (ExteraConfig.getNeonPulseOnTyping() && now < typingUntil) {
            f *= 0.65f + 0.35f * (0.5f + 0.5f * (float) Math.sin(now / 160.0));
        }
        if (ExteraConfig.getNeonBreathing()) {
            f *= 0.8f + 0.2f * (float) Math.sin(now / 900.0);
        }
        return f;
    }

    public static void circle(Canvas canvas, float cx, float cy, float radius, int color, int alpha) {
        shapePath.rewind();
        shapePath.addCircle(cx, cy, radius, Path.Direction.CW);
        outline(canvas, shapePath, color, alpha);
    }

    public static void line(Canvas canvas, float x1, float y, float x2, int color, int alpha) {
        shapePath.rewind();
        shapePath.moveTo(x1, y);
        shapePath.lineTo(x2, y);
        outline(canvas, shapePath, color, alpha);
    }

    public static void outline(Canvas canvas, Path path, int color, int alpha) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(color);
        final int glow = glowLevel();
        final int core = dp(1 + Math.max(0, Math.min(2, ExteraConfig.getNeonLineWidth())));
        if (glow > 0) {
            paint.setAlpha(alpha * glow / 8);
            paint.setStrokeWidth(core + dp(glow));
            canvas.drawPath(path, paint);
        }
        paint.setAlpha(alpha);
        paint.setStrokeWidth(core);
        canvas.drawPath(path, paint);
    }
}
