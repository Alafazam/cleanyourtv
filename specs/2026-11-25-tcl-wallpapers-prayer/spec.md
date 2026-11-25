# TCL launcher: wallpaper folder, prayer times and two new banners

Status: done

## Why

On the TCL "Percee TV" (Delhi), the family wants to add wallpapers from a phone, see namaz times on Home, and
have cleaner tiles for Live TV and Media Center. The Mi TV fork has the wallpaper folder and the prayer times, but
it lacks the Home redirect that this TCL needs, so these parts move onto the upstream launcher that runs on the TCL.

## Requirements

- **R1 Wallpaper folder.** Home shows the pictures in `/sdcard/Wallpapers`, a new one every 3 minutes, in file-name
  order. When the folder is empty or cannot be read, Home shows the theme's pictures, as now.
- **R2 Add from a phone.** A picture that a phone app puts into `/sdcard/Wallpapers` joins the set with no computer
  and no rebuild. When a new picture is found, then the next Home start shows it first.
- **R3 Prayer times, Delhi.** Calculated on the TV, no internet: 28.6139 N, 77.2090 E, Asia/Kolkata, Karachi method
  (Fajr and Isha 18°), Hanafi Asr. Each time is within 2 minutes of a published Delhi timetable for the same method.
  - Home: a line under the clock with the current and next prayer and a countdown.
  - A "Prayer Times" tile at the end of the grid opens the full day (Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha), with
    the next prayer highlighted and the Hijri date.
  - The clock screensaver shows the same line under its clock.
- **R4 Smaller prayer text.** The prayer line and the prayer cards use about 85% of the Mi TV text size. The clock,
  greeting and date stay as now.
- **R5 New banners.** Live TV (`com.tcl.tv`) and Media Center (`com.tcl.ui_mediaCenter`) tiles show new, original
  banners in the launcher's style instead of TCL's red art. The other apps keep their own banners.
- **R6 Nothing else changes.** The 7-app dock, Home redirect, Home at power-on, Inputs, the hidden T-Channel tile and
  the transparent dock stay as they are.
- **R7 Tests.** `./gradlew testReleaseUnitTest` passes, with the ported prayer tests and a Delhi reference day.

## Design

The wallpaper folder and the prayer times are the Mi TV fork's code (`../cleanyourtv`, branch `axso2-launcher`),
moved onto upstream's launcher. Where upstream already has a part (rotation, captions, timer), the port reuses
upstream's part. The fork's Wallpaper tile and picker are not ported.

```mermaid
flowchart LR
  Phone["Phone app<br/>(Send Files to TV)"] -->|writes| Folder["/sdcard/Wallpapers"]
  Folder -->|pictures| Config["Config.wallpapers"]
  Theme["theme wallpapers/"] -->|fallback when folder is empty| Config
  Config --> Player["WallpaperPlayer<br/>(upstream rotation, 3 min)"]
  Prayer["PrayerTimes<br/>(pure maths, Delhi)"] --> Line["Home line"] & Panel["Prayer Times tile"] & Dream["Clock screensaver"]
```

**Wallpaper folder:**
- `config.xml`, `Config.java`: new `wallpaper_folder` (string, empty = off; theme key of the same name). When it is
  set and holds pictures, `Config.wallpapers` comes from it through upstream's `WallpaperRotation.images()` (already
  caps 100 pictures and 10 MB each). Otherwise it comes from the theme, as now. A `captions.txt` in the folder works
  as in the theme.
- `WallpaperPlayer.java`: when the collection changes, start from the newest picture by file time instead of the
  first one (R2).
- `AndroidManifest.xml`: `READ_EXTERNAL_STORAGE`, granted by `tcl/build-and-install.sh` with `pm grant`.

**Prayer times (ported, then resized):** `PrayerTimes.java` (pure, unit-tested), `PrayerUi.java`,
`PrayerTimesActivity.java`, `prayer_panel.xml`, `item_prayer_card.xml`, `activity_prayer_times.xml`, the icons and
backgrounds, the `prayer_*` config keys and strings, the Home line in `activity_main.xml` / `MainActivity.java`, the
line in the clock screensaver, and a `PRAYER` tile kind in `AppAdapter.java`. Text sizes in the new layouts go to
about 85% (R4).

**Banners:** two new vector drawables, `banner_livetv_tcl.xml` and `banner_media.xml`, 320x180 like `banner_tv`:
a dark gradient field with a white line glyph (a TV, and a USB stick with a play mark). The theme maps them with
`app_banners`. No Java change.

**TCL settings:** `config.xml` sets `wallpaper_folder=/sdcard/Wallpapers` and the Delhi `prayer_*` values. The 6
current pictures move into `/sdcard/Wallpapers`; the theme keeps the 3 scene pictures as the fallback.

## Verification

| Req | Check |
|---|---|
| R1 | Screenshot of Home with a folder picture; empty the folder → a theme picture shows. |
| R2 | `adb push` a new picture (stands in for the phone app), press Home → it shows first. Then the family sends one with Send Files to TV. |
| R3 | Unit test: Delhi on a fixed date against a published Karachi/Hanafi timetable, ±2 min. Screenshots of the Home line, the tile and the screensaver. |
| R4 | Layout values in the diff; screenshot. |
| R5 | Screenshot of the dock. |
| R6 | Screenshots of dock and Inputs; `dumpsys accessibility` lists HomeKeyService; reboot → Home. |
| R7 | `./gradlew testReleaseUnitTest` output in `checks.md`. |

Evidence screenshots use the scene pictures, not the family photos.

## Security review

The `spec-security-review` skill is not installed in this environment; this review was done by hand.

1. **Shared folder is writable by other apps.** Any app with storage access can put files in `/sdcard/Wallpapers`.
   The launcher only decodes them with Android's `BitmapFactory`, bounded to the screen size, with upstream's
   100-file and 10 MB limits. Accepted.
2. **New permission.** The launcher gets `READ_EXTERNAL_STORAGE` only (no write, no delete). This keeps the branch a
   personal fork: upstream does not take new launcher permissions.
3. **Send Files to TV** is a third-party Play Store app that receives files over the home Wi-Fi. Anyone on that
   Wi-Fi with the app could send a picture. Accepted by the owner for a home network; uninstall it to remove the
   path.
4. **No network use, no secrets.** Prayer times and the Hijri date are computed on the TV. The coordinates are
   city-level, not a home address.
5. **Family photos** stay out of git and out of the evidence folder (`tcl/theme/` is outside the repo).
6. **ADB** is open while this is built and tested; it is closed at the end (README steps, port 5555 checked closed).

Findings: 6, none open.

Assumptions: the Hijri date uses Android's Umm al-Qura calendar with offset 0 (`hijri_offset_days` fixes a one-day
difference). Send Files to TV can save into a chosen folder; if not, a file manager moves pictures to `Wallpapers`.
