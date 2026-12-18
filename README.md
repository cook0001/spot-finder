# Spot Finder

An account-aware skilling spot finder plugin for RuneLite covering eight categories: Woodcutting, Mining, Fishing, Hunter, Thieving, Agility, Runecraft, and Stations (furnaces, anvils, cooking ranges, and spinning wheels).

## Features

- Account-Aware Ranking: Reads live skill levels (including Sailing), quest completions, achievement diaries, membership world state, account type (Main, Ironman/HCIM/GIM, UIM), and player position to rank spots and list exact missing requirements.
- Boostable Spots & Bank Prerequisites: Flags boostable spots within 5 levels of your current skill as `BOOST +N` (respecting non-boostable gates such as MLM Upper Level and Sailing island moorings) and evaluates alternate or members-only bank unlocks such as Crafting Guild bank access via Falador Hard Diary or 99 Crafting.
- Sorting, Filters & Favorites: Rank by Best Overall, Closest Bank, Most Nodes, or Nearest to Me; pin favorite spots and filter to all starred favorites across every skill; toggle Unlocked, F2P, Wildy, and Global highlight scope; search across all skills; and use Best Lv to jump to your highest unlocked resource. Selections and favorites persist across sessions.
- Shortest Path & Active Bank Routing: Pins the selected spot and nearest bank or deposit box on the World Map, places an in-scene hint arrow as you arrive without overriding other hint arrows, dispatches routes to the Shortest Path plugin via `PluginMessage`, and highlights active bank routing in gold on the card and HUD.
- Scene & Minimap Overlays: Uses event-driven scene tracking across region loads and world hops (no per-frame scene scans) to highlight matching objects, NPCs, bank booths/chests, and banker NPCs, emphasize the closest available node, mark the spot's nearest bank or deposit box with tile distance, and provide one-click Bank/Spot toggling and deselect from the sidebar or HUD right-click menu.

## Building & Running Locally

Requires Java 11 (Eclipse Temurin 11 recommended).

```bash
./gradlew test
./gradlew run
```

To log in with a Jagex Account on the development client, follow the [RuneLite Using Jagex Accounts guide](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts).

## Support

Optional support is welcome via [GitHub Sponsors](https://github.com/sponsors/cook0001) or [Ko-fi](https://ko-fi.com/patchcraft).
