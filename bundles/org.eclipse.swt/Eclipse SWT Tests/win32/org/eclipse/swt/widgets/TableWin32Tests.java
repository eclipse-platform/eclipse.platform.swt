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
package org.eclipse.swt.widgets;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.eclipse.swt.*;
import org.eclipse.swt.graphics.*;
import org.eclipse.swt.internal.*;
import org.eclipse.swt.internal.win32.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;

/**
 * Pins Win32-specific behavior of a {@link Table}: how it paints an unfocused
 * selection in the dark theme, where it places its rows, how it handles zoom
 * changes, when it suppresses drawing natively and when it selects its sort column
 * natively.
 */
@ExtendWith(PlatformSpecificExecutionExtension.class)
class TableWin32Tests {

	private static final int COLUMN_WIDTH = 120;
	private static final String DARK_THEME_KEY = "org.eclipse.swt.internal.win32.useDarkModeExplorerTheme";
	private static final RGB DARK_BACKGROUND = new RGB(47, 47, 47);
	private static final RGB DARK_UNFOCUSED_SELECTION = new RGB(63, 63, 63);

	private Display display;
	private Shell shell;
	private Button focusTarget;
	private Table table;

	@BeforeEach
	public void setUp() {
		display = Display.getDefault();
		display.setData(DARK_THEME_KEY, true);
		shell = new Shell(display);
		focusTarget = new Button(shell, SWT.PUSH);
		focusTarget.setBounds(0, 0, 50, 20);
	}

	@AfterEach
	public void tearDown() {
		// The preferred app mode behind this key is process wide.
		display.setData(DARK_THEME_KEY, false);
		shell.dispose();
		display.dispose();
	}

	@Test
	public void test_fullSelectionFillsEveryColumn() {
		assumeTrue(OS.IsDarkModeAvailable());
		openTable(SWT.FULL_SELECTION);
		assertEquals(DARK_UNFOCUSED_SELECTION, rgbAt(COLUMN_WIDTH - 10));
		assertEquals(DARK_UNFOCUSED_SELECTION, rgbAt(COLUMN_WIDTH + 10));
	}

	@Test
	public void test_fullSelectionWithEraseItemListenerFillsEveryColumn() {
		assumeTrue(OS.IsDarkModeAvailable());
		openTable(SWT.FULL_SELECTION);
		table.addListener(SWT.EraseItem, _ -> {});
		assertEquals(DARK_UNFOCUSED_SELECTION, rgbAt(COLUMN_WIDTH - 10));
		assertEquals(DARK_UNFOCUSED_SELECTION, rgbAt(COLUMN_WIDTH + 10));
	}

	@Test
	public void test_noFullSelectionFillsOnlyTheFirstColumn() {
		assumeTrue(OS.IsDarkModeAvailable());
		openTable(SWT.NONE);
		assertEquals(DARK_UNFOCUSED_SELECTION, rgbAt(COLUMN_WIDTH - 10));
		assertEquals(DARK_BACKGROUND, rgbAt(COLUMN_WIDTH + 10));
	}

	@Test
	public void test_hideSelectionIsNotFilled() {
		assumeTrue(OS.IsDarkModeAvailable());
		openTable(SWT.FULL_SELECTION | SWT.HIDE_SELECTION);
		assertNotEquals(DARK_UNFOCUSED_SELECTION, rgbAt(COLUMN_WIDTH - 10));
	}

	@Test
	public void test_checkTableFillsBesideTheCheckbox() {
		assumeTrue(OS.IsDarkModeAvailable());
		openTable(SWT.FULL_SELECTION | SWT.CHECK);
		assertEquals(DARK_UNFOCUSED_SELECTION, rgbAt(1));
	}

	@Test
	public void test_tableWithoutColumnsIsFilled() {
		assumeTrue(OS.IsDarkModeAvailable());
		openTable(SWT.FULL_SELECTION, 0);
		table.getItem(1).setText("text");
		assertEquals(DARK_UNFOCUSED_SELECTION, rgbAt(table.getItem(1).getBounds().x + 1));
	}

