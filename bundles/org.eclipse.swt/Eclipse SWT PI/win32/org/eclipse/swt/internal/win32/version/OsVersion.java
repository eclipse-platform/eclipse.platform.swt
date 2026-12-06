/*******************************************************************************
 * Copyright (c) 2025, 2026 Vector Informatik GmbH and others.
 *
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/
package org.eclipse.swt.internal.win32.version;

import java.lang.foreign.*;
import java.lang.invoke.*;

import org.eclipse.swt.internal.*;

import com.microsoft.windows.*;

/**
 * A separate library only for checking the Windows build version. Required as the general
 * OS library may not be loadable with linkage errors when executed on an unsupported Windows
 * build, such that a version check cannot be performed successfully, but a a linkage error
 * will occur instead. This library only adapts a single OS method that can always be loaded,
 * thus ensuring that the version check can always be executed.
 *
*/
public class OsVersion extends Platform {

	private static final MethodHandle RTL_GET_VERSION;

	static {
		// jextract has difficulties to generate bindings for that kernel method
		MemorySegment symbol = SymbolLookup.libraryLookup("ntdll.dll", Arena.global()).findOrThrow("RtlGetVersion");
		// NTSTATUS RtlGetVersion(PRTL_OSVERSIONINFOW lpVersionInformation)
		FunctionDescriptor descriptor = FunctionDescriptor.of(//
				ValueLayout.JAVA_INT, // Return: NTSTATUS (0 = STATUS_SUCCESS)
				ValueLayout.ADDRESS // Param: Pointer to OSVERSIONINFOW
		);
		RTL_GET_VERSION = Linker.nativeLinker().downcallHandle(symbol, descriptor);
	}

	/**
	 * Always reports the correct build number, regardless of manifest and
	 * compatibility GUIDs. Note that build number alone is sufficient to
	 * identify Windows version.
	 */
	private static final int WIN32_BUILD = getCurrentOsVersion();

	/**
	 * Values taken from
	 * https://en.wikipedia.org/wiki/List_of_Microsoft_Windows_versions
	 */
	private static final int WIN10_1607 = 14393;
	public static final boolean IS_WIN10_1809 = WIN32_BUILD >= 17763; // "Windows 10 October 2018 Update"
	public static final boolean IS_WIN10_2004 = WIN32_BUILD >= 19041; // "Windows 10 May 2020 Update"
	public static final boolean IS_WIN11_21H2 = WIN32_BUILD >= 22000; // Initial Windows 11 release

	/**
	 * The minimum supported Windows build version for using this SWT version
	 */
	private static final int MINIMUM_COMPATIBLE_BUILD = WIN10_1607;

	private static final String DISABLE_WINDOWS_VERSION_CHECK_PROPERTY = "swt.disableWindowsVersionCheck";

	@SuppressWarnings("static-access")
	private static int getCurrentOsVersion() {
		/*
		 * Starting with Windows 10, GetVersionEx() lies about version unless
		 * application manifest has a proper entry. RtlGetVersion() always reports true
		 * version.
		 */
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment osVersionInfo = arena.allocate(RTL_OSVERSIONINFOW.layout());
			int status = (int) RTL_GET_VERSION.invokeExact(osVersionInfo);
			if (0 == status) {
				return RTL_OSVERSIONINFOW.dwBuildNumber(osVersionInfo);
			} else {
				System.err.println("SWT: OS: Failed to detect Windows build number");
				return 0;
			}
		} catch (Throwable e) {
			throw new RuntimeException("Failed to invoke RtlGetVersion", e);
		}
	}

	public static void checkCompatibleWindowsVersion() {
		String disableVersionCheckPropertyValue = System.getProperty(DISABLE_WINDOWS_VERSION_CHECK_PROPERTY,
				Boolean.FALSE.toString());
		boolean versionCheckDisabled = "".equals(disableVersionCheckPropertyValue)
				|| Boolean.TRUE.toString().equalsIgnoreCase(disableVersionCheckPropertyValue);
		if (!versionCheckDisabled && WIN32_BUILD < MINIMUM_COMPATIBLE_BUILD) {
			System.err.println(String.format("Incompatible OS: Minimum Windows build version is %s but current is %s",
					MINIMUM_COMPATIBLE_BUILD, WIN32_BUILD));
			System.exit(1);
		}
	}
}
