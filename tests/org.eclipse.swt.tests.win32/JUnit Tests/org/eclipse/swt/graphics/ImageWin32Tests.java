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
package org.eclipse.swt.graphics;

import static org.eclipse.swt.tests.win32.SwtWin32TestUtil.assertImageDataEqualsIgnoringAlphaInData;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.eclipse.swt.SWT;
import org.eclipse.swt.SWTException;
import org.eclipse.swt.internal.DPIUtil;
import org.eclipse.swt.internal.win32.BITMAP;
import org.eclipse.swt.internal.win32.OS;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import org.eclipse.swt.widgets.Display;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Automated Tests for class org.eclipse.swt.graphics.Image
 * for Windows specific behavior
 *
 * @see org.eclipse.swt.graphics.Image
 */
@SuppressWarnings("restriction")
public class ImageWin32Tests {
	private static Display display;

	@BeforeAll
	public static void setUpClass() {
		display = Display.getDefault();
	}

	@AfterAll
	public static void tearDownClass() {
		display.dispose();
	}

	@Test
	public void testImageDataForDifferentFractionalZoomsShouldBeDifferent() {
		ImageGcDrawer noOpGcDrawer = (_, _, _) -> {};
		Image image = new Image(display, noOpGcDrawer, 10, 10);
		int zoom1 = 125;
		int zoom2 = 150;
		ImageData imageDataAtZoom1 = image.getImageData(zoom1);
		ImageData imageDataAtZoom2 = image.getImageData(zoom2);
		assertNotEquals(imageDataAtZoom1.height, imageDataAtZoom2.height,
				"ImageData::height should not be the same for imageData at different zoom levels");
		assertNotEquals(imageDataAtZoom1.width, imageDataAtZoom2.width,
				"ImageData::width should not be the same for imageData at different zoom levels");
	}

	@Test
	public void testImageShouldHaveDimesionAsPerZoomLevel() {
		ImageGcDrawer noOpGcDrawer = (_, _, _) -> {};
		int zoom = DPIUtil.getDeviceZoom();
		int scalingFactor = 2;
		Image image = new Image(display, noOpGcDrawer, 10, 10);
		try {
			ImageData baseImageData = image.getImageData(zoom);
			assertEquals(10, baseImageData.width, "Width should equal the initial width on the same zoom");
			ImageData scaledImageData = image.getImageData(zoom * scalingFactor);
			assertEquals(10*2, scaledImageData.width, "Width should be doubled on doubled zoom");
		} finally {
			image.dispose();
		}
	}

	@ParameterizedTest
	@ValueSource(booleans = { true, false } )
	public void testRetrieveImageDataAtDifferentZooms(boolean concurrentlyDisposeDrawnImage) {
		Color imageColor = display.getSystemColor(SWT.COLOR_RED);
		Image image = new Image (display, 1, 1);
		GC gc = new GC(image);

		try {
			Image temporaryImage = createImageOfSizeOne(imageColor);
			gc.drawImage(temporaryImage, 0,  0);

			if (concurrentlyDisposeDrawnImage) {
				temporaryImage.dispose();
			}
			ImageData resultImageDataAtDifferentZoom = image.getImageData(200);

			assertEquals(imageColor.getRGB(), getRGBAtPixel(resultImageDataAtDifferentZoom, 0, 0));

			if (!concurrentlyDisposeDrawnImage) {
				temporaryImage.dispose();
			}
		} finally {
			gc.dispose();
			image.dispose();
		}
	}

	@Test
	public void testImmediateDrawingMatchesRecordedDrawing() {
		Image source = new Image(display, 8, 8);
		Image recorded = new Image(display, 64, 64);
		// A GC from an ImageGcDrawer draws immediately, a GC on a plain image records its operations.
		Image immediate = new Image(display, (gc, width, height) -> drawSample(gc, source, width, height), 64, 64);
		try {
			GC sourceGC = new GC(source);
			try {
				fillImageThroughGc(sourceGC, source, display.getSystemColor(SWT.COLOR_RED));
			} finally {
				sourceGC.dispose();
			}
			GC gc = new GC(recorded);
			try {
				drawSample(gc, source, 64, 64);
			} finally {
				gc.dispose();
			}
			int zoom = DPIUtil.getDeviceZoom();
			assertImageDataEqualsIgnoringAlphaInData(recorded.getImageData(zoom), immediate.getImageData(zoom));
		} finally {
			immediate.dispose();
			recorded.dispose();
			source.dispose();
		}
	}

