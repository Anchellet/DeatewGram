package org.telegram.ui.Components;

import android.content.Context;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;


/**
 * Full-screen cold-start splash: dark background + {@link NeonLogoView}.
 * Shown once per process, then fades out and removes itself.
 */
public class NeonSplashOverlay extends FrameLayout {

    public static final int BACKGROUND = 0xFF07060A;   // same as the icon background
    private static final long SHOW_MS = 1700;
    private static final long FADE_MS = 350;

    private static boolean shown;

    private final NeonLogoView logo;

    /** Attach to the root layout. Returns false if it was already shown this launch. */
    public static boolean show(Context context, ViewGroup root) {
        if (shown) {
            return false;
        }
        shown = true;
        NeonSplashOverlay overlay = new NeonSplashOverlay(context);
        root.addView(overlay, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        overlay.start();
        return true;
    }

    private NeonSplashOverlay(Context context) {
        super(context);
        setBackgroundColor(BACKGROUND);
        setClickable(true);   // swallow touches while visible
        logo = new NeonLogoView(context);
        addView(logo, LayoutHelper.createFrame(240, 240, Gravity.CENTER));
    }

    private void start() {
        logo.restart();
        postDelayed(() -> animate()
                .alpha(0f)
                .setDuration(FADE_MS)
                .withEndAction(() -> {
                    if (getParent() instanceof ViewGroup) {
                        ((ViewGroup) getParent()).removeView(this);
                    }
                })
                .start(), SHOW_MS);
    }
}
