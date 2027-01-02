/*******************************************************************************
 * Copyright (c) 2024, 2026 Yatta Solutions and others
 *
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Yatta Solutions - initial API and implementation
 *******************************************************************************/
package org.eclipse.swt.graphics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.swt.*;
import org.eclipse.swt.internal.*;
import org.eclipse.swt.internal.win32.*;
import org.eclipse.swt.widgets.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

@ExtendWith(PlatformSpecificExecutionExtension.class)
@ExtendWith(WithMonitorSpecificScalingExtension.class)
class TextLayoutWin32Tests {
	final static String text = "This is a text for testing.";
	private static final String MONOSPACED_FONT = "Courier New";
	private static final int TAB_STOP_TOLERANCE_IN_POINTS = 2;

	@Test
	public void testGetBoundPublicAPIshouldReturnTheSameValueRegardlessOfZoomLevel() {
		Display display = Display.getDefault();

		final TextLayout layout = new TextLayout(display);
		GCData unscaledData = new GCData();
		unscaledData.nativeZoom = DPIUtil.getNativeDeviceZoom();
		GC gc = GC.win32_new(display, unscaledData);
		layout.draw(gc, 10, 10);
		Rectangle unscaledBounds = layout.getBounds();

		int scalingFactor = 2;
		int newZoom = DPIUtil.getNativeDeviceZoom() * scalingFactor;
		GCData scaledData = new GCData();
		scaledData.nativeZoom = newZoom;
		GC scaledGc = GC.win32_new(display, scaledData);
		layout.draw(scaledGc, 10, 10);
		Rectangle scaledBounds = layout.getBounds();

		assertEquals(unscaledBounds, scaledBounds, "The public API for getBounds should give the same result for any zoom level");
	}

	@Test
	public void testCalculateGetBoundsWithVerticalIndent() {
		Display display = Display.getDefault();
		Shell shell = new Shell(display);

		TextLayout layout = new TextLayout(display);
		layout.setVerticalIndent(16);
		layout.setText(text);
		Rectangle unscaledBounds = layout.getBounds();

		int scalingFactor = 2;
		int newZoom = DPIUtil.getNativeDeviceZoom() * scalingFactor;
		DPITestUtil.changeDPIZoom(shell, newZoom);
		TextLayout scaledLayout = new TextLayout(display);
		scaledLayout.setVerticalIndent(16);
		scaledLayout.setText(text);
		Rectangle scaledBounds = scaledLayout.getBounds();

		assertNotEquals(layout.nativeZoom, scaledLayout.nativeZoom, "The native zoom for the TextLayouts must differ");
		assertEquals(unscaledBounds.height, scaledBounds.height, 1, "The public API for getBounds with vertical indent > 0 should give a similar result for any zoom level");
	}

	@ParameterizedTest
	@ValueSource(ints = { 100, 125, 150, 175, 200 })
	public void testTabAfterSpacesReachesTheNextTabStop(int zoom) {
		Display display = Display.getDefault();
		assumeTrue(isFontInstalled(display, MONOSPACED_FONT), MONOSPACED_FONT + " is not installed");

		List<String> violations = new ArrayList<>();
		for (int fontHeight = 8; fontHeight <= 20; fontHeight++) {
			Font font = Font.win32_new(new Font(display, MONOSPACED_FONT, fontHeight, SWT.NORMAL), zoom);
			for (int tabLength : new int[] { 2, 3, 4, 8 }) {
				String spaces = " ".repeat(tabLength);
				// StyledText derives its single tab stop from the width of a run of spaces
				int[] tabs = { boundsWidth(display, font, null, tabLength, spaces) };
				// a tab after one, two and three tab widths of spaces
				for (int stops = 1; stops <= 3; stops++) {
					int spacesThenTab = boundsWidth(display, font, tabs, tabLength, spaces.repeat(stops) + "\t");
					int nextStop = boundsWidth(display, font, tabs, tabLength, spaces.repeat(stops + 1));
					if (Math.abs(spacesThenTab - nextStop) > TAB_STOP_TOLERANCE_IN_POINTS) {
						violations.add(fontHeight + "pt with tab length " + tabLength + " after " + stops * tabLength
								+ " spaces: width " + spacesThenTab + " instead of " + nextStop);
					}
				}
			}
		}

		assertTrue(violations.isEmpty(), "A tab placed exactly on a tab stop must advance to the next one, but at zoom "
				+ zoom + "% it did not for " + violations);
	}

	@ParameterizedTest
	@ValueSource(ints = { 100, 125, 150, 175, 200 })
	public void testMergedTabsPastTheLastStopLandOnTheDefinedStops(int zoom) {
		Display display = Display.getDefault();
		Font font = Font.win32_new(display.getSystemFont(), zoom);
		// Stops continue at the width of the last interval: 10, 20, 30 and 10, 25, 40, 55
		assertEquals(30, mergedTabsEnd(display, font, new int[] { 10 }, 3), "zoom " + zoom + "%");
		assertEquals(55, mergedTabsEnd(display, font, new int[] { 10, 25 }, 4), "zoom " + zoom + "%");
	}

	@ParameterizedTest
	@ValueSource(ints = { 100, 125, 150, 175, 200, 225, 250 })
	public void testLineIsNotSmallerThanFont(int zoom) {
		Display display = Display.getDefault();
		assumeTrue(isFontInstalled(display, MONOSPACED_FONT), MONOSPACED_FONT + " is not installed");

		List<String> violations = new ArrayList<>();
		for (int fontHeight = 6; fontHeight <= 30; fontHeight++) {
			Font font = Font.win32_new(new Font(display, MONOSPACED_FONT, fontHeight, SWT.NORMAL), zoom);
			int lineHeight = DPIUtil.pointToPixel(lineHeight(display, font, null), zoom);
			int glyphHeight = fontHeightInPixels(display, font, zoom);
			if (lineHeight < glyphHeight) {
				violations.add(fontHeight + "pt: line " + lineHeight + "px, font " + glyphHeight + "px");
			}
		}
		assertTrue(violations.isEmpty(), "Glyphs are cut off at zoom " + zoom + "%: " + violations);
	}

