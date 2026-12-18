package com.opponenthealthbars;

import java.awt.Dimension;
import java.awt.Point;
import java.util.List;
import lombok.Value;

/**
 * Size math for the bars' frame.
 * <p>
 * A frame reserves a list of slots stacked with fixed spacing. Each slot holds one bar, or a row of bars of equal width
 * side by side, plus optional text lines above and below. A bar's height is the unit height times the bar's weight, so resizing the frame
 * changes the unit and every bar scales together. Text rows have a fixed height from their text size.
 */
final class FrameLayout
{
	static final int MIN_BAR_HEIGHT = 4;
	static final int MAX_BAR_HEIGHT = 100;
	static final int MIN_BAR_WIDTH = 40;
	static final int MAX_BAR_WIDTH = 1000;

	private FrameLayout()
	{
	}

	/**
	 * What one slot needs: its bar's relative size and whether it has text above or below.
	 */
	@Value
	static class SlotSpec
	{
		static final SlotSpec FULL_WIDTH = new SlotSpec(100, 1, 0, 0);

		int widthPercent;
		double weight;
		/** Height of the text row above the bar, 0 for none. */
		int textAbove;
		/** Height of the text row below the bar, 0 for none. */
		int textBelow;
	}

	static int barHeight(int unitHeight, double weight)
	{
		return Math.max(MIN_BAR_HEIGHT, (int) Math.round(unitHeight * weight));
	}

	static int barWidth(int frameWidth, int widthPercent)
	{
		return Math.max(1, (int) Math.round(frameWidth * widthPercent / 100.0));
	}

	static int slotHeight(SlotSpec slot, int unitHeight)
	{
		return slot.getTextAbove() + barHeight(unitHeight, slot.getWeight()) + slot.getTextBelow();
	}

	static Dimension frameSize(int width, int unitHeight, int spacing, List<SlotSpec> slots)
	{
		int height = 0;
		for (SlotSpec slot : slots)
		{
			height += slotHeight(slot, unitHeight);
		}
		height += spacing * Math.max(0, slots.size() - 1);
		return new Dimension(width, Math.max(MIN_BAR_HEIGHT, height));
	}

	/**
	 * @return the unit height that best fills a frame of the given height
	 */
	static int unitHeight(int frameHeight, int spacing, List<SlotSpec> slots)
	{
		if (slots.isEmpty())
		{
			return clamp(frameHeight, MIN_BAR_HEIGHT, MAX_BAR_HEIGHT);
		}

		int fixed = spacing * (slots.size() - 1);
		double weights = 0;
		for (SlotSpec slot : slots)
		{
			fixed += slot.getTextAbove() + slot.getTextBelow();
			weights += slot.getWeight();
		}
		int unit = (int) Math.round((frameHeight - fixed) / Math.max(0.01, weights));
		return clamp(unit, MIN_BAR_HEIGHT, MAX_BAR_HEIGHT);
	}

	/**
	 * @param setting the Bars per row setting; 0 for automatic: lying bars stack, upright bars all share one row
	 * @return how many bars sit side by side when this many have room, never more than there are
	 */
	static int barsPerRow(int setting, int bars, boolean vertical)
	{
		if (setting <= 0)
		{
			return vertical ? Math.max(1, bars) : 1;
		}
		return Math.max(1, Math.min(setting, bars));
	}

	static int rows(int bars, int perRow)
	{
		return (bars + perRow - 1) / perRow;
	}

	/**
	 * Where a bar goes in the horizontal frame, which a vertical layout then turns a quarter left: the frame's slots
	 * run left to right on screen, and its columns bottom to top.
	 *
	 * @param rows how many rows the frame has room for
	 * @param up whether new rows go above, and new upright bars on the left
	 * @return the bar's column (x) and slot (y)
	 */
	static Point cell(int index, int perRow, int rows, boolean vertical, boolean up)
	{
		int inRow = index % perRow;
		int row = index / perRow;
		if (!vertical)
		{
			return new Point(inRow, row);
		}
		return new Point(up ? row : rows - 1 - row, inRow);
	}

	/**
	 * @return how many bars are in the same row as this one
	 */
	static int barsInRow(int index, int bars, int perRow)
	{
		return Math.min(perRow, bars - index / perRow * perRow);
	}

	/**
	 * @return the width of this many bars side by side
	 */
	static int rowWidth(int barWidth, int columns, int spacing)
	{
		return barWidth * columns + spacing * (columns - 1);
	}

	/**
	 * @return the width of each bar in a frame, however narrow
	 */
	static int columnWidth(int frameWidth, int columns, int spacing)
	{
		return Math.max(1, (frameWidth - spacing * (columns - 1)) / columns);
	}

	/**
	 * @return the bar width that best fills a frame of the given width, within the limits
	 */
	static int fittedBarWidth(int frameWidth, int columns, int spacing)
	{
		return clamp((int) Math.round((frameWidth - spacing * (columns - 1)) / (double) columns), MIN_BAR_WIDTH,
			MAX_BAR_WIDTH);
	}

	private static int clamp(int value, int min, int max)
	{
		return Math.max(min, Math.min(max, value));
	}
}
