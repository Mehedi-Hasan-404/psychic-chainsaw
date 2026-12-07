# Liquid Glass Keyboard (Android)

A custom Android IME (keyboard) with:
- **Liquid Glass** theme — translucent, frosted-glass style keys with a specular top highlight
- **Typewriter** theme — round mechanical key caps with fanned-out "typebar" legs and a red backspace/accent key, like a vintage typewriter
- **Classic** theme — a plain flat fallback
- Light / Dark / **System** appearance mode for every theme
- Full QWERTY layout, shift/caps-lock, 123/symbols layout, backspace, space, enter, emoji key

This is a real Android Studio project (Gradle, Kotlin, no external paid services). It was **not** compiled into an APK in this chat — the sandbox has no network access or Android SDK, so no build tool can run here. The project builds on your machine in Android Studio, or automatically via the included GitHub Actions workflow.

## Get a debug APK with no local setup (GitHub Actions)

1. Push this whole folder to a new GitHub repo.
2. GitHub Actions will run automatically on every push to `main`/`master` (the workflow is at `.github/workflows/build-debug-apk.yml`). You can also trigger it manually from the **Actions** tab → **Build Debug APK** → **Run workflow**.
3. When the run finishes, open it and download the **liquid-glass-keyboard-debug** artifact — it contains `app-debug.apk`.
4. Install that APK on your phone (enable "install unknown apps" for your file manager/browser if asked).

## Build locally instead

Open the folder in Android Studio (it will regenerate the Gradle wrapper for you), or from a terminal with Gradle 8.9+ and the Android SDK installed:

```
gradle assembleDebug
```

The APK lands in `app/build/outputs/apk/debug/app-debug.apk`.

## Enabling the keyboard on a phone

1. Install the APK, open **Liquid Glass Keyboard**.
2. Tap **Enable keyboard in system settings**, turn it on.
3. Tap **Switch keyboard** (or use the system keyboard picker) and choose **Liquid Glass Keyboard**.
4. Pick a theme and light/dark/system mode from the app's main screen — it's read live by the keyboard.

## What's intentionally out of scope

This covers a full custom keyboard's visual layer and core typing features. It does **not** include autocorrect/dictionary suggestions, swipe-to-type, or multi-language layouts — those are substantial features on their own; happy to add any of them next if useful.
