package org.eclipse.swt.widgets;

import static org.eclipse.swt.internal.DPIUtil.setMonitorSpecificScaling;
import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.*;

import org.eclipse.swt.*;
import org.eclipse.swt.graphics.*;
import org.eclipse.swt.internal.*;
import org.eclipse.swt.internal.win32.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;

@ExtendWith(PlatformSpecificExecutionExtension.class)
@ExtendWith(ResetMonitorSpecificScalingExtension.class)
class DisplayWin32Test {

	@Test
	public void monitorSpecificScaling_activate() {
		setMonitorSpecificScaling(true);
		Display display = Display.getDefault();
		assertTrue(display.isRescalingAtRuntime());

		assertExpectedDpiAwareness(OS.DPI_AWARENESS_CONTEXT_PER_MONITOR_AWARE_V2);
	}

	private static void assertExpectedDpiAwareness(long expected) {
		long currentDpiAwareness = OS.GetThreadDpiAwarenessContext();
		boolean hasExpectedDpiAwareness = OS.AreDpiAwarenessContextsEqual(expected,currentDpiAwareness);
		assertTrue(hasExpectedDpiAwareness, "unexpected DPI awareness: " + currentDpiAwareness);
	}

	@Test
	public void monitorSpecificScaling_deactivate() {
		setMonitorSpecificScaling(false);
		Display display = Display.getDefault();
		assertFalse(display.isRescalingAtRuntime());
		assertExpectedDpiAwareness(OS.DPI_AWARENESS_CONTEXT_SYSTEM_AWARE);
	}

	@Test
	public void monitorSpecificScaling_postMouseMoveFromNonUiThread() throws Exception {
		setMonitorSpecificScaling(true);
		Display display = Display.getDefault();
		Point cursor = display.getCursorLocation();
		Event event = new Event();
		event.type = SWT.MouseMove;
		event.x = cursor.x;
		event.y = cursor.y;
		CompletableFuture<Boolean> posted = CompletableFuture.supplyAsync(() -> display.post(event));
		assertTrue(posted.get(5, TimeUnit.SECONDS));
	}

	@Test
	public void monitorSpecificScaling_withCustomDpiAwareness() {
		System.setProperty(Win32DPIUtils.CUSTOM_DPI_AWARENESS_PROPERTY, "System");
		try {
			setMonitorSpecificScaling(true);
			Display display = Display.getDefault();
			assertFalse(display.isRescalingAtRuntime());
			assertExpectedDpiAwareness(OS.DPI_AWARENESS_CONTEXT_SYSTEM_AWARE);
		} finally {
			System.clearProperty(Win32DPIUtils.CUSTOM_DPI_AWARENESS_PROPERTY);
		}
	}

	@Test
	public void customDpiAwareness_System() {
		System.setProperty(Win32DPIUtils.CUSTOM_DPI_AWARENESS_PROPERTY, "System");
		try {
			Display.getDefault();
			assertExpectedDpiAwareness(OS.DPI_AWARENESS_CONTEXT_SYSTEM_AWARE);
		} finally {
			System.clearProperty(Win32DPIUtils.CUSTOM_DPI_AWARENESS_PROPERTY);
		}
	}

	@Test
	public void customDpiAwareness_PerMonitorV2() {
		System.setProperty(Win32DPIUtils.CUSTOM_DPI_AWARENESS_PROPERTY, "PerMonitorV2");
		try {
			Display.getDefault();
			assertExpectedDpiAwareness(OS.DPI_AWARENESS_CONTEXT_PER_MONITOR_AWARE_V2);
		} finally {
			System.clearProperty(Win32DPIUtils.CUSTOM_DPI_AWARENESS_PROPERTY);
		}
	}

	@Test
	@SuppressWarnings("removal")
	public void setRescaleAtRuntime_activate() {
		Display display = Display.getDefault();
		display.setRescalingAtRuntime(true);
		assertTrue(display.isRescalingAtRuntime());
		assertExpectedDpiAwareness(OS.DPI_AWARENESS_CONTEXT_PER_MONITOR_AWARE_V2);
	}

	@Test
	@SuppressWarnings("removal")
	public void setRescaleAtRuntime_deactivate() {
		Display display = Display.getDefault();
		display.setRescalingAtRuntime(false);
		assertFalse(display.isRescalingAtRuntime());
		assertExpectedDpiAwareness(OS.DPI_AWARENESS_CONTEXT_SYSTEM_AWARE);
	}

	@Test
	@SuppressWarnings("removal")
	public void setRescaleAtRuntime_toggling() {
		Display display = Display.getDefault();
		display.setRescalingAtRuntime(false);
		assertFalse(display.isRescalingAtRuntime());
		assertExpectedDpiAwareness(OS.DPI_AWARENESS_CONTEXT_SYSTEM_AWARE);
		display.setRescalingAtRuntime(true);
		assertTrue(display.isRescalingAtRuntime());
		assertExpectedDpiAwareness(OS.DPI_AWARENESS_CONTEXT_PER_MONITOR_AWARE_V2);
		display.setRescalingAtRuntime(false);
		assertFalse(display.isRescalingAtRuntime());
		assertExpectedDpiAwareness(OS.DPI_AWARENESS_CONTEXT_SYSTEM_AWARE);
	}

	// https://github.com/eclipse-platform/eclipse.platform.swt/issues/3530
	@Test
	public void getBoundsAndGetClientAreaUseZoomOfPrimaryMonitor_MatchingGCZoom() throws Exception {
		Display display = Display.getDefault();

		DPIUtil.setDeviceZoom(200); // must not be considered
		Rectangle bounds1 = display.getBounds();
		Rectangle clientArea1 = display.getClientArea();
		DPIUtil.setDeviceZoom(100); // must not be considered
		Rectangle bounds2 = display.getBounds();
		Rectangle clientArea2 = display.getClientArea();

		assertEquals(bounds2.width, bounds1.width);
		assertEquals(clientArea2.width, clientArea1.width);

		GC gc = new GC(display);
		assertEquals(display.getPrimaryMonitor().getZoom(), gc.getGCData().nativeZoom);
	}

	// https://github.com/eclipse-platform/eclipse.platform.swt/issues/4072
	@Test
	public void emptyAppName_doesNotSetAppUserModelID() {
		final int STARTF_TITLEISAPPID = 0x1000;
		String originalAppName = Display.getAppName();
		Display.setAppName("");
		try {
			Display.getDefault();
			// A restarted process inherits the startup info and may crash on an empty ID in it
			STARTUPINFO startupInfo = new STARTUPINFO();
			startupInfo.cb = STARTUPINFO.sizeof;
			OS.GetStartupInfo(startupInfo);
			assertEquals(0, startupInfo.dwFlags & STARTF_TITLEISAPPID, "empty app name was set as app user model ID");
		} finally {
			Display.setAppName(originalAppName);
		}
	}

}
