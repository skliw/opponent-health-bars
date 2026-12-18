package com.opponenthealthbars;

import static org.junit.Assert.assertEquals;
import java.awt.Font;
import net.runelite.client.ui.FontManager;
import org.junit.Test;

public class BarFontTest
{
	private static Font font(BarFont font)
	{
		return BarTextPainter.font(BarAppearance.builder().font(font).build(), 16);
	}

	@Test
	public void eachFontMatchesRuneLites()
	{
		// Regular first: bold shares its name, so it must not be handed the regular font from the cache
		assertEquals(FontManager.getRunescapeFont(), font(BarFont.RUNESCAPE));
		assertEquals(FontManager.getRunescapeBoldFont(), font(BarFont.RUNESCAPE_BOLD));
		assertEquals(FontManager.getRunescapeSmallFont(), font(BarFont.RUNESCAPE_SMALL));
	}
}
