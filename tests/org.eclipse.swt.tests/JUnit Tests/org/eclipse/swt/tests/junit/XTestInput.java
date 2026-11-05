/*******************************************************************************
 * Copyright (c) 2026 vogella GmbH and others.
 *
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Lars Vogel - initial API and implementation
 *******************************************************************************/
package org.eclipse.swt.tests.junit;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

/**
 * Real pointer and key input through the X server's XTest extension, which unlike
 * Display.post also holds the button for the motion events that follow a press.
 */
final class XTestInput implements AutoCloseable {
	private static final long XK_ESCAPE = 0xff1b;

	private final MemorySegment display;
	private final MethodHandle fakeMotion;
	private final MethodHandle fakeButton;
	private final MethodHandle fakeKey;
	private final MethodHandle keysymToKeycode;
	private final MethodHandle flush;
	private final MethodHandle closeDisplay;
	private boolean buttonDown;

	private XTestInput(MemorySegment display, SymbolLookup x11, SymbolLookup xtst) {
		Linker linker = Linker.nativeLinker();
		this.display = display;
		fakeMotion = linker.downcallHandle(xtst.find("XTestFakeMotionEvent").orElseThrow(), FunctionDescriptor.of(ValueLayout.JAVA_INT,
				ValueLayout.ADDRESS, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG));
		fakeButton = linker.downcallHandle(xtst.find("XTestFakeButtonEvent").orElseThrow(), FunctionDescriptor.of(ValueLayout.JAVA_INT,
				ValueLayout.ADDRESS, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG));
		fakeKey = linker.downcallHandle(xtst.find("XTestFakeKeyEvent").orElseThrow(), FunctionDescriptor.of(ValueLayout.JAVA_INT,
				ValueLayout.ADDRESS, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG));
		keysymToKeycode = linker.downcallHandle(x11.find("XKeysymToKeycode").orElseThrow(),
				FunctionDescriptor.of(ValueLayout.JAVA_BYTE, ValueLayout.ADDRESS, ValueLayout.JAVA_LONG));
		flush = linker.downcallHandle(x11.find("XFlush").orElseThrow(), FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS));
		closeDisplay = linker.downcallHandle(x11.find("XCloseDisplay").orElseThrow(), FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS));
	}

	/** Opens a connection to the X server of DISPLAY, or returns null if XTest is not available. */
	static XTestInput open() {
		try {
			SymbolLookup x11 = SymbolLookup.libraryLookup("libX11.so.6", Arena.global());
			SymbolLookup xtst = SymbolLookup.libraryLookup("libXtst.so.6", Arena.global());
			MethodHandle openDisplay = Linker.nativeLinker().downcallHandle(x11.find("XOpenDisplay").orElseThrow(),
					FunctionDescriptor.of(ValueLayout.ADDRESS, ValueLayout.ADDRESS));
			MemorySegment display = (MemorySegment) openDisplay.invokeExact(MemorySegment.NULL);
			return display.equals(MemorySegment.NULL) ? null : new XTestInput(display, x11, xtst);
		} catch (Throwable e) {
			return null;
		}
	}

	void move(int x, int y) {
		call(() -> {
			int _ = (int) fakeMotion.invokeExact(display, -1, x, y, 0L);
		});
	}

	void button(boolean down) {
		buttonDown = down;
		call(() -> {
			int _ = (int) fakeButton.invokeExact(display, 1, down ? 1 : 0, 0L);
		});
	}

	void escape() {
		call(() -> {
			int keycode = Byte.toUnsignedInt((byte) keysymToKeycode.invokeExact(display, XK_ESCAPE));
			int _ = (int) fakeKey.invokeExact(display, keycode, 1, 0L);
			int _ = (int) fakeKey.invokeExact(display, keycode, 0, 0L);
		});
	}

	/** Presses at a display point, optionally presses Escape, then moves past the drag threshold and releases. */
	void pressMoveRelease(int x, int y, boolean escapeWhileHeld) throws InterruptedException {
		move(x, y);
		SwtTestUtil.processEvents(100, null);
		button(true);
		SwtTestUtil.processEvents(100, null);
		if (escapeWhileHeld) {
			escape();
			SwtTestUtil.processEvents(100, null);
		}
		for (int i = 1; i <= 6; i++) {
			move(x, y + 4 * i);
			SwtTestUtil.processEvents(30, null);
		}
		SwtTestUtil.processEvents(200, null);
		button(false);
		SwtTestUtil.processEvents(200, null);
	}

	@Override
	public void close() {
		if (buttonDown) button(false);
		try {
			int _ = (int) closeDisplay.invokeExact(display);
		} catch (Throwable e) {
			throw new IllegalStateException(e);
		}
	}

	private interface NativeCall {
		void run() throws Throwable;
	}

	private void call(NativeCall action) {
		try {
			action.run();
			int _ = (int) flush.invokeExact(display);
		} catch (Throwable e) {
			throw new IllegalStateException(e);
		}
	}
}
