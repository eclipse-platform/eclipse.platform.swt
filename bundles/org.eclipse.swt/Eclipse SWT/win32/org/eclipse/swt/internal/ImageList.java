/*******************************************************************************
 * Copyright (c) 2000, 2017 IBM Corporation and others.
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
package org.eclipse.swt.internal;


import java.util.*;

import org.eclipse.swt.*;
import org.eclipse.swt.graphics.*;
import org.eclipse.swt.internal.win32.*;

public class ImageList {
	long handle;
	int style, refCount;
	Image [] images;
	private int width, height;
	private final int flags;

	private HashMap<Integer, Long> zoomToHandle = new HashMap<>();

public ImageList (int style, int zoom) {
	this (style, 32, 32, zoom);
}

public ImageList (int style, int width, int height, int zoom) {
	this.style = style;
	int listFlags = OS.ILC_MASK | OS.ILC_COLOR32;
	if ((style & SWT.RIGHT_TO_LEFT) != 0) listFlags |= OS.ILC_MIRROR;
	this.flags = listFlags;
	this.height = height;
	this.width = width;
	int widthInPixels = DPIUtil.pointToPixel(width, zoom);
	int heightInPixels = DPIUtil.pointToPixel(height, zoom);
	handle = OS.ImageList_Create (widthInPixels, heightInPixels, this.flags, 16, 16);
	zoomToHandle.put(zoom, handle);
	images = new Image [4];
}

/**
 * Shares temporary bitmap copies while updating the normal, hot and disabled
 * lists of one tool item. Each list copies the pixels into its own storage.
 * Never retain the copies across updates or use them to populate a new zoom.
 */
public static final class Update implements AutoCloseable {
	private record Key(long source, int zoom, int width, int height, boolean replace) {}
	private final Map<Key, Bitmap> bitmaps = new HashMap<>();

	@Override
	public void close() {
		bitmaps.values().forEach(Bitmap::dispose);
		bitmaps.clear();
	}
}

private record Bitmap(long image, long mask) {
	void dispose() {
		if (mask != 0) OS.DeleteObject(mask);
		OS.DeleteObject(image);
	}
}

public int add (Image image) {
	return add(image, null);
}

public int add(Image image, Update update) {
	int count = OS.ImageList_GetImageCount (handle);
	int index = 0;
	while (index < count) {
		Image imageAtIndex = getOrClearIfDisposed(index);
		if (imageAtIndex == null) break;
		index++;
	}
	put(index, image, update);
	return index;
}

private void append (int index, Image image, int count, Update update) {
	if (count == 0) {
		Rectangle bounds = image.getBounds();
		width = bounds.width;
		height = bounds.height;
		zoomToHandle.forEach((zoom, handleForZoom) -> OS.ImageList_SetIconSize(handleForZoom, DPIUtil.pointToPixel(width, zoom), DPIUtil.pointToPixel(height, zoom)));
	}
	setForAllHandles(index, image, count, update);
	if (index == images.length) {
		Image [] newImages = new Image [images.length + 4];
		System.arraycopy (images, 0, newImages, 0, images.length);
		images = newImages;
	}
	images [index] = image;
}

private Image getOrClearIfDisposed(int index) {
	if (images[index] != null && images[index].isDisposed()) {
		images[index] = null;
	}
	return images[index];
}

public int addRef() {
	return ++refCount;
}

