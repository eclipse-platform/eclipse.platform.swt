/*******************************************************************************
 * Copyright (c) 2024 Yatta Solutions
 *
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Yatta Solutions - initial API and implementation
 *******************************************************************************/
package org.eclipse.swt.widgets;

import static org.eclipse.swt.internal.DPIUtil.setMonitorSpecificScaling;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.*;

import org.eclipse.swt.*;
import org.eclipse.swt.browser.*;
import org.eclipse.swt.graphics.*;
import org.eclipse.swt.internal.*;
import org.eclipse.swt.internal.win32.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

/**
 * Automated Tests for class org.eclipse.swt.widgets.Control for Windows
 * specific behavior
 *
 * @see org.eclipse.swt.widgets.Control
 */
@ExtendWith(PlatformSpecificExecutionExtension.class)
@ExtendWith(ResetMonitorSpecificScalingExtension.class)
class ControlWin32Tests {

	@Test
	public void testScaleFontCorrectlyInAutoScaleScenario() {
		setMonitorSpecificScaling(true);
		Display display = Display.getDefault();

		assertTrue(display.isRescalingAtRuntime(), "Autoscale property is not set to true");
		int scalingFactor = 2;
		FontComparison fontComparison = updateFont(scalingFactor);
		assertEquals(fontComparison.originalFontHeight * scalingFactor, fontComparison.currentFontHeight, "Font height in pixels is not adjusted according to the scale factor");
	}

	@Test
	public void testSetFontWithMonitorSpecificScalingEnabled() {
		setMonitorSpecificScaling(true);
		Display display = Display.getDefault();
		Image colorImage = new Image(display, 10, 10);
		GC gc = new GC(colorImage);
		gc.setFont(display.getSystemFont());
		Font font = gc.getFont();
		assertEquals(display.getSystemFont(), font);
	}

	@Test
	public void testDoNotScaleFontInNoAutoScaleScenario() {
		setMonitorSpecificScaling(false);
		Display display = Display.getDefault();

		assertFalse(display.isRescalingAtRuntime(), "Autoscale property is not set to false");
		int scalingFactor = 2;
		FontComparison fontComparison = updateFont(scalingFactor);
		assertEquals(fontComparison.originalFontHeight, fontComparison.currentFontHeight, "Font height in pixels is different when setting the same font again");
	}

	@Test
	public void testDoNotScaleFontInNoAutoScaleScenarioWithLegacyFontRegistry() {
		setMonitorSpecificScaling(false);
		String originalValue = System.getProperty("swt.fontRegistry");
		System.setProperty("swt.fontRegistry", "legacy");
		try {
			Display display = Display.getDefault();

			assertFalse(display.isRescalingAtRuntime(), "Autoscale property is not set to false");
			int scalingFactor = 2;
			FontComparison fontComparison = updateFont(scalingFactor);
			assertEquals(fontComparison.originalFontHeight, fontComparison.currentFontHeight, "Font height in pixels is different when setting the same font again");
		} finally {
			if (originalValue != null) {
				System.setProperty("swt.fontRegistry", originalValue);
			} else {
				System.clearProperty("swt.fontRegistry");
			}
		}
	}

	@Test
	public void testCorrectScaleUpUsingDifferentSetBoundsMethod() {
		setMonitorSpecificScaling(true);
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		Button button = new Button(shell, SWT.PUSH);
		button.setText("Widget Test");
		shell.open();
		DPITestUtil.changeDPIZoom(shell, 175);

		button.setBounds(new Rectangle(0, 47, 200, 47));
		assertEquals(new Rectangle(0, 82, 350, 83), button.getBoundsInPixels(), "Control::setBounds(Rectangle) doesn't scale up correctly");

		button.setBounds(0, 47, 200, 47);
		assertEquals(new Rectangle(0, 82, 350, 83), button.getBoundsInPixels(), "Control::setBounds(int, int, int, int) doesn't scale up correctly");
	}

