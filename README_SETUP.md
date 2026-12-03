# FixFinder – Setup Guide (Batches 1–2: Foundation + Authentication)

## 1. Requirements
- Android Studio (Koala or newer), JDK 17 (bundled with Android Studio), Android SDK 34.
- A Google account for Firebase.

## 2. Create the Firebase project
1. https://console.firebase.google.com -> **Add project** -> name it `FixFinder`.
2. **Add app -> Android**. Package name must be exactly `com.fixfinder.app`.
3. Download `google-services.json` and place it at `app/google-services.json`
   (this file is git-ignored on purpose; do not publish it).
4. **Build -> Authentication -> Get started -> Sign-in method -> Email/Password -> Enable.**
5. **Build -> Firestore Database -> Create database** (choose production mode and the region closest to you).
6. Open the **Rules** tab, paste the contents of `firestore.rules`, click **Publish**.
7. (Later batches use images.) **Build -> Storage**, then paste `storage.rules` into its Rules tab.
   Note: Firebase may require the Blaze (pay-as-you-go) plan to create a Storage bucket on new projects.
   Check the console; the free usage tier normally covers a class project.

## 3. Open and run
1. Android Studio -> **Open** -> select the `FixFinder` folder. Let Gradle sync finish.
   (If Studio offers to upgrade the Android Gradle Plugin, you may accept.)
2. Optional, for maps in a later batch: create a Maps SDK for Android key in Google Cloud Console and add
   `MAPS_API_KEY=your_key` to `local.properties` (git-ignored). Nothing else needs the key yet.
3. Run on an emulator or a USB-connected phone.

## 4. Create the first administrator (never possible from inside the app)
1. In the app, register a normal **Customer** account with the email you want to use as admin.
2. Firebase console -> Firestore -> `users` -> open that user's document.
3. Edit the field `role` from `customer` to `admin`. Save.
4. Sign out and sign in again. You land on the Administrator Dashboard, and the 8 default service
   categories are created automatically the first time (only if the `categories` collection is empty).

## 5. Test checklist for this batch
| # | Test | Expected |
|---|------|----------|
| 1 | Launch app while signed out | Splash, then Login |
| 2 | Register customer with weak password (`abc`) | Field error, no account created |
| 3 | Register customer with valid data | Lands on Customer Dashboard; Auth user + `users/{uid}` exist in console |
| 4 | Register again with the same email | "An account with this email already exists." |
| 5 | Register as Service Provider | Confirmation dialog; `users/{uid}` AND `providers/{uid}` exist, `verified=false`, `verificationStatus=pending` |
| 6 | Close and reopen the app | Goes straight to the correct dashboard (persistent session) |
| 7 | Sign out | Back at Login; reopening the app stays at Login |
| 8 | Wrong password | "Invalid email or password." |
| 9 | Forgot password | Neutral success message; email arrives for a registered address |
| 10 | Promote an account to admin (section 4) and sign in | Administrator Dashboard + categories created |
| 11 | In console set a user's `active` to `false`, then open the app | Signed out with a "suspended" message |
| 12 | Airplane mode, tap Sign in | "No internet connection..." (no fake success) |
