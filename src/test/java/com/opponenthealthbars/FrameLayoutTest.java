package com.opponenthealthbars;

import static org.junit.Assert.assertEquals;
import java.awt.Dimension;
import java.awt.Point;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class FrameLayoutTest
{
	private static final FrameLayout.SlotSpec PLAIN = FrameLayout.SlotSpec.FULL_WIDTH;

	@Test
	public void singleBarFrameIsTheBar()
	{
		assertEquals(new Dimension(200, 20), FrameLayout.frameSize(200, 20, 2, Collections.singletonList(PLAIN)));
	}

	@Test
	public void multiFrameIncludesSpacing()
	{
		assertEquals(new Dimension(200, 4 * 20 + 3 * 2), FrameLayout.frameSize(200, 20, 2, Collections.nCopies(4, PLAIN)));
	}

	@Test
	public void unitRoundTripsFrameSize()
	{
		for (int slots = 1; slots <= 10; slots++)
		{
			List<FrameLayout.SlotSpec> specs = Collections.nCopies(slots, PLAIN);
			for (int unit = FrameLayout.MIN_BAR_HEIGHT; unit <= 60; unit++)
			{
				Dimension frame = FrameLayout.frameSize(200, unit, 3, specs);
				assertEquals(unit, FrameLayout.unitHeight(frame.height, 3, specs));
			}
		}
	}

	@Test
	public void weightsKeepRatiosWhenResizing()
	{
		// Boss at 2x and a minion at 1x: shrinking the frame keeps the boss twice as tall
		List<FrameLayout.SlotSpec> specs = Arrays.asList(
			new FrameLayout.SlotSpec(100, 2, 0, 0),
			new FrameLayout.SlotSpec(70, 1, 0, 0));
		assertEquals(20 * 2 + 20 + 2, FrameLayout.frameSize(200, 20, 2, specs).height);

		int unit = FrameLayout.unitHeight(32, 2, specs);
		assertEquals(10, unit);
		assertEquals(20, FrameLayout.barHeight(unit, 2));
		assertEquals(10, FrameLayout.barHeight(unit, 1));
	}

	@Test
	public void textRowsAreFixedHeight()
	{
		List<FrameLayout.SlotSpec> specs = Collections.singletonList(new FrameLayout.SlotSpec(100, 1, 12, 18));
		assertEquals(12 + 20 + 18, FrameLayout.frameSize(200, 20, 2, specs).height);
		// Dragging taller only grows the bar, not the text rows
		assertEquals(30, FrameLayout.unitHeight(12 + 30 + 18, 2, specs));
	}

	@Test
	public void barsWrapOntoRows()
	{
		assertEquals(1, FrameLayout.barsPerRow(1, 4, false));
		assertEquals(2, FrameLayout.barsPerRow(2, 4, false));
		assertEquals(2, FrameLayout.barsPerRow(2, 4, true));
		assertEquals(2, FrameLayout.rows(4, 2));
		assertEquals(2, FrameLayout.rows(4, 3));
		assertEquals(4, FrameLayout.rows(4, 1));
		// No empty columns when a row has room for more bars than there can be
		assertEquals(1, FrameLayout.barsPerRow(10, 1, false));
		assertEquals(4, FrameLayout.barsPerRow(10, 4, false));
		assertEquals(1, FrameLayout.rows(4, 4));
		// Automatic: lying bars stack, upright bars share one row
		assertEquals(1, FrameLayout.barsPerRow(0, 4, false));
		assertEquals(4, FrameLayout.barsPerRow(0, 4, true));

		assertEquals(2, FrameLayout.barsInRow(1, 3, 2));
		assertEquals(1, FrameLayout.barsInRow(2, 3, 2));
	}

	@Test
	public void cellsFillRowByRow()
	{
		// Lying bars, 2 per row: the third starts the second slot down
		assertEquals(new Point(1, 0), FrameLayout.cell(1, 2, 2, false, false));
		assertEquals(new Point(0, 1), FrameLayout.cell(2, 2, 2, false, false));

		// Upright, turned a quarter left: the last column is the top row on screen, and slots run left to right
		assertEquals(new Point(1, 0), FrameLayout.cell(0, 2, 2, true, false));
		assertEquals(new Point(1, 1), FrameLayout.cell(1, 2, 2, true, false));
		assertEquals(new Point(0, 0), FrameLayout.cell(2, 2, 2, true, false));
		// New rows above: the first row is at the bottom
		assertEquals(new Point(0, 0), FrameLayout.cell(0, 2, 2, true, true));
		assertEquals(new Point(1, 0), FrameLayout.cell(2, 2, 2, true, true));

		// Automatic upright: one row
		assertEquals(new Point(0, 3), FrameLayout.cell(3, 4, 1, true, false));
	}

	@Test
	public void barWidthRoundTripsRowWidth()
	{
		for (int columns = 1; columns <= 10; columns++)
		{
			for (int width = FrameLayout.MIN_BAR_WIDTH; width <= FrameLayout.MAX_BAR_WIDTH; width += 37)
			{
				int frame = FrameLayout.rowWidth(width, columns, 3);
				assertEquals(width, FrameLayout.columnWidth(frame, columns, 3));
				assertEquals(width, FrameLayout.fittedBarWidth(frame, columns, 3));
			}
		}
		assertEquals(FrameLayout.MIN_BAR_WIDTH, FrameLayout.fittedBarWidth(50, 4, 2));
	}

	@Test
	public void barsStopAtMinimumHeight()
	{
		assertEquals(FrameLayout.MIN_BAR_HEIGHT, FrameLayout.unitHeight(5, 2, Collections.nCopies(4, PLAIN)));
		assertEquals(FrameLayout.MIN_BAR_HEIGHT, FrameLayout.barHeight(4, 0.25));
	}
}
