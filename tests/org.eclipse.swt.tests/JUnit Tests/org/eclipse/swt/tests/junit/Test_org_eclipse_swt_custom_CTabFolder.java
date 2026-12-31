/*******************************************************************************
 * Copyright (c) 2000, 2020 IBM Corporation and others.
 *
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     IBM Corporation - initial API and implementation
 *******************************************************************************/
package org.eclipse.swt.tests.junit;


import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.custom.CTabFolder2Listener;
import org.eclipse.swt.custom.CTabFolderEvent;
import org.eclipse.swt.custom.CTabFolderRenderer;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.custom.SashForm;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.FontData;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.ImageGcDrawer;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.internal.DPIUtil;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Layout;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swt.widgets.ToolBar;
import org.eclipse.swt.widgets.ToolItem;
import org.eclipse.swt.widgets.Widget;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Automated Test Suite for class org.eclipse.swt.custom.CTabFolder
 *
 * @see org.eclipse.swt.custom.CTabFolder
 */
@SuppressWarnings("restriction")
public class Test_org_eclipse_swt_custom_CTabFolder extends Test_org_eclipse_swt_widgets_Composite {

@Override
@BeforeEach
public void setUp() {
	super.setUp();
	shell.setLayout(new FillLayout());
	makeCleanEnvironment();
}

@Override
@Test
public void test_ConstructorLorg_eclipse_swt_widgets_CompositeI() {
}

@Override
@Test
public void test_computeSizeIIZ() {
}

@Override
@Test
public void test_computeTrimIIII() {
}

@Override
@Test
public void test_getClientArea() {
}

@Override
@Test
public void test_setBackgroundLorg_eclipse_swt_graphics_Color() {
}

@Override
@Test
public void test_setFontLorg_eclipse_swt_graphics_Font() {
}

/* custom */
protected CTabFolder ctabFolder;

/**
 * Dispose all widgets in shell and create a new empty {@link CTabFolder}.
 */
private void makeCleanEnvironment() {
	makeCleanEnvironment(SWT.NONE);
}

/**
 * Dispose all widgets in shell and create a new empty {@link CTabFolder}.
 *
 * @param style style bits for the {@link CTabFolder}
 */
private void makeCleanEnvironment(int style) {
	Control[] children = shell.getChildren();
	for (Control child : children) {
		child.dispose();
	}
	ctabFolder = new CTabFolder(shell, style);
	setWidget(ctabFolder);
}

private void createTabFolder(List<String> events) {
	createTabFolder(events, 3);
}

private void createTabFolder(List<String> events, int numItems) {
	makeCleanEnvironment();
	for (int i = 0; i < numItems; i++) {
		CTabItem item = new CTabItem(ctabFolder, SWT.NONE);
		item.setText("CTabItem &" + i);
		item.setToolTipText("CTabItem ToolTip" + i);
		Text itemText = new Text(ctabFolder, SWT.MULTI | SWT.BORDER);
		itemText.setText("\nText for CTabItem " + i + "\n\n\n");
		item.setControl(itemText);
		if (events != null) {
			hookExpectedEvents(item, getTestName(), events);
			hookExpectedEvents(itemText, getTestName(), events);
		}
	}
	ctabFolder.setSelection(ctabFolder.getItem(0));
}

@Test
public void test_ItemCountListeners() {
	int expectedTabsCount = 1;
	int expectedEventsCount = 0;
	createTabFolder(null, expectedTabsCount);
	AtomicLong itemCount = new AtomicLong();
	AtomicLong callCount = new AtomicLong();
	Consumer<CTabFolderEvent> tabCountUpdate = _ -> {
		itemCount.set(ctabFolder.getItemCount());
		callCount.incrementAndGet();
	};
	ctabFolder.addCTabFolder2Listener(CTabFolder2Listener.itemsCountAdapter(tabCountUpdate));

	CTabItem item1 = new CTabItem(ctabFolder, SWT.NONE);
	expectedTabsCount ++;
	expectedEventsCount++;
	assertEquals(expectedTabsCount, ctabFolder.getItemCount());
	assertEquals(ctabFolder.getItemCount(), itemCount.get());
	assertEquals(expectedEventsCount, callCount.get());

	CTabItem item2 = new CTabItem(ctabFolder, SWT.NONE);
	expectedEventsCount++;
	expectedTabsCount ++;
	assertEquals(expectedTabsCount, ctabFolder.getItemCount());
	assertEquals(ctabFolder.getItemCount(), itemCount.get());
	assertEquals(expectedEventsCount, callCount.get());

	item1.dispose();
	expectedEventsCount++;
	expectedTabsCount --;
	assertEquals(expectedTabsCount, ctabFolder.getItemCount());
	assertEquals(ctabFolder.getItemCount(), itemCount.get());
	assertEquals(expectedEventsCount, callCount.get());

	item2.dispose();
	expectedEventsCount++;
	expectedTabsCount --;
	assertEquals(expectedTabsCount, ctabFolder.getItemCount());
	assertEquals(ctabFolder.getItemCount(), itemCount.get());
	assertEquals(expectedEventsCount, callCount.get());
}

@Test
public void test_consistency_KeySelection() {
	List<String> events = new ArrayList<>();
	createTabFolder(events);
	consistencyEvent(0, SWT.ARROW_RIGHT, 0, 0, ConsistencyUtility.KEY_PRESS, events, false);
}

@Test
public void test_consistency_MouseSelection() {
	List<String> events = new ArrayList<>();
	createTabFolder(events);
	consistencyPrePackShell();
	consistencyEvent(ctabFolder.getSize().x/2, 5, 1, 0, ConsistencyUtility.MOUSE_CLICK, events);
}

@Test
public void test_consistency_PgdwnSelection () {
	List<String> events = new ArrayList<>();
	createTabFolder(events);
	consistencyEvent(0, SWT.CTRL, 0, SWT.PAGE_DOWN, ConsistencyUtility.DOUBLE_KEY_PRESS, events, false);
}

@Test
public void test_consistency_PgupSelection () {
	List<String> events = new ArrayList<>();
	createTabFolder(events);
	ctabFolder.setSelection(2);
	consistencyEvent(0, SWT.CTRL, 0, SWT.PAGE_UP, ConsistencyUtility.DOUBLE_KEY_PRESS, events, false);
}

@Test
public void test_consistency_MenuDetect () {
	List<String> events = new ArrayList<>();
	createTabFolder(events);
	ctabFolder.setSelection(1);
	consistencyEvent(50, 5, 3, 0, ConsistencyUtility.MOUSE_CLICK, events);
}

@Test
public void test_consistency_DragDetect () {
	List<String> events = new ArrayList<>();
	createTabFolder(events);
	ctabFolder.setSelection(1);
	consistencyEvent(50, 5, 70, 10, ConsistencyUtility.MOUSE_DRAG, events);
}

@Test
public void test_setHighlightEnabled () {
	assertTrue(ctabFolder.getHighlightEnabled());
	ctabFolder.setHighlightEnabled(false);
	assertFalse(ctabFolder.getHighlightEnabled());
	ctabFolder.setHighlightEnabled(true);
	assertTrue(ctabFolder.getHighlightEnabled());
}

@Disabled("Currently failing due to Bug 507611. E.g: Height is 50 instead of being at least 59")
@Test
public void test_checkSize() {
	shell.setLayout(new GridLayout(1, false));
	Text text2 = new Text(shell, SWT.SINGLE | SWT.LEAD | SWT.BORDER);
	text2.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
	text2.setText("This control takes the initial focus.");

	Color red = shell.getDisplay().getSystemColor(SWT.COLOR_RED);
	Image systemImage = shell.getDisplay().getSystemImage(SWT.ICON_INFORMATION);

	CTabFolder folder = new CTabFolder(shell, SWT.BORDER);
	folder.setLayoutData(new GridData(SWT.FILL, SWT.BEGINNING, true, false));
	folder.setSelectionBackground(red);
	for (int i = 0; i < 3; i++) {
		CTabItem item = new CTabItem(folder, SWT.CLOSE);
		item.setText("Item " + i);
		Text text = new Text(folder, SWT.MULTI);
		text.setText("Content for Item " + i);
		item.setImage(systemImage);
		item.setControl(text);
	}
	folder.setSelection(0);
	shell.pack();
	shell.open();
	int folderY = folder.getSize().y;
	int expectedminHeight = systemImage.getImageData().height + text2.getFont().getFontData()[0].getHeight();
	assertTrue(folderY > expectedminHeight);
}

/**
 * Test for bug 528251.
 *
 * We define two {@link CTabFolder tab folders}, of which one has a nested tab folder.
 * We validate that selecting the nested tab does not break selection highlight for the top-level tabs.
 * <p>
 * See also {@code org.eclipse.swt.tests.manual.Bug528251_CTabFolder_nested_highlighting}
 */
@Test
public void test_nestedTabHighlighting () {
	CTabFolder partStackTabFolder = new CTabFolder(shell, SWT.NONE);

	CTabItem consoleViewTab = new CTabItem(partStackTabFolder, SWT.NONE);
	consoleViewTab.setText("Console View");

	SashForm anotherView = new SashForm(partStackTabFolder, SWT.NONE);
	CTabItem anotherViewTab = new CTabItem(partStackTabFolder, SWT.NONE);
	anotherViewTab.setText("Other View");
	anotherViewTab.setControl(anotherView);
	CTabFolder anotherViewNestedTabFolder = new CTabFolder(anotherView, SWT.NONE);
	CTabItem anotherViewNestedTab = new CTabItem(anotherViewNestedTabFolder, SWT.NONE);
	anotherViewNestedTab.setText("nested tab");

	shell.pack();
	shell.open();

	processEvents();

	// nothing is selected, expect no highlight
	boolean shouldHighlightConsoleViewTab = reflection_shouldHighlight(partStackTabFolder);
	assertFalse(shouldHighlightConsoleViewTab);

	// "click" on the Console View tab
	partStackTabFolder.notifyListeners(SWT.Activate, new Event());
	partStackTabFolder.setSelection(consoleViewTab);
	// "click" on the Other View tab, per default the first sub-tab is also highlighted
	partStackTabFolder.setSelection(anotherViewTab);
	anotherViewNestedTabFolder.notifyListeners(SWT.Activate, new Event());
	// "click" on the nested tab
	anotherViewNestedTabFolder.setSelection(anotherViewNestedTab);
	partStackTabFolder.setSelection(consoleViewTab);
	// "click" on the Console View tab, this hides and deactivates the nested CTabFolder
	anotherViewNestedTabFolder.notifyListeners(SWT.Deactivate, new Event());
	processEvents();

	// the Console View tab is selected, so it should still be highlighted
	shouldHighlightConsoleViewTab = reflection_shouldHighlight(partStackTabFolder);
	assertTrue(shouldHighlightConsoleViewTab);
}

/** Test for Bug 559887: Chevron not updated on foreground color or font change. */
@Test
public void test_chevronAppearanceChanged() {
	Display display = shell.getDisplay();
	createTabFolder(null);
	shell.open();
	processEvents();
	ToolItem chevron = showChevron();

	Image oldChevronImg = new Image(display, chevron.getImage(), SWT.IMAGE_COPY);
	Font newFont = null;
	try {
		ctabFolder.setForeground(display.getSystemColor(SWT.COLOR_DARK_GREEN));
		Image newChevronImg = chevron.getImage();
		ImageTestUtil.assertImagesNotEqual(oldChevronImg.getImageData(), newChevronImg.getImageData());

		oldChevronImg.dispose();
		oldChevronImg = new Image(display, newChevronImg, SWT.IMAGE_COPY);

		FontData[] existingFontData = ctabFolder.getFont().getFontData();
		existingFontData[0].setName(SwtTestUtil.testFontName);
		existingFontData[0].setStyle(SWT.BOLD | SWT.ITALIC);
		newFont = new Font(display, existingFontData);
		ctabFolder.setFont(newFont);
		newChevronImg = chevron.getImage();
		ImageTestUtil.assertImagesNotEqual(oldChevronImg.getImageData(), newChevronImg.getImageData());
	} finally {
		oldChevronImg.dispose();
		if (newFont != null) {
			newFont.dispose();
		}
	}
}

@Test
public void test_childControlOverlap() {
	BiConsumer<Control, Integer> setTopRightAndCheckOverlap = (control, style) -> {
		if (style == 0) {
			ctabFolder.setTopRight(control);
		} else {
			ctabFolder.setTopRight(control, style);
		}
		processEvents();

		// a wrapping top right control moves to its own row instead of needing room in the tab row
		int topRightWidth = control != null && (style & SWT.WRAP) == 0 ? control.computeSize(SWT.DEFAULT, SWT.DEFAULT).x : 0;
		checkElementOverlapIfTrailingControlsFit(topRightWidth, () -> ", top right style " + style);
		checkNoOverlapAtAnyShellWidth(topRightWidth, ", top right style " + style);
	};

	makeCleanEnvironment(SWT.CLOSE);
	shell.setLayout(new FillLayout());
	// showChevron() shrinks to 3/4 of the tab widths, so the tabs must first fit uncompressed
	shell.setSize(640, 480);
	SwtTestUtil.openShell(shell);

	Label topRightControl = new Label(ctabFolder, SWT.BORDER);
	topRightControl.setText("TopRight");

	// Extra test for bug 384851. TopRight control set but no items.
	setTopRightAndCheckOverlap.accept(topRightControl, SWT.FILL);
	setTopRightAndCheckOverlap.accept(null, 0);

	for (int i = 1; i <= 5; i++) {
		CTabItem tabItem = new CTabItem(ctabFolder, SWT.NONE);
		tabItem.setText("Item" + i);
		Composite filler = new Composite(ctabFolder, SWT.NONE);
		filler.setBackground(filler.getDisplay().getSystemColor(SWT.COLOR_GREEN + i));
		tabItem.setControl(filler);
	}

	checkElementOverlap(ctabFolder);

	setTopRightAndCheckOverlap.accept(topRightControl, 0);
	setTopRightAndCheckOverlap.accept(topRightControl, SWT.RIGHT | SWT.WRAP);
	setTopRightAndCheckOverlap.accept(topRightControl, SWT.FILL);
	setTopRightAndCheckOverlap.accept(null, 0);

	ctabFolder.setMinimizeVisible(true);
	checkElementOverlap(ctabFolder);

	setTopRightAndCheckOverlap.accept(topRightControl, 0);
	setTopRightAndCheckOverlap.accept(topRightControl, SWT.RIGHT | SWT.WRAP);
	setTopRightAndCheckOverlap.accept(topRightControl, SWT.FILL);
	setTopRightAndCheckOverlap.accept(null, 0);

	ctabFolder.setMinimizeVisible(false);
	ctabFolder.setMaximizeVisible(true);
	checkElementOverlap(ctabFolder);

	setTopRightAndCheckOverlap.accept(topRightControl, 0);
	setTopRightAndCheckOverlap.accept(topRightControl, SWT.RIGHT | SWT.WRAP);
	setTopRightAndCheckOverlap.accept(topRightControl, SWT.FILL);
	setTopRightAndCheckOverlap.accept(null, 0);

	ctabFolder.setMinimizeVisible(true);
	checkElementOverlap(ctabFolder);

	setTopRightAndCheckOverlap.accept(topRightControl, 0);
	setTopRightAndCheckOverlap.accept(topRightControl, SWT.RIGHT | SWT.WRAP);
	setTopRightAndCheckOverlap.accept(topRightControl, SWT.FILL);
	setTopRightAndCheckOverlap.accept(null, 0);

	// some extra tests including chevron
	showChevron();
	checkElementOverlap(ctabFolder);
	ctabFolder.setMinimizeVisible(true);
	checkElementOverlap(ctabFolder);
	ctabFolder.setMaximizeVisible(true);
	checkElementOverlap(ctabFolder);
	setTopRightAndCheckOverlap.accept(topRightControl, 0);
	setTopRightAndCheckOverlap.accept(topRightControl, SWT.RIGHT | SWT.WRAP);
	setTopRightAndCheckOverlap.accept(topRightControl, SWT.FILL);
	setTopRightAndCheckOverlap.accept(null, 0);
}

/**
 * Test that a topRight control with SWT.RIGHT | SWT.WRAP renders inline
 * when there is sufficient horizontal space, and wraps to a second row
 * when space is tight. Verifies that the control is not clipped vertically
 * when inline (tab row must grow to accommodate taller controls like Text).
 *
 * See https://github.com/eclipse-platform/eclipse.platform.swt/issues/3138
 */
@Test
public void test_topRightWrapOverflow() {
	makeCleanEnvironment(SWT.BORDER);
	shell.setSize(800, 400);
	shell.setLayout(new FillLayout());

	for (int i = 1; i <= 3; i++) {
		CTabItem item = new CTabItem(ctabFolder, SWT.CLOSE);
		item.setText("Tab " + i);
		Label content = new Label(ctabFolder, SWT.NONE);
		content.setText("Content " + i);
		item.setControl(content);
	}
	ctabFolder.setSelection(0);

	// Create a topRight composite with a ToolBar and a Text (search field),
	// similar to Eclipse view toolbars (e.g., EGit Staging View)
	Composite topRight = new Composite(ctabFolder, SWT.NONE);
	GridLayout gl = new GridLayout(2, false);
	gl.marginHeight = 0;
	gl.marginWidth = 0;
	topRight.setLayout(gl);

	ToolBar toolbar = new ToolBar(topRight, SWT.FLAT);
	for (int i = 0; i < 3; i++) {
		ToolItem ti = new ToolItem(toolbar, SWT.PUSH);
		ti.setText("B" + i);
	}
	Text searchText = new Text(topRight, SWT.BORDER | SWT.SEARCH);
	searchText.setMessage("Filter...");
	searchText.setLayoutData(new GridData(80, SWT.DEFAULT));

	ctabFolder.setTopRight(topRight, SWT.RIGHT | SWT.WRAP);

	SwtTestUtil.openShell(shell);
	processEvents();

	// With 800px shell, there is plenty of space — topRight must be inline
	Rectangle topRightBounds = topRight.getBounds();
	CTabItem firstTab = ctabFolder.getItem(0);
	Rectangle tabBounds = firstTab.getBounds();

	// topRight should be on the same row as the tabs (y positions overlap)
	assertTrue(topRightBounds.y < tabBounds.y + tabBounds.height,
			"topRight should be on the same row as tabs when there is enough space. "
			+ "topRight.y=" + topRightBounds.y + " tab.bottom=" + (tabBounds.y + tabBounds.height));

	// topRight must not be clipped: its full height should be visible within the folder
	Rectangle folderBounds = ctabFolder.getBounds();
	assertTrue(topRightBounds.y >= 0,
			"topRight must not be clipped at the top. topRight.y=" + topRightBounds.y);
	assertTrue(topRightBounds.y + topRightBounds.height <= folderBounds.height,
			"topRight must not be clipped at the bottom");

	// Now shrink the shell so there is not enough space — topRight should wrap
	int totalTabWidth = 0;
	for (CTabItem item : ctabFolder.getItems()) {
		totalTabWidth += item.getBounds().width;
	}
	int topRightWidth = topRight.computeSize(SWT.DEFAULT, SWT.DEFAULT).x;
	// Make shell narrow enough that tabs + topRight don't fit
	shell.setSize(totalTabWidth + topRightWidth / 2, 400);
	processEvents();

	topRightBounds = topRight.getBounds();
	tabBounds = ctabFolder.getItem(0).getBounds();

	// topRight should now be below the tab row (wrapped)
	assertTrue(topRightBounds.y >= tabBounds.y + tabBounds.height,
			"topRight should wrap below tabs when space is tight. "
			+ "topRight.y=" + topRightBounds.y + " tab.bottom=" + (tabBounds.y + tabBounds.height));
}

/**
 * A top right tool bar squeezed by a transient narrow layout must return to its place
 * in the tab row once there is space again. Test for issue 3608.
 */
@Test
public void test_topRightToolBarKeepsPlaceAfterTransientNarrowLayout() throws InterruptedException {
	makeCleanEnvironment(SWT.BORDER);
	shell.setSize(400, 300);

	CTabItem item = new CTabItem(ctabFolder, SWT.CLOSE);
	item.setText("Tab");
	ctabFolder.setSelection(0);

	Composite topRight = new Composite(ctabFolder, SWT.NONE);
	topRight.setLayout(new FillLayout());
	ToolBar toolbar = new ToolBar(topRight, SWT.FLAT | SWT.RIGHT | SWT.WRAP);
	Image image = new Image(shell.getDisplay(), 16, 16);
	try {
		for (int i = 0; i < 3; i++) {
			new ToolItem(toolbar, SWT.PUSH).setImage(image);
		}
		ctabFolder.setTopRight(topRight, SWT.RIGHT | SWT.WRAP);

		SwtTestUtil.openShell(shell);
		processEvents();
		Rectangle initialBounds = topRight.getBounds();
		Point initialSize = toolbar.computeSize(SWT.DEFAULT, SWT.DEFAULT);

		// GTK allocates the squeezed tool bar asynchronously
		ctabFolder.setSize(60, 300);
		SwtTestUtil.processEvents(500, null);
		assertEquals(initialSize, toolbar.computeSize(SWT.DEFAULT, SWT.DEFAULT),
				"a squeezed tool bar must keep its preferred size");

		shell.layout(true);
		SwtTestUtil.processEvents(500, null);
		assertEquals(initialBounds, topRight.getBounds(), "topRight should return to its place in the tab row");
	} finally {
		image.dispose();
	}
}

/**
 * A tab control is rescaled after the folder itself, so the folder must recompute
 * its tab height once a tab control reports a zoom change. Test for issue 3456.
 */
@Test
public void test_tabHeightRecomputedOnTabControlZoomChange() {
	makeCleanEnvironment();
	shell.setSize(800, 400);

	CTabItem item = new CTabItem(ctabFolder, SWT.NONE);
	item.setText("Tab 1");
	ctabFolder.setSelection(0);

	int topRightHeight = 20;
	Composite topRight = new Composite(ctabFolder, SWT.NONE);
	FixedSizeLayout topRightLayout = new FixedSizeLayout(60, topRightHeight);
	topRight.setLayout(topRightLayout);
	ctabFolder.setTopRight(topRight, SWT.RIGHT | SWT.WRAP);

	SwtTestUtil.openShell(shell);
	processEvents();

	int defaultTabHeight = ctabFolder.getTabHeight();

	// A taller tab control makes the folder grow its tab height
	topRightLayout.height = defaultTabHeight * 3;
	ctabFolder.setTabHeight(SWT.DEFAULT);
	processEvents();
	int grownTabHeight = ctabFolder.getTabHeight();
	assertTrue(grownTabHeight > defaultTabHeight, "tab height should grow with the tab control");

	// Shrinking the tab control alone leaves the tab height stale, which is the state
	// the folder ends up in after measuring a control that was not yet rescaled
	topRightLayout.height = topRightHeight;
	assertEquals(grownTabHeight, ctabFolder.getTabHeight(), "precondition: tab height is stale");

	Event zoomChanged = new Event();
	zoomChanged.detail = DPIUtil.getDeviceZoom();
	topRight.notifyListeners(SWT.ZoomChanged, zoomChanged);
	processEvents();

	assertEquals(defaultTabHeight, ctabFolder.getTabHeight(),
			"tab height should be recomputed after a zoom change of a tab control");
}

/**
 * Min/max and chevron icon can appear below tab row.
 * Test for bug 499215, 533582.
 */
@Tag("gtk4-todo")
@Test
public void test_iconWrappedOnNextLine() {
	createTabFolder(null);

	FontData[] existingFontData = ctabFolder.getFont().getFontData();
	existingFontData[0].setName(SwtTestUtil.testFontName);
	existingFontData[0].setHeight(3);
	Font smallFont = new Font(ctabFolder.getDisplay(), existingFontData);
	try {
		SwtTestUtil.openShell(shell);
		ctabFolder.setFont(smallFont);

		ctabFolder.setMaximizeVisible(true);
		processEvents();
		assertTabElementsInLine();

		createTabFolder(null, 20);
		ctabFolder.setFont(smallFont);
		shell.layout(true, true);
		showChevron();
		processEvents();
		assertTabElementsInLine();
	} finally {
		smallFont.dispose();
	}
}

@Test
public void test_selectedImageVisible() {
	createTabFolder(null);

	ctabFolder.setSelectedImageVisible(true);
	assertTrue(ctabFolder.getSelectedImageVisible());

	ctabFolder.setSelectedImageVisible(false);
	assertFalse(ctabFolder.getSelectedImageVisible());

}

private void processEvents() {
	Display display = shell.getDisplay();

	while (display.readAndDispatch()) {
		//
	}
}

private static boolean reflection_shouldHighlight(CTabFolder partStackTabs) {
	String shouldHighlightMethodName = "shouldHighlight";
	Class<?> cTabFolderClass = CTabFolder.class;

	boolean shouldHighlightConsoleViewTab = false;
	try {
		Method method = cTabFolderClass.getDeclaredMethod(shouldHighlightMethodName);
		method.setAccessible(true);
		Object result = method.invoke(partStackTabs);
		Boolean shouldHighlight = (Boolean) result;
		shouldHighlightConsoleViewTab = shouldHighlight.booleanValue();
	} catch (Throwable t) {
		String message = "reflection call to " + cTabFolderClass.getName() + "." + shouldHighlightMethodName + "() failed";
		throw new AssertionError(message, t);
	}

	return shouldHighlightConsoleViewTab;
}

@Test
public void test_childControlOverlapAtAnyWidth() {
	// the folders get explicit bounds
	shell.setLayout(null);
	SwtTestUtil.openShell(shell);
	FontData[] fontData = shell.getFont().getFontData();
	// the width of the chevron depends on the font
	for (int fontHeight = 9; fontHeight <= 24; fontHeight++) {
		fontData[0].setHeight(fontHeight);
		Font font = new Font(shell.getDisplay(), fontData);
		try {
			for (int width = 300; width >= 130; width -= 3) {
				checkNoOverlapOnFirstLayout(SWT.CLOSE, font, width);
				checkNoOverlapOnFirstLayout(SWT.CLOSE | SWT.SINGLE, font, width);
			}
		} finally {
			font.dispose();
		}
	}
}

/** Uses a new folder so that the chevron is shown for the first time at the given width. */
private void checkNoOverlapOnFirstLayout(int style, Font font, int width) {
	CTabFolder folder = new CTabFolder(shell, style);
	try {
		folder.setFont(font);
		for (int i = 1; i <= 5; i++) {
			new CTabItem(folder, SWT.NONE).setText("Item" + i);
		}
		// the selected tab is sized against the chevron
		folder.setSelection(0);
		folder.setMinimizeVisible(true);
		folder.setMaximizeVisible(true);
		folder.setBounds(0, 0, width, 100);
		if (!trailingControlsFit(folder, 0)) {
			return;
		}
		checkElementOverlap(folder, () -> ", style " + style + ", font height " + font.getFontData()[0].getHeight());
	} finally {
		folder.dispose();
	}
}

/** Resizes the shell through a range of widths and checks for overlap at each width the trailing controls fit into. */
private void checkNoOverlapAtAnyShellWidth(int topRightWidth, String context) {
	Point size = shell.getSize();
	int checkedWidths = 0;
	for (int width = 200; width < 500; width++) {
		shell.setSize(width, size.y);
		processEvents();
		int shellWidth = width;
		if (checkElementOverlapIfTrailingControlsFit(topRightWidth, () -> context + ", shell width " + shellWidth)) {
			checkedWidths++;
		}
	}
	assertTrue(checkedWidths > 0, "no shell width left room for the trailing controls" + context);
	shell.setSize(size);
	processEvents();
	checkElementOverlapIfTrailingControlsFit(topRightWidth, () -> context);
}

/**
 * Checks for overlapping elements if the folder has room for its tool bars, the top right control of the given
 * width and the shown tab. On GTK4 the shell does not always get the requested width.
 *
 * @return whether the check ran
 */
private boolean checkElementOverlapIfTrailingControlsFit(int topRightWidth, Supplier<String> context) {
	// the selected tab shows even if it does not fit, and the chevron follows it
	CTabItem shownItem = ctabFolder.getSelection() != null ? ctabFolder.getSelection()
			: ctabFolder.getItemCount() > 0 ? ctabFolder.getItem(0) : null;
	int shownItemWidth = shownItem != null ? shownItem.getBounds().width : 0;
	if (!trailingControlsFit(ctabFolder, topRightWidth + shownItemWidth)) {
		return false;
	}
	checkElementOverlap(ctabFolder, context);
	return true;
}

/** Whether the folder is wide enough for its tool bars and other content of the given width, plus the spacing around them. */
private static boolean trailingControlsFit(CTabFolder folder, int otherWidth) {
	int width = otherWidth + 10;
	for (Control child : folder.getChildren()) {
		if (child instanceof ToolBar toolBar && toolBar.isVisible()) {
			width += toolBar.computeSize(SWT.DEFAULT, SWT.DEFAULT).x;
		}
	}
	return folder.getSize().x >= width;
}

/**
 * Resize shell so that the ctabFolder must show the chevron.
 * <p>
 * Throws exception on failure or if chevron not found.
 * </p>
 *
 * @return the chevron widget
 */
private ToolItem showChevron() {
	int itemWidth = 0;
	for (CTabItem item : ctabFolder.getItems()) {
		itemWidth += item.getBounds().width;
	}
	// resize shell to force a chevron
	int newWidth = itemWidth*3/4;
	shell.setSize(newWidth, shell.getSize().y);
	boolean resizeFailed = Math.abs(newWidth - shell.getSize().x) > 10;
	ToolItem chevron = getChevron(ctabFolder);
	assertNotNull(chevron, "Chevron not shown" + (resizeFailed
			? ". Shell could not be resized to the desired size. Tab row width might be smaller than the minimum shell width."
			: ""));
	return chevron;
}

/**
 * Find chevron item in CTabFolder. Does not use reflection but searches for a
 * control which seem to be the chevron based on button style and tooltip text.
 *
 * @param tabFolder CTabFolder to search in
 * @return the chevron item or <code>null</code> if not found or not shown
 */
private ToolItem getChevron(CTabFolder tabFolder) {
	for (Control child : tabFolder.getChildren()) {
		if (child instanceof ToolBar toolBar) {
			for (ToolItem toolItem : toolBar.getItems()) {
				if ((toolItem.getStyle() & SWT.PUSH) != 0
						&& toolItem.getText().isEmpty()
						&& SWT.getMessage("SWT_ShowList").equals(toolItem.getToolTipText())
						&& toolItem.getImage() != null) {
					return toolItem;
				}
			}
		}
	}
	return null;
}

private void checkElementOverlap(CTabFolder tabFolder) {
	checkElementOverlap(tabFolder, () -> "");
}

private void checkElementOverlap(CTabFolder tabFolder, Supplier<String> context) {
	Rectangle folderBounds = tabFolder.getBounds();
	ArrayList<Widget> subControls = new ArrayList<>();
	subControls.addAll(Arrays.asList(reflection_getChildControls(tabFolder)));
	subControls.addAll(Arrays.asList(tabFolder.getItems()));
	for (int i = 0; i < subControls.size(); i++) {
		Widget a = subControls.get(i);
		Rectangle boundsA = getVisibleBounds(a);
		if (boundsA == null)
			continue;
		for (int j = i + 1; j < subControls.size(); j++) {
			Widget b = subControls.get(j);
			Rectangle boundsB = getVisibleBounds(b);
			if (boundsB == null)
				continue;
			assertFalse(boundsA.intersects(boundsB),
					() -> a + " " + boundsA + " overlaps " + b + " " + boundsB + ", folder " + folderBounds + context.get());
		}
		assertEquals(folderBounds.intersection(boundsA), boundsA,
				() -> a + " " + boundsA + " exceeds folder " + folderBounds + context.get());
	}
}

private static Rectangle getVisibleBounds(Widget widget) {
	if (widget instanceof Control c) {
		return c.isVisible() ? c.getBounds() : null;
	}
	if (widget instanceof CTabItem item) {
		return item.isShowing() ? item.getBounds() : null;
	}
	return null;
}

private static Control[] reflection_getChildControls(CTabFolder tabFolder) {
	String childControlArrayName = "controls";
	try {
		Field field = CTabFolder.class.getDeclaredField(childControlArrayName);
		field.setAccessible(true);
		return (Control[]) field.get(tabFolder);
	} catch (Exception e) {
		fail("Failed to access controls via reflections.");
		return null;
	}
}

/**
 * Check if all CTabItems and toolbar icons like min/max, chevron are all in one line and not wrapped.
 */
private void assertTabElementsInLine() {
	List<Rectangle> tabBarElementBounds = new ArrayList<>();
	Arrays.stream(ctabFolder.getItems()).filter(CTabItem::isShowing).map(this::getBoundsInShell).forEach(tabBarElementBounds::add);
	for (Control child : ctabFolder.getChildren()) {
		if (child instanceof ToolBar toolBarChild) {
			for (ToolItem toolItem : toolBarChild.getItems()) {
				if (toolItem.getImage() != null) {
					tabBarElementBounds.add(getBoundsInShell(toolItem));
				}
			}
		}
	}
	Rectangle maxBound = tabBarElementBounds.get(0);
	for (Rectangle bound : tabBarElementBounds) {
		if (bound.height > maxBound.height) {
			assertTrue(bound.y <= maxBound.y && (bound.y + bound.height) >= (maxBound.y + maxBound.height));
			maxBound = bound;
		} else {
			assertTrue(bound.y >= maxBound.y && (bound.y + bound.height) <= (maxBound.y + maxBound.height));
		}
	}
}

private Rectangle getBoundsInShell(Widget control) {
	Control parent;
	Rectangle bounds;
	if (control instanceof Control c) {
		parent = c.getParent();
		bounds = c.getBounds();
	} else if (control instanceof CTabItem cTab) {
		parent = cTab.getParent();
		bounds = cTab.getBounds();
	} else if (control instanceof ToolItem toolItem) {
		parent = toolItem.getParent();
		bounds = toolItem.getBounds();
	} else {
		throw new UnsupportedOperationException("Widget must provide bounds and parent");
	}
	if (parent != null && !(parent instanceof Shell)) {
		Rectangle absParentBound = getBoundsInShell(parent);
		bounds.x += absParentBound.x;
		bounds.y += absParentBound.y;
	}
	return bounds;
}

@Test
public void test_setTabPosition_invalidArgument() {
	makeCleanEnvironment();
	assertThrows(IllegalArgumentException.class, () -> ctabFolder.setTabPosition(SWT.LEFT));
}

@Test
public void test_setTabHeight_invalidArgument() {
	makeCleanEnvironment();
	assertThrows(IllegalArgumentException.class, () -> ctabFolder.setTabHeight(-2));
}

@Test
public void test_setSingle_onlySelectedTabShowing() {
	createTabFolder(null, 5);
	shell.setSize(800, 400);
	SwtTestUtil.openShell(shell);
	processEvents();

	ctabFolder.setSingle(true);
	processEvents();

	// in single mode, only the selected tab should be showing
	int selectedIdx = ctabFolder.getSelectionIndex();
	for (int i = 0; i < ctabFolder.getItemCount(); i++) {
		if (i == selectedIdx) {
			assertTrue(ctabFolder.getItem(i).isShowing(),
					"Selected tab at index " + i + " should be showing in single mode");
		}
	}
}

@Test
public void test_getSelection_empty() {
	makeCleanEnvironment();
	assertNull(ctabFolder.getSelection());
	assertEquals(-1, ctabFolder.getSelectionIndex());
}

@Test
public void test_setSelection_outOfRange() {
	createTabFolder(null, 3);
	ctabFolder.setSelection(0);
	assertEquals(0, ctabFolder.getSelectionIndex());

	// out of range should not change selection
	ctabFolder.setSelection(-1);
	assertEquals(0, ctabFolder.getSelectionIndex());

	ctabFolder.setSelection(99);
	assertEquals(0, ctabFolder.getSelectionIndex());
}

@Test
public void test_minimized_maximized_mutualExclusion() {
	makeCleanEnvironment();

	assertFalse(ctabFolder.getMinimized());
	assertFalse(ctabFolder.getMaximized());

	ctabFolder.setMinimized(true);
	assertTrue(ctabFolder.getMinimized());
	assertFalse(ctabFolder.getMaximized());

	// setting maximized should clear minimized
	ctabFolder.setMaximized(true);
	assertTrue(ctabFolder.getMaximized());
	assertFalse(ctabFolder.getMinimized());

	ctabFolder.setMaximized(false);
	assertFalse(ctabFolder.getMaximized());
	assertFalse(ctabFolder.getMinimized());
}

@Test
public void test_emptyFolder_operationsDontThrow() {
	makeCleanEnvironment();

	assertEquals(0, ctabFolder.getItemCount());
	assertNull(ctabFolder.getSelection());
	assertEquals(-1, ctabFolder.getSelectionIndex());

	assertDoesNotThrow(() -> {
		ctabFolder.showSelection();
		ctabFolder.setBorderVisible(true);
		ctabFolder.setMinimizeVisible(true);
		ctabFolder.setMaximizeVisible(true);
		ctabFolder.setSingle(true);
		ctabFolder.setTabPosition(SWT.BOTTOM);
	});
}

@Test
public void test_emptyFolder_afterDisposingAllItems() {
	createTabFolder(null, 3);
	assertEquals(3, ctabFolder.getItemCount());
	ctabFolder.setSelection(1);

	while (ctabFolder.getItemCount() > 0) {
		ctabFolder.getItem(0).dispose();
	}

	assertEquals(0, ctabFolder.getItemCount());
	assertNull(ctabFolder.getSelection());
	assertEquals(-1, ctabFolder.getSelectionIndex());
}

@Test
public void test_tabOverflow_tabCompression() {
	createTabFolder(null, 15);
	shell.setSize(800, 200);
	SwtTestUtil.openShell(shell);
	processEvents();

	int[] fullWidths = new int[ctabFolder.getItemCount()];
	for (int i = 0; i < ctabFolder.getItemCount(); i++) {
		fullWidths[i] = ctabFolder.getItem(i).getBounds().width;
	}

	// shrink to force compression
	shell.setSize(200, 200);
	processEvents();

	boolean anyCompressed = false;
	for (int i = 0; i < ctabFolder.getItemCount(); i++) {
		int w = ctabFolder.getItem(i).getBounds().width;
		if (w < fullWidths[i] || w == 0) {
			anyCompressed = true;
			break;
		}
	}
	assertTrue(anyCompressed, "Some tabs should be compressed when space is tight");
}

@Test
public void test_SelectionListener_notFiredProgrammatically() {
	createTabFolder(null, 3);

	AtomicBoolean selectionFired = new AtomicBoolean(false);
	AtomicReference<Widget> selectedItem = new AtomicReference<>();

	ctabFolder.addSelectionListener(new org.eclipse.swt.events.SelectionAdapter() {
		@Override
		public void widgetSelected(org.eclipse.swt.events.SelectionEvent e) {
			selectionFired.set(true);
			selectedItem.set(e.item);
		}
	});

	// programmatic setSelection must NOT fire SelectionListener
	ctabFolder.setSelection(1);
	assertFalse(selectionFired.get(), "Programmatic setSelection should not fire SelectionListener");

	// user-initiated selection (via notifyListeners) must fire
	Event event = new Event();
	event.item = ctabFolder.getItem(2);
	ctabFolder.notifyListeners(SWT.Selection, event);

	assertTrue(selectionFired.get(), "SelectionListener should fire on SWT.Selection event");
	assertEquals(ctabFolder.getItem(2), selectedItem.get());
}

@Test
public void test_itemDisposal_selectedItem() {
	createTabFolder(null, 3);
	ctabFolder.setSelection(1);
	assertEquals(1, ctabFolder.getSelectionIndex());

	// disposing the currently selected item must not crash
	ctabFolder.getItem(1).dispose();
	assertEquals(2, ctabFolder.getItemCount());
}

@Test
public void test_showSelection_makesSelectedVisible() {
	createTabFolder(null, 20);
	SwtTestUtil.openShell(shell);

	ctabFolder.setSelection(ctabFolder.getItemCount() - 1);
	ctabFolder.showSelection();
	processEvents();

	assertTrue(ctabFolder.getItem(ctabFolder.getSelectionIndex()).isShowing(),
			"Selected item should be visible after showSelection()");
}

@Test
public void test_getItem_byPoint() {
	createTabFolder(null, 3);
	shell.setSize(800, 400);
	SwtTestUtil.openShell(shell);
	processEvents();

	CTabItem firstItem = ctabFolder.getItem(0);
	Rectangle bounds = firstItem.getBounds();
	// point inside the first tab should find it
	CTabItem found = ctabFolder.getItem(
			ctabFolder.toControl(ctabFolder.toDisplay(bounds.x + bounds.width / 2, bounds.y + bounds.height / 2)));
	assertEquals(firstItem, found);

	// point outside any tab should return null
	CTabItem notFound = ctabFolder.getItem(
			ctabFolder.toControl(ctabFolder.toDisplay(bounds.x, ctabFolder.getBounds().height + 100)));
	assertNull(notFound);
}

@Test
public void test_dirtyIndicator_doesNotCloseWithoutCloseEnabled() {
	// Create folder WITHOUT SWT.CLOSE style
	makeCleanEnvironment(SWT.NONE);
	shell.setLayout(new FillLayout());

	for (int i = 0; i < 3; i++) {
		CTabItem item = new CTabItem(ctabFolder, SWT.NONE);
		item.setText("Tab " + i);
		Label content = new Label(ctabFolder, SWT.NONE);
		content.setText("Content " + i);
		item.setControl(content);
	}

	ctabFolder.setDirtyIndicatorStyle(true);
	ctabFolder.getItem(0).setShowDirty(true);
	ctabFolder.setSelection(0);
	shell.setSize(800, 400);
	SwtTestUtil.openShell(shell);
	processEvents();

	// The dirty item should still have a closeRect allocated for the bullet
	CTabItem dirtyItem = ctabFolder.getItem(0);

	int itemCountBefore = ctabFolder.getItemCount();
	assertEquals(3, itemCountBefore);

	// Simulate mouse down + up on the closeRect area via events
	// The item should NOT be disposed because close is not enabled
	Rectangle itemBounds = dirtyItem.getBounds();
	Event mouseDown = new Event();
	mouseDown.type = SWT.MouseDown;
	mouseDown.button = 1;
	mouseDown.x = itemBounds.x + itemBounds.width - 5;
	mouseDown.y = itemBounds.y + itemBounds.height / 2;
	ctabFolder.notifyListeners(SWT.MouseDown, mouseDown);
	processEvents();

	Event mouseUp = new Event();
	mouseUp.type = SWT.MouseUp;
	mouseUp.button = 1;
	mouseUp.x = mouseDown.x;
	mouseUp.y = mouseDown.y;
	ctabFolder.notifyListeners(SWT.MouseUp, mouseUp);
	processEvents();

	// Item should still exist - dirty indicator click should not close the tab
	assertFalse(dirtyItem.isDisposed(), "Dirty item should not be disposed when close is not enabled");
	assertEquals(3, ctabFolder.getItemCount(), "Item count should remain unchanged");
}

@Test
public void test_dirtyIndicator_closesWhenCloseEnabled() {
	// Create folder WITH SWT.CLOSE style
	makeCleanEnvironment(SWT.CLOSE);
	shell.setLayout(new FillLayout());

	for (int i = 0; i < 3; i++) {
		CTabItem item = new CTabItem(ctabFolder, SWT.NONE);
		item.setText("Tab " + i);
		Label content = new Label(ctabFolder, SWT.NONE);
		content.setText("Content " + i);
		item.setControl(content);
	}

	ctabFolder.setDirtyIndicatorStyle(true);
	ctabFolder.getItem(0).setShowDirty(true);
	ctabFolder.setSelection(0);
	shell.setSize(800, 400);
	SwtTestUtil.openShell(shell);
	processEvents();

	CTabItem dirtyItem = ctabFolder.getItem(0);

	// Access closeRect via reflection to click precisely on it
	try {
		Field closeRectField = CTabItem.class.getDeclaredField("closeRect");
		closeRectField.setAccessible(true);
		Rectangle closeRectValue = (Rectangle) closeRectField.get(dirtyItem);

		// closeRect should be allocated (non-zero) for dirty items
		assertTrue(closeRectValue.width > 0 && closeRectValue.height > 0,
				"closeRect should be allocated for dirty item");

		// Simulate mouse down on the close rect
		Event mouseDown = new Event();
		mouseDown.type = SWT.MouseDown;
		mouseDown.button = 1;
		mouseDown.x = closeRectValue.x + closeRectValue.width / 2;
		mouseDown.y = closeRectValue.y + closeRectValue.height / 2;
		ctabFolder.notifyListeners(SWT.MouseDown, mouseDown);
		processEvents();

		// Simulate mouse up on the same location
		Event mouseUp = new Event();
		mouseUp.type = SWT.MouseUp;
		mouseUp.button = 1;
		mouseUp.x = mouseDown.x;
		mouseUp.y = mouseDown.y;
		ctabFolder.notifyListeners(SWT.MouseUp, mouseUp);
		processEvents();

		// Item should be disposed - close is enabled via SWT.CLOSE
		assertTrue(dirtyItem.isDisposed(), "Dirty item should be disposed when close is enabled");
		assertEquals(2, ctabFolder.getItemCount(), "Item count should decrease by 1");
	} catch (NoSuchFieldException | IllegalAccessException e) {
		fail("Failed to access closeRect via reflection: " + e.getMessage());
	}
}

/**
 * All tabs are painted with the same GC, so the dirty indicator must not leave it in
 * advanced graphics mode.
 */
@Test
public void test_dirtyIndicator_doesNotChangeAdvancedGraphicsMode() {
	makeCleanEnvironment(SWT.CLOSE);
	shell.setLayout(new FillLayout());

	for (int i = 0; i < 2; i++) {
		CTabItem item = new CTabItem(ctabFolder, SWT.NONE);
		item.setText("Tab " + i);
	}
	ctabFolder.setDirtyIndicatorStyle(true);
	// the dirty item is painted before the selected one, which is painted last
	ctabFolder.getItem(0).setShowDirty(true);
	ctabFolder.setSelection(1);
	shell.setSize(800, 400);
	SwtTestUtil.openShell(shell);
	processEvents();

	assertTrue(getCloseRect(ctabFolder.getItem(0)).width > 0, "dirty indicator is not laid out");

	// paint into an image so that the test does not depend on the display sending paint events
	Rectangle bounds = ctabFolder.getBounds();
	Image image = new Image(shell.getDisplay(), bounds.width, bounds.height);
	GC gc = new GC(image);
	try {
		boolean advancedBefore = gc.getAdvanced();

		Event paint = new Event();
		paint.gc = gc;
		paint.width = bounds.width;
		paint.height = bounds.height;
		ctabFolder.notifyListeners(SWT.Paint, paint);

		assertEquals(advancedBefore, gc.getAdvanced(),
				"Painting the dirty indicator must not change the advanced graphics mode of the GC");
	} finally {
		gc.dispose();
		image.dispose();
	}
}

private static Rectangle getCloseRect(CTabItem item) {
	try {
		Field closeRect = CTabItem.class.getDeclaredField("closeRect");
		closeRect.setAccessible(true);
		return (Rectangle) closeRect.get(item);
	} catch (NoSuchFieldException | IllegalAccessException e) {
		fail("Failed to access closeRect via reflection: " + e.getMessage());
		return null;
	}
}

@Test
public void test_moveItem_forward() {
	createTabFolder(null, 5);
	CTabItem[] original = ctabFolder.getItems();

	// move item 1 to position 3 -> [0, 2, 3, 1, 4]
	ctabFolder.moveItem(1, 3);

	CTabItem[] reordered = ctabFolder.getItems();
	assertArrayEquals(
			new CTabItem[] { original[0], original[2], original[3], original[1], original[4] },
			reordered);
}

@Test
public void test_moveItem_backward() {
	createTabFolder(null, 5);
	CTabItem[] original = ctabFolder.getItems();

	// move item 3 to position 0 -> [3, 0, 1, 2, 4]
	ctabFolder.moveItem(3, 0);

	CTabItem[] reordered = ctabFolder.getItems();
	assertArrayEquals(
			new CTabItem[] { original[3], original[0], original[1], original[2], original[4] },
			reordered);
}

@Test
public void test_moveItem_keepsSelection() {
	createTabFolder(null, 5);
	CTabItem selected = ctabFolder.getItem(1);
	ctabFolder.setSelection(selected);

	ctabFolder.moveItem(1, 3);

	assertEquals(selected, ctabFolder.getSelection());
	assertEquals(3, ctabFolder.getSelectionIndex());
	assertEquals(selected, ctabFolder.getItem(3));
}

@Test
public void test_moveItem_sameIndexIsNoOp() {
	createTabFolder(null, 4);
	CTabItem[] original = ctabFolder.getItems();
	ctabFolder.setSelection(ctabFolder.getItem(2));

	ctabFolder.moveItem(2, 2);

	assertArrayEquals(original, ctabFolder.getItems());
	assertEquals(2, ctabFolder.getSelectionIndex());
}

@Test
public void test_setBackgroundColorClearsGradient() {
	createTabFolder(null);
	Composite topRight = new Composite(ctabFolder, SWT.NONE);
	topRight.setLayout(new FixedSizeLayout(16, 8));
	ctabFolder.setTopRight(topRight, SWT.RIGHT);
	shell.setSize(400, 300);
	shell.layout(true, true);
	Color red = shell.getDisplay().getSystemColor(SWT.COLOR_RED);
	Color blue = shell.getDisplay().getSystemColor(SWT.COLOR_BLUE);

	ctabFolder.setBackground(new Color[] { red, blue }, new int[] { 100 }, true);
	assertNotNull(topRight.getBackgroundImage(), "gradient must be handed to the top right control");

	ctabFolder.setBackground(blue);
	assertNull(topRight.getBackgroundImage(), "solid background must replace the gradient");
	assertEquals(blue, topRight.getBackground());
	assertEquals(blue, ctabFolder.getBackground());
}

@Test
public void test_moveItem_errorCases() {
	createTabFolder(null, 3);

	assertThrows(IllegalArgumentException.class, () -> ctabFolder.moveItem(-1, 0),
			"negative from index must be rejected");
	assertThrows(IllegalArgumentException.class, () -> ctabFolder.moveItem(3, 0),
			"out-of-range from index must be rejected");
	assertThrows(IllegalArgumentException.class, () -> ctabFolder.moveItem(0, -1),
			"negative to index must be rejected");
	assertThrows(IllegalArgumentException.class, () -> ctabFolder.moveItem(0, 3),
			"out-of-range to index must be rejected");
}

/* Paints tab row and body in two colors, neither of them the folder background. */
private static final RGB TAB_ROW_COLOR = new RGB(255, 0, 0);
private static final RGB BODY_COLOR = new RGB(0, 255, 0);
private static final RGB FOLDER_BACKGROUND = new RGB(0, 0, 255);

/** Like the IDE's CTabRendering: PART_BACKGROUND gets the header bounds and paints the body below them. */
private static final class TwoToneRenderer extends CTabFolderRenderer {
	RGB bodyColor = BODY_COLOR;

