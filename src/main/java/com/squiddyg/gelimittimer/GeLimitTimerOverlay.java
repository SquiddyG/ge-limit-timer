package com.squiddyg.gelimittimer;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.time.Instant;
import net.runelite.api.Client;
import net.runelite.api.GrandExchangeOffer;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetType;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

final class GeLimitTimerOverlay extends Overlay
{
	private static final int[] TILES = {InterfaceID.GeOffers.INDEX_0, InterfaceID.GeOffers.INDEX_1,
		InterfaceID.GeOffers.INDEX_2, InterfaceID.GeOffers.INDEX_3, InterfaceID.GeOffers.INDEX_4,
		InterfaceID.GeOffers.INDEX_5, InterfaceID.GeOffers.INDEX_6, InterfaceID.GeOffers.INDEX_7};
	private final Client client;
	private final GeLimitTimerPlugin plugin;

	GeLimitTimerOverlay(Client client, GeLimitTimerPlugin plugin)
	{
		this.client = client;
		this.plugin = plugin;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.MANUAL);
		drawAfterInterface(InterfaceID.GeOffers.UNIVERSE >>> 16);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!plugin.available()) { return null; }
		GrandExchangeOffer[] offers = client.getGrandExchangeOffers();
		if (offers == null) { return null; }
		Instant now = Instant.now();
		graphics.setFont(FontManager.getRunescapeSmallFont());
		Widget index = client.getWidget(InterfaceID.GeOffers.INDEX);
		if (visible(index))
		{
			for (int slot = 0; slot < Math.min(offers.length, TILES.length); slot++)
			{
				Widget tile = client.getWidget(TILES[slot]);
				if (!GeLimitTimerPlugin.isBuy(offers[slot]) || !visible(tile)) { continue; }
				String label = LimitTimerText.format(plugin.resetFor(offers[slot].getItemId()), now, true);
				drawLabel(graphics, progressArea(tile), label);
			}
		}
		Widget details = client.getWidget(InterfaceID.GeOffers.DETAILS);
		Widget description = client.getWidget(InterfaceID.GeOffers.DETAILS_DESC);
		int slot = plugin.selectedSlot();
		if (visible(details) && visible(description) && slot >= 0 && slot < offers.length
			&& GeLimitTimerPlugin.isBuy(offers[slot]))
		{
			Rectangle bounds = description.getBounds();
			Rectangle area = new Rectangle(bounds.x, bounds.y + Math.max(0, bounds.height - 16), bounds.width, 16);
			String label = LimitTimerText.format(plugin.resetFor(offers[slot].getItemId()), now, false);
			drawLabel(graphics, area, label);
		}
		return null;
	}

	private static boolean visible(Widget widget) { return widget != null && !widget.isHidden(); }

	static Rectangle progressArea(Widget tile)
	{
		Rectangle bounds = tile.getBounds();
		Widget[] children = tile.getDynamicChildren();
		if (children != null)
		{
			for (Widget child : children)
			{
				if (!visible(child) || child.getType() != WidgetType.RECTANGLE) { continue; }
				Rectangle area = child.getBounds();
				if (area.height >= 10 && area.height <= 16 && area.width >= bounds.width * 0.65
					&& area.y > bounds.y + bounds.height * 0.45)
				{
					return area;
				}
			}
		}
		return new Rectangle(bounds.x + 5, bounds.y + Math.max(0, Math.min(75, bounds.height - 18)),
			Math.max(0, bounds.width - 10), 14);
	}

	static void drawLabel(Graphics2D graphics, Rectangle area, String label)
	{
		if (label == null || area.width <= 0 || area.height <= 0) { return; }
		FontMetrics metrics = graphics.getFontMetrics();
		if (metrics.stringWidth(label) > area.width) { return; }
		int x = area.x + (area.width - metrics.stringWidth(label)) / 2;
		int y = area.y + (area.height - metrics.getHeight()) / 2 + metrics.getAscent();
		graphics.setColor(Color.BLACK);
		graphics.drawString(label, x + 1, y + 1);
		graphics.setColor(new Color(255, 220, 100));
		graphics.drawString(label, x, y);
	}
}
