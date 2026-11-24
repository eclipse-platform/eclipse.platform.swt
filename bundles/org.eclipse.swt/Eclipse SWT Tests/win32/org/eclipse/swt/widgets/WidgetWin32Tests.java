/*******************************************************************************
 * Copyright (c) 2024 Yatta Solutions
 *
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/
package org.eclipse.swt.widgets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.*;
import java.lang.reflect.*;

import org.eclipse.swt.*;
import org.eclipse.swt.custom.*;
import org.eclipse.swt.graphics.*;
import org.eclipse.swt.internal.*;
import org.eclipse.swt.internal.win32.*;
import org.eclipse.swt.layout.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;

@ExtendWith(PlatformSpecificExecutionExtension.class)
@ExtendWith(WithMonitorSpecificScalingExtension.class)
class WidgetWin32Tests {

	@Test
	public void testWidgetZoomShouldChangeOnZoomLevelChange() {
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		int zoom = shell.nativeZoom;
		int scaledZoom = zoom * 2;

		Button button = new Button(shell, SWT.PUSH);
		button.setBounds(0, 0, 200, 50);
		button.setText("Widget Test");
		button.setBackground(shell.getDisplay().getSystemColor(SWT.COLOR_CYAN));
		shell.open();
		assertEquals(zoom, button.getAutoscalingZoom(), "The initial zoom is wrong"); // pre-condition
		DPITestUtil.changeDPIZoom(shell, scaledZoom);
		assertEquals(scaledZoom, button.getAutoscalingZoom(), "The Zoom Level should be updated for button on zoom change event on its shell");
	}

	@Test
	public void testButtonPointsAfterZooming() throws NoSuchMethodException, IllegalAccessException {
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		int zoom = shell.nativeZoom;

		int scaledZoom = zoom * 2;

		shell.setBounds(0, 0, 100, 160);

		Button button = new Button(shell, SWT.PUSH);
		button.setText("Button");
		button.setBounds(0, 0, 100, 200);
		Point p1 = button.getSize();

		DPITestUtil.changeDPIZoom(shell, scaledZoom);
		Point p2 = button.getSize();

		assertEquals(p1.x / 2 , p2.x, "Width should be half in points after zooming to 200");
		assertEquals(p1.y / 2, p2.y, "Height should be half in points after zooming to 200");
	}

	@Test
	public void testImagePixelsWithDoubleZoomLevel() {
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		int zoom = shell.nativeZoom;
		int scaledZoom = zoom * 2;

		InputStream inputStream = WidgetWin32Tests.class.getResourceAsStream("folder.png");
		Image image = new Image(display, inputStream);

		Point buttonImageSizeBeforeEvent = getImageDimension(image, zoom);
		Point buttonImageSizeAfterEvent = getImageDimension(image, scaledZoom);

		assertEquals(buttonImageSizeBeforeEvent.x * 2, buttonImageSizeAfterEvent.x, "Width of a button image should be doubled after zooming to 200");
		assertEquals(buttonImageSizeBeforeEvent.y * 2, buttonImageSizeAfterEvent.y, "Height of a button image should be doubled after zooming to 200");
	}

	private Point getImageDimension(Image image, Integer zoomLevel) {
		BITMAP bm = new BITMAP();
		OS.GetObject(Image.win32_getHandle(image, zoomLevel), BITMAP.sizeof, bm);
		int imgWidth = bm.bmWidth;
		int imgHeight = bm.bmHeight;
		return new Point(imgWidth, imgHeight);
	}

	@Test
	public void testButtonFontAfterZooming() {
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		int zoom = shell.nativeZoom;

		int scaledZoom = zoom * 2;


		shell.setBounds(0, 0, 100, 160);
		shell.setLayout(new FillLayout());
		shell.pack();

		Button button = new Button(shell, SWT.PUSH);
		button.setText("Button");
		button.setBounds(0, 0, 100, 200);
		Font font = new Font(display, "Arial", 12, SWT.BOLD);
		button.setFont(font);

		int heightBeforeZoom = button.getFont().getFontData()[0].data.lfHeight;
		DPITestUtil.changeDPIZoom(shell, scaledZoom);
		int heightAfterZoom = button.getFont().getFontData()[0].data.lfHeight;

		assertEquals(heightBeforeZoom * 2, heightAfterZoom, "Height of a font of the button should be doubled after zooming to 200");
	}

	@Test
	public void testCoolItemAfterZooming() {
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		int zoom = shell.nativeZoom;
		int scaledZoom = zoom * 2;


		shell.setBounds(0, 0, 100, 160);

		CoolBar coolBar = new CoolBar(shell, SWT.NONE);
		CoolItem item1 = new CoolItem(coolBar, SWT.NONE);
		Label label1 = new Label(coolBar, SWT.NONE);
		label1.setText("Label 1");
		label1.setSize(new Point(10, 20));
		item1.setControl(label1);
		item1.setPreferredSize(label1.computeSize(SWT.DEFAULT, SWT.DEFAULT));
		item1.setSize(item1.getPreferredSize());

		var preferredControlSize = item1.getPreferredSizeInPixels();
		int xBeforeZoom = preferredControlSize.x;
		int yBeforeZoom = preferredControlSize.y;
		DPITestUtil.changeDPIZoom(shell, scaledZoom);
		var preferredControlSize2 = item1.getPreferredSizeInPixels();
		int xAfterZoom = preferredControlSize2.x;
		int yAfterZoom = preferredControlSize2.y;

		// Adding tolerance of +- 5 because OS doesn't scale coolitem up exactly twice
		int tolerance = 5;
		int yExpectedValue = yAfterZoom / 2;
		int lowerBound = yExpectedValue - tolerance;
		int upperBound = yExpectedValue + tolerance;

		assertEquals(xBeforeZoom * 2, xAfterZoom, "Width of a Item should be twice after zooming to 200");
		assertTrue(yBeforeZoom >= lowerBound && yBeforeZoom <= upperBound, "Height of a Item should be twice (+/- 5) after zooming to 200");
	}

	@Test
	public void testExpandItemAfterZooming() {
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		int zoom = shell.nativeZoom;
		int scaledZoom = zoom * 2;

		shell.setBounds(0, 0, 100, 160);
		shell.setLayout(new FillLayout());
		shell.pack();

		ExpandBar coolBar = new ExpandBar(shell, SWT.NONE);
		ExpandItem item1 = new ExpandItem(coolBar, SWT.NONE);
		Label label1 = new Label(coolBar, SWT.NONE);
		label1.setText("Label 1");
		item1.setControl(label1);
		item1.setHeight(10);
		item1.setExpanded(true);

		var heightBeforeZoom = item1.getHeightInPixels();
		DPITestUtil.changeDPIZoom(shell, scaledZoom);
		var heightAfterZoom = item1.getHeightInPixels();

		assertEquals(heightBeforeZoom * 2, heightAfterZoom, "Height of a font of the button should be doubled after zooming to 200");
	}

	@Test
	public void testTabFolderSizeAfterZooming() {
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		int zoom = shell.nativeZoom;
		int scaledZoom = zoom * 2;

		shell.setBounds(0, 0, 100, 160);

		TabFolder tabFolder = new TabFolder(shell, SWT.NONE);
		tabFolder.setBounds(20, 20, 360, 240);

		TabItem tabItem = new TabItem(tabFolder, SWT.NONE);
		tabItem.setText("Tab 1");
		Label label = new Label(tabFolder, SWT.NONE);
		label.setSize(200, 200);
		tabItem.setControl(label);

		Point tabItemSizeBeforeEvent = tabItem.getControl().getSize();
		DPITestUtil.changeDPIZoom(shell, scaledZoom);
		Point tabItemSizeAfterEvent = tabItem.getControl().getSize();

		assertEquals(tabItemSizeBeforeEvent.x / 2, tabItemSizeAfterEvent.x, "Width of a tab folder item should be halved in points after zooming to 200");
		assertEquals(tabItemSizeBeforeEvent.y / 2, tabItemSizeAfterEvent.y, "Height of a tab folder item should be halved in points after zooming to 200");
	}

	@Test
	public void testTableAfterZooming() {
		Display display = Display.getDefault();

		Shell shell = new Shell(display);
		int zoom = shell.nativeZoom;
		int scaledZoom = zoom * 2;
		shell.setBounds(0, 0, 100, 160);
		shell.setLayout(new FillLayout());
		shell.pack();

		Table table = new Table(shell, SWT.BORDER | SWT.V_SCROLL | SWT.H_SCROLL);
		table.setBounds(20, 20, 360, 240);
		table.setHeaderVisible(true);
		table.setLinesVisible(true);

		TableColumn column = new TableColumn(table, SWT.NONE);
		column.setText("Column 1");
		column.setWidth(200);

		Font font = new Font(display, "Arial", 12, SWT.BOLD);

		TableItem item1 = new TableItem(table, SWT.NONE);
		item1.setText("Item 1");
		item1.setFont(font);

		for (TableColumn col : table.getColumns()) {
			col.pack();
		}

		int fontHeightBefore = item1.getFont().getFontData()[0].data.lfHeight;
		DPITestUtil.changeDPIZoom(shell, scaledZoom);
		int fontHeightAfter = item1.getFont().getFontData()[0].data.lfHeight;

		assertEquals(fontHeightBefore * 2, fontHeightAfter, "Height of a font for table item should be doubled after zooming to 200");
	}

	@Test
	public void testTreeAfterZooming() {
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		int zoom =  shell.nativeZoom;
		int scaledZoom = zoom * 2;

		shell.setBounds(0, 0, 100, 160);
		shell.setLayout(new FillLayout());
		shell.pack();

		Tree tree = new Tree(shell, SWT.BORDER | SWT.V_SCROLL | SWT.H_SCROLL);
		tree.setBounds(20, 20, 360, 240);
		tree.setHeaderVisible(true);
		tree.setLinesVisible(true);

		TreeColumn column = new TreeColumn(tree, SWT.NONE);
		column.setText("Column 1");
		column.setWidth(200);

		Font font = new Font(display, "Arial", 12, SWT.BOLD);
		TreeItem item1 = new TreeItem(tree, SWT.NONE);
		item1.setText("Item 1");
		item1.setFont(font);
		for (TreeColumn col : tree.getColumns()) {
			col.pack();
		}

		int fontHeightBefore = item1.getFont().getFontData()[0].data.lfHeight;
		DPITestUtil.changeDPIZoom(shell, scaledZoom);
		int fontHeightAfter = item1.getFont().getFontData()[0].data.lfHeight;

		assertEquals(fontHeightBefore * 2, fontHeightAfter, "Height of a font for tree item should be doubled after zooming to 200");
	}

	@Test
	public void testVirtualTableZoomChangeRequestsNoItemData() {
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		int scaledZoom = shell.nativeZoom * 2;
		Font font = new Font(display, "Arial", 12, SWT.BOLD);

		Table table = new Table(shell, SWT.VIRTUAL);
		int[] setDataCount = new int[1];
		table.addListener(SWT.SetData, event -> {
			setDataCount[0]++;
			((TableItem) event.item).setFont(font);
		});
		table.setItemCount(1000);
		TableItem cachedItem = table.getItem(0);
		cachedItem.getText();
		int fontHeightBefore = cachedItem.getFont().getFontData()[0].data.lfHeight;
		TableItem clearedItem = table.getItem(1);
		clearedItem.getText();
		table.clear(1);
		TableItem unreadItem = table.getItem(2);

		setDataCount[0] = 0;
		DPITestUtil.changeDPIZoom(shell, scaledZoom);

		assertEquals(0, setDataCount[0], "A zoom change must not request the data of virtual items");
		assertEquals(fontHeightBefore * 2, cachedItem.getFont().getFontData()[0].data.lfHeight,
				"Font of a cached virtual item should be doubled after zooming to 200");
		clearedItem.getText();
		assertEquals(fontHeightBefore * 2, clearedItem.getFont().getFontData()[0].data.lfHeight,
				"Font set for a cleared virtual item after zooming to 200 should be doubled");
		unreadItem.getText();
		assertEquals(fontHeightBefore * 2, unreadItem.getFont().getFontData()[0].data.lfHeight,
				"Font set for an unread virtual item after zooming to 200 should be doubled");
	}

	@Test
	public void testVirtualTreeZoomChangeRequestsNoItemData() {
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		int scaledZoom = shell.nativeZoom * 2;
		Font font = new Font(display, "Arial", 12, SWT.BOLD);

		Tree tree = new Tree(shell, SWT.VIRTUAL);
		int[] setDataCount = new int[1];
		tree.addListener(SWT.SetData, event -> {
			setDataCount[0]++;
			TreeItem item = (TreeItem) event.item;
			item.setFont(font);
			if (item.getParentItem() == null) {
				item.setItemCount(10);
			}
		});
		tree.setItemCount(100);
		TreeItem cachedRoot = tree.getItem(0);
		cachedRoot.getText();
		TreeItem cachedChild = cachedRoot.getItem(0);
		cachedChild.getText();
		int fontHeightBefore = cachedChild.getFont().getFontData()[0].data.lfHeight;
		TreeItem clearedChild = cachedRoot.getItem(1);
		clearedChild.getText();
		cachedRoot.clear(1, false);
		TreeItem unreadRoot = tree.getItem(1);

		setDataCount[0] = 0;
		DPITestUtil.changeDPIZoom(shell, scaledZoom);

		assertEquals(0, setDataCount[0], "A zoom change must not request the data of virtual items");
		assertEquals(fontHeightBefore * 2, cachedRoot.getFont().getFontData()[0].data.lfHeight,
				"Font of a cached virtual root item should be doubled after zooming to 200");
		assertEquals(fontHeightBefore * 2, cachedChild.getFont().getFontData()[0].data.lfHeight,
				"Font of a cached virtual child item should be doubled after zooming to 200");
		clearedChild.getText();
		assertEquals(fontHeightBefore * 2, clearedChild.getFont().getFontData()[0].data.lfHeight,
				"Font set for a cleared virtual child item after zooming to 200 should be doubled");
		unreadRoot.getText();
		assertEquals(fontHeightBefore * 2, unreadRoot.getFont().getFontData()[0].data.lfHeight,
				"Font set for an unread virtual root item after zooming to 200 should be doubled");
	}

	@Test
	public void testCaretInStyledTextAfterZooming() {
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		int zoom = shell.nativeZoom;
		int scaledZoom = zoom * 2;

		shell.setBounds(0, 0, 100, 160);
		shell.setLayout(new FillLayout());
		shell.pack();

		// Create the StyledText widget
		StyledText styledText = new StyledText(shell, SWT.BORDER | SWT.V_SCROLL | SWT.H_SCROLL);
		styledText.setBounds(10, 10, 360, 200);

		// Set some text with different styles
		styledText.setText("This is an example of styled text.");

		// Apply bold style to a range of text
		StyleRange styleRange1 = new StyleRange();
		styleRange1.start = 10;
		styleRange1.length = 7;
		styleRange1.fontStyle = SWT.BOLD;
		styledText.setStyleRange(styleRange1);

		// Apply italic style to another range of text
		StyleRange styleRange2 = new StyleRange();
		styleRange2.start = 18;
		styleRange2.length = 6;
		styleRange2.fontStyle = SWT.ITALIC;
		styledText.setStyleRange(styleRange2);

		// Get the caret size
		Point caretSize = styledText.getCaret().getSizeInPixels();
		DPITestUtil.changeDPIZoom(shell, scaledZoom);
		Point caretSize2 = styledText.getCaret().getSizeInPixels();

		assertEquals(caretSize.y * 2, caretSize2.y, "Height of a Caret for Styled Text should be doubled after zooming to 200");

	}

	@Test
	public void testShellIsLaidOutOnceWhenZoomChangeIsProcessedSynchronously() {
		Display display = Display.getDefault();
		// A child shell processes the zoom change synchronously, i.e. all its children
		// are adapted within the propagation of the zoom changed event
		Shell parentShell = new Shell(display);
		Shell shell = new Shell(parentShell, SWT.SHELL_TRIM);
		CountingLayout layout = new CountingLayout();
		shell.setLayout(layout);
		for (int i = 0; i < 3; i++) {
			new Button(shell, SWT.PUSH);
		}
		int scaledZoom = shell.nativeZoom * 2;

		layout.layoutCount = 0;
		DPITestUtil.changeDPIZoomOnMonitorChange(shell, scaledZoom);

		// One layout is caused by resizing the shell for the new zoom, the other one
		// concludes the zoom change after all controls have been adapted
		assertEquals(2, layout.layoutCount, "The shell must be laid out once per zoom change, not once per control");
	}

	@Test
	public void testZoomChangeOfManyControlsLeavesCallbacksAvailable() {
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		CountingLayout layout = new CountingLayout();
		shell.setLayout(layout);
		Label[] labels = new Label[1200];
		for (int i = 0; i < labels.length; i++) {
			labels[i] = new Label(shell, SWT.NONE);
		}
		boolean[] listenerRan = new boolean[1];
		SWTError[] callbackFailure = new SWTError[1];
		labels[labels.length - 1].addListener(SWT.ZoomChanged, _ -> {
			listenerRan[0] = true;
			try {
				new Callback((Runnable) () -> {}, "run", void.class, new Type[0]).dispose();
			} catch (SWTError error) {
				callbackFailure[0] = error;
			}
		});
		int scaledZoom = shell.nativeZoom * 2;

		layout.layoutCount = 0;
		DPITestUtil.changeDPIZoomOnMonitorChange(shell, scaledZoom);

		assertTrue(listenerRan[0], "The zoom changed listener of the last control must have run");
		assertNull(callbackFailure[0], "The zoom change must not exhaust the native callbacks");
		for (Label label : labels) {
			assertEquals(scaledZoom, label.getAutoscalingZoom(), "All controls must be adapted to the new zoom");
		}
		assertEquals(2, layout.layoutCount, "The shell must be laid out once per zoom change, not once per control");
	}

	@Test
	public void testZoomChangeCompletesIfTimerForQueueProcessingCannotBeStarted() {
		Shell shell = new Shell(Display.getDefault());
		shell.setLayout(new FillLayout());
		Composite composite = new Composite(shell, SWT.NONE);
		composite.setLayout(new FillLayout());
		Button button = new Button(composite, SWT.PUSH);
		int scaledZoom = shell.nativeZoom * 2;

		DPIUtil.setDeviceZoom(scaledZoom);
		Event event = shell.createZoomChangedEvent(scaledZoom, true);
		Control.DPIChangeExecution execution = new Control.DPIChangeExecution(event, true,
				(_, _) -> SWT.error(SWT.ERROR_NO_HANDLES));
		event.data = execution;
		shell.sendZoomChangedEvent(event, shell);

		assertTrue(execution.isComplete(),
				"The zoom change must be completed right away if its queue cannot be processed by a timer");
		assertEquals(scaledZoom, button.getAutoscalingZoom(), "All controls must be adapted to the new zoom");
	}

	@Test
	public void testZoomChangeCompletesWhenChildIsDisposedDuringIt() {
		Shell shell = new Shell(Display.getDefault());
		try {
			CountingLayout layout = new CountingLayout();
			shell.setLayout(layout);
			Composite composite = createCompositeWithChildren(shell);
			// Like an application rebuilding its children on a zoom change, after their
			// adaptation to the new zoom has already been scheduled
			Control disposedChild = composite.getChildren()[0];
			composite.addListener(SWT.ZoomChanged, _ -> disposedChild.dispose());

			int layoutCountBefore = layout.layoutCount;
			DPITestUtil.changeDPIZoomOnMonitorChange(shell, shell.nativeZoom * 2);

			assertTrue(disposedChild.isDisposed());
			assertTrue(((Control.DPIChangeExecution) shell.lastDpiChangeEvent.data).isComplete(),
					"The zoom change must complete despite the disposed child");
			// One layout is caused by resizing the shell for the new zoom, the other one
			// concludes the zoom change after all controls have been adapted
			assertEquals(layoutCountBefore + 2, layout.layoutCount, "The shell must be laid out to conclude the zoom change");
		} finally {
			shell.dispose();
		}
	}

	@Test
	public void testZoomChangeCompletesWhenShellIsDisposedDuringIt() {
		Shell shell = new Shell(Display.getDefault());
		try {
			shell.setLayout(new CountingLayout());
			Composite composite = createCompositeWithChildren(shell);
			// Like an application closing the shell while the adaptation of its
			// controls to the new zoom is still pending
			composite.addListener(SWT.ZoomChanged, _ -> shell.dispose());

			DPITestUtil.changeDPIZoomOnMonitorChange(shell, shell.nativeZoom * 2);

			assertTrue(shell.isDisposed());
			assertTrue(((Control.DPIChangeExecution) shell.lastDpiChangeEvent.data).isComplete(),
					"The zoom change of a disposed shell must complete");
		} finally {
			shell.dispose();
		}
	}

	private static Composite createCompositeWithChildren(Shell shell) {
		Composite composite = new Composite(shell, SWT.NONE);
		composite.setLayout(new CountingLayout());
		for (int i = 0; i < 3; i++) {
			new Button(composite, SWT.PUSH);
		}
		shell.setSize(400, 300);
		return composite;
	}

	@Test
	public void testZoomChangeCompletesIfControlIsDisposedBeforeItIsAdapted() {
		Shell shell = new Shell(Display.getDefault());
		try {
			CountingLayout layout = new CountingLayout();
			shell.setLayout(layout);
			// A composite without a layout is adapted synchronously, before its siblings
			Canvas canvas = new Canvas(shell, SWT.NONE);
			Button disposedButton = new Button(shell, SWT.PUSH);
			Button subsequentButton = new Button(shell, SWT.PUSH);
			canvas.addListener(SWT.ZoomChanged, _ -> disposedButton.dispose());
			int scaledZoom = shell.nativeZoom * 2;
			int layoutCountBefore = layout.layoutCount;

			DPITestUtil.changeDPIZoomOnMonitorChange(shell, scaledZoom);

			assertTrue(((Control.DPIChangeExecution) shell.lastDpiChangeEvent.data).isComplete(),
					"The zoom change must complete if a control is disposed before it is adapted");
			assertEquals(scaledZoom, subsequentButton.getAutoscalingZoom(), "All remaining controls must be adapted to the new zoom");
			// One layout is caused by resizing the shell for the new zoom, the other one
			// concludes the zoom change
			assertEquals(layoutCountBefore + 2, layout.layoutCount, "The shell must be laid out once the zoom change is complete");
		} finally {
			shell.dispose();
		}
	}

	@Test
	public void testCTabFolderAdaptsToZoomChangeWithoutPaint() {
		Display display = Display.getDefault();
		// The shells stay invisible, so the zoom change does not paint the folders
		CTabFolder folder = createCTabFolderAndChangeZoom(display, 150);
		int tabHeight = folder.getTabHeight();
		Rectangle controlBounds = folder.getSelection().getControl().getBoundsInPixels();

		CTabFolder paintedFolder = createCTabFolderAndChangeZoom(display, 150);
		paint(paintedFolder);
		paintedFolder.getShell().layout(true, true);

		assertEquals(paintedFolder.getTabHeight(), tabHeight, "tab height");
		assertEquals(paintedFolder.getSelection().getControl().getBoundsInPixels(), controlBounds,
				"bounds of the selected control");
	}

	private static CTabFolder createCTabFolderAndChangeZoom(Display display, int zoom) {
		Shell shell = new Shell(display);
		DPITestUtil.changeDPIZoom(shell, 100);
		shell.setLayout(new FillLayout());
		CTabFolder folder = new CTabFolder(shell, SWT.BORDER);
		CTabItem item = new CTabItem(folder, SWT.NONE);
		item.setText("Tab");
		item.setControl(new Composite(folder, SWT.NONE));
		folder.setSelection(item);
		shell.setSize(400, 300);
		shell.layout(true, true);
		// Pending updates of the folder must not adapt it to the new zoom by chance
		while (display.readAndDispatch()) {
		}
		DPITestUtil.changeDPIZoom(shell, zoom);
		return folder;
	}

	private static void paint(Control control) {
		GC gc = new GC(control);
		try {
			Event event = new Event();
			event.gc = gc;
			control.notifyListeners(SWT.Paint, event);
		} finally {
			gc.dispose();
		}
	}

	private static final class CountingLayout extends Layout {
		int layoutCount;

		@Override
		protected Point computeSize(Composite composite, int wHint, int hHint, boolean flushCache) {
			return new Point(wHint == SWT.DEFAULT ? 100 : wHint, hHint == SWT.DEFAULT ? 100 : hHint);
		}

		@Override
		protected void layout(Composite composite, boolean flushCache) {
			layoutCount++;
		}
	}

}