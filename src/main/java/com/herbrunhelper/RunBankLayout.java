package com.herbrunhelper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.runelite.api.Client;
import net.runelite.api.ScriptID;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.SpriteID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.plugins.banktags.BankTagsPlugin;

/**
 * Spaces out the items while the bank shows the Farm run tag: 7 wider columns instead of the bank's
 * 8, and taller rows so the "15 noted" / "3 unnoted" label under each item has room, and the bank's tab
 * divider lines and headings hidden. Only moves the item widgets on screen; each keeps its item, so clicking
 * it withdraws exactly as normal. (Laying out the bank tag's item widgets follows the approach
 * in Romte1's Farm run bank view and Quest Helper.)
 */
final class RunBankLayout
{
	static final int PER_ROW = 7;
	static final int X_SPACING = 56;
	static final int Y_SPACING = 54;
	private static final int TOP = 8;
	/** What the last pass did, for the log: items left showing, and items it had to hide itself. */
	static int lastShown;
	static int lastHidden;

	private RunBankLayout()
	{
	}

	/**
	 * Called on the client thread after the bank has finished building with the run tag open:
	 * places the items (if they aren't already) and sizes the scroll bar to match.
	 */
	static void apply(Client client, RunBankTag tag)
	{
		int content = position(client, tag);
		Widget items = client.getWidget(InterfaceID.Bankmain.ITEMS);
		if (content <= 0 || items == null)
		{
			return;
		}
		int height = Math.max(items.getHeight(), content);
		int scroll = Math.min(items.getScrollY(), Math.max(0, height - items.getHeight()));
		items.setScrollHeight(height);
		items.setScrollY(scroll);
		client.runScript(ScriptID.UPDATE_SCROLLBAR, InterfaceID.Bankmain.SCROLLBAR, InterfaceID.Bankmain.ITEMS, scroll);
	}

	/**
	 * Moves the run's items onto the wider grid and hides everything else: other items, and the
	 * bank's tab dividers and headings. Bank Tags should have hidden the other items already, but
	 * other plugins can get in the way of that, so this doesn't rely on it.
	 * Runs no scripts, so it's safe while the bank is still building. Returns the height the items
	 * need, or 0 if there are none.
	 */
	static int position(Client client, RunBankTag tag)
	{
		Widget items = client.getWidget(InterfaceID.Bankmain.ITEMS);
		if (items == null || items.isHidden())
		{
			return 0;
		}
		Widget[] children = items.getDynamicChildren();
		if (children == null)
		{
			return 0;
		}
		List<Widget> shown = new ArrayList<>();
		int startX = BankTagsPlugin.BANK_ITEM_START_X;
		int hidden = 0;
		for (Widget child : children)
		{
			if (child == null || child.isSelfHidden())
			{
				continue;
			}
			if (child.getItemId() > 0)
			{
				if (child.getItemId() == ItemID.BLANKOBJECT) // an empty bank slot
				{
					continue;
				}
				if (!tag.contains(child.getItemId()))
				{
					child.setHidden(true); // not for this run; the bank shows it again when it rebuilds
					hidden++;
				}
				else
				{
					shown.add(child);
				}
			}
			else if (child.getSpriteId() == SpriteID.TRADEBACKING_DARK
				|| (child.getText() != null && child.getText().startsWith("Tab ")))
			{
				child.setHidden(true); // the line between bank tabs, and its "Tab 1" heading
			}
		}
		lastShown = shown.size();
		lastHidden = hidden;
		if (shown.isEmpty())
		{
			return 0;
		}
		// Keep the bank's own order (top to bottom, left to right).
		shown.sort(Comparator.comparingInt(Widget::getOriginalY).thenComparingInt(Widget::getOriginalX));
		for (int i = 0; i < shown.size(); i++)
		{
			Widget w = shown.get(i);
			w.setOriginalX(startX + (i % PER_ROW) * X_SPACING);
			w.setOriginalY(TOP + (i / PER_ROW) * Y_SPACING);
			w.revalidate();
		}
		return TOP + (shown.size() + PER_ROW - 1) / PER_ROW * Y_SPACING;
	}
}
