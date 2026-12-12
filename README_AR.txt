# GAME BOOSTER X - Android source project

## What is implemented
- Native Android/Kotlin app shell.
- Lists launcher-visible installed apps and lets the user choose one.
- Requests Android's "Display over other apps" permission.
- Starts a foreground service with a persistent notification.
- Displays a draggable floating ⚡ bubble above other apps.
- Bubble opens a native overlay panel with saved presets and game-performance recommendations.
- Overlay can launch the selected app/game, hide the panel, or stop the service.
- Presets and selected app are saved in SharedPreferences.

## Important limitations
This app does NOT force FPS, change another game's render resolution/graphics settings, overclock CPU/GPU, or kill another app's process. Normal Android apps do not have those privileges. FPS/graphics values shown are recommendations for the game's own settings menu. Real device/game-specific performance control requires OEM/game support or privileged/root access and is not promised here.

## Build
Open this folder in Android Studio (or a compatible Android IDE), use JDK 17, Android Gradle Plugin 8.7.3, Kotlin 2.0.21, and install Android SDK Platform 35. Build > Build APK(s).
The resulting APK is not included because this environment did not compile or test the project on a physical Android device.

## First run
1. Install the APK.
2. Open GAME BOOSTER X.
3. Choose a game.
4. Tap "السماح بالظهور فوق التطبيقات" and enable the permission in Android settings.
5. Return and tap "تشغيل الأيقونة العائمة".
6. Launch the selected game. Tap the floating ⚡ button to open the panel.
7. Stop the service from the app or its persistent notification.

## Compatibility note
Android vendors may restrict background services or overlay windows. If the phone's battery manager stops the service, allow background activity for GAME BOOSTER X in system settings. Android 13+ may ask for notification permission.
