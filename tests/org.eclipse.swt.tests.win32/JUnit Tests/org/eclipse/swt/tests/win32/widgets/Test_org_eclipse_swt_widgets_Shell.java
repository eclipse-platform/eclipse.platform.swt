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

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.internal.win32.OS;
import org.eclipse.swt.tests.win32.SwtWin32TestUtil;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings("restriction")
public class Test_org_eclipse_swt_widgets_Shell {

	private static final int WM_GETICON = 0x7F;
	private static final int GCLP_HCURSOR = -12;
	private static final int GCLP_WNDPROC = -24;
	private static final int GCL_STYLE = -26;

	private Display display;
	private Shell shell;

	@BeforeEach
	public void setup() {
		display = new Display();
		shell = new Shell(display);
	}

	@AfterEach
	public void tearDown() {
		shell.dispose();
		display.dispose();
	}

	@Test
	public void test_printKeepsChildPositions() throws InterruptedException {
		Composite red = new Composite(shell, SWT.NONE);
		red.setBackground(display.getSystemColor(SWT.COLOR_RED));
		red.setBounds(0, 0, 50, 50);
		Composite blue = new Composite(shell, SWT.NONE);
		blue.setBackground(display.getSystemColor(SWT.COLOR_BLUE));
		blue.setBounds(100, 60, 50, 50);
		shell.setSize(300, 250);
		shell.open();
		SwtWin32TestUtil.processEvents(display, 500, null);

		Rectangle clientArea = shell.getClientArea();
		Image image = new Image(display, clientArea.width, clientArea.height);
		try {
			GC gc = new GC(image);
			try {
				gc.setBackground(display.getSystemColor(SWT.COLOR_WHITE));
				gc.fillRectangle(0, 0, clientArea.width, clientArea.height);
				assertTrue(shell.print(gc));
			} finally {
				gc.dispose();
			}
			ImageData data = image.getImageData();
			assertAll(
					() -> assertEquals(new RGB(255, 0, 0), data.palette.getRGB(data.getPixel(25, 25)), "red child"),
					() -> assertEquals(new RGB(0, 0, 255), data.palette.getRGB(data.getPixel(125, 85)), "blue child"));
		} finally {
			image.dispose();
		}
	}

	@Test
	public void test_classIconsFollowImage() {
		Image image = createImage(32, SWT.COLOR_RED);
		shell.setImage(image);
		assertClassIconsEqualWindowIcons(shell);

		Image otherImage = createImage(32, SWT.COLOR_BLUE);
		shell.setImage(otherImage);
		assertClassIconsEqualWindowIcons(shell);

		image.dispose();
		otherImage.dispose();
	}

	@Test
	public void test_classIconsFollowImages() {
		Image[] images = { createImage(16, SWT.COLOR_RED), createImage(32, SWT.COLOR_RED), createImage(48, SWT.COLOR_RED) };
		shell.setImages(images);
		assertClassIconsEqualWindowIcons(shell);
		assertNotEquals(getWindowIcon(shell, OS.ICON_SMALL), getWindowIcon(shell, OS.ICON_BIG));

		for (Image image : images) {
			image.dispose();
		}
	}

	@Test
	public void test_classIconsResetWhenImageRemoved() {
		long defaultClassIcon = OS.GetClassLongPtr(shell.handle, OS.GCLP_HICON);
		Image image = createImage(32, SWT.COLOR_RED);
		shell.setImage(image);
		long smallIconOfImage = getWindowIcon(shell, OS.ICON_SMALL);

		shell.setImage(null);
		assertEquals(defaultClassIcon, OS.GetClassLongPtr(shell.handle, OS.GCLP_HICON));
		assertNotEquals(smallIconOfImage, OS.GetClassLongPtr(shell.handle, OS.GCLP_HICONSM));

		image.dispose();
	}

	@Test
	public void test_topLevelShellsHaveSeparateClassIcons() {
		Shell redShell = new Shell(display);
		Shell blueShell = new Shell(display);
		Image red = createImage(32, SWT.COLOR_RED);
		Image blue = createImage(32, SWT.COLOR_BLUE);
		redShell.setImage(red);
		blueShell.setImage(blue);

		assertClassIconsEqualWindowIcons(redShell);
		assertClassIconsEqualWindowIcons(blueShell);
		assertNotEquals(getClassName(redShell), getClassName(blueShell));

		redShell.dispose();
		blueShell.dispose();
		red.dispose();
		blue.dispose();
	}

	@Test
	public void test_childShellKeepsSharedClassIcons() {
		Shell parent = new Shell(display);
		Shell child = new Shell(parent);
		long sharedClassIcon = OS.GetClassLongPtr(child.handle, OS.GCLP_HICON);
		Image image = createImage(32, SWT.COLOR_RED);
		child.setImage(image);

		assertEquals(sharedClassIcon, OS.GetClassLongPtr(child.handle, OS.GCLP_HICON));

		parent.dispose();
		image.dispose();
	}

	@Test
	public void test_toolShellKeepsSharedClassIcons() {
		Shell toolShell = new Shell(display, SWT.TOOL | SWT.TITLE | SWT.CLOSE);
		long sharedClassIcon = OS.GetClassLongPtr(toolShell.handle, OS.GCLP_HICON);
		Image image = createImage(32, SWT.COLOR_RED);
		toolShell.setImage(image);

		assertEquals(sharedClassIcon, OS.GetClassLongPtr(toolShell.handle, OS.GCLP_HICON));

		toolShell.dispose();
		image.dispose();
	}

	@Test
	public void test_ownClassMatchesSharedClass() {
		Canvas canvas = new Canvas(shell, SWT.NONE);

		assertNotEquals(getClassName(canvas), getClassName(shell));
		for (int index : new int[] { GCL_STYLE, GCLP_HCURSOR, GCLP_WNDPROC }) {
			assertEquals(OS.GetClassLongPtr(canvas.handle, index), OS.GetClassLongPtr(shell.handle, index));
		}
	}

	@Test
	public void test_classOfDisposedShellIsReused() {
		Shell firstShell = new Shell(display);
		String firstClassName = getClassName(firstShell);
		firstShell.dispose();

		Shell secondShell = new Shell(display);
		assertEquals(firstClassName, getClassName(secondShell));
		secondShell.dispose();
	}

	private Image createImage(int size, int color) {
		Image image = new Image(display, size, size);
		GC gc = new GC(image);
		gc.setBackground(display.getSystemColor(color));
		gc.fillRectangle(0, 0, size, size);
		gc.dispose();
		return image;
	}

	private static void assertClassIconsEqualWindowIcons(Shell shell) {
		assertNotEquals(0, getWindowIcon(shell, OS.ICON_BIG));
		assertEquals(getWindowIcon(shell, OS.ICON_BIG), OS.GetClassLongPtr(shell.handle, OS.GCLP_HICON));
		assertEquals(getWindowIcon(shell, OS.ICON_SMALL), OS.GetClassLongPtr(shell.handle, OS.GCLP_HICONSM));
	}

	private static long getWindowIcon(Shell shell, int type) {
		return OS.SendMessage(shell.handle, WM_GETICON, type, 0);
	}

	private static String getClassName(Control control) {
		char[] buffer = new char[128];
		int length = OS.GetClassName(control.handle, buffer, buffer.length);
		return new String(buffer, 0, length);
	}
}
