<div align="center">

<img width="100%" src="https://capsule-render.vercel.app/api?type=rect&color=0:18181b,100:27272a&height=140&section=header&text=Aerial&fontSize=48&fontColor=ffffff&fontAlignY=42&desc=Live%203D%20world%20loading%20for%20Minecraft&descAlignY=68&descSize=16" alt="Aerial" />

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-2e7d32?style=flat-square&logo=minecraft&logoColor=white)](https://modrinth.com)
[![NeoForge](https://img.shields.io/badge/Loader-NeoForge-c62828?style=flat-square)](https://neoforged.net)
[![Environment](https://img.shields.io/badge/Side-Client--Only-1565c0?style=flat-square)](#)

</div>

---

Aerial replaces Minecraft's static world loading and terrain receiving screens with a live 3D top-down view of chunks generating and meshing around your position. Once loading completes, the camera dives smoothly into first-person view.

It runs strictly on the client. No server-side installation is required, and it works on vanilla and modded multiplayer servers alike.

<div align="center">
  <img src="docs/images/showcase.gif" alt="Aerial 3D World Loading" width="85%" />
</div>

## Overview

- **Live 3D Chunk Rendering:** Builds and renders actual terrain, water, vegetation, and cave geometry around your spawn or last saved coordinates during world generation and server login.
- **First-Person Dive Transition:** Smoothly interpolates the camera from orbit down into your player's eye position with a configurable crossfade. Can be disabled for an instant cut.
- **Nether Ceiling Cutaway:** Automatically slices away the upper bedrock layer and netherrack ceiling in roofed dimensions so you can see the interior terrain instead of a flat ceiling.
- **Multiplayer Thresholds:** Supports server logins and dimension transfers with configurable delay thresholds so fast transitions do not trigger unnecessary animations.
- **Live Config Sandbox:** The in-game configuration screen renders a flat 3D preview world behind the UI, allowing you to adjust camera orbit, fog, and HUD placement without loading a save. Includes a built-in tips editor with `.txt` import/export.

## Screenshots

| Overworld Generation | Nether Ceiling Cutaway |
| :---: | :---: |
| ![Overworld Loading](docs/images/overworld.png) | ![Nether Cutaway](docs/images/nether.png) |

| In-Game Config | Live Camera & HUD Preview |
| :---: | :---: |
| ![Config Screen](docs/images/config.png) | ![Config Preview](docs/images/config_preview.png) |

## Configuration

Settings can be changed in-game under **Mods > Aerial > Config** or by editing `config/aerial-client.toml`.

<details>
<summary>Configuration Categories</summary>
<br>

- **General:** Singleplayer/multiplayer toggles, dive animation toggle, chunk capture radius, Nether ceiling cutaway height offset, and multiplayer activation thresholds.
- **Camera:** Orbit speed (`0` for static), open and cutaway orbit radii, minimum altitude, player clearance, orbit FOV, dive duration, and crossfade timing.
- **Render:** Background mesh jobs per frame, GPU uploads per frame, cave depth margin, max view distance, fog start/end distances, and custom sky hex color.
- **HUD:** Overlay toggle, hide-during-dive toggle, 9 screen anchors, X/Y pixel offsets, panel width, scale, background/border toggles, and ARGB hex colors.
- **Infos:** Custom header, phase label, progress bar, percentage, compact stage summary, loaded 3D mesh count, chunk rate (`ch/s`), elapsed time, ETA, dimension, coordinates, RAM usage, FPS, and rotating tips.

</details>