# Lab Calc

Lab Calc is an Android app for routine chemistry calculations, built with Kotlin and Jetpack Compose.

## Why I built it

I developed Lab Calc for my personal use and focused on the chemicals I work with most. A regular calculator can do these calculations just fine. I built this app to make my lab work a little easier and save myself from reaching for the reagent bottle every time I need to check a molecular weight.

## Calculators

| Calculator | What it does |
| --- | --- |
| Stock Preparation | Calculates the amount of reagent needed for a stock solution. Choose a built-in reagent or enter the molar mass for a custom compound. |
| Dilution | Uses the stock concentration, target concentration, and final volume to calculate how much stock solution to use. |
| ZIF-8 Mix | Calculates stock volumes for a ZIF-8 mixture based on the final reaction volume and desired concentrations, with an optional payload. |

## Run locally

1. Clone the repository with `git clone https://github.com/nithishag20/LabCalc.git`.
2. Open the `LabCalc` folder in Android Studio and install Android SDK Platform 37 if prompted.
3. Sync the Gradle project, choose the `app` run configuration, and run it on an emulator or device with Android 7.0 (API 24) or later.

The Android app lives in [`app/`](app/), with calculator screens and logic under [`app/src/main/java/com/example/labcalc/`](app/src/main/java/com/example/labcalc/).
