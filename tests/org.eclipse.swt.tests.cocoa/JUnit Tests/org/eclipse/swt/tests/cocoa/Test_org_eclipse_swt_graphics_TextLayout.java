/*******************************************************************************
 * Copyright (c) 2015, 2026 IBM Corporation and others.
 *
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     IBM Corporation - initial API and implementation
 *     Red Hat Inc. - Bug 462631
 *******************************************************************************/
package org.eclipse.swt.tests.cocoa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.FontMetrics;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.graphics.TextLayout;
import org.eclipse.swt.graphics.TextStyle;
import org.eclipse.swt.widgets.Display;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class Test_org_eclipse_swt_graphics_TextLayout {
	Display display;

@BeforeEach
public void setUp() {
	display = Display.getDefault();
}

@Test
public void test_cocoa_explicitAscentMovesGlyphs() {
	Font font = new Font(display, "Menlo", 14, SWT.NORMAL);
	TextLayout layout = new TextLayout(display);
	try {
		layout.setFont(font);
		for (String text : new String[] {"MMMM", "MMMM 😀🚀🐘"}) {
			layout.setAscent(-1);
			layout.setDescent(-1);
			layout.setText(text);
			FontMetrics natural = layout.getLineMetrics(0);
			int before = firstBaselineTestInk(renderBaselineTest(layout, -1, -1), 0, 100);
			layout.setAscent(natural.getAscent() + 10);
			assertEquals(natural.getAscent() + 10, layout.getLineMetrics(0).getAscent());
			assertEquals(natural.getDescent(), layout.getLineMetrics(0).getDescent());
			assertEquals(10, firstBaselineTestInk(renderBaselineTest(layout, -1, -1), 0, 100) - before);
			layout.setAscent(-1);
			assertEquals(before, firstBaselineTestInk(renderBaselineTest(layout, -1, -1), 0, 100));
		}
	} finally {
		layout.dispose();
		font.dispose();
	}
}

@Test
public void test_cocoa_explicitDescentDoesNotMoveBaseline() {
	Font font = new Font(display, "Menlo", 14, SWT.NORMAL);
	TextLayout layout = new TextLayout(display);
	try {
		layout.setFont(font);
		layout.setText("MMMM");
		FontMetrics natural = layout.getLineMetrics(0);
		int before = firstBaselineTestInk(renderBaselineTest(layout, -1, -1), 0, 100);
		layout.setDescent(natural.getDescent() + 10);
		assertEquals(natural.getAscent(), layout.getLineMetrics(0).getAscent());
		assertEquals(natural.getDescent() + 10, layout.getLineMetrics(0).getDescent());
		assertEquals(natural.getHeight() + 10, layout.getLineBounds(0).height);
		assertEquals(before, firstBaselineTestInk(renderBaselineTest(layout, -1, -1), 0, 100));
		layout.setDescent(-1);
		assertEquals(natural.getHeight(), layout.getLineBounds(0).height);
	} finally {
		layout.dispose();
		font.dispose();
	}
}

@Test
public void test_cocoa_explicitMetricsMultilineGeometry() {
	Font font = new Font(display, "Menlo", 14, SWT.NORMAL);
	TextLayout layout = new TextLayout(display);
	try {
		layout.setFont(font);
		for (boolean wrap : new boolean[] {false, true}) {
			layout.setAscent(-1);
			layout.setDescent(-1);
			layout.setWidth(-1);
			layout.setSpacing(0);
			layout.setText(wrap ? "MMMM MMMM MMMM" : "MMMM\nMMMM\nMMMM");
			if (wrap) layout.setWidth(45);
			FontMetrics natural = layout.getLineMetrics(0);
			int naturalInk = firstBaselineTestInk(renderBaselineTest(layout, -1, -1), 0, natural.getHeight() + 10);
			layout.setSpacing(3);
			layout.setAscent(natural.getAscent() + 10);
			layout.setDescent(natural.getDescent() + 7);
			assertTrue(layout.getLineCount() > 1);
			int height = natural.getHeight() + 17;
			int[] offsets = layout.getLineOffsets();
			ImageData rendered = renderBaselineTest(layout, -1, -1);
			for (int line = 0; line < layout.getLineCount(); line++) {
				Rectangle bounds = layout.getLineBounds(line);
				assertEquals(line * (height + 3), bounds.y, "line " + line);
				assertEquals(height, bounds.height);
				assertEquals(natural.getAscent() + 10, layout.getLineMetrics(line).getAscent());
				int ink = firstBaselineTestInk(rendered, 10 + bounds.y, 10 + bounds.y + bounds.height) - bounds.y;
				assertTrue(Math.abs(ink - naturalInk - 10) <= 1, "glyph baseline on line " + line);
				Point location = layout.getLocation(offsets[line], false);
				assertEquals(bounds.y, location.y);
				assertEquals(offsets[line], layout.getOffset(location.x + 1, bounds.y + height - 1, null));
				Rectangle range = layout.getBounds(offsets[line], offsets[line] + 3);
				assertEquals(bounds.y, range.y);
				// Cocoa's character rectangles also include spacing on non-final lines.
				assertEquals(height + (line + 1 < layout.getLineCount() ? 3 : 0), range.height);
			}
			Rectangle lastLine = layout.getLineBounds(layout.getLineCount() - 1);
			assertEquals(lastLine.y + lastLine.height + 3, layout.getBounds().height);
		}
	} finally {
		layout.dispose();
		font.dispose();
	}
}

@Test
public void test_cocoa_explicitMetricsBackgroundAndSelection() {
	Font font = new Font(display, "Menlo", 14, SWT.NORMAL);
	TextLayout layout = new TextLayout(display);
	try {
		layout.setFont(font);
		layout.setText("MMMM");
		FontMetrics natural = layout.getLineMetrics(0);
		layout.setAscent(natural.getAscent() + 10);
		layout.setDescent(natural.getDescent() + 7);
		TextStyle style = new TextStyle();
		style.background = display.getSystemColor(SWT.COLOR_BLUE);
		layout.setStyle(style, 0, 3);
		ImageData background = renderBaselineTest(layout, -1, -1);
		int bottom = 10 + layout.getLineBounds(0).height - 1;
		// Stay one pixel inside the antialiased rectangle edges.
		assertEquals(new RGB(0, 0, 255), background.palette.getRGB(background.getPixel(13, 11)));
		assertEquals(new RGB(0, 0, 255), background.palette.getRGB(background.getPixel(13, bottom - 1)));
		ImageData selected = renderBaselineTest(layout, 0, 3);
		assertEquals(new RGB(0, 255, 0), selected.palette.getRGB(selected.getPixel(13, 11)));
		assertEquals(new RGB(0, 255, 0), selected.palette.getRGB(selected.getPixel(13, bottom - 1)));
	} finally {
		layout.dispose();
		font.dispose();
	}
}

@Test
public void test_cocoa_explicitMetricsPreserveBackgroundAlpha() {
	Font font = new Font(display, "Menlo", 14, SWT.NORMAL);
	TextLayout layout = new TextLayout(display);
	try {
		layout.setFont(font);
		layout.setText("MMMM");
		FontMetrics natural = layout.getLineMetrics(0);
		for (int alpha : new int[] {0, 128, 255}) {
			Color background = new Color(display, 0, 0, 255, alpha);
			TextStyle style = new TextStyle();
			style.background = background;
			layout.setStyle(style, 0, 3);
			for (int gcAlpha : new int[] {128, 255}) {
				layout.setAscent(-1);
				layout.setDescent(-1);
				ImageData before = renderBaselineTest(layout, -1, -1, gcAlpha);
				RGB expected = before.palette.getRGB(before.getPixel(13, 11));
				layout.setAscent(natural.getAscent());
				layout.setDescent(natural.getDescent());
				ImageData unchanged = renderBaselineTest(layout, -1, -1, gcAlpha);
				assertEquals(expected, unchanged.palette.getRGB(unchanged.getPixel(13, 11)));
				layout.setAscent(natural.getAscent() + 10);
				layout.setDescent(natural.getDescent() + 7);
				ImageData adjusted = renderBaselineTest(layout, -1, -1, gcAlpha);
				assertEquals(expected, adjusted.palette.getRGB(adjusted.getPixel(13, 11)),
						"color alpha " + alpha + ", GC alpha " + gcAlpha);
			}
		}
	} finally {
		layout.dispose();
		font.dispose();
	}
}

@Test
public void test_cocoa_explicitAscentPreservesFixedLineMetrics() {
	Font font = new Font(display, "Menlo", 14, SWT.NORMAL);
	TextLayout layout = new TextLayout(display);
	try {
		layout.setFont(font);
		layout.setText("MMMM");
		FontMetrics natural = layout.getLineMetrics(0);
		layout.setFixedLineMetrics(natural);
		int before = firstBaselineTestInk(renderBaselineTest(layout, -1, -1), 0, 100);
		layout.setAscent(natural.getAscent() + 10);
		layout.setDescent(natural.getDescent() + 7);
		assertEquals(natural, layout.getLineMetrics(0));
		assertEquals(before, firstBaselineTestInk(renderBaselineTest(layout, -1, -1), 0, 100));
	} finally {
		layout.dispose();
		font.dispose();
	}
}

@Test
public void test_cocoa_fixedMetricsInvalidateAdjustedRuns() {
	Font font = new Font(display, "Menlo", 14, SWT.NORMAL);
	TextLayout layout = new TextLayout(display);
	try {
		layout.setFont(font);
		layout.setText("MMMM");
		FontMetrics natural = layout.getLineMetrics(0);
		int naturalInk = firstBaselineTestInk(renderBaselineTest(layout, -1, -1), 0, 100);
		layout.setAscent(natural.getAscent() + 10);
		layout.getBounds(); // Materialize the adjusted runs before changing modes.
		assertEquals(naturalInk + 10, firstBaselineTestInk(renderBaselineTest(layout, -1, -1), 0, 100));
		layout.setFixedLineMetrics(natural);
		assertEquals(natural, layout.getLineMetrics(0));
		assertEquals(naturalInk, firstBaselineTestInk(renderBaselineTest(layout, -1, -1), 0, 100));
		layout.setFixedLineMetrics(natural); // An unchanged value must retain the same result.
		assertEquals(naturalInk, firstBaselineTestInk(renderBaselineTest(layout, -1, -1), 0, 100));
		layout.setFixedLineMetrics(null);
		assertEquals(natural.getAscent() + 10, layout.getLineMetrics(0).getAscent());
		assertEquals(naturalInk + 10, firstBaselineTestInk(renderBaselineTest(layout, -1, -1), 0, 100));
		layout.setFixedLineMetrics(null);
		assertEquals(naturalInk + 10, firstBaselineTestInk(renderBaselineTest(layout, -1, -1), 0, 100));
	} finally {
		layout.dispose();
		font.dispose();
	}
}

@Test
public void test_cocoa_explicitMetricsMixedFontBaselines() {
	Font small = new Font(display, "Menlo", 14, SWT.NORMAL);
	Font large = new Font(display, "Menlo", 22, SWT.NORMAL);
	TextLayout layout = new TextLayout(display);
	try {
		layout.setFont(small);
		String text = "MMMM 😀\nMMMM";
		int secondLine = text.indexOf('\n') + 1;
		layout.setText(text);
		layout.setStyle(new TextStyle(large, null, null), secondLine, text.length() - 1);
		FontMetrics first = layout.getLineMetrics(0);
		FontMetrics second = layout.getLineMetrics(1);
		ImageData before = renderBaselineTest(layout, -1, -1);
		int[] ink = new int[2];
		for (int line = 0; line < 2; line++) {
			Rectangle bounds = layout.getLineBounds(line);
			ink[line] = firstBaselineTestInk(before, 10 + bounds.y, 10 + bounds.y + bounds.height) - bounds.y;
		}
		int ascent = Math.max(first.getAscent(), second.getAscent()) + 10;
		int descent = Math.max(first.getDescent(), second.getDescent()) + 7;
		layout.setAscent(ascent);
		layout.setDescent(descent);
		ImageData after = renderBaselineTest(layout, -1, -1);
		for (int line = 0; line < 2; line++) {
			Rectangle bounds = layout.getLineBounds(line);
			int afterInk = firstBaselineTestInk(after, 10 + bounds.y, 10 + bounds.y + bounds.height) - bounds.y;
			int naturalAscent = line == 0 ? first.getAscent() : second.getAscent();
			assertTrue(Math.abs(afterInk - ink[line] - (ascent - naturalAscent)) <= 1, "line " + line);
			assertEquals(ascent + descent, bounds.height);
			int offset = line == 0 ? 0 : secondLine;
			assertEquals(bounds.y, layout.getLocation(offset, false).y);
			assertEquals(offset, layout.getOffset(layout.getLocation(offset, false).x + 1, bounds.y + bounds.height - 1, null));
		}
	} finally {
		layout.dispose();
		large.dispose();
		small.dispose();
	}
}

@Test
public void test_cocoa_explicitMetricsDecorationsFollowBaseline() {
	Font font = new Font(display, "Menlo", 14, SWT.NORMAL);
	TextLayout layout = new TextLayout(display);
	try {
		layout.setFont(font);
		for (int underline : new int[] {SWT.UNDERLINE_SINGLE, SWT.UNDERLINE_ERROR, SWT.UNDERLINE_SQUIGGLE}) {
			layout.setAscent(-1);
			layout.setDescent(-1);
			layout.setText("MMMM");
			TextStyle style = new TextStyle();
			style.underline = true;
			style.underlineStyle = underline;
			style.underlineColor = display.getSystemColor(SWT.COLOR_RED);
			layout.setStyle(style, 0, 3);
			FontMetrics natural = layout.getLineMetrics(0);
			int before = firstBaselineTestRed(renderBaselineTest(layout, -1, -1));
			layout.setAscent(natural.getAscent() + 10);
			layout.setDescent(natural.getDescent() + 7);
			int after = firstBaselineTestRed(renderBaselineTest(layout, -1, -1));
			assertTrue(Math.abs(after - before - 10) <= 1, "underline " + underline);
		}
	} finally {
		layout.dispose();
		font.dispose();
	}
}

@Test
public void test_cocoa_explicitMetricsBelowNaturalSize() {
	TextLayout layout = new TextLayout(display);
	try {
		layout.setText("MMMM");
		FontMetrics natural = layout.getLineMetrics(0);
		int before = firstBaselineTestInk(renderBaselineTest(layout, -1, -1), 0, 100);
		layout.setAscent(0);
		layout.setDescent(0);
		assertEquals(natural.getAscent(), layout.getLineMetrics(0).getAscent());
		assertEquals(natural.getDescent(), layout.getLineMetrics(0).getDescent());
		assertEquals(before, firstBaselineTestInk(renderBaselineTest(layout, -1, -1), 0, 100));
	} finally {
		layout.dispose();
	}
}

@Test
public void test_cocoa_naturalMetricsPreserveNativeRendering() {
	Font font = new Font(display, "Menlo", 14, SWT.NORMAL);
	TextLayout layout = new TextLayout(display);
	try {
		layout.setFont(font);
		layout.setText("MMMM\nMMMM");
		TextStyle style = new TextStyle();
		style.background = display.getSystemColor(SWT.COLOR_BLUE);
		style.underline = true;
		style.underlineColor = display.getSystemColor(SWT.COLOR_RED);
		layout.setStyle(style, 0, layout.getText().length() - 1);
		FontMetrics natural = layout.getLineMetrics(0);
		Rectangle firstLine = layout.getLineBounds(0);
		Rectangle secondLine = layout.getLineBounds(1);
		ImageData before = renderBaselineTest(layout, -1, -1);
		layout.setAscent(natural.getAscent());
		layout.setDescent(natural.getDescent());
		ImageData after = renderBaselineTest(layout, -1, -1);
		assertEquals(firstLine, layout.getLineBounds(0));
		assertEquals(secondLine, layout.getLineBounds(1));
		// Recomputing a native layout can change edge antialiasing slightly.
		assertTrue(Math.abs(firstBaselineTestInk(after, 0, 100) - firstBaselineTestInk(before, 0, 100)) <= 1);
		assertTrue(Math.abs(firstBaselineTestRed(after) - firstBaselineTestRed(before)) <= 1);
		assertEquals(before.palette.getRGB(before.getPixel(13, 11)), after.palette.getRGB(after.getPixel(13, 11)));
	} finally {
		layout.dispose();
		font.dispose();
	}
}

@Test
public void test_cocoa_explicitMetricsEmptyText() {
	TextLayout layout = new TextLayout(display);
	try {
		FontMetrics natural = layout.getLineMetrics(0);
		layout.setAscent(natural.getAscent() + 10);
		assertEquals(natural.getHeight() + 10, layout.getLineBounds(0).height);
		assertEquals(layout.getLineBounds(0).height, layout.getBounds().height);
		assertEquals(layout.getLineMetrics(0).getHeight(), layout.getBounds().height);
		layout.setAscent(-1);
		layout.setDescent(natural.getDescent() + 7);
		assertEquals(natural.getHeight() + 7, layout.getLineBounds(0).height);
		assertEquals(layout.getLineMetrics(0).getHeight(), layout.getBounds().height);
	} finally {
		layout.dispose();
	}
}

@Test
public void test_cocoa_explicitMetricsPreserveExpandedGlyphs() {
	Font font = new Font(display, "Tamil MN", 14, SWT.NORMAL);
	TextLayout layout = new TextLayout(display);
	try {
		layout.setFont(font);
		// The split Tamil vowel can shape into more glyphs than UTF-16 units.
		for (String text : new String[] {"\u0B95\u0BCA" + "X", "MMMM\n\u0B95\u0BCA" + "X"}) {
			layout.setAscent(-1);
			layout.setDescent(-1);
			layout.setText(text);
			TextStyle style = new TextStyle();
			style.foreground = display.getSystemColor(SWT.COLOR_RED);
			layout.setStyle(style, text.length() - 1, text.length() - 1);
			int lastLine = layout.getLineCount() - 1;
			FontMetrics natural = layout.getLineMetrics(lastLine);
			int before = firstBaselineTestRed(renderBaselineTest(layout, -1, -1)) - layout.getLineBounds(lastLine).y;
			layout.setAscent(natural.getAscent() + 10);
			layout.setDescent(natural.getDescent());
			int after = firstBaselineTestRed(renderBaselineTest(layout, -1, -1)) - layout.getLineBounds(lastLine).y;
			assertTrue(Math.abs(after - before - 10) <= 1, "trailing X must remain visible at the adjusted baseline");
		}
	} finally {
		layout.dispose();
		font.dispose();
	}
}

@Test
public void test_cocoa_explicitMetricsManyBackgroundRanges() {
	Font font = new Font(display, "Menlo", 14, SWT.NORMAL);
	TextLayout layout = new TextLayout(display);
	try {
		layout.setFont(font);
		String row = "MMMM text row\n";
		int rows = 2000;
		layout.setText(row.repeat(rows));
		layout.setAscent(30);
		layout.setDescent(10);
		TextStyle style = new TextStyle();
		style.background = display.getSystemColor(SWT.COLOR_BLUE);
		for (int line = 0; line < rows; line++) {
			layout.setStyle(style, line * row.length(), line * row.length() + 3);
		}
		ImageData rendered = renderBaselineTest(layout, -1, -1);
		for (int line = 0; line < 7; line++) {
			Rectangle bounds = layout.getLineBounds(line);
			assertEquals(new RGB(0, 0, 255), rendered.palette.getRGB(rendered.getPixel(13, 11 + bounds.y)));
		}
		int lastOffset = (rows - 1) * row.length();
		Rectangle lastLine = layout.getLineBounds(rows - 1);
		Rectangle range = layout.getBounds(lastOffset, lastOffset + 3);
		assertEquals(lastLine.y, range.y);
		assertEquals(lastLine.height, range.height);
	} finally {
		layout.dispose();
		font.dispose();
	}
}

@Test
public void test_cocoa_explicitMetricsMultilineSelectionAndBackground() {
	Font font = new Font(display, "Menlo", 14, SWT.NORMAL);
	TextLayout layout = new TextLayout(display);
	try {
		layout.setFont(font);
		for (boolean wrap : new boolean[] {false, true}) {
			layout.setAscent(-1);
			layout.setDescent(-1);
			layout.setWidth(-1);
			layout.setText(wrap ? "MMMM MMMM MMMM MMMM" : "MMMM\nMMMM\nMMMM");
			if (wrap) layout.setWidth(45);
			FontMetrics natural = layout.getLineMetrics(0);
			layout.setAscent(natural.getAscent() + 10);
			layout.setDescent(natural.getDescent() + 7);
			TextStyle style = new TextStyle();
			style.background = display.getSystemColor(SWT.COLOR_BLUE);
			layout.setStyle(style, 0, layout.getText().length() - 1);
			assertTrue(layout.getLineCount() >= 3);
			Rectangle secondLine = layout.getLineBounds(1);
			int sampleY = 10 + secondLine.y + secondLine.height - 2;
			ImageData background = renderBaselineTest(layout, -1, -1);
			assertEquals(new RGB(0, 0, 255), background.palette.getRGB(background.getPixel(13, sampleY)), "multiline background");
			ImageData selection = renderBaselineTest(layout, 0, layout.getText().length() - 1);
			assertEquals(new RGB(0, 255, 0), selection.palette.getRGB(selection.getPixel(13, sampleY)), "multiline selection");
			int[] offsets = layout.getLineOffsets();
			Rectangle range = layout.getBounds(0, offsets[2] - 1);
			assertEquals(secondLine.y + secondLine.height, range.y + range.height, "two-line range bottom");
		}
	} finally {
		layout.dispose();
		font.dispose();
	}
}

@Test
public void test_cocoa_explicitMetricsHitTestingLineBoundaries() {
	Font font = new Font(display, "Menlo", 14, SWT.NORMAL);
	TextLayout layout = new TextLayout(display);
	try {
		layout.setFont(font);
		String row = "MMMM\n";
		layout.setText(row.repeat(2000));
		layout.setSpacing(3);
		layout.setVerticalIndent(7);
		layout.setAscent(30);
		layout.setDescent(10);
		for (int line : new int[] {0, 1, 999, 1999}) {
			int offset = line * row.length();
			Rectangle bounds = layout.getLineBounds(line);
			Point location = layout.getLocation(offset, false);
			int top = bounds.y + layout.getVerticalIndent();
			assertEquals(top, location.y, "location on line " + line);
			assertEquals(offset, layout.getOffset(location.x + 1, top, null), "top of line " + line);
			assertEquals(offset, layout.getOffset(location.x + 1, top + bounds.height - 1, null),
					"bottom of line " + line);
			if (line > 0) {
				assertEquals(offset - row.length(), layout.getOffset(location.x + 1, top - 1, null),
						"spacing before line " + line);
			}
		}
		assertEquals(0, layout.getOffset(1, -100, null));
		assertEquals(1999 * row.length(), layout.getOffset(1, layout.getBounds().height + 100, null));
	} finally {
		layout.dispose();
		font.dispose();
	}
}

private int firstBaselineTestRed(ImageData data) {
	for (int y = 0; y < data.height; y++) {
		for (int x = 10; x < data.width; x++) {
			RGB rgb = data.palette.getRGB(data.getPixel(x, y));
			if (rgb.red > 150 && rgb.green < 100 && rgb.blue < 100) return y;
		}
	}
	throw new AssertionError("No red ink rendered");
}

private ImageData renderBaselineTest(TextLayout layout, int selectionStart, int selectionEnd) {
	return renderBaselineTest(layout, selectionStart, selectionEnd, 255);
}

private ImageData renderBaselineTest(TextLayout layout, int selectionStart, int selectionEnd, int alpha) {
	Image image = new Image(display, 300, 300);
	GC gc = new GC(image);
	try {
		gc.setBackground(display.getSystemColor(SWT.COLOR_WHITE));
		gc.fillRectangle(image.getBounds());
		gc.setForeground(display.getSystemColor(SWT.COLOR_BLACK));
		gc.setAlpha(alpha);
		layout.draw(gc, 10, 10, selectionStart, selectionEnd, display.getSystemColor(SWT.COLOR_BLACK),
				display.getSystemColor(SWT.COLOR_GREEN));
		return image.getImageData();
	} finally {
		gc.dispose();
		image.dispose();
	}
}

private int firstBaselineTestInk(ImageData data, int top, int bottom) {
	for (int y = top; y < Math.min(data.height, bottom); y++) {
		for (int x = 10; x < 35; x++) {
			RGB rgb = data.palette.getRGB(data.getPixel(x, y));
			if (rgb.red < 100 && rgb.green < 100 && rgb.blue < 100) return y;
		}
	}
	throw new AssertionError("No text ink rendered");
}

}
