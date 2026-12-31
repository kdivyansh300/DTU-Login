# DTU Login

An Android app that logs you into the Delhi Technological University (DTU) Wi-Fi network in a single tap—no need to repeatedly enter your username and password in the captive portal.

## Download

- [**Download Latest APK**](https://github.com/kdivyansh300/DTU-Login/releases/latest/download/DTU-Login.apk)
- [View Latest Release](https://github.com/kdivyansh300/DTU-Login/releases/latest)

## How to Use

1. Clone this repository and open it in Android Studio.
2. Build and install the APK onto your Android device (via Android Studio's **Run** / **Build APK** or `./gradlew assembleDebug`).
3. Open the app, enter your DTU Wi-Fi **Username** and **Password**, and tap **Save**.
4. Tap **Create one tap login shortcut** to add a shortcut icon to your home screen.
5. Whenever you are connected to the DTU Wi-Fi network, just tap the home screen shortcut to log in directly.

## How It Works

- **`MainActivity`** displays a Jetpack Compose settings screen where you can enter, view/hide, and save your credentials to private `SharedPreferences` (`dtu_login_prefs`).
- **`OneTapLoginActivity`** is a transparent, no-UI activity launched by the pinned home screen shortcut. It reads your saved credentials, triggers the login request, displays a toast with the result, and closes immediately.
- **`LoginHelper`** handles storing/loading credentials and sending an `application/x-www-form-urlencoded` `POST` request with the portal's form fields directly to the DTU captive portal (`https://10.50.0.100:6081/php/uid.php?vsys=1&rule=0`). Because the portal uses a self-signed certificate, the connection is configured to trust it.
