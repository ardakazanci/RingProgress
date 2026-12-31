# Ring Progress for Jetpack Compose

<p>
  <a href="https://kotlinlang.org"><img src="https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&amp;logoColor=white" alt="Kotlin"></a>
  <a href="https://developer.android.com/compose"><img src="https://img.shields.io/badge/Jetpack_Compose-4285F4?logo=jetpackcompose&amp;logoColor=white" alt="Jetpack Compose"></a>
  <img src="https://img.shields.io/badge/min_SDK-24-3DDC84?logo=android&amp;logoColor=white" alt="Minimum SDK 24">
  <a href="LICENSE"><img src="https://img.shields.io/github/license/ardakazanci/RingProgress?color=blue" alt="License"></a>
  <a href="https://github.com/sponsors/ardakazanci"><img src="https://img.shields.io/badge/Sponsor-EA4AAA?logo=githubsponsors&amp;logoColor=white" alt="Sponsor on GitHub"></a>
  <a href="https://buymeacoffee.com/ardakazanci"><img src="https://img.shields.io/badge/Buy_Me_a_Coffee-Support-FFDD00?logo=buymeacoffee&amp;logoColor=000000" alt="Support on Buy Me a Coffee"></a>
</p>

A step-counter ring with inner shadows and a knob you can drag. A joystick below it changes the thickness of the ring and the depth of its shadow.

<img src="docs/preview.webp" width="280" alt="Progress ring with a draggable knob, and a joystick below it">

## How it works

- Two `innerShadow` modifiers with a custom ring `Shape` make the track look carved in.
- `drawArc` with `Brush.sweepGradient` draws the progress.
- `detectDragGestures` moves the knob only when the drag starts on it.

## Usage

```kotlin
RingProgressComponent(
    steps = 3_900,
    goal = 10_000,
    ringThickness = 28.dp,
    onFractionChange = { fraction -> /* 0f..1f */ },
)
```

Set `interactive = false` to turn off dragging. `innerShadow` needs Compose UI 1.9 or later.

## Run it

Clone the repository, open it in Android Studio and run the `app` configuration on a device or emulator with Android 7.0 (API 24) or later.

To use the code in your own project, start from [`MainActivity.kt`](app/src/main/java/com/ardakazanci/hearthprogress/MainActivity.kt).

## License

[MIT](LICENSE)
