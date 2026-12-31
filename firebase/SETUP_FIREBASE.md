# Enabling Firebase for Fixora

By default, **Fixora** runs automatically in **SQLite Demo Mode** whenever Firebase configuration (`app/google-services.json`) or Firebase SDK dependencies are missing.

## Steps to Switch to Live Firebase

1. Create a Firebase project at https://console.firebase.google.com/ and register an Android app with package name **`com.fixora.app`**.
2. Download **`google-services.json`** and place it at `app/google-services.json` *(git-ignored; never commit real keys)*. Use `app/google-services.json.template` for reference.
3. In Firebase Console, enable:
   - **Authentication** → Email/Password
   - **Cloud Firestore** → deploy `firebase/firestore.rules`
   - **Firebase Storage** → deploy `firebase/storage.rules`
4. Add the Google Services plugin and Firebase BoM dependencies (`firebase-auth`, `firebase-firestore`, `firebase-storage`) to `gradle/libs.versions.toml`, `build.gradle`, and `app/build.gradle`.
5. Implement the SDK calls inside:
   - `com.fixora.app.data.firebase.FirebaseAuthService`
   - `com.fixora.app.data.firebase.FirebaseComplaintDataService`
   - `com.fixora.app.data.firebase.FirebaseMaterialDataService`
   - `com.fixora.app.data.firebase.FirebaseStorageService`
6. Rebuild in Android Studio. `FirebaseConfigHelper.isFirebaseConfigured(context)` will automatically detect the real `google_app_id` and SDK classes and switch from **SQLite Demo Mode** to **Firebase Cloud**.
