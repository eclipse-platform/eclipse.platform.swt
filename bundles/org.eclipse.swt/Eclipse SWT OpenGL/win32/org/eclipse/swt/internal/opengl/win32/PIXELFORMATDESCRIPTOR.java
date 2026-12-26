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
package org.eclipse.swt.internal.opengl.win32;

import static com.microsoft.windows.PIXELFORMATDESCRIPTOR.*;

import java.lang.foreign.*;

public class PIXELFORMATDESCRIPTOR {
	public short nSize;
	public short nVersion;
	public int dwFlags;
	public byte iPixelType;
	public byte cColorBits;
	public byte cRedBits;
	public byte cRedShift;
	public byte cGreenBits;
	public byte cGreenShift;
	public byte cBlueBits;
	public byte cBlueShift;
	public byte cAlphaBits;
	public byte cAlphaShift;
	public byte cAccumBits;
	public byte cAccumRedBits;
	public byte cAccumGreenBits;
	public byte cAccumBlueBits;
	public byte cAccumAlphaBits;
	public byte cDepthBits;
	public byte cStencilBits;
	public byte cAuxBuffers;
	public byte iLayerType;
	public byte bReserved;
	public int dwLayerMask;
	public int dwVisibleMask;
	public int dwDamageMask;
	public static final int sizeof = (int) com.microsoft.windows.PIXELFORMATDESCRIPTOR.sizeof();

	public MemorySegment writeToMemorySegment(Arena arena) {
		MemorySegment segment = arena.allocate(com.microsoft.windows.PIXELFORMATDESCRIPTOR.layout());
		nSize(segment, nSize);
		nVersion(segment, nVersion);
		dwFlags(segment, dwFlags);
		iPixelType(segment, iPixelType);
		cColorBits(segment, cColorBits);
		cRedBits(segment, cRedBits);
		cRedShift(segment, cRedShift);
		cGreenBits(segment, cGreenBits);
		cGreenShift(segment, cGreenShift);
		cBlueBits(segment, cBlueBits);
		cBlueShift(segment, cBlueShift);
		cAlphaBits(segment, cAlphaBits);
		cAlphaShift(segment, cAlphaShift);
		cAccumBits(segment, cAccumBits);
		cAccumRedBits(segment, cAccumRedBits);
		cAccumGreenBits(segment, cAccumGreenBits);
		cAccumBlueBits(segment, cAccumBlueBits);
		cAccumAlphaBits(segment, cAccumAlphaBits);
		cDepthBits(segment, cDepthBits);
		cStencilBits(segment, cStencilBits);
		cAuxBuffers(segment, cAuxBuffers);
		iLayerType(segment, iLayerType);
		bReserved(segment, bReserved);
		dwLayerMask(segment, dwLayerMask);
		dwVisibleMask(segment, dwVisibleMask);
		dwDamageMask(segment, dwDamageMask);

		return segment;
	}

	public void readFromMemorySegment(MemorySegment segment) {
		nSize = nSize(segment);
		nVersion = nVersion(segment);
		dwFlags = dwFlags(segment);
		iPixelType = iPixelType(segment);
		cColorBits = cColorBits(segment);
		cRedBits = cRedBits(segment);
		cRedShift = cRedShift(segment);
		cGreenBits = cGreenBits(segment);
		cGreenShift = cGreenShift(segment);
		cBlueBits = cBlueBits(segment);
		cBlueShift = cBlueShift(segment);
		cAlphaBits = cAlphaBits(segment);
		cAlphaShift = cAlphaShift(segment);
		cAccumBits = cAccumBits(segment);
		cAccumRedBits = cAccumRedBits(segment);
		cAccumGreenBits = cAccumGreenBits(segment);
		cAccumBlueBits = cAccumBlueBits(segment);
		cAccumAlphaBits = cAccumAlphaBits(segment);
		cDepthBits = cDepthBits(segment);
		cStencilBits = cStencilBits(segment);
		cAuxBuffers = cAuxBuffers(segment);
		iLayerType = iLayerType(segment);
		bReserved = bReserved(segment);
		dwLayerMask = dwLayerMask(segment);
		dwVisibleMask = dwVisibleMask(segment);
		dwDamageMask = dwDamageMask(segment);
	}
}
