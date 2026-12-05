/*******************************************************************************
 * Copyright (c) 2026 Aleksandar Kurtakov and others. All rights reserved.
 * The contents of this file are made available under the terms
 * of the GNU Lesser General Public License (LGPL) Version 2.1 that
 * accompanies this distribution (lgpl-v21.txt).  The LGPL is also
 * available at http://www.gnu.org/licenses/lgpl.html.  If the version
 * of the LGPL at http://www.gnu.org is different to the version of
 * the LGPL accompanying this distribution and there is any conflict
 * between the two license versions, the terms of the LGPL accompanying
 * this distribution shall govern.
 *
 * Contributors:
 *     Aleksandar Kurtakov - initial API and implementation
 *******************************************************************************/
package org.eclipse.swt.internal.webkit;

import static java.lang.foreign.ValueLayout.*;

import java.lang.foreign.*;
import java.lang.invoke.*;
import java.nio.charset.*;
import java.util.*;

import org.eclipse.swt.internal.Callback;
import org.eclipse.swt.internal.gtk.*;

/**
 * Bindings for WebKitGTK, libsoup and JavaScriptCore, called through the
 * Foreign Function &amp; Memory API.
 * <p>
 * The downcall handle of a function is created on its first call, in a holder
 * class of the function. A function missing from the installed WebKitGTK version
 * returns <code>0</code>/<code>false</code> and does nothing, as the former JNI
 * glue did.
 * </p>
 * <p>
 * An exception thrown by a {@link Callback} that runs during a call is thrown
 * when the call returns, as with JNI.
 * </p>
 */
public class WebKitFFM {

	private static final Linker LINKER = Linker.nativeLinker();

	/**
	 * Calls a JNI native method, which throws the exception that a {@link Callback} running
	 * during a downcall left pending. Unlike the return from a JNI native method, the return
	 * from a downcall does not throw it, and in compiled code it would be thrown later in
	 * unrelated code.
	 */
	private static final MethodHandle CHECK_EXCEPTION;
	static {
		try {
			CHECK_EXCEPTION = MethodHandles.dropReturn(MethodHandles.lookup().findStatic(Callback.class, "getEntryCount", MethodType.methodType(int.class)));
		} catch (ReflectiveOperationException e) {
			throw new ExceptionInInitializerError(e);
		}
	}

	/** Symbols of the loaded WebKitGTK library and its dependencies, or <code>null</code>. */
	private static final SymbolLookup LOOKUP = loadWebKit();

	public static final boolean LibraryLoaded = LOOKUP != null;

	static {
		String swt_lib_versions = OS.getEnvironmentalVariable (OS.SWT_LIB_VERSIONS); // Note, this is read in multiple places.
		if (swt_lib_versions != null && swt_lib_versions.equals("1")) {
			System.out.println("SWT_LIB  WebKitGTK:" + webkit_get_major_version() + "." + webkit_get_minor_version() + "."
					+ webkit_get_micro_version() + " (FFM)");
		}
	}

	/** Constants */
	public static final int kJSTypeUndefined = 0;
	public static final int kJSTypeNull = 1;
	public static final int kJSTypeBoolean = 2;
	public static final int kJSTypeNumber = 3;
	public static final int kJSTypeString = 4;
	public static final int kJSTypeObject = 5;
	public static final int WEBKIT_DOWNLOAD_STATUS_ERROR = -1;
	public static final int WEBKIT_DOWNLOAD_STATUS_CANCELLED = 2;
	public static final int WEBKIT_DOWNLOAD_STATUS_FINISHED = 3;

	public static final int WEBKIT2_LOAD_STARTED = 0;
	public static final int WEBKIT2_LOAD_REDIRECTED = 1;
	public static final int WEBKIT2_LOAD_COMMITTED = 2;
	public static final int WEBKIT2_LOAD_FINISHED = 3;

	public static final int WEBKIT_WEB_PROCESS_CRASHED = 0;
	public static final int WEBKIT_WEB_PROCESS_EXCEEDED_MEMORY_LIMIT = 1;
	public static final int WEBKIT_WEB_PROCESS_TERMINATED_BY_API = 2;

	public static final int WEBKIT_POLICY_DECISION_TYPE_NAVIGATION_ACTION = 0;
	public static final int WEBKIT_POLICY_DECISION_TYPE_NEW_WINDOW_ACTION = 1;
	public static final int WEBKIT_POLICY_DECISION_TYPE_RESPONSE = 2;

	public static final int WEBKIT_CREDENTIAL_PERSISTENCE_NONE = 0;
	public static final int WEBKIT_CREDENTIAL_PERSISTENCE_FOR_SESSION = 1;
	public static final int WEBKIT_CREDENTIAL_PERSISTENCE_PERMANENT = 2;

	public static final int WEBKIT_TLS_ERRORS_POLICY_IGNORE = 0;

	public static final int G_TLS_CERTIFICATE_NO_FLAGS = 0;
	public static final int G_TLS_CERTIFICATE_UNKNOWN_CA = 1 << 0;
	public static final int G_TLS_CERTIFICATE_BAD_IDENTITY = 1 << 1;
	public static final int G_TLS_CERTIFICATE_NOT_ACTIVATED = 1 << 2;
	public static final int G_TLS_CERTIFICATE_EXPIRED = 1 << 3;
	public static final int G_TLS_CERTIFICATE_REVOKED = 1 << 4;
	public static final int G_TLS_CERTIFICATE_INSECURE = 1 << 5;
	public static final int G_TLS_CERTIFICATE_GENERIC_ERROR = 1 << 6;
	public static final int G_TLS_CERTIFICATE_VALIDATE_ALL = 0x7f;

	public static final int WEBKIT_WEBSITE_DATA_COOKIES = GTK.GTK4 ? 64 : 1 << 8;

	public static final int WEBKIT_USER_SCRIPT_INJECT_AT_DOCUMENT_START = 0;
	public static final int WEBKIT_USER_CONTENT_INJECT_TOP_FRAME = 1;

	public static final int G_MAXUINT = 65535;
	public static final int WEBKIT_FIND_OPTIONS_WRAP_AROUND = 1 << 4;

	/** Signals */

	// Authentication.
	public static final byte[] authenticate = ascii ("authenticate"); // $NON-NLS-1$

