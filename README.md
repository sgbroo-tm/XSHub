# PS5 Hub (Android starter project)

A standalone PS5-inspired app dashboard. It does **not** replace your Android home screen.
Open PS5 Hub, tap an app tile to launch that app; return to Android with Back/Recents as usual.

## Current features
- Dark navy / blue console-style dashboard
- Lists launchable apps on the phone
- Tap EDIT to hide apps or restore hidden apps
- Long-press a tile to give it a custom title
- Tapping a tile launches the real installed app

## Important limitations in this first build
- Uses each app's existing Android icon (custom cover-image picker and sound effects are not included yet).
- This is source code, not a prebuilt APK. Build it with Android Studio or the included GitHub Actions workflow.
- Google Play policy restricts broad app visibility; this project only queries apps with a launcher activity.

## Build an APK
1. Create a new GitHub repository and upload the contents of this folder.
2. GitHub Actions will build a debug APK when you push to `main` or `master`.
3. Download `PS5Hub-debug-apk` from the workflow run's Artifacts section.
4. Install the APK on your Android phone. You may need to allow installs from your browser/files app.

Or open this folder in Android Studio and choose **Build > Build APK(s)**.
