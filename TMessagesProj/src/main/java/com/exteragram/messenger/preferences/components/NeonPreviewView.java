package com.exteragram.messenger.preferences.components;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

import com.exteragram.messenger.utils.ui.NeonDesign;

import org.telegram.ui.ActionBar.Theme;

/** Small live preview of the current neon settings: two bubbles, an avatar ring and a voice waveform. */
public class NeonPreviewView extends View {

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path path = new Path();

    public NeonPreviewView(Context context) {
        super(context);
        text.setTextSize(dp(15));
        bar.setStrokeCap(Paint.Cap.ROUND);
        bar.setStrokeWidth(dp(2));
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), dp(150));
    }

    private void bubble(Canvas canvas, float l, float t, float r, float b, boolean out, String label) {
        rect.set(l, t, r, b);
        path.rewind();
        path.addRoundRect(rect, dp(16), dp(16), Path.Direction.CW);
        fill.setStyle(Paint.Style.FILL);
        fill.setColor(Theme.getColor(out ? Theme.key_chat_outBubble : Theme.key_chat_inBubble));
        canvas.drawPath(path, fill);
        final float live = NeonDesign.liveFactor();
        final int color = NeonDesign.color(out);
        fill.setStyle(Paint.Style.STROKE);
        fill.setStrokeWidth(dp(6));
        fill.setColor(color);
        fill.setAlpha(Math.min(255, (int) (255 * NeonDesign.glowLevel() / 20f * live)));
        canvas.drawPath(path, fill);
        NeonDesign.outline(canvas, path, color, Math.min(255, (int) (255 * live)));
        text.setColor(Theme.getColor(out ? Theme.key_chat_messageTextOut : Theme.key_chat_messageTextIn));
        canvas.drawText(label, l + dp(14), (t + b) / 2f + dp(5), text);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        final float w = getMeasuredWidth();
        bubble(canvas, dp(66), dp(14), dp(66) + dp(150), dp(56), false, "Hello!");
        bubble(canvas, w - dp(16) - dp(150), dp(64), w - dp(16), dp(106), true, "Neon preview");

        final float cx = dp(34), cy = dp(36);
        fill.setStyle(Paint.Style.FILL);
        fill.setColor(Theme.getColor(Theme.key_chat_inBubble));
        canvas.drawCircle(cx, cy, dp(18), fill);
        NeonDesign.circle(canvas, cx, cy, dp(21), NeonDesign.color(true), 230);

        final int color = NeonDesign.color(true);
        final int inner = (NeonDesign.color(false) & 0x00FFFFFF) | 0x78000000;
        final float x0 = dp(16), y = dp(128);
        for (int i = 0; i < 28; i++) {
            final float h = dp(3) + dp(9) * (0.5f + 0.5f * (float) Math.sin(i * 0.7) * (float) Math.cos(i * 0.23));
            bar.setColor(i < 16 ? color : inner);
            canvas.drawLine(x0 + i * dp(6), y - h, x0 + i * dp(6), y + h, bar);
        }
        if (NeonDesign.isLive()) {
            postInvalidateOnAnimation();
        }
    }
}
