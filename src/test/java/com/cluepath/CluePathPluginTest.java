package com.cluepath;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

/** Development launcher: run with the Gradle "run" task to start RuneLite with this plugin loaded. */
public class CluePathPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(CluePathPlugin.class);
		RuneLite.main(args);
	}
}
