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
package org.eclipse.swt.tests.junit;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.util.Arrays;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.FontMetrics;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.ImageGcDrawer;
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

/*Test suite start*/
@Test
public void test_cocoa_explicitAscentMovesGlyphs() {
	assumeTrue(SwtTestUtil.isCocoa);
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
	assumeTrue(SwtTestUtil.isCocoa);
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
	assumeTrue(SwtTestUtil.isCocoa);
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
	assumeTrue(SwtTestUtil.isCocoa);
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
public void test_cocoa_explicitAscentPreservesFixedLineMetrics() {
	assumeTrue(SwtTestUtil.isCocoa);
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
	assumeTrue(SwtTestUtil.isCocoa);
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
	assumeTrue(SwtTestUtil.isCocoa);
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
	assumeTrue(SwtTestUtil.isCocoa);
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
	assumeTrue(SwtTestUtil.isCocoa);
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
	assumeTrue(SwtTestUtil.isCocoa);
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
	assumeTrue(SwtTestUtil.isCocoa);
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
	assumeTrue(SwtTestUtil.isCocoa);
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
	assumeTrue(SwtTestUtil.isCocoa);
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
	assumeTrue(SwtTestUtil.isCocoa);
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
public void test_cocoa_explicitMetricsMapMergedRectangleEdges() throws Exception {
	assumeTrue(SwtTestUtil.isCocoa);
	Font font = new Font(display, "Menlo", 14, SWT.NORMAL);
	TextLayout layout = new TextLayout(display);
	try {
		layout.setFont(font);
		layout.setText("MMMM\nMMMM\nMMMM");
		layout.setAscent(30);
		layout.setDescent(10);
		layout.getBounds();
		// Exercise a merged native rectangle even if this Cocoa version returns
		// individual rectangles for the public selection/background requests.
		java.lang.reflect.Field field = TextLayout.class.getDeclaredField("nativeLineBounds");
		field.setAccessible(true);
		Object[] bounds = (Object[])field.get(layout);
		Class<?> rectangleClass = bounds[0].getClass();
		Object merged = rectangleClass.getConstructor().newInstance();
		java.lang.reflect.Field x = rectangleClass.getField("x");
		java.lang.reflect.Field y = rectangleClass.getField("y");
		java.lang.reflect.Field width = rectangleClass.getField("width");
		java.lang.reflect.Field height = rectangleClass.getField("height");
		x.setDouble(merged, x.getDouble(bounds[0]));
		y.setDouble(merged, y.getDouble(bounds[0]));
		width.setDouble(merged, width.getDouble(bounds[0]));
		height.setDouble(merged, y.getDouble(bounds[1]) + height.getDouble(bounds[1]) - y.getDouble(merged));
		java.lang.reflect.Method method = TextLayout.class.getDeclaredMethod("fixRect", rectangleClass);
		method.setAccessible(true);
		method.invoke(layout, merged);
		Rectangle firstLine = layout.getLineBounds(0);
		Rectangle secondLine = layout.getLineBounds(1);
		assertEquals(firstLine.y, y.getDouble(merged), 0.01);
		assertEquals(secondLine.y + secondLine.height, y.getDouble(merged) + height.getDouble(merged), 0.01);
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
	Image image = new Image(display, 300, 300);
	GC gc = new GC(image);
	try {
		gc.setBackground(display.getSystemColor(SWT.COLOR_WHITE));
		gc.fillRectangle(image.getBounds());
		gc.setForeground(display.getSystemColor(SWT.COLOR_BLACK));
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

@Test
public void test_getLevel() {
	TextLayout layout = new TextLayout(display);
	String text = "abc55\u05e9\u05e066";
	layout.setText(text);
	assertEquals(0, layout.getLevel(0));
	assertEquals(0, layout.getLevel(2));
//	assertEquals(0, layout.getLevel(4)); //bug in windows (uniscribe)
	assertEquals(1, layout.getLevel(5));
	assertEquals(1, layout.getLevel(6));
	if (!SwtTestUtil.isWindows)
		assertEquals(2, layout.getLevel(7));  // skipping windows due to fix for bug 565526
	assertEquals(0, layout.getLevel(9));
	assertThrows(IllegalArgumentException.class, () -> layout.getLevel(-1));
	assertThrows(IllegalArgumentException.class, () -> layout.getLevel(text.length() + 1));
	layout.dispose();
}

@Test
public void test_getSegments() {
	TextLayout layout = new TextLayout(display);
	layout.setText("AB");
	String[] messages = {"no segments", "segments", "segments (duplicate at 0)", "segments (duplicate at 1)", "segments (duplicate at 2)"};
	int[][] segments = {null, {0,1,2}, {0,0,1,2}, {0,1,1,2}, {0,1,2,2}};
	for (int i = 0; i < segments.length; i++) {
		String m = messages[i];
		layout.setSegments(segments[i]);
		assertEquals(1, layout.getNextOffset(0, SWT.MOVEMENT_CLUSTER), m);
		assertEquals(2, layout.getNextOffset(1, SWT.MOVEMENT_CLUSTER), m);
		assertEquals(2, layout.getNextOffset(2, SWT.MOVEMENT_CLUSTER), m);
		assertEquals(1, layout.getPreviousOffset(2, SWT.MOVEMENT_CLUSTER), m);
		assertEquals(0, layout.getPreviousOffset(1, SWT.MOVEMENT_CLUSTER), m);
		assertEquals(0, layout.getPreviousOffset(0, SWT.MOVEMENT_CLUSTER), m);
	}

	// Bug 295513
	layout.setText("Line");
	layout.setAscent(20);
	layout.setDescent(6);
	layout.setSegments(new int[] {0, layout.getText().length()});
	layout.getBounds();
	layout.dispose();
	layout = new TextLayout(display);

	// Bug 241482 comment 74
	layout.setText("word word word");
	layout.setSegments(new int[] {0, 5, 10});
	int offset = 0;
	offset = layout.getNextOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(5, offset);
	offset = layout.getNextOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(10, offset);
	offset = layout.getNextOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(14, offset);

	layout.setWidth(layout.getBounds().width / 2);
	layout.setAscent(20);
	layout.setDescent(6);
	offset = 0;
	offset = layout.getNextOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(5, offset);
	offset = layout.getNextOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(10, offset);
	offset = layout.getNextOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(14, offset);
	layout.dispose();
	layout = new TextLayout(display);


	//Bug 241482 comment 64
	layout.setText("\nAB");
	layout.setSegments(new int[] {0, 1, 3});
	int[] expected = {0, 1, 3};
	int[] offsets = layout.getLineOffsets();
	assertArrayEquals(expected, offsets);
	layout.dispose();
	layout = new TextLayout(display);

	//Bug 241482 comment  80
	layout.setText("MNMNMN");
	layout.setSegments(new int[] {0,1,6});
	layout.getBounds();
	assertEquals(layout.getText().length() - 1, layout.getOffset(layout.getBounds().width, 0, null));
	layout.setAscent(9);
	assertEquals(layout.getText().length() - 1, layout.getOffset(layout.getBounds().width, 0, null));
	layout.dispose();
	layout = new TextLayout(display);

	//Bug 486600 comment 2
	layout.setText("Abcdef\nGhij\nKl");
	Rectangle bounds1 = layout.getBounds(0, 6 - 1);
	int[] trailing = new int[1];
	offset = layout.getOffset(bounds1.width, bounds1.height + 2, trailing);
	assertEquals(10, offset);
	assertEquals(1, trailing[0]);
	layout.dispose();
	layout = new TextLayout(display);

	layout.setText("AbcdefGhijKl");
	layout.setSegments(new int[] {6, 10});
	layout.setSegmentsChars(new char[] {'\n', '\n'});
	bounds1 = layout.getBounds(0, 6 - 1);
	trailing = new int[1];
	offset = layout.getOffset(bounds1.width, bounds1.height + 2, trailing);
	assertEquals(9, offset);
	assertEquals(1, trailing[0]);
	layout.dispose();
	layout = new TextLayout(display);

	//Lina's bug (bug 241482, comment 37)
	boolean doit = false; //known to be broken
	if (doit) {
		int length = layout.getText().length();
		layout.setSegments(new int[] { length});
		trailing = new int [1];
		int width = layout.getBounds().width + 20;
		assertEquals(0, layout.getOffset(0, 0, trailing));
		assertEquals(0, trailing[0]);
		assertEquals(length - 1, layout.getOffset(width, 0, trailing));
		assertEquals(1, trailing[0]);
		layout.setSegmentsChars(new char[] { '*' });
		assertEquals(0, layout.getOffset(0, 0, trailing));
		assertEquals(0, trailing[0]);
		assertEquals(length - 1, layout.getOffset(width, 0, trailing));
		assertEquals(1, trailing[0]);
	}

	/* wrong: internal testing */
//	String text = "AB";
//	int textLength = text.length();
//	layout.setText(text);
//	messages = new String [] {
//			"no segments",
//			"segments",
//			"segments (duplicate at 0)",
//			"segments (duplicate at 1)",
//			"segments (duplicate at 2)" };
//	segments = new int [][] {
//			null,
//			{ 0, 1, 2 },
//			{ 0, 0, 1, 2 },
//			{ 0, 1, 1, 2 },
//			{ 0, 1, 2, 2 } };
//	int[][] translatedOffsets = {
//			{ 0, 1, 2 },
//			{ 1, 3, 5 },
//			{ 2, 4, 6 },
//			{ 1, 4, 6 },
//			{ 1, 3, 6 } };
//	int[][] untranslatedOffsets = {
//			{ 0, 1, 2 },
//			{ 0, 0, 1, 1, 2, 2 },
//			{ 0, 0, 0, 1, 1, 2, 2 },
//			{ 0, 0, 1, 1, 1, 2, 2 },
//			{ 0, 0, 1, 1, 2, 2, 2 } };
//	for (int i = 0; i < segments.length; i++) {
//		layout.setSegments(segments[i]);
//		layout.getBounds();
//		for (int j = 0; j <= textLength; j++) {
//			assertEquals(messages[i] + " j = " + j,	translatedOffsets[i][j], layout.translateOffset(j));
//		}
//		for (int j = 0, n = layout.getSegments() == null ? 0 : textLength + layout.getSegments().length; j < n; j++) {
//			assertEquals(messages[i] + " j = " + j,	untranslatedOffsets[i][j], layout.untranslateOffset(j));
//		}
//	}
	layout.dispose();
}

@Test
public void test_getSegmentsChars() {
	if (SwtTestUtil.isCocoa || SwtTestUtil.isWindows) { // skipping windows due to fix for bug 565526
		// TODO Fix Cocoa failure.
		if (SwtTestUtil.verbose) {
			System.out
					.println("Excluded test_getSegmentsChars(org.eclipse.swt.tests.junit.Test_org_eclipse_swt_graphics_TextLayout).");
		}
		return;
	}
	TextLayout layout = new TextLayout(display);
	String text = "ab\u05d0\u05d1.\u05d2cd";
	int textLength = text.length();
	layout.setText(text);

	String[] messages = {
			"no segments",
			"Embedding RTL dir test",
			"Embedding LTR dir test",
			"LRO test",
			"RLO test",
			"Traditional segments",
			"Traditional segments invalid"};
	int[][] segments = {
			null,
			{0, 0, 4, 4, 5, 5, 8, 8},
			{0, 0, 4, 4, 5, 5, 8, 8},
			{0, textLength},
			{0, textLength},
			{0, 4, 8},
			{1}};
	char[][] chars = {
			null,
			{'\u202a', '\u202b', '\u202c', '\u200e', '\u200e', '\u202b', '\u202c', '\u202c'},
			{'\u202b', '\u202a', '\u202c', '\u200f', '\u200f', '\u202a', '\u202c', '\u202c'},
			{0x202d, 0x202c},
			{0x202e, 0x202c},
			null,
			null};
	int[][] levels = {
			{0, 0, 1, 1, 1, 1, 0, 0},
			{4, 4, 3, 3, 2, 3, 4, 4},
			{2, 2, 3, 3, 1, 3, 2, 2},
			{2, 2, 2, 2, 2, 2, 2, 2}, //Fails on cocoa, where it returns {0, 0, 0, 0, 0, 0, 0, 0}
			{1, 1, 1, 1, 1, 1, 1, 1},
			{0, 0, 1, 1, 0, 1, 0, 0},
			{0, 0, 1, 1, 1, 1, 0, 0}};
	int[] offsets = {0, textLength};
	for (int i = 0; i < segments.length; i++) {
		layout.setSegments(segments[i]);
		layout.setSegmentsChars(chars[i]);
		assertArrayEquals(offsets, layout.getLineOffsets(), messages[i]);
		for (int j = 0; j < textLength; j++) {
			assertEquals(levels[i][j], layout.getLevel(j), messages[i]);
		}
	}
	layout.dispose();
}

@Test
public void test_getLineOffsets() {
	/**
	 * While computing lineCount, Mac doesn't consider the trailing '\n',
	 * causing a different return value than other OS.
	 * Test has been adapted to work on Mac as well.
	 */
	TextLayout layout = new TextLayout(display);
	try {
		String text = "0123456\n890123\n";
		layout.setText(text);
		int[] offsets = layout.getLineOffsets();
		int[] expected = (SwtTestUtil.isCocoa) ? new int [] {0, 8, 15} : new int [] {0, 8, 15, 15} ;
		assertArrayEquals(expected, offsets);
		layout.setText("");
		offsets = layout.getLineOffsets();
		expected = new int [] {0, 0};
		assertArrayEquals(expected, offsets);
		layout.setText("\n");
		offsets = layout.getLineOffsets();
		expected = (SwtTestUtil.isCocoa) ? new int [] {0, 1} : new int [] {0, 1, 1};
		assertArrayEquals(expected, offsets);
		layout.setText("WMWM");
		int width = layout.getBounds().width;
		layout.setWidth(width / 4 + 1);
		offsets = layout.getLineOffsets();
		expected = new int [] {0, 1, 2, 3, 4};
		assertArrayEquals(expected, offsets);
		layout.setWidth(width / 2 + 1);
		offsets = layout.getLineOffsets();
		expected = new int [] {0, 2, 4};
		assertArrayEquals(expected, offsets);
	} finally {
		layout.dispose();
	}
}

@Test
public void test_getLineOffsetsOfLongWrappedText() {
	TextLayout layout = new TextLayout(display);
	try {
		StringBuilder text = new StringBuilder();
		for (int i = 0; i < 500; i++) {
			text.append("w\u00e9rd \u20ac").append(i).append(' ');
		}
		layout.setText(text.toString());
		layout.setWidth(200);
		int[] offsets = layout.getLineOffsets();
		int lineCount = layout.getLineCount();
		assertTrue(lineCount > 10, "text should wrap into many lines");
		assertEquals(lineCount + 1, offsets.length);
		assertEquals(0, offsets[0]);
		assertEquals(text.length(), offsets[lineCount]);
		for (int line = 0; line < lineCount; line++) {
			assertTrue(offsets[line] < offsets[line + 1], "line " + line + " is empty");
			assertEquals(line, layout.getLineIndex(offsets[line]), "start of line " + line);
			assertEquals(line, layout.getLineIndex(offsets[line + 1] - 1), "end of line " + line);
		}
	} finally {
		layout.dispose();
	}
}

@Test
public void test_getLineIndex() {
	if (SwtTestUtil.isCocoa) {
		// TODO Fix Cocoa failure.
		if (SwtTestUtil.verbose) {
			System.out
					.println("Excluded test_getLineIndex(org.eclipse.swt.tests.junit.Test_org_eclipse_swt_graphics_TextLayout).");
		}
		return;
	}
	TextLayout layout = new TextLayout(display);
	String text = "0123456\n890123\n";
	layout.setText(text);
	assertEquals(0, layout.getLineIndex(0));
	assertEquals(0, layout.getLineIndex(5));
	assertEquals(0, layout.getLineIndex(7));
	assertEquals(1, layout.getLineIndex(8));
	assertEquals(1, layout.getLineIndex(12));
	assertEquals(1, layout.getLineIndex(14));
	assertEquals(2, layout.getLineIndex(15));
	assertThrows(IllegalArgumentException.class, ()-> layout.getLineIndex(-1));
	assertThrows(IllegalArgumentException.class, ()->
	layout.getLineIndex(text.length() + 1));
	layout.dispose();
}

@Test
public void test_getLineBounds() {
	if (SwtTestUtil.isCocoa) {
		// TODO Fix Cocoa failure.
		if (SwtTestUtil.verbose) {
			System.out
					.println("Excluded test_getLineBonds(org.eclipse.swt.tests.junit.Test_org_eclipse_swt_graphics_TextLayout).");
		}
		return;
	}
	TextLayout layout = new TextLayout(display);
	String text = "0123456\n890123\n";
	layout.setText(text);
	Rectangle rect0  = layout.getLineBounds(0);
	Rectangle rect1  = layout.getLineBounds(1);
	Rectangle rect2  = layout.getLineBounds(2);

	assertTrue(rect0.width > rect1.width);
	assertEquals(0, rect2.width);
	assertEquals(0, rect0.x);
	assertEquals(0, rect1.x);
	assertEquals(0, rect2.x);
	Rectangle bounds = layout.getBounds();
	assertEquals(bounds.width, rect0.width);
	layout.setWidth(bounds.width);
	layout.setAlignment(SWT.CENTER);
	assertEquals(bounds, layout.getBounds());
	layout.setWidth(bounds.width + 100);
	Rectangle newRect1  = layout.getLineBounds(0);
	assertEquals(50, newRect1.x);
	layout.setAlignment(SWT.RIGHT);
	newRect1  = layout.getLineBounds(0);
	assertEquals(100, newRect1.x);
	assertEquals(bounds.height, rect0.height + rect1.height + rect2.height);

	assertThrows(IllegalArgumentException.class, () -> layout.getLineBounds(-1));
	assertThrows(IllegalArgumentException.class, () -> layout.getLineBounds(3));
	layout.dispose();
}

@Test
public void test_setStyle() {
	TextLayout layout;
	TextStyle s1, s2, s3, s4;
	s1 = new TextStyle (null, null, null);
	s2 = new TextStyle (null, null, null);
	s3 = new TextStyle (null, null, null);
	s4 = new TextStyle (null, null, null);

	layout = new TextLayout (display);
	layout.setText("aabbcc");
	layout.setStyle (s1, 2, 3);
	assertNull(layout.getStyle(0));
	assertNull(layout.getStyle(1));
	assertEquals(s1, layout.getStyle(2));
	assertEquals(s1, layout.getStyle(3));
	assertNull(layout.getStyle(4));
	assertNull(layout.getStyle(5));
	layout.dispose();

	layout = new TextLayout (display);
	layout.setText("aabbcc");
	layout.setStyle (s1, 0, 1);
	layout.setStyle (s2, 2, 3);
	layout.setStyle (s3, 4, 5);
	assertEquals(s1, layout.getStyle(0));
	assertEquals(s1, layout.getStyle(1));
	assertEquals(s2, layout.getStyle(2));
	assertEquals(s2, layout.getStyle(3));
	assertEquals(s3, layout.getStyle(4));
	assertEquals(s3, layout.getStyle(5));
	layout.dispose();

	layout = new TextLayout (display);
	layout.setText("aabbcc");
	layout.setStyle (s1, 0, 1);
	layout.setStyle (s2, 2, 3);
	layout.setStyle (s3, 4, 5);
	layout.setStyle (s4, 1, 2);
	assertEquals(s1, layout.getStyle(0));
	assertEquals(s4, layout.getStyle(1));
	assertEquals(s4, layout.getStyle(2));
	assertEquals(s2, layout.getStyle(3));
	assertEquals(s3, layout.getStyle(4));
	assertEquals(s3, layout.getStyle(5));
	layout.dispose();

	layout = new TextLayout (display);
	layout.setText("aabbcc");
	layout.setStyle (s1, 0, 1);
	layout.setStyle (s2, 2, 3);
	layout.setStyle (s3, 4, 5);
	layout.setStyle (s4, 3, 4);
	assertEquals(s1, layout.getStyle(0));
	assertEquals(s1, layout.getStyle(1));
	assertEquals(s2, layout.getStyle(2));
	assertEquals(s4, layout.getStyle(3));
	assertEquals(s4, layout.getStyle(4));
	assertEquals(s3, layout.getStyle(5));
	layout.dispose();

	layout = new TextLayout (display);
	layout.setText("aabbcc");
	layout.setStyle (s1, 0, 1);
	layout.setStyle (s2, 2, 3);
	layout.setStyle (s3, 4, 5);
	layout.setStyle (s4, 1, 4);
	assertEquals(s1, layout.getStyle(0));
	assertEquals(s4, layout.getStyle(1));
	assertEquals(s4, layout.getStyle(2));
	assertEquals(s4, layout.getStyle(3));
	assertEquals(s4, layout.getStyle(4));
	assertEquals(s3, layout.getStyle(5));
	layout.dispose();

	layout = new TextLayout (display);
	layout.setText("aabbcc");
	layout.setStyle (s1, 0, 0);
	layout.setStyle (s2, 1, 4);
	layout.setStyle (s3, 5, 5);
	layout.setStyle (s4, 2, 3);
	assertEquals(s1, layout.getStyle(0));
	assertEquals(s2, layout.getStyle(1));
	assertEquals(s4, layout.getStyle(2));
	assertEquals(s4, layout.getStyle(3));
	assertEquals(s2, layout.getStyle(4));
	assertEquals(s3, layout.getStyle(5));
	layout.dispose();

	layout = new TextLayout (display);
	layout.setText("aabbcc");
	layout.setStyle (s1, 0, 1);
	layout.setStyle (s2, 2, 3);
	layout.setStyle (s3, 4, 5);
	layout.setStyle (s4, 0, 3);
	assertEquals(s4, layout.getStyle(0));
	assertEquals(s4, layout.getStyle(1));
	assertEquals(s4, layout.getStyle(2));
	assertEquals(s4, layout.getStyle(3));
	assertEquals(s3, layout.getStyle(4));
	assertEquals(s3, layout.getStyle(5));
	layout.dispose();

	layout = new TextLayout (display);
	layout.setText("aabbcc");
	layout.setStyle (s1, 0, 0);
	layout.setStyle (s2, 1, 4);
	layout.setStyle (s3, 5, 5);
	layout.setStyle (s4, 2, 4);
	assertEquals(s1, layout.getStyle(0));
	assertEquals(s2, layout.getStyle(1));
	assertEquals(s4, layout.getStyle(2));
	assertEquals(s4, layout.getStyle(3));
	assertEquals(s4, layout.getStyle(4));
	assertEquals(s3, layout.getStyle(5));
	layout.dispose();

	layout = new TextLayout (display);
	layout.setText("aabbcc");
	layout.setStyle (s1, 0, 0);
	layout.setStyle (s2, 1, 4);
	layout.setStyle (s3, 5, 5);
	layout.setStyle (s4, 1, 3);
	assertEquals(s1, layout.getStyle(0));
	assertEquals(s4, layout.getStyle(1));
	assertEquals(s4, layout.getStyle(2));
	assertEquals(s4, layout.getStyle(3));
	assertEquals(s2, layout.getStyle(4));
	assertEquals(s3, layout.getStyle(5));
	layout.dispose();

	layout = new TextLayout (display);
	layout.setText("aabbcc");
	layout.setStyle (s1, 0, 1);
	layout.setStyle (s2, 2, 3);
	layout.setStyle (s3, 4, 5);
	layout.setStyle (null, 0, 5);
	assertNull(layout.getStyle(0));
	assertNull(layout.getStyle(1));
	assertNull(layout.getStyle(2));
	assertNull(layout.getStyle(3));
	assertNull(layout.getStyle(4));
	assertNull(layout.getStyle(5));
	layout.dispose();

	layout = new TextLayout (display);
	layout.setText("aabbcc");
	layout.setStyle (s1, 0, 1);
	layout.setStyle (s2, 2, 3);
	layout.setStyle (s3, 4, 5);
	layout.setStyle (s4, 0, 5);
	assertEquals(s4, layout.getStyle(0));
	assertEquals(s4, layout.getStyle(1));
	assertEquals(s4, layout.getStyle(2));
	assertEquals(s4, layout.getStyle(3));
	assertEquals(s4, layout.getStyle(4));
	assertEquals(s4, layout.getStyle(5));
	layout.dispose();

	layout = new TextLayout (display);
	layout.setText("aabbcc");
	layout.setStyle (s1, 2, 2);
	layout.setStyle (s2, 2, 3);
	layout.setStyle (null, 3, 3);
	assertNull(layout.getStyle(0));
	assertNull(layout.getStyle(1));
	assertEquals(s2, layout.getStyle(2));
	assertNull(layout.getStyle(3));
	assertNull(layout.getStyle(4));
	assertNull(layout.getStyle(5));
	layout.dispose();
}

@Test
public void test_getAlignment() {
	TextLayout layout = new TextLayout(display);
	layout.setAlignment(SWT.LEFT);
	assertEquals(SWT.LEFT, layout.getAlignment());
	layout.setAlignment(SWT.CENTER);
	assertEquals(SWT.CENTER, layout.getAlignment());
	layout.setAlignment(SWT.RIGHT);
	assertEquals(SWT.RIGHT, layout.getAlignment());

	layout.setAlignment(SWT.PUSH);
	assertEquals(SWT.RIGHT, layout.getAlignment());

	layout.setAlignment(SWT.CENTER| SWT.PUSH);
	assertEquals(SWT.CENTER, layout.getAlignment());

	layout.setAlignment(SWT.CENTER| SWT.LEFT | SWT.RIGHT);
	assertEquals(SWT.LEFT, layout.getAlignment());

	layout.dispose();
}

@Test
public void test_getOrientation() {
	TextLayout layout = new TextLayout(display);
	layout.setOrientation(SWT.LEFT_TO_RIGHT);
	assertEquals(SWT.LEFT_TO_RIGHT, layout.getOrientation());
	layout.setOrientation(SWT.RIGHT_TO_LEFT);
	assertEquals(SWT.RIGHT_TO_LEFT, layout.getOrientation());

	layout.setOrientation(SWT.PUSH);
	assertEquals(SWT.RIGHT_TO_LEFT, layout.getOrientation());

	layout.setOrientation(SWT.LEFT_TO_RIGHT | SWT.PUSH);
	assertEquals(SWT.LEFT_TO_RIGHT, layout.getOrientation());

	layout.setOrientation(SWT.LEFT_TO_RIGHT | SWT.RIGHT_TO_LEFT);
	assertEquals(SWT.LEFT_TO_RIGHT, layout.getOrientation());

	layout.dispose();
}

@Test
public void test_getText() {
	TextLayout layout = new TextLayout(display);
	String text = "Test";
	layout.setText(text);
	assertEquals(text, layout.getText());
	layout.dispose();
}

@Test
public void test_getLocation() {
	if (SwtTestUtil.isCocoa) {
		// TODO Fix Cocoa failure.
		if (SwtTestUtil.verbose) {
			System.out
					.println("Excluded test_getLocation(org.eclipse.swt.tests.junit.Test_org_eclipse_swt_graphics_TextLayout).");
		}
		return;
	}
	TextLayout layout = new TextLayout(display);
	String text = "AB\u05E9\u05E0";
	layout.setText(text);
	assertEquals(0, layout.getLocation(0, false).x);
	assertEquals(layout.getLocation(0, true).x, layout.getLocation(1, false).x);
	assertEquals(layout.getLocation(2, false).x, layout.getLineBounds(0).width);
	assertEquals(layout.getLocation(2, true).x, layout.getLocation(3, false).x);
	assertEquals(layout.getLocation(3, true).x, layout.getLocation(1, true).x);

	assertEquals(layout.getLocation(4, false).x, layout.getLineBounds(0).width);
	assertEquals(layout.getLocation(4, true).x, layout.getLineBounds(0).width);
	layout.dispose();
}

@Test
public void test_getNextOffset() {
	if (SwtTestUtil.isCocoa) {
		// TODO Fix Cocoa failure.
		if (SwtTestUtil.verbose) {
			System.out
					.println("Excluded test_getNextOffset(org.eclipse.swt.tests.junit.Test_org_eclipse_swt_graphics_TextLayout).");
		}
		return;
	}
	TextLayout layout = new TextLayout(display);
	String text;
	int offset;

	text = "word word word";
	layout.setText(text);
	offset = 0;
	offset = layout.getNextOffset(offset, SWT.MOVEMENT_WORD_END);
	assertEquals(4, offset);
	offset = layout.getNextOffset(offset, SWT.MOVEMENT_WORD_END);
	assertEquals(9, offset);
	offset = layout.getNextOffset(offset, SWT.MOVEMENT_WORD_END);
	assertEquals(14, offset);
	offset = layout.getPreviousOffset(offset, SWT.MOVEMENT_WORD_END);
	assertEquals(9, offset);
	offset = layout.getPreviousOffset(offset, SWT.MOVEMENT_WORD_END);
	assertEquals(4, offset);
	offset = layout.getPreviousOffset(offset, SWT.MOVEMENT_WORD_END);
	assertEquals(0, offset);
	assertEquals(4, layout.getNextOffset(2, SWT.MOVEMENT_WORD_END));
	assertEquals(4, layout.getNextOffset(3, SWT.MOVEMENT_WORD_END));
	assertEquals(9, layout.getNextOffset(8, SWT.MOVEMENT_WORD_END));
	assertEquals(14, layout.getNextOffset(10, SWT.MOVEMENT_WORD_END));
	assertEquals(14, layout.getNextOffset(13, SWT.MOVEMENT_WORD_END));
	assertEquals(14, layout.getNextOffset(14, SWT.MOVEMENT_WORD_END));
	assertEquals(0, layout.getPreviousOffset(0, SWT.MOVEMENT_WORD_END));
	assertEquals(0, layout.getPreviousOffset(4, SWT.MOVEMENT_WORD_END));
	assertEquals(4, layout.getPreviousOffset(5, SWT.MOVEMENT_WORD_END));
	assertEquals(9, layout.getPreviousOffset(10, SWT.MOVEMENT_WORD_END));
	assertEquals(9, layout.getPreviousOffset(11, SWT.MOVEMENT_WORD_END));

	offset = 0;
	offset = layout.getNextOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(5, offset);
	offset = layout.getNextOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(10, offset);
	offset = layout.getNextOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(14, offset);
	offset = layout.getPreviousOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(10, offset);
	offset = layout.getPreviousOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(5, offset);
	offset = layout.getPreviousOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(0, offset);
	assertEquals(5, layout.getNextOffset(2, SWT.MOVEMENT_WORD_START));
	assertEquals(5, layout.getNextOffset(4, SWT.MOVEMENT_WORD_START));
	assertEquals(10, layout.getNextOffset(9, SWT.MOVEMENT_WORD_START));
	assertEquals(14, layout.getNextOffset(10, SWT.MOVEMENT_WORD_START));
	assertEquals(14, layout.getNextOffset(13, SWT.MOVEMENT_WORD_START));
	assertEquals(14, layout.getNextOffset(14, SWT.MOVEMENT_WORD_START));
	assertEquals(0, layout.getPreviousOffset(0, SWT.MOVEMENT_WORD_START));
	assertEquals(0, layout.getPreviousOffset(3, SWT.MOVEMENT_WORD_START));
	assertEquals(0, layout.getPreviousOffset(4, SWT.MOVEMENT_WORD_START));
	assertEquals(0, layout.getPreviousOffset(5, SWT.MOVEMENT_WORD_START));
	assertEquals(5, layout.getPreviousOffset(6, SWT.MOVEMENT_WORD_START));



	text = "AB \u05E9\u05E0 CD\nHello";
	layout.setText(text);
	offset = 0;
	offset = layout.getNextOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(3, offset);
	offset = layout.getNextOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(6, offset);
	offset = layout.getNextOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(8, offset);
	offset = layout.getPreviousOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(6, offset);
	offset = layout.getPreviousOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(3, offset);
	offset = layout.getPreviousOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(0, offset);
	offset = 7;
	offset = layout.getNextOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(8, offset);
	offset = layout.getNextOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(9, offset);
	offset = layout.getNextOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(text.length(), offset);
	offset = layout.getPreviousOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(9, offset);
	offset = layout.getPreviousOffset(offset, SWT.MOVEMENT_WORD_START);
	assertEquals(8, offset);
	offset = layout.getNextOffset(offset, SWT.MOVEMENT_CLUSTER);
	assertEquals(9, offset);
	offset = layout.getNextOffset(offset, SWT.MOVEMENT_CLUSTER);
	assertEquals(10, offset);
	offset = layout.getPreviousOffset(offset, SWT.MOVEMENT_CLUSTER);
	assertEquals(9, offset);
	offset = layout.getPreviousOffset(offset, SWT.MOVEMENT_CLUSTER);
	assertEquals(8, offset);
	offset = layout.getPreviousOffset(offset, SWT.MOVEMENT_CLUSTER);
	assertEquals(7, offset);
	for (int i = 0; i < text.length(); i++) {
		assertEquals(i+1, layout.getNextOffset(i, SWT.MOVEMENT_CLUSTER));
	}
	for (int i = text.length(); i > 0; i--) {
		assertEquals(i-1, layout.getPreviousOffset(i, SWT.MOVEMENT_CLUSTER));
	}
	layout.dispose();
}

@Test
public void test_getNextOffset2() {
	if (SwtTestUtil.isGTK||SwtTestUtil.isCocoa) {
		//TODO Fix GTK and Cocoa failure.
		if (SwtTestUtil.verbose) {
			System.out.println("Excluded test_getNextOffset2(org.eclipse.swt.tests.junit.Test_org_eclipse_swt_graphics_TextLayout)");
		}
		return;
	}
	//Text thai cluster separate so it can be excluded
	//for gtk, testing machine (rhel4) is too old to
	//support thai.

	TextLayout layout = new TextLayout(display);
	layout.setText("A\u0E19\u0E49\u0E33B");
	String[] messages = {"no segments", "segments", "segments (duplicate at 0)", "segments (duplicate at 1)", "segments (duplicate at 2)",
						"segments (duplicate at 3)", "segments (duplicate at 4)", "segments (duplicate at 5)"};
//    int[][] segments = {null, {0, 1, 2, 3, 4, 5}, {0, 0, 1, 2, 3, 4, 5}, {0, 1, 1, 2, 3, 4, 5}, {0, 1, 2, 2, 3, 4, 5}, {0, 1, 2, 3, 3, 4, 5},
//            			{0, 1, 2, 3, 4, 4, 5}, {0, 1, 2, 3, 4, 5, 5}};

	int[][] segments = {null};

	for (int i = 0; i < segments.length; i++) {
		String m = messages[i];
		layout.setSegments(segments[i]);
		assertEquals(1, layout.getNextOffset(0, SWT.MOVEMENT_CLUSTER), m);
		assertEquals(4, layout.getNextOffset(1, SWT.MOVEMENT_CLUSTER), m);
		assertEquals(5, layout.getNextOffset(4, SWT.MOVEMENT_CLUSTER), m);
		assertEquals(4, layout.getPreviousOffset(5, SWT.MOVEMENT_CLUSTER), m);
		assertEquals(1, layout.getPreviousOffset(4, SWT.MOVEMENT_CLUSTER), m);
		assertEquals(0, layout.getPreviousOffset(1, SWT.MOVEMENT_CLUSTER), m);
	}
	layout.dispose();
}

@Test
public void test_getLineSpacing() {
	TextLayout layout = new TextLayout(display);
	layout.setSpacing(10);
	assertEquals(10, layout.getSpacing());
	layout.setSpacing(Short.MAX_VALUE);
	assertEquals(Short.MAX_VALUE, layout.getSpacing());
	layout.setSpacing(50);
	assertEquals(50, layout.getSpacing());
	assertThrows(IllegalArgumentException.class, ()->layout.setSpacing(-1));
	assertEquals(50, layout.getSpacing());
	layout.setSpacing(0);
	assertEquals(0, layout.getSpacing());
	layout.dispose();
}

@Test
public void test_getOffset() {
	boolean isCocoa = SwtTestUtil.isCocoa;
	if (isCocoa) {
		// TODO Fix Cocoa failure.
		if (SwtTestUtil.verbose) {
			System.out
					.println("Partially excluded test_getOffset(org.eclipse.swt.tests.junit.Test_org_eclipse_swt_graphics_TextLayout).");
		}
	}
	TextLayout layout = new TextLayout(display);
	String text = "AB \u05E9\u05E0 CD\nHello";
	layout.setText(text);
	int[] trailing = new int[1];

	assertEquals(0, layout.getOffset(0, 0, trailing));
	assertEquals(0, trailing[0]);
	Point point = layout.getLocation(0, true);
	assertEquals(1, layout.getOffset(point.x + 1, 0, trailing));
	assertEquals(0, trailing[0]);
	point = layout.getLocation(1, false);
	assertEquals(0, layout.getOffset(point.x - 1, 0, trailing));
	assertEquals(1, trailing[0]);
	point = layout.getLocation(2, true);
	assertEquals(4, layout.getOffset(point.x + 1, 0, trailing));
	assertEquals(1, trailing[0]);
	point = layout.getLocation(4, true);
	assertEquals(2, layout.getOffset(point.x - 1, 0, trailing));
	assertEquals(1, trailing[0]);
	point = layout.getLocation(4, false);
	assertEquals(3, layout.getOffset(point.x + 1, 0, trailing));
	assertEquals(1, trailing[0]);

	Rectangle bounds = layout.getBounds();
	layout.setWidth(bounds.width + 100);
	layout.setAlignment(SWT.CENTER);

	assertEquals(0, layout.getOffset(0, 0, trailing));
	assertEquals(0, trailing[0]);
	point = layout.getLocation(0, true);
	assertEquals(1, layout.getOffset(point.x + 1, 0, trailing));
	assertEquals(0, trailing[0]);
	point = layout.getLocation(1, false);
	assertEquals(0, layout.getOffset(point.x - 1, 0, trailing));
	assertEquals(1, trailing[0]);
	point = layout.getLocation(2, true);
	assertEquals(4, layout.getOffset(point.x + 1, 0, trailing));
	assertEquals(1, trailing[0]);
	point = layout.getLocation(4, true);
	assertEquals(2, layout.getOffset(point.x - 1, 0, trailing));
	assertEquals(1, trailing[0]);
	point = layout.getLocation(4, false);
	assertEquals(3, layout.getOffset(point.x + 1, 0, trailing));
	assertEquals(1, trailing[0]);

	layout.setAlignment(SWT.RIGHT);

	assertEquals(0, layout.getOffset(0, 0, trailing));
	assertEquals(0, trailing[0]);
	point = layout.getLocation(0, true);
	assertEquals(1, layout.getOffset(point.x + 1, 0, trailing));
	assertEquals(0, trailing[0]);
	point = layout.getLocation(1, false);
	assertEquals(0, layout.getOffset(point.x - 1, 0, trailing));
	assertEquals(1, trailing[0]);
	point = layout.getLocation(2, true);
	assertEquals(4, layout.getOffset(point.x + 1, 0, trailing));
	assertEquals(1, trailing[0]);
	point = layout.getLocation(4, true);
	assertEquals(2, layout.getOffset(point.x - 1, 0, trailing));
	if (!isCocoa)
		assertEquals(1, trailing[0]);
	point = layout.getLocation(4, false);
	assertEquals(3, layout.getOffset(point.x + 1, 0, trailing));
	assertEquals(1, trailing[0]);

	text = "Text";
	layout.setText(text);
	int width = layout.getBounds().width;
	layout.setAlignment(SWT.LEFT);
	assertEquals(0, layout.getOffset(1, 0, null));
	assertEquals(text.length()-1, layout.getOffset(width-1, 0, null));
	layout.setWidth(width + 100 );
	layout.setAlignment(SWT.CENTER);
	assertEquals(0, layout.getOffset(1+50, 0, null));
	assertEquals(text.length()-1, layout.getOffset(width-1+50, 0, null));
	layout.setAlignment(SWT.RIGHT);
	assertEquals(0, layout.getOffset(1+100, 0, null));
	assertEquals(text.length()-1, layout.getOffset(width-1+100, 0, null));

	layout.dispose();
}

@Test
public void test_getTabs() {
	TextLayout layout = new TextLayout(display);
	assertNull(layout.getTabs());
	int[] tabs = {8, 18, 28, 38, 50, 80};
	layout.setTabs(tabs);
	int[] result = layout.getTabs();
	assertArrayEquals(tabs, result);
	layout.setTabs(null);
	assertNull(layout.getTabs());
	layout.dispose();
}

@Test
public void test_getTextDirection() {
	if (!SwtTestUtil.isWindows) {
		// TODO Fix GTK and Cocoa failure.
		if (SwtTestUtil.verbose) {
			System.out
					.println("Excluded test_getTextDirection(org.eclipse.swt.tests.junit.Test_org_eclipse_swt_graphics_TextLayout).");
		}
		return;
	}
	int[] styles = {SWT.LEFT_TO_RIGHT, SWT.RIGHT_TO_LEFT, SWT.NONE, -1};
	int n = styles.length;
	int prevDirection = SWT.NONE;
	TextLayout layout = new TextLayout(display);
	for (int i = 0; i < n; i++) {
		int orientation = styles[i];
		if (orientation != -1) {
			layout.setOrientation(orientation);
			if (orientation != 0) prevDirection = orientation;
		}
		for (int j = n - 1; j >= 0; j--) {
			int direction = styles[j];
			if (direction != -1) {
				layout.setTextDirection(direction);
			}
			if (direction == SWT.NONE || direction == -1) {
				assertEquals(layout.getTextDirection(), prevDirection);
			} else {
				prevDirection = direction;
				assertEquals(layout.getTextDirection(), direction);
			}
		}
	}
	layout.dispose();
}

/**
 * Bug 568740 - [Win32] TextLayout renders underscore, strikeout and border only on last line
 */
@Test
public void test_bug568740_multilineTextStyle() {
	Font font = null;
	Image image = null;
	final TextLayout layout = new TextLayout(display);
	int offset = 10;
	try {
		layout.setFont(font);
		layout.setText("first line\nsecond line");

		// The test has one multi-line style containing all the problematic properties
		// in different colors and a second control style with other colors at the
		// end of the second line. Searching for the colors anywhere would even work
		// before the bug was fixed. So we search only in the area of the first line and
		// if we find any of the control colors we know the search area was calculated
		// wrong.

		TextStyle style = new TextStyle();
		style.borderStyle = SWT.BORDER_DOT;
		style.borderColor = display.getSystemColor(SWT.COLOR_BLUE);
		style.underline = true;
		style.underlineColor = display.getSystemColor(SWT.COLOR_GREEN);
		style.strikeout = true;
		style.strikeoutColor = display.getSystemColor(SWT.COLOR_RED);
		layout.setStyle(style, 2, 14);

		TextStyle controlStyle = new TextStyle(style);
		controlStyle.borderColor = display.getSystemColor(SWT.COLOR_DARK_BLUE);
		controlStyle.underlineColor = display.getSystemColor(SWT.COLOR_DARK_GREEN);
		controlStyle.strikeoutColor = display.getSystemColor(SWT.COLOR_DARK_RED);
		layout.setStyle(controlStyle, 15, 23);

		font = new Font(display, SwtTestUtil.testFontName, 16, SWT.NORMAL);
		final ImageGcDrawer gcDrawer = (gc, width, height) -> {
			gc.setBackground(display.getSystemColor(SWT.COLOR_WHITE));
			gc.fillRectangle(0, 0, width, height);
			gc.setAntialias(SWT.OFF); // aa can change colors and break the test in worst case
			layout.draw(gc, offset, offset);
		};
		image = new Image(display, gcDrawer, 200, 100);
		image.getImageData(); // ensures that the ImageGcDrawer is executed immediately

		Rectangle firstLineBounds = layout.getLineBounds(0);
		Rectangle searchRangeBorder = new Rectangle(0, 0, image.getBounds().width, offset + (int)(firstLineBounds.height * 0.3));
		Rectangle searchRangeStrike = new Rectangle(0, 0, image.getBounds().width, offset + (int)(firstLineBounds.height * 1.0));
		Rectangle searchRangeUnder = new Rectangle(0, 0, image.getBounds().width, offset + (int)(firstLineBounds.height * 1.3));

		assertFalse(SwtTestUtil.hasPixel(image, display.getSystemColor(SWT.COLOR_DARK_BLUE), searchRangeBorder));
		assertTrue(SwtTestUtil.hasPixel(image, display.getSystemColor(SWT.COLOR_BLUE), searchRangeBorder));

		assertFalse(SwtTestUtil.hasPixel(image, display.getSystemColor(SWT.COLOR_DARK_RED), searchRangeStrike));
		assertTrue(SwtTestUtil.hasPixel(image, display.getSystemColor(SWT.COLOR_RED), searchRangeStrike));

		assertFalse(SwtTestUtil.hasPixel(image, display.getSystemColor(SWT.COLOR_DARK_GREEN), searchRangeUnder));
		assertTrue(SwtTestUtil.hasPixel(image, display.getSystemColor(SWT.COLOR_GREEN), searchRangeUnder));
	} finally {
		if (layout != null)
			layout.dispose();
		if (image != null)
			image.dispose();
		if (font != null)
			font.dispose();
	}
}

/**
 * Draw the layout on a new image and return it - note the Image needs to be
 * disposed by caller.
 */
private Image draw(TextLayout layout, int antialias) {
	Rectangle rect = layout.getBounds();
	final ImageGcDrawer gcDrawer = (gc, height, width) -> {
		gc.setBackground(display.getSystemColor(SWT.COLOR_WHITE));
		gc.fillRectangle(0, 0, width, height);
		gc.setAntialias(antialias);
		layout.draw(gc, 0, 0);
	};
	Image image = new Image(display, gcDrawer, rect.width, rect.height);
	image.getImageData(); // ensures that the ImageGcDrawer is executed immediately

	return image;
}

/**
 * Draw the input and return a 2d array (indexed [x][y]) of all the pixel
 * values.
 */
private int[][] draw(String input, int antialias) {
	Font font = null;
	Image image = null;
	TextLayout layout = null;
	try {
		// These tests need to use fixed width font to make sure that kerning doesn't
		// make repeated characters overlap.
		font = new Font(display, SwtTestUtil.testFontNameFixedWidth, 16, SWT.NORMAL);

		layout = new TextLayout(display);
		layout.setFont(font);
		layout.setText(input);
		image = draw(layout, antialias);
//		SwtTestUtil.debugDisplayImage(image);
		assertTrue(SwtTestUtil.hasPixelNotMatching(image, display.getSystemColor(SWT.COLOR_WHITE), image.getBounds()));
		return SwtTestUtil.getAllPixels(image);

	} finally {
		if (layout != null)
			layout.dispose();
		if (image != null)
			image.dispose();
		if (font != null)
			font.dispose();
	}
}

private void check(String input, int repeat, int antialias) {
	// First draw the short version of the text
	int[][] pixelsOnce = draw(input, antialias);
	// Then draw it repeated however many times needed
	int[][] pixelsRepeated = draw(input.repeat(repeat), antialias);

	// Then compare the drawn short version again and again with each iteration of the repeated version
	for (int i = 0; i < repeat; i++) {
		// Ignore the first and last column in the short version because Windows will tend
		// to draw characters together a little even with fixed width fonts.
		for (int x = 1; x < pixelsOnce.length - 1; x++) {
			try {
				int[] extepectedColumn = pixelsOnce[x];
				int[] actualColumn = pixelsRepeated[x + pixelsOnce.length * i];
				if (Arrays.equals(extepectedColumn, actualColumn)) {
					continue;
				}
				for (int y = 0; y < extepectedColumn.length; y++) {
					SwtTestUtil.assertSimilarBrightness("", extepectedColumn[y], actualColumn[y]);
				}
			} catch (AssertionError e) {
				// When this assertion fails it can be useful to debug it by displaying the two
				// image parts so that the SwtTestUtil.assertSimilarBrightness can be tuned if needed
				// debugCompareTwoImages(pixelsOnce, pixelsRepeated, i);
				throw e;
			}
		}
	}

	// Make sure there are no leftover pixels
	assertEquals(repeat * pixelsOnce.length, pixelsRepeated.length);
}

// Only used when debugging, see catch block above
@SuppressWarnings("unused")
private void debugCompareTwoImages(int[][] pixelsOnce, int[][] pixelsRepeated, int offsetInRepeated) {
	Image expected = SwtTestUtil.createImage(pixelsOnce, 0, pixelsOnce.length);
	try {
		Image actual = SwtTestUtil.createImage(pixelsRepeated, pixelsOnce.length * offsetInRepeated,
				pixelsOnce.length);
		try {
			SwtTestUtil.debugDisplayDifferences(expected, actual);
		} finally {
			actual.dispose();
		}
	} finally {
		expected.dispose();
	}
}

private void check(String input, int repeat) {
	// Run with antialias in multiple modes as it causes different rendering engines
	// to be used (GDI or GDI+)
	check(input, repeat, SWT.DEFAULT);
	check(input, repeat, SWT.ON);
	check(input, repeat, SWT.OFF);
}


/**
 * Bug 23406 - [Win32] TextLayout does not draw lines that are too long
 *
 * This code tests org.eclipse.swt.graphics.TextLayout.splitLongRun(StyleItem) - however
 * to make it easier to debug the test to see what is happening, try reducing
 * org.eclipse.swt.graphics.TextLayout.MAX_RUN_LENGTH and MAX_SEARCH_RUN_BREAK
 * to smaller values so that the splitting happens over shorter runs of text.
 */
@Test
public void test_bug23406_longLines() {
	if (!SwtTestUtil.isWindows) {
		// TODO This test was written for the platform specific parts of TextLayout and
		// on Linux (and possibly mac)
		// the size of images needed to run the tests causes failures.
		if (SwtTestUtil.verbose) {
			System.out.println(
					"Excluded test_bug23406_longLines(org.eclipse.swt.tests.junit.Test_org_eclipse_swt_graphics_TextLayout).");
		}
		return;
	}

	// These first two checks really test the test works fine and
	// should pass with or without the fix to Bug 23406
	check("A", 100);
	check("AV", 100);

	check("A", 100000);
	check("A A", 30000);
	// This is a single code point, if this gets split then the drawing is corrupted
	String crocodile = "\uD83D\uDC0A";
	check(crocodile, 30000);
	// This contains single glyphs requiring multiple characters, if those groups of
	// characters gets split then the drawing is corrupted
	// "This is the best computer program." translated into Thai:
	// "นี่คือโปรแกรมคอมพิวเตอร์ที่ดีที่สุด" then encoded so that java file encoding
	// errors can't corrupt it.
	String bestProgramInThai = "\u0E19\u0E35\u0E48\u0E04\u0E37\u0E2D\u0E42\u0E1B\u0E23\u0E41\u0E01\u0E23\u0E21\u0E04"
			+ "\u0E2D\u0E21\u0E1E\u0E34\u0E27\u0E40\u0E15\u0E2D\u0E23\u0E4C\u0E17\u0E35\u0E48\u0E14\u0E35\u0E17\u0E35\u0E48\u0E2A\u0E38\u0E14";
	check(bestProgramInThai, 1000);
}

@Test
public void test_Bug579335_win32_StyledText_LongLine() {
	if (!SwtTestUtil.isWindows) {
		// TODO This test was written for the platform specific parts of TextLayout and
		// on Linux (and possibly mac)
		// the size of images needed to run the tests causes failures.
		if (SwtTestUtil.verbose) {
			System.out.println(
					"Excluded test_Bug579335_win32_StyledText_LongLine(org.eclipse.swt.tests.junit.Test_org_eclipse_swt_graphics_TextLayout).");
		}
		return;
	}

	Font font = null;
	Image image = null;
	TextLayout layout = null;

	try {
		font = new Font(display, SwtTestUtil.testFontName, 16, SWT.NORMAL);

		layout = new TextLayout(display);
		layout.setFont(font);
		layout.setText("a".repeat(33000));
		Color red = display.getSystemColor(SWT.COLOR_RED);
		Color white = display.getSystemColor(SWT.COLOR_WHITE);
		Color green = display.getSystemColor(SWT.COLOR_GREEN);
		TextStyle redStyle = new TextStyle(font, red, white);
		TextStyle greenStyle = new TextStyle(font, green, white);

		image = draw(layout, SWT.DEFAULT);

		// reset for next test
		image.dispose();
		layout.setStyle(redStyle, 7, 7);
		layout.setStyle(greenStyle, 8, 8 + 32909 - 1);

		image = draw(layout, SWT.DEFAULT);

		// reset for next test
		image.dispose();
		layout.setStyle(null, 0, 33000 - 1);

		layout.setStyle(greenStyle, 2, 2 + 16000 - 1);
		image = draw(layout, SWT.DEFAULT);

		// reset for next test
		image.dispose();
		layout.setStyle(null, 0, 33000 - 1);

		layout.setStyle(redStyle, 0, 0 + 1 - 1);
		layout.setStyle(greenStyle, 1, 1 + 32916 - 1);
		image = draw(layout, SWT.DEFAULT);

//		 SwtTestUtil.debugDisplayImage(image);
	} finally {

		if (layout != null)
			layout.dispose();
		if (image != null)
			image.dispose();
		if (font != null)
			font.dispose();
	}
}

@Test
public void test_wordOffsetsKeepSurrogatePairs() {
	TextLayout layout = new TextLayout(display);
	try {
		layout.setText("a\uD83D\uDE00b");
		for (int movement : new int[] { SWT.MOVEMENT_WORD, SWT.MOVEMENT_WORD_START }) {
			assertNotEquals(2, layout.getNextOffset(1, movement));
			assertNotEquals(2, layout.getPreviousOffset(3, movement));
		}
	} finally {
		layout.dispose();
	}
}
}