	// TLS load failure signal
	public static final byte[] load_failed_with_tls_errors = ascii ("load-failed-with-tls-errors"); // $NON-NLS-1$

	// Close webview
	public static final byte[] close = ascii ("close"); // $NON-NLS-1$

	// Context menu signals.
	public static final byte[] context_menu = ascii ("context-menu"); // $NON-NLS-1$

	// Create webView
	public static final byte[] create = ascii ("create"); // $NON-NLS-1$

	// Policy decision signals.
	public static final byte[] decide_policy = ascii ("decide-policy"); // $NON-NLS-1$
	public static final byte[] decide_destination = ascii ("decide-destination"); // $NON-NLS-1$

	// Download signal
	public static final byte[] download_started = ascii ("download-started"); // $NON-NLS-1$
	public static final byte[] failed = ascii ("failed"); // $NON-NLS-1$
	public static final byte[] finished = ascii ("finished"); // $NON-NLS-1$

	// Status text signals
	public static final byte[] mouse_target_changed = ascii ("mouse-target-changed"); // $NON-NLS-1$

	// Load changed/page reload.
	public static final byte[] load_changed = ascii ("load-changed"); // $NON-NLS-1$

	// Load progress/estimation/notification mechanism.
	public static final byte[] notify_estimated_load_progress = ascii ("notify::estimated-load-progress"); // $NON-NLS-1$

	// Notify that the webpage title has changed.
	public static final byte[] notify_title = ascii ("notify::title"); // $NON-NLS-1$

	// Signal to indicate when the view should be shown to user. I.e, page load is complete.
	public static final byte[] ready_to_show = ascii ("ready-to-show"); // $NON-NLS-1$

	// The web process crashed, exceeded its memory limit or was terminated by API.
	public static final byte[] web_process_terminated = ascii ("web-process-terminated"); // $NON-NLS-1$

	/** Properties: */
	// GTK3: https://webkitgtk.org/reference/webkit2gtk/stable/class.Settings.html#properties
	// GTK4: https://webkitgtk.org/reference/webkitgtk/stable/class.Settings.html#properties
	//
	// Developer Note:
	// - Webkit2 documentation doesn't explicitly say if g_object_(set|get) is safe to use, but
	//   I've confirmed with webkitgtk+ developers on IRC (freenode#webkitgtk+ <mcatanzaro>) that it is in fact still
	//   safe to use g_object_(set|get) for updating properties.
	//   Note:
	//    - On webkit2 you can also use the newly introduced functions for getting/setting settings as well as g_object_set().
	public static final byte[] default_charset = ascii ("default-charset"); // $NON-NLS-1$

	public static final byte[] enable_javascript = ascii ("enable-javascript"); // $NON-NLS-1$
	public static final byte[] enable_developer_extras = ascii ("enable-developer-extras");

	public static final byte[] enable_webgl = ascii("enable-webgl"); // $NON-NLS-1$

	public static final byte[] hardware_acceleration_policy = ascii("hardware-acceleration-policy"); // $NON-NLS-1$

	public static final byte[] enable_back_forward_navigation_gestures = ascii("enable-back-forward-navigation-gestures"); // $NON-NLS-1$

	// Since 2.14
	public static final byte[] allow_universal_access_from_file_urls = ascii ("allow-universal-access-from-file-urls"); // $NON-NLS-1$

	public static final byte[] user_agent = ascii ("user-agent"); // $NON-NLS-1$

	public static final byte[] javascript_can_open_windows_automatically = ascii ("javascript-can-open-windows-automatically");

	public static final byte[] locationbar_visible = ascii ("locationbar-visible"); // $NON-NLS-1$
	public static final byte[] menubar_visible = ascii ("menubar-visible"); // $NON-NLS-1$
	public static final byte[] statusbar_visible = ascii ("statusbar-visible"); // $NON-NLS-1$
	public static final byte[] toolbar_visible = ascii ("toolbar-visible"); // $NON-NLS-1$

	/** @return <code>name</code> as a NUL-terminated ASCII C string */
	private static byte[] ascii(String name) {
		return Arrays.copyOf(name.getBytes(StandardCharsets.US_ASCII), name.length() + 1);
	}

	private static SymbolLookup loadWebKit() {
		String[] names = GTK.GTK4
				? new String[] {"libwebkitgtk-6.0.so.4"}
				: new String[] {"libwebkit2gtk-4.1.so.0" /* libsoup3 */, "libwebkit2gtk-4.0.so.37" /* libsoup2 */};
		for (String name : names) {
			try {
				return SymbolLookup.libraryLookup(name, Arena.global());
			} catch (IllegalArgumentException e) {
				// not installed, try the next one
			}
		}
		return null;
	}

	/**
	 * @return the downcall handle of the function, or a handle that does nothing and
	 * returns <code>0</code> if the function is not available
	 */
	private static MethodHandle downcall(String name, FunctionDescriptor descriptor) {
		MemorySegment address = LOOKUP == null ? null : LOOKUP.find(name).orElse(null);
		if (address == null) return MethodHandles.empty(descriptor.toMethodType());
		MethodHandle handle = LINKER.downcallHandle(address, descriptor);
		Class<?> returnType = handle.type().returnType();
		MethodHandle filter = returnType == void.class ? CHECK_EXCEPTION
				: MethodHandles.foldArguments(MethodHandles.identity(returnType), CHECK_EXCEPTION);
		return MethodHandles.filterReturnValue(handle, filter);
	}

	private static final MemoryLayout GDK_RECTANGLE = MemoryLayout.structLayout(JAVA_INT, JAVA_INT, JAVA_INT, JAVA_INT);

	/** A NUL-terminated C string or buffer with the contents of <code>bytes</code>, or {@link MemorySegment#NULL}. */
	private static MemorySegment bytes(Arena arena, byte[] bytes) {
		return bytes == null ? MemorySegment.NULL : arena.allocateFrom(JAVA_BYTE, bytes);
	}

	private static MemorySegment longs(Arena arena, long[] longs) {
		return longs == null ? MemorySegment.NULL : arena.allocateFrom(JAVA_LONG, longs);
	}

	private static void copyBack(MemorySegment segment, byte[] bytes) {
		if (bytes != null) MemorySegment.copy(segment, JAVA_BYTE, 0, bytes, 0, bytes.length);
	}

