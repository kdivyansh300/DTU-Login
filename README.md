# DTU Login

An Android app that logs you into the Delhi Technological University (DTU) Wi-Fi network in a single tap—no need to repeatedly enter your username and password in the captive portal.

## How to Use

1. Clone this repository and open it in Android Studio.
2. Open [`app/src/main/java/com/example/DTU/login/MainActivity.kt`](app/src/main/java/com/example/DTU/login/MainActivity.kt) and add your credentials:
   ```kotlin
   private val username = "your_username"
   private val password = "your_password"
   ```
3. Build and install the APK onto your Android device (via Android Studio's **Run** / **Build APK** or `./gradlew assembleDebug`).
4. Whenever you are connected to the DTU Wi-Fi network, just tap the app icon to log in.

> **Note:** Don't commit your real username and password back to Git.

## How It Works

When launched, `MainActivity` checks that `username` and `password` are set. If either is empty, it shows a reminder toast and closes. Otherwise, it starts a background thread that sends an `application/x-www-form-urlencoded` `POST` request with the portal's form fields directly to the DTU captive portal (`https://10.50.0.100:6081/php/uid.php?vsys=1&rule=0`). Because the portal uses a self-signed certificate, the app trusts that certificate for the connection. Finally, it displays a toast indicating success or failure and closes itself automatically.
