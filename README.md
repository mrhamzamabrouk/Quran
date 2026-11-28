# Quran Reader

An offline Android Quran reader built with Kotlin, Jetpack Compose, and Material 3. Browse the full Arabic Quran, search for a surah by Arabic name, transliteration or number, and bookmark a verse to return to it later.

![Surah index and Al-Fatihah reading screen](docs/reader-preview.webp)

## Try it

1. Open the project in Android Studio with Android SDK 35 installed. Use JDK 17 or 21 for Gradle.
2. Run the app on an Android 7.0 (API 24) or newer device or emulator.
3. Search for `الفاتحة`, `al fatih`, or `١`. Open the surah, bookmark a verse, then return to the directory and tap **Resume**. The bookmark is stored on the device. Use **Text size** in any surah to choose your reading size.

## Implementation

The app loads a bundled JSON asset off the UI thread. Search normalizes the query and chapter names, leaving the displayed Quran text untouched. Compose lazy lists render chapters and verses as needed. The reader supports system dark mode and limits line width on tablets. A single bookmark is saved in SharedPreferences. The app requests no network permission.

## Checks

Run `python3 scripts/check_data.py` to check the edition checksum, chapter sequence, verse sequence and totals. Run `./gradlew testDebugUnitTest assembleDebug` to run the search and Android UI tests and build the debug APK. To verify the Quran text in the final installer, run `python3 scripts/check_data.py app/build/outputs/apk/debug/app-debug.apk`.

## Quran text and attribution

The unmodified Arabic dataset is from [quran-json 3.1.2](https://www.npmjs.com/package/quran-json/v/3.1.2) by Risan Bagja Pradana, distributed under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). The package credits [The Noble Qur’an Encyclopedia](https://quranenc.com/en/home) for its Uthmani text. The upstream license is included in DATA-LICENSE.txt.

The reading screens use Amiri Quran. Its SIL Open Font License is bundled in the app.
