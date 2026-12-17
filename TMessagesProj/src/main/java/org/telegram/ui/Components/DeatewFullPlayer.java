package org.telegram.ui.Components;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import com.exteragram.messenger.utils.ui.NeonDesign;

import org.telegram.messenger.MediaController;
import org.telegram.messenger.MessageObject;

import java.util.function.Supplier;

/** Full screen player. Polls MediaController only while it is on screen. */
public class DeatewFullPlayer extends Dialog {
    private final Supplier<Bitmap> cover;
    private ImageView image;
    private Bitmap shown;
    private TextView title, author, play;
    private SeekBar seek;
    private boolean dragging;
    private final Runnable tick = this::update;

    public DeatewFullPlayer(Context context, Supplier<Bitmap> cover) {
        super(context, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        this.cover = cover;
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(24), dp(24), dp(24), dp(24));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xFF1B0F33, 0xFF07060A}));

        image = new ImageView(context);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        GradientDrawable frame = new GradientDrawable();
        frame.setColor(0xFF15131D);
        frame.setCornerRadius(dp(24));
        frame.setStroke(dp(2), NeonDesign.color(true));
        image.setBackground(frame);
        image.setClipToOutline(true);
        int size = Math.min(context.getResources().getDisplayMetrics().widthPixels - dp(48), context.getResources().getDisplayMetrics().heightPixels / 2);
        root.addView(image, new LinearLayout.LayoutParams(size, size));

        title = text(context, 22, 0xFFFFFFFF);
        root.addView(title, LayoutHelper.createLinear(-1, -2, 0, 28, 0, 0));
        author = text(context, 15, 0xFF8E8A99);
        root.addView(author, LayoutHelper.createLinear(-1, -2, 0, 6, 0, 16));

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
        root.addView(seek, LayoutHelper.createLinear(-1, 40));

        LinearLayout buttons = new LinearLayout(context);
        button(buttons, "\u23EE\uFE0E", () -> MediaController.getInstance().playPreviousMessage());
        play = button(buttons, "", () -> {
            MediaController c = MediaController.getInstance();
            MessageObject m = c.getPlayingMessageObject();
            if (m == null) return;
            if (c.isMessagePaused()) c.playMessage(m); else c.pauseMessage(m);
        });
        button(buttons, "\u23ED\uFE0E", () -> MediaController.getInstance().playNextMessage());
        root.addView(buttons, LayoutHelper.createLinear(-1, 80, 0, 16, 0, 0));
        setContentView(root);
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
        seek.removeCallbacks(tick);
        seek.postDelayed(tick, 500);
    }

    @Override protected void onStart() { super.onStart(); update(); }

    @Override protected void onStop() { seek.removeCallbacks(tick); super.onStop(); }
}
