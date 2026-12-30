/*******************************************************************************
 * Copyright (c) 2026 Pranav Kumar and others.
 *
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/
package org.eclipse.swt.tests.cocoa;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.Pattern;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.junit.jupiter.api.Test;

@SuppressWarnings("restriction")
public class Test_cocoa_GCNoWindow {

	@Test
	public void test_gcWithNullWindow() {
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		try {
			Label label = new Label(shell, SWT.NONE);
			label.view.removeFromSuperview(); // view.window() is now null
			Image image = new Image(display, 10, 10);
			Pattern pattern = new Pattern(display, image);
			GC gc = new GC(label);
			try {
				gc.setBackgroundPattern(pattern);
				gc.fillRectangle(0, 0, 10, 10);
			} finally {
				gc.dispose();
				pattern.dispose();
				image.dispose();
			}
		} finally {
			shell.dispose();
		}
	}
}
