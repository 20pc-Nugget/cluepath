package com.cluepath;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.plugins.cluescrolls.ClueScrollPlugin;
import net.runelite.client.plugins.cluescrolls.clues.AnagramClue;
import net.runelite.client.plugins.cluescrolls.clues.CipherClue;
import net.runelite.client.plugins.cluescrolls.clues.ClueScroll;
import net.runelite.client.plugins.cluescrolls.clues.CoordinateClue;
import net.runelite.client.plugins.cluescrolls.clues.CrypticClue;
import net.runelite.client.plugins.cluescrolls.clues.EmoteClue;
import net.runelite.client.plugins.cluescrolls.clues.FairyRingClue;
import net.runelite.client.plugins.cluescrolls.clues.FaloTheBardClue;
import net.runelite.client.plugins.cluescrolls.clues.HotColdClue;
import net.runelite.client.plugins.cluescrolls.clues.LocationClueScroll;
import net.runelite.client.plugins.cluescrolls.clues.LocationsClueScroll;
import net.runelite.client.plugins.cluescrolls.clues.MapClue;
import net.runelite.client.plugins.cluescrolls.clues.MusicClue;
import net.runelite.client.plugins.cluescrolls.clues.NpcClueScroll;
import net.runelite.client.plugins.cluescrolls.clues.SkillChallengeClue;
import net.runelite.client.plugins.cluescrolls.clues.ThreeStepCrypticClue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Turns whatever clue the Clue Scroll plugin currently has into destination tiles.
 * <p>
 * Every clue class in the Clue Scroll plugin is handled. Clue types that only name an NPC (Falo the Bard,
 * Charlie, Sherlock) use the same fixed tiles the Clue Scroll plugin itself uses for those NPCs.
 */
final class ClueTargets
{
	private static final Logger log = LoggerFactory.getLogger(ClueTargets.class);

	// Same tiles the Clue Scroll plugin uses for these NPC-only clue steps.
	private static final WorldPoint FALO_THE_BARD = new WorldPoint(2689, 3550, 0);
	private static final WorldPoint CHARLIE_THE_TRAMP = new WorldPoint(3209, 3390, 0);
	private static final WorldPoint SHERLOCK = new WorldPoint(2733, 3415, 0);

	private ClueTargets()
	{
	}

	/**
	 * @param maxHotColdCandidates a hot/cold clue with more remaining dig spots than this yields no targets yet
	 * @return the destinations for the clue; empty when none are known (yet)
	 */
	static List<WorldPoint> resolve(ClueScroll clue, ClueScrollPlugin plugin, int maxHotColdCandidates)
	{
		Set<WorldPoint> points = new LinkedHashSet<>();

		try
		{
			if (clue instanceof LocationsClueScroll)
			{
				// three-step cryptic (the steps still to do) and hot/cold (remaining dig spots)
				add(points, ((LocationsClueScroll) clue).getLocations(plugin));
			}
			else if (clue instanceof CoordinateClue)
			{
				// getLocations() would also return the mirror-realm tile; the normal one is what we want
				add(points, ((CoordinateClue) clue).getLocation(plugin));
			}
			else if (clue instanceof LocationClueScroll)
			{
				// beginner map, cipher, emote, fairy ring, music
				add(points, ((LocationClueScroll) clue).getLocations(plugin));
			}
			else if (clue instanceof CrypticClue)
			{
				add(points, ((CrypticClue) clue).getLocation(plugin));
			}
			else if (clue instanceof AnagramClue)
			{
				add(points, ((AnagramClue) clue).getLocation(plugin));
			}
			else if (clue instanceof MapClue)
			{
				add(points, ((MapClue) clue).getLocation(plugin));
			}
			else if (clue instanceof FaloTheBardClue)
			{
				points.add(FALO_THE_BARD);
			}
			else if (clue instanceof SkillChallengeClue)
			{
				String[] npcs = ((NpcClueScroll) clue).getNpcs(plugin);
				if (npcs != null)
				{
					for (String npc : npcs)
					{
						if (npc == null)
						{
							continue;
						}
						if (npc.contains("Charlie"))
						{
							points.add(CHARLIE_THE_TRAMP);
						}
						else if (npc.contains("Sherlock"))
						{
							points.add(SHERLOCK);
						}
					}
				}
			}
		}
		catch (RuntimeException ex)
		{
			// a clue's location provider can fail when the game state isn't ready; try again next tick
			log.debug("Could not resolve clue location", ex);
			return Collections.emptyList();
		}

		if (clue instanceof HotColdClue && points.size() > maxHotColdCandidates)
		{
			return Collections.emptyList();
		}

		return new ArrayList<>(points);
	}

	/** Short human-readable name of the clue type, for the overlay. */
	static String describe(ClueScroll clue)
	{
		if (clue instanceof ThreeStepCrypticClue)
		{
			return "Three-step cryptic";
		}
		if (clue instanceof HotColdClue)
		{
			return "Hot/cold";
		}
		if (clue instanceof CoordinateClue)
		{
			return "Coordinate";
		}
		if (clue instanceof CrypticClue)
		{
			return "Cryptic";
		}
		if (clue instanceof AnagramClue)
		{
			return "Anagram";
		}
		if (clue instanceof CipherClue)
		{
			return "Cipher";
		}
		if (clue instanceof EmoteClue)
		{
			return "Emote";
		}
		if (clue instanceof FairyRingClue)
		{
			return "Fairy ring";
		}
		if (clue instanceof MusicClue)
		{
			return "Music";
		}
		if (clue instanceof MapClue)
		{
			return "Map";
		}
		if (clue instanceof FaloTheBardClue)
		{
			return "Falo the Bard";
		}
		if (clue instanceof SkillChallengeClue)
		{
			return "Skill challenge";
		}
		return "Clue";
	}

	private static void add(Set<WorldPoint> points, WorldPoint... candidates)
	{
		if (candidates == null)
		{
			return;
		}
		for (WorldPoint point : candidates)
		{
			if (point != null)
			{
				points.add(point);
			}
		}
	}
}
