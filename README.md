# Missal Anywhere

Shows the Catholic Mass readings for any day within 30 days of today, automatically, as soon as
you open the app. No login, no account setup. Readings come from the [Evangelizo](https://dailygospel.org)
feed, available in 11 languages (plus a Brazilian-Portuguese interface variant), with an in-app
reading-text size control independent of your phone's own font size setting.

## Run it from Android Studio (no coding knowledge needed)

1. Open **Android Studio**.
2. Choose **Open** (or **File → Open**) and select this project's folder (`BibleAnywhere`).
3. Wait for the bottom status bar to finish "Gradle sync" (a progress bar with spinning icon). This
   can take a minute the first time.
4. At the top of the window there's a device dropdown (it may already say **Medium Phone**). If it's
   empty, click it and choose **Medium Phone** (or any emulator listed) — if none exists, click
   **Device Manager** in the right-hand sidebar, then **+ → Create Virtual Device**, pick a phone
   (e.g. Pixel) and finish the wizard with the default options.
5. Press the green **▶ Run** button near the top of the window (or the keyboard shortcut shown next
   to it).
6. Android Studio will start the emulator (a little phone window appears on screen) and then install
   and open the app automatically. The first launch takes a few extra seconds while it downloads
   today's readings.

You should see: today's date, the name of the day (e.g. a feast or season), then four rows (First
Reading, Psalm, Second Reading on days that have one, and Gospel) — tap a row to read its full
text. From the main screen you can also change the **Date** (any day within 30 days of today),
the **Language**, and the **Text size**, followed by a small credit line at the bottom.

## Install it on your own phone

**Option A — plug your phone into the computer (simplest):**

1. On your phone: open **Settings → About phone**, tap **Build number** 7 times to enable Developer
   options, then go to **Settings → Developer options** and turn on **USB debugging**.
2. Connect the phone to the computer with a USB cable. Accept the "Allow USB debugging?" prompt that
   appears on the phone.
3. In Android Studio, your phone should now appear in the same device dropdown mentioned above
   (instead of "Medium Phone"). Select it and press **▶ Run**. The app installs and opens on your
   phone directly.

**Option B — share the installer file (APK) instead:**

1. In Android Studio, go to **Build → Build App Bundle(s) / APK(s) → Build APK(s)** and wait for it
   to finish (a notification appears bottom-right with a **locate** link).
2. That gives you a file named `app-debug.apk`. Send it to your phone (email, cloud drive, USB
   cable, etc.) and open it on the phone.
3. Your phone will likely warn that it's blocking an "unknown app" install — open the warning, allow
   installs from that source just this once, then tap **Install**.

## What it needs

- An internet connection to load each day's readings. If it already loaded today once, it will show
  the saved copy even if you later go offline.
- No account, sign-in, or extra setup.

## Notes

- The app always uses your phone's own date and time zone, so "today" is always your local today.
- If loading fails and nothing has been saved for today yet, you'll see a short message and a
  **Try again** button.
- Changing **Language** switches both the Bible readings (Evangelizo's own official translation
  for that language) and the app's own menu text. The two Portuguese options show the same
  reading text (Evangelizo only has one Portuguese translation) but word the app's own interface
  for Brazil or Portugal respectively.
