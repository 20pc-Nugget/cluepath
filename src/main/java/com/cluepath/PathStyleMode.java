package com.cluepath;

public enum PathStyleMode
{
	INHERIT("Default", null),
	TILES("Tiles", "Tiles"),
	LINES("Lines", "Lines");

	private final String label;
	private final String spValue;

	PathStyleMode(String label, String spValue)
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