	@ParameterizedTest
	@CsvSource({ "2.0, quarter, true", "0.5, 100, false",
			"1.0, 200, false", "2.0, 200, false", "2.0, quarter, false", })
	public void testAutoScaleImageData(float scaleFactor, String autoScale, boolean monitorSpecificScaling) {
		setMonitorSpecificScaling(monitorSpecificScaling);
		DPIUtil.runWithAutoScaleValue(autoScale, () -> {
			Display display = new Display();
			try {
				ImageData imageData = new ImageData(100, 100, 1, new PaletteData(new RGB(0, 0, 0)));
				int width = imageData.width;
				int height = imageData.height;
				int scaledWidth = Math.round(width * scaleFactor);
				int scaledHeight = Math.round(height * scaleFactor);
				ImageData scaledImageData = DPIUtil.autoScaleImageData(display, imageData, scaleFactor);
				assertEquals(scaledWidth, scaledImageData.width);
				assertEquals(scaledHeight, scaledImageData.height);
			} finally {
				display.dispose();
			}
		});
	}

	record FontComparison(int originalFontHeight, int currentFontHeight) {
	}

	private FontComparison updateFont(int scalingFactor) {
		Shell shell = new Shell(Display.getDefault());
		Control control = new Composite(shell, SWT.NONE);
		int zoom = shell.nativeZoom;
		int newZoom = zoom * scalingFactor;

		Font oldFont = control.getFont();
		DPITestUtil.changeDPIZoom(shell, newZoom);
		control.setFont(oldFont);
		Font newFont = control.getFont();
		FontData fontData = oldFont.getFontData()[0];
		FontData currentFontData = newFont.getFontData()[0];
		int heightInPixels = fontData.data.lfHeight;
		int currentHeightInPixels = currentFontData.data.lfHeight;
		assertEquals(fontData.getHeight(), currentFontData.getHeight(), "Font height in points is different on different zoom levels");

		return new FontComparison(heightInPixels, currentHeightInPixels);
	}

	/**
	 * The previous sizes in pixels (e.g. 33 px are 26.4 points at 125%) are not a
	 * whole number of points and must not leak into the new size, neither in width
	 * nor in height.
	 */
	@ParameterizedTest
	@CsvSource({ "125, 33, 32, 32, 43, 40, 54", "175, 30, 31, 43, 37, 75, 65" })
	void testSetSizeIndependentOfPreviousSize(int zoom, int previousWidthInPixels, int previousHeightInPixels,
			int width, int height, int widthInPixels, int heightInPixels) {
		setMonitorSpecificScaling(true);
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		Button button = new Button(shell, SWT.PUSH);
		DPITestUtil.changeDPIZoom(shell, zoom);
		shell.setSize(300, 200);

		button.setSizeInPixels(previousWidthInPixels, previousHeightInPixels);
		button.setSize(width, height);

		assertEquals(new Point(widthInPixels, heightInPixels), button.getSizeInPixels());
		assertEquals(new Point(width, height), button.getSize());
	}

	/**
	 * At 200%, a previous size of 39 pixels (20 points are 40) must not leak into
	 * the new size.
	 */
	@Test
	void testSetSizeIndependentOfOddPreviousPixelSize() {
		setMonitorSpecificScaling(true);
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		Button button = new Button(shell, SWT.PUSH);
		DPITestUtil.changeDPIZoom(shell, 200);
		shell.setSize(300, 200);

		button.setSizeInPixels(39, 39);
		button.setSize(20, 20);

		assertEquals(new Point(40, 40), button.getSizeInPixels());
	}

