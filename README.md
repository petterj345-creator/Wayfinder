# Wayfinder

A Minecraft (Paper 1.21.x) plugin: an admin wand for placing named **waypoints**, and a
**Citizens NPC trait** that guides new players to them with a particle breadcrumb trail.

## Requirements

- Paper **1.21.x**, Java **21**
- [Citizens](https://www.spigotmc.org/resources/citizens.13811/) installed on the server

## Build

```bash
mvn clean package
```

Output jar: `target/Wayfinder-1.0.0.jar` → drop into the server `plugins/` folder.

> The `paper-api` and `citizensapi` versions in `pom.xml` may need bumping to match your
> exact server build. Update them if Maven can't resolve the dependency.

## How to use

### 1. Create waypoints (admin)
- `/wayfinder` — get the **Wayfinder Wand** (a blaze rod).
- **Right-click** a block with the wand → type a name in chat (e.g. `bank`). Waypoint saved.
- **Left-click** a block → removes the nearest waypoint (within 3 blocks).
- While holding the wand, all nearby waypoints show a blue particle beam.

### 2. Manage waypoints
- `/wayfinder list` — list all waypoints.
- `/wayfinder remove <name>` — delete a waypoint.
- `/wayfinder tp <name>` — teleport to a waypoint.
- `/wayfinder reload` — reload `waypoints.yml` from disk.

### 3. Set up a guide NPC
- `/npc create Guide` (Citizens) to make an NPC.
- `/npc select` the NPC, then `/trait wayfinder` to add the guide trait.
- Players **right-click** the NPC → a menu lists every waypoint. Clicking one starts a
  particle trail + actionbar (`→ Bank • 42m`) leading them there. Arriving ends the guide.
- `/wayfinder stop` — a player can cancel their active guide.

By default an NPC offers **all** global waypoints.

## Data

Waypoints are stored in `plugins/Wayfinder/waypoints.yml` (global, shared by all NPCs).

## Notes / future ideas

- The trail uses straight-line projection onto ground height (great for open spawns).
  Routing around walls would need A* pathfinding — a later upgrade.
- `WayfinderTrait` already supports restricting an NPC to a subset of waypoints
  (`offers()` / `add()` / `remove()`); add commands to expose it when you want per-NPC menus.
