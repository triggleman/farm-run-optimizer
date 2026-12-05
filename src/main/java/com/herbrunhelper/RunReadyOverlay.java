package com.herbrunhelper;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.List;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.ComponentConstants;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

/** A small on-screen box: which runs are ready, diseased patches and your farming contract. */
class RunReadyOverlay extends OverlayPanel
{
	static final class Line
	{
		final String left;
		final String right;
		final Color color;

		Line(String left, String right, Color color)
		{
			this.left = left;
			this.right = right;
			this.color = color;
		}
	}

	private final HerbRunPlugin plugin;
	private final Client client;

	@Inject
	RunReadyOverlay(HerbRunPlugin plugin, Client client)
	{
		this.plugin = plugin;
		this.client = client;
		setPosition(OverlayPosition.TOP_LEFT);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		List<Line> lines = plugin.getReadyLines();
		// "Now / next" folded in here when that style is picked (hidden while banking).
		boolean step = plugin.showNowNext() && plugin.nowNextStyle() == NowNextStyle.FARM_RUNS_BOX
			&& plugin.getNowText() != null && !NowNextOverlay.bankOpen(client);
		boolean ready = plugin.showReadyOverlay() && !lines.isEmpty();
		if (!step && !ready)
		{
			return null;
		}
		panelComponent.getChildren().add(TitleComponent.builder().text("Farm runs").color(new Color(255, 200, 60)).build());
		if (step)
		{
			NowNextOverlay.addSmallLines(plugin, panelComponent.getChildren());
			panelComponent.setPreferredSize(new Dimension(190, 0));
		}
		else
		{
			panelComponent.setPreferredSize(new Dimension(ComponentConstants.STANDARD_WIDTH, 0));
		}
		if (!ready)
		{
			return super.render(graphics);
		}
		for (Line l : lines)
		{
			panelComponent.getChildren().add(LineComponent.builder()
				.left(l.left).right(l.right).rightColor(l.color).build());
		}
		return super.render(graphics);
	}
}
