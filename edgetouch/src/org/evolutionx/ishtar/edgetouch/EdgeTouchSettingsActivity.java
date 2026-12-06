package org.evolutionx.ishtar.edgetouch;

import android.os.Bundle;

import com.android.settingslib.collapsingtoolbar.CollapsingToolbarBaseActivity;

public class EdgeTouchSettingsActivity extends CollapsingToolbarBaseActivity {
    private static final String TAG = "EdgeTouchSettings";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(com.android.settingslib.collapsingtoolbar.R.id.content_frame,
                            new EdgeTouchSettingsFragment(), TAG)
                    .commit();
        }
    }
}