	TwoToneRenderer(CTabFolder parent) {
		super(parent);
	}

	@Override
	protected void draw(int part, int state, Rectangle bounds, GC gc) {
		if (part == PART_BACKGROUND) {
			gc.setBackground(new Color(TAB_ROW_COLOR));
			gc.fillRectangle(bounds);
			int bodyY = bounds.y + bounds.height - 1;
			gc.setBackground(new Color(bodyColor));
			gc.fillRectangle(bounds.x, bodyY, bounds.width, parent.getSize().y - bodyY);
			return;
		}
		super.draw(part, state, bounds, gc);
		if (part == PART_HEADER) {
			draw(PART_BACKGROUND, SWT.NONE, new Rectangle(0, 0, parent.getSize().x, parent.getTabHeight() + 1), gc);
		}
	}
}

/** Paints the left half of the folder in the tab row color and the right half in the body color. */
private static final class LeftRightRenderer extends CTabFolderRenderer {
	LeftRightRenderer(CTabFolder parent) {
		super(parent);
	}

	@Override
	protected void draw(int part, int state, Rectangle bounds, GC gc) {
		super.draw(part, state, bounds, gc);
		if (part == PART_HEADER) {
			Point size = parent.getSize();
			gc.setBackground(new Color(TAB_ROW_COLOR));
			gc.fillRectangle(0, 0, size.x / 2, size.y);
			gc.setBackground(new Color(BODY_COLOR));
			gc.fillRectangle(size.x / 2, 0, size.x - size.x / 2, size.y);
		}
	}
}

/** Paints the upper half of the folder in the tab row color and the lower half in the body color. */
private static final class TopBottomRenderer extends CTabFolderRenderer {
	TopBottomRenderer(CTabFolder parent) {
		super(parent);
	}

