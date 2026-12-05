**Aerial** is a client-side NeoForge mod for Minecraft 1.21.1 that replaces the default world loading and terrain receiving screens with a live 3D top-down view of your world as chunks generate and load.

![Main Showcase](docs/images/showcase.gif)

## Features

- **Real-Time 3D World Loading:** Watch actual 3D terrain, trees, water, and caves appear around your spawn point instead of the vanilla square progress grid.
- **Cinematic Dive Transition:** Replaces the "Loading terrain" screen with a smooth camera dive and crossfade directly into first-person view (can be disabled in config).
- **Singleplayer & Multiplayer:** Works in Singleplayer worlds and on any Multiplayer server (including vanilla) without requiring the mod on the server.
- **Multi-Dimension Support:** Anchors to your saved position across the Overworld, The End, and The Nether, with an automatic ceiling cutaway for dimensions with bedrock roofs.
- **Modpack-Ready HUD & Camera Preview:** Fully customizable overlay with screen anchors, pixel offsets, ARGB hex colors, and telemetry metrics. Preview the HUD and tune the orbit/cinematic camera over a synthetic 3D flat world without creating a world. Includes a built-in Tips Editor supporting `.txt` import and export.

## Screenshots

|          World Generation (Overworld)           |         Ceiling Cutaway (Nether)          |
|:-----------------------------------------------:|:-----------------------------------------:|
| ![Overworld Loading](docs/images/overworld.png) | ![Nether Cutaway](docs/images/nether.png) |

|          In-Game Configuration           |                 Tips Editor                 |
|:----------------------------------------:|:-------------------------------------------:|
| ![Config Screen](docs/images/config.png) | ![Tips Editor](docs/images/tips_editor.png) |

## Configuration

Access the configuration menu in-game via **Mods > Aerial > Config**, or edit `config/aerial-client.toml` directly.

| Tab | Options |
| :--- | :--- |
| **General** | Toggle Singleplayer/Multiplayer, toggle camera dive animation, chunk capture radius, Nether ceiling cutaway & height offset, and Multiplayer showcase thresholds. |
| **Camera** | Orbit speed (set to `0` for a static angle), open & cutaway orbit radius, minimum altitude, height clearance above player, orbit FOV, dive duration, and crossfade start point. |
| **Render** | Background mesh dispatch/frame, GPU uploads/frame, underground depth margin, max view distance, fog start/end distances, and custom sky color (Hex). |
| **HUD** | Toggle HUD, hide during dive, 9 screen anchors, X/Y pixel offsets, panel width, scale, background/border toggles, and ARGB hex colors for all elements. |
| **Infos** | Custom header, phase label, progress bar, percentage, a compact one-line summary of completed world-generation stages, 3D mesh chunk count, chunk rate (`ch/s`), elapsed time, ETA, dimension, coordinates, RAM usage, FPS, and rotating tips. |

### Rotating Tips (For Modpack Creators)
From the **Infos** tab, open the **Tips Editor** to add, edit, or reorder tips displayed during loading. You can also import and export tip lists as plain `.txt` files (one tip per line).

> **Client-Side Only:** Aerial is not required on servers and will not block connections to vanilla or modded multiplayer servers.