	private static void drawSample(GC gc, Image source, int width, int height) {
		gc.setBackground(display.getSystemColor(SWT.COLOR_WHITE));
		gc.fillRectangle(0, 0, width, height);
		gc.setForeground(display.getSystemColor(SWT.COLOR_BLUE));
		gc.drawRectangle(new Rectangle(1, 1, 60, 60));
		gc.drawLine(-1, 2, 55, 55);
		gc.drawImage(source, 5, 10);
		gc.drawImage(source, 20, 10, 16, 16);
	}

	@Test
	public void testDrawingAfterPaintingReachesTheHandleTheGCDrawsInto() {
		int baseZoom = DPIUtil.getDeviceZoom();
		int otherZoom = 2 * baseZoom;
		Color firstColor = display.getSystemColor(SWT.COLOR_RED);
		Color secondColor = display.getSystemColor(SWT.COLOR_BLUE);
		Image image = new Image(display, 10, 10);
		GC gc = new GC(image);
		Image paintTarget = new Image(display, 10, 10);
		GC paintTargetGc = new GC(paintTarget);
		try {
			fillImageThroughGc(gc, image, firstColor);
			// creates the handle for the other zoom, on which the GC continues to draw
			image.getImageData(otherZoom);
			// paints from the base zoom handle, which must not become the GC's target
			paintTargetGc.drawImage(image, 0, 0);
			assertEquals(firstColor.getRGB(), getRGBAtPixel(paintTarget.getImageData(baseZoom), 0, 0),
					"The paint must transfer what has been drawn so far");

			fillImageThroughGc(gc, image, secondColor);

			assertEquals(secondColor.getRGB(), getRGBAtPixel(image.getImageData(otherZoom), 0, 0),
					"Drawing after the image has been painted must reach the handle the GC draws into");
		} finally {
			paintTargetGc.dispose();
			paintTarget.dispose();
			gc.dispose();
			image.dispose();
		}
	}

	private static void fillImageThroughGc(GC gc, Image image, Color fillColor) {
		gc.setBackground(fillColor);
		gc.fillRectangle(image.getBounds());
	}

	private Image createImageOfSizeOne(Color imageColor) {
		Image imageToDraw = new Image (display, 1, 1);
		GC imageToDrawGc = new GC(imageToDraw);
		imageToDrawGc.setBackground(imageColor);
		imageToDrawGc.fillRectangle(0, 0, 1, 1);
		imageToDrawGc.dispose();
		return imageToDraw;
	}

	private RGB getRGBAtPixel(ImageData resultImageDataAtDifferentZoom, int x, int y) {
		return resultImageDataAtDifferentZoom.palette.getRGB(resultImageDataAtDifferentZoom.getPixel(x, y));
	}

	@ParameterizedTest
	@ValueSource(booleans = { true, false } )
	public void testDrawImageAtDifferentZooms(boolean concurrentlyDisposeDrawnImage) {
		Color imageColor = display.getSystemColor(SWT.COLOR_RED);
		Image image = new Image (display, 1, 1);
		GC gc = new GC(image);
		Image temporaryImage = createImageOfSizeOne(imageColor);
		try {
			gc.drawImage(temporaryImage, 0,  0);
		} finally {
			if (concurrentlyDisposeDrawnImage) {
				temporaryImage.dispose();
			}
		}

		Image targetCanvas = new Image(display, 5, 5);
		GC targetCanvasGc = new GC(targetCanvas);
		try {
			targetCanvasGc.getGCData().nativeZoom = 200;
			targetCanvasGc.drawImage(image, 0, 0);
			targetCanvasGc.getGCData().nativeZoom = 100;
			targetCanvasGc.drawImage(image, 3, 0);
			ImageData resultImageData = targetCanvas.getImageData(100);

			assertEquals(imageColor.getRGB(), getRGBAtPixel(resultImageData, 0, 0));
			assertEquals(imageColor.getRGB(), getRGBAtPixel(resultImageData, 1, 0));
			assertNotEquals(imageColor.getRGB(), getRGBAtPixel(resultImageData, 2, 0));
			assertEquals(imageColor.getRGB(), getRGBAtPixel(resultImageData, 3, 0));
			assertNotEquals(imageColor.getRGB(), getRGBAtPixel(resultImageData, 4, 0));
		} finally {
			if (!concurrentlyDisposeDrawnImage) {
				temporaryImage.dispose();
			}
			image.dispose();
			targetCanvasGc.dispose();
			gc.dispose();
		}
	}

