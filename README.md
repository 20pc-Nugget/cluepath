# Clue Path

Opens the fastest route to your current clue step automatically, using every transport your account can
use, and highlights the teleport item or spell to use. Works with **every** clue type the Clue Scroll plugin
understands (coordinate, map, cryptic, anagram, cipher, emote, fairy ring, music, hot/cold, three-step cryptic,
Falo the Bard, Charlie and Sherlock skill challenges).

## How it works

- The **Clue Scroll** plugin (built into RuneLite) knows the active clue and its destination.
- The **Shortest Path** plugin (Plugin Hub) does the pathfinding. It already checks your account's quests,
  achievement diaries, skill levels and carried/banked items for every teleport and transport, so methods you
  can't use (for example because you skipped a quest) are never suggested.
- Clue Path connects the two through RuneLite plugin messages. When a clue step becomes active it asks Shortest
  Path for the cheapest route to the destination (or to whichever of several candidate destinations is
  cheapest), turns on all transport types, and has Shortest Path highlight the inventory item / spellbook spell
  for the first teleport. When the clue is solved or you arrive, it clears the path again.

## Requirements

- Shortest Path installed from the Plugin Hub, updated to a version that supports plugin-message setting
  overrides and `transports` messages (the current release does).
- Clue Scroll plugin (enabled automatically with this plugin).

## Options

- **General**: auto path on/off, re-path hotkey, clear on arrival (+ distance), spade handling for dig clues,
  hot/cold candidate limit, route summary overlay.
- **Travel**: force every transport type on while a clue path is shown, and which teleportation items may be
  used (default: inventory and bank).
- **Display**: item/spell highlight, tiles/minimap/world map drawing, teleport pulse, transport text, tile
  counter, path style, path colour. "Default" leaves your own Shortest Path setting alone. Overrides only last
  while a clue path is shown.

## Notes and limits

- Bank contents count as of the last time you opened your bank this session (a Shortest Path limitation).
- Dig clues ask Shortest Path to make sure you hold a spade; it detours via a bank if needed.
- Emote clue outfits are not requested yet.
- If you start your own Shortest Path route while a clue is active, Clue Path clears it when the clue ends.
- Nothing is clicked for you: it only draws and highlights.

## License

BSD 2-Clause, Copyright (c) 2026, 20pc Nugget.