	/**
	 * Scenario:
	 * <ul>
	 * <li>parent has bounds with an offset (x != 0) to its parent
	 * <li>child fills the composite, such that both their widths are equal
	 * </ul>
	 * Depending on how the offset of the parent (x value of bounds) is taken
	 * into account when rounding during point-to-pixel conversion, the parent
	 * composite may become one pixel too large or small for the child.
	 */
	@Test
	void testChildFillsCompositeWithOffset() {
		setMonitorSpecificScaling(true);
		// pixel values at 125%: (2.5, 2.5, 2.5, 2.5) --> when rounding bottom right
		// corner (pixel value (5, 5)) instead of width/height independently, will be
		// rounded to (3, 3, 2, 2) --> too small for child
		Rectangle parentBounds = new Rectangle(2, 2, 2, 2);
		// pixel values at 125%: (0, 0, 2.5, 2.5) --> will be rounded to (0, 0, 3, 3)
		Rectangle childBounds = new Rectangle(0, 0, 2, 2);

		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		Composite parent = new Composite(shell, SWT.NONE);
		DPITestUtil.changeDPIZoom(shell, 125);
		parent.setBounds(parentBounds);
		Button child = new Button(parent, SWT.PUSH);
		child.setBounds(childBounds);

		Rectangle parentBoundsInPixels = parent.getBoundsInPixels();
		Rectangle childBoundsInPixels = child.getBoundsInPixels();
		assertEquals(parentBoundsInPixels.x, 3);
		assertEquals(childBoundsInPixels.x, 0);
		assertEquals(parentBoundsInPixels.width, childBoundsInPixels.width);
		assertEquals(parentBoundsInPixels.height, childBoundsInPixels.height);
		assertEquals(childBounds, child.getBounds());
	}

	/**
	 * Scenario:
	 * <ul>
	 * <li>parent has bounds with an offset (x = 0) to its parent
	 * <li>child has an offset (x != 0) to parent and exactly fills the rest of the
	 * composite, such that child.x+child.width is equal to parent.x
	 * </ul>
	 * Depending on how the offset of the child (x value of bounds) is taken into
	 * account when rounding during point-to-pixel conversion, the child may become
	 * one pixel too large to fit into the parent.
	 */
	@Test
	void testChildWithOffsetFillsComposite() {
		setMonitorSpecificScaling(true);
		// pixel values at 125%: (0, 0, 5, 5)
		Rectangle parentBounds = new Rectangle(0, 0, 4, 4);
		// pixel values at 125%: (2.5, 2.5, 2.5, 2.5) --> when rounding width/height
		// independently instead of bottom right corner, will be rounded to
		// (3, 3, 3, 3) --> too large for parent
		Rectangle childBounds = new Rectangle(2, 2, 2, 2);

		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		Composite parent = new Composite(shell, SWT.NONE);
		DPITestUtil.changeDPIZoom(shell, 125);
		parent.setBounds(parentBounds);
		Button child = new Button(parent, SWT.PUSH);

		child.setBounds(childBounds);
		assertChildFitsIntoParent(parent, child);
		assertEquals(parentBounds, parent.getBounds());
		assertEquals(childBounds, child.getBounds());

		child.setSize(childBounds.width, childBounds.height);
		assertChildFitsIntoParent(parent, child);
		assertEquals(parentBounds, parent.getBounds());
		assertEquals(childBounds, child.getBounds());
	}

	private void assertChildFitsIntoParent(Control parent, Control child) {
		Rectangle parentBoundsInPixels = parent.getBoundsInPixels();
		Rectangle childBoundsInPixels = child.getBoundsInPixels();
		Rectangle childBounds = child.getBounds();
		assertEquals(parentBoundsInPixels.width, childBoundsInPixels.x + childBoundsInPixels.width);
		assertEquals(parentBoundsInPixels.height, childBoundsInPixels.y + childBoundsInPixels.height);
		assertEquals(parent.getBounds().width, childBounds.x + childBounds.width);
		assertEquals(parent.getBounds().height, childBounds.y + childBounds.height);
	}

	/**
	 * Scenario: Layouting
	 * <p>
	 * Layouts use client area of composites to calculate the sizes of the contained
	 * controls. The rounded values of that client area can lead to child bounds be
	 * calculated larger than the actual available size. This serves as unit test
	 * for that behavior in addition to the integration test
	 * {@link #testChildFillsScrollableWithBadlyRoundedClientArea()}
	 */
	@Test
	void testFitChildIntoParent() {
		setMonitorSpecificScaling(true);
		// pixel values at 125%: (0, 0, 5, 5)
		Rectangle parentBounds = new Rectangle(0, 0, 4, 4);
		// pixel values at 125%: (2.5, 2.5, 3.75, 3.75) --> rounded to (3, 3, 3, 3)
		Rectangle childBounds = new Rectangle(2, 2, 3, 3);

		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		Composite parent = new Composite(shell, SWT.NONE);
		DPITestUtil.changeDPIZoom(shell, 125);
		parent.setBounds(parentBounds);
		Button child = new Button(parent, SWT.PUSH);

		child.setBounds(childBounds);
		assertChildFitsIntoParent(parent, child);

		child.setSize(childBounds.width, childBounds.height);
		assertChildFitsIntoParent(parent, child);
	}

