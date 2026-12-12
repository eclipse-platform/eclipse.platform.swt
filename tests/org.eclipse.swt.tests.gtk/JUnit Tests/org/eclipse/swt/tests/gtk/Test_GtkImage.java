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

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.internal.DPIUtil;
import org.eclipse.swt.widgets.Display;
import org.junit.jupiter.api.Test;

@SuppressWarnings("restriction")
public class Test_GtkImage {

	@Test
	public void test_getImageData_otherZoomOfGcDrawnImageAtFractionalDeviceZoom() {
		Display display = Display.getDefault();
		int originalNativeZoom = DPIUtil.getNativeDeviceZoom();
		try {
			for (int deviceZoom : new int[] { 125, 150 }) {
				DPIUtil.runWithAutoScaleValue(Integer.toString(deviceZoom), () -> {
					DPIUtil.setDeviceZoom(deviceZoom);
					Image image = new Image(display, 20, 16);
					try {
						GC gc = new GC(image);
						gc.setBackground(display.getSystemColor(SWT.COLOR_RED));
						gc.fillRectangle(0, 0, 20, 16);
						gc.dispose();
						for (int zoom : new int[] { 100, 125, 150, 200 }) {
							ImageData data = image.getImageData(zoom);
							String at = "device zoom " + deviceZoom + ", zoom " + zoom;
							assertEquals(20 * zoom / 100, data.width, at);
							assertEquals(16 * zoom / 100, data.height, at);
							assertEquals(new RGB(255, 0, 0), data.palette.getRGB(data.getPixel(data.width / 2, data.height / 2)), at);
						}
					} finally {
						image.dispose();
					}
				});
			}
		} finally {
			DPIUtil.setDeviceZoom(originalNativeZoom);
		}
	}
}
