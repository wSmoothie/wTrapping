# wTrapping

![wTrapping logo](src/main/resources/assets/wtrapping/icon.png)

wTrapping adds sneak, sign, name and HUD extras to Minecraft. These features used to be the **Extras** page in wWaypoints. It's client-side and requires [wWaypoints](https://modrinth.com/mod/wwaypoints).

wWaypoints decides which wTrapping versions it works with. On a version that still has the Extras page, wTrapping stays off and Extras keep working there.

> Some servers may ban you for using these features.

## Features

Every feature is off until you turn it on or bind its key.

- **Toggle Sneak:** press a key to stay sneaking. It can stay on in containers, let you use containers and doors with items in hand, and show an indicator above the hotbar.
- **Disable Sign GUI popup:** place signs without opening the editor.
- **Nick Hider:** see your own account name, skin and cape instead of a server nick. Other players still see the nick.
- **Hidden potion effects:** show effects on the HUD even when a server hides their particles.

Minecraft's own sneak option stays as it is until you bind a Toggle Sneak key. After that, the normal sneak key works as hold.

Open **wTrapping** in the wWaypoints settings, or use Mod Menu. If you used Extras in wWaypoints, your settings and keys move over the first time you start the game with both mods.

## Server owners

[wUtilities](https://github.com/wSmoothie/wUtilities) can disable all of wTrapping, or only its sneak or sign features. Existing wWaypoints restrictions also apply to wTrapping.

## Build

wTrapping compiles against a wWaypoints version without the Extras page. Download the [wWaypoints jar](https://modrinth.com/mod/wwaypoints/versions) for the same loader and Minecraft version, then run:

```sh
./gradlew -Pwtrapping.targets=1.21.11-fabric -Pwtrapping.waypointsJar=<path to the jar> :1.21.11-fabric:build
```

If you have the wWaypoints source, build the same target there and use `-Pwtrapping.waypointsRoot=<path>` instead. The default is `../wWaypoints`. See [settings.gradle.kts](settings.gradle.kts) for the supported versions and loaders. Unit tests run on every target.

## License

Copyright (C) 2026 wSmoothie. wTrapping is free software under the [GNU Affero General Public License, version 3](LICENSE).

wWaypoints is a separate mod with its own license.