	@Test
	public void test_firstRowStaysBelowHeaderAfterShrinkingVirtualTable() {
		table = new Table(shell, SWT.VIRTUAL | SWT.FULL_SELECTION);
		table.setBounds(0, 30, 3 * COLUMN_WIDTH, 150);
		table.setHeaderVisible(true);
		new TableColumn(table, SWT.NONE).setWidth(COLUMN_WIDTH);
		// Taller than the default row, so the row height changes when the first row is measured.
		table.addListener(SWT.MeasureItem, event -> event.height = event.gc.stringExtent("0").y + 11);
		shell.setSize(4 * COLUMN_WIDTH, 250);
		shell.open();
		table.update();
		processEvents();

		table.setItemCount(12);
		table.setSelection(11);
		processEvents();
		table.setItemCount(1);
		processEvents();

		int y = table.getItem(0).getBounds().y;
		assertTrue(y >= table.getHeaderHeight(), "First row at y=" + y + " is behind the header of height " + table.getHeaderHeight());
	}

	@Test
	@ExtendWith(WithMonitorSpecificScalingExtension.class)
	public void test_zoomChangeOfCheckTableKeepsImageListSharedWithOtherControls() {
		Image image = new Image(display, 16, 16);
		Shell otherShell = new Shell(display);
		try {
			Tree tree = new Tree(otherShell, SWT.NONE);
			new TreeItem(tree, SWT.NONE).setImage(image);
			table = new Table(shell, SWT.CHECK);
			new TableItem(table, SWT.NONE).setImage(image);
			assertSame(tree.imageList, table.imageList, "the controls share one image list");
			long hTreeImageList = OS.SendMessage(tree.handle, OS.TVM_GETIMAGELIST, OS.TVSIL_NORMAL, 0);

			DPITestUtil.changeDPIZoom(shell, shell.nativeZoom == 200 ? 100 : 200);

			assertEquals(1, OS.ImageList_GetImageCount(hTreeImageList), "image list shown by the tree");
			assertEquals(0, tree.imageList.indexOf(image), "index of the tree's image");
		} finally {
			otherShell.dispose();
			image.dispose();
		}
	}

	@Test
	public void test_suppressDrawingOfOrdinaryTable() {
		openTable(SWT.NONE, 1);
		table.setHeaderVisible(true);
		processEvents();
		assertNotEquals(0, OS.GetWindowLong(table.hwndHeader, OS.GWL_STYLE) & OS.WS_VISIBLE,
				"Drawing of the header is already suppressed before the test starts");

		table.setRedraw(false);

		assertEquals(0, OS.GetWindowLong(table.handle, OS.GWL_STYLE) & OS.WS_VISIBLE,
				"Drawing of the table has not been suppressed natively");
		assertEquals(0, OS.GetWindowLong(table.hwndHeader, OS.GWL_STYLE) & OS.WS_VISIBLE,
				"Drawing of the header has not been suppressed natively");

		table.setRedraw(true);

		assertNotEquals(0, OS.GetWindowLong(table.handle, OS.GWL_STYLE) & OS.WS_VISIBLE,
				"Drawing of the table is still suppressed after it has been turned on again");
		assertNotEquals(0, OS.GetWindowLong(table.hwndHeader, OS.GWL_STYLE) & OS.WS_VISIBLE,
				"Drawing of the header is still suppressed after it has been turned on again");
	}

	@Test
	public void test_suppressDrawingUntilTheOutermostRequestIsBalanced() {
		openTable(SWT.NONE, 1);

		table.setRedraw(false);
		table.setRedraw(false);
		table.setRedraw(true);

		assertEquals(0, OS.GetWindowLong(table.handle, OS.GWL_STYLE) & OS.WS_VISIBLE,
				"Drawing has been turned on although the redraw requests are not balanced yet");

		table.setRedraw(true);

		assertNotEquals(0, OS.GetWindowLong(table.handle, OS.GWL_STYLE) & OS.WS_VISIBLE,
				"Drawing is still suppressed after the redraw requests have been balanced");
	}

	@Test
	public void test_keepHiddenTableHiddenWhileDrawingIsSuppressed() {
		openTable(SWT.NONE, 1);
		table.setVisible(false);
		processEvents();

		table.setRedraw(false);
		table.setRedraw(true);

		assertEquals(0, OS.GetWindowLong(table.handle, OS.GWL_STYLE) & OS.WS_VISIBLE,
				"Table has been made visible by turning drawing off and on again");
		assertFalse(table.isVisible(), "Table is reported as visible although it is hidden");
	}

