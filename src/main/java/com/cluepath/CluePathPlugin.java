package com.cluepath;

import com.google.inject.Provides;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.PluginMessage;
import net.runelite.client.input.KeyManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDependency;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.PluginManager;
import net.runelite.client.plugins.cluescrolls.ClueScrollPlugin;
import net.runelite.client.plugins.cluescrolls.ClueScrollService;
import net.runelite.client.plugins.cluescrolls.clues.ClueScroll;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.HotkeyListener;

/**
 * Clue Path: as soon as the Clue Scroll plugin has an active clue step, asks the Shortest Path plugin for the
 * fastest route to its destination, using every transport your account can use, and highlights the teleport
 * item or spell to use.
 * <p>
 * Requires the Shortest Path plugin (Plugin Hub). The Clue Scroll plugin is a built-in plugin and is enabled
 * automatically with this one.
 */
@PluginDescriptor(
	name = "Clue Path",
	description = "Automatically shows the fastest route (with highlighted teleports) to your current clue step. Needs Shortest Path.",
	tags = {"clue", "scroll", "treasure", "trail", "path", "shortest", "teleport", "navigation", "route"}
)
@PluginDependency(ClueScrollPlugin.class)
public class CluePathPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private CluePathConfig config;

	@Inject
	private ClueScrollService clueScrollService;

	@Inject
	private PluginManager pluginManager;

	@Inject
	private ShortestPathBridge bridge;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private CluePathOverlay overlay;

	@Inject
	private KeyManager keyManager;

	private final AtomicBoolean refreshRequested = new AtomicBoolean();

	private final HotkeyListener hotkeyListener = new HotkeyListener(() -> config.repathHotkey())
	{
		@Override
		public void hotkeyPressed()
		{
			refreshRequested.set(true);
		}
	};

	private ClueScrollPlugin clueScrollPlugin;

	/** What we last asked Shortest Path for; the path is only re-sent when this changes. */
	private String lastSignature;
	private boolean arrived;
	private volatile boolean pathShown;
	private String clueLabel = "";

	/** Transports Shortest Path reported for the shown path; null until it has calculated. */
	private volatile List<String> steps;

	@Provides
	CluePathConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(CluePathConfig.class);
	}

	@Override
	protected void startUp()
	{
		overlayManager.add(overlay);
		keyManager.registerKeyListener(hotkeyListener);
		resetState();
	}

	@Override
	protected void shutDown()
	{
		keyManager.unregisterKeyListener(hotkeyListener);
		overlayManager.remove(overlay);
		if (pathShown)
		{
			bridge.clear();
		}
		resetState();
		clueScrollPlugin = null;
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState state = event.getGameState();
		if (state == GameState.LOGIN_SCREEN || state == GameState.HOPPING)
		{
			resetState();
		}
	}

	@Subscribe
	public void onGameTick(GameTick tick)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}

		ClueScroll clue = clueScrollService.getClue();
		if (clue == null)
		{
			// clue solved, dropped or reset
			if (pathShown)
			{
				bridge.clear();
			}
			resetState();
			refreshRequested.set(false);
			return;
		}

		boolean forced = refreshRequested.getAndSet(false);
		if (!config.autoPath() && !forced)
		{
			return;
		}

		ClueScrollPlugin cluePlugin = findClueScrollPlugin();
		if (cluePlugin == null)
		{
			return;
		}

		List<WorldPoint> targets = ClueTargets.resolve(clue, cluePlugin, config.hotColdMaxCandidates());
		if (targets.isEmpty())
		{
			// no known destination (yet), e.g. a hot/cold clue that still has too many candidates
			if (pathShown)
			{
				bridge.clear();
				pathShown = false;
				steps = null;
			}
			lastSignature = null;
			return;
		}

		boolean needsSpade = config.requireSpade() && clue.isRequiresSpade();
		String signature = signature(targets, needsSpade);

		if (forced || !signature.equals(lastSignature))
		{
			lastSignature = signature;
			arrived = false;
			clueLabel = ClueTargets.describe(clue) + " clue";
			steps = null;
			bridge.showPath(targets, needsSpade, PathOverrides.build(config));
			pathShown = true;
			return;
		}

		if (pathShown && !arrived && config.clearOnArrival() && isNear(targets))
		{
			arrived = true;
			bridge.clear();
			pathShown = false;
			steps = null;
		}
	}

	@Subscribe
	public void onPluginMessage(PluginMessage message)
	{
		List<String> transports = ShortestPathBridge.readTransports(message);
		if (transports != null && pathShown)
		{
			steps = Collections.unmodifiableList(new ArrayList<>(transports));
		}
	}

	boolean isPathShown()
	{
		return pathShown;
	}

	String getClueLabel()
	{
		return clueLabel;
	}

	List<String> getSteps()
	{
		return steps;
	}

	private void resetState()
	{
		lastSignature = null;
		arrived = false;
		pathShown = false;
		clueLabel = "";
		steps = null;
	}

	private boolean isNear(List<WorldPoint> targets)
	{
		Player player = client.getLocalPlayer();
		if (player == null)
		{
			return false;
		}
		WorldPoint location = player.getWorldLocation();
		if (location == null)
		{
			return false;
		}
		int distance = config.arrivalDistance();
		for (WorldPoint target : targets)
		{
			// distanceTo() is Integer.MAX_VALUE across planes
			if (location.distanceTo(target) <= distance)
			{
				return true;
			}
		}
		return false;
	}

	private ClueScrollPlugin findClueScrollPlugin()
	{
		if (clueScrollPlugin == null)
		{
			for (Plugin plugin : pluginManager.getPlugins())
			{
				if (plugin instanceof ClueScrollPlugin)
				{
					clueScrollPlugin = (ClueScrollPlugin) plugin;
					break;
				}
			}
		}
		return clueScrollPlugin;
	}

	private static String signature(List<WorldPoint> targets, boolean needsSpade)
	{
		StringBuilder sb = new StringBuilder(needsSpade ? "S|" : "N|");
		for (WorldPoint point : targets)
		{
			sb.append(point.getX()).append(',').append(point.getY()).append(',').append(point.getPlane()).append(';');
		}
		return sb.toString();
	}
}
