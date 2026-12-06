package org.evolutionx.ishtar.edgetouch;

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

public class EdgeTouchPreviewPreference extends Preference {
    private EdgeTouchPreviewView mPreviewView;
    private boolean mEnabled = true;
    private int mAreaPx = 30;

    public EdgeTouchPreviewPreference(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        setLayoutResource(R.layout.edge_touch_preview);
        setSelectable(false);
    }

    public void setPreviewState(boolean enabled, int areaPx) {
        mEnabled = enabled;
        mAreaPx = areaPx;
        if (mPreviewView != null) {
            mPreviewView.setPreviewState(enabled, areaPx);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        mPreviewView = (EdgeTouchPreviewView) holder.findViewById(R.id.edge_touch_preview_view);
        if (mPreviewView != null) {
            mPreviewView.setPreviewState(mEnabled, mAreaPx);
        }
    }
}