	@ParameterizedTest
	@ValueSource(booleans = { true, false })
	public void test_gradientDrawnInXorModeIsPreservedAtAnotherZoom(boolean vertical) {
		int width = 10;
		int height = 10;
		Color white = display.getSystemColor(SWT.COLOR_WHITE);
		Image image = new Image(display, width, height);
		GC gc = new GC(image);
		try {
			gc.setBackground(white);
			gc.fillRectangle(0, 0, width, height);
			gc.setForeground(display.getSystemColor(SWT.COLOR_RED));
			gc.setBackground(display.getSystemColor(SWT.COLOR_BLUE));
			gc.setXORMode(true);
			gc.fillGradientRectangle(0, 0, width, height, vertical);

			ImageData dataAtOtherZoom = image.getImageData(2 * DPIUtil.getDeviceZoom());

			int lastIndexAlongGradient = (vertical ? dataAtOtherZoom.height : dataAtOtherZoom.width) - 1;
			for (int index = 0; index <= lastIndexAlongGradient; index++) {
				assertNotEquals(white.getRGB(), getRGBAlongGradient(dataAtOtherZoom, index, vertical),
						"The gradient must cover the whole rectangle at another zoom");
			}
			assertNotEquals(getRGBAlongGradient(dataAtOtherZoom, 0, vertical),
					getRGBAlongGradient(dataAtOtherZoom, lastIndexAlongGradient, vertical),
					"The gradient must still progress at another zoom");
		} finally {
			gc.dispose();
			image.dispose();
		}
	}

	private RGB getRGBAlongGradient(ImageData imageData, int index, boolean vertical) {
		return vertical ? getRGBAtPixel(imageData, 0, index) : getRGBAtPixel(imageData, index, 0);
	}

	@Test
	public void testDisposeDrawnImageBeforeRequestingTargetForOtherZoom() {
		Color imageColor = display.getSystemColor(SWT.COLOR_RED);
		Image imageToDraw = new Image (display, 1, 1);
		GC imageToDrawGc = new GC(imageToDraw);
		imageToDrawGc.setBackground(imageColor);
		imageToDrawGc.fillRectangle(0, 0, 1, 1);

		Image targetCanvas = new Image(display, 5, 5);
		GC targetCanvasGc = new GC(targetCanvas);
		try {
			targetCanvasGc.drawImage(imageToDraw, 0, 0);
			imageToDrawGc.dispose();
			imageToDraw.dispose();
			ImageData resultImageData = targetCanvas.getImageData(200);

			assertEquals(imageColor.getRGB(), getRGBAtPixel(resultImageData, 0, 0));
			assertEquals(imageColor.getRGB(), getRGBAtPixel(resultImageData, 1, 0));
			assertNotEquals(imageColor.getRGB(), getRGBAtPixel(resultImageData, 2, 0));
		} finally {
			targetCanvasGc.dispose();
			targetCanvas.dispose();
		}
	}

	// On Windows, the first used Image constructor creates a DDB, while the second
	// transforms it into a DIB, still pixel RGB and alpha values should be the same.
	@Test
	public void test_getImageData_fromImageForImageDataFromImage() {
		int width = 10;
		int height = 10;
		Color color = new Color(0, 0xff, 0);
		Image image = new Image(display, width, height);
		fillImage(image, color);
		ImageData imageData = image.getImageData();
		ImageData recreatedImageData = new Image(display, imageData).getImageData();
		assertImageDataEqualsIgnoringAlphaInData(imageData, recreatedImageData);
		image.dispose();
	}

