<p align="center">
  <img src="symbols/appicon2.png" alt="Hack Timer Overlay for Ingress icon" width="160">
</p>

<h1 align="center">Hack Timer Overlay for Ingress</h1>

<p align="center">
  Floating timer and counter buttons that sit on top of Ingress Prime while you play.<br>
  by GoofyGecko, Enlightened Germany
</p>

---

Hack Timer Overlay for Ingress is a small Android app that draws hexagonal buttons over the game. Each button tracks one of the waits an agent has to keep in mind while farming: portal burnout, hacking speed, how many hacks a portal has left, and the drone cooldown. The buttons only show while Ingress is on screen. When a timer runs out, the phone vibrates and shows a notification.

## Contents

- [Features](#features)
- [The buttons](#the-buttons)
- [Button states and gestures](#button-states-and-gestures)
- [Burnout time](#burnout-time)
- [Portal mod calculations](#portal-mod-calculations)
- [Settings](#settings)
- [Permissions](#permissions)
- [Installing](#installing)
- [Building from source](#building-from-source)
- [Project layout](#project-layout)
- [Legal](#legal)

## Features

- **Four kinds of timer and counter**, which you can add several times. Only the drone timer is limited to one.
- **Portal mod setup:** pick the multi-hacks or heat sinks on a portal and the app works out the number of hacks or the cooldown for you.
- **Overlay only while you play:** the buttons appear when Ingress is in front and hide everywhere else.
- **Alerts when a timer ends:** vibration and a notification, even if the phone is asleep (uses exact alarms).
- **Notifications that count down:** a running timer shows a live countdown in the notification shade. Tapping it opens Ingress.
- **Overlay notification:** while the overlay runs, a permanent notification has **Hide buttons / Show buttons** and **Stop**. If you swipe it away (possible since Android 14), it comes right back.
- **Quick Settings tile:** "Hack buttons" hides or shows the overlay without opening the app.
- **Faction:** pick Enlightened or Resistance. The faction logo shows on the settings page, and the button symbols turn green or blue to match.
- **Customizable look:** button size, horizontal or vertical row, and button color (Black, Green, Red, Blue).
- **Drag to move:** all buttons sit in one row that you can drag anywhere on the screen.

## The buttons

| | Timer / counter | What it tracks | Default |
|---|---|---|---|
| <img src="symbols/fire_green2.png" width="40"> | **Portal Burnout Refresh** | A portal burns out after too many hacks and has to rest, usually for 4 hours. | 4:00 h |
| <img src="symbols/shiny_hs_green.png" width="40"> | **Hacking Speed Timer** | The wait before you can hack the same portal again. Heat sinks make it shorter. | 5:00 min |
| <img src="symbols/simple_mh_green.png" width="40"> | **Remaining Hacks Countdown** | How many hacks a portal has left before it burns out. Multi-hacks raise the number. | 4 hacks |
| <img src="symbols/drone_green_final2.png" width="40"> | **Drone Timer Cooldown** | The wait before your drone can make a long jump again. | 60 min |

A new installation starts with one of each. Add or remove timers in the timer list on the settings page. Timers are numbered from 1, and when you have more than one of the same kind, the button label includes its number.

## Button states and gestures

| Look | Meaning |
|---|---|
| Yellow text, yellow border | Ready. The button shows the full time or count and has not started yet. |
| White text, white border | Running. A timer is counting down, or the hack counter is below its starting number. |
| Yellow **READY** | The timer has run out. |

**Timers** (Portal Burnout Refresh, Hacking Speed Timer, Drone Timer Cooldown):
- **Tap** starts the timer.
- **Long-press** resets it to the full time without starting it. Tap again to start.

**Remaining Hacks Countdown:**
- **Tap** counts one hack down.
- **Long-press** resets it to the full number of hacks.

### Linking a timer and a counter

Usually a Hacking Speed Timer and a Remaining Hacks Countdown are about the same portal: every hack starts the cooldown and uses up one of the portal's hacks. You can link the two under **Linked with** on the setup page of either one.

- **One tap = one hack:** tapping either linked button starts the timer and counts one hack down.
- **No double counting:** while the timer is still running, the portal can't be hacked yet, so another tap does nothing.
- **Long-press** still resets only the button you press.
- In the overlay, linked buttons sit next to each other and show the same small pair number (1, 2, …) at the bottom.
- Each timer and counter belongs to at most one pair. Unlinked ones work on their own as before.

## Burnout time

A burned-out portal usually rests for **4 hours**, and that is the default. Ingress sometimes changes this, so you can set another time: tap **Setup** next to a Portal Burnout Refresh and type hours and minutes (`4:30`) or only hours (`4`), up to 24:00. The time applies to all Portal Burnout Refresh buttons, and a button puts it back to 4:00. A timer that is already running keeps its old time.

## Portal mod calculations

Tap **Setup** next to a Hacking Speed Timer or Remaining Hacks Countdown to open the mod page. It shows the portal's four mod slots in a 2×2 grid. Tap a slot to pick a mod, and the result updates as you go. You can also type a value by hand.

### Remaining Hacks Countdown (multi-hacks)

| Mod | Bonus hacks |
|---|---|
| Common multi-hack (CMH) | +4 |
| Rare multi-hack (RMH) | +8 |
| Very rare multi-hack (VRMH) | +12 |

A portal starts with **4 hacks**. The rarest multi-hack adds its full bonus, and every other multi-hack adds **half** its bonus.

> Example: VRMH + RMH + CMH = 4 + 12 + 8/2 + 4/2 = **22 hacks**

### Hacking Speed Timer (heat sinks)

First choose the portal type. These are the usual cooldowns without heat sinks:

- **Portal of your own faction:** 3:00 (180 seconds)
- **Neutral or enemy portal:** 5:00 (300 seconds)

Ingress sometimes changes these times for a while. You can set each one under **Hacking cooldown without heat sinks**, in one of two ways:

- **Time:** minutes and seconds (`5:00`) or only seconds (`300`), up to 60:00.
- **Reduction in %:** how much shorter the usual time is, from 0 to 99. For example, 50 % turns 5:00 into 2:30.

Each kind of portal uses either a time or a reduction, never both, and the two can differ. Heat sinks shorten the resulting time further. The settings apply to all Hacking Speed Timers, except those with a cooldown typed in by hand. A button puts the usual times back.

| Mod | Cooldown decrease |
|---|---|
| Common heat sink (CHS) | 20 % |
| Rare heat sink (RHS) | 50 % |
| Very rare heat sink (VRHS) | 70 % |

The strongest heat sink counts in full and every other one counts half:

```
cooldown = base × (1 − h) × (1 − a/2) × (1 − b/2) × (1 − c/2)
```

`h` is the strongest heat sink and `a`, `b`, `c` are the others. The result is rounded to the nearest whole second, so .5 and above rounds up.

> Example: enemy portal with VRHS + RHS = 300 × 0.30 × 0.75 = **67.5 → 68 seconds**

## Settings

The settings page is the app's main screen. From top to bottom:

1. **Start overlay / Stop overlay**, side by side below the faction logo and app name.
2. **Faction:** Enlightened (green) or Resistance (blue); the chosen faction's logo shows at the top.
3. **Help text:** what each button does and what the colors mean.
4. **Timer list:** numbered timers with their icons, a **Setup** button for each, ✕ to remove one, and **+ Add timer**. A newly added timer opens its setup straight away, and linked pairs show "Linked with" and the other one's number.
5. **Look:** button size, horizontal or vertical arrangement, and button color (black by default).
6. **Permission status:** which permissions are allowed, with shortcuts for notifications and on-time alerts when they are missing.
7. **About the app · Impressum:** version, author, legal notice (Impressum) and copyright notice.

## Permissions

| Permission | Why it's needed |
|---|---|
| Display over other apps (`SYSTEM_ALERT_WINDOW`) | Draws the buttons on top of Ingress. |
| Usage access (`PACKAGE_USAGE_STATS`) | Detects whether Ingress is in front, so the buttons only show while you play. |
| Notifications (`POST_NOTIFICATIONS`) | Countdown and "timer ended" notifications. |
| Alarms & reminders (`SCHEDULE_EXACT_ALARM`) | Alerts on time while the phone sleeps. You grant this yourself in settings. |
| Foreground service (`FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`) | Keeps the overlay running. |
| Vibration (`VIBRATE`) | Vibrates when a timer ends. |
| Run at startup (`RECEIVE_BOOT_COMPLETED`) | Sets the alarms again after a restart. |

The app has no internet permission. All data stays on the phone.

### "Restricted setting" on Android 13 and newer

If you install the APK file directly (from a browser, messenger or file manager), Android blocks **Display over other apps** and **Usage access** at first. The app explains the steps when you tap **Start overlay**. In short:

1. Open **App info** for Hack Timer Overlay for Ingress.
2. Tap the **⋮** menu at the top right and choose **Allow restricted settings**, then confirm with your PIN or fingerprint.
3. Go back and tap **Start overlay** again.

On some phones, the ⋮ option only shows up after you have tried to turn on the setting once. Apps installed from an app store or with `adb install` don't hit this block at all.

## Installing

Requires **Android 8.0 (API 26)** or newer.

1. Build the APK yourself (see below), or get a signed APK from the [Releases](../../releases) page once one is published there.
2. Open it on your phone and allow installing from that source.
3. Open the app, pick your faction, set up your timers and tap **Start overlay**.
4. Grant the permissions it asks for (see [Permissions](#permissions)).

Install from a computer instead, which also avoids the restricted-setting block:

```bash
adb install HackOverlay-release.apk
```

## Building from source

The app is written in plain Java with no AndroidX or other libraries.

| Tool | Version |
|---|---|
| JDK | 17 or newer |
| Android Gradle Plugin | 9.1.0 |
| Gradle (wrapper included) | 9.3.1 |
| compileSdk / targetSdk | 36 |
| minSdk | 26 |

1. Install the Android SDK and create `local.properties` that points to it:
   ```properties
   sdk.dir=/path/to/Android/Sdk
   ```
2. Build a debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
   The APK ends up in `app/build/outputs/apk/debug/`.

### Signed release build

Release signing reads from `keystore.properties` in the project root. This file and the keystore are **not** in the repository. To sign with your own key:

```bash
keytool -genkeypair -v -keystore keystore/release.jks -alias hackoverlay -keyalg RSA -keysize 4096 -validity 10000
```

Then create `keystore.properties`:

```properties
storeFile=keystore/release.jks
storePassword=your-store-password
keyAlias=hackoverlay
keyPassword=your-key-password
```

And build:

```bash
./gradlew assembleRelease
```

Without `keystore.properties` the release build has no signing key, so use the debug build instead. An APK signed with a different key can't be installed over the official one. Uninstall that first.

## Project layout

```
app/src/main/
├── AndroidManifest.xml
├── java/de/goofygecko/hackoverlay/
│   ├── MainActivity.java      Settings page: faction, help, timer list, look, start/stop
│   ├── ModsActivity.java      Portal mod page for multi-hacks and heat sinks
│   ├── BurnoutActivity.java   Burnout time page
│   ├── AboutActivity.java     About page
│   ├── OverlayService.java    Draws the buttons, runs timers, notifications, Ingress detection
│   ├── Timers.java            Timer list model: add, remove, names, icons, saved values
│   ├── Prefs.java             Settings, mod tables and the hack/cooldown formulas
│   ├── CooldownTime.java      Reads and writes times like 5:00, 300 or 4:30
│   ├── TimerReceiver.java     Exact alarms, startup and alarm-permission changes
│   ├── HideTileService.java   Quick Settings tile to hide/show the buttons
│   └── HexDrawable.java       Hexagon button background with border
└── res/                       Icons, mod pictures, faction logos, launcher icon
symbols/                       Source artwork (PNG and GIMP .xcf)
```

## Legal

Copyright Viktoria Schubert. All rights reserved. See also the [privacy policy](PRIVACY.md).

The app contains no third-party code or libraries, so there are no other licenses to name.

### Impressum (Legal notice)

Angaben gemäß § 5 DDG:

Viktoria Schubert\
Neue Schlossstrasse 1\
69117 Heidelberg\
Deutschland

E-Mail: goofygecko.dev@gmail.com\
Kontakt auch über [GitHub Issues](../../issues).

The same notice is on the app's About page and at https://viktoriaschubert42.github.io/ingress-hack-overlay/impressum.html.

"Ingress" and the Enlightened and the Resistance logos are the property of Google Inc. This application and GoofyGecko are NOT affiliated in any way with Google Inc, Niantic Labs or Ingress Project.