long copyBitmap (long hImage, int width, int height) {
	BITMAP bm = new BITMAP ();
	OS.GetObject (hImage, BITMAP.sizeof, bm);
	long hDC = OS.GetDC (0);
	long hdc1 = OS.CreateCompatibleDC (hDC);
	OS.SelectObject (hdc1, hImage);
	long hdc2 = OS.CreateCompatibleDC (hDC);
	/*
	* Feature in Windows.  If a bitmap has a 32-bit depth and any
	* pixel has an alpha value different than zero, common controls
	* version 6.0 assumes that the bitmap should be alpha blended.
	* AlphaBlend() composes the alpha channel of a destination 32-bit
	* depth image with the alpha channel of the source image. This
	* may cause opaque images to draw transparently.  The fix is
	* remove the alpha channel of opaque images by down sampling
	* it to 24-bit depth.
	*/
	long hBitmap;
	if (bm.bmBitsPixel == 32) {
		BITMAPINFOHEADER bmiHeader = new BITMAPINFOHEADER();
		bmiHeader.biSize = BITMAPINFOHEADER.sizeof;
		bmiHeader.biWidth = width;
		bmiHeader.biHeight = -height;
		bmiHeader.biPlanes = 1;
		bmiHeader.biBitCount = (short)24;
		bmiHeader.biCompression = OS.BI_RGB;
		byte[] bmi = new byte[BITMAPINFOHEADER.sizeof];
		OS.MoveMemory(bmi, bmiHeader, BITMAPINFOHEADER.sizeof);
		long[] pBits = new long[1];
		hBitmap = OS.CreateDIBSection(0, bmi, OS.DIB_RGB_COLORS, pBits, 0, 0);
	} else {
		hBitmap = OS.CreateCompatibleBitmap (hDC, width, height);
	}
	OS.SelectObject (hdc2, hBitmap);
	if (width != bm.bmWidth || height != bm.bmHeight) {
		OS.SetStretchBltMode(hdc2, OS.COLORONCOLOR);
		OS.StretchBlt (hdc2, 0, 0, width, height, hdc1, 0, 0, bm.bmWidth, bm.bmHeight, OS.SRCCOPY);
	} else {
		OS.BitBlt (hdc2, 0, 0, width, height, hdc1, 0, 0, OS.SRCCOPY);
	}
	OS.DeleteDC (hdc1);
	OS.DeleteDC (hdc2);
	OS.ReleaseDC (0, hDC);
	return hBitmap;
}

long copyIcon (long hImage, int width, int height) {
	long hIcon = OS.CopyImage (hImage, OS.IMAGE_ICON, width, height, 0);
	return hIcon != 0 ? hIcon : hImage;
}

long copyWithAlpha (long hBitmap, int background, byte[] alphaData, int destWidth, int destHeight) {
	BITMAP bm = new BITMAP ();
	OS.GetObject (hBitmap, BITMAP.sizeof, bm);
	int srcWidth = bm.bmWidth;
	int srcHeight = bm.bmHeight;

	/* Create resources */
	long hdc = OS.GetDC (0);
	long srcHdc = OS.CreateCompatibleDC (hdc);
	long oldSrcBitmap = OS.SelectObject (srcHdc, hBitmap);
	long memHdc = OS.CreateCompatibleDC (hdc);
	BITMAPINFOHEADER bmiHeader = new BITMAPINFOHEADER ();
	bmiHeader.biSize = BITMAPINFOHEADER.sizeof;
	bmiHeader.biWidth = srcWidth;
	bmiHeader.biHeight = -srcHeight;
	bmiHeader.biPlanes = 1;
	bmiHeader.biBitCount = 32;
	bmiHeader.biCompression = OS.BI_RGB;
	byte []	bmi = new byte[BITMAPINFOHEADER.sizeof];
	OS.MoveMemory (bmi, bmiHeader, BITMAPINFOHEADER.sizeof);
	long [] pBits = new long [1];
	long memDib = OS.CreateDIBSection (0, bmi, OS.DIB_RGB_COLORS, pBits, 0, 0);
	if (memDib == 0) SWT.error (SWT.ERROR_NO_HANDLES);
	long oldMemBitmap = OS.SelectObject (memHdc, memDib);

	BITMAP dibBM = new BITMAP ();
	OS.GetObject (memDib, BITMAP.sizeof, dibBM);
	int sizeInBytes = dibBM.bmWidthBytes * dibBM.bmHeight;

	/* Get the foreground pixels */
	OS.BitBlt (memHdc, 0, 0, srcWidth, srcHeight, srcHdc, 0, 0, OS.SRCCOPY);
	byte[] srcData = new byte [sizeInBytes];
	OS.MoveMemory (srcData, dibBM.bmBits, sizeInBytes);

	/* Merge the alpha channel in place */
	if (alphaData != null) {
		int spinc = dibBM.bmWidthBytes - srcWidth * 4;
		int ap = 0, sp = 0;
		for (int y = 0; y < srcHeight; ++y) {
			for (int x = 0; x < srcWidth; ++x) {
				int a = alphaData [ap++] & 0xFF;
				if (a != 0) {
					srcData [sp    ] = (byte)((((srcData [sp    ] & 0xFF) * 0xFF) + a / 2) / a);
					srcData [sp + 1] = (byte)((((srcData [sp + 1] & 0xFF) * 0xFF) + a / 2) / a);
					srcData [sp + 2] = (byte)((((srcData [sp + 2] & 0xFF) * 0xFF) + a / 2) / a);
				}
				srcData [sp + 3] = (byte)a;
				sp += 4;
			}
			sp += spinc;
		}
	} else {
		byte transRed = (byte)(background & 0xFF);
		byte transGreen = (byte)((background >> 8) & 0xFF);
		byte transBlue = (byte)((background >> 16) & 0xFF);
		final int spinc = dibBM.bmWidthBytes - srcWidth * 4;
		int sp = 3;
		for (int y = 0; y < srcHeight; ++y) {
			for (int x = 0; x < srcWidth; ++x) {
				srcData [sp] = (srcData[sp-1] == transRed && srcData[sp-2] == transGreen && srcData[sp-3] == transBlue) ? 0 : (byte)255;
				sp += 4;
			}
			sp += spinc;
		}
	}
	OS.MoveMemory (dibBM.bmBits, srcData, sizeInBytes);

	/* Stretch and free resources */
	if (srcWidth != destWidth || srcHeight != destHeight) {
		BITMAPINFOHEADER bmiHeader2 = new BITMAPINFOHEADER ();
		bmiHeader2.biSize = BITMAPINFOHEADER.sizeof;
		bmiHeader2.biWidth = destWidth;
		bmiHeader2.biHeight = -destHeight;
		bmiHeader2.biPlanes = 1;
		bmiHeader2.biBitCount = 32;
		bmiHeader2.biCompression = OS.BI_RGB;
		byte []	bmi2 = new byte[BITMAPINFOHEADER.sizeof];
		OS.MoveMemory (bmi2, bmiHeader2, BITMAPINFOHEADER.sizeof);
		long [] pBits2 = new long [1];
		long memDib2 = OS.CreateDIBSection (0, bmi2, OS.DIB_RGB_COLORS, pBits2, 0, 0);
		long memHdc2 = OS.CreateCompatibleDC (hdc);
		long oldMemBitmap2 = OS.SelectObject (memHdc2, memDib2);
		OS.SetStretchBltMode(memHdc2, OS.COLORONCOLOR);
		OS.StretchBlt (memHdc2, 0, 0, destWidth, destHeight, memHdc, 0, 0, srcWidth, srcHeight, OS.SRCCOPY);
		OS.SelectObject (memHdc2, oldMemBitmap2);
		OS.DeleteDC (memHdc2);
		OS.SelectObject (memHdc, oldMemBitmap);
		OS.DeleteDC (memHdc);
		OS.DeleteObject (memDib);
		memDib = memDib2;
	} else {
		OS.SelectObject (memHdc, oldMemBitmap);
		OS.DeleteDC (memHdc);
	}
	OS.SelectObject (srcHdc, oldSrcBitmap);
	OS.DeleteDC (srcHdc);
	OS.ReleaseDC (0, hdc);
	return memDib;
}

