/*******************************************************************************
 * Copyright (c) 2000, 2012 IBM Corporation and others.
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

import java.lang.foreign.*;

import org.eclipse.swt.internal.*;

import com.microsoft.windows.*;

public class WGL extends Platform {

	public static final int PFD_TYPE_RGBA        = 0;
	public static final int PFD_MAIN_PLANE       = 0;
	public static final int PFD_DOUBLEBUFFER            = 0x00000001;
	public static final int PFD_STEREO                  = 0x00000002;
	public static final int PFD_DRAW_TO_WINDOW          = 0x00000004;
	public static final int PFD_SUPPORT_OPENGL          = 0x00000020;

/**
 * @param hdc cast=(HDC)
 * @param ppfd flags=no_out
 */
	public static final int ChoosePixelFormat(long hdc, PIXELFORMATDESCRIPTOR ppfd) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment p_hdc = MemorySegment.ofAddress(hdc);
			MemorySegment p_ppfd = ppfd.writeToMemorySegment(arena);
			return WinGDI.ChoosePixelFormat(p_hdc, p_ppfd);
		}
	}

/**
 * @param hdc cast=(HDC)
 * @param ppfd flags=no_in
 */
	public static final int DescribePixelFormat(long hdc, int iPixelFormat, int nBytes, PIXELFORMATDESCRIPTOR ppfd) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment p_hdc = MemorySegment.ofAddress(hdc);
			MemorySegment p_ppfd = ppfd.writeToMemorySegment(arena);
			int status = WinGDI.DescribePixelFormat(p_hdc, iPixelFormat, nBytes, p_ppfd);
			ppfd.readFromMemorySegment(p_ppfd);
			return status;
		}
	}

/**
 * @param hdc cast=(HDC)
 * @param ppfd flags=no_out
 */
	public static final boolean SetPixelFormat(long hdc, int iPixelFormat, PIXELFORMATDESCRIPTOR ppfd) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment p_hdc = MemorySegment.ofAddress(hdc);
			MemorySegment p_ppfd = ppfd.writeToMemorySegment(arena);
			int bool = WinGDI.SetPixelFormat(p_hdc, iPixelFormat, p_ppfd);
			return bool != 0;
		}
	}

/** @param hdc cast=(HDC) */
	public static final void SwapBuffers(long hdc) {
		MemorySegment p_hdc = MemorySegment.ofAddress(hdc);
		WinGDI.SwapBuffers(p_hdc);
	}

/** @param hdc cast=(HDC) */
	public static final long wglCreateContext(long hdc) {
		MemorySegment p_hdc = MemorySegment.ofAddress(hdc);
		MemorySegment hglrc = WinGDI.wglCreateContext(p_hdc);
		return hglrc.address();
	}

/** @param hglrc cast=(HGLRC) */
	public static final void wglDeleteContext(long hglrc) {
		MemorySegment p_hglrc = MemorySegment.ofAddress(hglrc);
		WinGDI.wglDeleteContext(p_hglrc);
	}

	public static final long wglGetCurrentContext() {
		MemorySegment hglrc = WinGDI.wglGetCurrentContext();
		return hglrc.address();
	}

/**
 * @param hdc cast=(HDC)
 * @param hglrc cast=(HGLRC)
 */
	public static final void wglMakeCurrent(long hdc, long hglrc) {
		MemorySegment p_hdc = MemorySegment.ofAddress(hdc);
		MemorySegment p_hglrc = MemorySegment.ofAddress(hglrc);
		WinGDI.wglMakeCurrent(p_hdc, p_hglrc);
	}

/**
 * @param hglrc1 cast=(HGLRC)
 * @param hglrc2 cast=(HGLRC)
 */
	public static final void wglShareLists(long hglrc1, long hglrc2) {
		MemorySegment p_hglrc1 = MemorySegment.ofAddress(hglrc1);
		MemorySegment p_hglrc2 = MemorySegment.ofAddress(hglrc2);
		WinGDI.wglShareLists(p_hglrc1, p_hglrc2);
	}

}
