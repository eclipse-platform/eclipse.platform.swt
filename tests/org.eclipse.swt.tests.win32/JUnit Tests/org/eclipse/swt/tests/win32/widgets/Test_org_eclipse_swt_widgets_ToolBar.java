/*******************************************************************************
 * Copyright (c) 2026 vogella GmbH and others.
 *
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     vogella GmbH - initial API and implementation
 *******************************************************************************/
package org.eclipse.swt.tests.win32.widgets;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.internal.win32.OS;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.ToolBar;
import org.eclipse.swt.widgets.ToolItem;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings("restriction")
public class Test_org_eclipse_swt_widgets_ToolBar {

	private static final String USE_DARK_MODE_EXPLORER_THEME = "org.eclipse.swt.internal.win32.useDarkModeExplorerTheme";

	private Display display;
	private Shell shell;
	private Font font;

	@BeforeEach
	public void setUp() {
		display = Display.getDefault();
		shell = new Shell(display);
	}

	@AfterEach
	public void tearDown() {
		display.setData(USE_DARK_MODE_EXPLORER_THEME, false);
		shell.dispose();
		if (font != null) font.dispose();
	}

	@Test
	public void test_themeSwitchKeepsDefaultFont() {
		assertThemeSwitchKeepsFont(createToolBar());
	}

	@Test
	public void test_themeSwitchKeepsCustomFont() {
		ToolBar toolBar = createToolBar();
		font = new Font(display, "Segoe UI", 11, SWT.NORMAL);
		toolBar.setFont(font);
		assertThemeSwitchKeepsFont(toolBar);
	}

	private ToolBar createToolBar() {
		ToolBar toolBar = new ToolBar(shell, SWT.FLAT | SWT.RIGHT);
		new ToolItem(toolBar, SWT.PUSH).setText("DataDam");
		toolBar.pack();
		return toolBar;
	}

	private void assertThemeSwitchKeepsFont(ToolBar toolBar) {
		long hFont = OS.SendMessage(toolBar.handle, OS.WM_GETFONT, 0, 0);
		int width = toolBar.getItem(0).getWidth();
		for (boolean dark : new boolean[] { true, false }) {
			display.setData(USE_DARK_MODE_EXPLORER_THEME, dark);
			while (display.readAndDispatch()) {
			}
			assertEquals(hFont, OS.SendMessage(toolBar.handle, OS.WM_GETFONT, 0, 0));
			assertEquals(width, toolBar.getItem(0).getWidth());
		}
	}
}
