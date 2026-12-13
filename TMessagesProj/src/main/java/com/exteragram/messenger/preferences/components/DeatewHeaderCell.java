package com.exteragram.messenger.preferences.components;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.LocaleController.getString;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.Components.LayoutHelper;

/** Static neon card on top of the DeatewGram settings: no animations, no custom drawing. */
@SuppressLint("ViewConstructor")
public class DeatewHeaderCell extends LinearLayout {

    public static final int HEIGHT_DP = 184;

    private final TextView status;

    public DeatewHeaderCell(Context context) {
        super(context);
        setPadding(dp(12), dp(8), dp(12), dp(8));

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(VERTICAL);
        card.setGravity(Gravity.CENTER);
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xFF07060A);
        background.setCornerRadius(dp(20));
        background.setStroke(dp(1.33f), 0xFFB36BFF);
        card.setBackground(background);
        addView(card, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        ImageView icon = new ImageView(context);
        icon.setImageResource(R.drawable.deatew_icon);
        icon.setClipToOutline(true);
        icon.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(18));
            }
        });
        card.addView(icon, LayoutHelper.createLinear(80, 80, Gravity.CENTER_HORIZONTAL));

        TextView title = new TextView(context);
        title.setText("DeatewGram");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(20);
        title.setTypeface(AndroidUtilities.bold());
        card.addView(title, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 0, 8, 0, 0));

        status = new TextView(context);
        status.setTextSize(13);
        card.addView(status, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 0, 2, 0, 0));
    }

    public void setActive(boolean ghost) {
        status.setText(getString(ghost ? R.string.GhostModeEnabled : R.string.GhostModeDisabled));
        status.setTextColor(ghost ? 0xFF22E5FF : 0xFF8E8A99);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(dp(HEIGHT_DP), MeasureSpec.EXACTLY));
    }
}