	@Override
	protected void draw(int part, int state, Rectangle bounds, GC gc) {
		super.draw(part, state, bounds, gc);
		if (part == PART_HEADER) {
			Point size = parent.getSize();
			gc.setBackground(new Color(TAB_ROW_COLOR));
			gc.fillRectangle(0, 0, size.x, size.y / 2);
			gc.setBackground(new Color(BODY_COLOR));
			gc.fillRectangle(0, size.y / 2, size.x, size.y - size.y / 2);
		}
	}
}

/** A custom renderer that leaves PART_BACKGROUND to the built-in implementation. */
private static final class PlainSubclassRenderer extends CTabFolderRenderer {
	PlainSubclassRenderer(CTabFolder parent) {
		super(parent);
	}
}

/** A custom renderer that leaves PART_BACKGROUND unpainted. */
private static final class BackgroundSkippingRenderer extends CTabFolderRenderer {
	BackgroundSkippingRenderer(CTabFolder parent) {
		super(parent);
	}

	@Override
	protected void draw(int part, int state, Rectangle bounds, GC gc) {
		if (part != PART_BACKGROUND) super.draw(part, state, bounds, gc);
	}
}

/** A custom renderer that paints its body color in PART_BODY only. */
private static final class BodyPaintingRenderer extends CTabFolderRenderer {
	BodyPaintingRenderer(CTabFolder parent) {
		super(parent);
	}

