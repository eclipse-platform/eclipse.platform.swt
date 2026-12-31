/*******************************************************************************
 * Copyright (c) 2026 Eclipse Platform Contributors and others.
 *
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Eclipse Platform Contributors - initial API and implementation
 *******************************************************************************/
package org.eclipse.swt.snippets;

import java.io.*;
import java.nio.charset.*;

import org.eclipse.swt.*;
import org.eclipse.swt.custom.*;
import org.eclipse.swt.graphics.*;
import org.eclipse.swt.layout.*;
import org.eclipse.swt.widgets.*;

/**
 * CTabFolder example snippet: show SVG images on the minimize and maximize buttons
 * <p>
 * For a list of all SWT example snippets see
 * https://eclipse.dev/eclipse/swt/snippets/
 *
 * @see CTabFolder#setMaximizeImage(Image)
 * @see CTabFolder#setMinimizeImage(Image)
 * @see CTabFolder#setRestoreImage(Image)
 */
public class Snippet397 {

	private static final String MINIMIZE = """
			<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16">
			  <rect x="3" y="11" width="10" height="2" rx="1" fill="#1a73e8"/>
			</svg>""";
	private static final String MAXIMIZE = """
			<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16">
			  <rect x="3.5" y="3.5" width="9" height="9" rx="1.5" fill="none" stroke="#1a73e8"/>
			</svg>""";
	private static final String RESTORE = """
			<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16">
			  <rect x="5.5" y="2.5" width="8" height="8" rx="1.5" fill="none" stroke="#1a73e8"/>
			  <rect x="2.5" y="5.5" width="8" height="8" rx="1.5" fill="#ffffff" stroke="#1a73e8"/>
			</svg>""";

	public static void main(String[] args) {
		Display display = new Display();
		Shell shell = new Shell(display);
		shell.setText("Snippet 397");
		shell.setLayout(new FillLayout());

		Image minimize = svgImage(display, MINIMIZE);
		Image maximize = svgImage(display, MAXIMIZE);
		Image restore = svgImage(display, RESTORE);

		CTabFolder folder = new CTabFolder(shell, SWT.BORDER);
		folder.setMinimizeVisible(true);
		folder.setMaximizeVisible(true);
		folder.setMinimizeImage(minimize);
		folder.setMaximizeImage(maximize);
		folder.setRestoreImage(restore);
		for (int i = 0; i < 3; i++) {
			CTabItem item = new CTabItem(folder, SWT.CLOSE);
			item.setText("Item " + i);
			Text text = new Text(folder, SWT.MULTI);
			text.setText("Click the minimize and maximize buttons to see the restore image.");
			item.setControl(text);
		}
		folder.setSelection(0);
		folder.addCTabFolder2Listener(new CTabFolder2Adapter() {
			@Override
			public void minimize(CTabFolderEvent event) {
				folder.setMinimized(true);
			}

			@Override
			public void maximize(CTabFolderEvent event) {
				folder.setMaximized(true);
			}

			@Override
			public void restore(CTabFolderEvent event) {
				folder.setMinimized(false);
				folder.setMaximized(false);
			}
		});

		shell.setSize(400, 200);
		shell.open();
		while (!shell.isDisposed()) {
			if (!display.readAndDispatch()) {
				display.sleep();
			}
		}
		// the folder never disposes images set by the caller
		minimize.dispose();
		maximize.dispose();
		restore.dispose();
		display.dispose();
	}

	private static Image svgImage(Display display, String svg) {
		return new Image(display, new ByteArrayInputStream(svg.getBytes(StandardCharsets.UTF_8)));
	}
}