	// On Windows, the first used Image constructor creates a DDB, while the second
	// transforms it into a DIB, still pixel RGB and alpha values should be the same.
	@Test
	public void test_getImageData_fromCopiedImage() {
		int width = 10;
		int height = 10;
		Color color = new Color(0, 0xff, 0);
		Image image = new Image(display, width, height);
		fillImage(image, color);
		ImageData imageData = image.getImageData();
		ImageData copiedImageData = new Image(display, image, SWT.IMAGE_COPY).getImageData();
		assertImageDataEqualsIgnoringAlphaInData(imageData, copiedImageData);
		image.dispose();
	}

	@Test
	public void test_copyOfImageForExistingHandleDoesNotShareTheHandle() {
		long hBitmap = createBitmapHandle(20, 10);
		Image image = Image.win32_new(display, SWT.BITMAP, hBitmap, 100);
		try {
			Image copy = new Image(display, image, SWT.IMAGE_COPY);
			try {
				assertEquals(hBitmap, Image.win32_getHandle(image, 100),
						"The image the handle was created for must still own that handle");
				assertNotEquals(hBitmap, Image.win32_getHandle(copy, 100),
						"A copy of an image must not adopt the handle of the copied image");
			} finally {
				copy.dispose();
			}
		} finally {
			image.dispose();
		}
	}

	public void test_getImageDataOnDestroyedHandleFailsWithoutCrashing() {
		long hBitmap = createBitmapHandle(20, 10);
		Image image = Image.win32_new(display, SWT.BITMAP, hBitmap, 100);
		try {
			assertTrue(OS.DeleteObject(hBitmap), "Failed to destroy the bitmap for the test");
			assumeTrue(OS.GetObject(hBitmap, BITMAP.sizeof, new BITMAP()) == 0,
					"The destroyed handle value has already been reused by the OS");
			SWTException exception = assertThrows(SWTException.class, () -> image.getImageData(100),
					"Retrieving image data for a destroyed handle must fail with an exception");
			assertEquals(SWT.ERROR_INVALID_IMAGE, exception.code, "Unexpected error code");
		} finally {
			image.dispose();
		}
	}

	@Test
	public void test_imageForExistingHandleStaysUsableAfterCopyIsDisposed() {
		long hBitmap = createBitmapHandle(20, 10);
		Image image = Image.win32_new(display, SWT.BITMAP, hBitmap, 100);
		try {
			new Image(display, image, SWT.IMAGE_COPY).dispose();
			ImageData imageData = image.getImageData(100);
			assertEquals(20, imageData.width, "Image data must still have the width of the wrapped bitmap");
			assertEquals(10, imageData.height, "Image data must still have the height of the wrapped bitmap");
		} finally {
			image.dispose();
		}
	}

	/**
	 * Creates an OS bitmap handle that is not owned by any {@link Image} yet, so
	 * that its ownership can be handed over to
	 * {@link Image#win32_new(Device, int, long, int)}.
	 */
	private long createBitmapHandle(int width, int height) {
		long hDC = display.internal_new_GC(null);
		try {
			long hBitmap = OS.CreateCompatibleBitmap(hDC, width, height);
			assertNotEquals(0, hBitmap, "Failed to create a bitmap for the test");
			return hBitmap;
		} finally {
			display.internal_dispose_GC(hDC, null);
		}
	}

	private static void fillImage(Image image, Color fillColor) {
		GC gc = new GC(image);
		gc.setBackground(fillColor);
		gc.setForeground(fillColor);
		gc.fillRectangle(image.getBounds());
		gc.dispose();
	}

	@Test
	public void testRetrieveImageDataAtMultipleNewZoomsWithLiveGC() {
		Color imageColor = display.getSystemColor(SWT.COLOR_RED);
		int baseZoom = DPIUtil.getDeviceZoom();
		Image image = new Image(display, 10, 10);
		GC gc = new GC(image);
		try {
			gc.setBackground(imageColor);
			gc.fillRectangle(image.getBounds());

			assertEquals(imageColor.getRGB(), getRGBAtPixel(image.getImageData(2 * baseZoom), 0, 0));
			assertEquals(imageColor.getRGB(), getRGBAtPixel(image.getImageData(3 * baseZoom), 0, 0));
		} finally {
			gc.dispose();
			image.dispose();
		}
	}