	@Override
	protected void draw(int part, int state, Rectangle bounds, GC gc) {
		super.draw(part, state, bounds, gc);
		if (part == PART_BODY) {
			gc.setBackground(new Color(BODY_COLOR));
			gc.fillRectangle(bounds);
		}
	}
}

/** The color a control shows: its background image if it has one, else its background. */
private static RGB effectiveBackground(Control control) {
	Image image = control.getBackgroundImage();
	if (image != null) {
		ImageData data = image.getImageData();
		return data.palette.getRGB(data.getPixel(0, 0));
	}
	return control.getBackground().getRGB();
}

private Composite createFolderWithTopRightToolBar(int shellWidth, boolean withGradient) {
	return createFolderWithTopRightToolBar(shellWidth, withGradient, TwoToneRenderer::new);
}

private Composite createFolderWithTopRightToolBar(int shellWidth, boolean withGradient,
		Function<CTabFolder, CTabFolderRenderer> renderer) {
	makeCleanEnvironment();
	shell.setLayout(new FillLayout());
	ctabFolder.setRenderer(renderer.apply(ctabFolder));
	ctabFolder.setBackground(new Color(FOLDER_BACKGROUND));
	if (withGradient) {
		ctabFolder.setBackground(new Color[] { new Color(TAB_ROW_COLOR), new Color(BODY_COLOR) },
				new int[] { 100 }, true);
	}
	for (int i = 0; i < 3; i++) {
		CTabItem item = new CTabItem(ctabFolder, SWT.NONE);
		item.setText("Tab " + i);
		item.setControl(new Composite(ctabFolder, SWT.NONE));
	}
	ctabFolder.setSelection(0);

	// the IDE wraps the tool bar in a Composite, which is what carries the background
	Composite topRight = new Composite(ctabFolder, SWT.NONE);
	topRight.setLayout(new FillLayout());
	ToolBar toolBar = new ToolBar(topRight, SWT.FLAT);
	for (int i = 0; i < 6; i++) {
		new ToolItem(toolBar, SWT.PUSH).setText("Item " + i);
	}
	ctabFolder.setTopRight(topRight, SWT.RIGHT | SWT.WRAP);

	shell.setSize(shellWidth, 300);
	shell.open();
	SwtTestUtil.processEvents();
	ctabFolder.layout(true, true);
	SwtTestUtil.processEvents();
	return topRight;
}

@Test
public void test_topRightControl_wrappedBelowTabRow_matchesBody() {
	Composite toolBar = createFolderWithTopRightToolBar(240, false);
	assertTrue(toolBar.getBounds().y > ctabFolder.getTabHeight(),
			"tool bar did not wrap below the tab row, bounds " + toolBar.getBounds());
	assertEquals(BODY_COLOR, effectiveBackground(toolBar),
			"a wrapped control sits on the body and has to match what the renderer paints there");
	assertNull(toolBar.getBackgroundImage(), "a custom renderer's background is applied as a color");
}

@Test
public void test_topRightControl_wrappedBelowTabRow_matchesPartBody() {
	Composite toolBar = createFolderWithTopRightToolBar(240, false, BodyPaintingRenderer::new);
	assertTrue(toolBar.getBounds().y > ctabFolder.getTabHeight(),
			"tool bar did not wrap below the tab row, bounds " + toolBar.getBounds());
	assertEquals(BODY_COLOR, effectiveBackground(toolBar),
			"a control below the tab row has to match what the renderer paints as body");
}

@Test
public void test_topRightControl_customRendererWithGradient_keepsGradientImage() {
	Composite toolBar = createFolderWithTopRightToolBar(900, true, PlainSubclassRenderer::new);
	assertFalse(toolBar.getBounds().y > ctabFolder.getTabHeight(),
			"tool bar unexpectedly wrapped, bounds " + toolBar.getBounds());
	assertNotNull(toolBar.getBackgroundImage(), "a control in the tab row keeps the gradient");
}

@Test
public void test_topRightControl_wrappedWithGradient_plainSubclass_matchesBody() {
	Composite toolBar = createFolderWithTopRightToolBar(240, true, PlainSubclassRenderer::new);
	assertTrue(toolBar.getBounds().y > ctabFolder.getTabHeight(),
			"tool bar did not wrap below the tab row, bounds " + toolBar.getBounds());
	assertEquals(ctabFolder.getBackground().getRGB(), effectiveBackground(toolBar),
			"a renderer that paints like the built-in one has to give the built-in result");
}

@Test
public void test_topRightControl_sampledAtItsHorizontalPosition() {
	Composite toolBar = createFolderWithTopRightToolBar(900, false, LeftRightRenderer::new);
	Rectangle bounds = toolBar.getBounds();
	assertTrue(bounds.x + bounds.width / 2 > ctabFolder.getSize().x / 2,
			"tool bar is not in the right half, bounds " + bounds);
	assertEquals(BODY_COLOR, effectiveBackground(toolBar),
			"a control has to match what the renderer paints where the control is");
}

@Test
public void test_topRightControl_rightToLeft_sampledAtItsLogicalPosition() throws InterruptedException {
	Composite toolBar = createFolderWithTopRightToolBar(900, false, LeftRightRenderer::new);
	ctabFolder.setOrientation(SWT.RIGHT_TO_LEFT);
	// sample again in RTL, starting from a color the renderer does not paint
	toolBar.setBackground(new Color(FOLDER_BACKGROUND));
	ctabFolder.layout(true, true);
	ctabFolder.redraw();
	SwtTestUtil.processEvents(2000, () -> !FOLDER_BACKGROUND.equals(effectiveBackground(toolBar)));
	// bounds and renderer drawing share the logical space, the paint GC mirrors both
	Rectangle bounds = toolBar.getBounds();
	assertTrue(bounds.x + bounds.width / 2 > ctabFolder.getSize().x / 2,
			"tool bar is not in the logical right half, bounds " + bounds);
	assertEquals(BODY_COLOR, effectiveBackground(toolBar),
			"a control has to match what the renderer paints where the control is");
}

@Test
public void test_topRightControl_inTabRow_matchesTabRow() {
	Composite toolBar = createFolderWithTopRightToolBar(900, false);
	assertFalse(toolBar.getBounds().y > ctabFolder.getTabHeight(),
			"tool bar unexpectedly wrapped, bounds " + toolBar.getBounds());
	assertEquals(TAB_ROW_COLOR, effectiveBackground(toolBar),
			"a control in the tab row has to match what the renderer paints there");
	assertNull(toolBar.getBackgroundImage(), "a custom renderer's background is applied as a color");
}

@Test
public void test_topRightControl_rendererKeepingDefaultBackground_staysOnTheFolderBackground() {
	Composite toolBar = createFolderWithTopRightToolBar(240, false, PlainSubclassRenderer::new);
	assertEquals(FOLDER_BACKGROUND, effectiveBackground(toolBar),
			"a renderer that paints like the built-in one has to leave the folder background");
}

@Test
public void test_topRightControl_bottomTabs_sampledAtItsPosition() {
	Composite toolBar = createFolderWithTopRightToolBar(900, false, LeftRightRenderer::new);
	ctabFolder.setTabPosition(SWT.BOTTOM);
	ctabFolder.layout(true, true);
	SwtTestUtil.processEvents();
	Rectangle bounds = toolBar.getBounds();
	assertTrue(bounds.y > ctabFolder.getSize().y / 2, "tool bar is not at the bottom, bounds " + bounds);
	assertEquals(BODY_COLOR, effectiveBackground(toolBar),
			"a control has to match what the renderer paints where the control is");
}

@Test
public void test_topRightControl_wrappedWithBottomTabs_sampledAtItsPosition() {
	Composite toolBar = createFolderWithTopRightToolBar(240, false, TopBottomRenderer::new);
	ctabFolder.setTabPosition(SWT.BOTTOM);
	ctabFolder.layout(true, true);
	SwtTestUtil.processEvents();
	Rectangle bounds = toolBar.getBounds();
	assertTrue(bounds.y > ctabFolder.getSize().y / 2, "tool bar is not at the bottom, bounds " + bounds);
	assertTrue(bounds.y + bounds.height <= ctabFolder.getSize().y - ctabFolder.getTabHeight(),
			"tool bar did not wrap above the tab row, bounds " + bounds);
	assertEquals(BODY_COLOR, effectiveBackground(toolBar),
			"a control has to match what the renderer paints where the control is");
}

@Test
public void test_topRightControl_rendererColorChange_updatesOnRedraw() throws InterruptedException {
	TwoToneRenderer[] renderer = new TwoToneRenderer[1];
	Composite toolBar = createFolderWithTopRightToolBar(240, false, folder -> renderer[0] = new TwoToneRenderer(folder));
	assertEquals(BODY_COLOR, effectiveBackground(toolBar));
	RGB changed = new RGB(255, 255, 0);
	// like CTabRendering's color setters, which only redraw
	renderer[0].bodyColor = changed;
	ctabFolder.redraw();
	SwtTestUtil.processEvents(2000, () -> changed.equals(effectiveBackground(toolBar)));
	assertEquals(changed, effectiveBackground(toolBar),
			"a renderer that changes its colors and redraws has to update the control background");
}

@Test
public void test_topRightControl_rendererSetAfterLayout_updatesBackground() {
	Composite toolBar = createFolderWithTopRightToolBar(240, false, PlainSubclassRenderer::new);
	ctabFolder.setRenderer(new TwoToneRenderer(ctabFolder));
	// no event loop, so the redraw-driven refresh cannot stand in for setRenderer
	assertEquals(BODY_COLOR, effectiveBackground(toolBar),
			"a renderer set on a laid out folder has to be asked for the background right away");
}

@Test
public void test_topRightControl_defaultRendererWithGradient_keepsFlatBackground() {
	Composite toolBar = createFolderWithTopRightToolBar(240, true, _ -> null);
	assertTrue(toolBar.getBounds().y > ctabFolder.getTabHeight(),
			"tool bar did not wrap below the tab row, bounds " + toolBar.getBounds());
	assertNull(toolBar.getBackgroundImage(),
			"the built-in renderer paints the body flat, a wrapped control needs no image");
	assertEquals(ctabFolder.getBackground().getRGB(), toolBar.getBackground().getRGB(),
			"the built-in renderer keeps the folder background");
}

@Test
public void test_topRightControl_gradientImage_untouchedPixelsShowFolderBackground() {
	Composite toolBar = createFolderWithTopRightToolBar(900, true, BackgroundSkippingRenderer::new);
	assertNotNull(toolBar.getBackgroundImage(), "a control in the tab row keeps the gradient image");
	assertEquals(ctabFolder.getBackground().getRGB(), effectiveBackground(toolBar),
			"pixels the renderer leaves untouched have to show the folder background");
}

@Test
public void test_topRightControl_gradientWithBottomTabs_beforeLayout_doesNotFail() {
	makeCleanEnvironment();
	ctabFolder.setTabPosition(SWT.BOTTOM);
	Composite topRight = new Composite(ctabFolder, SWT.NONE);
	ctabFolder.setTopRight(topRight, SWT.RIGHT);
	// zero folder and control size give the background image no height
	ctabFolder.setBackground(new Color[] { new Color(TAB_ROW_COLOR), new Color(BODY_COLOR) }, new int[] { 100 });
	assertNull(topRight.getBackgroundImage());
}

@Test
public void test_setTabHeight_notifiesClientAreaChange() {
	createTabFolder(null, 1);
	ctabFolder.setRenderer(new TabHeightDependentRenderer(ctabFolder, 0));
	layOutShell(400, 300);
	Point sizeBefore = ctabFolder.getSize();
	Rectangle clientAreaBefore = ctabFolder.getClientArea();
	List<Rectangle> reportedClientAreas = recordResizes();

	ctabFolder.setTabHeight(ctabFolder.getTabHeight() + 20);
	processEvents();

	assertEquals(sizeBefore, ctabFolder.getSize(), "the folder itself must not have been resized");
	Rectangle clientAreaAfter = ctabFolder.getClientArea();
	assertEquals(clientAreaBefore.y + 20, clientAreaAfter.y);
	assertEquals(clientAreaBefore.height - 20, clientAreaAfter.height);
	assertEquals(List.of(clientAreaAfter), reportedClientAreas,
			"exactly one Resize must report the changed client area");
	assertEquals(clientAreaAfter, ctabFolder.getItem(0).getControl().getBounds(),
			"the selected control must follow the client area");
}

@Test
public void test_setRenderer_notifiesClientAreaChange() {
	createTabFolder(null, 1);
	ctabFolder.setRenderer(new TabHeightDependentRenderer(ctabFolder, 0));
	layOutShell(400, 300);
	Point sizeBefore = ctabFolder.getSize();
	Rectangle clientAreaBefore = ctabFolder.getClientArea();
	List<Rectangle> reportedClientAreas = recordResizes();

	ctabFolder.setRenderer(new TabHeightDependentRenderer(ctabFolder, 10));
	processEvents();

	assertEquals(sizeBefore, ctabFolder.getSize(), "the folder itself must not have been resized");
	Rectangle clientAreaAfter = ctabFolder.getClientArea();
	assertEquals(new Rectangle(clientAreaBefore.x + 10, clientAreaBefore.y + 10, clientAreaBefore.width - 20,
			clientAreaBefore.height - 20), clientAreaAfter);
	assertEquals(List.of(clientAreaAfter), reportedClientAreas,
			"exactly one Resize must report the changed client area");
	assertEquals(clientAreaAfter, ctabFolder.getItem(0).getControl().getBounds(),
			"the selected control must follow the client area");
}

@Test
public void test_resize_notifiesOnce() {
	createTabFolder(null, 1);
	ctabFolder.setRenderer(new TabHeightDependentRenderer(ctabFolder, 0));
	layOutShell(400, 300);
	List<Rectangle> reportedClientAreas = recordResizes();

	ctabFolder.setSize(ctabFolder.getSize().x - 50, ctabFolder.getSize().y - 30);
	processEvents();
	assertEquals(List.of(ctabFolder.getClientArea()), reportedClientAreas,
			"resizing the folder must send exactly one Resize");
}

@Test
public void test_unchangedClientArea_sendsNoResize() {
	createTabFolder(null, 1);
	ctabFolder.setRenderer(new TabHeightDependentRenderer(ctabFolder, 0));
	layOutShell(400, 300);
	List<Rectangle> reportedClientAreas = recordResizes();

	ctabFolder.setTabHeight(ctabFolder.getTabHeight());
	ctabFolder.setRenderer(new TabHeightDependentRenderer(ctabFolder, 0));
	processEvents();
	assertEquals(List.of(), reportedClientAreas, "an unchanged client area must not send a Resize");
}

@Test
public void test_resizeWithPendingUpdateAndToolTip_notifiesOnce() {
	createTabFolder(null, 1);
	layOutShell(400, 300);
	List<Rectangle> reportedClientAreas = recordResizes();

	// as after hovering a tab; updates reset it while the cursor is elsewhere
	ctabFolder.setToolTipText("tooltip");
	ctabFolder.setTabPosition(SWT.BOTTOM);
	ctabFolder.setSize(ctabFolder.getSize().x - 50, ctabFolder.getSize().y - 30);
	processEvents();

	assertEquals(List.of(ctabFolder.getClientArea()), reportedClientAreas,
			"resizing the folder while an update is pending must send exactly one Resize");
	assertEquals(ctabFolder.getClientArea(), ctabFolder.getItem(0).getControl().getBounds(),
			"the selected control must follow the client area");
}

@Test
public void test_setTabPosition_notifiesClientAreaChange() {
	createTabFolder(null, 1);
	assertClientAreaChangeIsReported(() -> ctabFolder.setTabPosition(SWT.BOTTOM));
}

@Test
public void test_setBorderVisible_notifiesClientAreaChange() {
	createTabFolder(null, 1);
	assertClientAreaChangeIsReported(() -> ctabFolder.setBorderVisible(true));
}

@Test
public void test_setTabPosition_withResizedTopRight_notifiesClientAreaChange() {
	createTabFolder(null, 1);
	Composite topRight = new Composite(ctabFolder, SWT.NONE);
	topRight.setLayout(new FixedSizeLayout(16, 8));
	ctabFolder.setTopRight(topRight, SWT.RIGHT);
	assertClientAreaChangeIsReported(() -> {
		ctabFolder.setTabPosition(SWT.BOTTOM);
		topRight.setSize(20, 10);
	});
}

private void assertClientAreaChangeIsReported(Runnable change) {
	layOutShell(400, 300);
	Point sizeBefore = ctabFolder.getSize();
	Rectangle clientAreaBefore = ctabFolder.getClientArea();
	List<Rectangle> reportedClientAreas = recordResizes();

	change.run();
	processEvents();

	assertEquals(sizeBefore, ctabFolder.getSize(), "the folder itself must not have been resized");
	Rectangle clientAreaAfter = ctabFolder.getClientArea();
	assertNotEquals(clientAreaBefore, clientAreaAfter, "the change must affect the client area");
	assertEquals(List.of(clientAreaAfter), reportedClientAreas,
			"exactly one Resize must report the changed client area");
	assertEquals(clientAreaAfter, ctabFolder.getItem(0).getControl().getBounds(),
			"the selected control must follow the client area");
}

@Test
public void test_resizeWrappingTopRight_laterUpdateSendsNoResize() {
	createTabFolder(null, 3);
	ctabFolder.setRenderer(new FixedItemWidthRenderer(ctabFolder));
	Composite topRight = new Composite(ctabFolder, SWT.NONE);
	topRight.setLayout(new FixedSizeLayout(60, 20));
	ctabFolder.setTopRight(topRight, SWT.RIGHT | SWT.WRAP);
	layOutShell(800, 300);
	ctabFolder.setSize(300, ctabFolder.getSize().y);
	processEvents();
	assertTrue(topRight.getBounds().y >= ctabFolder.getTabHeight(), "the compressed tabs must wrap the top right control");

	// the compressed tabs only grow into the new width while the folder handles the resize
	ctabFolder.setSize(400, ctabFolder.getSize().y);
	processEvents();
	assertTrue(topRight.getBounds().y >= ctabFolder.getTabHeight(), "the grown tabs must wrap the top right control again");
	List<Rectangle> reportedClientAreas = recordResizes();
	ctabFolder.getItem(0).setText("changed");
	processEvents();

	assertEquals(List.of(), reportedClientAreas, "an update after the resize must not report the client area again");
}

@Test
public void test_minMaxImages_getterSetter() {
	Image max = createButtonTestImage();
	Image min = createButtonTestImage();
	Image restore = createButtonTestImage();
	try {
		assertNull(ctabFolder.getMaximizeImage());
		assertNull(ctabFolder.getMinimizeImage());
		assertNull(ctabFolder.getRestoreImage());
		ctabFolder.setMaximizeImage(max);
		ctabFolder.setMinimizeImage(min);
		ctabFolder.setRestoreImage(restore);
		assertEquals(max, ctabFolder.getMaximizeImage());
		assertEquals(min, ctabFolder.getMinimizeImage());
		assertEquals(restore, ctabFolder.getRestoreImage());
		ctabFolder.setMaximizeImage(null);
		ctabFolder.setMinimizeImage(null);
		ctabFolder.setRestoreImage(null);
		assertNull(ctabFolder.getMaximizeImage());
		assertNull(ctabFolder.getMinimizeImage());
		assertNull(ctabFolder.getRestoreImage());
	} finally {
		max.dispose();
		min.dispose();
		restore.dispose();
	}
}

@Test
public void test_minMaxImages_shownOnButtons() {
	Image max = createButtonTestImage();
	Image min = createButtonTestImage();
	Image restore = createButtonTestImage();
	try {
		ctabFolder.setMinimizeVisible(true);
		ctabFolder.setMaximizeVisible(true);
		ctabFolder.setMaximizeImage(max);
		ctabFolder.setMinimizeImage(min);
		ctabFolder.setRestoreImage(restore);
		assertEquals(min, getMinMaxItems()[0].getImage());
		assertEquals(max, getMinMaxItems()[1].getImage());

		ctabFolder.setMaximized(true);
		assertEquals(min, getMinMaxItems()[0].getImage());
		assertEquals(restore, getMinMaxItems()[1].getImage());

		ctabFolder.setMinimized(true);
		assertEquals(restore, getMinMaxItems()[0].getImage());
		assertEquals(max, getMinMaxItems()[1].getImage());

		ctabFolder.setMinimized(false);
		assertEquals(min, getMinMaxItems()[0].getImage());
		assertEquals(max, getMinMaxItems()[1].getImage());
	} finally {
		max.dispose();
		min.dispose();
		restore.dispose();
	}
}

@Test
public void test_minMaxImages_setBeforeButtonsAreVisible() {
	Image max = createButtonTestImage();
	Image min = createButtonTestImage();
	try {
		ctabFolder.setMaximizeImage(max);
		ctabFolder.setMinimizeImage(min);
		ctabFolder.setMinimizeVisible(true);
		ctabFolder.setMaximizeVisible(true);
		assertEquals(min, getMinMaxItems()[0].getImage());
		assertEquals(max, getMinMaxItems()[1].getImage());
	} finally {
		max.dispose();
		min.dispose();
	}
}

@Test
public void test_minMaxImages_nullFallsBackToDrawnImage() {
	Image max = createButtonTestImage();
	Image restore = createButtonTestImage();
	try {
		ctabFolder.setMaximizeVisible(true);
		ctabFolder.setMaximizeImage(max);
		ctabFolder.setRestoreImage(restore);
		ctabFolder.setMaximizeImage(null);
		Image drawn = getMinMaxItems()[0].getImage();
		assertNotNull(drawn);
		assertFalse(drawn.isDisposed());
		assertNotEquals(max, drawn);

		ctabFolder.setMaximized(true);
		assertEquals(restore, getMinMaxItems()[0].getImage());
		ctabFolder.setRestoreImage(null);
		Image drawnRestore = getMinMaxItems()[0].getImage();
		assertNotNull(drawnRestore);
		assertFalse(drawnRestore.isDisposed());
		assertNotEquals(restore, drawnRestore);
	} finally {
		max.dispose();
		restore.dispose();
	}
}

@Test
public void test_minMaxImages_disposedImageThrows() {
	Image image = createButtonTestImage();
	image.dispose();
	assertThrows(IllegalArgumentException.class, () -> ctabFolder.setMaximizeImage(image));
	assertThrows(IllegalArgumentException.class, () -> ctabFolder.setMinimizeImage(image));
	assertThrows(IllegalArgumentException.class, () -> ctabFolder.setRestoreImage(image));
	assertNull(ctabFolder.getMaximizeImage());
	assertNull(ctabFolder.getMinimizeImage());
	assertNull(ctabFolder.getRestoreImage());
}

@Test
public void test_minMaxImages_notDisposedByFolder() {
	Image max = createButtonTestImage();
	Image min = createButtonTestImage();
	Image restore = createButtonTestImage();
	try {
		CTabFolder folder = new CTabFolder(shell, SWT.NONE);
		folder.setMinimizeVisible(true);
		folder.setMaximizeVisible(true);
		folder.setMaximizeImage(max);
		folder.setMinimizeImage(min);
		folder.setRestoreImage(restore);
		processEvents();
		folder.setMaximized(true);
		folder.setMinimized(true);
		folder.setForeground(shell.getDisplay().getSystemColor(SWT.COLOR_RED));
		folder.setMaximizeImage(null);
		folder.setMinimizeVisible(false);
		processEvents();
		folder.dispose();
		assertFalse(max.isDisposed());
		assertFalse(min.isDisposed());
		assertFalse(restore.isDisposed());
	} finally {
		max.dispose();
		min.dispose();
		restore.dispose();
	}
}

private Image createButtonTestImage() {
	return new Image(shell.getDisplay(), (ImageGcDrawer) (gc, width, height) -> gc.fillRectangle(0, 0, width, height), 16, 16);
}

/** Returns the minimize and maximize items, minimize first, of the folder's min/max tool bar. */
private ToolItem[] getMinMaxItems() {
	processEvents();
	List<String> toolTips = List.of(SWT.getMessage("SWT_Minimize"), SWT.getMessage("SWT_Maximize"), SWT.getMessage("SWT_Restore"));
	for (Control child : ctabFolder.getChildren()) {
		if (child instanceof ToolBar toolBar && toolBar.getItemCount() > 0
				&& toolTips.contains(toolBar.getItem(0).getToolTipText())) {
			return toolBar.getItems();
		}
	}
	fail("min/max tool bar not found");
	return null;
}

private void layOutShell(int width, int height) {
	shell.setSize(width, height);
	shell.layout(true, true);
	processEvents();
}

private List<Rectangle> recordResizes() {
	List<Rectangle> reportedClientAreas = new ArrayList<>();
	ctabFolder.addListener(SWT.Resize, _ -> reportedClientAreas.add(ctabFolder.getClientArea()));
	return reportedClientAreas;
}

private static final class TabHeightDependentRenderer extends CTabFolderRenderer {
	private final int margin;

