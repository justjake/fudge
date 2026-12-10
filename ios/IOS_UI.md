# iOS look and feel

On iPhone, Fudge uses the real iOS controls through
[Calf](https://github.com/MohamedRejeb/Calf) 0.14.0 adaptive components. Android
keeps Material exactly as before: every change is an adaptive component whose
Material branch is today's code. Calf's sources for reference:
`~/src/fudge-tools/calf-src` (docs in `docs/ui/`).

## Frame (Widgets.kt `DynamicScaffold`)

`DynamicScaffold` is the one place that draws top bars and the tab bar.

- Top bar: `AdaptiveTopBar`. `iosTitle` is the screen title. A screen with
  `onBackPressed` gets a leading back item (SF Symbol `chevron.backward`).
  Trailing actions become `iosTrailingItems` with SF Symbols.
- Tab bar: `AdaptiveNavigationBar`. `DynamicScaffoldNavBarItem` gains an
  `iosSymbol: String` (SF Symbol name) and a `title: String`; iOS builds
  `UIKitUITabBarItem`s from them. iOS shows the tab bar in landscape too;
  the navigation rail stays Android-only.
- Screens that call `TopAppBar` directly move to `DynamicScaffold`'s `topBar`
  built with `AdaptiveTopBar`, or to `topTitle`/`onBackPressed`.

Tabs: Connect `antenna.radiowaves.left.and.right`, Downloads `photo.on.rectangle`,
Modules `shippingbox`. Settings `gearshape`, Bug report `exclamationmark.bubble`.

## Controls

| Material | Adaptive |
|---|---|
| `Switch` | `AdaptiveSwitch` |
| `AlertDialog` | `AdaptiveAlertDialog` |
| `CircularProgressIndicator` | `AdaptiveCircularProgressIndicator` |
| `Button`, `TextButton` | `AdaptiveButton` |
| `IconButton` outside top bars | `AdaptiveIconButton` |
| `Checkbox`, `RadioButton` | unchanged on Android; on iOS a row with a trailing checkmark |

`LinearProgressIndicator`, `TextField`, `Card` and `HorizontalDivider` stay
Compose; the iOS theme restyles them.

## iOS theme (Theme.ios.kt)

Light and dark color schemes from the iOS system colors: background
`systemGroupedBackground`, surfaces `secondarySystemGroupedBackground`, primary
`systemBlue`, text `label`/`secondaryLabel`, outline `separator`. No tonal
elevation tint. Cards are inset grouped sections: 10 dp corners, no shadow.
Typography uses the system font at iOS sizes (body 17, footnote 13, title 34
bold for large titles).

## Check

`./gradlew --no-daemon :app:compileKotlinIosSimulatorArm64` and
`:app:compileFujiappDebugKotlinAndroid` both pass; `~/src/fudge-tools/probe.sh NAME`
builds, launches and screenshots the iOS app to `/tmp/fudge-NAME.png`.

`~/src/fudge-tools/shot.sh NAME ROUTE` relaunches the installed debug app at a
navigation route (`settings`, `about`, `help`, `console`) and screenshots it.