long createMaskFromAlpha (ImageData data, int destWidth, int destHeight) {
	int srcWidth = data.width;
	int srcHeight = data.height;
	ImageData mask = ImageData.internal_new (srcWidth, srcHeight, 1,
			new PaletteData(new RGB [] {new RGB (0, 0, 0), new RGB (0xff, 0xff, 0xff)}),
			2, null, 1, null, null, -1, -1, -1, 0, 0, 0, 0);
	int ap = 0;
	for (int y = 0; y < mask.height; y++) {
		for (int x = 0; x < mask.width; x++) {
			mask.setPixel (x, y, (data.alphaData [ap++] & 0xff) <= 127 ? 1 : 0);
		}
	}
	long hMask = OS.CreateBitmap (srcWidth, srcHeight, 1, 1, mask.data);
	if (srcWidth != destWidth || srcHeight != destHeight) {
		long hdc = OS.GetDC (0);
		long hdc1 = OS.CreateCompatibleDC (hdc);
		OS.SelectObject (hdc1, hMask);
		long hdc2 = OS.CreateCompatibleDC (hdc);
		long hMask2 = OS.CreateBitmap (destWidth, destHeight, 1, 1, null);
		OS.SelectObject (hdc2, hMask2);
		OS.SetStretchBltMode(hdc2, OS.COLORONCOLOR);
		OS.StretchBlt (hdc2, 0, 0, destWidth, destHeight, hdc1, 0, 0, srcWidth, srcHeight, OS.SRCCOPY);
		OS.DeleteDC (hdc1);
		OS.DeleteDC (hdc2);
		OS.ReleaseDC (0, hdc);
		OS.DeleteObject(hMask);
		hMask = hMask2;
	}
	return hMask;
}

