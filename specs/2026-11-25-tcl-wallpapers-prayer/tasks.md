# Tasks

In order: T1–T4 all touch the launcher module.

- [x] T1 `wallpaper_folder` in `config.xml` / `Config.java` (folder first, theme fallback); newest-new-picture start in `WallpaperPlayer`; Home rebuilds when the folder changes; `READ_EXTERNAL_STORAGE`. Check: build, unit test; R1, R2.
- [x] T2 Port prayer times (`PrayerTimes`, `PrayerUi`, `PrayerTimesActivity`, layouts, icons, keys, strings, Home line, screensaver line, `PRAYER` tile), text at about 85%. Check: `PrayerTimesTest` + Delhi reference days; R3, R4.
- [x] T3 Banners `banner_livetv_tcl.xml`, `banner_media.xml` (+ `ic_media_folder.xml`); theme `app_banners`. Check: build; R5.
- [x] T4 TCL settings (Delhi, folder); `tcl/build-and-install.sh` grants the permission. Check: `./gradlew testReleaseUnitTest lintRelease assembleRelease`; R7.
- [x] T5 Install on the TV, move the 6 pictures to `/sdcard/Wallpapers`, theme keeps the 3 scenes. Check: screenshots for R1–R6.
- [ ] T6 Install Send Files to TV; the family sends one picture. Skipped by the owner (2026-11-25).
- [x] T7 Update `tcl/README.md`, `checks.md`, `Status: done`, `spec.html`.
