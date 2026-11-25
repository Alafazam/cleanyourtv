# Checks

TV: TCL "Percee TV" (tcl_eu, mt5891), Android 8.0, firmware V8-T658T01-LF1V570. Mac build: JDK 17, SDK 34.

| Req | Check | Command | Result |
|---|---|---|---|
| R7 | Unit tests | `./gradlew --no-daemon testReleaseUnitTest lintRelease assembleRelease` | Pass: 46 suites, 343 tests, 0 failures; lint 0 errors; BUILD SUCCESSFUL. |
| R7 | Rotation tests | `testReleaseUnitTest --tests WallpaperRotationTest` | Pass: 11 tests (2 new: `newestAddedIsTheNewestPictureNotInThePreviousCollection`, `collectionKeyChangesWithNameOrSize`). |
| R3 | Delhi timetable | `PrayerTimesTest.matchesTheDelhiTimetable` against api.aladhan.com (lat 28.6139, lon 77.2090, method 1, school 1) for 2026-06-21 and 2026-11-25 | Pass: every time within 1 minute (spec allows 2). |
| R1 | Folder pictures on Home | 6 pictures pushed to `/sdcard/Wallpapers`, Home pressed | Pass: a folder picture shows; logcat `TvHome.Wallpaper: wallpaper collection changed, newest added: ...`. Screenshot not kept here (family photo). |
| R2 | New picture shows first | `adb push zz-test-dunes.jpg /sdcard/Wallpapers/`, Home | Pass: logcat `TvHome.Main: wallpaper folder changed, rebuilding Home` then `newest added: zz-test-dunes.jpg`; screenshot `home-new-picture.png`. Test picture removed afterwards. Phone app (Send Files to TV) not tested: skipped by the owner. |
| R3 | Home line | screenshot | Pass: "Now Isha 6:47 pm · Next Fajr 5:29 am, in 9 h 10 min" (`home-new-picture.png`). |
| R3 | Prayer Times tile | DPAD_DOWN, DPAD_CENTER | Pass: six cards, Fajr 5:29 am … Isha 6:47 pm, next highlighted, "15 Jumada al-Akhirah 1448 AH". Screenshot not kept (family photo behind). |
| R3 | Screensaver line | `am start -n com.android.systemui/.Somnambulator` | Not shown: the TV's screensaver is Google's Ambient mode (`com.google.android.backdrop/.Backdrop`), not the launcher's Clock. The owner can choose Clock in Settings; not verified on screen. |
| R4 | Smaller prayer text | layout diff | Pass: Home line 14sp (fork 16), panel 34/13/11sp (fork 40/15/13/12), cards 20/15/11sp (fork 24/18/13). |
| R5 | New banners | screenshot | Pass: indigo Live TV and teal Media tiles (`home-new-picture.png`). |
| R6 | Nothing else changed | screenshot, `settings get secure enabled_accessibility_services` | Pass: dock order and transparent dock unchanged, T-Channel hidden, Home button helper `com.gathin.tvhome/.HomeKeyService` enabled. Real-remote Home press and power-on Home not checked by the owner yet. |
| — | APK size | `stat -f %z app-release.apk` | 607,985 B, against 589,465 B before this change (+18.5 KB). Over upstream's 589,824 B PR gate: this branch is a personal build, not an upstream PR. |