long createMask (long hBitmap, int destWidth, int destHeight, int background, int transparentPixel) {
	BITMAP bm = new BITMAP ();
	OS.GetObject (hBitmap, BITMAP.sizeof, bm);
	int srcWidth = bm.bmWidth;
	int srcHeight = bm.bmHeight;
	long hMask = OS.CreateBitmap (destWidth, destHeight, 1, 1, null);
	long hDC = OS.GetDC (0);
	long hdc1 = OS.CreateCompatibleDC (hDC);
	if (background != -1) {
		OS.SelectObject (hdc1, hBitmap);

		/*
		* If the image has a palette with multiple entries having
		* the same color and one of those entries is the transparentPixel,
		* only the first entry becomes transparent. To avoid this
		* problem, temporarily change the image palette to a palette
		* where the transparentPixel is white and everything else is
		* black.
		*/
		boolean isDib = bm.bmBits != 0;
		byte[] originalColors = null;
		if (transparentPixel != -1 && isDib && bm.bmBitsPixel <= 8) {
			int maxColors = 1 << bm.bmBitsPixel;
			byte[] oldColors = new byte[maxColors * 4];
			OS.GetDIBColorTable(hdc1, 0, maxColors, oldColors);
			int offset = transparentPixel * 4;
			byte[] newColors = new byte[oldColors.length];
			newColors[offset] = (byte)0xFF;
			newColors[offset+1] = (byte)0xFF;
			newColors[offset+2] = (byte)0xFF;
			OS.SetDIBColorTable(hdc1, 0, maxColors, newColors);
			originalColors = oldColors;
			OS.SetBkColor (hdc1, 0xFFFFFF);
		} else {
			OS.SetBkColor (hdc1, background);
		}

		long hdc2 = OS.CreateCompatibleDC (hDC);
		OS.SelectObject (hdc2, hMask);
		if (destWidth != srcWidth || destHeight != srcHeight) {
			OS.SetStretchBltMode (hdc2, OS.COLORONCOLOR);
			OS.StretchBlt (hdc2, 0, 0, destWidth, destHeight, hdc1, 0, 0, srcWidth, srcHeight, OS.SRCCOPY);
		} else {
			OS.BitBlt (hdc2, 0, 0, destWidth, destHeight, hdc1, 0, 0, OS.SRCCOPY);
		}
		OS.DeleteDC (hdc2);

		/* Put back the original palette */
		if (originalColors != null) OS.SetDIBColorTable(hdc1, 0, 1 << bm.bmBitsPixel, originalColors);
	} else {
		long hOldBitmap = OS.SelectObject (hdc1, hMask);
		OS.PatBlt (hdc1, 0, 0, destWidth, destHeight, OS.BLACKNESS);
		OS.SelectObject (hdc1, hOldBitmap);
	}
	OS.ReleaseDC (0, hDC);
	OS.DeleteDC (hdc1);
	return hMask;
}

public void dispose () {
	zoomToHandle.values().stream().filter(it -> it != 0).forEach(OS::ImageList_Destroy);
	zoomToHandle.clear();
	handle = 0;
	images = null;
}

public Image get (int index) {
	return images [index];
}

public long getHandle(int targetZoom) {
	if (!zoomToHandle.containsKey(targetZoom)) {
		int scaledWidth = DPIUtil.pointToPixel(width, targetZoom);
		int scaledHeight = DPIUtil.pointToPixel(height, targetZoom);
		long newImageListHandle = OS.ImageList_Create(scaledWidth, scaledHeight, flags, 16, 16);
		int count = OS.ImageList_GetImageCount (handle);
		for (int i = 0; i < count; i++) {
			Image image = getOrClearIfDisposed(i);
			if (image != null) {
				set(i, image, i, newImageListHandle, targetZoom, null);
			} else {
				addPlaceholderImageToImageList(newImageListHandle, scaledWidth, scaledHeight);
			}
		}
		zoomToHandle.put(targetZoom, newImageListHandle);
	}
	return zoomToHandle.get(targetZoom);
}

private void addPlaceholderImageToImageList(long imageListHandle, int bitmapWidth, int bitmapHeight) {
	long hDC = OS.GetDC (0);
	if (hDC == 0) SWT.error(SWT.ERROR_NO_HANDLES);
	long placeholderBitmapHandle = OS.CreateCompatibleBitmap(hDC, bitmapWidth, bitmapHeight);
	if (placeholderBitmapHandle == 0) SWT.error(SWT.ERROR_NO_HANDLES);
	OS.ImageList_Add(imageListHandle, placeholderBitmapHandle, placeholderBitmapHandle);
	OS.DeleteObject(placeholderBitmapHandle);
	OS.ReleaseDC(0, hDC);
}

