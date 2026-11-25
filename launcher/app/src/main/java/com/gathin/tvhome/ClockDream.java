package com.gathin.tvhome;

import android.os.Handler;
import android.os.Looper;
import android.service.dreams.DreamService;
import android.view.View;
import android.widget.TextView;

/**
 * Screensaver: the launcher's thin clock and date on black, over a slow ambient glow (ClockScene), and the current
 * and next prayer under them when dream_prayer is on. No network, no images: cheap enough for a 1 GB TV.
 */
public class ClockDream extends DreamService {
    private static final long MINUTE_MS = 60_000L;

    private ClockScene scene;
    private final Handler handler = new Handler(Looper.getMainLooper());
    /** Prayer settings and the line under the date; null when dream_prayer is off. */
    private Config prayerConfig;
    private TextView prayerLine;
    private final Runnable prayerTick = new Runnable() {
        @Override
        public void run() {
            updatePrayerLine();
            handler.postDelayed(this, MINUTE_MS);
        }
    };

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(LauncherLocale.wrap(base));   // the theme's locale, as ClockActivity
    }

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);   // any key wakes the TV back to where it was
        setFullscreen(true);
        setScreenBright(false);
        setContentView(R.layout.dream_clock);
        Config cfg = Config.load(this);
        ClockFormat.apply(getWindow().getDecorView(), cfg.clockFormat);
        if (cfg.dreamPrayer) {
            prayerConfig = cfg;
            prayerLine = findViewById(R.id.dreamPrayer);
            prayerLine.setVisibility(View.VISIBLE);
            updatePrayerLine();
        }
        scene = new ClockScene(getWindow().getDecorView());
        scene.useHomeWallpaper(this);
    }

    @Override
    public void onDreamingStarted() {
        super.onDreamingStarted();
        scene.start();
        if (prayerLine != null) handler.postDelayed(prayerTick, MINUTE_MS);
    }

    @Override
    public void onDreamingStopped() {
        handler.removeCallbacks(prayerTick);
        scene.stop();
        super.onDreamingStopped();
    }

    @Override
    public void onDetachedFromWindow() {
        handler.removeCallbacks(prayerTick);
        if (scene != null) scene.stop();
        super.onDetachedFromWindow();
    }

    private void updatePrayerLine() {
        PrayerUi.Day day = PrayerUi.today(prayerConfig);
        if (day != null) prayerLine.setText(PrayerUi.homeLine(this, day));
    }
}