	@Test
	void testFitChildIntoParent_sizeRoundedIndependentlyOfLocation() {
		setMonitorSpecificScaling(true);
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		Composite parent = new Composite(shell, SWT.NONE);
		DPITestUtil.changeDPIZoom(shell, 125);
		// pixel values at 125%: (0, 0, 5, 5)
		parent.setBounds(0, 0, 4, 4);
		Button child = new Button(parent, SWT.PUSH);
		// pixel values at 125%: (2.5, 2.5, 3.75, 3.75) --> rounded independently to (3, 3, 4, 4), overflowing by 2 pixels
		child.setLocation(2, 2);
		child.setSize(3, 3);

		assertChildFitsIntoParent(parent, child);
	}

	// An overflow of 3 px at 175% is only 1.14 points and thus rounding noise
	@Test
	void testFitChildIntoParent_overflowOfThreePixelsAt175Percent() {
		setMonitorSpecificScaling(true);
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		Composite parent = new Composite(shell, SWT.NONE);
		DPITestUtil.changeDPIZoom(shell, 175);
		shell.setSize(300, 200);
		// pixel values at 175%: (0, 0, 5, 5)
		parent.setBounds(0, 0, 3, 3);
		Button child = new Button(parent, SWT.PUSH);

		// pixel values at 175%: (3.5, 3.5, 3.5, 3.5) --> rounded independently to (4, 4, 4, 4), overflowing by 3 pixels
		child.setLocation(2, 2);
		child.setSize(2, 2);
		assertChildFitsIntoParent(parent, child);
	}

	// A two point overflow at 125% (parent 102 points are 128 pixels, child 104 points are 130 pixels)
	// must not be mistaken for rounding noise
	@Test
	void testFitChildIntoParent_twoPointOverflowNotShrunk() {
		setMonitorSpecificScaling(true);
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		Composite parent = new Composite(shell, SWT.NONE);
		DPITestUtil.changeDPIZoom(shell, 125);
		shell.setSize(300, 200);
		parent.setBounds(0, 0, 102, 102);
		Button child = new Button(parent, SWT.PUSH);

		child.setBounds(0, 0, 104, 104);
		assertEquals(new Point(104, 104), child.getSize());

		child.setSize(104, 104);
		assertEquals(new Point(104, 104), child.getSize());
	}

	// Ensure that the fitting logic does only apply at off-by-one calculation results
	// and not for fitting actually larger childs into parts
	@Test
	void testFitChildIntoParent_limitedSizeDifference() {
		setMonitorSpecificScaling(true);
		// pixel values at 125%: (0, 0, 5, 5)
		Rectangle parentBounds = new Rectangle(0, 0, 4, 4);
		// pixel values at 125%: (2.5, 2.5, 5, 5) --> rounded to (3, 3, 5, 5)
		Rectangle childBounds = new Rectangle(2, 2, 4, 4);

		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		Composite parent = new Composite(shell, SWT.NONE);
		DPITestUtil.changeDPIZoom(shell, 125);
		parent.setBounds(parentBounds);
		Button child = new Button(parent, SWT.PUSH);

		child.setBounds(childBounds);
		assertChildNotFitsIntoParent(parent, child);

		child.setSize(childBounds.width, childBounds.height);
		assertChildNotFitsIntoParent(parent, child);
	}

