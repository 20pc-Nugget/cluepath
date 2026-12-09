package com.cluepath;

/**
 * Which teleportation items Shortest Path may use for clue paths. The {@code spValue} strings are the option
 * names exactly as Shortest Path's settings panel shows them (its cross-plugin API accepts those names).
 */
public enum TeleportMode
{
	SHORTEST_PATH_SETTING("Default", null),
	INVENTORY("Inventory", "Inventory"),
	INVENTORY_AND_BANK("Inv + bank", "Inventory and Bank"),
	INVENTORY_AND_BANK_PERM("No tablets", "Inventory and Bank (perm)"),
	INVENTORY_ALL_BANK_PERM("No bank tabs", "Inventory (all) and Bank (perm)");

	private final String label;
	private final String spValue;

	TeleportMode(String label, String spValue)
	{
		this.label = label;
		this.spValue = spValue;
	}

	/** @return the Shortest Path option name to send, or null to leave the user's setting alone. */
	String spValue()
	{
		return spValue;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
