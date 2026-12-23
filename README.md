# OldMC

> Restore the classic Minecraft experience.

OldMC is a client-side Fabric mod that aims to bring the classic Minecraft experience to newer versions(1.21.9+).

## Features

- **Dirt background** - Restores the dirt background from Minecraft 1.20.4 and earlier, replacing the transparent background used since 1.20.5.
- **Restore map textures (26.3+)** - Restores map item icons and map markers that changed in Minecraft 26.3.
- **Classic F3 layout** - Restores the F3 layout from 1.21.8 and earlier. In Minecraft 26.4 and later, you can also choose the layout from 26.3.
- **World loading percentage** - Restores the world loading screen from before Minecraft 1.21.9 by removing the progress bar and bringing back the percentage.
- **Classic loading grid size** - Restores the 29×29 chunk grid used before Minecraft 1.21.9.
- **Hide falling leaves** - Choose whether to hide all falling leaves, only those added in 1.21.5, only those from before 1.21.5, or none.
- **Hide flower beds** - Choose whether to hide wildflowers, pink petals, both, or neither.
- **Hide leaf litter** - Hides leaf litter placed in the world.
- **Hide bushes** - Hides bushes and firefly bushes added in 1.21.5.
- **Hide dry grass** - Hides short and tall dry grass added in 1.21.5.
- **Hide cactus flowers** - Hides cactus flowers added in 1.21.5.
- **Restore baby mob appearances (26.1+)** - Restores the look of baby mobs from before 26.1.
- **Restore baby mob sounds (26.1+)** - Restores the sounds baby mobs made before 26.1.
- **Restore adult cat sounds (26.1+)** - Restores the sounds adult cats made before 26.1.
- **Restore biome mob appearances** - Gives warm and cold cows, pigs, and chickens their default temperate appearance.
- **Restore biome mob sounds** - Replaces the six wolf sound variants introduced in 1.21.5 with classic wolf sounds. In 26.1 and later, also restores classic cow, pig, and chicken sounds.
- **Restore bat appearance** - Restores the bat’s appearance and animations from before Minecraft 1.20.3.
- **Classic world creation screen** - Restores the Create New World screen from Minecraft 1.19.3 and earlier.
- **Restore classic Mojang loading screen** - Restores the white background and original Mojang logo from before 1.16.
- **Hide the Mojang loading screen progress bar** - Hides the classic red progress bar by default. Requires “Restore classic Mojang loading screen”.
- **Remove the resource pack loading screen** - Keeps the current screen visible while resource packs reload. The startup screen is unchanged.
- **Restore classic Minecraft logo** - Restores the Minecraft logo and Java Edition lettering from before 1.20.
- **Restore classic title screen panorama** - Restores the pre-1.13 panorama, including its camera movement, blur and gradients.
- **Classic title screen button layout** - Restores the title screen button layout from earlier versions in Minecraft 26.2 and later.
- **Hide the Accessibility Settings button on the title screen** - Hides the shortcut while keeping Accessibility Settings available under Options. Disabled by default.
- **Text-only pause menu buttons** - Restores the pause menu button layout from earlier versions in Minecraft 26.2 and later.
- **Pause menu Friends button position** - Choose where the Friends button appears on the pause menu, or hide it.
- **Title screen Friends button position** - Choose where the Friends button appears on the title screen, or hide it. Requires “Classic title screen button layout”.
- **Remove “Report Bugs” and “Give Feedback”** - Removes both buttons from the pause menu.
- **Remove “Other Players” (26.4+)** - Removes the “Other Players” button from the pause menu. Disabled by default.
- **Remove “Player Reporting”** - Removes the “Report” button in “Other Players” on Minecraft 26.4 and the “Player Reporting” button from the pause menu on earlier versions. Enabled by default.
- **Classic version numbers** - Displays the game version number in the format you choose under “Version number format” below.
- **Version number format** - Choose between “Major update format”, “Year-based update format”, and “1.21.x format”. See the examples below.

| Actual version | Major update format | Year-based update format | 1.21.x format |
| --- | --- | --- | --- |
| 26.1 | 1.22 | 1.26 | 1.21.12 |
| 26.1.1 | 1.22.1 | 1.26.1 | 1.21.13 |
| 26.1.2 | 1.22.2 | 1.26.2 | 1.21.14 |
| 26.2 | 1.23 | 1.26.3 | 1.21.15 |
| 26.3 | 1.24 | 1.26.4 | 1.21.16 |
| 26.4 | 1.25 | 1.26.5 | 1.21.17 |

## Requirements
- [Fabric Loader](https://github.com/FabricMC/fabric-loader) `>=0.17.3`
- [Fabric API](https://github.com/FabricMC/fabric-api)
- Minecraft `>=1.21.9`

## Classic title screen resources

The Mojang loading screen uses the 512×512 `mojang.png` in `src/client/resources/assets/oldmc/textures/gui/title/`. The title screen logo and panorama use textures bundled with OldMC. They never open other Minecraft installations or download files. Player resource packs take priority.

When building from source, the logo uses `minecraft.png` (256×256) and `edition.png` (128×16) under `src/client/resources/assets/oldmc/textures/gui/title/`. The panorama uses six 256×256 faces named `panorama_0.png` through `panorama_5.png` under `src/client/resources/oldmc_classic_panorama/assets/minecraft/textures/gui/title/background/`. Keep the panorama shaders in `src/client/resources/oldmc_classic_panorama/assets/minecraft/shaders/core/` and the post-processing files in `src/client/resources/oldmc_classic_panorama/assets/oldmc/`. A build missing either set hides only the corresponding option.

## Build from source

```bash
git clone https://github.com/ismudkipx/oldmc.git
cd oldmc
./gradlew build
```

The build produces three files in the `build/libs` folder for Minecraft 1.21.9–1.21.11, 26.1–26.3, and 26.4.
