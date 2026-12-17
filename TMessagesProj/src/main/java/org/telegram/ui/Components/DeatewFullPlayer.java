package org.telegram.ui.Components;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import com.exteragram.messenger.utils.ui.NeonDesign;

import org.telegram.messenger.MediaController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;

import java.util.function.Supplier;

/** Full screen player. Polls MediaController only while it is on screen. */
public class DeatewFullPlayer extends Dialog {
    private final Supplier<Bitmap> cover;
    private ImageView image;
    private Bitmap shown;
    private TextView title, author, play;
    private TextView elapsed, remaining;
    private TextView close;
    private FrameLayout root;
    private SeekBar seek;
    private boolean dragging;
    private final Runnable tick = this::update;

    public DeatewFullPlayer(Context context, Supplier<Bitmap> cover) {
        super(context, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        this.cover = cover;
        root = new FrameLayout(context);
        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        content.setPadding(dp(24), dp(48), dp(24), dp(24));
        content.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(content);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xFF1B0F33, 0xFF07060A}));

        close = text(context, 18, NeonDesign.color(false));
        close.setText("\u2715");
        close.setGravity(Gravity.CENTER);
        close.setBackground(createButtonBackground());
        close.setOnClickListener(v -> dismiss());
        FrameLayout.LayoutParams closeParams = new FrameLayout.LayoutParams(dp(48), dp(48), Gravity.TOP | Gravity.END);
        closeParams.setMargins(0, dp(12), dp(12), 0);
        root.addView(close, closeParams);

        image = new ImageView(context);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        GradientDrawable frame = new GradientDrawable();
        frame.setColor(0xFF15131D);
        frame.setCornerRadius(dp(24));
        frame.setStroke(dp(2), NeonDesign.color(true));
        image.setBackground(frame);
        image.setClipToOutline(true);
        int size = Math.min(context.getResources().getDisplayMetrics().widthPixels - dp(48), context.getResources().getDisplayMetrics().heightPixels / 2);
        content.addView(image, new LinearLayout.LayoutParams(size, size));

        title = text(context, 22, 0xFFFFFFFF);
        title.setGravity(Gravity.CENTER);
        content.addView(title, LayoutHelper.createLinear(-1, -2, 0, 28, 0, 0));
        author = text(context, 15, 0xFF8E8A99);
        author.setGravity(Gravity.CENTER);
        content.addView(author, LayoutHelper.createLinear(-1, -2, 0, 6, 0, 16));

        seek = new SeekBar(context);
        seek.setMax(1000);
        seek.getProgressDrawable().setTint(NeonDesign.color(true));
        seek.getThumb().setTint(NeonDesign.color(false));
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean user) {}
            @Override public void onStartTrackingTouch(SeekBar s) { dragging = true; }
            @Override public void onStopTrackingTouch(SeekBar s) {
                dragging = false;
                MessageObject m = MediaController.getInstance().getPlayingMessageObject();
                if (m != null) MediaController.getInstance().seekToProgress(m, s.getProgress() / 1000f);
            }
        });
        content.addView(seek, LayoutHelper.createLinear(-1, 40));

        LinearLayout times = new LinearLayout(context);
        times.setOrientation(LinearLayout.HORIZONTAL);
        elapsed = text(context, 12, 0xFFAAA6B4);
        remaining = text(context, 12, 0xFFAAA6B4);
        elapsed.setGravity(Gravity.START);
        remaining.setGravity(Gravity.END);
        times.addView(elapsed, new LinearLayout.LayoutParams(0, -2, 1));
        times.addView(remaining, new LinearLayout.LayoutParams(0, -2, 1));
        content.addView(times, LayoutHelper.createLinear(-1, -2));

        LinearLayout buttons = new LinearLayout(context);
        button(buttons, "\u23EE\uFE0E", () -> MediaController.getInstance().playPreviousMessage());
        play = button(buttons, "", () -> {
            MediaController c = MediaController.getInstance();
            MessageObject m = c.getPlayingMessageObject();
            if (m == null) return;
            if (c.isMessagePaused()) c.playMessage(m); else c.pauseMessage(m);
        });
        button(buttons, "\u23ED\uFE0E", () -> MediaController.getInstance().playNextMessage());
        content.addView(buttons, LayoutHelper.createLinear(-1, 80, 0, 16, 0, 0));
        setContentView(root);
    }

    private GradientDrawable createButtonBackground() {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(0x26FFFFFF);
        drawable.setCornerRadius(dp(24));
        drawable.setStroke(dp(1), NeonDesign.color(true));
        return drawable;
    }

    private TextView text(Context context, int sp, int color) {
        TextView v = new TextView(context);
        v.setTextSize(sp);
        v.setTextColor(color);
        v.setGravity(Gravity.CENTER);
        v.setSingleLine(true);
        return v;
    }

    private TextView button(LinearLayout row, String label, Runnable action) {
        TextView v = text(row.getContext(), 36, NeonDesign.color(false));
        v.setText(label);
        v.setBackground(createButtonBackground());
        v.setOnClickListener(x -> { action.run(); x.removeCallbacks(tick); update(); });
        row.addView(v, new LinearLayout.LayoutParams(0, -1, 1));
        return v;
    }

    private void update() {
        MediaController c = MediaController.getInstance();
        MessageObject m = c.getPlayingMessageObject();
        if (m == null) { dismiss(); return; }
        title.setText(m.getMusicTitle());
        author.setText(m.getMusicAuthor());
        final Bitmap bitmap = cover.get();
        final Bitmap next = bitmap == null || bitmap.isRecycled() ? null : bitmap;
        if (next != shown) image.setImageBitmap(shown = next);
        play.setText(c.isMessagePaused() ? "\u25B6\uFE0E" : "\u23F8\uFE0E");
        if (!dragging) seek.setProgress((int) (m.audioProgress * 1000));
        int duration = (int) m.getDuration();
        int current = (int) (duration * m.audioProgress);
        elapsed.setText(formatTime(current));
        remaining.setText("-" + formatTime(Math.max(0, duration - current)));
        seek.removeCallbacks(tick);
        seek.postDelayed(tick, 500);
    }

    private String formatTime(int seconds) {
        seconds = Math.max(0, seconds);
        return String.format(java.util.Locale.getDefault(), "%d:%02d", seconds / 60, seconds % 60);
    }

    @Override protected void onStart() { super.onStart(); update(); }

    @Override protected void onStop() { seek.removeCallbacks(tick); super.onStop(); }
}
