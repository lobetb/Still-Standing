# Still Standing

Android HP tracker for any game: set your base HP, then add or remove 1, 5 or 10 with one tap.

- The game is saved, so closing the app doesn't lose it. Undo steps back through changes.
- Up to 4 players on one screen, each with their own HP and undo. Panels can be turned
  to face each player around the table.
- At 0 HP a skull fades in, and stays in the background if HP goes negative. The skull and its
  animation can each be turned off in the settings.
- A light bulb button keeps the screen on while the app is open.
- Dice: d4 to d100, or any number of sides from 2 to 9999, up to 20 at once.
- Skins: normal (follows the system light/dark theme), sci-fi, steampunk, futuristic, medieval fantasy.
- English and French.

## Build

Needs JDK 17 and the Android SDK (path in `local.properties`).

```bash
./gradlew testDebugUnitTest assembleRelease
```

The APK lands in `app/build/outputs/apk/release/`. Without the release key it is unsigned and
can't be installed: use `./gradlew installDebug` to try the app on a device.

### Release signing

Create `key.properties` in the project root (git ignores it):

```properties
storeFile=/path/to/key.jks
storePassword=...
keyAlias=stillstanding
```

Keep the key and its password backed up. Android only accepts updates signed with the same key.

## Adding a skin

Add an entry to `SkinId` and its colours in `Skins.kt`, then its background and buttons in
`SkinDrawing.kt` and its HP display in `HpDisplay.kt`.