/**
 *
 * {@return size of Images in the ImageList in points}
 */
public Point getImageSize() {
	return new Point(width, height);
}

public boolean isFittingFor(int style, int width, int height) {
	return this.style == style && this.width == width && this.height == height;
}

public int indexOf (Image image) {
	int count = OS.ImageList_GetImageCount (handle);
	for (int i=0; i<count; i++) {
		Image potentialMatch = getOrClearIfDisposed(i);
		if (potentialMatch != null && potentialMatch.equals(image)) {
			return i;
		}
	}
	return -1;
}

/**
 * Stores the given image at the given index, replacing whatever is stored at that index. Passing
 * no image clears the index. The index may also address the slot right after the last one, in
 * which case a new slot is appended for the given image. Nothing happens for any other index
 * outside the list's current size.
 */
public void put (int index, Image image) {
	put(index, image, null);
}

public void put(int index, Image image, Update update) {
	if ((0 <= index && index < images.length) && (images [index] == image)) return;
	int count = OS.ImageList_GetImageCount (handle);
	if (index == count && image != null) {
		append (index, image, count, update);
		return;
	}
	if (!(0 <= index && index < count)) return;
	if (image != null) setForAllHandles(index, image, count, update);
	images [index] = image;
}

public int removeRef() {
	return --refCount;
}

private void setForAllHandles(int index, Image image, int count, Update update) {
	zoomToHandle.forEach((zoom, handle) -> set(index, image, count, handle, zoom, update));
}

private void set (int index, Image image, int count, long listHandle, int zoom, Update update) {
	long hImage = Image.win32_getHandle(image, zoom);
	int [] cx = new int [1], cy = new int [1];
	OS.ImageList_GetIconSize (listHandle, cx, cy);
	switch (image.type) {
		case SWT.BITMAP: {
			boolean replace = index != count;
			Bitmap bitmap;
			if (update == null) {
				bitmap = createBitmap(image, hImage, zoom, cx[0], cy[0], replace);
			} else {
				Update.Key key = new Update.Key(hImage, zoom, cx[0], cy[0], replace);
				bitmap = update.bitmaps.computeIfAbsent(key,
						k -> createBitmap(image, k.source(), k.zoom(), k.width(), k.height(), k.replace()));
			}
			try {
				if (replace) {
					OS.ImageList_Replace(listHandle, index, bitmap.image(), bitmap.mask());
				} else {
					OS.ImageList_Add(listHandle, bitmap.image(), bitmap.mask());
				}
			} finally {
				if (update == null) bitmap.dispose();
			}
			break;
		}
		case SWT.ICON: {
			long hIcon = copyIcon (hImage, cx [0], cy [0]);
			OS.ImageList_ReplaceIcon (listHandle, index == count ? -1 : index, hIcon);
			OS.DestroyIcon (hIcon);
			break;
		}
	}
}

private Bitmap createBitmap(Image image, long hImage, int zoom, int width, int height, boolean replace) {
	ImageData data = image.getImageData(zoom);
	int transparency = data.getTransparencyType();
	if (transparency == SWT.TRANSPARENCY_ALPHA && !isFullyTransparent(data)) {
		return new Bitmap(copyWithAlpha(hImage, -1, data.alphaData, width, height), 0);
	}

	long bitmap = copyBitmap(hImage, width, height);
	try {
		long mask = 0;
		switch (transparency) {
			case SWT.TRANSPARENCY_ALPHA:
				/* Fully transparent images render black without a mask (bug 426247). */
				mask = createMaskFromAlpha(data, width, height);
				break;
			case SWT.TRANSPARENCY_PIXEL:
				Color background = image.getBackground();
				mask = createMask(hImage, width, height, background == null ? -1 : background.handle, data.transparentPixel);
				break;
			default:
				/* Replacing an image must also overwrite the old mask, even for opaque images. */
				if (replace) mask = createMask(hImage, width, height, -1, -1);
		}
		return new Bitmap(bitmap, mask);
	} catch (RuntimeException | Error failure) {
		OS.DeleteObject(bitmap);
		throw failure;
	}
}

private static boolean isFullyTransparent(ImageData data) {
	if (data.alphaData == null) return false;
	for (byte alpha : data.alphaData) {
		if (alpha != 0) return false;
	}
	return true;
}

public int size () {
	int result = 0;
	int count = OS.ImageList_GetImageCount (handle);
	for (int i=0; i<count; i++) {
		Image image = getOrClearIfDisposed(i);
		if (image != null) {
			result++;
		}
	}
	return result;
}
}
