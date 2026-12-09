package com.cluepath;

/**
 * Tri-state used for Shortest Path display options: leave the user's own Shortest Path setting alone,
 * or force it on/off while a clue path is shown.
 */
public enum Toggle
{
	INHERIT("Default", null),
	ON("On", Boolean.TRUE),
	OFF("Off", Boolean.FALSE);

	private final String label;
	private final Boolean value;

	Toggle(String label, Boolean value)
	{
		this.label = label;
		this.value = value;
	}

	/** @return the override to send, or null to send nothing. */
	Boolean value()
	{
		return value;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
