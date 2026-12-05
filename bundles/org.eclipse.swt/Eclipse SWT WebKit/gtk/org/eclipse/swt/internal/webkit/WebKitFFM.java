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
 * The downcall handles of all functions are created together, on the first
 * call of any of them. A function missing from the installed WebKitGTK version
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

	/** Downcall handles, created on the first call of any function. */
	private static final class F {
		static final MethodHandle JSObjectGetProperty = downcall("JSObjectGetProperty", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle JSObjectGetPropertyAtIndex = downcall("JSObjectGetPropertyAtIndex", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_INT, JAVA_LONG));
		static final MethodHandle JSStringCreateWithUTF8CString = downcall("JSStringCreateWithUTF8CString", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle JSStringGetMaximumUTF8CStringSize = downcall("JSStringGetMaximumUTF8CStringSize", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle JSStringGetUTF8CString = downcall("JSStringGetUTF8CString", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle JSStringRelease = downcall("JSStringRelease", FunctionDescriptor.ofVoid(JAVA_LONG));
		static final MethodHandle webkit_javascript_result_unref = downcall("webkit_javascript_result_unref", FunctionDescriptor.ofVoid(JAVA_LONG));
		static final MethodHandle JSValueGetType = downcall("JSValueGetType", FunctionDescriptor.of(JAVA_INT, JAVA_LONG, JAVA_LONG));
		static final MethodHandle JSValueToNumber = downcall("JSValueToNumber", FunctionDescriptor.of(JAVA_DOUBLE, JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle JSValueToStringCopy = downcall("JSValueToStringCopy", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle soup_cookie_get_name = downcall("soup_cookie_get_name", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle soup_cookie_get_value = downcall("soup_cookie_get_value", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle soup_cookie_parse = downcall("soup_cookie_parse", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle soup_message_headers_append = downcall("soup_message_headers_append", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle soup_uri_free = downcall("soup_uri_free", FunctionDescriptor.ofVoid(JAVA_LONG));
		static final MethodHandle soup_uri_new = downcall("soup_uri_new", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle soup_get_major_version = downcall("soup_get_major_version", FunctionDescriptor.of(JAVA_INT));
		static final MethodHandle webkit_authentication_request_authenticate = downcall("webkit_authentication_request_authenticate", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_authentication_request_cancel = downcall("webkit_authentication_request_cancel", FunctionDescriptor.ofVoid(JAVA_LONG));
		static final MethodHandle webkit_authentication_request_is_retry = downcall("webkit_authentication_request_is_retry", FunctionDescriptor.of(JAVA_INT, JAVA_LONG));
		static final MethodHandle webkit_cookie_manager_add_cookie = downcall("webkit_cookie_manager_add_cookie", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_cookie_manager_add_cookie_finish = downcall("webkit_cookie_manager_add_cookie_finish", FunctionDescriptor.of(JAVA_INT, JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_cookie_manager_get_cookies = downcall("webkit_cookie_manager_get_cookies", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_cookie_manager_get_cookies_finish = downcall("webkit_cookie_manager_get_cookies_finish", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_credential_free = downcall("webkit_credential_free", FunctionDescriptor.ofVoid(JAVA_LONG));
		static final MethodHandle webkit_web_context_allow_tls_certificate_for_host = downcall("webkit_web_context_allow_tls_certificate_for_host", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_credential_new = downcall("webkit_credential_new", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_INT));
		static final MethodHandle webkit_download_cancel = downcall("webkit_download_cancel", FunctionDescriptor.ofVoid(JAVA_LONG));
		static final MethodHandle webkit_download_get_received_data_length = downcall("webkit_download_get_received_data_length", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_download_get_request = downcall("webkit_download_get_request", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_download_get_response = downcall("webkit_download_get_response", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_uri_response_get_content_length = downcall("webkit_uri_response_get_content_length", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_download_get_web_view = downcall("webkit_download_get_web_view", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_download_set_allow_overwrite = downcall("webkit_download_set_allow_overwrite", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_INT));
		static final MethodHandle webkit_download_set_destination = downcall("webkit_download_set_destination", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_hit_test_result_context_is_link = downcall("webkit_hit_test_result_context_is_link", FunctionDescriptor.of(JAVA_INT, JAVA_LONG));
		static final MethodHandle webkit_hit_test_result_get_link_uri = downcall("webkit_hit_test_result_get_link_uri", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_hit_test_result_get_link_title = downcall("webkit_hit_test_result_get_link_title", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_get_major_version = downcall("webkit_get_major_version", FunctionDescriptor.of(JAVA_INT));
		static final MethodHandle webkit_get_micro_version = downcall("webkit_get_micro_version", FunctionDescriptor.of(JAVA_INT));
		static final MethodHandle webkit_get_minor_version = downcall("webkit_get_minor_version", FunctionDescriptor.of(JAVA_INT));
		static final MethodHandle webkit_navigation_policy_decision_get_request = downcall("webkit_navigation_policy_decision_get_request", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_navigation_policy_decision_get_navigation_action = downcall("webkit_navigation_policy_decision_get_navigation_action", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_navigation_action_get_request = downcall("webkit_navigation_action_get_request", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_policy_decision_download = downcall("webkit_policy_decision_download", FunctionDescriptor.ofVoid(JAVA_LONG));
		static final MethodHandle webkit_policy_decision_ignore = downcall("webkit_policy_decision_ignore", FunctionDescriptor.ofVoid(JAVA_LONG));
		static final MethodHandle webkit_web_context_get_default = downcall("webkit_web_context_get_default", FunctionDescriptor.of(JAVA_LONG));
		static final MethodHandle webkit_network_session_allow_tls_certificate_for_host = downcall("webkit_network_session_allow_tls_certificate_for_host", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_network_session_get_default = downcall("webkit_network_session_get_default", FunctionDescriptor.of(JAVA_LONG));
		static final MethodHandle webkit_network_session_get_cookie_manager = downcall("webkit_network_session_get_cookie_manager", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_network_session_get_website_data_manager = downcall("webkit_network_session_get_website_data_manager", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_network_session_set_tls_errors_policy = downcall("webkit_network_session_set_tls_errors_policy", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_INT));
		static final MethodHandle webkit_web_context_get_cookie_manager = downcall("webkit_web_context_get_cookie_manager", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_context_get_website_data_manager = downcall("webkit_web_context_get_website_data_manager", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_context_get_security_manager = downcall("webkit_web_context_get_security_manager", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_context_set_tls_errors_policy = downcall("webkit_web_context_set_tls_errors_policy", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_INT));
		static final MethodHandle webkit_web_context_register_uri_scheme = downcall("webkit_web_context_register_uri_scheme", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_context_add_path_to_sandbox = downcall("webkit_web_context_add_path_to_sandbox", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_INT));
		static final MethodHandle webkit_web_view_can_go_back = downcall("webkit_web_view_can_go_back", FunctionDescriptor.of(JAVA_INT, JAVA_LONG));
		static final MethodHandle webkit_web_view_get_main_resource = downcall("webkit_web_view_get_main_resource", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_view_get_context = downcall("webkit_web_view_get_context", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_view_can_go_forward = downcall("webkit_web_view_can_go_forward", FunctionDescriptor.of(JAVA_INT, JAVA_LONG));
		static final MethodHandle webkit_web_view_can_show_mime_type = downcall("webkit_web_view_can_show_mime_type", FunctionDescriptor.of(JAVA_INT, JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_view_get_estimated_load_progress = downcall("webkit_web_view_get_estimated_load_progress", FunctionDescriptor.of(JAVA_DOUBLE, JAVA_LONG));
		static final MethodHandle webkit_web_view_get_page_id = downcall("webkit_web_view_get_page_id", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_view_get_settings = downcall("webkit_web_view_get_settings", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_view_get_user_content_manager = downcall("webkit_web_view_get_user_content_manager", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_view_get_title = downcall("webkit_web_view_get_title", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_view_get_uri = downcall("webkit_web_view_get_uri", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_view_get_window_properties = downcall("webkit_web_view_get_window_properties", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_window_properties_get_geometry = downcall("webkit_window_properties_get_geometry", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_view_go_back = downcall("webkit_web_view_go_back", FunctionDescriptor.ofVoid(JAVA_LONG));
		static final MethodHandle webkit_web_view_go_forward = downcall("webkit_web_view_go_forward", FunctionDescriptor.ofVoid(JAVA_LONG));
		static final MethodHandle webkit_web_view_load_html = downcall("webkit_web_view_load_html", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_view_load_bytes = downcall("webkit_web_view_load_bytes", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_view_load_request = downcall("webkit_web_view_load_request", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_view_load_uri = downcall("webkit_web_view_load_uri", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_view_new = downcall("webkit_web_view_new", FunctionDescriptor.of(JAVA_LONG));
		static final MethodHandle webkit_web_view_new_with_related_view = downcall("webkit_web_view_new_with_related_view", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_javascript_result_get_global_context = downcall("webkit_javascript_result_get_global_context", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_javascript_result_get_value = downcall("webkit_javascript_result_get_value", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_view_reload = downcall("webkit_web_view_reload", FunctionDescriptor.ofVoid(JAVA_LONG));
		static final MethodHandle webkit_web_view_run_javascript = downcall("webkit_web_view_run_javascript", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_resource_get_data = downcall("webkit_web_resource_get_data", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_resource_get_data_finish = downcall("webkit_web_resource_get_data_finish", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_view_run_javascript_finish = downcall("webkit_web_view_run_javascript_finish", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_view_evaluate_javascript = downcall("webkit_web_view_evaluate_javascript", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_web_view_evaluate_javascript_finish = downcall("webkit_web_view_evaluate_javascript_finish", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle jsc_value_is_boolean = downcall("jsc_value_is_boolean", FunctionDescriptor.of(JAVA_INT, JAVA_LONG));
		static final MethodHandle jsc_value_to_boolean = downcall("jsc_value_to_boolean", FunctionDescriptor.of(JAVA_INT, JAVA_LONG));
		static final MethodHandle jsc_value_is_string = downcall("jsc_value_is_string", FunctionDescriptor.of(JAVA_INT, JAVA_LONG));
		static final MethodHandle jsc_value_to_string = downcall("jsc_value_to_string", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle jsc_value_is_null = downcall("jsc_value_is_null", FunctionDescriptor.of(JAVA_INT, JAVA_LONG));
		static final MethodHandle jsc_value_is_undefined = downcall("jsc_value_is_undefined", FunctionDescriptor.of(JAVA_INT, JAVA_LONG));
		static final MethodHandle jsc_value_is_object = downcall("jsc_value_is_object", FunctionDescriptor.of(JAVA_INT, JAVA_LONG));
		static final MethodHandle jsc_value_is_number = downcall("jsc_value_is_number", FunctionDescriptor.of(JAVA_INT, JAVA_LONG));
		static final MethodHandle jsc_value_to_double = downcall("jsc_value_to_double", FunctionDescriptor.of(JAVA_DOUBLE, JAVA_LONG));
		static final MethodHandle jsc_value_to_int32 = downcall("jsc_value_to_int32", FunctionDescriptor.of(JAVA_INT, JAVA_LONG));
		static final MethodHandle jsc_value_object_get_property = downcall("jsc_value_object_get_property", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle jsc_value_object_get_property_at_index = downcall("jsc_value_object_get_property_at_index", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_INT));
		static final MethodHandle webkit_web_view_stop_loading = downcall("webkit_web_view_stop_loading", FunctionDescriptor.ofVoid(JAVA_LONG));
		static final MethodHandle webkit_website_data_manager_clear = downcall("webkit_website_data_manager_clear", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_response_policy_decision_get_response = downcall("webkit_response_policy_decision_get_response", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_uri_request_new = downcall("webkit_uri_request_new", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_uri_request_get_http_headers = downcall("webkit_uri_request_get_http_headers", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_uri_request_get_uri = downcall("webkit_uri_request_get_uri", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_uri_response_get_mime_type = downcall("webkit_uri_response_get_mime_type", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_uri_scheme_request_finish = downcall("webkit_uri_scheme_request_finish", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_uri_scheme_request_get_uri = downcall("webkit_uri_scheme_request_get_uri", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_uri_scheme_request_get_web_view = downcall("webkit_uri_scheme_request_get_web_view", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_user_content_manager_add_script = downcall("webkit_user_content_manager_add_script", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_user_content_manager_remove_all_scripts = downcall("webkit_user_content_manager_remove_all_scripts", FunctionDescriptor.ofVoid(JAVA_LONG));
		static final MethodHandle webkit_security_manager_register_uri_scheme_as_secure = downcall("webkit_security_manager_register_uri_scheme_as_secure", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_user_script_new = downcall("webkit_user_script_new", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG, JAVA_INT, JAVA_INT, JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_user_script_unref = downcall("webkit_user_script_unref", FunctionDescriptor.ofVoid(JAVA_LONG));
		static final MethodHandle webkit_web_view_get_find_controller = downcall("webkit_web_view_get_find_controller", FunctionDescriptor.of(JAVA_LONG, JAVA_LONG));
		static final MethodHandle webkit_find_controller_search = downcall("webkit_find_controller_search", FunctionDescriptor.ofVoid(JAVA_LONG, JAVA_LONG, JAVA_INT, JAVA_INT));
		static final MethodHandle webkit_find_controller_search_next = downcall("webkit_find_controller_search_next", FunctionDescriptor.ofVoid(JAVA_LONG));
		static final MethodHandle webkit_find_controller_search_previous = downcall("webkit_find_controller_search_previous", FunctionDescriptor.ofVoid(JAVA_LONG));
		static final MethodHandle webkit_find_controller_search_finish = downcall("webkit_find_controller_search_finish", FunctionDescriptor.ofVoid(JAVA_LONG));
	}

	public static long JSObjectGetProperty(long ctx, long object, long propertyName, long[] exception) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment exceptionSeg = longs(arena, exception);
			long rc = (long) F.JSObjectGetProperty.invokeExact(ctx, object, propertyName, exceptionSeg.address());
			copyBack(exceptionSeg, exception);
			return rc;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long JSObjectGetPropertyAtIndex(long ctx, long object, int propertyIndex, long[] exception) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment exceptionSeg = longs(arena, exception);
			long rc = (long) F.JSObjectGetPropertyAtIndex.invokeExact(ctx, object, propertyIndex, exceptionSeg.address());
			copyBack(exceptionSeg, exception);
			return rc;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long JSStringCreateWithUTF8CString(byte[] string) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment stringSeg = bytes(arena, string);
			return (long) F.JSStringCreateWithUTF8CString.invokeExact(stringSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long JSStringGetMaximumUTF8CStringSize(long string) {
		try {
			return (long) F.JSStringGetMaximumUTF8CStringSize.invokeExact(string);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long JSStringGetUTF8CString(long string, byte[] buffer, long bufferSize) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment bufferSeg = bytes(arena, buffer);
			long rc = (long) F.JSStringGetUTF8CString.invokeExact(string, bufferSeg.address(), bufferSize);
			copyBack(bufferSeg, buffer);
			return rc;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void JSStringRelease(long string) {
		try {
			F.JSStringRelease.invokeExact(string);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_javascript_result_unref(long js_result) {
		try {
			F.webkit_javascript_result_unref.invokeExact(js_result);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static int JSValueGetType(long ctx, long value) {
		try {
			return (int) F.JSValueGetType.invokeExact(ctx, value);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static double JSValueToNumber(long ctx, long value, long[] exception) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment exceptionSeg = longs(arena, exception);
			double rc = (double) F.JSValueToNumber.invokeExact(ctx, value, exceptionSeg.address());
			copyBack(exceptionSeg, exception);
			return rc;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long JSValueToStringCopy(long ctx, long value, long[] exception) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment exceptionSeg = longs(arena, exception);
			long rc = (long) F.JSValueToStringCopy.invokeExact(ctx, value, exceptionSeg.address());
			copyBack(exceptionSeg, exception);
			return rc;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long soup_cookie_get_name(long cookie) {
		try {
			return (long) F.soup_cookie_get_name.invokeExact(cookie);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long soup_cookie_get_value(long cookie) {
		try {
			return (long) F.soup_cookie_get_value.invokeExact(cookie);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long soup_cookie_parse(byte[] header, long origin) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment headerSeg = bytes(arena, header);
			return (long) F.soup_cookie_parse.invokeExact(headerSeg.address(), origin);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void soup_message_headers_append(long headers, byte[] name, byte[] value) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment nameSeg = bytes(arena, name);
			MemorySegment valueSeg = bytes(arena, value);
			F.soup_message_headers_append.invokeExact(headers, nameSeg.address(), valueSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void soup_uri_free(long uri) {
		try {
			F.soup_uri_free.invokeExact(uri);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long soup_uri_new(byte[] uri_string) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment uri_stringSeg = bytes(arena, uri_string);
			return (long) F.soup_uri_new.invokeExact(uri_stringSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static int soup_get_major_version() {
		try {
			return (int) F.soup_get_major_version.invokeExact();
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_authentication_request_authenticate(long request, long credential) {
		try {
			F.webkit_authentication_request_authenticate.invokeExact(request, credential);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_authentication_request_cancel(long request) {
		try {
			F.webkit_authentication_request_cancel.invokeExact(request);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static boolean webkit_authentication_request_is_retry(long request) {
		try {
			return (int) F.webkit_authentication_request_is_retry.invokeExact(request) != 0;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_cookie_manager_add_cookie(long cookie_manager, long cookie, long cancellable, long cb, long user_data) {
		try {
			F.webkit_cookie_manager_add_cookie.invokeExact(cookie_manager, cookie, cancellable, cb, user_data);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static boolean webkit_cookie_manager_add_cookie_finish(long cookie_manager, long result, long[] error) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment errorSeg = longs(arena, error);
			boolean rc = (int) F.webkit_cookie_manager_add_cookie_finish.invokeExact(cookie_manager, result, errorSeg.address()) != 0;
			copyBack(errorSeg, error);
			return rc;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_cookie_manager_get_cookies(long cookie_manager, byte[] uri, long cancellable, long cb, long user_data) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment uriSeg = bytes(arena, uri);
			F.webkit_cookie_manager_get_cookies.invokeExact(cookie_manager, uriSeg.address(), cancellable, cb, user_data);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_cookie_manager_get_cookies_finish(long cookie_manager, long result, long[] error) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment errorSeg = longs(arena, error);
			long rc = (long) F.webkit_cookie_manager_get_cookies_finish.invokeExact(cookie_manager, result, errorSeg.address());
			copyBack(errorSeg, error);
			return rc;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_credential_free(long credential) {
		try {
			F.webkit_credential_free.invokeExact(credential);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_context_allow_tls_certificate_for_host(long webKitWebContext, long GTlsCertificate, byte[] constGCharHost) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment constGCharHostSeg = bytes(arena, constGCharHost);
			F.webkit_web_context_allow_tls_certificate_for_host.invokeExact(webKitWebContext, GTlsCertificate, constGCharHostSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_credential_new(byte[] username, byte[] password, int persistence) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment usernameSeg = bytes(arena, username);
			MemorySegment passwordSeg = bytes(arena, password);
			return (long) F.webkit_credential_new.invokeExact(usernameSeg.address(), passwordSeg.address(), persistence);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_download_cancel(long download) {
		try {
			F.webkit_download_cancel.invokeExact(download);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_download_get_received_data_length(long download) {
		try {
			return (long) F.webkit_download_get_received_data_length.invokeExact(download);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_download_get_request(long download) {
		try {
			return (long) F.webkit_download_get_request.invokeExact(download);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_download_get_response(long download) {
		try {
			return (long) F.webkit_download_get_response.invokeExact(download);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_uri_response_get_content_length(long response) {
		try {
			return (long) F.webkit_uri_response_get_content_length.invokeExact(response);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_download_get_web_view(long download) {
		try {
			return (long) F.webkit_download_get_web_view.invokeExact(download);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_download_set_allow_overwrite(long download, boolean allowed) {
		try {
			F.webkit_download_set_allow_overwrite.invokeExact(download, allowed ? 1 : 0);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_download_set_destination(long download, byte[] destination_uri) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment destination_uriSeg = bytes(arena, destination_uri);
			F.webkit_download_set_destination.invokeExact(download, destination_uriSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static boolean webkit_hit_test_result_context_is_link(long hit_test_result) {
		try {
			return (int) F.webkit_hit_test_result_context_is_link.invokeExact(hit_test_result) != 0;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_hit_test_result_get_link_uri(long hit_test_result) {
		try {
			return (long) F.webkit_hit_test_result_get_link_uri.invokeExact(hit_test_result);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_hit_test_result_get_link_title(long hit_test_result) {
		try {
			return (long) F.webkit_hit_test_result_get_link_title.invokeExact(hit_test_result);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static int webkit_get_major_version() {
		try {
			return (int) F.webkit_get_major_version.invokeExact();
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static int webkit_get_micro_version() {
		try {
			return (int) F.webkit_get_micro_version.invokeExact();
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static int webkit_get_minor_version() {
		try {
			return (int) F.webkit_get_minor_version.invokeExact();
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_navigation_policy_decision_get_request(long decision) {
		try {
			return (long) F.webkit_navigation_policy_decision_get_request.invokeExact(decision);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_navigation_policy_decision_get_navigation_action(long decision) {
		try {
			return (long) F.webkit_navigation_policy_decision_get_navigation_action.invokeExact(decision);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_navigation_action_get_request(long navigation) {
		try {
			return (long) F.webkit_navigation_action_get_request.invokeExact(navigation);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_policy_decision_download(long decision) {
		try {
			F.webkit_policy_decision_download.invokeExact(decision);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_policy_decision_ignore(long decision) {
		try {
			F.webkit_policy_decision_ignore.invokeExact(decision);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_context_get_default() {
		try {
			return (long) F.webkit_web_context_get_default.invokeExact();
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_network_session_allow_tls_certificate_for_host(long session, long certificate, byte[] constGCharHost) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment constGCharHostSeg = bytes(arena, constGCharHost);
			F.webkit_network_session_allow_tls_certificate_for_host.invokeExact(session, certificate, constGCharHostSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_network_session_get_default() {
		try {
			return (long) F.webkit_network_session_get_default.invokeExact();
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_network_session_get_cookie_manager(long session) {
		try {
			return (long) F.webkit_network_session_get_cookie_manager.invokeExact(session);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_network_session_get_website_data_manager(long session) {
		try {
			return (long) F.webkit_network_session_get_website_data_manager.invokeExact(session);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_network_session_set_tls_errors_policy(long session, int policy) {
		try {
			F.webkit_network_session_set_tls_errors_policy.invokeExact(session, policy);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_context_get_cookie_manager(long context) {
		try {
			return (long) F.webkit_web_context_get_cookie_manager.invokeExact(context);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_context_get_website_data_manager(long context) {
		try {
			return (long) F.webkit_web_context_get_website_data_manager.invokeExact(context);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_context_get_security_manager(long context) {
		try {
			return (long) F.webkit_web_context_get_security_manager.invokeExact(context);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_context_set_tls_errors_policy(long context, int policy) {
		try {
			F.webkit_web_context_set_tls_errors_policy.invokeExact(context, policy);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_context_register_uri_scheme(long context, byte[] scheme, long callback, long user_data, long user_data_destroy_func) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment schemeSeg = bytes(arena, scheme);
			F.webkit_web_context_register_uri_scheme.invokeExact(context, schemeSeg.address(), callback, user_data, user_data_destroy_func);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_context_add_path_to_sandbox(long context, byte[] path, boolean read_only) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment pathSeg = bytes(arena, path);
			F.webkit_web_context_add_path_to_sandbox.invokeExact(context, pathSeg.address(), read_only ? 1 : 0);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static int webkit_web_view_can_go_back(long web_view) {
		try {
			return (int) F.webkit_web_view_can_go_back.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_get_main_resource(long web_view) {
		try {
			return (long) F.webkit_web_view_get_main_resource.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_get_context(long web_view) {
		try {
			return (long) F.webkit_web_view_get_context.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static int webkit_web_view_can_go_forward(long web_view) {
		try {
			return (int) F.webkit_web_view_can_go_forward.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static int webkit_web_view_can_show_mime_type(long web_view, long mime_type) {
		try {
			return (int) F.webkit_web_view_can_show_mime_type.invokeExact(web_view, mime_type);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static double webkit_web_view_get_estimated_load_progress(long web_view) {
		try {
			return (double) F.webkit_web_view_get_estimated_load_progress.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_get_page_id(long web_view) {
		try {
			return (long) F.webkit_web_view_get_page_id.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_get_settings(long web_view) {
		try {
			return (long) F.webkit_web_view_get_settings.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_get_user_content_manager(long web_view) {
		try {
			return (long) F.webkit_web_view_get_user_content_manager.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_get_title(long web_view) {
		try {
			return (long) F.webkit_web_view_get_title.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_get_uri(long web_view) {
		try {
			return (long) F.webkit_web_view_get_uri.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_get_window_properties(long webView) {
		try {
			return (long) F.webkit_web_view_get_window_properties.invokeExact(webView);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_window_properties_get_geometry(long webKitWindowProperties, GdkRectangle rectangle) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment rectangleSeg = arena.allocate(GDK_RECTANGLE);
			F.webkit_window_properties_get_geometry.invokeExact(webKitWindowProperties, rectangleSeg.address());
			read(rectangleSeg, rectangle);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_view_go_back(long web_view) {
		try {
			F.webkit_web_view_go_back.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_view_go_forward(long web_view) {
		try {
			F.webkit_web_view_go_forward.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_view_load_html(long web_view, byte[] content, byte[] base_uri) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment contentSeg = bytes(arena, content);
			MemorySegment base_uriSeg = bytes(arena, base_uri);
			F.webkit_web_view_load_html.invokeExact(web_view, contentSeg.address(), base_uriSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_view_load_bytes(long web_view, long bytes, byte[] mime_type, byte[] encoding, byte[] base_uri) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment mime_typeSeg = bytes(arena, mime_type);
			MemorySegment encodingSeg = bytes(arena, encoding);
			MemorySegment base_uriSeg = bytes(arena, base_uri);
			F.webkit_web_view_load_bytes.invokeExact(web_view, bytes, mime_typeSeg.address(), encodingSeg.address(), base_uriSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_view_load_request(long web_view, long request) {
		try {
			F.webkit_web_view_load_request.invokeExact(web_view, request);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_view_load_uri(long web_view, byte[] uri) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment uriSeg = bytes(arena, uri);
			F.webkit_web_view_load_uri.invokeExact(web_view, uriSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_new() {
		try {
			return (long) F.webkit_web_view_new.invokeExact();
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_new_with_related_view(long web_view) {
		try {
			return (long) F.webkit_web_view_new_with_related_view.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_javascript_result_get_global_context(long js_result) {
		try {
			return (long) F.webkit_javascript_result_get_global_context.invokeExact(js_result);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_javascript_result_get_value(long js_result) {
		try {
			return (long) F.webkit_javascript_result_get_value.invokeExact(js_result);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_view_reload(long web_view) {
		try {
			F.webkit_web_view_reload.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_view_run_javascript(long web_view, byte[] script, long cancellable, long callback, long user_data) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment scriptSeg = bytes(arena, script);
			F.webkit_web_view_run_javascript.invokeExact(web_view, scriptSeg.address(), cancellable, callback, user_data);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_resource_get_data(long webKitWebResource, long gCancellable, long GAsyncReadyCallback, long user_data) {
		try {
			F.webkit_web_resource_get_data.invokeExact(webKitWebResource, gCancellable, GAsyncReadyCallback, user_data);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_resource_get_data_finish(long WebKitWebResource, long GAsyncResult, long[] gsize, long[] GError) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment gsizeSeg = longs(arena, gsize);
			MemorySegment GErrorSeg = longs(arena, GError);
			long rc = (long) F.webkit_web_resource_get_data_finish.invokeExact(WebKitWebResource, GAsyncResult, gsizeSeg.address(), GErrorSeg.address());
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
			long rc = (long) F.webkit_web_view_run_javascript_finish.invokeExact(web_view, GAsyncResult, gerrorSeg.address());
			copyBack(gerrorSeg, gerror);
			return rc;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_view_evaluate_javascript(long web_view, byte[] script, long length, long world_name, long source_uri, long cancellable, long callback, long user_data) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment scriptSeg = bytes(arena, script);
			F.webkit_web_view_evaluate_javascript.invokeExact(web_view, scriptSeg.address(), length, world_name, source_uri, cancellable, callback, user_data);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_evaluate_javascript_finish(long web_view, long result, long[] error) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment errorSeg = longs(arena, error);
			long rc = (long) F.webkit_web_view_evaluate_javascript_finish.invokeExact(web_view, result, errorSeg.address());
			copyBack(errorSeg, error);
			return rc;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static boolean jsc_value_is_boolean(long value) {
		try {
			return (int) F.jsc_value_is_boolean.invokeExact(value) != 0;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static boolean jsc_value_to_boolean(long value) {
		try {
			return (int) F.jsc_value_to_boolean.invokeExact(value) != 0;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static boolean jsc_value_is_string(long value) {
		try {
			return (int) F.jsc_value_is_string.invokeExact(value) != 0;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long jsc_value_to_string(long value) {
		try {
			return (long) F.jsc_value_to_string.invokeExact(value);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static boolean jsc_value_is_null(long value) {
		try {
			return (int) F.jsc_value_is_null.invokeExact(value) != 0;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static boolean jsc_value_is_undefined(long value) {
		try {
			return (int) F.jsc_value_is_undefined.invokeExact(value) != 0;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static boolean jsc_value_is_object(long value) {
		try {
			return (int) F.jsc_value_is_object.invokeExact(value) != 0;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static boolean jsc_value_is_number(long value) {
		try {
			return (int) F.jsc_value_is_number.invokeExact(value) != 0;
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static double jsc_value_to_double(long value) {
		try {
			return (double) F.jsc_value_to_double.invokeExact(value);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static int jsc_value_to_int32(long value) {
		try {
			return (int) F.jsc_value_to_int32.invokeExact(value);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long jsc_value_object_get_property(long value, byte[] name) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment nameSeg = bytes(arena, name);
			return (long) F.jsc_value_object_get_property.invokeExact(value, nameSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long jsc_value_object_get_property_at_index(long value, int index) {
		try {
			return (long) F.jsc_value_object_get_property_at_index.invokeExact(value, index);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_web_view_stop_loading(long web_view) {
		try {
			F.webkit_web_view_stop_loading.invokeExact(web_view);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_website_data_manager_clear(long manager, long types, long timespan, long cancellable, long callback, long user_data) {
		try {
			F.webkit_website_data_manager_clear.invokeExact(manager, types, timespan, cancellable, callback, user_data);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_response_policy_decision_get_response(long decision) {
		try {
			return (long) F.webkit_response_policy_decision_get_response.invokeExact(decision);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_uri_request_new(byte[] uri) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment uriSeg = bytes(arena, uri);
			return (long) F.webkit_uri_request_new.invokeExact(uriSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_uri_request_get_http_headers(long request) {
		try {
			return (long) F.webkit_uri_request_get_http_headers.invokeExact(request);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_uri_request_get_uri(long request) {
		try {
			return (long) F.webkit_uri_request_get_uri.invokeExact(request);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_uri_response_get_mime_type(long responce) {
		try {
			return (long) F.webkit_uri_response_get_mime_type.invokeExact(responce);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_uri_scheme_request_finish(long request, long stream, long stream_length, byte[] content_type) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment content_typeSeg = bytes(arena, content_type);
			F.webkit_uri_scheme_request_finish.invokeExact(request, stream, stream_length, content_typeSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_uri_scheme_request_get_uri(long request) {
		try {
			return (long) F.webkit_uri_scheme_request_get_uri.invokeExact(request);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_uri_scheme_request_get_web_view(long request) {
		try {
			return (long) F.webkit_uri_scheme_request_get_web_view.invokeExact(request);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_user_content_manager_add_script(long manager, long script) {
		try {
			F.webkit_user_content_manager_add_script.invokeExact(manager, script);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_user_content_manager_remove_all_scripts(long manager) {
		try {
			F.webkit_user_content_manager_remove_all_scripts.invokeExact(manager);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_security_manager_register_uri_scheme_as_secure(long security_manager, byte[] scheme) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment schemeSeg = bytes(arena, scheme);
			F.webkit_security_manager_register_uri_scheme_as_secure.invokeExact(security_manager, schemeSeg.address());
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_user_script_new(byte[] source, int injected_frames, int injection_time, long allow_list, long block_list) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment sourceSeg = bytes(arena, source);
			return (long) F.webkit_user_script_new.invokeExact(sourceSeg.address(), injected_frames, injection_time, allow_list, block_list);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_user_script_unref(long user_script) {
		try {
			F.webkit_user_script_unref.invokeExact(user_script);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static long webkit_web_view_get_find_controller(long webView) {
		try {
			return (long) F.webkit_web_view_get_find_controller.invokeExact(webView);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_find_controller_search(long findController, byte[] textToSearch, int options, int max_match_count) {
		try (Arena arena = Arena.ofConfined()) {
			MemorySegment textToSearchSeg = bytes(arena, textToSearch);
			F.webkit_find_controller_search.invokeExact(findController, textToSearchSeg.address(), options, max_match_count);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_find_controller_search_next(long findController) {
		try {
			F.webkit_find_controller_search_next.invokeExact(findController);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_find_controller_search_previous(long findController) {
		try {
			F.webkit_find_controller_search_previous.invokeExact(findController);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}

	public static void webkit_find_controller_search_finish(long findController) {
		try {
			F.webkit_find_controller_search_finish.invokeExact(findController);
		} catch (Throwable t) {
			throw rethrow(t);
		}
	}
}
