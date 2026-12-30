# J5 Launcher

Custom home screen for the Jaecoo 5 EV centre screen, running on a CarPlay AI box (Android).

## Build
Every push to `main` builds the APK on GitHub Actions. Open the **Actions** tab → latest run → download **J5Launcher-apk**.

## Install on the box
1. Copy the APK to the box (USB drive, or download it in the box's browser).
2. Open it and allow "install unknown apps" for the file manager or browser.
3. Open J5 Launcher, finish the 3 setup steps, then press Home and choose J5 Launcher → Always.

The signing key in `app/j5launcher.keystore` keeps every build installable as an update. Keep this repository private.
