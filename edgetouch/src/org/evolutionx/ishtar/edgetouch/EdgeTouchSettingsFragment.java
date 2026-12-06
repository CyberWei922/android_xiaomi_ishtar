package org.evolutionx.ishtar.edgetouch;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.WindowManager;

import androidx.preference.PreferenceFragmentCompat;

import com.android.settingslib.widget.MainSwitchPreference;
import com.android.settingslib.widget.SliderPreference;

public class EdgeTouchSettingsFragment extends PreferenceFragmentCompat {
    private static final String TAG = "IshtarEdgeTouch";
    private static final String KEY_PREVIEW = "edge_touch_preview";
    private static final String KEY_ENABLE = "edge_touch_enable";
    private static final String KEY_AREA = "edge_touch_area";

    private static final String[] AREA_VALUES = {"20", "30", "45", "60"};
    private static final int[] AREA_PX = {20, 30, 45, 60};

    private EdgeTouchPreviewPreference mPreviewPref;
    private MainSwitchPreference mEnablePref;
    private SliderPreference mAreaPref;

    private WindowManager mWindowManager;
    private EdgeTouchIndicatorView mIndicatorView;
    private boolean mIndicatorAdded;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Activity activity = getActivity();
        if (activity != null) {
            mWindowManager = (WindowManager) activity.getSystemService(Context.WINDOW_SERVICE);
            mIndicatorView = new EdgeTouchIndicatorView(activity);
        }
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.edge_touch_settings, rootKey);

        mPreviewPref = findPreference(KEY_PREVIEW);
        mEnablePref = findPreference(KEY_ENABLE);
        mAreaPref = findPreference(KEY_AREA);

        boolean enabled = EdgeTouchController.isEnabled();
        int index = areaToIndex(EdgeTouchController.getArea());
        String[] labels = getResources().getStringArray(R.array.edge_touch_area_entries);

        if (mPreviewPref != null) {
            mPreviewPref.setPreviewState(enabled, AREA_PX[index]);
        }

        if (mEnablePref != null) {
            mEnablePref.setChecked(enabled);
            mEnablePref.addOnSwitchChangeListener((buttonView, isChecked) -> {
                EdgeTouchController.setEnabled(isChecked);
                int curIdx = mAreaPref != null ? clampIndex(mAreaPref.getValue()) : index;
                if (mAreaPref != null) {
                    mAreaPref.setEnabled(isChecked);
                }
                if (mPreviewPref != null) {
                    mPreviewPref.setPreviewState(isChecked, AREA_PX[curIdx]);
                }
                if (mIndicatorView != null) {
                    mIndicatorView.showEdgeWidth(isChecked ? AREA_PX[curIdx] : 0);
                }
            });
        }

        if (mAreaPref != null) {
            mAreaPref.setMin(0);
            mAreaPref.setMax(AREA_VALUES.length - 1);
            mAreaPref.setSliderIncrement(1);
            mAreaPref.setUpdatesContinuously(true);
            mAreaPref.setValue(index);
            mAreaPref.setEnabled(enabled);
            mAreaPref.setSummary(labels[index]);
            mAreaPref.setOnPreferenceChangeListener((pref, newValue) -> {
                int newIdx = clampIndex((Integer) newValue);
                EdgeTouchController.setArea(AREA_VALUES[newIdx]);
                mAreaPref.setSummary(labels[newIdx]);
                if (mPreviewPref != null) {
                    mPreviewPref.setPreviewState(true, AREA_PX[newIdx]);
                }
                if (mIndicatorView != null) {
                    mIndicatorView.showEdgeWidth(AREA_PX[newIdx]);
                }
                return true;
            });
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mWindowManager != null && mIndicatorView != null && !mIndicatorAdded) {
            Activity activity = getActivity();
            try {
                mWindowManager.addView(mIndicatorView,
                        mIndicatorView.createLayoutParams(
                                activity != null ? activity.getWindow().getAttributes() : null));
                mIndicatorAdded = true;
            } catch (RuntimeException e) {
                Log.w(TAG, "Failed to attach edge indicator overlay", e);
            }
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mWindowManager != null && mIndicatorView != null && mIndicatorAdded) {
            try {
                mWindowManager.removeView(mIndicatorView);
            } catch (RuntimeException e) {
                Log.w(TAG, "Failed to detach edge indicator overlay", e);
            }
            mIndicatorAdded = false;
        }
    }

    private static int areaToIndex(String area) {
        for (int i = 0; i < AREA_VALUES.length; i++) {
            if (AREA_VALUES[i].equals(area)) {
                return i;
            }
        }
        return 1;
    }

    private static int clampIndex(int idx) {
        if (idx < 0) return 0;
        if (idx >= AREA_VALUES.length) return AREA_VALUES.length - 1;
        return idx;
    }
}
