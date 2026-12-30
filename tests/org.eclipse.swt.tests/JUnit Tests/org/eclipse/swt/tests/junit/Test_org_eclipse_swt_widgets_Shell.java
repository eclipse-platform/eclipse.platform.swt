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

import static org.eclipse.swt.tests.junit.SwtTestUtil.JENKINS_DETECT_ENV_VAR;
import static org.eclipse.swt.tests.junit.SwtTestUtil.JENKINS_DETECT_REGEX;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.ShellEvent;
import org.eclipse.swt.events.ShellListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.graphics.Region;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIfEnvironmentVariable;

/**
 * Automated Test Suite for class org.eclipse.swt.widgets.Shell
 *
 * @see org.eclipse.swt.widgets.Shell
 */
public class Test_org_eclipse_swt_widgets_Shell extends Test_org_eclipse_swt_widgets_Decorations {

private static final boolean IS_GTK_BUG_445900 = SwtTestUtil.isGTK;

@Override
@BeforeEach
public void setUp() {
	super.setUp();
	testShell = new Shell(shell, SWT.NULL);
	setWidget(shell);
	assertEquals(shell, testShell.getParent());
}

@Test
public void test_Constructor() {
	Shell newShell = new Shell();
	assertNotNull(newShell.getDisplay());
	newShell.dispose();
}

@Test
public void test_ConstructorI() {
	/* this should test various combinations of STYLE bits, for now just test individual bits */
	int[] cases = {SWT.NO_TRIM, SWT.RESIZE, SWT.TITLE, SWT.CLOSE, SWT.MENU, SWT.MIN, SWT.BORDER,
				   SWT.CLIP_CHILDREN, SWT.CLIP_SIBLINGS, SWT.ON_TOP, SWT.FLAT, SWT.SMOOTH};
	Shell newShell;
	for (int i = 0; i < cases.length; i++) {
		newShell = new Shell(cases[i]);
		assertEquals(shell.getDisplay(), newShell.getDisplay());
		assertNotEquals(0, newShell.getStyle() & cases[i]);
		newShell.dispose();
	}
}

@Test
public void test_ConstructorLorg_eclipse_swt_widgets_Display() {
	Display display = shell.getDisplay();
	Shell newShell = new Shell(display);
	assertEquals(display, newShell.getDisplay());
	newShell.dispose();
}

@Test
public void test_ConstructorLorg_eclipse_swt_widgets_DisplayI() {
	int[] cases = {SWT.NO_TRIM, SWT.RESIZE, SWT.TITLE, SWT.CLOSE, SWT.MENU, SWT.MIN, SWT.BORDER,
				   SWT.CLIP_CHILDREN, SWT.CLIP_SIBLINGS, SWT.ON_TOP, SWT.FLAT, SWT.SMOOTH};
	Shell newShell;
	Display display = shell.getDisplay();
	for (int i = 0; i < cases.length; i++) {
		newShell = new Shell(display, cases[i]);
		assertEquals(shell.getDisplay(), newShell.getDisplay());
		newShell.dispose();
	}
}

@Test
public void test_ConstructorLorg_eclipse_swt_widgets_Shell() {
	Shell newShell = new Shell(shell);
	assertEquals(shell, newShell.getParent());
	newShell.dispose();
}

@Test
public void test_ConstructorLorg_eclipse_swt_widgets_ShellI() {
	/* this should test various combinations of STYLE bits, for now just test individual bits */
	int[] cases = {SWT.NO_TRIM, SWT.RESIZE, SWT.TITLE, SWT.CLOSE, SWT.MENU, SWT.MIN, SWT.BORDER,
				   SWT.CLIP_CHILDREN, SWT.CLIP_SIBLINGS, SWT.ON_TOP, SWT.FLAT, SWT.SMOOTH};
	Shell newShell;
	for (int i = 0; i < cases.length; i++) {
		newShell = new Shell(shell, cases[i]);
		assertEquals(shell, newShell.getParent());
		newShell.dispose();
	}
}

@Test
public void test_addShellListenerLorg_eclipse_swt_events_ShellListener() {
	listenerCalled = false;
	ShellListener listener = new ShellListener() {
		@Override
		public void shellActivated(ShellEvent e) {
			listenerCalled = true;
		}
		@Override
		public void shellClosed(ShellEvent e) {
		}
		@Override
		public void shellDeactivated(ShellEvent e) {
		}
		@Override
		public void shellDeiconified(ShellEvent e) {
		}
		@Override
		public void shellIconified(ShellEvent e) {
		}
	};
	assertThrows(IllegalArgumentException.class, () -> shell.addShellListener(null));
	shell.addShellListener(listener);
	shell.forceActive();
	/* can't assume listener is synchronously called when forceActive returned */
	/* assertTrue(":a:", listenerCalled == true); */

	listenerCalled = false;
	shell.removeShellListener(listener);
	shell.forceActive();
	/* can't assume listener is synchronously called when forceActive returned */
	/* assertTrue(":b:", listenerCalled == false); */
	assertThrows(IllegalArgumentException.class, () -> shell.removeShellListener(null));
}

@Test
public void test_addShellListenerShellActivatedAdapterLorg_eclipse_swt_events_ShellListener() {
	ShellListener listener = ShellListener.shellActivatedAdapter(_ -> eventOccurred = true);
	shell.addShellListener(listener);
	eventOccurred = false;

	shell.notifyListeners(SWT.Activate, new Event());
	assertTrue(eventOccurred);

	eventOccurred = false;

	shell.notifyListeners(SWT.Deactivate, new Event());
	assertFalse(eventOccurred);

	eventOccurred = false;

	shell.notifyListeners(SWT.Deiconify, new Event());
	assertFalse(eventOccurred);

	eventOccurred = false;

	shell.notifyListeners(SWT.Iconify, new Event());
	assertFalse(eventOccurred);

	eventOccurred = false;

	shell.notifyListeners(SWT.Close, new Event());
	assertFalse(eventOccurred);

	shell.removeShellListener(listener);
	eventOccurred = false;

	shell.notifyListeners(SWT.Activate, new Event());
	assertFalse(eventOccurred);

	shell.notifyListeners(SWT.Deactivate, new Event());
	assertFalse(eventOccurred);

	shell.notifyListeners(SWT.Deiconify, new Event());
	assertFalse(eventOccurred);

	shell.notifyListeners(SWT.Iconify, new Event());
	assertFalse(eventOccurred);

	shell.notifyListeners(SWT.Close, new Event());
	assertFalse(eventOccurred);
}

@Test
public void test_addShellListenerShellDeactivatedAdapterLorg_eclipse_swt_events_ShellListener() {
	ShellListener listener = ShellListener.shellDeactivatedAdapter(_ -> eventOccurred = true);
	shell.addShellListener(listener);
	eventOccurred = false;

	shell.notifyListeners(SWT.Deactivate, new Event());
	assertTrue(eventOccurred);

	eventOccurred = false;

	shell.notifyListeners(SWT.Activate, new Event());
	assertFalse(eventOccurred);

	eventOccurred = false;

	shell.notifyListeners(SWT.Deiconify, new Event());
	assertFalse(eventOccurred);

	eventOccurred = false;

	shell.notifyListeners(SWT.Iconify, new Event());
	assertFalse(eventOccurred);

	eventOccurred = false;

	shell.notifyListeners(SWT.Close, new Event());
	assertFalse(eventOccurred);

	shell.removeShellListener(listener);
	eventOccurred = false;

	shell.notifyListeners(SWT.Activate, new Event());
	assertFalse(eventOccurred);

	shell.notifyListeners(SWT.Deactivate, new Event());
	assertFalse(eventOccurred);

	shell.notifyListeners(SWT.Deiconify, new Event());
	assertFalse(eventOccurred);

	shell.notifyListeners(SWT.Iconify, new Event());
	assertFalse(eventOccurred);

	shell.notifyListeners(SWT.Close, new Event());
	assertFalse(eventOccurred);
}

@Test
public void test_addShellListenerShellDeiconifiedAdapterLorg_eclipse_swt_events_ShellListener() {
	ShellListener listener = ShellListener.shellDeiconifiedAdapter(_ -> eventOccurred = true);
	shell.addShellListener(listener);
	eventOccurred = false;

	shell.notifyListeners(SWT.Deiconify, new Event());
	assertTrue(eventOccurred);

	eventOccurred = false;

	shell.notifyListeners(SWT.Deactivate, new Event());
	assertFalse(eventOccurred);

	eventOccurred = false;

	shell.notifyListeners(SWT.Activate, new Event());
	assertFalse(eventOccurred);

	eventOccurred = false;

	shell.notifyListeners(SWT.Iconify, new Event());
	assertFalse(eventOccurred);

	eventOccurred = false;

	shell.notifyListeners(SWT.Close, new Event());
	assertFalse(eventOccurred);

	shell.removeShellListener(listener);
	eventOccurred = false;

	shell.notifyListeners(SWT.Activate, new Event());
	assertFalse(eventOccurred);

	shell.notifyListeners(SWT.Deactivate, new Event());
	assertFalse(eventOccurred);

	shell.notifyListeners(SWT.Deiconify, new Event());
	assertFalse(eventOccurred);

	shell.notifyListeners(SWT.Iconify, new Event());
	assertFalse(eventOccurred);

	shell.notifyListeners(SWT.Close, new Event());
	assertFalse(eventOccurred);
}

@Test
public void test_addShellListenerShellIconifiedAdapterLorg_eclipse_swt_events_ShellListener() {
	ShellListener listener = ShellListener.shellIconifiedAdapter(_ -> eventOccurred = true);
	shell.addShellListener(listener);
	eventOccurred = false;

	shell.notifyListeners(SWT.Iconify, new Event());
	assertTrue(eventOccurred);

	eventOccurred = false;

	shell.notifyListeners(SWT.Deactivate, new Event());
	assertFalse(eventOccurred);

	eventOccurred = false;

	shell.notifyListeners(SWT.Deiconify, new Event());
	assertFalse(eventOccurred);

	eventOccurred = false;

	shell.notifyListeners(SWT.Activate, new Event());
	assertFalse(eventOccurred);

	eventOccurred = false;

	shell.notifyListeners(SWT.Close, new Event());
	assertFalse(eventOccurred);

	shell.removeShellListener(listener);
	eventOccurred = false;

	shell.notifyListeners(SWT.Activate, new Event());
	assertFalse(eventOccurred);

	shell.notifyListeners(SWT.Deactivate, new Event());
	assertFalse(eventOccurred);

	shell.notifyListeners(SWT.Deiconify, new Event());
	assertFalse(eventOccurred);

	shell.notifyListeners(SWT.Iconify, new Event());
	assertFalse(eventOccurred);

	shell.notifyListeners(SWT.Close, new Event());
	assertFalse(eventOccurred);
}

@Test
public void test_addShellListenerShellClosedAdapterLorg_eclipse_swt_events_ShellListener() {
	ShellListener listener = ShellListener.shellClosedAdapter(_ -> eventOccurred = true);
	shell.addShellListener(listener);
	eventOccurred = false;

	shell.notifyListeners(SWT.Close, new Event());
	assertTrue(eventOccurred);

	eventOccurred = false;

	shell.notifyListeners(SWT.Deactivate, new Event());
	assertFalse(eventOccurred);

	eventOccurred = false;

	shell.notifyListeners(SWT.Deiconify, new Event());
	assertFalse(eventOccurred);

	eventOccurred = false;

	shell.notifyListeners(SWT.Iconify, new Event());
	assertFalse(eventOccurred);

	eventOccurred = false;

	shell.notifyListeners(SWT.Activate, new Event());
	assertFalse(eventOccurred);

	shell.removeShellListener(listener);
	eventOccurred = false;

	shell.notifyListeners(SWT.Activate, new Event());
	assertFalse(eventOccurred);

	shell.notifyListeners(SWT.Deactivate, new Event());
	assertFalse(eventOccurred);

	shell.notifyListeners(SWT.Deiconify, new Event());
	assertFalse(eventOccurred);

	shell.notifyListeners(SWT.Iconify, new Event());
	assertFalse(eventOccurred);

	shell.notifyListeners(SWT.Close, new Event());
	assertFalse(eventOccurred);
}

@Test
public void test_close() {

	// bogus line that 'enabled' gpfs
	//	Shell newShell = new Shell();
	testShell.setBounds(20,30,200, 200);
	testShell.open();
	testShell.close();
	shell.setBounds(20,30,200, 200);
	shell.open();
}

@Test
public void test_dispose() {
	Shell newShell = new Shell();
	newShell.dispose();
}

@Test
public void test_forceActive() {
	shell.forceActive();
	/* can't assume listener is synchronously called when forceActive returned */
	/* assertTrue(":a:", shell.getDisplay().getActiveShell() == shell); */
}

@Test
public void test_getEnabled() {
	assertTrue(shell.getEnabled());
	shell.setEnabled(false);
	assertTrue(!shell.getEnabled());
	shell.setEnabled(true);
	assertTrue(shell.getEnabled());
}

@Test
public void test_getImeInputMode() {
	int mode = shell.getImeInputMode();
	assertTrue(mode >= 0);
}

@Override
@Test
public void test_getLocation() {
	assumeFalse(SwtTestUtil.isGTK4(), "setting the location of a shell is not supported on GTK4");
	shell.setLocation(10,15);
	assertEquals(10, shell.getLocation().x);
	assertEquals(15, shell.getLocation().y);
}

@Override
@Test
public void test_getShell() {
	assertEquals(shell, shell.getShell());
	Shell shell_1 = new Shell(shell);
	assertEquals(shell_1, shell_1.getShell());
	shell_1.dispose();
}

@Test
public void test_getShells() {
	int num = shell.getShells().length;
	assertEquals(1, num);
	Shell shell_1 = new Shell(shell);
	num = shell.getShells().length;
	assertEquals(2, num);
	shell_1.dispose();
	num = shell.getShells().length;
	assertEquals(1, num);
}

@Override
@Test
public void test_isEnabled() {
	assertTrue(shell.isEnabled());
	shell.setEnabled(false);
	assertTrue(!shell.isEnabled());
	if (SwtTestUtil.fCheckBogusTestCases)
		assertTrue(!testShell.isEnabled());
	shell.setEnabled(true);
	assertTrue(shell.isEnabled());
	assertTrue(testShell.isEnabled());
	testShell.setEnabled(false);
	assertTrue(!testShell.isEnabled());
	testShell.setEnabled(true);
	assertTrue(testShell.isEnabled());
}

@Test
public void test_open() {
	shell.open();
}

@Test
public void test_setActive() {
	// TODO Fix GTK and Cocoa failure.
	assumeFalse(SwtTestUtil.isGTK || SwtTestUtil.isCocoa, "known failure on GTK and Cocoa");
	/* Create shell2 and make it active. */
	Shell shell2 = new Shell();
	shell2.setText("Shell2");
	shell2.open();

	/* Test setActive for visible shell. */
	shell.setVisible(true);
	shell.setActive();
	assertTrue(shell.getDisplay().getActiveShell() == shell);

	/* Test setActive for visible dialog shell. */
	shell2.setActive();
	testShell.setBounds(shell.getBounds());
	testShell.setVisible(true);
	testShell.setActive();
	assertTrue(testShell.getDisplay().getActiveShell() == testShell);

	/* Test setActive for non-visible shell. */
	shell2.setActive();
	shell.setVisible(false);
	shell.setActive();
	shell2.setText("Shell2: Not active");
	assertTrue(shell.getDisplay().getActiveShell() != shell);

	/* Test setActive for non-visible dialog shell. */
	shell2.setActive();
	testShell.setVisible(false);
	testShell.setActive();
	shell2.setText("Shell2: Not active");
	assertTrue(testShell.getDisplay().getActiveShell() != testShell);

	shell2.dispose();
}

@Override
@Test
public void test_setEnabledZ() {
	// tested in getEnabled method
}

@Test
public void test_setEnabled_controlsKeepTakingFocus() {
	// Disabling the shell while one of its controls has the focus must not leave the
	// controls unable to take the focus once the shell is enabled again
	shell.setLayout(new FillLayout());
	Text text1 = new Text(shell, SWT.BORDER);
	Text text2 = new Text(shell, SWT.BORDER);
	shell.setSize(200, 100);
	SwtTestUtil.openShell(shell);
	assertTrue(text1.forceFocus());
	shell.setEnabled(false);
	shell.setEnabled(true);
	assertTrue(text2.forceFocus());
	assertTrue(text2.isFocusControl());
}

@Test
public void test_setImeInputModeI() {
	shell.setImeInputMode(SWT.NONE);
	assertEquals(SWT.NONE, shell.getImeInputMode());
}

@Override
@Test
public void test_setVisibleZ() {
	shell.setVisible(false);
	assertTrue(!shell.isVisible());
	shell.setVisible(true);
	assertTrue(shell.isVisible());
}


/* custom */
@Override
@Test
public void test_getParent () {
	// overriding Control.test_getParent
	assertNull(shell.getParent());
	assertEquals(shell, testShell.getParent());
}

@Test
public void test_getStyle() {
	// overriding Widget.test_getStyle
	assertTrue((testShell.getStyle () & SWT.MODELESS) == SWT.MODELESS);
	int[] cases = {SWT.MODELESS, SWT.PRIMARY_MODAL, SWT.APPLICATION_MODAL, SWT.SYSTEM_MODAL};
	for (int i = 0; i < cases.length; i++) {
		Shell testShell2 = new Shell(shell, cases[i]);
		assertTrue((testShell2.getStyle () & cases[i]) == cases[i]);
		testShell2.dispose();
	}
}

@Override
@Test
public void test_isVisible() {
	// overriding Control.test_isVisible
	testShell.setVisible(true);
	assertTrue(testShell.isVisible());
	shell.setVisible(true);
	assertTrue(shell.isVisible());

	testShell.setVisible(true);
	shell.setVisible(true);
	assertTrue(shell.isVisible());
	shell.setVisible(false);
	assertTrue(!shell.isVisible());
	if (SwtTestUtil.fCheckBogusTestCases)
		assertTrue(!testShell.isVisible());
}

@Override
@Test
public void test_setBoundsIIII() {
	// overridden from Control because Shells have a minimum size
}

@Override
@Test
public void test_setBoundsLorg_eclipse_swt_graphics_Rectangle() {
	// overridden from Control because Shells have a minimum size
//	/* windows */
//	/* note that there is a minimum size for a shell, this test will fail if p1.x < 112 or p1.y < 27 */
//	/* note that there is a maximum size for a shell, this test will fail if p1.x > 1292 or p1.y > 1036 */
//	if (SwtTestUtil.isWindows) {
//		Point p1 = new Point(112, 27);
//		Rectangle r1 = new Rectangle(20, 30, p1.x, p1.y);
//		Rectangle r2;
//		for (int i = 0; i < 11; i++) {
//			testShell.setBounds(r1);
//			r2 = testShell.getBounds();
//			assert("child shell iteration " + i + " set=" + r1 + " get=" + r2, r1.equals(r2));
//			r1.width += 100;
//			r1.height += 100;
//		}
//		r1 = new Rectangle(20, 30, p1.x, p1.y);
//		for (int i = 0; i < 11; i++) {
//			shell.setBounds(r1);
//			r2 = shell.getBounds();
//			assert("parent shell iteration " + i + " set=" + r1 + " get=" + r2, r1.equals(r2));
//			r1.width += 100;
//			r1.height += 100;
//		}
//	}
}

/**
 * Regression test for Bug 436841 - [GTK3] FocusOut/In and Activate/Deactivate
 * events when opening context menu. Only applicable on GTK x11.
 */
@Tag("gtk4-todo")
@Test
public void test_activateEventSend() throws InterruptedException {
	assumeTrue((SwtTestUtil.isGTK && SwtTestUtil.isX11()) || SwtTestUtil.isGTK4(),
			"Feature only works on GTK3 in x11 or GTK4 - https://bugs.eclipse.org/436841");

	AtomicBoolean activateCalled = new AtomicBoolean();
	AtomicBoolean deactivateCalled = new AtomicBoolean();
	AtomicBoolean focusInCalled = new AtomicBoolean();
	AtomicBoolean focusOutCalled = new AtomicBoolean();
	Shell testShell = new Shell(shell, SWT.SHELL_TRIM);
	testShell.addListener(SWT.Activate, _ -> {
		activateCalled.set(true);
	});
	testShell.addListener(SWT.FocusIn, _ -> {
		focusInCalled.set(true);
	});
	testShell.addListener(SWT.Deactivate, _ -> {
		deactivateCalled.set(true);
	});
	testShell.addListener(SWT.FocusOut, _ -> {
		focusOutCalled.set(true);
	});
	activateCalled.set(false);
	testShell.open();
	SwtTestUtil.processEvents(10000, () -> activateCalled.get() && focusInCalled.get());
	assertTrue(activateCalled.get());
	assertTrue(focusInCalled.get());
	int[] styles = { SWT.ON_TOP, SWT.APPLICATION_MODAL, SWT.PRIMARY_MODAL, SWT.SYSTEM_MODAL, SWT.NO_TRIM, SWT.BORDER,
			SWT.SHELL_TRIM };
	for (int style : styles) {
		deactivateCalled.set(false);
		focusOutCalled.set(false);
		Shell childShell = new Shell(testShell, style);
		childShell.open();
		SwtTestUtil.processEvents(10000, () -> deactivateCalled.get() && focusOutCalled.get());
		assertTrue(deactivateCalled.get());
		assertTrue(focusOutCalled.get());
		activateCalled.set(false);
		focusInCalled.set(false);
		childShell.dispose();
		SwtTestUtil.processEvents(10000, () -> activateCalled.get() && focusInCalled.get());
		assertTrue(activateCalled.get());
		assertTrue(focusInCalled.get());
	}
}

/**
 * Regression test for Bug 445900: [GTK] Shell#computeTrim(..) wrong for
 * first invisible shell (editor hovers jump when enriched).
 *
 * Disabled on Wayland as there is no absolute positioning.
 */
@Tag("gtk4-todo")
@Test
public void test_setBounds() throws Exception {
	assumeTrue(SwtTestUtil.isX11(), "regression test for GTK on X11, Wayland has no absolute positioning");
	Rectangle bounds = new Rectangle(100, 200, 200, 200);
	Rectangle bounds2 = new Rectangle(150, 250, 250, 250);

	StringBuilder log = new StringBuilder();
	int[] styles = { SWT.NO_TRIM, SWT.BORDER, SWT.RESIZE, SWT.TITLE | SWT.BORDER, SWT.TITLE | SWT.RESIZE, SWT.TITLE };
	for (int i = 0; i < styles.length; i++) {
		Shell testShell = new Shell(shell, styles[i]);
		try {
			testShell.setBounds(bounds);
			logUnlessEquals(log, i + ".1: style 0x" + Integer.toHexString(styles[i]), bounds, testShell.getBounds());

			testShell.open();
			logUnlessEquals(IS_GTK_BUG_445900 ? System.out : log, i + ".2: style 0x" + Integer.toHexString(styles[i]), bounds, testShell.getBounds());

			testShell.setBounds(bounds);
			logUnlessEquals(log, i + ".3: style 0x" + Integer.toHexString(styles[i]), bounds, testShell.getBounds());

			testShell.setBounds(bounds2);
			logUnlessEquals(log, i + ".4: style 0x" + Integer.toHexString(styles[i]), bounds2, testShell.getBounds());
		} finally {
			testShell.dispose();
		}
	}
	if (log.length() > 0) {
		fail(log.toString());
	}
}

private void logUnlessEquals(Appendable log, String message, Rectangle expected, Rectangle actual) throws IOException {
	if (!expected.equals(actual)) {
			log.append(message).append("; expected: ").append(expected.toString())
					.append(", but was: ").append(actual.toString()).append("\n");
	}
}

@Test
public void a_test_setRegion() {
	Region region = new Region();
	region.add(new Rectangle(10, 20, 100, 200));
	// test shell without style SWT.NO_TRIM
	assertNull(shell.getRegion());
	shell.setRegion(region);
	assertNull(shell.getRegion());
	shell.setRegion(null);
	assertNull(shell.getRegion());
	// test shell with style SWT.NO_TRIM
	Display display = shell.getDisplay();
	Shell shell2 = new Shell(display, SWT.NO_TRIM);
	assertNull(shell2.getRegion());
	shell2.setRegion(region);
	assertEquals(region, shell2.getRegion());
	region.dispose();
	assertTrue(shell2.getRegion().isDisposed());
	shell2.setRegion(null);
	assertNull(shell2.getRegion());
	shell2.dispose();
}
@Override
@Test
public void test_setSizeII() {
	/* windows */
	/* note that there is a minimum size for a shell, this test will fail if p1.x < 112 or p1.y < 27 */
	/* note that there is a maximum size for a shell, this test will fail if p1.x > 1292 or p1.y > 1036 */
	if (SwtTestUtil.isWindows) {
		Point newSize = new Point(112, 27);
		for (int i = 0; i < 10; i++) {
			testShell.setSize(newSize.x, newSize.y);
			assertEquals(newSize, testShell.getSize());
			newSize.x += 100;
			newSize.y += 100;
		}
		newSize = new Point(1292, 1036);
		for (int i = 0; i < 10; i++) {
			testShell.setSize(newSize.x, newSize.y);
			assertEquals(newSize, testShell.getSize());
			newSize.x -= 100;
			newSize.y -= 100;
		}
	}

}

@Test
public void test_setSizeCustomResize() {
	/*
	 * Bug 319612: test the case where Shells with SWT.RESIZE and SWT.ON_TOP
	 * were shrinking in size. Only applicable to GTK.
	 */
	if (SwtTestUtil.isGTK) {
		Shell testShell = new Shell (shell, SWT.RESIZE | SWT.ON_TOP);
		Point size = new Point (200, 200);
		testShell.setSize(size);
		testShell.open();
		assertEquals(size, testShell.getSize());
		testShell.dispose();
	}
}

@Override
@Test
public void test_setSizeLorg_eclipse_swt_graphics_Point() {
	/* windows */
	/* note that there is a minimum size for a shell, this test will fail if p1.x < 112 or p1.y < 27 */
	/* note that there is a maximum size for a shell, this test will fail if p1.x > 1292 or p1.y > 1036 */
	if (SwtTestUtil.isWindows) {
		Point newSize = new Point(112, 27);
		for (int i = 0; i < 10; i++) {
			testShell.setSize(newSize);
			assertShellProperlySized(testShell, newSize);
			newSize.x += 100;
			newSize.y += 100;
		}
		newSize = new Point(1292, 1036);
		for (int i = 0; i < 10; i++) {
			testShell.setSize(newSize);
			assertShellProperlySized(testShell, newSize);
			newSize.x -= 100;
			newSize.y -= 100;
		}
	}
}

// See https://github.com/eclipse-platform/eclipse.platform.swt/issues/3597
@Test
public void test_setSize_ownedShellNotConstrainedByOwnerBounds() throws InterruptedException {
	shell.setSize(500, 500);
	shell.open();

	int ownerHeight = shell.getSize().y;
	int ownerWidth = shell.getSize().x;
	testShell.open();

	// Make shell vertically exceed parent shell bounds
	int requestedHeight = 100;
	testShell.setLocation(0, ownerHeight - requestedHeight + 1);
	testShell.setSize(200, requestedHeight);
	SwtTestUtil.processEvents(10000, () -> testShell.getSize().y == requestedHeight);
	assertEquals(requestedHeight, testShell.getSize().y,
			"Owned Shell height must not be constrained by owner Shell bounds");

	// Make shell horizontally exceed parent shell bounds
	int requestedWidth = 100;
	testShell.setLocation(ownerWidth - requestedWidth + 1, 0);
	testShell.setSize(requestedWidth, 200);
	SwtTestUtil.processEvents(10000, () -> testShell.getSize().x == requestedWidth);
	assertEquals(requestedWidth, testShell.getSize().x,
			"Owned Shell width must not be constrained by owner Shell bounds");
}

private void assertShellProperlySized(Shell shell, Point expectedSize) {
	int tolerance = shell.getZoom() != 100 ? 1 : 0;
	Point actualSize = shell.getSize();
	assertTrue(
			Math.abs(expectedSize.x - actualSize.x) <= tolerance
					&& Math.abs(expectedSize.y - actualSize.y) <= tolerance,
			"Shell is not sized correctly" //
					+ " (expected size: " + expectedSize + " ± " + tolerance //
					+ ", actual size: " + actualSize + ")");
}

Shell testShell;

private void createShell() {
	tearDown();
	shell = new Shell();
	testShell = new Shell(shell, SWT.DIALOG_TRIM | SWT.MIN);
	testShell.setSize(100,300);
	testShell.setText("Shell");
	testShell.setLayout(new FillLayout());
	setWidget(testShell);

}

@Test
public void test_consistency_Open() {
	if (SwtTestUtil.fTestConsistency) {
		createShell();
		final Display display = shell.getDisplay();
		List<String> events = new ArrayList<>();
		String[] temp = hookExpectedEvents(testShell, getTestName(), events);
		shell.pack();
		shell.open();
		testShell.pack();
		testShell.open();
		new Thread() {
			@Override
			public void run() {
				display.asyncExec(new Thread() {
					@Override
					public void run() {
						shell.dispose();
					}
				});
		}}.start();

		while(!shell.isDisposed()) {
			if(!display.readAndDispatch()) display.sleep();
		}
		setUp();
		String[] results = events.toArray(new String[events.size()]);
		assertArrayEquals(temp, results);
	}
}

@Test
public void test_consistency_Iconify() {
	createShell();
	consistencyEvent(1, 0, 0, 0, ConsistencyUtility.SHELL_ICONIFY, null, false);
}

@Test
public void test_consistency_Close() {
	createShell();
	consistencyPrePackShell();
	consistencyEvent(0, SWT.ALT, 0, SWT.F4, ConsistencyUtility.DOUBLE_KEY_PRESS);
	createShell();
}

@Test
public void test_consistency_Dispose() {
	createShell();

	final Button button = new Button(testShell, SWT.PUSH);
	button.setText("dispose");
	button.addSelectionListener( new SelectionAdapter() {
		@Override
		public void widgetSelected(SelectionEvent se) {
			button.dispose();
			testShell.dispose();
		}
	});
	List<String> events = new ArrayList<>();
	consistencyPrePackShell(testShell);
	Point pt = button.getLocation();
	consistencyEvent(pt.x, pt.y, 1, 0, ConsistencyUtility.MOUSE_CLICK, events);
	createShell();
}

@Test
public void test_setAlpha() {
	createShell();
	testShell.setAlpha(128);
	int alpha = testShell.getAlpha();
	if (SwtTestUtil.isGTK && alpha == 255) {
		System.out.println("Test_org_eclipse_swt_widgets_Shell.test_setAlpha(): expected 128, but was 255. "
				+ "Probably missing window manager functionality, see bug 498208.");
	} else {
		assertEquals(128, alpha);
	}
	testShell.setAlpha(255);
	assertEquals(255, testShell.getAlpha());
}

@Test // see bug#520488
public void test_childDisposesParent () {
	createShell();
	Shell root = new Shell(testShell, SWT.SHELL_TRIM);
	Shell child = new Shell(root, SWT.SHELL_TRIM);
	child.addListener(SWT.Dispose, _ -> root.dispose());
	root.dispose();
}

@Test
public void test_bug558652_scrollBarNPE() {
	createShell();
	int[] styles = new int[] { SWT.NONE, SWT.DIALOG_TRIM, SWT.SHELL_TRIM };
	for (int style : styles) {
		Shell shell = new Shell(testShell, style);
		assertNull(shell.getVerticalBar());
		assertNull(shell.getHorizontalBar());
		shell.dispose();
		shell = new Shell(testShell, style | SWT.V_SCROLL);
		assertNotNull(shell.getVerticalBar());
		assertNull(shell.getHorizontalBar());
		shell.dispose();
		shell = new Shell(testShell, style | SWT.H_SCROLL);
		assertNull(shell.getVerticalBar());
		assertNotNull(shell.getHorizontalBar());
		shell.dispose();
		shell = new Shell(testShell, style | SWT.V_SCROLL | SWT.H_SCROLL);
		assertNotNull(shell.getVerticalBar());
		assertNotNull(shell.getHorizontalBar());
		shell.dispose();
	}
}

@Tag("gtk4-todo")
@Test
public void test_Issue450_NoShellActivateOnSetFocus() {
	final String key = "org.eclipse.swt.internal.activateShellOnForceFocus";
	final String prevKey = System.getProperty(key, null);
	System.setProperty(key, "false");
	try {
		Display display = shell.getDisplay();

		// First shell
		final Shell shell1 = new Shell(shell);
		shell1.setText("shell1");
		shell1.setLayout(new GridLayout()); // without layout the text controls will have zero size
		final Text text11 = new Text(shell1, SWT.BORDER | SWT.SINGLE);
		final Text text12 = new Text(shell1, SWT.BORDER | SWT.SINGLE);

		// Second shell
		final Shell shell2 = new Shell(shell);
		shell2.setText("shell2");
		shell2.setLayout(new GridLayout()); // without layout the text controls will have zero size
		final Text text21 = new Text(shell2, SWT.BORDER | SWT.SINGLE);
		final Text text22 = new Text(shell2, SWT.BORDER | SWT.SINGLE);

		// System.out.println("open 1st shell");
		SwtTestUtil.waitShellActivate(shell1::open, shell1);
		assertSame(display.getActiveShell(), shell1);
		assertTrue(text11.isFocusControl());

		// System.out.println("open 2nd shell");
		SwtTestUtil.waitShellActivate(shell2::open, shell2);
		assertSame(display.getActiveShell(), shell2);
		assertTrue(text21.isFocusControl());

		// System.out.println("setting focus to 2nd text field in 1st (unactivated) shell");
		text12.setFocus();
		assertSame(display.getActiveShell(), shell2);

		// System.out.println("activating 1st shell");
		// Fails here for Linux (21.04+ or Manjaro starting ~July 2023)? Check Bug 575712
		// workaround: set env-var GDK_BACKEND=x11
		SwtTestUtil.waitShellActivate(shell1::setActive, shell1);
		assertSame(display.getActiveShell(), shell1);
		assertTrue(text12.isFocusControl());

		// System.out.println("disposing 1st shell");
		SwtTestUtil.waitShellActivate(
			() -> {
				shell1.dispose();
				// on macOS, disposing a Shell sometimes doesn't activate the other Shell.
				// Not reproducible on my machine. Not reproducible on GitHub builder.
				// Only seems to occur on Eclipse builder, not sure what's different there.
				// Anyways, this is out of scope of this test, so just ask to activate.
				if (SwtTestUtil.isCocoa) shell2.forceActive();
			},
			shell2
		);
		assertSame(display.getActiveShell(), shell2);
		assertTrue(text21.isFocusControl());

		// System.out.println("setting the focus to the 2nd text field");
		text22.setFocus();
		assertSame(display.getActiveShell(), shell2);
		assertTrue(text22.isFocusControl());

		// System.out.println("disposing the 2nd shell, too");
		shell2.dispose();
	}
	finally {
		if (prevKey != null) {
			System.setProperty(key, prevKey);
		}
		else {
			System.getProperties().remove(key);
		}
	}
}

/**
 * A control that got the focus programmatically while its shell was active must
 * not get the focus back when the shell is activated the next time, if the
 * user has moved the focus to another control in the meantime.
 */
@Test
@DisabledIfEnvironmentVariable(named = JENKINS_DETECT_ENV_VAR, matches = JENKINS_DETECT_REGEX, disabledReason = "Display.post tests don't run reliably on Jenkins - see https://github.com/eclipse-platform/eclipse.platform.swt/issues/2571")
@Tag("gtk4-todo")
@Tag("gtk3-wayland-todo")
public void test_Issue3963_FocusSetByUserIsKeptOnShellActivate() throws InterruptedException {
	Display display = shell.getDisplay();

	// First shell
	final Shell shell1 = new Shell(shell);
	shell1.setText("shell1");
	shell1.setLayout(new GridLayout()); // without layout the text controls will have zero size
	final Text text11 = new Text(shell1, SWT.BORDER | SWT.SINGLE);
	final Text text12 = new Text(shell1, SWT.BORDER | SWT.SINGLE);

	// Second shell
	final Shell shell2 = new Shell(shell);
	shell2.setText("shell2");
	shell2.setLayout(new GridLayout());
	new Text(shell2, SWT.BORDER | SWT.SINGLE);

	try {
		SwtTestUtil.waitShellActivate(shell1::open, shell1);
		assertSame(display.getActiveShell(), shell1);

		// the application sets the focus while the shell is active
		assertTrue(text12.setFocus());
		assertTrue(text12.isFocusControl());

		// the user moves the focus with a mouse click
		Point size = text11.getSize();
		Point location = text11.toDisplay(size.x / 2, size.y / 2);
		Event event = new Event();
		event.type = SWT.MouseMove;
		event.x = location.x;
		event.y = location.y;
		assumeTrue(display.post(event), "Display.post is not available");
		// the button events are posted at the cursor location, so let the cursor arrive first
		SwtTestUtil.processEvents(3000, () -> location.equals(display.getCursorLocation()));
		event = new Event();
		event.type = SWT.MouseDown;
		event.button = 1;
		assumeTrue(display.post(event), "Display.post is not available");
		event = new Event();
		event.type = SWT.MouseUp;
		event.button = 1;
		assumeTrue(display.post(event), "Display.post is not available");
		SwtTestUtil.processEvents(3000, text11::isFocusControl);
		assumeTrue(text11.isFocusControl(), "The posted mouse click did not arrive");

		// deactivate the shell and activate it again
		SwtTestUtil.waitShellActivate(shell2::open, shell2);
		assertSame(display.getActiveShell(), shell2);
		SwtTestUtil.waitShellActivate(shell1::setActive, shell1);
		assertSame(display.getActiveShell(), shell1);

		assertTrue(text11.isFocusControl(), "The focus went back to the control that had been focused programmatically");
	} finally {
		shell2.dispose();
		shell1.dispose();
	}
}

/**
 * Opening a shell that is already open and active must not move the focus away
 * from the control that was focused programmatically.
 */
@Test
@Tag("gtk4-wayland-todo")
public void test_Issue3963_FocusIsKeptWhenOpenIsCalledAgain() {
	shell.setLayout(new GridLayout()); // without layout the text controls will have zero size
	new Text(shell, SWT.BORDER | SWT.SINGLE);
	final Text text2 = new Text(shell, SWT.BORDER | SWT.SINGLE);

	SwtTestUtil.waitShellActivate(shell::open, shell);
	assertTrue(text2.setFocus());
	assertTrue(text2.isFocusControl());

	shell.open();
	SwtTestUtil.processEvents();
	assertTrue(text2.isFocusControl(), "The focus was moved to another control");
}

@Test
public void test_onTopChildShellDisposedInFocusOut() throws InterruptedException {
	shell.setLayout(new FillLayout());
	Text text = new Text(shell, SWT.BORDER);
	shell.open();
	SwtTestUtil.processEvents();

	Shell popup = new Shell(shell, SWT.ON_TOP | SWT.TOOL);
	popup.setLayout(new FillLayout());
	Text popupText = new Text(popup, SWT.BORDER);
	popup.setSize(100, 100);
	// Close when the focus leaves, as popups do
	popupText.addListener(SWT.FocusOut, _ -> popup.dispose());
	popup.open();
	popupText.forceFocus();
	SwtTestUtil.processEvents();

	text.forceFocus();
	SwtTestUtil.processEvents(1000, popup::isDisposed);
	assertTrue(popup.isDisposed());
}

@Test
public void test_onTopShellWithOnTopParentAndGrandparent() {
	Shell level1 = new Shell(shell, SWT.ON_TOP);
	Shell level2 = new Shell(level1, SWT.ON_TOP);
	Shell level3 = new Shell(level2, SWT.ON_TOP);
	assertSame(level2, level3.getParent());
}

@Test
@Override
public void test_setLocationLorg_eclipse_swt_graphics_Point() {
	assumeFalse(SwtTestUtil.isGTK4(), "setting the location of a shell is not supported on GTK4");
	super.test_setLocationLorg_eclipse_swt_graphics_Point();
}

@Test
@Override
public void test_setLocationII() {
	assumeFalse(SwtTestUtil.isGTK4(), "setting the location of a shell is not supported on GTK4");
	super.test_setLocationII();
}

@Test
public void test_onTopChildShellDeactivatedByFocusInParent() throws InterruptedException {
	assumeTrue(SwtTestUtil.isGTK4(), "an ON_TOP child shell is a GtkPopover only on GTK4");
	Display display = shell.getDisplay();
	shell.setLayout(new FillLayout());
	Text text = new Text(shell, SWT.BORDER);
	shell.open();
	SwtTestUtil.processEvents();

	Shell popup = new Shell(shell, SWT.ON_TOP | SWT.TOOL);
	popup.setLayout(new FillLayout());
	new Text(popup, SWT.BORDER);
	popup.setSize(100, 100);
	AtomicInteger deactivated = new AtomicInteger();
	// Close on deactivation, as popups do
	popup.addListener(SWT.Deactivate, _ -> {
		deactivated.incrementAndGet();
		popup.dispose();
	});
	SwtTestUtil.waitShellActivate(popup::open, popup);
	assertSame(popup, display.getActiveShell());

	text.forceFocus();
	SwtTestUtil.processEvents(1000, popup::isDisposed);
	assertEquals(1, deactivated.get());
	assertTrue(popup.isDisposed());
	assertTrue(text.isFocusControl());
}

@Test
public void test_degenerateSizeDoesNotExpandShell() {
	// A bordered popup asked for a height of 0 used to be allocated -1, which GTK rejects,
	// so it fell back to its natural size with its content never laid out. See issue 3539.
	// GTK4 backs these shells with a GtkPopover, which never went through that box maths
	// and enforces a minimum height of its own.
	assumeTrue(SwtTestUtil.isGTK && !SwtTestUtil.isGTK4());
	Shell popup = new Shell(shell, SWT.TOOL | SWT.ON_TOP);
	popup.setLayout(new FillLayout());
	Button child = new Button(popup, SWT.PUSH);
	child.setText("some content that is clearly taller than two pixels");
	popup.setSize(228, 0);
	popup.setVisible(true);
	SwtTestUtil.processEvents();
	Rectangle clientArea = popup.getClientArea();
	popup.dispose();
	assertTrue(clientArea.height >= 0, "negative client area: " + clientArea);
	assertTrue(clientArea.height <= 2, "shell expanded to its natural size: " + clientArea);
}

private Shell openSizedShell(int width, int height) throws InterruptedException {
	Shell sized = new Shell(shell.getDisplay(), SWT.SHELL_TRIM);
	boolean opened = false;
	try {
		sized.setSize(width, height);
		sized.open();
		assertEventuallySize(sized, width, height);
		opened = true;
	} finally {
		if (!opened) {
			sized.dispose();
		}
	}
	return sized;
}

private static void assertEventuallySize(Shell sized, int width, int height) throws InterruptedException {
	Point expected = new Point(width, height);
	SwtTestUtil.processEvents();
	SwtTestUtil.processEvents(10000, () -> sized.getSize().equals(expected));
	assertEquals(expected, sized.getSize());
}

@Test
public void test_open_keepsRequestedSize() throws InterruptedException {
	openSizedShell(400, 300).dispose();
}

@Test
public void test_setMinimumSizeII_getMinimumSize() {
	Shell sized = new Shell(shell.getDisplay(), SWT.SHELL_TRIM);
	try {
		sized.setMinimumSize(300, 200);
		assertEquals(new Point(300, 200), sized.getMinimumSize());
		sized.setMinimumSize(new Point(250, 150));
		assertEquals(new Point(250, 150), sized.getMinimumSize());
	} finally {
		sized.dispose();
	}
}

@Test
public void test_setMinimumSizeLorg_eclipse_swt_graphics_Point_null() {
	assertThrows(IllegalArgumentException.class, () -> testShell.setMinimumSize(null));
}

@Test
public void test_setMaximumSizeLorg_eclipse_swt_graphics_Point_null() {
	assertThrows(IllegalArgumentException.class, () -> testShell.setMaximumSize(null));
}

@Test
public void test_setMinimumSizeII_clampedToTrim() {
	assumeFalse(SwtTestUtil.isCocoa, "Cocoa does not clamp the minimum size to the trim");
	Shell sized = new Shell(shell.getDisplay(), SWT.SHELL_TRIM);
	try {
		sized.setMinimumSize(0, 0);
		Point trimmed = sized.getMinimumSize();
		assertTrue(trimmed.x > 0 && trimmed.y > 0, "minimum size not clamped to the trim: " + trimmed);
		if (SwtTestUtil.isGTK) {
			Rectangle trim = sized.computeTrim(0, 0, 0, 0);
			assertTrue(trimmed.x >= trim.width && trimmed.y >= trim.height, "minimum size " + trimmed + " smaller than the trim " + trim);
		}
		sized.setMinimumSize(1, 1);
		assertEquals(trimmed, sized.getMinimumSize());
	} finally {
		sized.dispose();
	}
}

@Test
public void test_setMaximumSizeII_getMaximumSize() {
	assumeFalse(SwtTestUtil.isGTK4(), "GTK4 has no maximum window size");
	Shell sized = new Shell(shell.getDisplay(), SWT.SHELL_TRIM);
	try {
		sized.setMaximumSize(700, 600);
		assertEquals(new Point(700, 600), sized.getMaximumSize());
		sized.setMaximumSize(new Point(650, 550));
		assertEquals(new Point(650, 550), sized.getMaximumSize());
	} finally {
		sized.dispose();
	}
}

@Test
public void test_setMinimumSizeII_setSizeBelowMinimumIsClamped() throws InterruptedException {
	Shell sized = openSizedShell(400, 300);
	try {
		sized.setMinimumSize(300, 250);
		sized.setSize(100, 100);
		assertEventuallySize(sized, 300, 250);
		sized.setSize(350, 280);
		assertEventuallySize(sized, 350, 280);
		sized.setBounds(10, 10, 120, 90);
		assertEventuallySize(sized, 300, 250);
	} finally {
		sized.dispose();
	}
}

@Test
public void test_setMaximumSizeII_setSizeAboveMaximumIsClamped() throws InterruptedException {
	assumeTrue(SwtTestUtil.isGTK && !SwtTestUtil.isGTK4(), "clamping a programmatic resize to the maximum size is only covered on GTK3");
	Shell sized = openSizedShell(400, 300);
	try {
		sized.setMaximumSize(500, 400);
		sized.setSize(800, 600);
		assertEventuallySize(sized, 500, 400);
		sized.setSize(450, 350);
		assertEventuallySize(sized, 450, 350);
		sized.setBounds(10, 10, 700, 550);
		assertEventuallySize(sized, 500, 400);
	} finally {
		sized.dispose();
	}
}

@Test
public void test_setMinimumSizeII_growsOpenShell() throws InterruptedException {
	Shell sized = openSizedShell(300, 200);
	try {
		sized.setMinimumSize(450, 350);
		assertEventuallySize(sized, 450, 350);
	} finally {
		sized.dispose();
	}
}

@Test
public void test_setMaximumSizeII_shrinksOpenShell() throws InterruptedException {
	assumeFalse(SwtTestUtil.isGTK4(), "GTK4 has no maximum window size");
	Shell sized = openSizedShell(600, 500);
	try {
		sized.setMaximumSize(400, 300);
		assertEventuallySize(sized, 400, 300);
	} finally {
		sized.dispose();
	}
}

@Test
public void test_setMinimumSizeII_resetAllowsSmallerSize() throws InterruptedException {
	Shell sized = openSizedShell(400, 300);
	try {
		sized.setMinimumSize(350, 250);
		sized.setSize(100, 100);
		assertEventuallySize(sized, 350, 250);
		sized.setMinimumSize(0, 0);
		sized.setSize(200, 150);
		assertEventuallySize(sized, 200, 150);
	} finally {
		sized.dispose();
	}
}

@Test
public void test_setMaximumSizeII_resetAllowsLargerSize() throws InterruptedException {
	assumeTrue(SwtTestUtil.isGTK && !SwtTestUtil.isGTK4(), "resetting the maximum size with 0 is only covered on GTK3");
	Shell sized = openSizedShell(400, 300);
	try {
		sized.setMaximumSize(450, 350);
		sized.setSize(600, 500);
		assertEventuallySize(sized, 450, 350);
		sized.setMaximumSize(0, 0);
		sized.setSize(600, 500);
		assertEventuallySize(sized, 600, 500);
	} finally {
		sized.dispose();
	}
}

@Test
public void test_setMinimumSizeII_setMaximumSizeII_bothHold() throws InterruptedException {
	assumeTrue(SwtTestUtil.isGTK && !SwtTestUtil.isGTK4(), "clamping a programmatic resize to the maximum size is only covered on GTK3");
	Shell sized = openSizedShell(400, 300);
	try {
		sized.setMinimumSize(300, 250);
		sized.setMaximumSize(500, 400);
		sized.setSize(100, 100);
		assertEventuallySize(sized, 300, 250);
		sized.setSize(800, 600);
		assertEventuallySize(sized, 500, 400);
		sized.setSize(400, 300);
		assertEventuallySize(sized, 400, 300);
	} finally {
		sized.dispose();
	}
}

@Test
public void test_print_drawsShellBackground() {
	assumeTrue(SwtTestUtil.isCocoa, "the shell background is checked on Cocoa");
	Shell printed = new Shell(shell.getDisplay(), SWT.NO_TRIM);
	Image image = new Image(printed.getDisplay(), 300, 200);
	try {
		printed.setBackground(printed.getDisplay().getSystemColor(SWT.COLOR_WHITE));
		printed.setBounds(0, 0, 300, 200);
		Composite child = new Composite(printed, SWT.NONE);
		child.setBackground(printed.getDisplay().getSystemColor(SWT.COLOR_RED));
		child.setBounds(10, 10, 30, 30);
		printed.open();
		SwtTestUtil.processEvents();
		GC gc = new GC(image);
		gc.setBackground(new Color(255, 0, 255));
		gc.fillRectangle(0, 0, 300, 200);
		assertTrue(printed.print(gc));
		gc.dispose();
		ImageData data = image.getImageData();
		assertEquals(new RGB(255, 255, 255), data.palette.getRGB(data.getPixel(150, 100)), "shell background");
		assertEquals(new RGB(255, 0, 0), data.palette.getRGB(data.getPixel(20, 20)), "child");
	} finally {
		image.dispose();
		printed.dispose();
	}
}

/** Opens the shell and waits until its monitor is known, which Wayland only reports after the map. */
private void openOnSettledMonitor() throws InterruptedException {
	shell.open();
	SwtTestUtil.processEvents();
	if (SwtTestUtil.isWayland() && shell.getDisplay().getMonitors().length > 1) {
		SwtTestUtil.processEvents(500, null);
	}
}

@Test
public void test_toDisplayIsOnTheShellsMonitor() throws InterruptedException {
	// Display coordinates and Monitor geometry have to share one coordinate space, otherwise
	// callers that clip a location against a monitor discard it. See issue 3539.
	// GTK4 has no root coordinates yet, so toDisplay() is still shell relative there.
	assumeTrue(SwtTestUtil.isGTK && !SwtTestUtil.isGTK4());
	shell.setSize(300, 200);
	openOnSettledMonitor();
	Rectangle monitor = shell.getMonitor().getBounds();
	Point origin = shell.toDisplay(0, 0);
	assertTrue(monitor.contains(origin), "toDisplay " + origin + " is outside monitor " + monitor);
}

@Test
public void test_popupLocationRoundTrip() throws InterruptedException {
	// JFace reuses one popup: position, show, hide, reposition. Every pass has to round-trip
	// and stay on the monitor of the parent, shown or hidden. See issue 3539.
	assumeTrue(SwtTestUtil.isGTK && !SwtTestUtil.isGTK4());
	shell.setSize(400, 300);
	openOnSettledMonitor();
	Rectangle monitor = shell.getMonitor().getBounds();
	Shell popup = new Shell(shell, SWT.TOOL | SWT.ON_TOP);
	popup.setSize(120, 80);
	try {
		for (int pass = 0; pass < 3; pass++) {
			Point location = shell.toDisplay(40 + pass * 10, 40 + pass * 10);
			popup.setLocation(location);
			popup.setVisible(true);
			SwtTestUtil.processEvents();
			assertEquals(location, popup.getLocation(), "pass " + pass);
			assertTrue(monitor.contains(popup.getLocation()), "pass " + pass + ": " + popup.getLocation() + " is outside monitor " + monitor);
			popup.setVisible(false);
			SwtTestUtil.processEvents();
			assertEquals(monitor, popup.getMonitor().getBounds(), "hidden popup, pass " + pass);
		}
	} finally {
		popup.dispose();
	}
}
}