	@ParameterizedTest
	@ValueSource(ints = { 100, 125, 150, 175, 200, 225, 250 })
	public void testFixedLineMetricsKeepLineHeight(int zoom) {
		Display display = Display.getDefault();
		assumeTrue(isFontInstalled(display, MONOSPACED_FONT), MONOSPACED_FONT + " is not installed");

		for (int fontHeight = 6; fontHeight <= 30; fontHeight++) {
			Font font = Font.win32_new(new Font(display, MONOSPACED_FONT, fontHeight, SWT.NORMAL), zoom);
			TextLayout layout = new TextLayout(display);
			layout.setFont(font);
			layout.setText(text);
			FontMetrics metrics = layout.getLineMetrics(0);
			int height = layout.getBounds().height;
			layout.dispose();
			assertEquals(height, lineHeight(display, font, metrics), fontHeight + "pt at zoom " + zoom + "%");
		}
	}

	@ParameterizedTest
	@ValueSource(ints = { 100, 125, 150, 175, 200, 225, 250 })
	public void testUnderlineIsNotCoveredByNextLine(int zoom) {
		Display display = Display.getDefault();
		assumeTrue(isFontInstalled(display, MONOSPACED_FONT), MONOSPACED_FONT + " is not installed");

		int lines = 8;
		List<String> violations = new ArrayList<>();
		for (int fontHeight = 6; fontHeight <= 16; fontHeight++) {
			Font font = Font.win32_new(new Font(display, MONOSPACED_FONT, fontHeight, SWT.NORMAL), zoom);
			TextLayout layout = new TextLayout(display);
			layout.setFont(font);
			layout.setText("aaaa");
			TextStyle style = new TextStyle(font, null, null);
			style.underline = true;
			layout.setStyle(style, 0, 3);
			Rectangle bounds = layout.getBounds();
			// Paint like StyledText: line by line, each one filling its background first
			Image image = new Image(display, (gc, width, height) -> {
				for (int line = 0; line < lines; line++) {
					gc.fillRectangle(0, line * bounds.height, width, bounds.height);
					layout.draw(gc, 0, line * bounds.height);
				}
			}, bounds.width, lines * bounds.height);
			int underlines = countUnderlines(image.getImageData(zoom), DPIUtil.pointToPixel(bounds.width, zoom) * 3 / 4);
			if (underlines != lines) violations.add(fontHeight + "pt: " + underlines + " of " + lines);
			image.dispose();
			layout.dispose();
		}
		assertTrue(violations.isEmpty(), "Missing underlines at zoom " + zoom + "%: " + violations);
	}

	/** Counts the groups of adjacent pixel rows that contain a dark run of at least the given length. */
	private static int countUnderlines(ImageData data, int minLength) {
		int count = 0;
		boolean previous = false;
		for (int y = 0; y < data.height; y++) {
			int run = 0, longest = 0;
			for (int x = 0; x < data.width; x++) {
				RGB rgb = data.palette.getRGB(data.getPixel(x, y));
				run = rgb.red + rgb.green + rgb.blue < 3 * 128 ? run + 1 : 0;
				longest = Math.max(longest, run);
			}
			boolean underline = longest >= minLength;
			if (underline && !previous) count++;
			previous = underline;
		}
		return count;
	}

	private static int lineHeight(Display display, Font font, FontMetrics fixedMetrics) {
		TextLayout layout = new TextLayout(display);
		try {
			layout.setFont(font);
			layout.setFixedLineMetrics(fixedMetrics);
			layout.setText(text);
			return layout.getBounds().height;
		} finally {
			layout.dispose();
		}
	}

	private static int fontHeightInPixels(Display display, Font font, int zoom) {
		long hDC = display.internal_new_GC(null);
		long oldFont = OS.SelectObject(hDC, SWTFontProvider.getFontHandle(font, zoom));
		TEXTMETRIC metrics = new TEXTMETRIC();
		OS.GetTextMetrics(hDC, metrics);
		OS.SelectObject(hDC, oldFont);
		display.internal_dispose_GC(hDC, null);
		return metrics.tmAscent + metrics.tmDescent;
	}

	private static int mergedTabsEnd(Display display, Font font, int[] tabs, int tabCount) {
		// Consecutive tabs are only merged into one run once the text has more than TextLayout.TOO_MANY_RUNS items
		String content = "a\t".repeat(TextLayout.TOO_MANY_RUNS) + "\n" + "\t".repeat(tabCount) + "X";
		TextLayout layout = new TextLayout(display);
		try {
			layout.setFont(font);
			layout.setTabs(tabs);
			layout.setText(content);
			return layout.getLocation(content.lastIndexOf('X'), false).x;
		} finally {
			layout.dispose();
		}
	}

	private static int boundsWidth(Display display, Font font, int[] tabs, int tabLength, String content) {
		TextLayout layout = new TextLayout(display);
		try {
			layout.setFont(font);
			layout.setTabs(tabs);
			layout.setDefaultTabWidth(tabLength);
			layout.setText(content);
			return layout.getBounds().width;
		} finally {
			layout.dispose();
		}
	}

	private static boolean isFontInstalled(Display display, String name) {
		for (FontData fontData : display.getFontList(null, true)) {
			if (name.equalsIgnoreCase(fontData.getName())) {
				return true;
			}
		}
		return false;
	}

}
