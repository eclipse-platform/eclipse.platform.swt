/*******************************************************************************
 * Copyright (c) 2000, 2010 IBM Corporation and others.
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
package org.eclipse.swt.graphics;

import org.eclipse.swt.*;
import org.eclipse.swt.internal.cocoa.*;

/**
 * Instances of this class are descriptions of GCs in terms
 * of unallocated platform-specific data fields.
 * <p>
 * <b>IMPORTANT:</b> This class is <em>not</em> part of the public
 * API for SWT. It is marked public only so that it can be shared
 * within the packages provided by SWT. It is not available on all
 * platforms, and should never be called from application code.
 * </p>
 * 
 * @see <a href="https://eclipse.dev/eclipse/swt/">Sample code and further
 *      information</a>
 * @noreference This class is not intended to be referenced by clients
 */
public final class GCData {
	public Device device;
	public int style, state = -1;

	public double[] foreground, background;
	public Pattern foregroundPattern;
	public Pattern backgroundPattern;
	public Font font;
	public int alpha = 0xFF;
	public float lineWidth;
	public int lineStyle = SWT.LINE_SOLID;
	public int lineCap = SWT.CAP_FLAT;
	public int lineJoin = SWT.JOIN_MITER;
	public float lineDashesOffset;
	public float[] lineDashes;
	public float lineMiterLimit = 10;
	public boolean xorMode;
	public int antialias = SWT.DEFAULT;
	public int textAntialias = SWT.DEFAULT;
	public int fillRule = SWT.FILL_EVEN_ODD;
	public Image image;

	/** @noreference This field is not intended to be referenced by clients. */
	public NSTextStorage textStorage;
	/** @noreference This field is not intended to be referenced by clients. */
	public NSLayoutManager layoutManager;
	/** @noreference This field is not intended to be referenced by clients. */
	public NSTextContainer textContainer;
	/** @noreference This field is not intended to be referenced by clients. */
	public NSColor fg, bg;
	public double drawXOffset, drawYOffset;
	/** @noreference This field is not intended to be referenced by clients. */
	public NSRect paintRect;
	/** @noreference This field is not intended to be referenced by clients. */
	public NSBezierPath path;
	/** @noreference This field is not intended to be referenced by clients. */
	public NSAffineTransform transform, inverseTransform;
	/** @noreference This field is not intended to be referenced by clients. */
	public NSBezierPath clipPath, visiblePath;
	public long visibleRgn;
	/** @noreference This field is not intended to be referenced by clients. */
	public NSView view;
	/** @noreference This field is not intended to be referenced by clients. */
	public NSWindow window;
	/** @noreference This field is not intended to be referenced by clients. */
	public NSSize size;
	public Thread thread;
	/** @noreference This field is not intended to be referenced by clients. */
	public NSGraphicsContext flippedContext;
	public boolean restoreContext;
}
