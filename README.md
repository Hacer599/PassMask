# PassMask

PassMask hides password arguments in the standard Minecraft chat input as you type. It recognizes "/login", "/l", "/register" and "/reg", including the confirmation password. It leaves the command sent to the server unchanged.

## Setup

Install the PassMask 1.0 JAR for your loader and Minecraft version in the client's `mods` folder. Do not install the sources JAR.

Masking starts enabled. Choose Mosaic, Soft blur or Solid black. All three replace the password glyphs with an opaque texture. Soft blur never uses the password as an image source.

On Fabric, open Mod Menu, select PassMask and click Configure. Mod Menu is optional and has its own dependencies. On Forge and NeoForge, use the mod configuration menu.

## Privacy

Mask width and cursor position can reveal approximate password length. PassMask does not control the clipboard, other mods, custom chat screens or server logs. It does not erase existing history. Test your modpack with a dummy password before streaming.

## Build status

| Loader | Minecraft | Java for Minecraft | Build |
| --- | --- | --- | --- |
| Fabric | 26.2, 26.3, 26.4 | 25 | Passed |
| Fabric | 1.20.1, 1.20.4 | 17 | Passed |
| Fabric | 1.21.1, 1.21.4, 1.21.5, 1.21.8, 1.21.11 | 21 | Passed |
| Forge | 1.12.2, 1.16.5 | 8 | Passed |
| Forge | 1.20.1 | 17 | Passed |
| Forge | 26.4 | 25 | Incomplete |
| NeoForge | 1.21.1 | 21 | Passed |
| NeoForge | 26.3 | 25 | Passed |

The table tracks builds, not gameplay coverage. The Fabric 1.20.1 release JAR was tested in a local world with Mod Menu 7.2.2. The check covered opening settings and displaying all three masks.

## Development

Use JDK 25 for the Fabric 26.x projects:

```powershell
.\gradlew.bat build --no-daemon --max-workers=1
```

For another modern Fabric target, run its wrapper from `versions/fabric-modern/`:

```powershell
.\gradlew.bat --project-prop 'target=1.21.1' build --no-daemon --max-workers=1
```

The other supported values are `1.20.1`, `1.20.4`, `1.21.1`, `1.21.4`, `1.21.5`, `1.21.8` and `1.21.11`. Forge and NeoForge projects have separate wrappers under `versions/`. Forge 1.12.2 needs JDK 8 to run its wrapper; the newer Forge projects use Gradle Java toolchains for their compilation level. Build one target at a time.

## Links

- 💻 Source: [GitHub](https://github.com/Hacer599/PassMask)
- 🐞 Bugs: [GitHub Issues](https://github.com/Hacer599/PassMask/issues)
- 🎥 Twitch: [faspadio_if_tve](https://www.twitch.tv/faspadio_if_tve)
- ▶️ YouTube: [@hoziain_murki](https://www.youtube.com/@hoziain_murki)

## License

Copyright (c) 2026 faspadio - hoziain_murki. All rights reserved. See [LICENSE](LICENSE).
