package com.cluepath;

import java.util.HashMap;
import java.util.Map;

/**
 * Builds the {@code config} map of a Shortest Path {@code path} message. Overrides last until Shortest Path
 * receives {@code clear}, so they only apply while a clue path is on screen.
 */
final class PathOverrides
{
	/** Travel-type switches from Shortest Path's cross-plugin API ("use..." keys). */
	private static final String[] TRANSPORT_KEYS = {
		"teleportationItemsEnabled",
		"useTeleportationTablets",
		"useTeleportationSpells",
		"useTeleportationMinigames",
		"useTeleportationPortals",
		"useTeleportationLevers",
		"useFairyRings",
		"useSpiritTrees",
		"useGnomeGliders",
		"useCharterShips",
		"useShips",
		"useBoats",
		"useCanoes",
		"useHotAirBalloons",
		"useMagicCarpets",
		"useMagicMushtrees",
		"useMinecarts",
		"useQuetzals",
		"useSeasonalTransports",
	};

	private PathOverrides()
	{
	}

	static Map<String, Object> build(CluePathConfig config)
	{
		Map<String, Object> overrides = new HashMap<>();

		if (config.allTransports())
		{
			for (String key : TRANSPORT_KEYS)
			{
				overrides.put(key, Boolean.TRUE);
			}
		}

		String teleportItems = config.teleportItems().spValue();
		if (teleportItems != null)
		{
			overrides.put("useTeleportationItems", teleportItems);
		}

		putToggle(overrides, "highlightInventoryItems", config.highlightInventoryItems());
		putToggle(overrides, "highlightSpellbookSpells", config.highlightSpellbookSpells());
		putToggle(overrides, "drawTiles", config.drawTiles());
		putToggle(overrides, "drawMinimap", config.drawMinimap());
		putToggle(overrides, "drawMap", config.drawMap());
		putToggle(overrides, "showTeleportPulse", config.showTeleportPulse());
		putToggle(overrides, "showTransportInfo", config.showTransportInfo());

		String tileCounter = config.showTileCounter().spValue();
		if (tileCounter != null)
		{
			overrides.put("showTileCounter", tileCounter);
		}

		String pathStyle = config.pathStyle().spValue();
		if (pathStyle != null)
		{
			overrides.put("pathStyle", pathStyle);
		}

		if (config.overridePathColour())
		{
			overrides.put("colourPath", config.pathColour());
		}

		if (config.showSummary())
		{
			// makes Shortest Path post a "transports" message when the route is calculated, for the summary overlay
			overrides.put("postTransports", Boolean.TRUE);
		}

		return overrides;
	}

	private static void putToggle(Map<String, Object> overrides, String key, Toggle toggle)
	{
		Boolean value = toggle.value();
		if (value != null)
		{
			overrides.put(key, value);
		}
	}
}
