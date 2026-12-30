package com.squiddyg.gelimittimer;

import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.GrandExchangeOffer;
import net.runelite.api.GrandExchangeOfferState;
import net.runelite.api.WorldType;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.events.WidgetLoaded;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.RuneScapeProfileChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDependency;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.grandexchange.GrandExchangePlugin;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
	name = "GE Limit Timer",
	description = "Shows estimated buy-limit reset timers on GE offers",
	tags = {"ge", "grand exchange", "buy limit", "timer", "offers"}
)
@PluginDependency(GrandExchangePlugin.class)
public class GeLimitTimerPlugin extends Plugin
{
	@Inject private Client client;
	@Inject private ConfigManager configManager;
	@Inject private ClientThread clientThread;
	@Inject private OverlayManager overlayManager;

	private GeLimitTimerOverlay overlay;
	private String loadedProfile;
	private Map<Integer, Instant> resets = Collections.emptyMap();
	private int clickedSlot = -1;
	private boolean running;

	@Override
	protected void startUp()
	{
		running = true;
		overlay = new GeLimitTimerOverlay(client, this);
		overlayManager.add(overlay);
		clientThread.invokeLater(this::refresh);
	}

	@Override
	protected void shutDown()
	{
		running = false;
		clear();
		if (overlay != null) { overlayManager.remove(overlay); }
	}

	@Subscribe
	public void onGameTick(GameTick event) { refresh(); }

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if ("grandexchange".equals(event.getGroup()) && event.getKey() != null && event.getKey().startsWith("buylimit."))
		{
			clientThread.invokeLater(this::refresh);
		}
	}

	@Subscribe
	public void onRuneScapeProfileChanged(RuneScapeProfileChanged event)
	{
		clear();
		clientThread.invokeLater(this::refresh);
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGIN_SCREEN || event.getGameState() == GameState.LOGGING_IN)
		{
			clear();
		}
	}

	@Subscribe
	public void onWidgetLoaded(WidgetLoaded event)
	{
		if (event.getGroupId() == (InterfaceID.GeOffers.UNIVERSE >>> 16)) { clickedSlot = -1; }
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked event)
	{
		int slot = slotFromWidget(event.getParam1());
		if (slot >= 0) { clickedSlot = slot; }
	}

	static int slotFromWidget(int widgetId)
	{
		int slot = widgetId - InterfaceID.GeOffers.INDEX_0;
		return slot >= 0 && slot < 8 ? slot : -1;
	}

	int selectedSlot()
	{
		if (clickedSlot >= 0) { return clickedSlot; }
		int slot = client.getVarbitValue(VarbitID.GE_SELECTEDSLOT) - 1;
		return slot >= 0 && slot < 8 ? slot : -1;
	}

	static boolean isBuy(GrandExchangeOffer offer)
	{
		if (offer == null || offer.getItemId() <= 0) { return false; }
		GrandExchangeOfferState state = offer.getState();
		return state == GrandExchangeOfferState.BUYING || state == GrandExchangeOfferState.BOUGHT
			|| state == GrandExchangeOfferState.CANCELLED_BUY;
	}

	boolean available()
	{
		return running && client.getGameState() == GameState.LOGGED_IN && loadedProfile != null
			&& Objects.equals(loadedProfile, configManager.getRSProfileKey()) && ordinaryWorld();
	}

	Instant resetFor(int itemId) { return resets.get(itemId); }

	private boolean ordinaryWorld()
	{
		// RuneLite's stock timestamps do not distinguish separate temporary economies.
		return Collections.disjoint(client.getWorldType(), java.util.EnumSet.of(WorldType.HARDCORE_MAIN,
			WorldType.DEADMAN, WorldType.SEASONAL, WorldType.BETA_WORLD, WorldType.TOURNAMENT_WORLD,
			WorldType.QUEST_SPEEDRUNNING, WorldType.FRESH_START_WORLD));
	}

	private void clear()
	{
		loadedProfile = null;
		resets = Collections.emptyMap();
		clickedSlot = -1;
	}

	private void refresh()
	{
		if (!running || client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		String profile = configManager.getRSProfileKey();
		if (profile == null) { clear(); return; }
		Map<Integer, Instant> updated = new HashMap<>();
		GrandExchangeOffer[] offers = client.getGrandExchangeOffers();
		if (offers == null) { clear(); return; }
		for (GrandExchangeOffer offer : offers)
		{
			if (!isBuy(offer)) { continue; }
			int item = offer.getItemId();
			try
			{
				Instant reset = configManager.getRSProfileConfiguration("grandexchange", "buylimit." + item, Instant.class);
				if (reset != null) { updated.put(item, reset); }
			}
			catch (RuntimeException ignored)
			{
				// A missing or damaged record must not become a guessed four-hour timer.
			}
		}
		resets = updated;
		loadedProfile = profile;
	}
}