	TabHeightDependentRenderer(CTabFolder parent, int margin) {
		super(parent);
		this.margin = margin;
	}

	@Override
	protected Rectangle computeTrim(int part, int state, int x, int y, int width, int height) {
		if (part == PART_BODY) {
			int tabHeight = parent.getTabHeight();
			return new Rectangle(x - margin, y - tabHeight - margin, width + 2 * margin,
					height + tabHeight + 2 * margin);
		}
		return super.computeTrim(part, state, x, y, width, height);
	}
}

private static final class FixedItemWidthRenderer extends CTabFolderRenderer {
	FixedItemWidthRenderer(CTabFolder parent) {
		super(parent);
	}

	@Override
	protected Point computeSize(int part, int state, GC gc, int wHint, int hHint) {
		Point size = super.computeSize(part, state, gc, wHint, hHint);
		if (part >= 0) {
			size.x = (state & MINIMUM_SIZE) != 0 ? 20 : 200;
		}
		return size;
	}
}

/** Layout with a preferred size the test can change at will. */
private static final class FixedSizeLayout extends Layout {
	int width;
	int height;

	FixedSizeLayout(int width, int height) {
		this.width = width;
		this.height = height;
	}

	@Override
	protected Point computeSize(Composite composite, int wHint, int hHint, boolean flushCache) {
		return new Point(wHint == SWT.DEFAULT ? width : wHint, hHint == SWT.DEFAULT ? height : hHint);
	}

	@Override
	protected void layout(Composite composite, boolean flushCache) {
	}
}

}
