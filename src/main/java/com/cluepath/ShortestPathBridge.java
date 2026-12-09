package com.cluepath;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.events.PluginMessage;
import net.runelite.client.game.ItemVariationMapping;

/**
 * Talks to the Shortest Path plugin through RuneLite's {@link PluginMessage} (namespace {@code shortestpath}).
 * Shortest Path does the pathfinding and all account-aware transport checks; this class only sends targets and
 * reads back the transports it used.
 */
@Singleton
class ShortestPathBridge
{
	static final String NAMESPACE = "shortestpath";

	private final EventBus eventBus;

	@Inject
	ShortestPathBridge(EventBus eventBus)
	{
		this.eventBus = eventBus;
	}

	/**
	 * Shows a path from the player's current location to whichever target is cheapest to reach.
	 *
	 * @param needsSpade ask Shortest Path to make sure a spade is held on arrival (it detours via a bank if needed)
	 */
	void showPath(List<WorldPoint> targets, boolean needsSpade, Map<String, Object> overrides)
	{
		Map<String, Object> data = new HashMap<>();
		data.put("target", buildTarget(targets, needsSpade));
		if (!overrides.isEmpty())
		{
			data.put("config", overrides);
		}
		eventBus.post(new PluginMessage(NAMESPACE, "path", data));
	}

	/** Removes the shown path and every setting override this plugin applied. */
	void clear()
	{
		eventBus.post(new PluginMessage(NAMESPACE, "clear", new HashMap<>()));
	}

	static Object buildTarget(List<WorldPoint> targets, boolean needsSpade)
	{
		if (!needsSpade)
		{
			return targets.size() == 1 ? targets.get(0) : new ArrayList<Object>(targets);
		}

		List<Object> withRequirements = new ArrayList<>();
		for (WorldPoint point : targets)
		{
			Map<String, Object> target = new HashMap<>();
			target.put("point", point);
			// any one of the spade variations
			target.put("requirements", new HashSet<>(ItemVariationMapping.getVariations(ItemID.SPADE)));
			withRequirements.add(target);
		}
		return withRequirements.size() == 1 ? withRequirements.get(0) : withRequirements;
	}

	/**
	 * Reads the human-readable transport descriptions out of a {@code transports} message from Shortest Path.
	 *
	 * @return the non-empty descriptions in route order, or null if the message is not a transports message
	 */
	static List<String> readTransports(PluginMessage message)
	{
		if (!NAMESPACE.equals(message.getNamespace()) || !"transports".equals(message.getName()))
		{
			return null;
		}

		Object displayInfo = message.getData().get("displayInfo");
		if (!(displayInfo instanceof List))
		{
			return Collections.emptyList();
		}

		List<String> steps = new ArrayList<>();
		for (Object entry : (List<?>) displayInfo)
		{
			if (entry instanceof String && !((String) entry).isEmpty())
			{
				steps.add((String) entry);
			}
		}
		return steps;
	}
}
