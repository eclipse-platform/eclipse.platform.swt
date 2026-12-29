/*******************************************************************************
 * Copyright (c) 2000, 2026 IBM Corporation and others.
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
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swt.widgets.ToolBar;
import org.eclipse.swt.widgets.ToolItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Automated Test Suite for class org.eclipse.swt.widgets.ToolBar
 *
 * @see org.eclipse.swt.widgets.ToolBar
 */
public class Test_org_eclipse_swt_widgets_ToolBar extends Test_org_eclipse_swt_widgets_Composite {

@Override
@BeforeEach
public void setUp() {
	super.setUp();
	toolBar = new ToolBar(shell, 0);
	setWidget(toolBar);
}

@Override
@Test
public void test_ConstructorLorg_eclipse_swt_widgets_CompositeI() {
	assertThrows(IllegalArgumentException.class, () -> new ToolBar(null, 0));
}

@Override
@Test
public void test_computeSizeIIZ() {
}

@Override
@Test
public void test_computeTrimIIII() {
}

@Test
public void test_getItemCount() {
	int number = 10;
	for (int i = 0; i<number ; i++){
		assertEquals(i, toolBar.getItemCount());
		new ToolItem(toolBar, 0);
	}
}

@Test
public void test_getItemI() {
	int number = 5;
	ToolItem[] items = new ToolItem[number];
	for (int i = 0; i<number ; i++){
		items[i] = new ToolItem(toolBar, 0);
	}
	for (int i = 0; i<number ; i++){
		assertTrue(toolBar.getItem(i)==items[i]);
	}

	toolBar = new ToolBar(shell, 0);
	items = new ToolItem[number];
	for (int i = 0; i<number ; i++){
		items[i] = new ToolItem(toolBar, 0);
	}
	assertThrows(IllegalArgumentException.class, ()->
	toolBar.getItem(number));
}

@Test
public void test_getItems() {
	int number = 5;
	ToolItem[] items = new ToolItem[number];
	for (int i = 0; i<number ; i++){
		items[i] = new ToolItem(toolBar, 0);
	}
	assertArrayEquals(items, toolBar.getItems());

	toolBar.getItems()[0].dispose();
	assertArrayEquals(new ToolItem[]{items[1], items[2], items[3], items[4]}, toolBar.getItems());

	toolBar.getItems()[3].dispose();
	assertArrayEquals(new ToolItem[]{items[1], items[2], items[3]}, toolBar.getItems());

	toolBar.getItems()[1].dispose();
	assertArrayEquals(new ToolItem[]{items[1], items[3]}, toolBar.getItems());
}

@Test
public void test_getRowCount() {
	// TODO Fix GTK failure.
	assumeFalse(SwtTestUtil.isGTK, "known failure on GTK");
	toolBar = new ToolBar(shell, SWT.WRAP);
	int number = 5;
	ToolItem[] items = new ToolItem[number];
	for (int i = 0; i<number ; i++){
		items[i] = new ToolItem(toolBar, 0);
	}
	assertEquals(number, toolBar.getRowCount()); //????  because of Size(0, 0)

	toolBar = new ToolBar(shell, 0);
	number = 5;
	items = new ToolItem[number];
	for (int i = 0; i<number ; i++){
		items[i] = new ToolItem(toolBar, 0);
	}
	assertEquals(1, toolBar.getRowCount());
}

@Test
public void test_setBounds_zeroSizeStaysHiddenWhenMoved() throws InterruptedException {
	Composite parent = createRedToolBar();
	toolBar.setBounds(100, 10, 0, 0);
	SwtTestUtil.processEvents();
	toolBar.setBounds(120, 10, 0, 0);
	assertNotDrawn(parent);

	toolBar.setBounds(20, 10, 200, 40);
	assertDrawn(parent, "the tool bar is not drawn again at a size of 200x40");
}

@Test
public void test_setBounds_zeroSizeStaysHiddenWhenSetAgain() throws InterruptedException {
	Composite parent = createRedToolBar();
	toolBar.setBounds(100, 10, 0, 0);
	SwtTestUtil.processEvents();
	toolBar.setBounds(100, 10, 0, 0);
	assertNotDrawn(parent);
}

@Test
public void test_setLocation_zeroSizeStaysHidden() throws InterruptedException {
	Composite parent = createRedToolBar();
	toolBar.setBounds(100, 10, 0, 0);
	SwtTestUtil.processEvents();
	toolBar.setLocation(120, 10);
	assertNotDrawn(parent);
}

@Test
public void test_setBounds_zeroWidthStaysHiddenWhenSetAgain() throws InterruptedException {
	Composite parent = createRedToolBar();
	toolBar.setBounds(100, 10, 0, 40);
	SwtTestUtil.processEvents();
	toolBar.setBounds(100, 10, 0, 40);
	assertNotDrawn(parent);
}

@Test
public void test_setBounds_zeroSizedCompositeLaysOutChildrenWhenResized() {
	Composite composite = new Composite(shell, SWT.NONE);
	composite.setLayout(new FillLayout());
	Composite child = new Composite(composite, SWT.NONE);
	shell.setSize(400, 200);
	SwtTestUtil.openShell(shell);
	composite.setBounds(10, 10, 0, 0);
	SwtTestUtil.processEvents();
	composite.setVisible(false);
	composite.setVisible(true);
	composite.setBounds(10, 10, 100, 30);
	SwtTestUtil.processEvents();
	assertEquals(new Point(100, 30), child.getSize());
}

@Test
public void test_setVisible_zeroSizeStaysHidden() throws InterruptedException {
	Composite parent = createRedToolBar();
	toolBar.setVisible(false);
	toolBar.setBounds(100, 10, 0, 0);
	SwtTestUtil.processEvents();
	toolBar.setVisible(true);
	assertNotDrawn(parent);

	toolBar.setBounds(20, 10, 200, 40);
	assertDrawn(parent, "the tool bar is not drawn again at a size of 200x40");
}

/**
 * Opens the shell with a red tool bar of size 200x40 in a white composite and
 * returns the composite.
 */
private Composite createRedToolBar() throws InterruptedException {
	Composite parent = new Composite(shell, SWT.NONE);
	parent.setBackground(shell.getDisplay().getSystemColor(SWT.COLOR_WHITE));
	parent.setBounds(0, 0, 300, 100);
	toolBar.dispose();
	toolBar = new ToolBar(parent, SWT.NONE);
	setWidget(toolBar);
	toolBar.setBackground(RED);
	new ToolItem(toolBar, SWT.PUSH).setText("item");
	toolBar.setBounds(10, 10, 200, 40);
	shell.setSize(400, 200);
	SwtTestUtil.openShell(shell);
	assertDrawn(parent, "the tool bar is not drawn");
	return parent;
}

/**
 * Asserts that the red tool bar is drawn in the given composite. As the tool bar
 * may be painted only after the composite, e.g. on Windows, wait until it is.
 */
private static void assertDrawn(Composite parent, String message) throws InterruptedException {
	parent.redraw();
	SwtTestUtil.processEvents(5000, () -> SwtTestUtil.hasPrintedPixel(parent, RED));
	assertTrue(SwtTestUtil.hasPrintedPixel(parent, RED), message);
}

/**
 * Asserts that the zero-sized tool bar is not drawn in the given composite, once
 * that has been painted again. A control that wrongly shows up again does so
 * only with the next layout, which precedes the next paint.
 */
private void assertNotDrawn(Composite parent) {
	assertTrue(SwtTestUtil.waitEvent(parent::redraw, parent, SWT.Paint, 1000), "the composite is not painted");
	assertFalse(SwtTestUtil.hasPrintedPixel(parent, RED), "the tool bar of size " + toolBar.getSize() + " is drawn");
}

@Test
public void test_indexOfLorg_eclipse_swt_widgets_ToolItem() {
	int number = 10;
	ToolItem[] tis = new ToolItem[number];
	for (int i = 0; i<number ; i++){
		tis[i] = new ToolItem(toolBar, 0);
	}
	for (int i = 0; i<number ; i++){
		assertTrue(toolBar.indexOf(tis[i])==i);
	}

	number = 10;
	tis = new ToolItem[number];
	for (int i = 0; i<number ; i++){
		tis[i] = new ToolItem(toolBar, 0);
	}
	for (int i = 0; i<number ; i++){
		assertThrows(IllegalArgumentException.class, () -> toolBar.indexOf(null));
	}
}

/* custom */
protected ToolBar toolBar;

private static final Color RED = new Color(255, 0, 0);

private void createToolBar(List<String> events) {
	toolBar = new ToolBar(shell, SWT.FLAT | SWT.HORIZONTAL);
	for (int i = 0; i < 3; i++) {
		ToolItem item = new ToolItem(toolBar, SWT.PUSH);
		item.setText("ToolBar" + i);
		item.setToolTipText("ToolItem ToolTip" + i);
		hookExpectedEvents(item, getTestName(), events);
	}
	setWidget(toolBar);
}

@Test
public void test_consistency_MouseSelection() {
	List<String> events = new ArrayList<>();
	createToolBar(events);
	consistencyEvent(30, 10, 1, 0, ConsistencyUtility.MOUSE_CLICK, events);
}

@Test
public void test_consistency_EnterSelection () {
	List<String> events = new ArrayList<>();
	createToolBar(events);
	consistencyEvent(13, 10, 0, 0, ConsistencyUtility.KEY_PRESS, events);
}

@Test
public void test_consistency_SpaceSelection () {
	List<String> events = new ArrayList<>();
	createToolBar(events);
	consistencyEvent(' ', 32, 0, 0, ConsistencyUtility.KEY_PRESS, events);
}

@Test
public void test_consistency_MenuDetect () {
	List<String> events = new ArrayList<>();
	createToolBar(events);
	consistencyEvent(50, 15, 3, 0, ConsistencyUtility.MOUSE_CLICK, events);
}
@Test
public void test_consistency_DragDetect () {
	List<String> events = new ArrayList<>();
	createToolBar(events);
	consistencyEvent(30, 20, 50, 20, ConsistencyUtility.MOUSE_DRAG, events);
}

@Test
public void test_setTabListWithControlItem() {
	ToolItem separator = new ToolItem(toolBar, SWT.SEPARATOR);
	Text text = new Text(toolBar, SWT.BORDER);
	separator.setWidth(60);
	separator.setControl(text);
	Control[] tabList = { text };
	toolBar.setTabList(tabList);
	shell.open();
	assertArrayEquals(tabList, toolBar.getTabList());
	assertDoesNotThrow(() -> text.traverse(SWT.TRAVERSE_TAB_NEXT));
	assertDoesNotThrow(() -> text.traverse(SWT.TRAVERSE_TAB_PREVIOUS));
}

}
