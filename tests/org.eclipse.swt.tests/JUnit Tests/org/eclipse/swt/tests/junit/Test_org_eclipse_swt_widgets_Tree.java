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

import static java.lang.System.currentTimeMillis;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.TreeListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Tree;
import org.eclipse.swt.widgets.TreeColumn;
import org.eclipse.swt.widgets.TreeItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


/**
 * Automated Test Suite for class org.eclipse.swt.widgets.Tree
 *
 * @see org.eclipse.swt.widgets.Tree
 */
public class Test_org_eclipse_swt_widgets_Tree extends Test_org_eclipse_swt_widgets_Composite {

private Tree tree;

@Override
@BeforeEach
public void setUp() {
	super.setUp();
	tree = new Tree(shell, SWT.MULTI);
	setWidget(tree);
}

@Test
public void test_setOrientationWithColumns() {
	new TreeColumn(tree, SWT.NONE);
	tree.setOrientation(SWT.RIGHT_TO_LEFT);
	// setOrientation does nothing on macOS
	if (!SwtTestUtil.isCocoa) {
		assertEquals(SWT.RIGHT_TO_LEFT, tree.getOrientation());
	}
	Tree rightToLeft = new Tree(shell, SWT.RIGHT_TO_LEFT);
	new TreeColumn(rightToLeft, SWT.NONE);
	assertEquals(1, rightToLeft.getColumnCount());
}

@Override
@Test
public void test_ConstructorLorg_eclipse_swt_widgets_CompositeI() {
	assertThrows(IllegalArgumentException.class, () -> new Tree(null, 0), "No exception thrown for parent == null");

	int[] cases = {0, SWT.BORDER};
	for (int style : cases)
		tree = new Tree(shell, style);

	cases = new int[]{0, 10, 100};
	for (int count : cases) {
		for (int i = 0; i < count; i++) {
			new TreeItem(tree, 0);
		}
		assertEquals(count, tree.getItemCount());
		tree.removeAll();
	}
}

@Override
@Test
public void test_computeSizeIIZ() {
}

@Test
public void test_deselectAll() {
	int number = 15;
	TreeItem[] items = new TreeItem[number];
	for (int i = 0; i < number; i++)
		items[i] = new TreeItem(tree, 0);

	assertEquals(0, tree.getSelectionCount());
	tree.setSelection(new TreeItem[] {items[2], items[4], items[5], items[10]});

	assertEquals(4, tree.getSelectionCount());

	tree.deselectAll();
	assertEquals(0, tree.getSelectionCount());

	tree.selectAll();
	assertEquals(number, tree.getSelectionCount());

	tree.deselectAll();
	assertEquals(0, tree.getSelectionCount());
}

@Test
public void test_getColumnCount() {
	assertEquals(0, tree.getColumnCount());
	TreeColumn column0 = new TreeColumn(tree, SWT.NONE);
	assertEquals(1, tree.getColumnCount());
	TreeColumn column1 = new TreeColumn(tree, SWT.NONE);
	assertEquals(2, tree.getColumnCount());
	TreeColumn column2 = new TreeColumn(tree, SWT.NONE);
	assertEquals(3, tree.getColumnCount());
	column0.dispose();
	assertEquals(2, tree.getColumnCount());
	column1.dispose();
	assertEquals(1, tree.getColumnCount());
	column2.dispose();
	assertEquals(0, tree.getColumnCount());
}

@Test
public void test_getColumnI() {
	assertThrows(IllegalArgumentException.class, () -> tree.getColumn(0), "No exception thrown for index out of range");
	TreeColumn column0 = new TreeColumn(tree, SWT.LEFT);
	assertThrows(IllegalArgumentException.class, () -> tree.getColumn(1), "No exception thrown for index out of range");
	assertEquals(column0, tree.getColumn(0));
	TreeColumn column1 = new TreeColumn(tree, SWT.LEFT);
	assertEquals(column1, tree.getColumn(1));
	column1.dispose();
	assertThrows(IllegalArgumentException.class, () -> tree.getColumn(1), "No exception thrown for index out of range");
	column0.dispose();
	assertThrows(IllegalArgumentException.class, () -> tree.getColumn(0), "No exception thrown for index out of range");
}

@Test
public void test_getColumns() {
	assertEquals(0, tree.getColumns().length);
	TreeColumn column0 = new TreeColumn(tree, SWT.LEFT);
	TreeColumn[] columns = tree.getColumns();
	assertEquals(1, columns.length);
	assertEquals(column0, columns[0]);
	column0.dispose();
	assertEquals(0, tree.getColumns().length);
	column0 = new TreeColumn(tree, SWT.LEFT);
	TreeColumn column1 = new TreeColumn(tree, SWT.RIGHT, 1);
	columns = tree.getColumns();
	assertEquals(2, columns.length);
	assertEquals(column0, columns[0]);
	assertEquals(column1, columns[1]);
	column0.dispose();
	columns = tree.getColumns();
	assertEquals(1, columns.length);
	assertEquals(column1, columns[0]);
	column1.dispose();
	assertEquals(0, tree.getColumns().length);
}

@Test
public void test_getGridLineWidth() {
	tree.getGridLineWidth();
}

@Test
public void test_getHeaderHeight() {
	// TODO Fix GTK failure.
	assumeFalse(SwtTestUtil.isGTK, "known failure on GTK");
	assertEquals(0, tree.getHeaderHeight());
	tree.setHeaderVisible(true);
	assertTrue(tree.getHeaderHeight() > 0);
	tree.setHeaderVisible(false);
	assertEquals(0, tree.getHeaderHeight());
}

@Test
public void test_getItemHeight() {
	assertTrue(tree.getItemHeight() > 0);
	new TreeItem(tree, 0);
	assertTrue(tree.getItemHeight() > 0);
}

@Test
public void test_getItemI() {
	int number = 15;
	TreeItem[] items = new TreeItem[number];
	for (int i = 0; i < number; i++)
		items[i] = new TreeItem(tree, 0);

	for (int i = 0; i < number; i++)
		assertEquals(items[i], tree.getItem(i));
	assertThrows(IllegalArgumentException.class, () -> tree.getItem(number), "No exception thrown for illegal index argument");

	assertThrows(IllegalArgumentException.class, () -> tree.getItem(number+1), "No exception thrown for illegal index argument");

	assertThrows(IllegalArgumentException.class, () -> tree.getItem(-1), "No exception thrown for illegal index argument");
}

@Test
public void test_getItems() {
	int[] cases = {0, 10, 100};
	TreeItem [][] items = new TreeItem [cases.length][];
	for (int j = 0; j < cases.length; j++) {
		items [j] = new TreeItem [cases [j]];
	}
	for (int j = 0; j < cases.length; j++) {
		for (int i = 0; i < cases[j]; i++) {
			TreeItem ti = new TreeItem(tree, 0);
			items [j][i] = ti;
		}
		assertArrayEquals(items[j], tree.getItems());
		tree.removeAll();
		assertEquals(0, tree.getItemCount());
	}

	makeCleanEnvironment(false);

	for (int count : cases) {
		for (int i = 0; i < count; i++) {
			TreeItem ti = new TreeItem(tree, 0);
			ti.setText(String.valueOf(i));
		}
		TreeItem[] items2 = tree.getItems();
		for (int i = 0; i < items2.length; i++) {
			assertEquals(String.valueOf(i), items2[i].getText());
		}
		tree.removeAll();
		assertEquals(0, tree.getItemCount());
	}
}

@Test
public void test_getParentItem() {
	assertNull(tree.getParentItem());
}

@Test
public void test_getSelectionCount() {
	int number = 15;
	TreeItem[] items = new TreeItem[number];
	for (int i = 0; i < number; i++)
		items[i] = new TreeItem(tree, 0);

	assertEquals(0, tree.getSelectionCount());

	tree.setSelection(new TreeItem[]{items[2]});
	assertEquals(1, tree.getSelectionCount());

	tree.setSelection(new TreeItem[]{items[number-1]});
	assertEquals(1, tree.getSelectionCount());

	tree.setSelection(new TreeItem[]{items[10]});
	assertEquals(1, tree.getSelectionCount());

	tree.setSelection(new TreeItem[]{items[2], items[number-1], items[10]});
	assertEquals(3, tree.getSelectionCount());

	tree.setSelection(items);
	assertEquals(15, tree.getSelectionCount());

	tree.setSelection(new TreeItem[]{});
	assertEquals(0, tree.getSelectionCount());


	makeCleanEnvironment(true); // use single-selection tree.

	items = new TreeItem[number];
	for (int i = 0; i < number; i++)
		items[i] = new TreeItem(tree, 0);

	assertEquals(0, tree.getSelectionCount());

	tree.setSelection(new TreeItem[]{items[2]});
	assertEquals(1, tree.getSelectionCount());

	tree.setSelection(new TreeItem[]{items[number-1]});
	assertEquals(1, tree.getSelectionCount());

	tree.setSelection(new TreeItem[]{items[10]});
	assertEquals(1, tree.getSelectionCount());

	tree.setSelection(new TreeItem[]{items[2], items[number-1], items[10]});
	assertEquals(0, tree.getSelectionCount());

	tree.setSelection(items);
	assertEquals(0, tree.getSelectionCount());

	tree.setSelection(new TreeItem[]{});
	assertEquals(0, tree.getSelectionCount());
}

@Test
public void test_removeAll() {
	tree.removeAll();
	assertEquals(0, tree.getItemCount());

	int number = 20;
	TreeItem[] items = new TreeItem[number];
	for (int i = 0; i < number; i++) {
		items[i] = new TreeItem(tree, 0);
	}
	assertEquals(number, tree.getItemCount());

	tree.removeAll();
	assertEquals(0, tree.getItemCount());
}

@Test
public void test_selectAll() {
	int number = 5;
	TreeItem[] items = new TreeItem[number];
	for (int i = 0; i < number; i++)
		items[i] = new TreeItem(tree, 0);

	assertEquals(0, tree.getSelectionCount());
	tree.selectAll();
	assertEquals(number, tree.getSelectionCount());

	makeCleanEnvironment(true); // single-selection tree

	items = new TreeItem[number];
	for (int i = 0; i < number; i++)
		items[i] = new TreeItem(tree, 0);

	assertEquals(0, tree.getSelectionCount());
	tree.selectAll();
	assertEquals(0, tree.getSelectionCount());
}

@Test
public void test_setHeaderBackgroundLorg_eclipse_swt_graphics_Color() {
	assertNotNull(tree.getHeaderBackground());
	Color color = new Color(12, 34, 56);
	tree.setHeaderBackground(color);
	assertEquals(color, tree.getHeaderBackground());
	tree.setHeaderBackground(null);
	assertFalse(tree.getHeaderBackground().equals(color));
}

@Test
public void test_setHeaderForegroundLorg_eclipse_swt_graphics_Color() {
	assertNotNull(tree.getHeaderForeground());
	Color color = new Color(12, 34, 56);
	tree.setHeaderForeground(color);
	assertEquals(color, tree.getHeaderForeground());
	tree.setHeaderForeground(null);
	assertFalse(tree.getHeaderForeground().equals(color));
}

@Test
public void test_setHeaderVisibleZ() {
	assertFalse(tree.getHeaderVisible());
	tree.setHeaderVisible(true);
	assertTrue(tree.getHeaderVisible());
	tree.setHeaderVisible(false);
	assertFalse(tree.getHeaderVisible());
}

@Test
public void test_setItemCountI() {
	tree.removeAll();
	assertEquals(0, tree.getItemCount());
	for (int i=0; i<8; i++) {
		new TreeItem(tree, SWT.NULL);
		assertEquals(i+1, tree.getItemCount());
	}
	assertEquals(8, tree.getItemCount());
	assertEquals(4, tree.indexOf(tree.getItems()[4]));
	tree.getItem(1).dispose();
	assertEquals(7, tree.getItemCount());
	new TreeItem (tree, SWT.NULL, 0);
	assertEquals(1, tree.indexOf(tree.getItems()[1]));
	assertEquals(8, tree.getItemCount());
	tree.setItemCount(0);
	assertEquals(0, tree.getItemCount());
	tree.setItemCount(0);
	assertEquals(0, tree.getItemCount());
	tree.setItemCount(-1);
	assertEquals(0, tree.getItemCount());
	tree.setItemCount(10);
	assertEquals(10, tree.getItemCount());
	tree.getItem(1).dispose();
	assertEquals(9, tree.getItemCount());
	assertEquals(4, tree.indexOf(tree.getItems()[4]));
	tree.setItemCount(3);
	assertEquals(3, tree.getItemCount());
	assertThrows(IllegalArgumentException.class, () -> tree.getItem(4), "No exception thrown for illegal index argument");
	tree.setItemCount(40);
	assertEquals(40, tree.getItemCount());
	tree.getItem(39);
	tree.setItemCount(0);
	assertEquals(0, tree.getItemCount());
	assertThrows(IllegalArgumentException.class, () -> tree.getItem(39), "No exception thrown for illegal index argument");
}

@Test
public void test_treeItem_getItemCount_cacheInvalidation() {
	tree.removeAll();
	TreeItem root = new TreeItem(tree, SWT.NULL);
	assertEquals(0, root.getItemCount());

	for (int i = 0; i < 5; i++) {
		new TreeItem(root, SWT.NULL);
		assertEquals(i + 1, root.getItemCount());
	}
	assertEquals(5, root.getItemCount());

	new TreeItem(root, SWT.NULL, 0);
	assertEquals(6, root.getItemCount());

	root.getItem(2).dispose();
	assertEquals(5, root.getItemCount());

	// setItemCount on the subtree grows and shrinks the child list.
	root.setItemCount(20);
	assertEquals(20, root.getItemCount());
	root.setItemCount(3);
	assertEquals(3, root.getItemCount());
	root.setItemCount(0);
	assertEquals(0, root.getItemCount());

	// Adding to a sibling subtree must not corrupt this subtree's cached count.
	TreeItem second = new TreeItem(tree, SWT.NULL);
	new TreeItem(root, SWT.NULL);
	new TreeItem(second, SWT.NULL);
	new TreeItem(second, SWT.NULL);
	assertEquals(1, root.getItemCount());
	assertEquals(2, second.getItemCount());

	// removeAll() must reset cached counts for all items.
	tree.removeAll();
	assertEquals(0, tree.getItemCount());
}

@Test
public void test_treeItem_getItemCount_virtualRemoveAll_cacheInvalidation() {
	Tree virtualTree = new Tree(shell, SWT.VIRTUAL);
	try {
		TreeItem root = new TreeItem(virtualTree, SWT.NULL);
		root.setItemCount(5);
		// Prime the cache without materializing the children.
		assertEquals(5, root.getItemCount());
		root.removeAll();
		assertEquals(0, root.getItemCount());
	} finally {
		virtualTree.dispose();
	}
}

@Test
public void test_getItemCount_cacheInvalidation_root() {
	tree.removeAll();
	assertEquals(0, tree.getItemCount());
	TreeItem first = new TreeItem(tree, SWT.NULL);
	assertEquals(1, tree.getItemCount());
	new TreeItem(tree, SWT.NULL, 0);
	assertEquals(2, tree.getItemCount());
	first.dispose();
	assertEquals(1, tree.getItemCount());
	tree.setItemCount(10);
	assertEquals(10, tree.getItemCount());
	tree.setItemCount(4);
	assertEquals(4, tree.getItemCount());
	tree.getItem(1).dispose();
	assertEquals(3, tree.getItemCount());
	tree.removeAll();
	assertEquals(0, tree.getItemCount());
}

@Test
public void test_getItemCount_cacheInvalidation_virtual() {
	Tree virtualTree = new Tree(shell, SWT.VIRTUAL);
	try {
		virtualTree.setItemCount(7);
		assertEquals(7, virtualTree.getItemCount());
		virtualTree.setItemCount(3);
		assertEquals(3, virtualTree.getItemCount());
		TreeItem item = virtualTree.getItem(0);
		item.setItemCount(4);
		assertEquals(4, item.getItemCount());
		item.setItemCount(2);
		assertEquals(2, item.getItemCount());
		item.getItem(0).setItemCount(5);
		assertEquals(5, item.getItem(0).getItemCount());
		item.removeAll();
		assertEquals(0, item.getItemCount());
		virtualTree.removeAll();
		assertEquals(0, virtualTree.getItemCount());
	} finally {
		virtualTree.dispose();
	}
}

@Test
public void test_getItemCount_cacheInvalidation_disposeSubtreeAndColumns() {
	tree.removeAll();
	TreeItem root = new TreeItem(tree, SWT.NULL);
	TreeItem child = new TreeItem(root, SWT.NULL);
	new TreeItem(child, SWT.NULL);
	assertEquals(1, child.getItemCount());
	child.dispose();
	assertEquals(0, root.getItemCount());
	new TreeItem(root, SWT.NULL);
	assertEquals(1, root.getItemCount());
	// removing the last column rebuilds the model via copyModel
	TreeColumn column = new TreeColumn(tree, SWT.NONE);
	assertEquals(1, root.getItemCount());
	column.dispose();
	assertEquals(1, tree.getItemCount());
	assertEquals(1, root.getItemCount());
	new TreeItem(root, SWT.NULL);
	assertEquals(2, root.getItemCount());
}

@Test
public void test_setLinesVisibleZ() {
	assertFalse(tree.getLinesVisible());
	tree.setLinesVisible(true);
	assertTrue(tree.getLinesVisible());
	tree.setLinesVisible(false);
	assertFalse(tree.getLinesVisible());
}

@Override
@Test
public void test_setRedrawZ() {
}

@Test
public void test_setSelection$Lorg_eclipse_swt_widgets_TreeItem() {
	int number = 20;
	TreeItem[] items = new TreeItem[number];
	for (int i = 0; i < number; i++) {
		items[i] = new TreeItem(tree, 0);
	}

	assertArrayEquals(new TreeItem[] {}, tree.getSelection());

	tree.setSelection(new TreeItem[] {items[5], items[16], items[19]});
	assertArrayEquals(new TreeItem[] {items[5], items[16], items[19]}, tree.getSelection());

	tree.setSelection(items);
	assertArrayEquals(items, tree.getSelection());

	tree.setSelection(tree.getItems());
	assertArrayEquals(tree.getItems(), tree.getSelection());

	tree.setSelection(new TreeItem[] {});
	assertArrayEquals(new TreeItem[] {}, tree.getSelection());
	assertEquals(0, tree.getSelectionCount());

	assertThrows(IllegalArgumentException.class, () -> tree.setSelection((TreeItem[]) null), "No exception thrown for items == null");

	tree.setSelection(new TreeItem[]{null});
	assertEquals(0, tree.getSelectionCount());

	tree.setSelection(new TreeItem[]{items[10]});
	assertArrayEquals(new TreeItem[] {items[10]}, tree.getSelection());

	tree.setSelection(new TreeItem[]{items[number-1]});
	assertArrayEquals(new TreeItem[] {items[number-1]}, tree.getSelection());

	tree.setSelection(new TreeItem[]{items[2]});
	assertArrayEquals(new TreeItem[] {items[2]}, tree.getSelection());

	tree.setSelection(new TreeItem[]{items[10], items[number-1], items[2]});
	assertArrayEquals(new TreeItem[] {items[2], items[10], items[number - 1]}, tree.getSelection());

	tree.setSelection(new TreeItem[]{items[0], items[3], items[2]});
	assertArrayEquals(new TreeItem[]{items[0], items[2], items[3]}, tree.getSelection());

	tree.setSelection(new TreeItem[]{items[3], items[2], items[1]});
	assertArrayEquals(new TreeItem[]{items[1], items[2], items[3]}, tree.getSelection());

	tree.setSelection(new TreeItem[]{items[1], items[4], items[0]});
	assertArrayEquals(new TreeItem[]{items[0], items[1], items[4]}, tree.getSelection());

	tree.setSelection(new TreeItem[]{items[0], items[4], items[0]});
	assertArrayEquals(new TreeItem[]{items[0], items[4]}, tree.getSelection());

	tree.setSelection(new TreeItem[]{items[2], items[3], items[4]});
	assertArrayEquals(new TreeItem[]{items[2], items[3], items[4]}, tree.getSelection());

	tree.setSelection(new TreeItem[]{items[4], items[4], items[4], items[4], items[4], items[4]});
	assertArrayEquals(new TreeItem[]{items[4]}, tree.getSelection());

	tree.setSelection(new TreeItem[] {items[0]});
	assertArrayEquals(new TreeItem[] {items[0]}, tree.getSelection());

	tree.setSelection(new TreeItem[] {items[3]});
	assertArrayEquals(new TreeItem[] {items[3]}, tree.getSelection());

	tree.setSelection(new TreeItem[] {items[4]});
	assertArrayEquals(new TreeItem[] {items[4]}, tree.getSelection());

	tree.setSelection(new TreeItem[] {items[2]});
	assertArrayEquals(new TreeItem[] {items[2]}, tree.getSelection());

	tree.setSelection(new TreeItem[] {items[1]});
	assertArrayEquals(new TreeItem[] {items[1]}, tree.getSelection());

	tree.removeAll();
	tree.setSelection(new TreeItem[] {});
	assertArrayEquals(new TreeItem[] {}, tree.getSelection());


	makeCleanEnvironment(true); // single-selection tree

	items = new TreeItem[number];
	for (int i = 0; i < number; i++)
		items[i] = new TreeItem(tree, 0);

	assertArrayEquals(new TreeItem[] {}, tree.getSelection());

	tree.setSelection(new TreeItem[] {items[5], items[16], items[19]});
	assertArrayEquals(new TreeItem[] {}, tree.getSelection());

	tree.setSelection(items);
	assertArrayEquals(new TreeItem[] {}, tree.getSelection());

	tree.setSelection(tree.getItems());
	assertArrayEquals(new TreeItem[] {}, tree.getSelection());

	tree.setSelection(new TreeItem[] {});
	assertArrayEquals(new TreeItem[] {}, tree.getSelection());
	assertEquals(0, tree.getSelectionCount());

	assertThrows(IllegalArgumentException.class, () -> tree.setSelection((TreeItem[]) null), "No exception thrown for items == null");

	tree.setSelection(new TreeItem[]{items[10]});
	assertArrayEquals(new TreeItem[] {items[10]}, tree.getSelection());

	tree.setSelection(new TreeItem[]{items[number-1]});
	assertArrayEquals(new TreeItem[] {items[number-1]}, tree.getSelection());

	tree.setSelection(new TreeItem[]{items[2]});
	assertArrayEquals(new TreeItem[] {items[2]}, tree.getSelection());

	tree.setSelection(new TreeItem[]{items[10], items[number-1], items[2]});
	assertArrayEquals(new TreeItem[] {}, tree.getSelection());

	tree.setSelection(new TreeItem[]{items[0], items[3], items[2]});
	assertArrayEquals(new TreeItem[]{}, tree.getSelection());

	tree.setSelection(new TreeItem[]{items[3], items[2], items[1]});
	assertArrayEquals(new TreeItem[]{}, tree.getSelection());

	tree.setSelection(new TreeItem[]{items[1], items[4], items[0]});
	assertArrayEquals(new TreeItem[]{}, tree.getSelection());

	tree.setSelection(new TreeItem[]{items[0], items[4], items[0]});
	assertArrayEquals(new TreeItem[]{}, tree.getSelection());

	tree.setSelection(new TreeItem[]{items[2], items[3], items[4]});
	assertArrayEquals(new TreeItem[]{}, tree.getSelection());

	tree.setSelection(new TreeItem[]{items[4], items[4], items[4], items[4], items[4], items[4]});
	assertArrayEquals(new TreeItem[]{}, tree.getSelection());

	tree.setSelection(new TreeItem[] {items[0]});
	assertArrayEquals(new TreeItem[] {items[0]}, tree.getSelection());

	tree.setSelection(new TreeItem[] {items[3]});
	assertArrayEquals(new TreeItem[] {items[3]}, tree.getSelection());

	tree.setSelection(new TreeItem[] {items[4]});
	assertArrayEquals(new TreeItem[] {items[4]}, tree.getSelection());

	tree.setSelection(new TreeItem[] {items[2]});
	assertArrayEquals(new TreeItem[] {items[2]}, tree.getSelection());

	tree.setSelection(new TreeItem[] {items[1]});
	assertArrayEquals(new TreeItem[] {items[1]}, tree.getSelection());

	tree.removeAll();
	tree.setSelection(new TreeItem[] {});
	assertArrayEquals(new TreeItem[] {}, tree.getSelection());
}

@Test
public void test_setSelection$Lorg_eclipse_swt_widgets_TreeItem_nested() {
	TreeItem[][][] items = new TreeItem[3][5][4];
	for (int r = 0; r < 3; r++) {
		TreeItem root = new TreeItem(tree, 0);
		for (int c = 0; c < 5; c++) {
			TreeItem child = new TreeItem(root, 0);
			items[r][c][0] = child;
			for (int g = 1; g < 4; g++) {
				items[r][c][g] = new TreeItem(child, 0);
			}
		}
	}
	TreeItem[] roots = tree.getItems();

	if (SwtTestUtil.isGTK) {
		tree.setSelection(new TreeItem[] {items[2][1][3], items[0][4][1]});
		assertTrue(items[2][1][0].getExpanded());
		assertTrue(items[0][4][0].getExpanded());
		assertArrayEquals(new TreeItem[] {items[0][4][1], items[2][1][3]}, tree.getSelection());
	}
	// Other platforms only reveal the first item, so expand all parents
	for (TreeItem root : roots) {
		root.setExpanded(true);
		for (TreeItem child : root.getItems()) child.setExpanded(true);
	}

	TreeItem[] selection = {items[2][1][3], roots[0], items[0][4][1], items[0][4][2], items[0][1][0]};
	tree.setSelection(selection);
	assertArrayEquals(new TreeItem[] {roots[0], items[0][1][0], items[0][4][1], items[0][4][2], items[2][1][3]}, tree.getSelection());

	tree.setSelection(tree.getSelection());
	assertArrayEquals(new TreeItem[] {roots[0], items[0][1][0], items[0][4][1], items[0][4][2], items[2][1][3]}, tree.getSelection());

	tree.setSelection(new TreeItem[] {items[0][4][2], items[1][3][0], items[2][1][3], items[2][1][1]});
	assertArrayEquals(new TreeItem[] {items[0][4][2], items[1][3][0], items[2][1][1], items[2][1][3]}, tree.getSelection());

	assertEquals(items[2][1][0], items[2][1][3].getParentItem());
	assertEquals(roots[1], items[1][3][0].getParentItem());
	assertNull(roots[2].getParentItem());
}

@Test
public void test_setTopItemLorg_eclipse_swt_widgets_TreeItem() {
	tree.removeAll();
	for (int i = 0; i < 10; i++) {
		new TreeItem(tree, 0);
	}
	TreeItem top = new TreeItem(tree, 0);
	for (int i = 0; i < 10; i++) {
		new TreeItem(tree, 0);
	}
	tree.setSize(50,50);
	shell.open();
	tree.setTopItem(top);
	for (int i = 0; i < 10; i++) {
		new TreeItem(tree, 0);
	}
	TreeItem top2 = tree.getTopItem();
	shell.setVisible(false);
	assertEquals(top, top2);
	shell.setVisible(true);
	try {
		assertThrows(IllegalArgumentException.class, () -> tree.setTopItem(null), "No exception thrown for item == null");
	} finally {
		shell.setVisible (false);
	}
}

@Test
public void test_showItemLorg_eclipse_swt_widgets_TreeItem() {
	assertThrows(IllegalArgumentException.class, () -> tree.showItem(null), "No exception thrown for item == null");

	int number = 20;
	TreeItem[] items = new TreeItem[number];
	for (int i = 0; i < number; i++) {
		items[i] = new TreeItem(tree, 0);
	}
	for(int i=0; i<number; i++)
		tree.showItem(items[i]);

	tree.removeAll();

	makeCleanEnvironment(false);
	//showing somebody else's items

	items = new TreeItem[number];
	for (int i = 0; i < number; i++) {
		items[i] = new TreeItem(tree, 0);
	}

	Tree tree2 = new Tree(shell, 0);
	TreeItem[] items2 = new TreeItem[number];
	for (int i = 0; i < number; i++) {
		items2[i] = new TreeItem(tree2, 0);
	}

	for(int i=0; i<number; i++)
		tree.showItem(items2[i]);

	tree.removeAll();
}

@Test
public void test_addTreeListenerTreeCollapsedAdapterLorg_eclipse_swt_events_TreeListener() {
	TreeListener listener = TreeListener.treeCollapsedAdapter(_ -> eventOccurred = true);
	tree.addTreeListener(listener);
	eventOccurred = false;

	tree.notifyListeners(SWT.Collapse, new Event());
	assertTrue(eventOccurred);

	eventOccurred = false;

	tree.notifyListeners(SWT.Expand, new Event());
	assertFalse(eventOccurred);

	tree.removeTreeListener(listener);
	eventOccurred = false;

	tree.notifyListeners(SWT.Collapse, new Event());
	assertFalse(eventOccurred);

	tree.notifyListeners(SWT.Expand, new Event());
	assertFalse(eventOccurred);
}

@Test
public void test_addTreeListenerTreeExpandedAdapterLorg_eclipse_swt_events_TreeListener() {
	TreeListener listener = TreeListener.treeExpandedAdapter(_ -> eventOccurred = true);
	tree.addTreeListener(listener);
	eventOccurred = false;

	tree.notifyListeners(SWT.Expand, new Event());
	assertTrue(eventOccurred);

	eventOccurred = false;

	tree.notifyListeners(SWT.Collapse, new Event());
	assertFalse(eventOccurred);

	tree.removeTreeListener(listener);
	eventOccurred = false;

	tree.notifyListeners(SWT.Expand, new Event());
	assertFalse(eventOccurred);

	tree.notifyListeners(SWT.Collapse, new Event());
	assertFalse(eventOccurred);
}

@Test
public void test_showSelection() {
	TreeItem item;

	tree.showSelection();
	item = new TreeItem(tree, 0);
	tree.setSelection(new TreeItem[]{item});
	tree.showSelection();
}

/**
 * Clean up the environment for a new test.
 *
 * @param single true if the new tree should be a single-selection one,
 * otherwise use multi-selection.
 */
private void makeCleanEnvironment(boolean single) {
// this method must be private or protected so the auto-gen tool keeps it
	if (tree != null) tree.dispose();
	tree = new Tree(shell, single?SWT.SINGLE:SWT.MULTI);
	setWidget(tree);
}

private void createTree(List<String> events) {
	makeCleanEnvironment(true);
	for (int i = 0; i < 3; i++) {
		TreeItem item = new TreeItem(tree, SWT.NONE);
		item.setText("TreeItem" + i);
		for (int j = 0; j < 4; j++) {
			TreeItem ti = new TreeItem(item, SWT.NONE);
			ti.setText("TreeItem" + i + j);
			hookExpectedEvents(ti, getTestName(), events);
		}
		hookExpectedEvents(item, getTestName(), events);
	}
}

@Test
public void test_consistency_KeySelection() {
	List<String> events = new ArrayList<>();
	createTree(events);
	consistencyEvent(0, SWT.ARROW_DOWN, 0, 0, ConsistencyUtility.KEY_PRESS, events);
}

@Test
public void test_consistency_MouseSelection() {
	List<String> events = new ArrayList<>();
	createTree(events);
	consistencyEvent(30, 30, 1, 0, ConsistencyUtility.MOUSE_CLICK, events);
}

@Test
public void test_consistency_MouseExpand() {
	List<String> events = new ArrayList<>();
	createTree(events);
	consistencyEvent(11, 10, 1, 0, ConsistencyUtility.MOUSE_CLICK, events);
}

@Test
public void test_consistency_KeyExpand() {
	List<String> events = new ArrayList<>();
	createTree(events);
	int code=SWT.ARROW_RIGHT;
	if(SwtTestUtil.isGTK)
		code = SWT.KEYPAD_ADD;
	consistencyEvent(0, code, 0, 0, ConsistencyUtility.KEY_PRESS, events);
}

@Test
public void test_consistency_DoubleClick () {
	List<String> events = new ArrayList<>();
	createTree(events);
	consistencyPrePackShell();
	consistencyEvent(20, tree.getItemHeight()*2, 1, 0,
					 ConsistencyUtility.MOUSE_DOUBLECLICK, events);
}

@Test
public void test_consistency_EnterSelection () {
	List<String> events = new ArrayList<>();
	createTree(events);
	consistencyEvent(13, 10, 0, 0, ConsistencyUtility.KEY_PRESS, events);
}

@Test
public void test_consistency_SpaceSelection () {
	List<String> events = new ArrayList<>();
	createTree(events);
	consistencyEvent(' ', 32, 0, 0, ConsistencyUtility.KEY_PRESS, events);
}

@Test
public void test_consistency_MenuDetect () {
	List<String> events = new ArrayList<>();
	createTree(events);
	consistencyEvent(50, 25, 3, 0, ConsistencyUtility.MOUSE_CLICK, events);
}

@Test
public void test_consistency_DragDetect () {
	List<String> events = new ArrayList<>();
	createTree(events);
	consistencyEvent(30, 20, 50, 30, ConsistencyUtility.MOUSE_DRAG, events);
}

@Test
public void test_disposeItemNotTriggerSelection() {
	Display display = shell.getDisplay();
	shell.setLayout(new FillLayout());
	Tree tree = new Tree (shell, SWT.BORDER);
	for (int i=0; i<4; i++) {
		TreeItem iItem = new TreeItem (tree, 0);
		iItem.setText ("TreeItem (0) -" + i);
		for (int j=0; j<4; j++) {
			TreeItem jItem = new TreeItem (iItem, 0);
			jItem.setText ("TreeItem (1) -" + j);
			for (int k=0; k<4; k++) {
				TreeItem kItem = new TreeItem (jItem, 0);
				kItem.setText ("TreeItem (2) -" + k);
				for (int l=0; l<4; l++) {
					TreeItem lItem = new TreeItem(kItem, 0);
					lItem.setText ("TreeItem (3) -" + l);
				}
			}
		}
	}
	final boolean [] selectionCalled = { false };
	tree.addListener(SWT.Selection, _ -> {
		selectionCalled [0] = true;
	});

	final TreeItem firstNode = tree.getItem(0);
	firstNode.setExpanded(true);
	tree.setSelection(firstNode.getItem(3));

	shell.setSize(200, 200);
	shell.open();

	display.timerExec(1000, () -> {
		if (shell.isDisposed()) {
			return;
		}

		final TreeItem[] selection = tree.getSelection();
		if (selection.length != 1) {
			return;
		}

		final TreeItem item = selection[0];
		final TreeItem parentItem = item.getParentItem();
		if (parentItem == null) {
			return;
		}

		tree.deselectAll();
		item.dispose();

	});

	long end = System.currentTimeMillis() + 3000;
	while (!shell.isDisposed() && System.currentTimeMillis() < end) {
		if (!shell.getDisplay().readAndDispatch ()) {
			try {
				Thread.sleep(10);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
	}

	assertFalse(selectionCalled[0]);
}

@Test
public void test_Virtual() {
	tree.dispose();
	tree = new Tree(shell, SWT.VIRTUAL | SWT.BORDER);
	setWidget(tree);

	int count = 10000;
	int visibleCount = 10;

	shell.setLayout(new FillLayout());
	final TreeItem[] top = { null };
	final int[] dataCounter = { 0 };
	tree.addListener(SWT.SetData, event -> {
		TreeItem item = (TreeItem) event.item;
		if (item.getParentItem() == null) {
			top[0] = item;
			item.setText("top");
		} else {
			if (top[0] == null) {
				top[0] = tree.getItem(0);
			}
			if (top[0] != null) {
				int index = top[0].indexOf(item);
				item.setText("Item " + index);
			}
		}
		dataCounter[0]++;
	});

	tree.setItemCount(1);
	shell.setSize (200, tree.getItemHeight() * visibleCount);
	shell.open ();
	TreeItem item0 = tree.getItem(0);
	item0.setItemCount(count);
	item0.setExpanded(true);

	long end = System.currentTimeMillis() + 3000;
	Display display = shell.getDisplay();
	while (!display.isDisposed() && System.currentTimeMillis() < end) {
		if (!shell.getDisplay().readAndDispatch ()) {
			try {
				Thread.sleep(10);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
	}
	// temp code to capture screenshot
	if (SwtTestUtil.isCocoa) {
		// check if setData is called for root item
		assertTrue(top[0] != null);
	}


	// the "* 3" allows some surplus for platforms that pre-fetch items to improve scrolling performance:
	assertTrue(dataCounter[0] > visibleCount / 2 && dataCounter[0] <= visibleCount * 3);
}

/** Ensure setText() and setImage() can be set from SetData handler.
@see <a href="https://github.com/eclipse-platform/eclipse.platform.swt/issues/678">Issue 678</a>
**/
@Test
public void test_setData() {
	tree.dispose();
	disposedIntentionally = true;
	Image image = new Image(Display.getCurrent(), 20, 20);
	try {
		shell.setSize(200, 200);
		shell.setLayout(new FillLayout());
		shell.open();
		waitUntilIdle();
		for (int i = 0; i < 200; i++) {
			Tree tree = new Tree(shell, SWT.VIRTUAL);
			tree.addListener(SWT.SetData, e -> {
				TreeItem item = (TreeItem) e.item;
				item.setText(0, "A");
				item.setImage(image); // <-- this is the critical line!
			});
			waitUntilIdle(); // slightly increase crash probability by preventing unrelated background processing on the next line
			tree.setItemCount(1);

			waitUntilIdle(); // may crash while processing asynchronous events

			assertEquals("A", tree.getItem(0).getText(0));
			assertEquals(image, tree.getItem(0).getImage());
			tree.dispose();
		}
	} finally {
		image.dispose();
	}
}

private void waitUntilIdle() {
	long lastActive = currentTimeMillis();
	while (true) {
		if (Thread.interrupted()) {
			throw new AssertionError();
		}
		if (Display.getCurrent().readAndDispatch()) {
			lastActive = currentTimeMillis();
		} else {
			if (lastActive + 10 < currentTimeMillis()) {
				return;
			}
			Thread.yield();
		}
	}
}

@Test
public void test_emptinessChanged() {
	int NOT_EMPTY = 0;
	int EMPTY = 1;
	int[] count = { 0, 0 };
	tree.addListener(SWT.EmptinessChanged, e -> ++count[e.detail] );

	// Create first item. Expected one NOT_EMPTY event.
	TreeItem item1 = new TreeItem(tree, SWT.NONE);
	assertEquals(1, count[NOT_EMPTY]);
	assertEquals(0, count[EMPTY]);

	// Create second item. Expected no further event.
	TreeItem item2 = new TreeItem(tree, SWT.NONE);
	assertEquals(1, count[NOT_EMPTY]);
	assertEquals(0, count[EMPTY]);

	// Remove one item. Expected no further event.
	item1.dispose();
	assertEquals(1, count[NOT_EMPTY]);
	assertEquals(0, count[EMPTY]);

	// Remove last item. Expected one EMPTY event.
	item2.dispose();
	assertEquals(1, count[NOT_EMPTY]);
	assertEquals(1, count[EMPTY]);

	// Create first item. Expected one more NOT_EMPTY event.
	item1 = new TreeItem(tree, SWT.NONE);
	assertEquals(2, count[NOT_EMPTY]);
	assertEquals(1, count[EMPTY]);

	// Create second item as child of the first item. Expected no further event.
	item2 = new TreeItem(item1, SWT.NONE);
	assertEquals(2, count[NOT_EMPTY]);
	assertEquals(1, count[EMPTY]);

	// Remove both items. Expected one more EMPTY event.
	item1.dispose();
	assertEquals(2, count[NOT_EMPTY]);
	assertEquals(2, count[EMPTY]);

	// Noop. Expected no further event.
	item2.dispose();
	assertEquals(2, count[NOT_EMPTY]);
	assertEquals(2, count[EMPTY]);
}

private void testTreeRegularAndVirtual(Runnable runnable) {
	runnable.run();

	tree.dispose();
	tree = new Tree(shell, SWT.VIRTUAL);
	setWidget(tree);

	runnable.run();
}

@Test
public void test_setItemCount_itemOrderRoot() {
	testTreeRegularAndVirtual(() -> {
		// Test root items
		{
			Tree parent = tree;

			// Create items
			{
				new TreeItem (parent, 0).setText ("0");
				new TreeItem (parent, 0).setText ("2");
				new TreeItem (parent, 0, 1).setText ("1");

				parent.setItemCount (6);

				parent.getItem (3).setText ("3");
				parent.getItem (4).setText ("4");
				parent.getItem (5).setText ("5");

				new TreeItem (parent, 0).setText ("6");
				new TreeItem (parent, 0).setText ("8");
				new TreeItem (parent, 0, 7).setText ("7");

				parent.setItemCount (12);

				parent.getItem (9).setText ("9");
				parent.getItem (10).setText ("10");
				parent.getItem (11).setText ("11");
			}

			// Test items
			TreeItem[] items = parent.getItems();
			assertEquals(12, items.length);
			for (int iItem = 0; iItem < items.length; iItem++) {
				assertEquals(Integer.toString(iItem), items[iItem].getText());
			}
		}

		// Test child items
		{
			TreeItem parent = tree.getItem(0);

			// Create items
			{
				new TreeItem(parent, 0).setText("0");
				new TreeItem(parent, 0).setText("2");
				new TreeItem(parent, 0, 1).setText("1");

				parent.setItemCount(6);

				parent.getItem(3).setText("3");
				parent.getItem(4).setText("4");
				parent.getItem(5).setText("5");

				new TreeItem(parent, 0).setText("6");
				new TreeItem(parent, 0).setText("8");
				new TreeItem(parent, 0, 7).setText("7");

				parent.setItemCount(12);

				parent.getItem(9).setText("9");
				parent.getItem(10).setText("10");
				parent.getItem(11).setText("11");
			}

			// Test items
			TreeItem[] items = parent.getItems();
			assertEquals(12, items.length);
			for (int iItem = 0; iItem < items.length; iItem++) {
				assertEquals(Integer.toString(iItem), items[iItem].getText());
			}
		}
	});
}

@Test
public void test_setItemCount_indexOf() {
	testTreeRegularAndVirtual(() -> {
		tree.setItemCount(10);
		TreeItem item_0 = tree.getItem(0);
		TreeItem item_2 = tree.getItem(2);

		item_0.setItemCount(10);
		item_0.setExpanded(true);
		TreeItem item_0_4 = item_0.getItem(4);

		// Issue 287
		{
			// Bug requires Tree to be visible
			if (!shell.getVisible()) {
				shell.setLayout(new FillLayout());
				shell.pack();
				shell.open();
			} else {
				tree.pack();
			}
			SwtTestUtil.processEvents();

			tree.setItemCount(5);
			tree.setItemCount(10);

			// Bug requires 'TVN_GETDISPINFO' to be processed
			SwtTestUtil.processEvents();

			assertEquals(2, tree.indexOf(item_2));
		}

		// Issue 333
		{
			item_0.setItemCount(5);   // This causes cached index to be reset
			item_0.indexOf(item_0_4); // This causes index to be cached again
			item_0.setItemCount(10);  // This causes index to be recalculated
			assertEquals(4, item_0.indexOf(item_0_4));
		}
	});
}

@Test
public void test_setItemCount_itemCount() {
	testTreeRegularAndVirtual(() -> {
		// Test root items
		tree.setItemCount(10);
		assertEquals(10, tree.getItemCount());
		tree.setItemCount(20);
		assertEquals(20, tree.getItemCount());
		tree.setItemCount(5);
		assertEquals(5, tree.getItemCount());

		// Test child items
		TreeItem item_0 = tree.getItem(0);
		item_0.setItemCount(10);
		assertEquals(10, item_0.getItemCount());
		item_0.setItemCount(20);
		assertEquals(20, item_0.getItemCount());
		item_0.setItemCount(5);
		assertEquals(5, item_0.getItemCount());
	});
}

@Test
public void test_setItemCount_itemCount2() {
	testTreeRegularAndVirtual(() -> {
		// Test root items
		tree.setItemCount(10);
		tree.getItem(5).dispose();
		new TreeItem(tree, 0, 0);
		assertEquals(10, tree.getItemCount());

		// Test child items
		TreeItem item_0 = tree.getItem(0);
		item_0.setItemCount(10);
		item_0.getItem(5).dispose();
		new TreeItem(item_0, 0, 0);
		assertEquals(10, item_0.getItemCount());
	});
}

@Test
public void test_addManyItemsOneByOne_orderAndIndexOf() {
	// Cocoa reloads the outline view per added item, which takes over a minute for 10,000 items
	int count = 2_000;
	TreeItem[] created = new TreeItem[count];
	for (int i = 0; i < count; i++) {
		created[i] = new TreeItem(tree, SWT.NONE);
		created[i].setText("Item " + i);
	}
	assertEquals(count, tree.getItemCount());
	TreeItem[] items = tree.getItems();
	assertEquals(count, items.length);
	for (int i = 0; i < count; i++) {
		assertSame(created[i], items[i]);
		assertSame(created[i], tree.getItem(i));
	}
	assertEquals("Item " + (count - 1), tree.getItem(count - 1).getText());
	assertEquals(0, tree.indexOf(created[0]));
	assertEquals(count / 2, tree.indexOf(created[count / 2]));
	assertEquals(count - 1, tree.indexOf(created[count - 1]));
}

@Test
public void test_setItemCount_orderAndIndexOf() {
	int count = 10_000;
	tree.setItemCount(count);
	assertEquals(count, tree.getItemCount());
	TreeItem[] items = tree.getItems();
	assertEquals(count, items.length);
	for (int i = 0; i < count; i++) {
		items[i].setText("Item " + i);
	}
	for (int i = 0; i < count; i++) {
		assertEquals("Item " + i, tree.getItem(i).getText());
	}
	assertEquals(0, tree.indexOf(items[0]));
	assertEquals(count / 2, tree.indexOf(items[count / 2]));
	assertEquals(count - 1, tree.indexOf(items[count - 1]));

	tree.setItemCount(count / 2);
	assertEquals(count / 2, tree.getItemCount());
	for (int i = 0; i < count / 2; i++) {
		assertEquals(i, tree.indexOf(items[i]));
		assertEquals("Item " + i, items[i].getText());
	}
	for (int i = count / 2; i < count; i++) {
		assertTrue(items[i].isDisposed());
	}
}

@Test
public void test_virtual_setDataReportsCorrectIndex() {
	tree.dispose();
	tree = new Tree(shell, SWT.VIRTUAL | SWT.BORDER);
	setWidget(tree);

	int count = 500;
	List<String> errors = new ArrayList<>();
	tree.addListener(SWT.SetData, event -> {
		TreeItem item = (TreeItem) event.item;
		TreeItem parentItem = item.getParentItem();
		int index = parentItem == null ? tree.indexOf(item) : parentItem.indexOf(item);
		if (index != event.index) {
			errors.add("event.index=" + event.index + " indexOf=" + index);
		}
		item.setText("Item " + event.index);
	});
	tree.setItemCount(count);
	for (int i : new int[] { count - 1, 0, count / 2, 1, count - 2, 123 }) {
		assertEquals("Item " + i, tree.getItem(i).getText());
	}
	TreeItem parent = tree.getItem(7);
	parent.setItemCount(count);
	for (int i : new int[] { count - 1, 0, count / 2, 3, 77 }) {
		assertEquals("Item " + i, parent.getItem(i).getText());
	}
	assertEquals(List.of(), errors);
}

@Test
public void test_indexOf_afterInsertAtStart() {
	TreeItem[] items = new TreeItem[20];
	for (int i = 0; i < items.length; i++) {
		items[i] = new TreeItem(tree, SWT.NONE);
		assertEquals(i, tree.indexOf(items[i]));
	}
	TreeItem first = new TreeItem(tree, SWT.NONE, 0);
	assertEquals(0, tree.indexOf(first));
	for (int i = 0; i < items.length; i++) {
		assertEquals(i + 1, tree.indexOf(items[i]));
	}
	TreeItem middle = new TreeItem(tree, SWT.NONE, 10);
	assertEquals(10, tree.indexOf(middle));
	assertEquals(0, tree.indexOf(first));
	assertEquals(9, tree.indexOf(items[8]));
	assertEquals(11, tree.indexOf(items[9]));
	assertEquals(21, tree.indexOf(items[19]));
}

@Test
public void test_indexOf_afterDispose() {
	TreeItem[] items = new TreeItem[20];
	for (int i = 0; i < items.length; i++) {
		items[i] = new TreeItem(tree, SWT.NONE);
	}
	// warm any index cache
	assertEquals(15, tree.indexOf(items[15]));
	items[10].dispose();
	for (int i = 0; i < 10; i++) {
		assertEquals(i, tree.indexOf(items[i]));
	}
	for (int i = 11; i < items.length; i++) {
		assertEquals(i - 1, tree.indexOf(items[i]));
	}
	items[3].dispose();
	assertEquals(2, tree.indexOf(items[2]));
	assertEquals(3, tree.indexOf(items[4]));
	assertEquals(8, tree.indexOf(items[9]));
	assertEquals(17, tree.indexOf(items[19]));
	assertEquals(18, tree.getItemCount());
}

@Test
public void test_indexOf_childItemAndAfterRemoveAll() {
	TreeItem parent = new TreeItem(tree, SWT.NONE);
	TreeItem child = new TreeItem(parent, SWT.NONE);
	TreeItem sibling = new TreeItem(tree, SWT.NONE);
	assertEquals(-1, tree.indexOf(child));
	assertEquals(1, tree.indexOf(sibling));
	tree.removeAll();
	TreeItem added = new TreeItem(tree, SWT.NONE);
	assertEquals(0, tree.indexOf(added));
}

@Test
public void test_disposeManyItemsInARow_getItemsConsistent() {
	int count = 1000;
	TreeItem[] items = new TreeItem[count];
	for (int i = 0; i < count; i++) {
		items[i] = new TreeItem(tree, SWT.NONE);
		items[i].setText("Item " + i);
	}
	for (int i = 1; i < count; i += 2) {
		items[i].dispose();
	}
	assertEquals(count / 2, tree.getItemCount());
	TreeItem[] remaining = tree.getItems();
	for (int i = 0; i < remaining.length; i++) {
		assertSame(items[2 * i], remaining[i]);
		assertEquals(i, tree.indexOf(remaining[i]));
		assertEquals("Item " + (2 * i), remaining[i].getText());
	}
	for (int i = 0; i < 100; i++) {
		remaining[i].dispose();
	}
	for (int i = remaining.length - 1; i >= remaining.length - 100; i--) {
		remaining[i].dispose();
	}
	assertEquals(count / 2 - 200, tree.getItemCount());
	TreeItem[] left = tree.getItems();
	for (int i = 0; i < left.length; i++) {
		assertSame(remaining[i + 100], left[i]);
		assertEquals(i, tree.indexOf(left[i]));
	}
}

@Test
public void test_setColumnOrder_getColumnOrder() {
	createColumnOrderTree(SWT.NONE);
	assertArrayEquals(new int[] { 0, 1, 2, 3 }, tree.getColumnOrder());
	int[] order = { 2, 0, 3, 1 };
	tree.setColumnOrder(order);
	assertArrayEquals(order, tree.getColumnOrder());
	order = new int[] { 3, 2, 1, 0 };
	tree.setColumnOrder(order);
	assertArrayEquals(order, tree.getColumnOrder());
	for (int i = 0; i < 4; i++) {
		assertEquals("Col " + i, tree.getColumn(i).getText());
		assertEquals(i, tree.indexOf(tree.getColumn(i)));
	}
	tree.setColumnOrder(new int[] { 0, 1, 2, 3 });
	assertArrayEquals(new int[] { 0, 1, 2, 3 }, tree.getColumnOrder());
}

@Test
public void test_setColumnOrder_checkTree() {
	createColumnOrderTree(SWT.CHECK);
	int[] order = { 1, 3, 0, 2 };
	tree.setColumnOrder(order);
	assertArrayEquals(order, tree.getColumnOrder());
	tree.setColumnOrder(new int[] { 3, 2, 1, 0 });
	assertArrayEquals(new int[] { 3, 2, 1, 0 }, tree.getColumnOrder());
	for (int i = 0; i < 4; i++) {
		assertEquals(i, tree.indexOf(tree.getColumn(i)));
	}
	TreeItem item = tree.getItem(0);
	item.setChecked(true);
	assertTrue(item.getChecked());
	assertEquals("0-2", item.getText(2));
}

@Test
public void test_setColumnOrder_invalidArguments() {
	createColumnOrderTree(SWT.NONE);
	assertThrows(IllegalArgumentException.class, () -> tree.setColumnOrder(null));
	assertThrows(IllegalArgumentException.class, () -> tree.setColumnOrder(new int[] { 0, 1, 2 }));
	assertThrows(IllegalArgumentException.class, () -> tree.setColumnOrder(new int[] { 0, 1, 1, 3 }));
	assertThrows(IllegalArgumentException.class, () -> tree.setColumnOrder(new int[] { 0, 1, 2, 4 }));
	assertThrows(IllegalArgumentException.class, () -> tree.setColumnOrder(new int[] { -1, 1, 2, 3 }));
	assertArrayEquals(new int[] { 0, 1, 2, 3 }, tree.getColumnOrder());
}

@Test
public void test_setMoveable_keepsColumnOrder() {
	createColumnOrderTree(SWT.NONE);
	for (int i = 0; i < 4; i++) {
		assertFalse(tree.getColumn(i).getMoveable());
	}
	tree.getColumn(1).setMoveable(true);
	assertTrue(tree.getColumn(1).getMoveable());
	assertFalse(tree.getColumn(0).getMoveable());
	assertArrayEquals(new int[] { 0, 1, 2, 3 }, tree.getColumnOrder());
}

private void createColumnOrderTree(int style) {
	tree.dispose();
	tree = new Tree(shell, SWT.MULTI | style);
	setWidget(tree);
	for (int i = 0; i < 4; i++) {
		TreeColumn column = new TreeColumn(tree, SWT.NONE);
		column.setText("Col " + i);
		column.setWidth(50);
	}
	for (int row = 0; row < 3; row++) {
		TreeItem item = new TreeItem(tree, SWT.NONE);
		for (int col = 0; col < 4; col++) {
			item.setText(col, row + "-" + col);
		}
	}
}

/**
 * A press on an unselected row must select it while the button is held, even with a DragDetect listener.
 */
@Test
public void test_selectionNotDelayedByDragDetection() throws InterruptedException {
	Point point = openTreeForDrag(2);
	List<Event> drags = new ArrayList<>();
	tree.addListener(SWT.DragDetect, drags::add);
	AtomicLong selectionTime = new AtomicLong();
	tree.addListener(SWT.Selection, _ -> selectionTime.compareAndSet(0, System.currentTimeMillis()));

	long start = System.currentTimeMillis();
	postMouse(SWT.MouseDown, point);
	SwtTestUtil.processEvents(300, () -> selectionTime.get() != 0);
	long selectedAt = selectionTime.get();
	TreeItem[] selection = tree.getSelection();
	postMouse(SWT.MouseUp, point);
	SwtTestUtil.processEvents(200, null);

	assertArrayEquals(new TreeItem[] { tree.getItem(2) }, selection, "Row not selected while the button is held.");
	assertTrue(selectedAt != 0 && selectedAt - start < 400, "Selection delayed by drag detection: " + (selectedAt - start) + "ms");
	assertTrue(drags.isEmpty(), "DragDetect after a plain click.");
}

/**
 * Escape while the button is still held on an unselected row cancels the pending drag, so the key is consumed.
 */
@Test
public void test_escapeWhileHeldCancelsPendingDrag() throws InterruptedException {
	Point point = openTreeForDrag(1);
	tree.addListener(SWT.DragDetect, _ -> {});
	List<Event> keys = new ArrayList<>();
	tree.addListener(SWT.KeyDown, keys::add);

	postMouse(SWT.MouseDown, point);
	SwtTestUtil.processEvents(100, null);
	Event event = new Event();
	event.type = SWT.KeyDown;
	event.keyCode = SWT.ESC;
	shell.getDisplay().post(event);
	event.type = SWT.KeyUp;
	shell.getDisplay().post(event);
	SwtTestUtil.processEvents(200, null);
	postMouse(SWT.MouseUp, point);
	SwtTestUtil.processEvents(100, null);

	assertEquals(1, tree.indexOf(tree.getSelection()[0]));
	assertTrue(keys.stream().noneMatch(e -> e.keyCode == SWT.ESC), "Escape during the press was not taken as a drag cancel.");
}

/**
 * Dragging from an unselected row selects it first and then sends one DragDetect at the press position.
 */
@Test
public void test_dragFromUnselectedRowSendsOneDragDetect() throws InterruptedException {
	Point point = openTreeForDrag(2);
	List<Event> drags = new ArrayList<>();
	List<Integer> selectionAtDrag = new ArrayList<>();
	tree.addListener(SWT.DragDetect, e -> {
		drags.add(e);
		selectionAtDrag.add(tree.indexOf(tree.getSelection()[0]));
	});

	try (XTestInput input = openXTest()) {
		input.pressMoveRelease(point.x, point.y, false);
	}

	assertEquals(1, drags.size(), "Number of DragDetect events");
	assertEquals(2, selectionAtDrag.get(0), "Row not selected before DragDetect.");
	assertEquals(tree.toControl(point), new Point(drags.get(0).x, drags.get(0).y), "DragDetect not at the press position.");
}

/**
 * Escape while the button is held on an unselected row cancels the drag, so moving afterwards starts none.
 */
@Test
public void test_moveAfterEscapeWhileHeldSendsNoDragDetect() throws InterruptedException {
	Point point = openTreeForDrag(2);
	List<Event> drags = new ArrayList<>();
	tree.addListener(SWT.DragDetect, drags::add);

	try (XTestInput input = openXTest()) {
		input.pressMoveRelease(point.x, point.y, true);
	}

	assertEquals(2, tree.indexOf(tree.getSelection()[0]));
	assertTrue(drags.isEmpty(), "DragDetect after Escape cancelled the drag.");
}

private XTestInput openXTest() {
	XTestInput input = XTestInput.open();
	assumeTrue(input != null, "XTest is not available");
	return input;
}

private Point openTreeForDrag(int row) throws InterruptedException {
	assumeTrue(SwtTestUtil.isX11() && !SwtTestUtil.isGTK4(), "the drag detection on a row press is specific to GTK3 on X11");
	for (int i = 0; i < 4; i++) {
		new TreeItem(tree, 0).setText("Item " + i);
	}
	shell.setLayout(new FillLayout());
	shell.setSize(300, 200);
	shell.open();
	SwtTestUtil.processEvents(500, null);
	Rectangle bounds = tree.getItem(row).getBounds();
	Point point = tree.toDisplay(bounds.x + 5, bounds.y + bounds.height / 2);
	postMouse(SWT.MouseMove, point);
	SwtTestUtil.processEvents(200, null);
	return point;
}

private void postMouse(int type, Point point) {
	Event event = new Event();
	event.type = type;
	if (type == SWT.MouseMove) {
		event.x = point.x;
		event.y = point.y;
	} else {
		event.button = 1;
	}
	shell.getDisplay().post(event);
}
}
