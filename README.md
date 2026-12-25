# PassMask

PassMask hides password arguments in the standard Minecraft chat input as you type. It recognizes "/login", "/l", "/register" and "/reg", including the confirmation password. It leaves the command sent to the server unchanged.

## Mask styles

Masking starts enabled. Choose Mosaic, Soft blur or Solid black. All three replace the password glyphs with an opaque texture. Soft blur never uses the password as an image source.

On Fabric, open Mod Menu, select PassMask and click Configure. Mod Menu is optional and has its own dependencies. On Forge and NeoForge, use the mod configuration menu.

## Privacy

Mask width and cursor position can reveal approximate password length. PassMask does not control the clipboard, other mods, custom chat screens or server logs. It does not erase existing history. Test your modpack with a dummy password before streaming.

## Development

Use JDK 25 for the Fabric 26.x projects:

```powershell
.\gradlew.bat build --no-daemon --max-workers=1
```

For another modern Fabric target, run its wrapper from `versions/fabric-modern/`:

```powershell
.\gradlew.bat --project-prop 'target=1.21.1' build --no-daemon --max-workers=1
```

## Links

- 💻 Source: [GitHub](https://github.com/Hacer599/PassMask)
- 🐞 Bugs: [GitHub Issues](https://github.com/Hacer599/PassMask/issues)
- 🎥 Twitch: [faspadio_if_tve](https://www.twitch.tv/faspadio_if_tve)
- ▶️ YouTube: [@hoziain_murki](https://www.youtube.com/@hoziain_murki)

## License

Copyright (c) 2026 faspadio - hoziain_murki. All rights reserved. See [LICENSE](LICENSE).