	@Test
	public void test_customDrawSortColumnSetWithRedrawOffSelectsNoNativeColumn() {
		openSortableTable(true);
		table.setRedraw(false);
		// redraw off swaps CLR_NONE for an opaque background
		assertNotEquals(OS.CLR_NONE, (int) OS.SendMessage(table.handle, OS.LVM_GETBKCOLOR, 0, 0));
		table.setSortColumn(table.getColumn(2));
		table.setSortDirection(SWT.UP);
		table.setRedraw(true);
		assertEquals(-1, selectedColumn());
	}

	@Test
	public void test_customDrawSortColumnSetWithRedrawOnSelectsNoNativeColumn() {
		openSortableTable(true);
		table.setSortColumn(table.getColumn(1));
		table.setSortDirection(SWT.UP);
		assertEquals(-1, selectedColumn());
	}

	@Test
	public void test_opaqueSortColumnSetWithRedrawOffSelectsNativeColumn() {
		openSortableTable(false);
		table.setRedraw(false);
		table.setSortColumn(table.getColumn(2));
		table.setSortDirection(SWT.UP);
		table.setRedraw(true);
		assertEquals(2, selectedColumn());
	}

	@Test
	public void test_backgroundImageRestoresTransparencyAfterRedraw() {
		openSortableTable(false);
		Image image = new Image(display, 10, 10);
		try {
			table.setBackgroundImage(image);
			table.setRedraw(false);
			table.setRedraw(true);
			assertEquals(OS.CLR_NONE, (int) OS.SendMessage(table.handle, OS.LVM_GETBKCOLOR, 0, 0));
		} finally {
			table.setBackgroundImage(null);
			image.dispose();
		}
	}

	private void processEvents() {
		while (display.readAndDispatch()) {
			// process all pending events
		}
	}

	private void openSortableTable(boolean customDraw) {
		table = new Table(shell, SWT.FULL_SELECTION);
		table.setBounds(0, 30, 3 * COLUMN_WIDTH, 150);
		table.setHeaderVisible(true);
		if (customDraw) {
			table.addListener(SWT.EraseItem, _ -> {});
		}
		for (int i = 0; i < 3; i++) {
			new TableColumn(table, SWT.NONE).setWidth(COLUMN_WIDTH);
		}
		for (int i = 0; i < 3; i++) {
			new TableItem(table, SWT.NONE).setText("item " + i);
		}
		shell.setSize(4 * COLUMN_WIDTH, 250);
		shell.open();
		processEvents();
	}

	private int selectedColumn() {
		return (int) OS.SendMessage(table.handle, OS.LVM_GETSELECTEDCOLUMN, 0, 0);
	}

	private void openTable(int style) {
		openTable(style, 2);
	}

	private void openTable(int style, int columns) {
		table = new Table(shell, style);
		table.setBounds(0, 30, 3 * COLUMN_WIDTH, 150);
		table.setBackground(new Color(DARK_BACKGROUND));
		for (int i = 0; i < columns; i++) {
			new TableColumn(table, SWT.NONE).setWidth(COLUMN_WIDTH);
		}
		for (int i = 0; i < 3; i++) {
			new TableItem(table, SWT.NONE);
		}
		table.setSelection(1);
		shell.setSize(4 * COLUMN_WIDTH, 250);
		shell.open();
		focusTarget.setFocus();
		while (display.readAndDispatch()) {
			// process all pending events
		}
		// The real pointer may rest on the row.
		OS.SendMessage(table.handle, OS.WM_MOUSELEAVE, 0, 0);
	}

	/** Returns the color of the selected row at x, just above the text. */
	private RGB rgbAt(int x) {
		table.redraw();
		table.update();
		Rectangle clientArea = table.getClientArea();
		Image image = new Image(display, clientArea.width, clientArea.height);
		try {
			GC gc = new GC(table);
			try {
				gc.copyArea(image, 0, 0);
			} finally {
				gc.dispose();
			}
			ImageData data = image.getImageData();
			return data.palette.getRGB(data.getPixel(x, table.getItem(1).getBounds().y + 1));
		} finally {
			image.dispose();
		}
	}
}
