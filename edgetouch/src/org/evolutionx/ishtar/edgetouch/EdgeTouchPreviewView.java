package org.evolutionx.ishtar.edgetouch;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class EdgeTouchPreviewView extends View {
    private final Paint mFramePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mScreenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mEdgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mNotchPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF mPhoneRect = new RectF();
    private final RectF mScreenRect = new RectF();
    private final Path mClipPath = new Path();

    private boolean mEnabled = true;
    private int mAreaPx = 30;

    public EdgeTouchPreviewView(Context context) {
        this(context, null);
    }

    public EdgeTouchPreviewView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        int accent = 0xFF1A73E8;
        int outline = 0xFF888888;
        int surface = 0x18888888;
        TypedArray ta = context.obtainStyledAttributes(new int[]{
                android.R.attr.colorAccent,
                android.R.attr.textColorSecondary,
        });
        accent = ta.getColor(0, accent);
        outline = ta.getColor(1, outline);
        ta.recycle();

        mFramePaint.setStyle(Paint.Style.STROKE);
        mFramePaint.setStrokeWidth(dp(2.5f));
        mFramePaint.setColor(Color.argb(180, Color.red(outline), Color.green(outline), Color.blue(outline)));

        mScreenPaint.setStyle(Paint.Style.FILL);
        mScreenPaint.setColor(surface);

        mEdgePaint.setStyle(Paint.Style.FILL);
        mEdgePaint.setColor(Color.argb(128, Color.red(accent), Color.green(accent), Color.blue(accent)));

        mNotchPaint.setStyle(Paint.Style.FILL);
        mNotchPaint.setColor(Color.argb(150, Color.red(outline), Color.green(outline), Color.blue(outline)));
    }

    public void setPreviewState(boolean enabled, int areaPx) {
        mEnabled = enabled;
        mAreaPx = areaPx;
        invalidate();
    }

    private float dp(float v) {
        return v * getResources().getDisplayMetrics().density;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float phoneH = h - dp(24);
        float phoneW = phoneH * 0.46f;
        float left = (w - phoneW) / 2f;
        float top = dp(12);
        float radius = dp(18);

        mPhoneRect.set(left, top, left + phoneW, top + phoneH);
        float inset = dp(4);
        mScreenRect.set(left + inset, top + inset, left + phoneW - inset, top + phoneH - inset);

        canvas.drawRoundRect(mScreenRect, radius - dp(2), radius - dp(2), mScreenPaint);

        if (mEnabled && mAreaPx > 0) {
            canvas.save();
            mClipPath.reset();
            mClipPath.addRoundRect(mScreenRect, radius - dp(2), radius - dp(2), Path.Direction.CW);
            canvas.clipPath(mClipPath);
            float bandW = mScreenRect.width() * (mAreaPx / 260f);
            canvas.drawRect(mScreenRect.left, mScreenRect.top, mScreenRect.left + bandW, mScreenRect.bottom, mEdgePaint);
            canvas.drawRect(mScreenRect.right - bandW, mScreenRect.top, mScreenRect.right, mScreenRect.bottom, mEdgePaint);
            canvas.restore();
        }

        canvas.drawCircle(mPhoneRect.centerX(), mScreenRect.top + dp(9), dp(2.8f), mNotchPaint);
        canvas.drawRoundRect(mPhoneRect, radius, radius, mFramePaint);
    }
}
