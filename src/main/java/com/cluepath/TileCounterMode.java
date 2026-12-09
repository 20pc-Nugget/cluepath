package com.cluepath;

public enum TileCounterMode
{
	INHERIT("Default", null),
	DISABLED("Disabled", "Disabled"),
	TRAVELLED("Travelled", "Travelled"),
	REMAINING("Remaining", "Remaining");

	private final String label;
	private final String spValue;

	TileCounterMode(String label, String spValue)
	{
		this.label = label;
		this.spValue = spValue;
	}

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
