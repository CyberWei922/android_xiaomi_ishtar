package org.evolutionx.ishtar.edgetouch;

import android.content.Context;
import android.graphics.PixelFormat;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;

public class EdgeTouchIndicatorView extends FrameLayout {
    private final EdgeTouchIndicatorDrawable mLeftDrawable;
    private final EdgeTouchIndicatorDrawable mRightDrawable;

    public EdgeTouchIndicatorView(Context context) {
        super(context);
        mLeftDrawable = new EdgeTouchIndicatorDrawable(context, false);
        mRightDrawable = new EdgeTouchIndicatorDrawable(context, true);

        ImageView left = new ImageView(context);
        left.setImageDrawable(mLeftDrawable);
        addView(left, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        ImageView right = new ImageView(context);
        right.setImageDrawable(mRightDrawable);
        addView(right, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
    }

    public void showEdgeWidth(int widthPx) {
        mLeftDrawable.setWidth(widthPx);
        mRightDrawable.setWidth(widthPx);
    }

    public WindowManager.LayoutParams createLayoutParams(WindowManager.LayoutParams parentAttrs) {
        int copiedFlags = parentAttrs != null
                ? (parentAttrs.flags & WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
                : 0;
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                        | copiedFlags,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        lp.setTitle("IshtarEdgeTouchIndicator");
        return lp;
    }
}
