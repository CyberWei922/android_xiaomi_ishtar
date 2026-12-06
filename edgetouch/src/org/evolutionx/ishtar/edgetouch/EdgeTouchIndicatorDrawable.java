package org.evolutionx.ishtar.edgetouch;

import android.animation.TimeAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class EdgeTouchIndicatorDrawable extends Drawable {
    private static final int MSG_SET_WIDTH = 1;
    private static final int MSG_HIDE = 2;

    private static final long ANIMATION_DURATION_MS = 180L;
    private static final long HIDE_DELAY_MS = 750L;
    private static final int ALPHA_MAX = 110;

    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final boolean mRightEdge;
    private final TimeAnimator mTimeAnimator = new TimeAnimator();

    private float mFinalWidth;
    private float mCurrentWidth;
    private float mWidthChangePerMs;

    private final Handler mHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message msg) {
            if (msg.what == MSG_SET_WIDTH) {
                mTimeAnimator.end();
                mFinalWidth = msg.arg1;
                mWidthChangePerMs = Math.abs(mCurrentWidth - mFinalWidth) / ANIMATION_DURATION_MS;
                mTimeAnimator.start();
            } else if (msg.what == MSG_HIDE) {
                removeMessages(MSG_SET_WIDTH);
                sendMessageDelayed(obtainMessage(MSG_SET_WIDTH, 0, 0), HIDE_DELAY_MS);
            }
        }
    };

    public EdgeTouchIndicatorDrawable(Context context, boolean rightEdge) {
        mRightEdge = rightEdge;
        int accent = 0xFF1A73E8;
        TypedArray ta = context.obtainStyledAttributes(new int[]{android.R.attr.colorAccent});
        accent = ta.getColor(0, accent);
        ta.recycle();
        mPaint.setColor(Color.argb(ALPHA_MAX, Color.red(accent), Color.green(accent), Color.blue(accent)));

        mTimeAnimator.setTimeListener((animation, totalTime, deltaTime) -> {
            updateCurrentWidth(totalTime, deltaTime);
            invalidateSelf();
        });
    }

    private void updateCurrentWidth(long totalTime, long deltaTime) {
        synchronized (mTimeAnimator) {
            float step = deltaTime * mWidthChangePerMs;
            if (totalTime >= ANIMATION_DURATION_MS || step >= Math.abs(mFinalWidth - mCurrentWidth)) {
                mCurrentWidth = mFinalWidth;
                mTimeAnimator.end();
            } else {
                float dir = mCurrentWidth < mFinalWidth ? 1f : -1f;
                mCurrentWidth += dir * step;
            }
        }
    }

    public void setWidth(int widthPx) {
        mHandler.removeMessages(MSG_HIDE);
        mHandler.removeMessages(MSG_SET_WIDTH);
        mHandler.sendMessage(mHandler.obtainMessage(MSG_SET_WIDTH, widthPx, 0));
        if (widthPx > 0) {
            mHandler.sendEmptyMessage(MSG_HIDE);
        }
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        int width = Math.round(mCurrentWidth);
        if (width <= 0) {
            return;
        }
        Rect bounds = getBounds();
        int height = bounds.height();
        if (mRightEdge) {
            canvas.drawRect(bounds.width() - width, 0, bounds.width(), height, mPaint);
        } else {
            canvas.drawRect(0, 0, width, height, mPaint);
        }
    }

    @Override
    public void setAlpha(int alpha) {
        mPaint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        mPaint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
