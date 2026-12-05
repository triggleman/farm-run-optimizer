package com.herbrunhelper;

/** How the "Now / next" step box is shown. */
public enum NowNextStyle
{
	SMALL("Small box"),
	FARM_RUNS_BOX("Inside the Farm runs box"),
	LARGE("Large box");

	private final String label;

	NowNextStyle(String label)
	{
		this.label = label;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
