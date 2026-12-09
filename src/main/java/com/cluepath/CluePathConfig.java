package com.cluepath;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Keybind;
import net.runelite.client.config.Range;

@ConfigGroup(CluePathConfig.GROUP)
public interface CluePathConfig extends Config
{
	String GROUP = "cluepath";

	@ConfigSection(
		name = "General",
		description = "When and how clue paths are started",
		position = 0
	)
	String generalSection = "general";

	@ConfigSection(
		name = "Travel",
		description = "Which travel methods Shortest Path may use for clue paths",
		position = 1
	)
	String travelSection = "travel";

	@ConfigSection(
		name = "Display",
		description = "How the clue path is drawn. Default leaves your Shortest Path setting alone; On/Off overrides it while a clue path is shown",
		position = 2
	)
	String displaySection = "display";

	// ---------------------------------------------------------------- General

	@ConfigItem(
		keyName = "autoPath",
		name = "Auto path on clue open",
		description = "Automatically ask Shortest Path for a route as soon as a clue step is active.",
		section = generalSection,
		position = 0
	)
	default boolean autoPath()
	{
		return true;
	}

	@ConfigItem(
		keyName = "repathHotkey",
		name = "Re-path hotkey",
		description = "Re-send the path for the current clue (useful if you cleared the route or want it recalculated from where you are now).",
		section = generalSection,
		position = 1
	)
	default Keybind repathHotkey()
	{
		return Keybind.NOT_SET;
	}

	@ConfigItem(
		keyName = "clearOnArrival",
		name = "Clear path on arrival",
		description = "Remove the path once you are within the distance below of the destination.",
		section = generalSection,
		position = 2
	)
	default boolean clearOnArrival()
	{
		return true;
	}

	@Range(min = 0, max = 15)
	@ConfigItem(
		keyName = "arrivalDistance",
		name = "Arrival distance",
		description = "How many tiles from the destination counts as arrived.",
		section = generalSection,
		position = 3
	)
	default int arrivalDistance()
	{
		return 3;
	}

	@ConfigItem(
		keyName = "requireSpade",
		name = "Route via spade for dig clues",
		description = "For clues that need digging, ask Shortest Path to make sure you hold a spade. If you have none "
			+ "in your inventory, it routes you through a bank that holds one; if it can't tell, you still get a normal path.",
		section = generalSection,
		position = 4
	)
	default boolean requireSpade()
	{
		return true;
	}

	@Range(min = 1, max = 40)
	@ConfigItem(
		keyName = "hotColdMaxCandidates",
		name = "Hot/cold max locations",
		description = "Hot/cold clues have many possible dig spots until you narrow them down. Once this many or fewer "
			+ "remain, Shortest Path routes to whichever is cheapest to reach. With more remaining, no path is drawn yet.",
		section = generalSection,
		position = 5
	)
	default int hotColdMaxCandidates()
	{
		return 10;
	}

	@ConfigItem(
		keyName = "showSummary",
		name = "Show route summary",
		description = "Show a small overlay listing the teleports and transports on the route (read from Shortest Path).",
		section = generalSection,
		position = 6
	)
	default boolean showSummary()
	{
		return true;
	}

	// ----------------------------------------------------------------- Travel

	@ConfigItem(
		keyName = "allTransports",
		name = "Allow every transport type",
		description = "Turn on all travel types (teleport spells, minigame teleports, portals, levers, fairy rings, spirit trees, "
			+ "gnome gliders, charter ships, ships, boats, canoes, balloons, carpets, mushtrees, minecarts, quetzals, tablets, "
			+ "seasonal) while a clue path is shown, even if you switched some off in Shortest Path. Quest, diary and skill "
			+ "requirements are still checked by Shortest Path against your account, so nothing you can't use is suggested.",
		section = travelSection,
		position = 0
	)
	default boolean allTransports()
	{
		return true;
	}

	@ConfigItem(
		keyName = "teleportItems",
		name = "Teleport items",
		description = "Which carried/banked teleportation items may be used. Default uses your Shortest Path setting. "
			+ "Inv + bank uses everything you own that Shortest Path has seen (the bank counts as of when you last opened it). "
			+ "No tablets: inventory and bank, but never teleport tablets. No bank tabs: inventory incl. tablets, bank items other than tablets.",
		section = travelSection,
		position = 1
	)
	default TeleportMode teleportItems()
	{
		return TeleportMode.INVENTORY_AND_BANK;
	}

	// ---------------------------------------------------------------- Display

	@ConfigItem(
		keyName = "highlightInventoryItems",
		name = "Highlight items",
		description = "Highlight the inventory/equipped item the current route step uses (e.g. a teleport tablet or jewellery).",
		section = displaySection,
		position = 0
	)
	default Toggle highlightInventoryItems()
	{
		return Toggle.ON;
	}

	@ConfigItem(
		keyName = "highlightSpellbookSpells",
		name = "Highlight spells",
		description = "Highlight the teleport spell the current route step uses.",
		section = displaySection,
		position = 1
	)
	default Toggle highlightSpellbookSpells()
	{
		return Toggle.ON;
	}

	@ConfigItem(
		keyName = "drawTiles",
		name = "Draw tiles",
		description = "Draw the route on the game world.",
		section = displaySection,
		position = 2
	)
	default Toggle drawTiles()
	{
		return Toggle.INHERIT;
	}

	@ConfigItem(
		keyName = "drawMinimap",
		name = "Draw minimap",
		description = "Draw the route on the minimap.",
		section = displaySection,
		position = 3
	)
	default Toggle drawMinimap()
	{
		return Toggle.INHERIT;
	}

	@ConfigItem(
		keyName = "drawMap",
		name = "Draw map",
		description = "Draw the route on the world map.",
		section = displaySection,
		position = 4
	)
	default Toggle drawMap()
	{
		return Toggle.INHERIT;
	}

	@ConfigItem(
		keyName = "showTeleportPulse",
		name = "Teleport pulse",
		description = "Pulse the item or spell used for the next teleport.",
		section = displaySection,
		position = 5
	)
	default Toggle showTeleportPulse()
	{
		return Toggle.INHERIT;
	}

	@ConfigItem(
		keyName = "showTransportInfo",
		name = "Transport text",
		description = "Show Shortest Path's on-screen transport instructions.",
		section = displaySection,
		position = 6
	)
	default Toggle showTransportInfo()
	{
		return Toggle.INHERIT;
	}

	@ConfigItem(
		keyName = "showTileCounter",
		name = "Tile counter",
		description = "Tile counter mode.",
		section = displaySection,
		position = 7
	)
	default TileCounterMode showTileCounter()
	{
		return TileCounterMode.INHERIT;
	}

	@ConfigItem(
		keyName = "pathStyle",
		name = "Path style",
		description = "Draw the path as tiles or lines.",
		section = displaySection,
		position = 8
	)
	default PathStyleMode pathStyle()
	{
		return PathStyleMode.INHERIT;
	}

	@ConfigItem(
		keyName = "overridePathColour",
		name = "Use clue path colour",
		description = "Draw clue paths in the colour below instead of your Shortest Path path colour.",
		section = displaySection,
		position = 9
	)
	default boolean overridePathColour()
	{
		return false;
	}

	@Alpha
	@ConfigItem(
		keyName = "pathColour",
		name = "Clue path colour",
		description = "Path colour used when 'Use clue path colour' is on.",
		section = displaySection,
		position = 10
	)
	default Color pathColour()
	{
		return new Color(255, 200, 0, 150);
	}
}
