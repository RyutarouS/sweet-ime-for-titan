package io.github.sweetime;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The candidate window for a hardware keyboard: either a vertical list that
 * floats next to the text being typed (default), or a compact single-row bar
 * docked at the bottom of the screen. The view fills the input method window,
 * which covers the screen without resizing the app; only the active candidate
 * panel takes touches (see {@link SweetIme#onComputeInsets}).
 */
final class FloatingCandidates extends FrameLayout {
    /** Candidates shown at once in vertical floating mode; the page holding the selection is shown. */
    static final int PAGE = 9;

    private final LinearLayout panel;
    private final HorizontalScrollView barScroll;
    private final LinearLayout barRow;
    private final int[] location = new int[2];
    private boolean bottomBar;
    private boolean anchored;
    private float anchorX;
    private float anchorTop;
    private float anchorBottom;
    private int bottomInset;

    FloatingCandidates(Context context) {
        super(context);
        setClipChildren(false);
        panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(4), dp(4), dp(4), dp(4));
        panel.setElevation(dp(6));
        panel.setVisibility(GONE);
        addView(panel, new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START));

        barScroll = new HorizontalScrollView(context);
        barScroll.setHorizontalScrollBarEnabled(false);
        barScroll.setPadding(dp(6), dp(4), dp(6), dp(4));
        barScroll.setElevation(dp(6));
        barScroll.setVisibility(GONE);
        barRow = new LinearLayout(context);
        barRow.setOrientation(LinearLayout.HORIZONTAL);
        barRow.setGravity(Gravity.CENTER_VERTICAL);
        barScroll.addView(barRow, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LayoutParams barLp = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                dp(48), Gravity.BOTTOM | Gravity.START);
        barLp.leftMargin = dp(8);
        barLp.rightMargin = dp(8);
        addView(barScroll, barLp);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    /** Switches between cursor-anchored vertical list and bottom single-row bar. */
    void setBottomBar(boolean on) {
        if (bottomBar == on) return;
        bottomBar = on;
        panel.setVisibility(GONE);
        barScroll.setVisibility(GONE);
        requestLayout();
    }

    /** Space to keep clear at the bottom (the navigation bar). */
    void setBottomInset(int inset) {
        if (inset == bottomInset) return;
        bottomInset = inset;
        requestLayout();
    }

    /**
     * Places the list below (or, near the bottom, above) the text at these
     * screen coordinates.
     */
    void setAnchor(float x, float top, float bottom) {
        anchored = true;
        anchorX = x;
        anchorTop = top;
        anchorBottom = bottom;
        if (!bottomBar) requestLayout();
    }

    /** The app does not report where its text is: show the list at the bottom. */
    void clearAnchor() {
        if (!anchored) return;
        anchored = false;
        if (!bottomBar) requestLayout();
    }

    private View activePanel() {
        return bottomBar ? barScroll : panel;
    }

    boolean showing() {
        return activePanel().getVisibility() == VISIBLE;
    }

    void hidePanel() {
        if (panel.getVisibility() != GONE) {
            panel.setVisibility(GONE);
            panel.removeAllViews();
        }
        if (barScroll.getVisibility() != GONE) {
            barScroll.setVisibility(GONE);
            barRow.removeAllViews();
        }
    }

    /** Shows the candidates in either floating list or compact bottom bar mode. */
    void show(String[] items, int selected, Theme t, Typeface font, View.OnClickListener click) {
        if (items.length == 0) {
            hidePanel();
            return;
        }
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(dp(10));
        background.setColor(t.background);
        background.setStroke(Math.max(1, dp(1)), t.specialKey);

        if (bottomBar) {
            panel.setVisibility(GONE);
            barScroll.setBackground(background);
            barRow.removeAllViews();
            View selectedView = null;
            for (int i = 0; i < items.length; i++) {
                TextView view = new TextView(getContext());
                view.setText(items[i]);
                view.setTag(i);
                view.setOnClickListener(click);
                view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
                view.setTextColor(t.text);
                view.setSingleLine(true);
                view.setMinWidth(dp(44));
                view.setMinHeight(dp(38));
                view.setGravity(Gravity.CENTER);
                view.setPadding(dp(12), 0, dp(12), 0);
                boolean on = i == selected;
                view.setTypeface(font, on ? Typeface.BOLD : Typeface.NORMAL);
                if (on) {
                    GradientDrawable focus = new GradientDrawable();
                    focus.setCornerRadius(dp(6));
                    focus.setColor(t.focus);
                    view.setBackground(focus);
                    selectedView = view;
                }
                barRow.addView(view, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
                if (i + 1 < items.length) {
                    View sep = new View(getContext());
                    sep.setBackgroundColor(t.specialKey);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Math.max(1, dp(1)), dp(20));
                    lp.gravity = Gravity.CENTER_VERTICAL;
                    barRow.addView(sep, lp);
                }
            }
            barScroll.setVisibility(VISIBLE);
            final View target = selectedView;
            barScroll.post(() -> {
                if (target != null) {
                    barScroll.smoothScrollTo(Math.max(0, target.getLeft() - dp(32)), 0);
                } else {
                    barScroll.scrollTo(0, 0);
                }
            });
            requestLayout();
            return;
        }

        barScroll.setVisibility(GONE);
        panel.setBackground(background);
        int start = selected < 0 ? 0 : selected / PAGE * PAGE;
        int end = Math.min(items.length, start + PAGE);
        panel.removeAllViews();
        for (int i = start; i < end; i++) {
            TextView view = new TextView(getContext());
            view.setText(items[i]);
            view.setTag(i);
            view.setOnClickListener(click);
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
            view.setTextColor(t.text);
            view.setSingleLine(true);
            view.setEllipsize(android.text.TextUtils.TruncateAt.END);
            view.setMaxWidth(dp(360));
            view.setMinWidth(dp(96));
            view.setMinHeight(dp(36));
            view.setGravity(Gravity.CENTER_VERTICAL);
            view.setPadding(dp(12), 0, dp(12), 0);
            boolean on = i == selected;
            view.setTypeface(font, on ? Typeface.BOLD : Typeface.NORMAL);
            if (on) {
                GradientDrawable focus = new GradientDrawable();
                focus.setCornerRadius(dp(6));
                focus.setColor(t.focus);
                view.setBackground(focus);
            }
            panel.addView(view, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        if (items.length > PAGE) {
            TextView page = new TextView(getContext());
            page.setText((selected < 0 ? 1 : selected + 1) + " / " + items.length);
            page.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            page.setTextColor(t.subText);
            page.setGravity(Gravity.END);
            page.setPadding(dp(12), dp(2), dp(12), dp(2));
            panel.addView(page, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        panel.setVisibility(VISIBLE);
        requestLayout();
    }

    /** The list's state on screen, for dumpsys: its bounds and the center of its first row. */
    String describe() {
        View active = activePanel();
        LinearLayout container = bottomBar ? barRow : panel;
        if (!showing() || container.getChildCount() == 0) return "hidden";
        int[] at = new int[2];
        active.getLocationOnScreen(at);
        View first = container.getChildAt(0);
        int[] row = new int[2];
        first.getLocationOnScreen(row);
        return "shown rect=[" + at[0] + "," + at[1] + "][" + (at[0] + active.getWidth()) + ","
                + (at[1] + active.getHeight()) + "] first=" + (row[0] + first.getWidth() / 2) + ","
                + (row[1] + first.getHeight() / 2);
    }

    /** The active candidate panel's bounds in this view, or an empty rect when hidden. */
    void panelRect(Rect out) {
        View active = activePanel();
        if (!showing()) {
            out.setEmpty();
            return;
        }
        out.set(active.getLeft(), active.getTop(), active.getRight(), active.getBottom());
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        // Fill the window, which covers the screen.
        int height = MeasureSpec.getMode(heightSpec) == MeasureSpec.UNSPECIFIED
                ? getResources().getDisplayMetrics().heightPixels
                : MeasureSpec.getSize(heightSpec);
        super.onMeasure(widthSpec, MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        int width = right - left;
        int height = bottom - top;
        int gap = dp(6);
        if (bottomBar) {
            int margin = dp(8);
            int barH = barScroll.getMeasuredHeight();
            int y = Math.max(gap, height - bottomInset - gap - barH);
            barScroll.layout(margin, y, Math.max(margin, width - margin), y + barH);
            return;
        }
        int w = panel.getMeasuredWidth();
        int h = panel.getMeasuredHeight();
        int x;
        int y;
        if (anchored) {
            getLocationOnScreen(location);
            x = Math.round(anchorX) - location[0] - dp(12);
            y = Math.round(anchorBottom) - location[1] + gap;
            if (y + h > height - bottomInset - gap) {
                y = Math.round(anchorTop) - location[1] - gap - h;
            }
        } else {
            x = dp(16);
            y = height - bottomInset - gap - h;
        }
        x = Math.max(gap, Math.min(x, width - w - gap));
        y = Math.max(gap, Math.min(y, height - bottomInset - gap - h));
        panel.layout(x, y, x + w, y + h);
    }
}