	private void assertChildNotFitsIntoParent(Control parent, Control child) {
		Rectangle parentBoundsInPixels = parent.getBoundsInPixels();
		Rectangle childBoundsInPixels = child.getBoundsInPixels();
		Rectangle childBounds = child.getBounds();
		assertNotEquals(parentBoundsInPixels.width, childBoundsInPixels.x + childBoundsInPixels.width);
		assertNotEquals(parentBoundsInPixels.height, childBoundsInPixels.y + childBoundsInPixels.height);
		assertNotEquals(parent.getBounds().width, childBounds.x + childBounds.width);
		assertNotEquals(parent.getBounds().height, childBounds.y + childBounds.height);
	}

	/**
	 * Scenario: Layouting
	 * <p>
	 * Layouts use client area of composites to calculate the sizes of the contained
	 * controls. The rounded values of that client area can lead to child bounds be
	 * calculated larger than the actual available size.
	 */
	@Test
	void testChildFillsScrollableWithBadlyRoundedClientArea() {
		setMonitorSpecificScaling(true);
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		Composite parent = new Composite(shell, SWT.H_SCROLL|SWT.V_SCROLL);
		DPITestUtil.changeDPIZoom(shell, 125);
		// Find parent bounds such that client area is rounded to a value that,
		// when converted back to pixels, is one pixel too large
		Rectangle parentBounds = new Rectangle(0, 0, 4, 4);
		Rectangle clientAreaInPixels;
		do {
			do {
				parentBounds.width += 1;
				parentBounds.height += 1;
				parent.setBounds(parentBounds);
				Rectangle clientArea = parent.getClientArea();
				clientAreaInPixels = Win32DPIUtils
						.pointToPixel(new Rectangle(clientArea.x, clientArea.y, clientArea.width, clientArea.height), 125);
			} while (clientAreaInPixels.width <= parent.getClientAreaInPixels().width && clientAreaInPixels.width < 50);
			parentBounds.x += 1;
			parentBounds.y += 1;
			if (parentBounds.x >= 50) {
				fail("No scrolable size with non-invertible point/pixel conversion for its client area could be created");
			}
		} while (clientAreaInPixels.width <= parent.getClientAreaInPixels().width);
		Button child = new Button(parent, SWT.PUSH);
		Rectangle childBounds = new Rectangle(0, 0, parent.getClientArea().width, parent.getClientArea().height);
		child.setBounds(childBounds);

		clientAreaInPixels  = parent.getClientAreaInPixels();
		Rectangle childBoundsInPixels = child.getBoundsInPixels();
		assertTrue(clientAreaInPixels.width <= childBoundsInPixels.x + childBoundsInPixels.width);
		assertTrue(clientAreaInPixels.height <= childBoundsInPixels.y + childBoundsInPixels.height);

		child.setSize(childBounds.width, childBounds.height);

		clientAreaInPixels  = parent.getClientAreaInPixels();
		childBoundsInPixels = child.getBoundsInPixels();
		assertTrue(clientAreaInPixels.width <= childBoundsInPixels.x + childBoundsInPixels.width);
		assertTrue(clientAreaInPixels.height <= childBoundsInPixels.y + childBoundsInPixels.height);
	}

	@Test
	void testChildShellGetSize() {
		setMonitorSpecificScaling(true);
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		shell.nativeZoom = 150;
		Shell childShell = new Shell(shell);
		childShell.nativeZoom = 100;
		childShell.setSize(300, 300);
		assertEquals(300, childShell.getSizeInPixels().x);
	}

	@Test
	public void testAutoScaleDisabledProperty() {
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		shell.setData("AUTOSCALE_DISABLED", true);
		assertEquals(AutoscalingMode.DISABLED_INHERITED, shell.autoscalingMode);
		Composite child = new Composite(shell, SWT.NONE);
		assertEquals(AutoscalingMode.DISABLED_INHERITED, child.autoscalingMode);
	}

	@Test
	public void testAutoScaleDisabled() {
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		shell.setAutoscalingMode(AutoscalingMode.DISABLED);
		assertEquals(AutoscalingMode.DISABLED, shell.autoscalingMode);
		Composite child = new Composite(shell, SWT.NONE);
		assertEquals(AutoscalingMode.ENABLED, child.autoscalingMode);
	}

