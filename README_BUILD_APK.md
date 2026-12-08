# ViaInsta Browser — Native Android APK Build Guide

## Option 1: Android Studio (PC / Mac)
1. Extract `ViaInstaBrowser-Android.zip` to a folder on your computer.
2. Open **Android Studio** -> **File > Open** -> select the extracted folder.
3. Wait for Gradle Sync to finish (SDK 34 / Java 17).
4. Click **Build > Build Bundle(s) / APK(s) > Build APK(s)** to export `app-debug.apk`.

## Option 2: Build APK Without PC (GitHub Actions)
1. Extract `ViaInstaBrowser-Android.zip` and upload all files (including `.github/workflows/build-apk.yml`) to a new GitHub repository.
2. Open the **Actions** tab on GitHub and run **Build Android APK**.
3. Once finished (~2 minutes), download **ViaInstaBrowser-APK** (`app-debug.apk`) and install it on your phone.

## কি ভাবে APK তৈরি করবেন (বাংলা)
১. ওপরের **Download Android ZIP** বাটনে ক্লিক করে জিপ ফাইলটি ডাউনলোড করুন।
২. পিসিতে **Android Studio** দিয়ে খুললে **Build > Build APK(s)** থেকে সাথে সাথে `.apk` পাবেন।
৩. আর যদি পিসি না থাকে, তাহলে জিপের ফাইলগুলো (সাথে `.github/workflows/build-apk.yml`) GitHub-এ আপলোড করে **Actions** ট্যাব থেকে **Build Android APK** রান করলেই ২ মিনিটে ফোনে ডাউনলোডযোগ্য `app-debug.apk` তৈরি হয়ে যাবে।
