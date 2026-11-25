package com.gathin.tvhome;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.widget.ImageView;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Prayer Times, opened from its tile: today's six times for the configured place, the next one highlighted with
 * a countdown, over the current wallpaper. Refreshes every minute; Back closes it.
 */
public class PrayerTimesActivity extends Activity {
    private static final String TAG = "TvHome.Prayer";
    private static final long MINUTE_MS = 60_000L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService decoder = Executors.newSingleThreadExecutor();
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
        loadBackdrop();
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

    @Override
    protected void onDestroy() {
        decoder.shutdownNow();
        super.onDestroy();
    }

    private void refresh() {
        PrayerUi.Day day = PrayerUi.today(cfg);
        if (day != null) PrayerUi.bindPanel(findViewById(R.id.prayerPanel), day);
    }

    /** The picture Home shows now (WallpaperPlayer's "image"), else the theme's wallpaper.jpg, else plain black. */
    private void loadBackdrop() {
        if (!cfg.wallpaperEnabled) return;
        String current = getSharedPreferences(WallpaperPlayer.PREFERENCES, MODE_PRIVATE).getString("image", "");
        File file = WallpaperRotation.find(cfg.wallpapers, current);
        if (file == null) file = cfg.wallpaper;
        if (file == null || !file.isFile()) return;
        File picture = file;
        DisplayMetrics dm = getResources().getDisplayMetrics();
        ImageView backdrop = findViewById(R.id.prayerBackdrop);
        decoder.execute(() -> {
            Bitmap bmp = decode(picture, dm.widthPixels, dm.heightPixels);
            if (bmp != null) handler.post(() -> {
                if (isDestroyed()) bmp.recycle();
                else backdrop.setImageBitmap(bmp);
            });
        });
    }

    /** RGB_565, sampled down to cover the screen; null for a picture that is unreadable, too big or out of memory. */
    private static Bitmap decode(File file, int screenW, int screenH) {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getPath(), opts);
        if (!WallpaperSize.accepted(opts.outWidth, opts.outHeight)) {
            Log.w(TAG, "backdrop not shown, unreadable or too big: " + file.getName());
            return null;
        }
        opts.inJustDecodeBounds = false;
        opts.inSampleSize = WallpaperSize.sampleSize(opts.outWidth, opts.outHeight, screenW, screenH);
        opts.inPreferredConfig = Bitmap.Config.RGB_565;
        try {
            return BitmapFactory.decodeFile(file.getPath(), opts);
        } catch (OutOfMemoryError e) {
            Log.w(TAG, "no memory for the backdrop " + file.getName(), e);
            return null;
        }
    }
}
