# Gitz Display Calibrator

Prototype Android app for Android 8.1+ (API 27). It applies a translucent, touch-through color tint overlay to help reduce a blue-looking screen.

## Build APK
1. Open the repository's **Actions** tab.
2. Select **Build Android APK**.
3. Press **Run workflow** (or wait for the push-triggered build).
4. Open the completed run and download the **Gitz-Display-Calibrator-debug** artifact.

## Use
1. Install the debug APK.
2. Open the app and grant **Display over other apps** permission when prompted.
3. Choose a preset or adjust warmth and filter strength.
4. Tap **Aktifkan filter layar**.
5. Return to the app and tap **Matikan filter** to remove it.

## Limitations
This is a software tint overlay, not true panel calibration. Android apps without root cannot directly adjust the Vivo LCD's hardware RGB gains. A translucent overlay can warm the overall image but also changes other colors and may be blocked by some protected screens. It cannot guarantee an exact iPhone white point.
