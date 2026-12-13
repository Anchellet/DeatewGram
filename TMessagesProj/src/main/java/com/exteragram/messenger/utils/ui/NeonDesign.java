package com.exteragram.messenger.utils.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

import com.exteragram.messenger.ExteraConfig;

/** Shared neon outline: a soft halo plus a bright core, without blur filters or allocations. */
public final class NeonDesign {

    // {primary, secondary}
    private static final int[][] COLORS = {{0xFFB36BFF, 0xFF22E5FF}, {0xFFFF4FA3, 0xFFB36BFF}, {0xFF39FF88, 0xFF22E5FF}};
    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public static int color(boolean primary) {
        final int index = Math.max(0, Math.min(COLORS.length - 1, ExteraConfig.getNeonColor()));
        return COLORS[index][primary ? 0 : 1];
    }

    public static void outline(Canvas canvas, Path path, int color, int alpha) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(color);
        paint.setAlpha(alpha / 4);
        paint.setStrokeWidth(dp(3));
        canvas.drawPath(path, paint);
        paint.setAlpha(alpha);
        paint.setStrokeWidth(dp(1));
        canvas.drawPath(path, paint);
    }
}
