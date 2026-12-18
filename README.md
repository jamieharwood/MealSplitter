# Meal Splitter

<img src="docs/original-icons.png" alt="The original Meal Splitter and Meal Splitter 2 icons on an iPod touch" width="240" align="right">

Split the restaurant bill fairly, so the people who didn't drink don't pay for the drinks.

Meal Splitter was released by iHarwood for iPhone and iPod touch in 2008, soon after the App Store opened. This is a remake for Android, written from scratch in Kotlin and Jetpack Compose. The original source code is lost, so the sums were rebuilt from the original screenshots, and the unit tests check that the new app gives the same answers.

## The original (2008)

Meal Splitter for iPhone and iPod touch. On the left, nothing entered yet. On the right, a bill for four people, three of whom were drinking, with a 15% tip:

![Meal Splitter v1 on an iPod touch, empty and filled in](docs/original-v1.png)

Meal Splitter v2 added a separate tax row. On the left, the same bill with a 12% tip. On the right, its About screen:

![Meal Splitter v2 with a 12% tip, and its About screen](docs/original-v2-about.png)

Macworld reviewed it at the time: [Meal Splitter 2 (Macworld)](https://www.macworld.com/article/191801/mealsplitter2.html).

## The Android version

The same bill from the 2008 screenshot, giving the same answers, and the About screen with the original icon:

<p>
  <img src="docs/android-first-run.png" alt="Meal Splitter for Android with the 2008 example bill" width="300">
  <img src="docs/android-about.png" alt="Meal Splitter for Android About screen" width="300">
</p>

It keeps the original's single screen and its own keypad (with **Prev** and **Next** to move between fields), so the phone's keyboard never hides the answers. Results update as you type. Buttons above the keypad set the tip to 10%, 12.5%, 15% or 20%, and the last tip % is remembered on the phone for next time. **Share** sends a short summary of who pays what to any app, such as Messages or WhatsApp. Tap **ⓘ** for the About screen.

## How the split works

- **Food** is shared between everyone eating.
- **Drinks** are shared only between the people drinking. Drinkers are counted among the people eating.
- **Tip** is a percentage of food and drink, shared equally by everyone eating. This is how the original worked: non-drinkers pay an equal share of the tip, including the tip on the drinks.
- **Tax**, if the bill shows it separately, is added to what each person had. The original screenshots only show tax at 0%, so this part is a new decision rather than a copy.

Amounts are worked out with `BigDecimal` and only rounded to pennies for display. When the rounded shares don't add up exactly to the bill (in the example, 3 × 54.11 + 45.77 = 208.10 against a bill of 208.09), the app says so under the table.

The app has no ads, no accounts and no tracking, and it doesn't ask for internet access.

## Building

You need JDK 17 or later and the Android SDK (compileSdk 35; the app runs on Android 8.0 and later, minSdk 26).

```bash
./gradlew assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # unit tests, including the 2008 screenshot values
./gradlew installDebug         # install on a connected device or emulator
```

## Project layout

| File | What it does |
|---|---|
| `app/src/main/java/com/iharwood/mealsplitter/SplitCalculator.kt` | The sums. Plain Kotlin with no Android code |
| `app/src/main/java/com/iharwood/mealsplitter/SplitterViewModel.kt` | What has been typed, which field is selected, and the keypad rules |
| `app/src/main/java/com/iharwood/mealsplitter/ui/SplitterScreen.kt` | The table and keypad |
| `app/src/main/java/com/iharwood/mealsplitter/ui/AboutScreen.kt` | The About screen |
| `app/src/main/res/drawable/ic_launcher_*.xml` | The icon, redrawn from the 2008 original as an adaptive vector icon |
| `app/src/test/java/com/iharwood/mealsplitter/` | Unit tests |

## Licence

[MIT](LICENSE) © 2026 Jamie Harwood. The original 2008 screenshots and icon are © 2008 iHarwood.
