package com.spotfinder.ui;

import com.spotfinder.data.AccountSnapshot;
import com.spotfinder.data.ResourceType;
import com.spotfinder.data.SpotCatalog;
import com.spotfinder.overlay.SpotRouteManager;
import com.spotfinder.ranking.AccountMode;
import com.spotfinder.ranking.EvaluatedSpot;
import com.spotfinder.ranking.RankOptions;
import com.spotfinder.ranking.SpotRanker;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import net.runelite.client.ui.DynamicGridLayout;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SpotCardLayoutTest
{
	private static final int SIDEBAR_INNER_WIDTH = 209;

	@Test
	public void cardsStackFromTopWithoutCollapsedTextOrLayoutOscillation() throws Exception
	{
		SwingUtilities.invokeAndWait(() -> {
			RankOptions allSpots = RankOptions.builder().includeWilderness(true).build();
			for (ResourceType resource : new ResourceType[]{
				ResourceType.FURNACE,
				ResourceType.ANVIL,
				ResourceType.COOKING_RANGE,
				ResourceType.SPINNING_WHEEL,
				ResourceType.YEW_TREE,
				ResourceType.RUNITE_ORE,
				ResourceType.ROOFTOP_COURSES
			})
			{
				List<EvaluatedSpot> ranked = SpotRanker.rank(
					SpotCatalog.getSpotsForResource(resource),
					AccountSnapshot.LOGGED_OUT,
					allSpots
				);

				JPanel spotList = new JPanel(new DynamicGridLayout(0, 1, 0, 6));
				int rank = 1;
				for (EvaluatedSpot evaluated : ranked)
				{
					spotList.add(new SpotCardPanel(
						rank++,
						evaluated,
						false,
						false,
						SpotRouteManager.RouteDestination.SPOT,
						AccountMode.MAIN,
						false,
						(s, d) -> {},
						() -> {},
						id -> {}
					));
				}

				ViewportPanel viewport = new ViewportPanel();
				viewport.setLayout(new BorderLayout());
				viewport.add(spotList, BorderLayout.NORTH);

				JScrollPane scroll = new JScrollPane(viewport);
				scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
				scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
				scroll.setSize(SIDEBAR_INNER_WIDTH, 740);

				Dimension settledListSize = null;
				Rectangle settledFirstBounds = null;
				for (int pass = 1; pass <= 6; pass++)
				{
					layoutTree(scroll);
					if (pass >= 4)
					{
						assertEquals("Layout oscillated on " + resource, settledListSize, spotList.getSize());
						assertEquals("First card shifted on " + resource, settledFirstBounds, spotList.getComponent(0).getBounds());
					}
					settledListSize = spotList.getSize();
					settledFirstBounds = spotList.getComponent(0).getBounds();
				}

				assertEquals("First card must start at y=0 for " + resource, 0, spotList.getComponent(0).getY());
				assertTrue("Spot list preferred width must fit sidebar for " + resource,
					spotList.getPreferredSize().width <= SIDEBAR_INNER_WIDTH);

				for (int i = 0; i < spotList.getComponentCount(); i++)
				{
					Container card = (Container) spotList.getComponent(i);
					assertTrue("Card preferred width must fit sidebar for " + resource,
						card.getPreferredSize().width <= SIDEBAR_INNER_WIDTH);
					List<JTextArea> areas = new ArrayList<>();
					collectTextAreas(card, areas);
					assertTrue("Card must contain wrapped text areas for " + resource, areas.size() >= 3);
					for (JTextArea area : areas)
					{
						assertTrue("Wrapped text height collapsed on " + resource + ": " + area.getText(), area.getHeight() > 0);
						assertTrue("Wrapped text width collapsed on " + resource + ": " + area.getText(), area.getWidth() >= 80);
					}
				}
			}
		});
	}

	private static void layoutTree(Container root)
	{
		root.doLayout();
		for (Component child : root.getComponents())
		{
			if (child instanceof Container)
			{
				layoutTree((Container) child);
			}
		}
	}

	private static void collectTextAreas(Container container, List<JTextArea> out)
	{
		for (Component child : container.getComponents())
		{
			if (child instanceof JTextArea)
			{
				out.add((JTextArea) child);
			}
			else if (child instanceof Container)
			{
				collectTextAreas((Container) child, out);
			}
		}
	}

	private static final class ViewportPanel extends JPanel implements Scrollable
	{
		@Override
		public Dimension getPreferredScrollableViewportSize()
		{
			return getPreferredSize();
		}

		@Override
		public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction)
		{
			return 16;
		}

		@Override
		public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction)
		{
			return Math.max(visibleRect.height - 16, 16);
		}

		@Override
		public boolean getScrollableTracksViewportWidth()
		{
			return true;
		}

		@Override
		public boolean getScrollableTracksViewportHeight()
		{
			return false;
		}
	}
}
