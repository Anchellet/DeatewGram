package com.exteragram.messenger.preferences.components;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

import com.exteragram.messenger.ExteraConfig;
import com.exteragram.messenger.utils.ui.NeonDesign;

/** Static sketch of the player that follows the "Player view" settings. */
@SuppressLint("ViewConstructor")
public class DeatewPlayerPreview extends View {

    public static final int HEIGHT_DP = 190;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();

    public DeatewPlayerPreview(Context context) {
        super(context);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), dp(HEIGHT_DP));
    }

    private void pill(Canvas canvas, float left, float top, float width, float height, int color) {
        paint.setColor(color);
        rect.set(left, top, left + width, top + height);
        canvas.drawRoundRect(rect, height / 2, height / 2, paint);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        final float w = getWidth();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF0B0910);
        rect.set(dp(12), dp(8), w - dp(12), getHeight() - dp(8));
        canvas.drawRoundRect(rect, dp(20), dp(20), paint);

        // cover
        final int style = ExteraConfig.getPlayerCover();
        final float cx = dp(76), cy = dp(68), r = dp(38);
        rect.set(cx - r, cy - r, cx + r, cy + r);
        final float corner = style == 0 ? dp(10) : r;
        paint.setColor(0xFF2A2236);
        canvas.drawRoundRect(rect, corner, corner, paint);
        if (style == 2) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1));
            paint.setColor(0x44FFFFFF);
            canvas.drawCircle(cx, cy, r * 0.7f, paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(NeonDesign.color(false));
            canvas.drawCircle(cx, cy, dp(4), paint);
        }
        if (ExteraConfig.getPlayerRing()) {
            rect.inset(-dp(3), -dp(3));
            path.rewind();
            path.addArc(rect, -90, 250);
            NeonDesign.outline(canvas, path, NeonDesign.color(true), 255);
        }

        // title and author
        final float left = dp(130), right = w - dp(30);
        final boolean center = ExteraConfig.getPlayerCenterTitle();
        final float titleWidth = (right - left) * 0.7f, authorWidth = (right - left) * 0.45f;
        pill(canvas, center ? (left + right - titleWidth) / 2 : left, dp(50), titleWidth, dp(10), 0xFFFFFFFF);
        if (ExteraConfig.getPlayerShowAuthor()) {
            pill(canvas, center ? (left + right - authorWidth) / 2 : left, dp(72), authorWidth, dp(8), 0xFF8E8A99);
        }

        // progress and buttons
        pill(canvas, dp(32), dp(122), w - dp(64), dp(4), 0xFF3A3446);
        pill(canvas, dp(32), dp(122), (w - dp(64)) * 0.4f, dp(4), NeonDesign.color(true));
        paint.setColor(0xFFFFFFFF);
        canvas.drawCircle(w / 2 - dp(56), dp(152), dp(6), paint);
        canvas.drawCircle(w / 2, dp(152), dp(10), paint);
        canvas.drawCircle(w / 2 + dp(56), dp(152), dp(6), paint);
        if (ExteraConfig.getPlayerShowRepeat()) {
            paint.setColor(0xFF8E8A99);
            canvas.drawCircle(dp(40), dp(152), dp(5), paint);
        }
        if (ExteraConfig.getNeonPlayer()) {
            path.rewind();
            path.addCircle(w / 2, dp(152), dp(17), Path.Direction.CW);
            NeonDesign.outline(canvas, path, NeonDesign.color(false), 230);
        }
        if (ExteraConfig.getMiniPlayerNeon()) {
            rect.set(dp(16), dp(12), w - dp(16), getHeight() - dp(12));
            path.rewind();
            path.addRoundRect(rect, dp(18), dp(18), Path.Direction.CW);
            NeonDesign.outline(canvas, path, NeonDesign.color(false), 90);
        }
    }
}
