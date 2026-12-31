/*******************************************************************************
 * Copyright (c) 2026 Josh Davis and others.
 *
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/
package org.eclipse.swt.tests.cocoa;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.function.Supplier;

import org.eclipse.swt.SWT;
import org.eclipse.swt.internal.cocoa.NSBox;
import org.eclipse.swt.internal.cocoa.NSControl;
import org.eclipse.swt.internal.cocoa.NSObject;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * A label and the control after it refer to each other for accessibility.
 * AppKit retains both, so the relation must not outlive the widgets.
 */
@SuppressWarnings("restriction")
public class Test_cocoa_LabelRelationLeak {

	private Shell shell;
	private Composite parent;

	@BeforeEach
	public void setUp() {
		shell = new Shell(Display.getDefault());
		parent = new Composite(shell, SWT.NONE);
	}

	@AfterEach
	public void tearDown() {
		shell.dispose();
	}

	@Test
	public void movedControlIsReleased() {
		assertReleased(() -> {
			new Canvas(parent, SWT.NONE);
			Canvas canvas = new Canvas(parent, SWT.NONE);
			canvas.moveAbove(null);
			NSObject view = canvas.view;
			view.retain();
			parent.dispose();
			return view;
		});
	}

	@Test
	public void controlAfterLabelIsReleasedWithParent() {
		assertReleased(() -> {
			new Label(parent, SWT.NONE);
			NSObject view = new Canvas(parent, SWT.NONE).view;
			view.retain();
			parent.dispose();
			return view;
		});
	}

	@Test
	public void labelIsReleasedWithParent() {
		assertReleased(() -> {
			NSObject cell = cell(new Label(parent, SWT.NONE));
			new Canvas(parent, SWT.NONE);
			cell.retain();
			parent.dispose();
			return cell;
		});
	}

	@Test
	public void controlIsReleasedBeforeItsLabel() {
		assertReleased(() -> {
			new Label(parent, SWT.NONE);
			Canvas canvas = new Canvas(parent, SWT.NONE);
			NSObject view = canvas.view;
			view.retain();
			canvas.dispose();
			return view;
		});
	}

	@Test
	public void labelIsReleasedBeforeItsControl() {
		assertReleased(() -> {
			Label label = new Label(parent, SWT.NONE);
			new Canvas(parent, SWT.NONE);
			NSObject cell = cell(label);
			cell.retain();
			label.dispose();
			return cell;
		});
	}

	@Test
	public void controlMovedAwayFromItsLabelIsReleased() {
		assertReleased(() -> {
			new Label(parent, SWT.NONE);
			Canvas canvas = new Canvas(parent, SWT.NONE);
			canvas.moveAbove(null);
			NSObject view = canvas.view;
			view.retain();
			canvas.dispose();
			return view;
		});
	}

	private static NSObject cell(Label label) {
		return new NSControl(((NSBox) label.view).contentView()).cell();
	}

	/**
	 * Runs the scenario, which returns an object that it has retained once,
	 * and expects nothing else to hold that object afterwards.
	 */
	private static void assertReleased(Supplier<NSObject> scenario) {
		NSObject object = scenario.get();
		// the event loop drains the autorelease pool
		Display display = Display.getDefault();
		while (display.readAndDispatch()) {
		}
		long count = object.retainCount();
		object.release();
		assertEquals(1, count, "references left to the native object");
	}
}
