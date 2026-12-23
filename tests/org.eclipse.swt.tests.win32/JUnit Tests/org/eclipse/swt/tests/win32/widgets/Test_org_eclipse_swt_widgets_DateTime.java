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
package org.eclipse.swt.tests.win32.widgets;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.ImageLoader;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.layout.RowLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.DateTime;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class Test_org_eclipse_swt_widgets_DateTime {

	private Display display;
	private Shell shell;

	@BeforeEach
	void setUp() {
		display = Display.getDefault();
		shell = new Shell(display);
	}

	@AfterEach
	void tearDown() {
		shell.dispose();
		display.dispose();
	}

	@Test
	void dropDownIsLaidOutWhenColorsChangeItsVisualStyles() {
		shell.setLayout(new RowLayout());
		DateTime dateTime = new DateTime(shell, SWT.DATE | SWT.DROP_DOWN);
		shell.pack();
		shell.open();

		for (Color background : new Color[] { new Color(0xFB, 0xF6, 0xE9), null }) {
			dateTime.setBackground(background);
			while (display.readAndDispatch()) {
				// run the deferred layout
			}
			Point preferred = dateTime.computeSize(SWT.DEFAULT, SWT.DEFAULT);
			assertEquals(preferred.x, dateTime.getSize().x, "background=" + background);
		}
	}

	@Test
	void dropDownShowsAllFieldsAfterItsColorsAreReset() {
		shell.setLayout(new RowLayout());
		Button focus = new Button(shell, SWT.PUSH);
		DateTime reset = new DateTime(shell, SWT.DATE | SWT.DROP_DOWN);
		reset.setDate(2026, 11, 3);
		reset.setBackground(new Color(0x2F, 0x2F, 0x2F));
		shell.pack();
		moveShellAwayFromPointer();
		shell.open();
		// the focused field is scrolled into view while the control is too narrow
		reset.setFocus();
		dispatchEvents();
		reset.setBackground(null);
		dispatchEvents();

		DateTime fresh = new DateTime(shell, SWT.DATE | SWT.DROP_DOWN);
		fresh.setDate(2026, 11, 3);
		shell.pack();
		focus.setFocus();
		dispatchEvents();
		Point size = fresh.getSize();
		assertEquals(size.x, reset.getSize().x);
		reset.setSize(size);
		dispatchEvents();
		// the visual styles fade the focus highlight out after the focus has moved
		long deadline = System.currentTimeMillis() + 2000;
		ImageData resetImage, freshImage;
		int different;
		while ((different = differentPixels(resetImage = print(reset, size), freshImage = print(fresh, size))) != 0
				&& System.currentTimeMillis() < deadline) {
			try {
				Thread.sleep(20);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				break;
			}
			dispatchEvents();
		}
		if (different != 0) {
			save(resetImage, "DateTime-reset.png");
			save(freshImage, "DateTime-fresh.png");
		}
		assertEquals(0, different, "different pixels, see the images in target/screenshots");
	}

	/** The visual styles highlight a control under the pointer. */
	private void moveShellAwayFromPointer() {
		Rectangle area = shell.getMonitor().getClientArea();
		int middle = area.y + area.height / 2;
		shell.setLocation(area.x, display.getCursorLocation().y < middle ? middle : area.y);
	}

	private static void save(ImageData image, String name) {
		File directory = new File("target/screenshots");
		directory.mkdirs();
		ImageLoader loader = new ImageLoader();
		loader.data = new ImageData[] { image };
		loader.save(new File(directory, name).getPath(), SWT.IMAGE_PNG);
	}

	private void dispatchEvents() {
		while (display.readAndDispatch()) {
			// run the deferred layout and paint
		}
	}

	private static ImageData print(DateTime dateTime, Point size) {
		Image image = new Image(dateTime.getDisplay(), size.x, size.y);
		try {
			GC gc = new GC(image);
			try {
				dateTime.print(gc);
			} finally {
				gc.dispose();
			}
			return image.getImageData();
		} finally {
			image.dispose();
		}
	}

	private static int differentPixels(ImageData a, ImageData b) {
		int count = 0;
		for (int y = 0; y < a.height; y++) {
			for (int x = 0; x < a.width; x++) {
				if (!a.palette.getRGB(a.getPixel(x, y)).equals(b.palette.getRGB(b.getPixel(x, y)))) count++;
			}
		}
		return count;
	}
}