	@Test
	public void testPropagateAutoScaleDisabledProperty() {
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		shell.setData("AUTOSCALE_DISABLED", true);
		shell.setData("PROPOGATE_AUTOSCALE_DISABLED", false);
		assertEquals(AutoscalingMode.DISABLED, shell.autoscalingMode);
		Composite child = new Composite(shell, SWT.NONE);
		assertEquals(AutoscalingMode.ENABLED, child.autoscalingMode);
	}

	@Test
	public void testPropagateAutoScaleDisabled() {
		Display display = Display.getDefault();
		Shell shell = new Shell(display);
		shell.setAutoscalingMode(AutoscalingMode.DISABLED_INHERITED);
		assertEquals(AutoscalingMode.DISABLED_INHERITED, shell.autoscalingMode);
		Composite child = new Composite(shell, SWT.NONE);
		assertEquals(AutoscalingMode.DISABLED_INHERITED, child.autoscalingMode);
	}

	@Test
	public void testHideControlEmbeddingWin32ControlWhileRedrawSuppressionIsRequested() {
		Shell shell = new Shell(Display.getDefault());
		try {
			Composite composite = createCompositeEmbeddingEdgeBrowser(shell);
			shell.open();

			composite.setRedraw(false);
			assertTrue(composite.getDrawing(), "Drawing is reported as turned off although it is not suppressed");
			assertNotEquals(0, OS.GetWindowLong(composite.handle, OS.GWL_STYLE) & OS.WS_VISIBLE,
					"Drawing has been suppressed natively although suppression is to be skipped");
			composite.setVisible(false);

			int style = OS.GetWindowLong(composite.handle, OS.GWL_STYLE);
			assertEquals(0, style & OS.WS_VISIBLE, "Control is still visible although it has been hidden");
			assertFalse(composite.getVisible(), "Control is reported as visible although it has been hidden");
		} finally {
			shell.dispose();
		}
	}

	@Test
	public void testNestedRedrawRequestsOnControlEmbeddingWin32Control() {
		Shell shell = new Shell(Display.getDefault());
		try {
			Composite composite = createCompositeEmbeddingEdgeBrowser(shell);
			shell.open();

			composite.setRedraw(false);
			composite.setRedraw(false);
			composite.setRedraw(true);
			assertTrue(composite.getDrawing(), "Drawing is reported as turned off although it is not suppressed");
			composite.update();
			assertFalse(OS.GetUpdateRect(composite.handle, new RECT(), false),
					"Control has been repainted although the redraw request is not balanced yet");

			composite.getChildren()[0].dispose();
			composite.setRedraw(true);
			assertEquals(0, composite.drawCount, "Skipped redraw suppression has been counted as suppressed drawing");
			assertTrue(OS.GetUpdateRect(composite.handle, new RECT(), false),
					"Control has not been repainted although the redraw request has been balanced");

			composite.setRedraw(false);
			assertFalse(composite.getDrawing(), "Drawing is not suppressed although no embedded control is left");
			composite.setRedraw(true);
			assertTrue(composite.getDrawing(), "Drawing is still suppressed after it has been turned on again");
		} finally {
			shell.dispose();
		}
	}

	private static Composite createCompositeEmbeddingEdgeBrowser(Shell shell) {
		shell.setSize(300, 200);
		Composite composite = new Composite(shell, SWT.NONE);
		composite.setBounds(0, 0, 200, 100);
		// The dialog shown for a missing runtime would outlive the aborted test as a pending asyncExec
		String dialogDisabled = System.setProperty("org.eclipse.swt.browser.DisableWebViewUnavailableDialog", "true");
		try {
			new Browser(composite, SWT.EDGE);
		} catch (SWTError e) {
			abort("Edge browser is not available: " + e.getMessage());
		} finally {
			if (dialogDisabled == null) {
				System.clearProperty("org.eclipse.swt.browser.DisableWebViewUnavailableDialog");
			} else {
				System.setProperty("org.eclipse.swt.browser.DisableWebViewUnavailableDialog", dialogDisabled);
			}
		}
		return composite;
	}

}
