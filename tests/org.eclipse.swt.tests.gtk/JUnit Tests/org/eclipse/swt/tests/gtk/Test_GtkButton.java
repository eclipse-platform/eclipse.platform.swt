/*******************************************************************************
 * Copyright (c) 2026 Aleksandar Kurtakov and others.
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.internal.gtk.GTK;
import org.eclipse.swt.internal.gtk4.GTK4;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings("restriction")
public class Test_GtkButton {

	private Display display;
	private Shell shell;

	@BeforeEach
	public void setUp() {
		display = Display.getDefault();
		shell = new Shell(display);
	}

	@AfterEach
	public void tearDown() {
		shell.dispose();
	}

	@Test
	public void test_setImage_checkAndRadioDrawImage() {
		shell.setLayout(new GridLayout());
		Color red = display.getSystemColor(SWT.COLOR_RED);
		Image image = new Image(display, (gc, width, height) -> {
			gc.setBackground(red);
			gc.fillRectangle(0, 0, width, height);
		}, 16, 16);
		try {
			Button[] imageButtons = { new Button(shell, SWT.CHECK), new Button(shell, SWT.RADIO) };
			for (Button imageButton : imageButtons) {
				imageButton.setImage(image);
			}
			shell.pack();
			shell.open();
			processEvents();
			for (Button imageButton : imageButtons) {
				int redPixels = countRedPixels(print(imageButton));
				assertTrue(redPixels >= 16 * 16 / 2, "Image not drawn in " + imageButton + ", red pixels: " + redPixels);
			}
		} finally {
			image.dispose();
		}
	}

	@Test
	public void test_setBackground_keepsCheckAndRadioIndicator() {
		assumeTrue(System.getProperty("org.eclipse.swt.internal.gtk.version", "").startsWith("3."),
				"GTK4 draws the indicator as a separate widget");
		String theme = System.getProperty("org.eclipse.swt.internal.gtk.theme", "");
		assumeTrue(theme.contains("Adwaita") || theme.contains("Yaru"), "Theme without the background workaround");

		shell.setLayout(new GridLayout());
		Button[] buttons = { new Button(shell, SWT.CHECK), new Button(shell, SWT.RADIO) };
		for (Button button : buttons) {
			button.setSelection(true);
			button.setBackground(display.getSystemColor(SWT.COLOR_RED));
		}
		shell.pack();
		shell.open();
		// The indicator fades in, so the first frames do not show it yet
		long end = System.currentTimeMillis() + 500;
		while (System.currentTimeMillis() < end) {
			processEvents();
		}
		for (Button button : buttons) {
			ImageData data = print(button);
			int redPixels = countRedPixels(data);
			assertTrue(redPixels > 0, "Background not applied to " + button);
			assertTrue(redPixels < data.width * data.height / 2,
					"Indicator painted over in " + button + ", red pixels: " + redPixels);
		}
	}

	@Test
	public void test_dispose_clearsWindowDefault() {
		assumeTrue(GTK.GTK4, "GTK3 clears the window default when the button is destroyed");
		Button button = new Button(shell, SWT.PUSH);
		shell.setDefaultButton(button);
		long window = GTK4.gtk_widget_get_root(button.handle);
		assertEquals(button.handle, GTK.gtk_window_get_default_widget(window));
		button.dispose();
		assertEquals(0, GTK.gtk_window_get_default_widget(window));
	}

	@Test
	public void test_dispose_keepsOtherWindowDefault() {
		assumeTrue(GTK.GTK4, "GTK3 clears the window default when the button is destroyed");
		Button defaultButton = new Button(shell, SWT.PUSH);
		Button other = new Button(shell, SWT.PUSH);
		shell.setDefaultButton(defaultButton);
		long window = GTK4.gtk_widget_get_root(defaultButton.handle);
		other.dispose();
		assertEquals(defaultButton.handle, GTK.gtk_window_get_default_widget(window));
	}

	private ImageData print(Button button) {
		Point size = button.getSize();
		Image snapshot = new Image(display, size.x, size.y);
		try {
			GC gc = new GC(snapshot);
			try {
				button.print(gc);
			} finally {
				gc.dispose();
			}
			return snapshot.getImageData();
		} finally {
			snapshot.dispose();
		}
	}

	private int countRedPixels(ImageData data) {
		int redPixels = 0;
		for (int y = 0; y < data.height; y++) {
			for (int x = 0; x < data.width; x++) {
				RGB rgb = data.palette.getRGB(data.getPixel(x, y));
				if (rgb.red > 200 && rgb.green < 60 && rgb.blue < 60) redPixels++;
			}
		}
		return redPixels;
	}

	private void processEvents() {
		while (display.readAndDispatch()) {
		}
	}
}
