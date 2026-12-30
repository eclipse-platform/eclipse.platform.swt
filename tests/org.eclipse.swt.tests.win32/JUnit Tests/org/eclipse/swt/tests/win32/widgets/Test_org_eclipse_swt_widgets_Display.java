/*******************************************************************************
 * Copyright (c) 2021 Joerg Kubitz
 *
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Joerg Kubitz - initial API and implementation
 *******************************************************************************/
package org.eclipse.swt.tests.win32.widgets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class Test_org_eclipse_swt_widgets_Display {

	private Display display;
	private Shell shell;

	@BeforeEach
	public void setup() {
		display = new Display();
		shell = new Shell(display);
	}

	@AfterEach
	public void teardown() {
		shell.dispose();
		display.dispose();
	}

	@Test
	public void test_isXMouseActive() throws NoSuchMethodException, SecurityException, IllegalAccessException,
			IllegalArgumentException, InvocationTargetException {
		Method method = display.getClass().getDeclaredMethod("isXMouseActive");
		method.setAccessible(true);

		boolean xMouseActive = (boolean) method.invoke(display);
		System.out.println("org.eclipse.swt.widgets.Display.isXMouseActive(): " + xMouseActive);
	}

	@Test
	public void test_mixedLfAndCrfl() {
		//Use text control for testing since Display.withCrLf() is package private
		Text text = new Text(shell, SWT.None);

		text.setText("First Line \n second line \r\n third line");
		assertEquals("First Line \r\n second line \r\n third line", text.getText());

		text.setText("First Line \n second line \r\n third line\n");
		assertEquals("First Line \r\n second line \r\n third line\r\n", text.getText());
	}

	@Test
	public void test_runDeferredLayoutsPaintsWhileInputIsPending() {
		shell.setLayout(new GridLayout());
		Canvas canvas = new Canvas(shell, SWT.NONE);
		GridData data = new GridData(100, 100);
		canvas.setLayoutData(data);
		int[] paints = new int[1];
		canvas.addListener(SWT.Paint, _ -> paints[0]++);
		shell.setSize(400, 400);
		shell.open();
		while (display.readAndDispatch()) {
		}
		display.update();
		paints[0] = 0;

		data.widthHint = 200;
		canvas.requestLayout();
		// A pending message, like the next mouse move of a drag, is dispatched before WM_PAINT
		display.asyncExec(() -> {
		});
		display.readAndDispatch();

		assertTrue(paints[0] > 0, "The deferred layout should be painted without waiting for an empty queue");
	}

	@Test
	public void test_switchingDarkThemeTextIconsReloadsSearchIcons() throws ReflectiveOperationException {
		display.setData("org.eclipse.swt.internal.win32.Text.useDarkThemeIcons", Boolean.FALSE);
		shell.setLayout(new GridLayout());
		new Text(shell, SWT.SEARCH | SWT.ICON_SEARCH | SWT.ICON_CANCEL).setText("search");
		shell.setSize(300, 100);
		shell.open();
		while (display.readAndDispatch()) {
		}
		display.update();
		Map<?, ?> searchIcons = iconCache("sizeToSearchIconHandle");
		assertFalse(searchIcons.isEmpty(), "The search field should have painted its icon");

		display.setData("org.eclipse.swt.internal.win32.Text.useDarkThemeIcons", Boolean.TRUE);
		assertTrue(searchIcons.isEmpty(), "Switching to dark icons should drop the cached light icons");
		assertTrue(iconCache("sizeToCancelIconHandle").isEmpty());

		display.update();
		assertFalse(searchIcons.isEmpty(), "The search field should repaint its icon after the switch");
	}

	private Map<?, ?> iconCache(String name) throws ReflectiveOperationException {
		Field field = Display.class.getDeclaredField(name);
		field.setAccessible(true);
		return (Map<?, ?>) field.get(display);
	}
}
