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

### 1. Build a route (admin)
A route is an ordered chain of nodes that follow the actual road. The **last node is the
destination**. The guide trail follows your nodes, so route around walls and it won't clip.
- `/wayfinder new bank` — start a route called `bank` (also gives you the wand).
- **Right-click** along the road with the wand → drops a node each click (1 → 2 → 3 …).
- **Left-click** → undo the last node.
- `/wayfinder done` — finish. (`/wayfinder edit bank` to add more nodes later.)
- While holding the wand you see every nearby route: a yellow line, aqua node beams, and a
  taller green beam at the destination — all visible only to you.

### 2. Manage routes
- `/wayfinder list` — list routes (node count + destination).
- `/wayfinder remove <name>` — delete a route.
- `/wayfinder tp <name>` — teleport to a route's destination.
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

- The trail follows the nodes you place, so it goes around walls/corners — place nodes along
  the road surface and the height comes from the nodes (no straight-line wall clipping).
- `WayfinderTrait` already supports restricting an NPC to a subset of routes
  (`offers()` / `add()` / `remove()`); add commands to expose it when you want per-NPC menus.