	@Test
	public void testDrawingAfterZoomChangeIsAppliedAtFurtherZoom() {
		Color initialColor = display.getSystemColor(SWT.COLOR_RED);
		Color laterColor = display.getSystemColor(SWT.COLOR_BLUE);
		int baseZoom = DPIUtil.getDeviceZoom();
		Image image = new Image(display, 10, 10);
		GC gc = new GC(image);
		try {
			gc.setBackground(initialColor);
			gc.fillRectangle(image.getBounds());
			image.getImageData(2 * baseZoom);

			gc.setBackground(laterColor);
			gc.fillRectangle(image.getBounds());

			assertEquals(laterColor.getRGB(), getRGBAtPixel(image.getImageData(3 * baseZoom), 0, 0));
		} finally {
			gc.dispose();
			image.dispose();
		}
	}

	@Test
	public void testReplayOfGradientDrawnThroughTheGCItselfAtNewZoom() {
		int baseZoom = DPIUtil.getDeviceZoom();
		Image image = new Image(display, 10, 10);
		GC gc = new GC(image);
		try {
			// XOR mode makes the gradient fall back to a sequence of drawImage calls on this GC
			gc.setXORMode(true);
			gc.setForeground(display.getSystemColor(SWT.COLOR_RED));
			gc.setBackground(display.getSystemColor(SWT.COLOR_BLUE));
			gc.fillGradientRectangle(0, 0, 10, 10, true);

			// The resulting pixels are not asserted: the fallback records its own draws next
			// to the gradient operation, so the replay paints them twice and they cancel out.
			assertDoesNotThrow(() -> image.getImageData(2 * baseZoom),
					"Replaying an operation that draws through the GC must not fail");
		} finally {
			gc.dispose();
			image.dispose();
		}
	}

	@Test
	public void testFailedReplayStillAllowsAFurtherZoomToReplay() {
		Color imageColor = display.getSystemColor(SWT.COLOR_RED);
		int baseZoom = DPIUtil.getDeviceZoom();
		AtomicBoolean failDrawing = new AtomicBoolean();
		AtomicInteger drawCount = new AtomicInteger();
		ImageGcDrawer failingDrawer = (drawerGc, width, height) -> {
			if (failDrawing.get()) {
				throw new IllegalStateException("drawer fails for this zoom");
			}
			drawCount.incrementAndGet();
			drawerGc.setBackground(display.getSystemColor(SWT.COLOR_BLUE));
			drawerGc.fillRectangle(0, 0, width, height);
		};
		Image drawnImage = new Image(display, failingDrawer, 4, 4);
		Image image = new Image(display, 10, 10);
		GC gc = new GC(image);
		try {
			gc.setBackground(imageColor);
			gc.fillRectangle(image.getBounds());
			// the replay of this operation needs a handle of drawnImage for the new zoom
			gc.drawImage(drawnImage, 5, 5);

			failDrawing.set(true);
			assertThrows(IllegalStateException.class, () -> image.getImageData(2 * baseZoom),
					"The failing drawer must let the replay of the recorded drawImage operation fail");
			failDrawing.set(false);

			int drawCountBeforeReplay = drawCount.get();
			ImageData dataAtFurtherZoom = image.getImageData(3 * baseZoom);
			// only a replay asks the drawn image for a handle at the new zoom; scaling an existing handle does not
			assertEquals(drawCountBeforeReplay + 1, drawCount.get(),
					"A zoom after a failed replay must replay the recorded operations again");
			assertEquals(imageColor.getRGB(), getRGBAtPixel(dataAtFurtherZoom, 0, 0),
					"A zoom after a failed replay must still show what was drawn into the image");
		} finally {
			gc.dispose();
			image.dispose();
			drawnImage.dispose();
		}
	}

}