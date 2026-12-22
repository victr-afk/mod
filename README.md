# World War Frontline 2.2.0

A Minecraft Java Edition mod project for **Minecraft 1.20.1 + Forge + Java 17**.
This is a fictional sandbox war simulation, not a historically accurate combat simulator.

## Included systems

- Two factions (Blue and Red), faction-tagged infantry NPCs and autonomous enemy targeting.
- Persistent strategic frontline position with advance/retreat bounds and five independently tracked sectors.
- Commander AI orders (hold, defend, limited push, full push) based on supply and nearby troop strength.
- Persistent supply stock, rear depots, supply convoys, HQ/warehouse/barracks/hospital support.
- Registered villages with population and ownership tracking; civilian NPCs and evacuation trucks.
- Named relief camps with build and resident-spawn commands.
- Player mobilization truck that can be boarded.
- Tank, reconnaissance aircraft, transport truck, rifles and vehicle ammunition items/entities. Service rifle, submachine gun, heavy rifle, tank shells and aircraft bombs have crafting recipes.
- Two configurable capitals and a saved one-time campaign victory state.
- Admin tools to inspect the campaign and spawn test infantry.

## Automatic world setup (no commands required)

A new world automatically deploys four Blue and four Red infantry around the initial frontline. The two campaign capitals are enabled by default at X=-128 and X=128 (Z=0, Y=64). Blue advances toward positive X and Red toward negative X. The campaign checks for victory automatically when the frontline reaches the opposing capital. Strategic orders and supplies are evaluated automatically, and the front attempts to update every 1,200 loaded Overworld ticks.

The mod also creates two sample settlements and two rear supply depots automatically, and lays the initial trench lines. The admin commands below are optional tools for testing or changing the default setup. Normal play does not require commands. The default capital coordinates are placeholders until registered.

## Commands

All commands are available in chat. Commands marked **OP** require permission level 2.

| Command | Purpose |
|---|---|
| `/wwf status` | Campaign, supplies, orders and five sector positions |
| `/wwf capital status` | Capital coordinates and campaign winner |
| `/wwf capital set blue` | Register Blue capital at your position (OP) |
| `/wwf capital set red` | Register Red capital at your position (OP) |
| `/wwf spawn soldier blue [count]` | Spawn Blue infantry (OP; default 4, max 32) |
| `/wwf spawn soldier red [count]` | Spawn Red infantry (OP; default 4, max 32) |
| `/wwf mobilize` | Dispatch a player transport truck; right-click to board |
| `/wwf supply` | Show both army supply stocks |
| `/wwf supply add blue <amount>` | Add Blue supplies (OP) |
| `/wwf supply add red <amount>` | Add Red supplies (OP) |
| `/wwf depot set blue` | Register a Blue rear depot (OP) |
| `/wwf depot set red` | Register a Red rear depot (OP) |
| `/wwf depot list` | List registered depots (OP) |
| `/wwf base set blue hq` | Register a Blue HQ at your position (OP) |
| `/wwf base set blue barracks` | Register Blue barracks (OP) |
| `/wwf base set blue hospital` | Register a Blue hospital (OP) |
| `/wwf base set blue warehouse` | Register a Blue warehouse (OP) |
| `/wwf base set red ...` | Same base types for Red (OP) |
| `/wwf base list` | List strategic bases (OP) |
| `/wwf village register <name> [population]` | Register a village at your position (OP) |
| `/wwf village list` | List registered villages (OP) |
| `/wwf camp create <name> <capacity>` | Register a relief camp (OP) |
| `/wwf camp build <name>` | Build a small camp layout (OP) |
| `/wwf camp spawn <name> <count>` | Spawn camp residents (OP) |
| `/wwf camp list` | List relief camps (OP) |
| `/wwf barrage` | Small terrain-safe artillery effect (OP) |

## Install in TLauncher

1. In TLauncher select **Minecraft 1.20.1 Forge** (not Fabric or NeoForge).
2. Start the game once, then close it.
3. Put the compiled `worldwarfrontline-2.2.0.jar` into the instance's `mods` folder.
4. Launch the same Forge version again.

For multiplayer, the mod must be installed on the server and on every connecting client.

## Build the JAR

This ZIP contains the **source project**, not a precompiled JAR. Build requires an internet connection to resolve ForgeGradle and Minecraft dependencies, plus Java 17 and Gradle 8.8 or a compatible Gradle 8.x installation.

From the `WorldWarFrontline` project folder, run:

```bat
gradle build
```

The resulting JAR should appear in `build\libs\worldwarfrontline-2.2.0.jar`.

## Verification and limitations

The source was reviewed and Java syntax-level checks were run. A full ForgeGradle build and in-game test could not be run in this environment because Gradle and the remote dependency repositories were unavailable. Therefore this archive is **not certified as a working JAR** yet.

The simulation is a gameplay framework rather than a full RTS: infantry use Minecraft mob pathfinding and melee AI; sectors and front movement are abstracted along the X axis; village ownership and evacuation are strategic triggers; aircraft/tanks do not implement a complete crew, ballistics, or realistic vehicle physics system. Capital victory requires both capitals to be registered in the correct positions.

## Crafting

- Service Rifle: iron ingots, a stick and redstone.
- Submachine Gun: iron ingots, a stick and redstone.
- Heavy Rifle: iron ingots and a stick.
- Tank Shell: iron ingots and gunpowder.
- Aircraft Bomb: iron ingots and gunpowder.

Infantry now use a custom villager-shaped model with the villager nose. Blue infantry use the regular villager texture and Red infantry use the zombie-villager texture; both are rendered with the villager silhouette.
