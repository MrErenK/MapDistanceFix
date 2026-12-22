# MapDistanceFix

A very simple Minecraft mod for Fabric and NeoForge that fixes map player indicators to always show the player's position and direction, even when outside map boundaries, making it much easier to navigate treasure maps and other map items.

---

## Why This Mod?

In vanilla Minecraft, when you are far from a map's boundaries, the player indicator either disappears entirely or shows as a generic `player_off_map` or `player_off_limits` icon without directional information. This mod fixes that by:

1. Converting off-map player decorations to regular player decorations
2. Maintaining correct rotation to show which direction you are facing, including in the Nether
3. Keeping the player indicator visible regardless of distance from the map
4. Optionally displaying the distance to the map center or nearest explorer map structure

---

## Installation

### Requirements

- **Minecraft**: 26.1 or later, built against 26.4.1
- **Fabric**: Fabric Loader 0.18.5 or later, plus Fabric API 0.144.3+26.1 or later
- **NeoForge**: NeoForge 26.1 or later
- **Optional UI Configuration**: [Cloth Config](https://modrinth.com/mod/cloth-config) on both Fabric and NeoForge, plus [Mod Menu](https://modrinth.com/mod/modmenu) on Fabric

### Steps

#### Fabric

1. Install [Fabric Loader](https://fabricmc.net/use/)
2. Download [Fabric API](https://modrinth.com/mod/fabric-api)
3. Download the Fabric build of MapDistanceFix
4. Optionally install Cloth Config and Mod Menu for in-game GUI configuration
5. Place the `.jar` files in your `mods` folder and launch Minecraft

#### NeoForge

1. Install [NeoForge](https://neoforged.net/)
2. Download the NeoForge build of MapDistanceFix
3. Optionally install Cloth Config to configure the mod from the NeoForge Mods screen
4. Place the `.jar` files in your `mods` folder and launch Minecraft

---

## Configuration and Commands

Configuration is stored in `config/mapdistancefix.json` and can be changed in-game via Cloth Config or through commands. Commands require gamemaster permission level.

Both `/mapdistancefix` and the `/mdf` alias are supported:

- `/mdf status`: Display all current configuration values
- `/mdf reload`: Reload configuration from `config/mapdistancefix.json`
- `/mdf config <option> get`: Get the current value of an option
- `/mdf config <option> set <value>`: Update an option and save immediately
- `/mdf config <option> reset`: Reset an option to its default value

Available options:

- `showDistance`: Boolean, default `true`
- `showDistanceWhenOffMap`: Boolean, default `true`
- `showDistanceInsideBoundaries`: Boolean, default `false`
- `showStructureDistances`: Boolean, default `true`
- `distanceFormat`: String, default `"%dm"`
- `useShortUnits`: Boolean, default `true`
- `shortUnitThreshold`: Integer from `100` to `10000`, default `1000`

---

## Compatibility

- **Server Compatibility**: Does not work on vanilla servers. If the mod is installed on a Fabric or NeoForge server, clients do not need to install it.
- **Other Mods**: Uses MixinExtras injectors to remain compatible with other mods that modify map decorations.

---

## Building from Source

### Development Setup

1. Clone the repository: `git clone https://github.com/mrerenk/MapDistanceFix.git`
2. Open the project in your IDE, such as IntelliJ IDEA
3. Import the Gradle project and use the generated Fabric and NeoForge run configurations

### Building

```bash
./gradlew build
```

Built jars are written per loader:

- Fabric: `fabric/build/libs/`
- NeoForge: `neoforge/build/libs/`

---

## Contributing

Contributions are welcome.

### Pull Requests

- Follow existing code style and conventions
- Test both Fabric and NeoForge builds before submitting
- Update the README if adding new features

### Bug Reports

- Use the [GitHub Issues page](https://github.com/mrerenk/MapDistanceFix/issues)
- Include Minecraft version, mod loader, mod version, and log files
- Describe steps to reproduce the issue

---

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.

---

## Acknowledgments

- **mappings.dev** for help finding mappings and signatures
- **Fabric Team** and **NeoForged Team** for the modding frameworks
- **Minecraft Community** for inspiration and feedback
- **Contributors** who help improve this mod

Made by MrErenK for the Minecraft community.

*For questions, suggestions, or support, feel free to open an issue on GitHub.*
