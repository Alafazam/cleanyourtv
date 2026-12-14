package com.gathin.tvhome;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

/**
 * Prayer Times, opened from its tile: today's six times for the configured place, the next one highlighted with
 * a countdown. Refreshes every minute; Back closes it.
 */
public class PrayerTimesActivity extends Activity {
    private static final String TAG = "TvHome.Prayer";
    private static final long MINUTE_MS = 60_000L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Config cfg;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            refresh();
            handler.postDelayed(this, MINUTE_MS);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        cfg = Config.load(this);
        if (cfg.prayerPlace == null) {
            Log.w(TAG, "prayer times are off or the place in config.xml is invalid");
            finish();
            return;
        }
        setContentView(R.layout.activity_prayer_times);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
        handler.postDelayed(tick, MINUTE_MS);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(tick);
        super.onPause();
    }

    private void refresh() {
        PrayerUi.Day day = PrayerUi.today(cfg);
        if (day != null) PrayerUi.bindPanel(findViewById(R.id.prayerPanel), day);
    }
}
