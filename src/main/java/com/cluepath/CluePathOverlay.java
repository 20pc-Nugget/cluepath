package com.cluepath;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.List;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

/** Small route summary: the clue type and the teleports/transports Shortest Path chose. */
class CluePathOverlay extends OverlayPanel
{
	private static final int MAX_STEPS = 6;

	private final CluePathPlugin plugin;
	private final CluePathConfig config;

	@Inject
	private CluePathOverlay(CluePathPlugin plugin, CluePathConfig config)
	{
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.TOP_LEFT);
		panelComponent.setPreferredSize(new Dimension(190, 0));
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.showSummary() || !plugin.isPathShown())
		{
			return null;
		}

		panelComponent.getChildren().add(TitleComponent.builder()
			.text("Clue Path")
			.build());
		panelComponent.getChildren().add(LineComponent.builder()
			.left(plugin.getClueLabel())
			.build());

		List<String> steps = plugin.getSteps();
		if (steps == null)
		{
			panelComponent.getChildren().add(LineComponent.builder()
				.left("Calculating...")
				.build());
		}
		else if (steps.isEmpty())
		{
			panelComponent.getChildren().add(LineComponent.builder()
				.left("Walk (no transports)")
				.build());
		}
		else
		{
			int shown = Math.min(steps.size(), MAX_STEPS);
			for (int i = 0; i < shown; i++)
			{
				panelComponent.getChildren().add(LineComponent.builder()
					.left((i + 1) + ". " + steps.get(i))
					.build());
			}
			if (steps.size() > shown)
			{
				panelComponent.getChildren().add(LineComponent.builder()
					.left("+" + (steps.size() - shown) + " more")
					.build());
			}
		}

		return super.render(graphics);
	}
}