	private static void copyBack(MemorySegment segment, long[] longs) {
		if (longs != null) MemorySegment.copy(segment, JAVA_LONG, 0, longs, 0, longs.length);
	}

	private static void read(MemorySegment segment, GdkRectangle rectangle) {
		rectangle.x = segment.getAtIndex(JAVA_INT, 0);
		rectangle.y = segment.getAtIndex(JAVA_INT, 1);
		rectangle.width = segment.getAtIndex(JAVA_INT, 2);
		rectangle.height = segment.getAtIndex(JAVA_INT, 3);
	}

	private static RuntimeException rethrow(Throwable t) {
		if (t instanceof RuntimeException e) return e;
		if (t instanceof Error e) throw e;
		return new RuntimeException(t);
	}

	/* Holder classes of the downcall handles, so that a handle is created on the first call of its function. */
	private static final class JSObjectGetProperty { static final MethodHandle H = downcall("JSObjectGetProperty", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class JSObjectGetPropertyAtIndex { static final MethodHandle H = downcall("JSObjectGetPropertyAtIndex", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_INT, JAVA_LONG)); }
	private static final class JSStringCreateWithUTF8CString { static final MethodHandle H = downcall("JSStringCreateWithUTF8CString", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class JSStringGetMaximumUTF8CStringSize { static final MethodHandle H = downcall("JSStringGetMaximumUTF8CStringSize", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class JSStringGetUTF8CString { static final MethodHandle H = downcall("JSStringGetUTF8CString", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class JSStringRelease { static final MethodHandle H = downcall("JSStringRelease", FunctionDescriptor.ofVoid(JAVA_LONG)); }
	private static final class webkit_javascript_result_unref { static final MethodHandle H = downcall("webkit_javascript_result_unref", FunctionDescriptor.ofVoid(JAVA_LONG)); }
	private static final class JSValueGetType { static final MethodHandle H = downcall("JSValueGetType", FunctionDescriptor.of(JAVA_INT, JAVA_LONG, JAVA_LONG)); }
	private static final class JSValueToNumber { static final MethodHandle H = downcall("JSValueToNumber", FunctionDescriptor.of(JAVA_DOUBLE, JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class JSValueToStringCopy { static final MethodHandle H = downcall("JSValueToStringCopy", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class soup_cookie_get_name { static final MethodHandle H = downcall("soup_cookie_get_name", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class soup_cookie_get_value { static final MethodHandle H = downcall("soup_cookie_get_value", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class soup_cookie_parse { static final MethodHandle H = downcall("soup_cookie_parse", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class soup_message_headers_append { static final MethodHandle H = downcall("soup_message_headers_append", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class soup_uri_free { static final MethodHandle H = downcall("soup_uri_free", FunctionDescriptor.ofVoid(JAVA_LONG)); }
	private static final class soup_uri_new { static final MethodHandle H = downcall("soup_uri_new", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class soup_get_major_version { static final MethodHandle H = downcall("soup_get_major_version", FunctionDescriptor.of(JAVA_INT)); }
	private static final class webkit_authentication_request_authenticate { static final MethodHandle H = downcall("webkit_authentication_request_authenticate", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_authentication_request_cancel { static final MethodHandle H = downcall("webkit_authentication_request_cancel", FunctionDescriptor.ofVoid(JAVA_LONG)); }
	private static final class webkit_authentication_request_is_retry { static final MethodHandle H = downcall("webkit_authentication_request_is_retry", FunctionDescriptor.of(JAVA_INT, JAVA_LONG)); }
	private static final class webkit_cookie_manager_add_cookie { static final MethodHandle H = downcall("webkit_cookie_manager_add_cookie", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_cookie_manager_add_cookie_finish { static final MethodHandle H = downcall("webkit_cookie_manager_add_cookie_finish", FunctionDescriptor.of(JAVA_INT, JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_cookie_manager_get_cookies { static final MethodHandle H = downcall("webkit_cookie_manager_get_cookies", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_cookie_manager_get_cookies_finish { static final MethodHandle H = downcall("webkit_cookie_manager_get_cookies_finish", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_credential_free { static final MethodHandle H = downcall("webkit_credential_free", FunctionDescriptor.ofVoid(JAVA_LONG)); }
	private static final class webkit_web_context_allow_tls_certificate_for_host { static final MethodHandle H = downcall("webkit_web_context_allow_tls_certificate_for_host", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_credential_new { static final MethodHandle H = downcall("webkit_credential_new", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_INT)); }
	private static final class webkit_download_cancel { static final MethodHandle H = downcall("webkit_download_cancel", FunctionDescriptor.ofVoid(JAVA_LONG)); }
	private static final class webkit_download_get_received_data_length { static final MethodHandle H = downcall("webkit_download_get_received_data_length", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_download_get_request { static final MethodHandle H = downcall("webkit_download_get_request", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_download_get_response { static final MethodHandle H = downcall("webkit_download_get_response", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_uri_response_get_content_length { static final MethodHandle H = downcall("webkit_uri_response_get_content_length", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_download_get_web_view { static final MethodHandle H = downcall("webkit_download_get_web_view", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_download_set_allow_overwrite { static final MethodHandle H = downcall("webkit_download_set_allow_overwrite", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_INT)); }
	private static final class webkit_download_set_destination { static final MethodHandle H = downcall("webkit_download_set_destination", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_hit_test_result_context_is_link { static final MethodHandle H = downcall("webkit_hit_test_result_context_is_link", FunctionDescriptor.of(JAVA_INT, JAVA_LONG)); }
	private static final class webkit_hit_test_result_get_link_uri { static final MethodHandle H = downcall("webkit_hit_test_result_get_link_uri", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_hit_test_result_get_link_title { static final MethodHandle H = downcall("webkit_hit_test_result_get_link_title", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_get_major_version { static final MethodHandle H = downcall("webkit_get_major_version", FunctionDescriptor.of(JAVA_INT)); }
	private static final class webkit_get_micro_version { static final MethodHandle H = downcall("webkit_get_micro_version", FunctionDescriptor.of(JAVA_INT)); }
	private static final class webkit_get_minor_version { static final MethodHandle H = downcall("webkit_get_minor_version", FunctionDescriptor.of(JAVA_INT)); }
	private static final class webkit_navigation_policy_decision_get_request { static final MethodHandle H = downcall("webkit_navigation_policy_decision_get_request", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_navigation_policy_decision_get_navigation_action { static final MethodHandle H = downcall("webkit_navigation_policy_decision_get_navigation_action", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_navigation_action_get_request { static final MethodHandle H = downcall("webkit_navigation_action_get_request", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_policy_decision_download { static final MethodHandle H = downcall("webkit_policy_decision_download", FunctionDescriptor.ofVoid(JAVA_LONG)); }
	private static final class webkit_policy_decision_ignore { static final MethodHandle H = downcall("webkit_policy_decision_ignore", FunctionDescriptor.ofVoid(JAVA_LONG)); }
	private static final class webkit_web_context_get_default { static final MethodHandle H = downcall("webkit_web_context_get_default", FunctionDescriptor.of(JAVA_LONG)); }
	private static final class webkit_network_session_allow_tls_certificate_for_host { static final MethodHandle H = downcall("webkit_network_session_allow_tls_certificate_for_host", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_network_session_get_default { static final MethodHandle H = downcall("webkit_network_session_get_default", FunctionDescriptor.of(JAVA_LONG)); }
	private static final class webkit_network_session_get_cookie_manager { static final MethodHandle H = downcall("webkit_network_session_get_cookie_manager", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_network_session_get_website_data_manager { static final MethodHandle H = downcall("webkit_network_session_get_website_data_manager", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_network_session_set_tls_errors_policy { static final MethodHandle H = downcall("webkit_network_session_set_tls_errors_policy", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_INT)); }
	private static final class webkit_web_context_get_cookie_manager { static final MethodHandle H = downcall("webkit_web_context_get_cookie_manager", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_context_get_website_data_manager { static final MethodHandle H = downcall("webkit_web_context_get_website_data_manager", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_context_get_security_manager { static final MethodHandle H = downcall("webkit_web_context_get_security_manager", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_context_set_tls_errors_policy { static final MethodHandle H = downcall("webkit_web_context_set_tls_errors_policy", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_INT)); }
	private static final class webkit_web_context_register_uri_scheme { static final MethodHandle H = downcall("webkit_web_context_register_uri_scheme", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_context_add_path_to_sandbox { static final MethodHandle H = downcall("webkit_web_context_add_path_to_sandbox", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_INT)); }
	private static final class webkit_web_view_can_go_back { static final MethodHandle H = downcall("webkit_web_view_can_go_back", FunctionDescriptor.of(JAVA_INT, JAVA_LONG)); }
	private static final class webkit_web_view_get_main_resource { static final MethodHandle H = downcall("webkit_web_view_get_main_resource", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_view_get_context { static final MethodHandle H = downcall("webkit_web_view_get_context", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_view_can_go_forward { static final MethodHandle H = downcall("webkit_web_view_can_go_forward", FunctionDescriptor.of(JAVA_INT, JAVA_LONG)); }
	private static final class webkit_web_view_can_show_mime_type { static final MethodHandle H = downcall("webkit_web_view_can_show_mime_type", FunctionDescriptor.of(JAVA_INT, JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_view_get_estimated_load_progress { static final MethodHandle H = downcall("webkit_web_view_get_estimated_load_progress", FunctionDescriptor.of(JAVA_DOUBLE, JAVA_LONG)); }
	private static final class webkit_web_view_get_page_id { static final MethodHandle H = downcall("webkit_web_view_get_page_id", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_view_get_settings { static final MethodHandle H = downcall("webkit_web_view_get_settings", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_view_get_user_content_manager { static final MethodHandle H = downcall("webkit_web_view_get_user_content_manager", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_view_get_title { static final MethodHandle H = downcall("webkit_web_view_get_title", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_view_get_uri { static final MethodHandle H = downcall("webkit_web_view_get_uri", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_view_get_window_properties { static final MethodHandle H = downcall("webkit_web_view_get_window_properties", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_window_properties_get_geometry { static final MethodHandle H = downcall("webkit_window_properties_get_geometry", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_view_go_back { static final MethodHandle H = downcall("webkit_web_view_go_back", FunctionDescriptor.ofVoid(JAVA_LONG)); }
	private static final class webkit_web_view_go_forward { static final MethodHandle H = downcall("webkit_web_view_go_forward", FunctionDescriptor.ofVoid(JAVA_LONG)); }
	private static final class webkit_web_view_load_html { static final MethodHandle H = downcall("webkit_web_view_load_html", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_view_load_bytes { static final MethodHandle H = downcall("webkit_web_view_load_bytes", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_view_load_request { static final MethodHandle H = downcall("webkit_web_view_load_request", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_view_load_uri { static final MethodHandle H = downcall("webkit_web_view_load_uri", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_view_new { static final MethodHandle H = downcall("webkit_web_view_new", FunctionDescriptor.of(JAVA_LONG)); }
	private static final class webkit_web_view_new_with_related_view { static final MethodHandle H = downcall("webkit_web_view_new_with_related_view", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_javascript_result_get_global_context { static final MethodHandle H = downcall("webkit_javascript_result_get_global_context", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_javascript_result_get_value { static final MethodHandle H = downcall("webkit_javascript_result_get_value", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_view_reload { static final MethodHandle H = downcall("webkit_web_view_reload", FunctionDescriptor.ofVoid(JAVA_LONG)); }
	private static final class webkit_web_view_run_javascript { static final MethodHandle H = downcall("webkit_web_view_run_javascript", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_resource_get_data { static final MethodHandle H = downcall("webkit_web_resource_get_data", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_resource_get_data_finish { static final MethodHandle H = downcall("webkit_web_resource_get_data_finish", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_view_run_javascript_finish { static final MethodHandle H = downcall("webkit_web_view_run_javascript_finish", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_view_evaluate_javascript { static final MethodHandle H = downcall("webkit_web_view_evaluate_javascript", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_web_view_evaluate_javascript_finish { static final MethodHandle H = downcall("webkit_web_view_evaluate_javascript_finish", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class jsc_value_is_boolean { static final MethodHandle H = downcall("jsc_value_is_boolean", FunctionDescriptor.of(JAVA_INT, JAVA_LONG)); }
	private static final class jsc_value_to_boolean { static final MethodHandle H = downcall("jsc_value_to_boolean", FunctionDescriptor.of(JAVA_INT, JAVA_LONG)); }
	private static final class jsc_value_is_string { static final MethodHandle H = downcall("jsc_value_is_string", FunctionDescriptor.of(JAVA_INT, JAVA_LONG)); }
	private static final class jsc_value_to_string { static final MethodHandle H = downcall("jsc_value_to_string", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class jsc_value_is_null { static final MethodHandle H = downcall("jsc_value_is_null", FunctionDescriptor.of(JAVA_INT, JAVA_LONG)); }
	private static final class jsc_value_is_undefined { static final MethodHandle H = downcall("jsc_value_is_undefined", FunctionDescriptor.of(JAVA_INT, JAVA_LONG)); }
	private static final class jsc_value_is_object { static final MethodHandle H = downcall("jsc_value_is_object", FunctionDescriptor.of(JAVA_INT, JAVA_LONG)); }
	private static final class jsc_value_is_number { static final MethodHandle H = downcall("jsc_value_is_number", FunctionDescriptor.of(JAVA_INT, JAVA_LONG)); }
	private static final class jsc_value_to_double { static final MethodHandle H = downcall("jsc_value_to_double", FunctionDescriptor.of(JAVA_DOUBLE, JAVA_LONG)); }
	private static final class jsc_value_to_int32 { static final MethodHandle H = downcall("jsc_value_to_int32", FunctionDescriptor.of(JAVA_INT, JAVA_LONG)); }
	private static final class jsc_value_object_get_property { static final MethodHandle H = downcall("jsc_value_object_get_property", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class jsc_value_object_get_property_at_index { static final MethodHandle H = downcall("jsc_value_object_get_property_at_index", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_INT)); }
	private static final class webkit_web_view_stop_loading { static final MethodHandle H = downcall("webkit_web_view_stop_loading", FunctionDescriptor.ofVoid(JAVA_LONG)); }
	private static final class webkit_website_data_manager_clear { static final MethodHandle H = downcall("webkit_website_data_manager_clear", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_response_policy_decision_get_response { static final MethodHandle H = downcall("webkit_response_policy_decision_get_response", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_uri_request_new { static final MethodHandle H = downcall("webkit_uri_request_new", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_uri_request_get_http_headers { static final MethodHandle H = downcall("webkit_uri_request_get_http_headers", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_uri_request_get_uri { static final MethodHandle H = downcall("webkit_uri_request_get_uri", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_uri_response_get_mime_type { static final MethodHandle H = downcall("webkit_uri_response_get_mime_type", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_uri_scheme_request_finish { static final MethodHandle H = downcall("webkit_uri_scheme_request_finish", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_uri_scheme_request_get_uri { static final MethodHandle H = downcall("webkit_uri_scheme_request_get_uri", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_uri_scheme_request_get_web_view { static final MethodHandle H = downcall("webkit_uri_scheme_request_get_web_view", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_user_content_manager_add_script { static final MethodHandle H = downcall("webkit_user_content_manager_add_script", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_user_content_manager_remove_all_scripts { static final MethodHandle H = downcall("webkit_user_content_manager_remove_all_scripts", FunctionDescriptor.ofVoid(JAVA_LONG)); }
	private static final class webkit_security_manager_register_uri_scheme_as_secure { static final MethodHandle H = downcall("webkit_security_manager_register_uri_scheme_as_secure", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_user_script_new { static final MethodHandle H = downcall("webkit_user_script_new", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_INT, JAVA_INT, JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_user_script_unref { static final MethodHandle H = downcall("webkit_user_script_unref", FunctionDescriptor.ofVoid(JAVA_LONG)); }
	private static final class webkit_web_view_get_find_controller { static final MethodHandle H = downcall("webkit_web_view_get_find_controller", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG)); }
	private static final class webkit_find_controller_search { static final MethodHandle H = downcall("webkit_find_controller_search", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_INT, JAVA_INT)); }
	private static final class webkit_find_controller_search_next { static final MethodHandle H = downcall("webkit_find_controller_search_next", FunctionDescriptor.ofVoid(JAVA_LONG)); }
	private static final class webkit_find_controller_search_previous { static final MethodHandle H = downcall("webkit_find_controller_search_previous", FunctionDescriptor.ofVoid(JAVA_LONG)); }
	private static final class webkit_find_controller_search_finish { static final MethodHandle H = downcall("webkit_find_controller_search_finish", FunctionDescriptor.ofVoid(JAVA_LONG)); }

	public static long JSObjectGetProperty(long ctx, long object, long propertyName, long[] exception) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment exceptionSeg = longs(arena, exception);
			long rc = (long) JSObjectGetProperty.H.invokeExact(ctx, object, propertyName, exceptionSeg.address());
			copyBack(exceptionSeg, exception);
			return rc;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long JSObjectGetPropertyAtIndex(long ctx, long object, int propertyIndex, long[] exception) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment exceptionSeg = longs(arena, exception);
			long rc = (long) JSObjectGetPropertyAtIndex.H.invokeExact(ctx, object, propertyIndex, exceptionSeg.address());
			copyBack(exceptionSeg, exception);
			return rc;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long JSStringCreateWithUTF8CString(byte[] string) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment stringSeg = bytes(arena, string);
			return (long) JSStringCreateWithUTF8CString.H.invokeExact(stringSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long JSStringGetMaximumUTF8CStringSize(long string) {
		try {
			return (long) JSStringGetMaximumUTF8CStringSize.H.invokeExact(string);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long JSStringGetUTF8CString(long string, byte[] buffer, long bufferSize) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment bufferSeg = bytes(arena, buffer);
			long rc = (long) JSStringGetUTF8CString.H.invokeExact(string, bufferSeg.address(), bufferSize);
			copyBack(bufferSeg, buffer);
			return rc;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void JSStringRelease(long string) {
		try {
			JSStringRelease.H.invokeExact(string);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_javascript_result_unref(long js_result) {
		try {
			webkit_javascript_result_unref.H.invokeExact(js_result);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static int JSValueGetType(long ctx, long value) {
		try {
			return (int) JSValueGetType.H.invokeExact(ctx, value);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static double JSValueToNumber(long ctx, long value, long[] exception) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment exceptionSeg = longs(arena, exception);
			double rc = (double) JSValueToNumber.H.invokeExact(ctx, value, exceptionSeg.address());
			copyBack(exceptionSeg, exception);
			return rc;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long JSValueToStringCopy(long ctx, long value, long[] exception) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment exceptionSeg = longs(arena, exception);
			long rc = (long) JSValueToStringCopy.H.invokeExact(ctx, value, exceptionSeg.address());
			copyBack(exceptionSeg, exception);
			return rc;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long soup_cookie_get_name(long cookie) {
		try {
			return (long) soup_cookie_get_name.H.invokeExact(cookie);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long soup_cookie_get_value(long cookie) {
		try {
			return (long) soup_cookie_get_value.H.invokeExact(cookie);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long soup_cookie_parse(byte[] header, long origin) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment headerSeg = bytes(arena, header);
			return (long) soup_cookie_parse.H.invokeExact(headerSeg.address(), origin);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void soup_message_headers_append(long headers, byte[] name, byte[] value) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment nameSeg = bytes(arena, name);
			MemorySegment valueSeg = bytes(arena, value);
			soup_message_headers_append.H.invokeExact(headers, nameSeg.address(), valueSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void soup_uri_free(long uri) {
		try {
			soup_uri_free.H.invokeExact(uri);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long soup_uri_new(byte[] uri_string) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment uri_stringSeg = bytes(arena, uri_string);
			return (long) soup_uri_new.H.invokeExact(uri_stringSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static int soup_get_major_version() {
		try {
			return (int) soup_get_major_version.H.invokeExact();
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_authentication_request_authenticate(long request, long credential) {
		try {
			webkit_authentication_request_authenticate.H.invokeExact(request, credential);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_authentication_request_cancel(long request) {
		try {
			webkit_authentication_request_cancel.H.invokeExact(request);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static boolean webkit_authentication_request_is_retry(long request) {
		try {
			return (int) webkit_authentication_request_is_retry.H.invokeExact(request) != 0;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_cookie_manager_add_cookie(long cookie_manager, long cookie, long cancellable, long cb, long user_data) {
		try {
			webkit_cookie_manager_add_cookie.H.invokeExact(cookie_manager, cookie, cancellable, cb, user_data);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static boolean webkit_cookie_manager_add_cookie_finish(long cookie_manager, long result, long[] error) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment errorSeg = longs(arena, error);
			boolean rc = (int) webkit_cookie_manager_add_cookie_finish.H.invokeExact(cookie_manager, result, errorSeg.address()) != 0;
			copyBack(errorSeg, error);
			return rc;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_cookie_manager_get_cookies(long cookie_manager, byte[] uri, long cancellable, long cb, long user_data) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment uriSeg = bytes(arena, uri);
			webkit_cookie_manager_get_cookies.H.invokeExact(cookie_manager, uriSeg.address(), cancellable, cb, user_data);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_cookie_manager_get_cookies_finish(long cookie_manager, long result, long[] error) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment errorSeg = longs(arena, error);
			long rc = (long) webkit_cookie_manager_get_cookies_finish.H.invokeExact(cookie_manager, result, errorSeg.address());
			copyBack(errorSeg, error);
			return rc;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_credential_free(long credential) {
		try {
			webkit_credential_free.H.invokeExact(credential);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_context_allow_tls_certificate_for_host(long webKitWebContext, long GTlsCertificate, byte[] constGCharHost) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment constGCharHostSeg = bytes(arena, constGCharHost);
			webkit_web_context_allow_tls_certificate_for_host.H.invokeExact(webKitWebContext, GTlsCertificate, constGCharHostSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_credential_new(byte[] username, byte[] password, int persistence) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment usernameSeg = bytes(arena, username);
			MemorySegment passwordSeg = bytes(arena, password);
			return (long) webkit_credential_new.H.invokeExact(usernameSeg.address(), passwordSeg.address(), persistence);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_download_cancel(long download) {
		try {
			webkit_download_cancel.H.invokeExact(download);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_download_get_received_data_length(long download) {
		try {
			return (long) webkit_download_get_received_data_length.H.invokeExact(download);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_download_get_request(long download) {
		try {
			return (long) webkit_download_get_request.H.invokeExact(download);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_download_get_response(long download) {
		try {
			return (long) webkit_download_get_response.H.invokeExact(download);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_uri_response_get_content_length(long response) {
		try {
			return (long) webkit_uri_response_get_content_length.H.invokeExact(response);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_download_get_web_view(long download) {
		try {
			return (long) webkit_download_get_web_view.H.invokeExact(download);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_download_set_allow_overwrite(long download, boolean allowed) {
		try {
			webkit_download_set_allow_overwrite.H.invokeExact(download, allowed ? 1 : 0);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_download_set_destination(long download, byte[] destination_uri) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment destination_uriSeg = bytes(arena, destination_uri);
			webkit_download_set_destination.H.invokeExact(download, destination_uriSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static boolean webkit_hit_test_result_context_is_link(long hit_test_result) {
		try {
			return (int) webkit_hit_test_result_context_is_link.H.invokeExact(hit_test_result) != 0;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_hit_test_result_get_link_uri(long hit_test_result) {
		try {
			return (long) webkit_hit_test_result_get_link_uri.H.invokeExact(hit_test_result);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_hit_test_result_get_link_title(long hit_test_result) {
		try {
			return (long) webkit_hit_test_result_get_link_title.H.invokeExact(hit_test_result);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static int webkit_get_major_version() {
		try {
			return (int) webkit_get_major_version.H.invokeExact();
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static int webkit_get_micro_version() {
		try {
			return (int) webkit_get_micro_version.H.invokeExact();
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static int webkit_get_minor_version() {
		try {
			return (int) webkit_get_minor_version.H.invokeExact();
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_navigation_policy_decision_get_request(long decision) {
		try {
			return (long) webkit_navigation_policy_decision_get_request.H.invokeExact(decision);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_navigation_policy_decision_get_navigation_action(long decision) {
		try {
			return (long) webkit_navigation_policy_decision_get_navigation_action.H.invokeExact(decision);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_navigation_action_get_request(long navigation) {
		try {
			return (long) webkit_navigation_action_get_request.H.invokeExact(navigation);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_policy_decision_download(long decision) {
		try {
			webkit_policy_decision_download.H.invokeExact(decision);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_policy_decision_ignore(long decision) {
		try {
			webkit_policy_decision_ignore.H.invokeExact(decision);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_context_get_default() {
		try {
			return (long) webkit_web_context_get_default.H.invokeExact();
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_network_session_allow_tls_certificate_for_host(long session, long certificate, byte[] constGCharHost) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment constGCharHostSeg = bytes(arena, constGCharHost);
			webkit_network_session_allow_tls_certificate_for_host.H.invokeExact(session, certificate, constGCharHostSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_network_session_get_default() {
		try {
			return (long) webkit_network_session_get_default.H.invokeExact();
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_network_session_get_cookie_manager(long session) {
		try {
			return (long) webkit_network_session_get_cookie_manager.H.invokeExact(session);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_network_session_get_website_data_manager(long session) {
		try {
			return (long) webkit_network_session_get_website_data_manager.H.invokeExact(session);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_network_session_set_tls_errors_policy(long session, int policy) {
		try {
			webkit_network_session_set_tls_errors_policy.H.invokeExact(session, policy);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_context_get_cookie_manager(long context) {
		try {
			return (long) webkit_web_context_get_cookie_manager.H.invokeExact(context);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_context_get_website_data_manager(long context) {
		try {
			return (long) webkit_web_context_get_website_data_manager.H.invokeExact(context);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_context_get_security_manager(long context) {
		try {
			return (long) webkit_web_context_get_security_manager.H.invokeExact(context);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_context_set_tls_errors_policy(long context, int policy) {
		try {
			webkit_web_context_set_tls_errors_policy.H.invokeExact(context, policy);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_context_register_uri_scheme(long context, byte[] scheme, long callback, long user_data, long user_data_destroy_func) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment schemeSeg = bytes(arena, scheme);
			webkit_web_context_register_uri_scheme.H.invokeExact(context, schemeSeg.address(), callback, user_data, user_data_destroy_func);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_context_add_path_to_sandbox(long context, byte[] path, boolean read_only) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment pathSeg = bytes(arena, path);
			webkit_web_context_add_path_to_sandbox.H.invokeExact(context, pathSeg.address(), read_only ? 1 : 0);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static int webkit_web_view_can_go_back(long web_view) {
		try {
			return (int) webkit_web_view_can_go_back.H.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_get_main_resource(long web_view) {
		try {
			return (long) webkit_web_view_get_main_resource.H.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_get_context(long web_view) {
		try {
			return (long) webkit_web_view_get_context.H.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static int webkit_web_view_can_go_forward(long web_view) {
		try {
			return (int) webkit_web_view_can_go_forward.H.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static int webkit_web_view_can_show_mime_type(long web_view, long mime_type) {
		try {
			return (int) webkit_web_view_can_show_mime_type.H.invokeExact(web_view, mime_type);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static double webkit_web_view_get_estimated_load_progress(long web_view) {
		try {
			return (double) webkit_web_view_get_estimated_load_progress.H.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_get_page_id(long web_view) {
		try {
			return (long) webkit_web_view_get_page_id.H.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_get_settings(long web_view) {
		try {
			return (long) webkit_web_view_get_settings.H.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_get_user_content_manager(long web_view) {
		try {
			return (long) webkit_web_view_get_user_content_manager.H.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_get_title(long web_view) {
		try {
			return (long) webkit_web_view_get_title.H.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_get_uri(long web_view) {
		try {
			return (long) webkit_web_view_get_uri.H.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_get_window_properties(long webView) {
		try {
			return (long) webkit_web_view_get_window_properties.H.invokeExact(webView);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_window_properties_get_geometry(long webKitWindowProperties, GdkRectangle rectangle) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment rectangleSeg = arena.allocate(GDK_RECTANGLE);
			webkit_window_properties_get_geometry.H.invokeExact(webKitWindowProperties, rectangleSeg.address());
			read(rectangleSeg, rectangle);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_view_go_back(long web_view) {
		try {
			webkit_web_view_go_back.H.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_view_go_forward(long web_view) {
		try {
			webkit_web_view_go_forward.H.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_view_load_html(long web_view, byte[] content, byte[] base_uri) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment contentSeg = bytes(arena, content);
			MemorySegment base_uriSeg = bytes(arena, base_uri);
			webkit_web_view_load_html.H.invokeExact(web_view, contentSeg.address(), base_uriSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_view_load_bytes(long web_view, long bytes, byte[] mime_type, byte[] encoding, byte[] base_uri) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment mime_typeSeg = bytes(arena, mime_type);
			MemorySegment encodingSeg = bytes(arena, encoding);
			MemorySegment base_uriSeg = bytes(arena, base_uri);
			webkit_web_view_load_bytes.H.invokeExact(web_view, bytes, mime_typeSeg.address(), encodingSeg.address(), base_uriSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_view_load_request(long web_view, long request) {
		try {
			webkit_web_view_load_request.H.invokeExact(web_view, request);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_view_load_uri(long web_view, byte[] uri) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment uriSeg = bytes(arena, uri);
			webkit_web_view_load_uri.H.invokeExact(web_view, uriSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_new() {
		try {
			return (long) webkit_web_view_new.H.invokeExact();
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_new_with_related_view(long web_view) {
		try {
			return (long) webkit_web_view_new_with_related_view.H.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_javascript_result_get_global_context(long js_result) {
		try {
			return (long) webkit_javascript_result_get_global_context.H.invokeExact(js_result);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_javascript_result_get_value(long js_result) {
		try {
			return (long) webkit_javascript_result_get_value.H.invokeExact(js_result);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_view_reload(long web_view) {
		try {
			webkit_web_view_reload.H.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_view_run_javascript(long web_view, byte[] script, long cancellable, long callback, long user_data) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment scriptSeg = bytes(arena, script);
			webkit_web_view_run_javascript.H.invokeExact(web_view, scriptSeg.address(), cancellable, callback, user_data);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_resource_get_data(long webKitWebResource, long gCancellable, long GAsyncReadyCallback, long user_data) {
		try {
			webkit_web_resource_get_data.H.invokeExact(webKitWebResource, gCancellable, GAsyncReadyCallback, user_data);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_resource_get_data_finish(long WebKitWebResource, long GAsyncResult, long[] gsize, long[] GError) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment gsizeSeg = longs(arena, gsize);
			MemorySegment GErrorSeg = longs(arena, GError);
			long rc = (long) webkit_web_resource_get_data_finish.H.invokeExact(WebKitWebResource, GAsyncResult, gsizeSeg.address(), GErrorSeg.address());
			copyBack(gsizeSeg, gsize);
			copyBack(GErrorSeg, GError);
			return rc;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_run_javascript_finish(long web_view, long GAsyncResult, long[] gerror) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment gerrorSeg = longs(arena, gerror);
			long rc = (long) webkit_web_view_run_javascript_finish.H.invokeExact(web_view, GAsyncResult, gerrorSeg.address());
			copyBack(gerrorSeg, gerror);
			return rc;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_view_evaluate_javascript(long web_view, byte[] script, long length, long world_name, long source_uri, long cancellable, long callback, long user_data) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment scriptSeg = bytes(arena, script);
			webkit_web_view_evaluate_javascript.H.invokeExact(web_view, scriptSeg.address(), length, world_name, source_uri, cancellable, callback, user_data);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_evaluate_javascript_finish(long web_view, long result, long[] error) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment errorSeg = longs(arena, error);
			long rc = (long) webkit_web_view_evaluate_javascript_finish.H.invokeExact(web_view, result, errorSeg.address());
			copyBack(errorSeg, error);
			return rc;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static boolean jsc_value_is_boolean(long value) {
		try {
			return (int) jsc_value_is_boolean.H.invokeExact(value) != 0;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static boolean jsc_value_to_boolean(long value) {
		try {
			return (int) jsc_value_to_boolean.H.invokeExact(value) != 0;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static boolean jsc_value_is_string(long value) {
		try {
			return (int) jsc_value_is_string.H.invokeExact(value) != 0;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long jsc_value_to_string(long value) {
		try {
			return (long) jsc_value_to_string.H.invokeExact(value);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static boolean jsc_value_is_null(long value) {
		try {
			return (int) jsc_value_is_null.H.invokeExact(value) != 0;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static boolean jsc_value_is_undefined(long value) {
		try {
			return (int) jsc_value_is_undefined.H.invokeExact(value) != 0;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static boolean jsc_value_is_object(long value) {
		try {
			return (int) jsc_value_is_object.H.invokeExact(value) != 0;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static boolean jsc_value_is_number(long value) {
		try {
			return (int) jsc_value_is_number.H.invokeExact(value) != 0;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static double jsc_value_to_double(long value) {
		try {
			return (double) jsc_value_to_double.H.invokeExact(value);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static int jsc_value_to_int32(long value) {
		try {
			return (int) jsc_value_to_int32.H.invokeExact(value);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long jsc_value_object_get_property(long value, byte[] name) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment nameSeg = bytes(arena, name);
			return (long) jsc_value_object_get_property.H.invokeExact(value, nameSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long jsc_value_object_get_property_at_index(long value, int index) {
		try {
			return (long) jsc_value_object_get_property_at_index.H.invokeExact(value, index);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_view_stop_loading(long web_view) {
		try {
			webkit_web_view_stop_loading.H.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_website_data_manager_clear(long manager, long types, long timespan, long cancellable, long callback, long user_data) {
		try {
			webkit_website_data_manager_clear.H.invokeExact(manager, types, timespan, cancellable, callback, user_data);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_response_policy_decision_get_response(long decision) {
		try {
			return (long) webkit_response_policy_decision_get_response.H.invokeExact(decision);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_uri_request_new(byte[] uri) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment uriSeg = bytes(arena, uri);
			return (long) webkit_uri_request_new.H.invokeExact(uriSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_uri_request_get_http_headers(long request) {
		try {
			return (long) webkit_uri_request_get_http_headers.H.invokeExact(request);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_uri_request_get_uri(long request) {
		try {
			return (long) webkit_uri_request_get_uri.H.invokeExact(request);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_uri_response_get_mime_type(long responce) {
		try {
			return (long) webkit_uri_response_get_mime_type.H.invokeExact(responce);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_uri_scheme_request_finish(long request, long stream, long stream_length, byte[] content_type) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment content_typeSeg = bytes(arena, content_type);
			webkit_uri_scheme_request_finish.H.invokeExact(request, stream, stream_length, content_typeSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_uri_scheme_request_get_uri(long request) {
		try {
			return (long) webkit_uri_scheme_request_get_uri.H.invokeExact(request);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_uri_scheme_request_get_web_view(long request) {
		try {
			return (long) webkit_uri_scheme_request_get_web_view.H.invokeExact(request);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_user_content_manager_add_script(long manager, long script) {
		try {
			webkit_user_content_manager_add_script.H.invokeExact(manager, script);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_user_content_manager_remove_all_scripts(long manager) {
		try {
			webkit_user_content_manager_remove_all_scripts.H.invokeExact(manager);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_security_manager_register_uri_scheme_as_secure(long security_manager, byte[] scheme) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment schemeSeg = bytes(arena, scheme);
			webkit_security_manager_register_uri_scheme_as_secure.H.invokeExact(security_manager, schemeSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_user_script_new(byte[] source, int injected_frames, int injection_time, long allow_list, long block_list) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment sourceSeg = bytes(arena, source);
			return (long) webkit_user_script_new.H.invokeExact(sourceSeg.address(), injected_frames, injection_time, allow_list, block_list);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_user_script_unref(long user_script) {
		try {
			webkit_user_script_unref.H.invokeExact(user_script);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_get_find_controller(long webView) {
		try {
			return (long) webkit_web_view_get_find_controller.H.invokeExact(webView);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_find_controller_search(long findController, byte[] textToSearch, int options, int max_match_count) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment textToSearchSeg = bytes(arena, textToSearch);
			webkit_find_controller_search.H.invokeExact(findController, textToSearchSeg.address(), options, max_match_count);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_find_controller_search_next(long findController) {
		try {
			webkit_find_controller_search_next.H.invokeExact(findController);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_find_controller_search_previous(long findController) {
		try {
			webkit_find_controller_search_previous.H.invokeExact(findController);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_find_controller_search_finish(long findController) {
		try {
			webkit_find_controller_search_finish.H.invokeExact(findController);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}
}
