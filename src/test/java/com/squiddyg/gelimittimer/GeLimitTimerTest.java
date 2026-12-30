package com.squiddyg.gelimittimer;

import java.awt.Rectangle;
import java.lang.reflect.Proxy;
import net.runelite.api.GrandExchangeOffer;
import net.runelite.api.GrandExchangeOfferState;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetType;
import org.junit.Test;
import static org.junit.Assert.*;

public class GeLimitTimerTest
{
	@Test
	public void acceptsActiveCompletedAndCancelledBuysButNotSellsOrEmptySlots()
	{
		assertTrue(GeLimitTimerPlugin.isBuy(offer(GrandExchangeOfferState.BUYING, 123)));
		assertTrue(GeLimitTimerPlugin.isBuy(offer(GrandExchangeOfferState.BOUGHT, 123)));
		assertTrue(GeLimitTimerPlugin.isBuy(offer(GrandExchangeOfferState.CANCELLED_BUY, 123)));
		assertFalse(GeLimitTimerPlugin.isBuy(offer(GrandExchangeOfferState.SELLING, 123)));
		assertFalse(GeLimitTimerPlugin.isBuy(offer(GrandExchangeOfferState.SOLD, 123)));
		assertFalse(GeLimitTimerPlugin.isBuy(offer(GrandExchangeOfferState.EMPTY, 0)));
		assertFalse(GeLimitTimerPlugin.isBuy(null));
	}

	@Test
	public void resolvesOnlyRealOfferTileClicks()
	{
		assertEquals(0, GeLimitTimerPlugin.slotFromWidget(InterfaceID.GeOffers.INDEX_0));
		assertEquals(7, GeLimitTimerPlugin.slotFromWidget(InterfaceID.GeOffers.INDEX_7));
		assertEquals(-1, GeLimitTimerPlugin.slotFromWidget(InterfaceID.GeOffers.DETAILS));
		assertEquals(-1, GeLimitTimerPlugin.slotFromWidget(InterfaceID.GeOffers.SETUP));
		assertEquals(-1, GeLimitTimerPlugin.slotFromWidget((12 << 16) | 7));
	}

	@Test
	public void anchorsToTheLiveProgressBarBounds()
	{
		Rectangle tileBounds = new Rectangle(100, 200, 150, 110);
		Rectangle barBounds = new Rectangle(105, 275, 140, 13);
		Widget bar = widget(barBounds, WidgetType.RECTANGLE, false);
		Widget hidden = widget(new Rectangle(105, 280, 140, 13), WidgetType.RECTANGLE, true);
		Widget tile = widget(tileBounds, WidgetType.LAYER, false, hidden, bar);
		assertEquals(barBounds, GeLimitTimerOverlay.progressArea(tile));
	}

	@Test
	public void fallbackPlacementStaysInsideTheOfferTile()
	{
		Rectangle bounds = new Rectangle(100, 200, 150, 110);
		Rectangle area = GeLimitTimerOverlay.progressArea(widget(bounds, WidgetType.LAYER, false));
		assertTrue(bounds.contains(area));
		assertTrue(area.width >= 100);
	}

	private GrandExchangeOffer offer(GrandExchangeOfferState state, int item)
	{
		return (GrandExchangeOffer) Proxy.newProxyInstance(GrandExchangeOffer.class.getClassLoader(),
			new Class<?>[]{GrandExchangeOffer.class}, (proxy, method, args) ->
			{
				if (method.getName().equals("getState")) { return state; }
				if (method.getName().equals("getItemId")) { return item; }
				throw new AssertionError("Unexpected offer read: " + method.getName());
			});
	}

	private Widget widget(Rectangle bounds, int type, boolean hidden, Widget... children)
	{
		return (Widget) Proxy.newProxyInstance(Widget.class.getClassLoader(), new Class<?>[]{Widget.class},
			(proxy, method, args) ->
			{
				switch (method.getName())
				{
					case "getBounds": return bounds;
					case "getType": return type;
					case "isHidden": return hidden;
					case "getDynamicChildren": return children;
					default: throw new AssertionError("Unexpected widget read: " + method.getName());
				}
			});
	}
}
