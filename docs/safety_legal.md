
Markdown

# Safety & Legal

- Authentication: Uses official Microsoft and Mojang endpoints. No bypass. Tokens are stored encrypted on disk and never shared.
- Offline/Local Mode: For single-player/testing only. You must not use offline accounts to join online servers.
- Cheating: Nebula does not include or enable cheats. Any features that could be considered PvP helpers are opt-in and are disabled by default. Respect server rules.
- Distribution: Do not redistribute third-party mod binaries without permission. Nebula’s curated catalog points to official sources (Modrinth/CurseForge). The launcher itself is MIT-licensed.
docs/images/mockups.svg (sample)

XML

<svg xmlns="http://www.w3.org/2000/svg" width="1600" height="900">
  <rect width="100%" height="100%" fill="#0d1117"/>
  <rect x="0" y="0" width="260" height="900" fill="#0b0f14"/>
  <text x="20" y="40" fill="#7ee7ff" font-size="18">Logged in as: {username}</text>
  <text x="20" y="90" fill="#7ee7ff" font-size="20">Play</text>
  <text x="20" y="130" fill="#7ee7ff" font-size="20">Wardrobe</text>
  <text x="20" y="170" fill="#7ee7ff" font-size="20">Mods</text>
  <text x="20" y="210" fill="#7ee7ff" font-size="20">Optimizer</text>
  <text x="20" y="250" fill="#7ee7ff" font-size="20">Cleaner</text>
  <text x="20" y="290" fill="#7ee7ff" font-size="20">Settings</text>
  <text x="20" y="330" fill="#7ee7ff" font-size="20">Join Discord</text>
  <rect x="280" y="20" width="1270" height="700" fill="#111826" stroke="#1f2937"/>
  <text x="300" y="50" fill="#7ee7ff" font-size="24">Changelog | Launcher Logs | Game Log</text>
  <rect x="280" y="740" width="1270" height="100" fill="#0b0f14"/>
  <text x="300" y="800" fill="#00ffc6" font-size="20">Instances | Version [All] | [Launch Game] [Exit]</text>
</svg>
NEBULA_DESCRIPTION.txt

text

Nebula Launcher is a modern, neon-dark Minecraft launcher and optional injected client for Windows, macOS, and Linux. It features secure Microsoft OAuth login, a complete version manager (Alpha → Latest), per-instance modsets and settings, curated mods, client-side cosmetics, and a lightweight overlay HUD. Nebula respects server rules: no cheats, no token bypass, and offline mode works only for single-player/testing. Built in JavaFX with Gradle, it packages into runnable JARs and native installers. CI scripts publish builds to GitHub Releases and host docs via GitHub Pages. Nebula makes Minecraft management simple for players and powerful for tinkerers.
NEBULA_QUICKSTART.txt

text

Nebula Launcher – 10 Fast Steps
1) Install Java 17 or later.
2) Download the latest Nebula release from GitHub Releases (or clone and build).
3) Windows: run NebulaLauncher.exe. macOS: open NebulaLauncher.app (or run the .dmg). Linux: run NebulaLauncher.AppImage or the portable JAR.
4) On first run, enter a master password (used to encrypt your auth token).
5) Click "Login Microsoft" and follow the on-screen device-code flow (enter your Azure Client ID when prompted).
6) Alternatively, click "Offline Mode" and enter a name (single-player/testing only).
7) Choose an Instance and Version from the bottom bar (you can manage instances at the top-right button).
8) Optionally open Mods to install the Nebula Overlay (Fabric) and toggle per instance.
9) In Optimizer, pick a preset (Low/Mid/High); in Cleaner, clear caches if needed.
10) Click "Launch Game" and play. Use "Join Discord" for help/community.
GitHub Actions
