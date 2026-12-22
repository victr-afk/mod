# World War Frontline 2.1.0

Minecraft Forge 1.20.1 mod source project (Java 17).

## 2.1.0 — Civilian relief camp life
- Adds persistent named relief camps with configurable capacity.
- Adds an operator command to build a small camp layout with two shelters, a medical post, a supply chest and lighting.
- Adds a command to spawn civilian residents up to the camp's configured capacity.
- Camp residents have a saved home position and gradually return to the camp if they wander too far.
- Camp definitions and capacity persist in world SavedData.

## Commands (operator permission level 2)
- `/wwf camp create <name> <capacity>` — register a camp at your current position.
- `/wwf camp build <name>` — build the camp layout at its registered position.
- `/wwf camp spawn <name> <count>` — add civilian NPC residents, respecting capacity.
- `/wwf camp list` — list registered camps.

Suggested sequence:
1. Stand on a clear, flat area and run `/wwf camp create NorthCamp 80`.
2. Run `/wwf camp build NorthCamp`.
3. Run `/wwf camp spawn NorthCamp 12`.

## Build
Requires Java 17 and ForgeGradle. Run `gradle build` (or `gradlew build` if a wrapper is added). Copy the jar from `build/libs/` into the Forge `mods` folder.

## Verification status
The source changes and ZIP archive are prepared. This environment does not have Gradle installed, so compilation and in-game behavior have not been verified. This is a gameplay prototype; it does not yet include a full resident needs/schedule simulation or automatic post-war repatriation.
