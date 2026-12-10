/*******************************************************************************
 * Copyright (c) 2026 vogella GmbH and others.
 *
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/
package org.eclipse.swt.tests.gtk;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.internal.DPIUtil;
import org.eclipse.swt.widgets.Display;
import org.junit.jupiter.api.Test;

@SuppressWarnings("restriction")
public class Test_GtkImage {

	private static final RGB RED = new RGB(255, 0, 0);
	private static final RGB GREEN = new RGB(0, 255, 0);
	private static final RGB BLUE = new RGB(0, 0, 255);

	@Test
	public void test_getImageData_otherZoomOfGcDrawnImageAtFractionalDeviceZoom() {
		Display display = Display.getDefault();
		int originalNativeZoom = DPIUtil.getNativeDeviceZoom();
		try {
			for (int deviceZoom : new int[] { 125, 150, 175, 250 }) {
				DPIUtil.runWithAutoScaleValue(Integer.toString(deviceZoom), () -> {
					DPIUtil.setDeviceZoom(deviceZoom);
					assertScaledEdges(display, deviceZoom, 20, 16);
					assertScaledEdges(display, deviceZoom, 33, 1);
				});
			}
		} finally {
			DPIUtil.setDeviceZoom(originalNativeZoom);
		}
	}

	/**
	 * Paints a red image with a blue last column and a green last row and checks that
	 * both edges survive {@link Image#getImageData(int)} at other zooms.
	 */
	private static void assertScaledEdges(Display display, int deviceZoom, int width, int height) {
		Image image = new Image(display, width, height);
		try {
			GC gc = new GC(image);
			gc.setBackground(new Color(RED));
			gc.fillRectangle(0, 0, width, height);
			gc.setBackground(new Color(BLUE));
			gc.fillRectangle(width - 1, 0, 1, height);
			if (height > 1) {
				gc.setBackground(new Color(GREEN));
				gc.fillRectangle(0, height - 1, width, 1);
			}
			gc.dispose();
			for (int zoom : new int[] { 100, 125, 150, 175, 200, 250 }) {
				ImageData data = image.getImageData(zoom);
				String at = width + "x" + height + " at device zoom " + deviceZoom + ", zoom " + zoom;
				assertEquals(Math.round(width * zoom / 100f), data.width, at);
				assertEquals(Math.round(height * zoom / 100f), data.height, at);
				assertEquals(RED, rgb(data, 0, 0), at + ", first pixel");
				assertEquals(BLUE, rgb(data, data.width - 1, 0), at + ", last column");
				if (height > 1) {
					assertEquals(RED, rgb(data, data.width / 2, data.height / 2), at + ", centre");
					assertEquals(GREEN, rgb(data, 0, data.height - 1), at + ", last row");
				}
			}
		} finally {
			image.dispose();
		}
	}

	private static RGB rgb(ImageData data, int x, int y) {
		return data.palette.getRGB(data.getPixel(x, y));
	}
}
