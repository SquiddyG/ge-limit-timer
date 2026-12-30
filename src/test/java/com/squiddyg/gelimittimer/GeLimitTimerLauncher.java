package com.squiddyg.gelimittimer;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class GeLimitTimerLauncher
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(GeLimitTimerPlugin.class);
		RuneLite.main(args);
	}
}
