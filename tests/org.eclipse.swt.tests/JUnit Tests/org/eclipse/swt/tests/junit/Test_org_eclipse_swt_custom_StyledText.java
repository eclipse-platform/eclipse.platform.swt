/*******************************************************************************
 * Copyright (c) 2000, 2025 IBM Corporation and others.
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
package org.eclipse.swt.tests.junit;


import static org.eclipse.swt.tests.junit.SwtTestUtil.JENKINS_DETECT_ENV_VAR;
import static org.eclipse.swt.tests.junit.SwtTestUtil.JENKINS_DETECT_REGEX;
import static org.eclipse.swt.tests.junit.SwtTestUtil.hasPixel;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.BidiSegmentListener;
import org.eclipse.swt.custom.CaretListener;
import org.eclipse.swt.custom.ExtendedModifyListener;
import org.eclipse.swt.custom.LineBackgroundListener;
import org.eclipse.swt.custom.LineStyleEvent;
import org.eclipse.swt.custom.LineStyleListener;
import org.eclipse.swt.custom.MovementEvent;
import org.eclipse.swt.custom.MovementListener;
import org.eclipse.swt.custom.ST;
import org.eclipse.swt.custom.StyleRange;
import org.eclipse.swt.custom.StyledText;
import org.eclipse.swt.custom.StyledTextContent;
import org.eclipse.swt.custom.TextChangeListener;
import org.eclipse.swt.custom.TextChangedEvent;
import org.eclipse.swt.custom.TextChangingEvent;
import org.eclipse.swt.custom.VerifyKeyListener;
import org.eclipse.swt.dnd.Clipboard;
import org.eclipse.swt.dnd.HTMLTransfer;
import org.eclipse.swt.dnd.RTFTransfer;
import org.eclipse.swt.dnd.TextTransfer;
import org.eclipse.swt.dnd.Transfer;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.events.VerifyListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.FontData;
import org.eclipse.swt.graphics.FontMetrics;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.GlyphMetrics;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.graphics.TextLayout;
import org.eclipse.swt.internal.BidiUtil;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.printing.Printer;
import org.eclipse.swt.widgets.Caret;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.ScrollBar;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swt.widgets.Widget;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIfEnvironmentVariable;

/**
 * Automated Test Suite for class org.eclipse.swt.custom.StyledText
 *
 * @see org.eclipse.swt.custom.StyledText
 */
@SuppressWarnings("restriction")
public class Test_org_eclipse_swt_custom_StyledText extends Test_org_eclipse_swt_widgets_Canvas {

StyledText text;
final static Color RED = new Color(255,0,0);
final static Color BLUE = new Color(0,0,255);
final static Color GREEN = new Color(0,255,0);
final static Color YELLOW = new Color(255,255,0);
final static Color CYAN = new Color(0,255,255);
final static Color PURPLE = new Color(255,0,255);
final static String PLATFORM_LINE_DELIMITER = System.lineSeparator();
private boolean listenerCalled;
private boolean listener2Called;

@Override
@BeforeEach
public void setUp() {
	super.setUp();
	text = new StyledText(shell, SWT.NULL);
	setWidget(text);
}

// this method must not be public so that the auto-gen tool keeps it
private StyleRange[] defaultStyles() {
	return new StyleRange[] {
		getStyle(0,48,RED,YELLOW),
		getStyle(58,10,BLUE,CYAN),
		getStyle(68,10,GREEN,PURPLE)};
}
// this method must not be public so that the auto-gen tool keeps it
private String textString() {
	return "This is the text component in testing\nNew Line1\nNew Line2\nNew Line3\nNew Line4.";
}
boolean isBidiCaret() {
	return BidiUtil.isBidiPlatform();
}
// this method must not be public so that the auto-gen tool keeps it
private StyleRange getStyle(int start, int length, Color fg, Color bg) {
	StyleRange style = new StyleRange();
	style.start = start;
	style.length = length;
	if (fg != null) style.foreground = fg;
	else style.foreground = null;
	if (bg != null) style.background = bg;
	else style.background = null;
	return style;
}

@Override
@Test
public void test_ConstructorLorg_eclipse_swt_widgets_CompositeI(){
	StyledText text = new StyledText(shell, SWT.READ_ONLY);

	assertFalse(text.getEditable());
	text.dispose();

	text = new StyledText(shell, SWT.H_SCROLL | SWT.V_SCROLL | SWT.SINGLE);
	assertNull(text.getVerticalBar());
	assertNull(text.getHorizontalBar());
	text.dispose();
}

@Test
public void test_getTextBounds() {
	StyledText text = new StyledText(shell,SWT.BORDER);
	try {
		text.setText("\r\n\r\ntext");
		int firstLineOffset = text.getOffsetAtLine(0);
		Rectangle r = text.getTextBounds(firstLineOffset, firstLineOffset);
		assertEquals(0,r.x);
		assertEquals(0,r.y);
		assertEquals(0,r.width);
		assertTrue(r.height > 0);

		text.setText("\r\n\r\ntext");
		int thirdLineOffset = text.getOffsetAtLine(2);
		r = text.getTextBounds(thirdLineOffset, thirdLineOffset);
		assertEquals(0, r.x);
		assertTrue(r.y > 0);
		assertTrue(r.width > 0);
		assertTrue(r.height > 0);
	}finally {
		text.dispose();
	}
}

@Test
public void test_replaceTextRangeWithVariableHeight() {
	shell.setLayout(new FillLayout());
	StyledText styledText = new StyledText(shell, SWT.BORDER | SWT.V_SCROLL);
	Text text = new Text(shell, SWT.BORDER);
	try {
		String lines = IntStream.range(0, 10)
				.collect(StringBuilder::new, (s, i) -> s.append("line " + (i + 1) + "\n"), StringBuilder::append).toString();
		styledText.setText(lines);
		StyleRange style = new StyleRange();
		style.start = 0;
		style.length = lines.length();
		style.font = styledText.getFont(); // To make the line-height non-fixed
		styledText.setStyleRange(style);

		shell.setSize(100, 3 * styledText.getLineHeight());
		shell.open();

		text.setFocus();
		styledText.setTopIndex(styledText.getLineCount() - 1);
		assertFalse(styledText.isFocusControl());
		// ensure no IllegalArgumentException is thrown when styledText control has not the focus and the text is replaced
		styledText.replaceTextRange(0, styledText.getCharCount(), "");
	}finally {
		styledText.dispose();
		text.dispose();
	}
}

@Test
public void test_replaceTextRangeRemovingTopLineWithVariableHeight() {
	shell.setLayout(new FillLayout());
	StyledText styledText = new StyledText(shell, SWT.BORDER | SWT.V_SCROLL | SWT.WRAP);
	Text text = new Text(shell, SWT.BORDER);
	try {
		styledText.setText("\n".repeat(20) + "wrapped ".repeat(20));
		shell.setSize(300, 5 * styledText.getLineHeight());
		shell.open();

		text.setFocus();
		styledText.setTopIndex(styledText.getLineCount() - 1);
		assertFalse(styledText.isFocusControl());
		assertTrue(styledText.getTopIndex() > 0);
		styledText.replaceTextRange(0, 2, "");
		assertTrue(styledText.getTopIndex() > 0);
		styledText.replaceTextRange(0, 18, "");
		assertEquals(1, styledText.getLineCount());
		assertEquals(0, styledText.getTopIndex());
	} finally {
		styledText.dispose();
		text.dispose();
	}
}

@Test
public void test_addExtendedModifyListenerLorg_eclipse_swt_custom_ExtendedModifyListener() {
	final String line = "Line1";
	ExtendedModifyListener listener = event -> {
		listenerCalled = true;
		assertEquals(0, event.start);
		assertEquals(line.length(), event.length);
		assertEquals("", event.replacedText);
	};

	assertThrows(IllegalArgumentException.class, ()->
		text.addExtendedModifyListener(null));

	// test whether all content modifying API methods send an ExtendedModify event
	text.addExtendedModifyListener(listener);

	listenerCalled = false;
	text.append(line);
	assertTrue(listenerCalled);

	listenerCalled = false;
	text.insert(line);
	assertTrue(listenerCalled);

	listenerCalled = false;
	text.removeExtendedModifyListener(listener);
	listener = event -> {
		listenerCalled = true;
		assertEquals(0, event.start);
		assertEquals(line.length(), event.length);
		assertEquals(line.substring(0, 1), event.replacedText);
	};
	text.addExtendedModifyListener(listener);
	text.replaceTextRange(0, 1, line);
	assertTrue(listenerCalled);

	listenerCalled = false;
	text.removeExtendedModifyListener(listener);
	listener = event -> {
		listenerCalled = true;
		assertEquals(0, event.start);
		assertEquals(line.length(), event.length);
		assertEquals(line + line.substring(1, line.length()) + line, event.replacedText);
	};
	text.addExtendedModifyListener(listener);
	text.setText(line);
	assertTrue(listenerCalled);

	listenerCalled = false;
	text.removeExtendedModifyListener(listener);
	// cause StyledText to call the listener.
	text.setText(line);
	assertFalse(listenerCalled);
}

@Test
public void test_setKeyBindingII(){
	text.setKeyBinding(SWT.DEL, SWT.NULL);
	assertEquals(SWT.NULL, text.getKeyBinding(SWT.DEL));
	text.setKeyBinding(SWT.DEL, ST.LINE_UP);
	assertEquals(ST.LINE_UP, text.getKeyBinding(SWT.DEL));
	text.setKeyBinding(SWT.DEL | SWT.MOD2, ST.SELECT_PAGE_UP);
	assertEquals(ST.SELECT_PAGE_UP, text.getKeyBinding(SWT.DEL | SWT.MOD2));
	text.setKeyBinding(SWT.DEL | SWT.MOD2, ST.PAGE_UP);
	assertEquals(ST.PAGE_UP, text.getKeyBinding(SWT.DEL | SWT.MOD2));
	text.setKeyBinding(SWT.KEYPAD_CR, ST.LINE_END);
	assertEquals(ST.LINE_END, text.getKeyBinding(SWT.KEYPAD_CR));
	text.setKeyBinding(SWT.KEYPAD_CR | SWT.MOD1, ST.LINE_START);
	assertEquals(ST.LINE_START, text.getKeyBinding(SWT.KEYPAD_CR | SWT.MOD1));
	text.setKeyBinding(-1, ST.PAGE_UP);
	text.setKeyBinding(-1, -1);
}

@Test
public void test_addBidiSegmentListenerLorg_eclipse_swt_custom_BidiSegmentListener() {
	String line = "Line1";
	BidiSegmentListener listener = _ -> listenerCalled = true;

	assertThrows( IllegalArgumentException.class, ()->
		text.addBidiSegmentListener(null));

	listenerCalled = false;
	text.setText(line);
	text.addBidiSegmentListener(listener);
	// cause StyledText to call the BidiSegmentListener.
	text.getLocationAtOffset(0);
	if (SwtTestUtil.isBidi()) {
		assertTrue(listenerCalled);
	} else {
		assertFalse(listenerCalled);
	}
	listenerCalled = false;
	text.removeBidiSegmentListener(listener);
	// cause StyledText to call the BidiSegmentListener.
	text.getLocationAtOffset(0);
	assertFalse(listenerCalled);
}

@Test
public void test_addCaretListener_passingNullThrowsException() {
	assertThrows(IllegalArgumentException.class, () -> text.addCaretListener(null));
}

@Test
public void test_addCaretListener_CaretListenerCalled() {
	listenerCalled = false;
	CaretListener listener = _ -> listenerCalled = true;
	text.setText("Line1");
	text.addCaretListener(listener);
	text.setCaretOffset(1);
	assertTrue(listenerCalled);
}

@Test
public void test_removeCaretListener_CaretListenerNotCalled() {
	listenerCalled = false;
	CaretListener listener = _ -> listenerCalled = true;
	text.addCaretListener(listener);
	text.removeCaretListener(listener);
	text.setCaretOffset(1);
	assertFalse(listenerCalled);
}

@Tag("clipboard")
@Test
public void test_addLineBackgroundListenerLorg_eclipse_swt_custom_LineBackgroundListener() {
	String line = "Line1";
	LineBackgroundListener listener = _ -> listenerCalled = true;

	assertThrows(IllegalArgumentException.class, ()->
		text.addLineBackgroundListener(null));

	listenerCalled = false;
	text.setText(line);
	text.addLineBackgroundListener(listener);
	// cause StyledText to call the listener.
	text.setSelection(0, text.getCharCount());
	text.copy();
	assertTrue(listenerCalled);

	listenerCalled = false;
	text.removeLineBackgroundListener(listener);
	// cause StyledText to call the listener.
	text.setText(line);
	text.setSelection(0, text.getCharCount());
	text.copy();
	assertFalse(listenerCalled);
}

@Tag("clipboard")
@Test
public void test_addLineStyleListenerLorg_eclipse_swt_custom_LineStyleListener() {
	String line = "Line1";
	LineStyleListener listener = _ -> listenerCalled = true;

	assertThrows(IllegalArgumentException.class, () -> text.addLineStyleListener(null));

	listenerCalled = false;
	text.setText(line);
	text.addLineStyleListener(listener);
	// cause StyledText to call the listener.
	text.setSelection(0, text.getCharCount());
	text.copy();
	assertTrue(listenerCalled);

	listenerCalled = false;
	text.removeLineStyleListener(listener);
	// cause StyledText to call the listener.
	text.setText(line);
	text.setSelection(0, text.getCharCount());
	text.copy();
	assertFalse(listenerCalled);
}

@Test
public void test_addModifyListenerLorg_eclipse_swt_events_ModifyListener() {
	String line = "Line1";
	ModifyListener listener = _ -> listenerCalled = true;

	assertThrows(IllegalArgumentException.class, () -> text.addModifyListener(null));

	// test whether all content modifying API methods send a Modify event
	text.addModifyListener(listener);

	listenerCalled = false;
	text.append(line);
	assertTrue(listenerCalled);

	listenerCalled = false;
	text.insert(line);
	assertTrue(listenerCalled);

	listenerCalled = false;
	text.replaceTextRange(0, 1, line);
	assertTrue(listenerCalled);

	listenerCalled = false;
	text.setText(line);
	assertTrue(listenerCalled);

	listenerCalled = false;
	text.removeModifyListener(listener);
	// cause StyledText to call the listener.
	text.setText(line);
	assertFalse(listenerCalled);
}

@Test
public void test_addSelectionListenerLorg_eclipse_swt_events_SelectionListener() {
	String line = "Line1";
	SelectionListener listener = new SelectionListener() {
		@Override
		public void widgetSelected(SelectionEvent event) {
			listenerCalled = true;
		}
		@Override
		public void widgetDefaultSelected(SelectionEvent event) {
			listener2Called = true;
		}
	};

	assertThrows(IllegalArgumentException.class, () -> text.addSelectionListener(null));

	text.setText(line);
	listenerCalled = false;
	listener2Called = false;
	text.addSelectionListener(listener);
	// cause StyledText to call the listener.
	text.invokeAction(ST.SELECT_LINE_END);
	assertTrue(listenerCalled);
	assertFalse(listener2Called);

	listenerCalled = false;
	listener2Called = false;
	text.removeSelectionListener(listener);
	// cause StyledText to call the listener.
	text.invokeAction(ST.SELECT_LINE_END);
	assertFalse(listenerCalled);
	assertFalse(listener2Called);
}


@Test
public void test_addSelectionListenerWidgetSelectedAdapterLorg_eclipse_swt_events_SelectionListener() {
	String line = "Line1";
	SelectionListener listener = SelectionListener.widgetSelectedAdapter(_-> listenerCalled = true );

	text.setText(line);
	listenerCalled = false;
	text.addSelectionListener(listener);
	// cause StyledText to call the listener.
	text.invokeAction(ST.SELECT_LINE_END);
	assertTrue(listenerCalled);

	listenerCalled = false;
	text.removeSelectionListener(listener);
	// cause StyledText to call the listener.
	text.invokeAction(ST.SELECT_LINE_END);
	assertFalse(listenerCalled);
}

@Test
public void test_addSelectionListenerWidgetDefaultSelectedAdapterLorg_eclipse_swt_events_SelectionListener() {
	String line = "Line1";
	SelectionListener listener = SelectionListener.widgetDefaultSelectedAdapter(_-> listener2Called = true );

	text.setText(line);
	listener2Called = false;
	text.addSelectionListener(listener);
	// cause StyledText to call the listener.
	text.invokeAction(ST.SELECT_LINE_END);
	assertFalse(listener2Called);

	listener2Called = false;
	text.removeSelectionListener(listener);
	// cause StyledText to call the listener.
	text.invokeAction(ST.SELECT_LINE_END);
	assertFalse(listener2Called);
}

@Test
public void test_addVerifyKeyListenerLorg_eclipse_swt_custom_VerifyKeyListener() {
	VerifyKeyListener listener = _ -> {};

	assertThrows(IllegalArgumentException.class, () -> text.addVerifyKeyListener(null));

	// only test whether listener can be added and removed.
	// can't test listener because VerifyKey is user driven.
	text.addVerifyKeyListener(listener);
	text.removeVerifyKeyListener(listener);
}

@Test
public void test_addVerifyListenerLorg_eclipse_swt_events_VerifyListener() {
	final String line = "Line1";
	final String newLine = "NewLine1";
	final int textLength;
	VerifyListener listener = event -> {
		listenerCalled = true;
		assertEquals(0, event.start);
		assertEquals(0, event.end);
		assertEquals(line, event.text);
		event.start = 2;
		event.end = 5;
		event.text = newLine;
	};

	assertThrows(IllegalArgumentException.class, () -> text.addVerifyListener(null));

	// test whether all content modifying API sends a Verify event
	text.addVerifyListener(listener);

	listenerCalled = false;
	text.append(line);
	assertTrue(listenerCalled);
	assertEquals(newLine, text.getText());

	listenerCalled = false;
	text.insert(line);
	assertTrue(listenerCalled);
	assertEquals(newLine + newLine, text.getText());

	listenerCalled = false;
	text.removeVerifyListener(listener);
	listener = event -> {
		listenerCalled = true;
		assertEquals(0, event.start);
		assertEquals(1, event.end);
		assertEquals(line, event.text);
		event.start = 2;
		event.end = 5;
		event.text = newLine;
	};
	text.addVerifyListener(listener);
	textLength = text.getCharCount() - 1 + newLine.length();
	text.replaceTextRange(0, 1, line);
	assertTrue(listenerCalled);
	assertEquals(newLine + newLine.substring(1, newLine.length()) + newLine, text.getText());

	listenerCalled = false;
	text.removeVerifyListener(listener);
	listener = event -> {
		listenerCalled = true;
		assertEquals(0, event.start);
		assertEquals(textLength, event.end);
		assertEquals(line, event.text);
		event.start = 2;
		event.end = 5;
		event.text = newLine;
	};
	text.addVerifyListener(listener);
	text.setText(line);
	assertTrue(listenerCalled);
	assertEquals(newLine, text.getText());

	text.removeVerifyListener(listener);

	listenerCalled = false;
	listener = event -> {
		listenerCalled = true;
		assertEquals(2, event.start);
		assertEquals(newLine.length(), event.end);
		assertEquals(line, event.text);
		event.doit = false;
	};
	text.addVerifyListener(listener);
	// cause StyledText to call the listener.
	text.replaceTextRange(2, text.getCharCount() - 2, line);
	assertTrue(listenerCalled);
	assertEquals(newLine, text.getText());

	listenerCalled = false;
	text.removeVerifyListener(listener);
	// cause StyledText to call the listener.
	text.setText(line);
	assertFalse(listenerCalled);
}

@Test
public void test_addWordMovementListener_passingNullThrowsException() {
	assertThrows(IllegalArgumentException.class, () -> text.addWordMovementListener(null));
}

@Test
public void test_addWordMovementListener_invokeActionSelectWordNextCallsGetNextOffset() {
	MovementListener listener = new RecordingMovementListener();
	listenerCalled = false;
	listener2Called = false;
	text.setText("Word0 Word1 Word2");
	text.addWordMovementListener(listener);
	text.invokeAction(ST.SELECT_WORD_NEXT);
	assertFalse(listenerCalled);
	assertTrue(listener2Called);
}

@Test
public void test_addWordMovementListener_invokeActionSelectWordPreviousCallsGetPreviousOffset() {
	MovementListener listener = new RecordingMovementListener();
	listenerCalled = false;
	listener2Called = false;
	text.setText("Word0 Word1 Word2");
	text.addWordMovementListener(listener);
	text.invokeAction(ST.SELECT_WORD_PREVIOUS);
	assertTrue(listenerCalled);
	assertFalse(listener2Called);
}

@Test
public void test_removeWordMovementListener_invokeActionSelectWordCallsNoMethods() {
	MovementListener listener = new RecordingMovementListener();
	listenerCalled = false;
	listener2Called = false;
	text.setText("Word0 Word1 Word2");
	text.addWordMovementListener(listener);
	text.removeWordMovementListener(listener);
	text.invokeAction(ST.SELECT_WORD_NEXT);
	text.invokeAction(ST.SELECT_WORD_PREVIOUS);
	assertFalse(listenerCalled);
	assertFalse(listener2Called);
}

private class RecordingMovementListener implements MovementListener {
	@Override
	public void getPreviousOffset(MovementEvent event) {
		listenerCalled = true;
	}

	@Override
	public void getNextOffset(MovementEvent event) {
		listener2Called = true;
	}
}

@Test
public void test_appendLjava_lang_String() {
	String line = "Line1";

	text.append(line);
	assertEquals(line, text.getText());

	assertThrows(IllegalArgumentException.class, () -> text.append(null));

	text.append("");
	assertEquals(line, text.getText());

	text.append(line);
	assertEquals(line + line, text.getText());

	text.setText("");
	String text2 = "line\r";
	text.append(text2);
	assertEquals(text2, text.getText());

	String text3 = "line\r\nline3";
	text.append(text3);
	assertEquals(text2 + text3, text.getText());
}

@Override
@Test
public void test_computeSizeIIZ() {
	// inherited test is sufficient
}

@Test
public void test_computeSizeAlignment(){
	shell.setLayout(new GridLayout());
	StyledText singleText = new StyledText(shell, SWT.SINGLE);
	shell.layout(true);
	Point beforeAlignment = singleText.computeSize(100, SWT.DEFAULT);
	//Should not change the computed size
	singleText.setAlignment(SWT.RIGHT);
	Point afterAlignment = singleText.computeSize(100, SWT.DEFAULT);
	assertEquals(beforeAlignment, afterAlignment);
	singleText.dispose();
}
@Test
public void test_marginsCorrect(){
	shell.setLayout(new GridLayout());
	StyledText singleText = new StyledText(shell, SWT.SINGLE);
	int leftMargin = 10;
	singleText.setLeftMargin(leftMargin);
	shell.layout(true);
	singleText.setAlignment(SWT.RIGHT);
	assertEquals(leftMargin, singleText.getLeftMargin());
	singleText.setLeftMargin(leftMargin);
	assertEquals(leftMargin, singleText.getLeftMargin());
	singleText.dispose();
}

@Tag("clipboard")
@Test
public void test_copy() {
	Clipboard clipboard = new Clipboard(text.getDisplay());
	TextTransfer transfer = TextTransfer.getInstance();
	String clipboardText;
	String convertedText;

	// Start from known contents, on Wayland the contents left by an earlier test can still change
	clipboard.setContents(new String[] {"before"}, new Transfer[] {transfer});
	text.setSelectionRange(0, 0);
	text.copy();
	assertEquals("before", clipboard.getContents(transfer));

	text.setText("0123456789");
	text.setSelectionRange(0, 0);
	text.copy();
	assertEquals("before", clipboard.getContents(transfer));

	text.setSelectionRange(0, 1);
	text.copy();
	clipboardText = (String) clipboard.getContents(transfer);
	assertTrue(clipboardText != null && clipboardText.equals("0"));

	text.setSelectionRange(1, 2);
	text.copy();
	clipboardText = (String) clipboard.getContents(transfer);
	assertTrue(clipboardText != null && clipboardText.equals("12"));

	// test line delimiter conversion
	text.setText("\rLine1\nLine2\r\nLine3\n\rLine4\n");
	text.setSelectionRange(0, text.getCharCount());
	text.copy();
	clipboardText = (String) clipboard.getContents(transfer);
	if (SwtTestUtil.isWindowsOS) {
		convertedText = "\r\nLine1\r\nLine2\r\nLine3\r\n\r\nLine4\r\n";
	}
	else {
		convertedText = "\nLine1\nLine2\nLine3\n\nLine4\n";
	}
	assertTrue(clipboardText != null && clipboardText.equals(convertedText));

	// test line delimiter conversion
	text.setText("Line1\r\nLine2");
	text.setSelectionRange(0, text.getCharCount());
	text.copy();
	clipboardText = (String) clipboard.getContents(transfer);
	if (SwtTestUtil.isWindowsOS) {
		convertedText = "Line1\r\nLine2";
	}
	else {
		convertedText = "Line1\nLine2";
	}
	assertTrue(clipboardText != null && clipboardText.equals(convertedText));

	rtfCopy();
	clipboard.dispose();
}

private static StyleRange getRangeForText(String str, String subStr) {
	int index = str.indexOf(subStr);
	if (index != -1) {
		return new StyleRange(index, subStr.length(), null, null);
	}
	return null;
}

@Tag("clipboard")
@Test
public void test_clipboardWithHtml() {
	String content = "This is red, background yellow, bold, italic, underscore, big, small, super, sub.";
	text.setText(content);

	StyleRange range;
	range = getRangeForText(content, "red");
	range.foreground = new Color(0xff, 0x00, 0x00);
	text.setStyleRange(range);

	range = getRangeForText(content, "yellow");
	range.background = new Color(0xff, 0xff, 0x00);
	text.setStyleRange(range);

	range = getRangeForText(content, "bold");
	range.fontStyle = SWT.BOLD;
	text.setStyleRange(range);

	range = getRangeForText(content, "italic");
	range.fontStyle = SWT.ITALIC;
	text.setStyleRange(range);

	range = getRangeForText(content, "underscore");
	range.underlineStyle = SWT.UNDERLINE_SINGLE;
	range.underline = true;
	text.setStyleRange(range);

	range = getRangeForText(content, "big");
	Font fontArial16 = new Font(Display.getCurrent(), "Arial", 16, 0);
	range.font = fontArial16;
	text.setStyleRange(range);

	range = getRangeForText(content, "small");
	Font fontArial8 = new Font(Display.getCurrent(), "Arial", 8, SWT.NONE);
	range.font = fontArial8;
	text.setStyleRange(range);

	range = getRangeForText(content, "super");
	range.rise = 12;
	text.setStyleRange(range);
	range = getRangeForText(content, "sub");
	range.rise = -12;
	text.setStyleRange(range);

	text.selectAll();
	text.copy();

	fontArial16.dispose();
	fontArial8.dispose();
}

@Tag("clipboard")
@Test
public void test_cut() {
	Clipboard clipboard = new Clipboard(text.getDisplay());
	TextTransfer transfer = TextTransfer.getInstance();
	String clipboardText;
	String convertedText;

	// Start from known contents, on Wayland the contents left by an earlier test can still change
	clipboard.setContents(new String[] {"before"}, new Transfer[] {transfer});
	text.setSelectionRange(0, 0);
	text.cut();
	assertEquals("before", clipboard.getContents(transfer));

	text.setText("0123456789");
	text.setSelectionRange(0, 0);
	text.cut();
	assertEquals("before", clipboard.getContents(transfer));

	text.setSelectionRange(0, 1);
	text.cut();
	clipboardText = (String) clipboard.getContents(transfer);
	assertTrue(clipboardText != null && clipboardText.equals("0"));

	text.setSelectionRange(1, 2);
	text.cut();
	clipboardText = (String) clipboard.getContents(transfer);
	assertTrue(clipboardText != null && clipboardText.equals("23"));

	// test line delimiter conversion
	text.setText("\rLine1\nLine2\r\nLine3\n\rLine4\n");
	text.setSelectionRange(0, text.getCharCount());
	text.cut();
	clipboardText = (String) clipboard.getContents(transfer);
	if (SwtTestUtil.isWindowsOS) {
		convertedText = "\r\nLine1\r\nLine2\r\nLine3\r\n\r\nLine4\r\n";
	}
	else {
		convertedText = "\nLine1\nLine2\nLine3\n\nLine4\n";
	}
	assertTrue(clipboardText != null && clipboardText.equals(convertedText));

	// test line delimiter conversion
	text.setText("Line1\r\nLine2");
	text.setSelectionRange(0, text.getCharCount());
	text.cut();
	clipboardText = (String) clipboard.getContents(transfer);
	if (SwtTestUtil.isWindowsOS) {
		convertedText = "Line1\r\nLine2";
	}
	else {
		convertedText = "Line1\nLine2";
	}
	assertTrue(clipboardText != null && clipboardText.equals(convertedText));

	clipboard.dispose();
}

@Test
public void test_getCaretOffset() {
	assertEquals(0, text.getCaretOffset());
	text.setText("Line0\r\n");
	assertEquals(0, text.getCaretOffset());
	text.setTopIndex(1);
	assertEquals(0, text.getCaretOffset());
	text.replaceTextRange(text.getCharCount(), 0, "Line1");
	assertEquals(0, text.getCaretOffset());
	String newText = "Line-1\r\n";
	text.replaceTextRange(0, 0, newText);
	assertEquals(0, text.getCaretOffset());

	text.setCaretOffset(1);
	assertEquals(1, text.getCaretOffset());
	text.replaceTextRange(2, 0, newText);
	assertEquals(1, text.getCaretOffset());
	text.replaceTextRange(0, 0, newText);
	assertEquals(newText.length() + 1, text.getCaretOffset());
}

@Test
public void test_contentRandomEditsMatchModel() {
	StyledTextContent content = text.getContent();
	// no lone \r: the content does not merge a \r and a \n that an edit puts next to each other
	String[] pieces = { "a", "bc", "\n", "\r\n", "xyz\nuvw", "\n\n", "", "long piece of text without delimiter" };
	Random random = new Random(42);
	StringBuilder model = new StringBuilder();
	for (int i = 0; i < 200; i++) {
		model.append("line ").append(i).append(i % 7 == 0 ? "\r\n" : "\n");
	}
	content.setText(model.toString());
	for (int edit = 0; edit < 3000; edit++) {
		int start = random.nextInt(model.length() + 1);
		// mostly small edits, sometimes far from the previous one, sometimes large deletes
		int length = random.nextInt(10) == 0 ? random.nextInt(Math.min(400, model.length() - start) + 1)
				: random.nextInt(Math.min(4, model.length() - start) + 1);
		// do not split a \r\n delimiter, the content treats that as an invalid edit
		if (start > 0 && start < model.length() && model.charAt(start - 1) == '\r' && model.charAt(start) == '\n') start--;
		int end = start + length;
		if (end > 0 && end < model.length() && model.charAt(end - 1) == '\r' && model.charAt(end) == '\n') end++;
		length = end - start;
		String piece = pieces[random.nextInt(pieces.length)];
		if (random.nextInt(20) == 0) piece = piece.repeat(100);
		content.replaceTextRange(start, length, piece);
		model.replace(start, start + length, piece);
		if (edit % 50 == 0 || edit > 2950) {
			assertContentEquals(model.toString(), content, "after edit " + edit);
		}
	}
}

private static void assertContentEquals(String expected, StyledTextContent content, String message) {
	assertEquals(expected.length(), content.getCharCount(), message);
	assertEquals(expected, content.getTextRange(0, expected.length()), message);
	int lineStart = 0;
	int line = 0;
	for (int i = 0; i <= expected.length(); i++) {
		boolean atEnd = i == expected.length();
		char ch = atEnd ? 0 : expected.charAt(i);
		if (atEnd || ch == '\n' || ch == '\r') {
			assertEquals(lineStart, content.getOffsetAtLine(line), message + ", offset of line " + line);
			assertEquals(expected.substring(lineStart, i), content.getLine(line), message + ", line " + line);
			assertEquals(line, content.getLineAtOffset(lineStart), message + ", line at " + lineStart);
			if (atEnd) break;
			if (ch == '\r' && i + 1 < expected.length() && expected.charAt(i + 1) == '\n') i++;
			lineStart = i + 1;
			line++;
		}
	}
	assertEquals(line + 1, content.getLineCount(), message);
}

@Test
public void test_linkCursorFollowsLinkStyles() {
	assumeFalse(SwtTestUtil.isGTK4(), "GTK4 cannot move the pointer");
	Display display = text.getDisplay();
	shell.setLayout(new FillLayout());
	text.setText("link and plain text");
	shell.setSize(300, 100);
	shell.open();
	SwtTestUtil.processEvents();
	StyleRange link = new StyleRange(0, 4, null, null);
	link.underline = true;
	link.underlineStyle = SWT.UNDERLINE_LINK;
	text.setStyleRanges(new StyleRange[] { link });
	SwtTestUtil.processEvents();
	Point location = text.getLocationAtOffset(1);
	Point target = text.toDisplay(location.x + 1, location.y + text.getLineHeight() / 2);
	display.setCursorLocation(target);
	SwtTestUtil.processEvents();
	assumeTrue(target.equals(display.getCursorLocation()), "pointer could not be moved over the text");
	text.redraw();
	assertEquals(display.getSystemCursor(SWT.CURSOR_HAND), text.getCursor());
	// Reapplying identical styles reuses the cached layout.
	text.setStyleRanges(new StyleRange[] { link });
	assertEquals(display.getSystemCursor(SWT.CURSOR_HAND), text.getCursor());
	// without links the cursor no longer depends on the pointer location
	text.setStyleRanges(new StyleRange[0]);
	assertEquals(display.getSystemCursor(SWT.CURSOR_IBEAM), text.getCursor());
	text.setStyleRanges(new StyleRange[] { link });
	text.redraw();
	assertEquals(display.getSystemCursor(SWT.CURSOR_HAND), text.getCursor());
	text.setBlockSelection(true);
	text.setStyleRange(null);
	assertEquals(display.getSystemCursor(SWT.CURSOR_CROSS), text.getCursor());
}

@Test
public void test_getContent() {
	StyledTextContent content = text.getContent();

	assertNotNull(content);
	content = new StyledTextContent() {
		@Override
		public void addTextChangeListener(TextChangeListener listener) {
		}
		@Override
		public int getCharCount() {
			return 0;
		}
		@Override
		public String getLine(int lineIndex) {
			return "";
		}
		@Override
		public int getLineAtOffset(int offset) {
			return 0;
		}
		@Override
		public int getLineCount() {
			return 0;
		}
		@Override
		public String getLineDelimiter() {
			return "";
		}
		@Override
		public int getOffsetAtLine(int lineIndex) {
			return 0;
		}
		@Override
		public String getTextRange(int start, int length) {
			return "";
		}
		@Override
		public void removeTextChangeListener(TextChangeListener listener) {
		}
		@Override
		public void replaceTextRange(int start, int replaceLength, String text) {
		}
		@Override
		public void setText(String text) {
		}
	};
	text.setContent(content);
	assertEquals(content, text.getContent());
}

@Test
public void test_getDoubleClickEnabled() {
	assertTrue(text.getDoubleClickEnabled());
	text.setDoubleClickEnabled(true);
	assertTrue(text.getDoubleClickEnabled());
	text.setDoubleClickEnabled(false);
	assertFalse(text.getDoubleClickEnabled());
	text.setDoubleClickEnabled(false);
	assertFalse(text.getDoubleClickEnabled());
	text.setDoubleClickEnabled(true);
	assertTrue(text.getDoubleClickEnabled());
}

@Test
public void test_getEditable() {
	assertTrue(text.getEditable());
	text.setEditable(true);
	assertTrue(text.getEditable());
	text.setEditable(false);
	assertFalse(text.getEditable());
	text.setEditable(false);
	assertFalse(text.getEditable());
	text.setEditable(true);
	assertTrue(text.getEditable());
}

@Test
public void test_getHorizontalIndex() {
	assertEquals(0, text.getHorizontalIndex());
	text.setHorizontalIndex(-1);
	assertEquals(0, text.getHorizontalIndex());
	text.setHorizontalIndex(1);
	assertEquals(0, text.getHorizontalIndex());

	text.setText("Line0");
	assertEquals(0, text.getHorizontalIndex());
	text.setHorizontalIndex(-1);
	assertEquals(0, text.getHorizontalIndex());
	text.setHorizontalIndex(1);
	assertEquals(1, text.getHorizontalIndex());
	text.setHorizontalIndex(500);
	assertTrue(text.getHorizontalIndex() > 0);
	text.setHorizontalIndex(-1);
	assertEquals(0, text.getHorizontalIndex());
	text.setHorizontalIndex(1);
	assertEquals(1, text.getHorizontalIndex());
	// make sure the widget can be scrolled
	shell.open();
	text.setSize(10, 50);
	text.setText("Line0");
	text.setHorizontalIndex(1);
	assertEquals(1, text.getHorizontalIndex());
}

@Test
public void test_getHorizontalPixel() {
	assertEquals(0, text.getHorizontalPixel());
	text.setHorizontalIndex(-1);
	assertEquals(0, text.getHorizontalPixel());
	text.setHorizontalIndex(1);
	assertEquals(0, text.getHorizontalPixel());

	text.setText("Line0");
	assertEquals(0, text.getHorizontalPixel());
	text.setHorizontalIndex(-1);
	assertEquals(0, text.getHorizontalPixel());
	text.setHorizontalIndex(1);
	assertTrue(text.getHorizontalPixel() > 0);
	text.setHorizontalIndex(-1);
	assertEquals(0, text.getHorizontalPixel());
	text.setHorizontalIndex(1);
	assertTrue(text.getHorizontalPixel() > 0);
	// make sure the widget can be scrolled
	shell.open();
	text.setSize(10, 50);
	text.setText("Line0");
	text.setHorizontalIndex(1);
	assertTrue(text.getHorizontalPixel() > 0);
}

@Test
public void test_getKeyBindingI() {
	assertEquals(ST.DELETE_NEXT, text.getKeyBinding(SWT.DEL));
	text.setKeyBinding(SWT.DEL, ST.LINE_UP);
	assertEquals(ST.LINE_UP, text.getKeyBinding(SWT.DEL));
	text.setKeyBinding(SWT.DEL | SWT.MOD2, ST.SELECT_PAGE_UP);
	assertEquals(ST.SELECT_PAGE_UP, text.getKeyBinding(SWT.DEL | SWT.MOD2));
	text.setKeyBinding(SWT.DEL | SWT.MOD2, ST.PAGE_UP);
	assertEquals(ST.PAGE_UP, text.getKeyBinding(SWT.DEL | SWT.MOD2));
	assertEquals(SWT.NULL, text.getKeyBinding(-1));
	assertEquals(SWT.NULL, text.getKeyBinding(SWT.F2));
}

@Test
public void test_getCharCount() {
	assertEquals(0, text.getCharCount());
	text.setText("Line0");
	assertEquals(5, text.getCharCount());
	text.setText("");
	assertEquals(0, text.getCharCount());
	text.setText("Line0\n");
	assertEquals(6, text.getCharCount());
}

@Test
public void test_getLineBackgroundI() {
	String textString = "L1\nL2\nL3\nL4";
	text.setText(textString);
	assertNull(text.getLineBackground(0));
	text.setLineBackground(1,1,YELLOW);
	text.setLineBackground(2,1,BLUE);
	assertEquals(YELLOW, text.getLineBackground(1));
	assertEquals(BLUE, text.getLineBackground(2));
}

@Test
public void test_getLineCount() {
	String delimiterString = "\r\n";
	assertEquals(1, text.getLineCount());
	text.append("dddasd" + delimiterString);
	assertEquals(2, text.getLineCount());
	text.append("ddasdasdasdasd" + delimiterString);
	assertEquals(3, text.getLineCount());


	text.setText("01234567890");
	text.setSelection(4);
	assertEquals(1, text.getLineCount());
	text.insert(delimiterString);
	assertEquals(2, text.getLineCount());
}

@Test
public void test_getLineAtOffsetI() {
	assertEquals(0, text.getLineAtOffset(0));

	assertThrows(IllegalArgumentException.class, () ->text.getLineAtOffset(-1));
	assertThrows(IllegalArgumentException.class, () ->text.getLineAtOffset(100));

	text.setText("Line0\r\n");
	assertEquals(0, text.getLineAtOffset(4));
	assertEquals(0, text.getLineAtOffset(5));
	assertEquals(0, text.getLineAtOffset(6));
	assertEquals(1, text.getLineAtOffset(7));

	assertThrows(IllegalArgumentException.class, () ->text.getLineAtOffset(8));
}

@Test
public void test_getLineDelimiter() {
	final String lineDelimiter = "\n";
	StyledTextContent content = text.getContent();

	assertEquals(content.getLineDelimiter(), text.getLineDelimiter());

	content = new StyledTextContent() {
		@Override
		public void addTextChangeListener(TextChangeListener listener) {
		}
		@Override
		public int getCharCount() {
			return 0;
		}
		@Override
		public String getLine(int lineIndex) {
			return "";
		}
		@Override
		public int getLineAtOffset(int offset) {
			return 0;
		}
		@Override
		public int getLineCount() {
			return 0;
		}
		@Override
		public String getLineDelimiter() {
			return lineDelimiter;
		}
		@Override
		public int getOffsetAtLine(int lineIndex) {
			return 0;
		}
		@Override
		public String getTextRange(int start, int length) {
			return "";
		}
		@Override
		public void removeTextChangeListener(TextChangeListener listener) {
		}
		@Override
		public void replaceTextRange(int start, int replaceLength, String text) {
		}
		@Override
		public void setText(String text) {
		}
	};
	text.setContent(content);
	assertEquals(lineDelimiter, text.getLineDelimiter());
}

@Test
public void test_getLineHeight() {
	assertTrue(text.getLineHeight() > 0);
}

@Tag("gtk4-todo")
@Test
public void test_getLineIndex () {
	test_getLineIndex(text);
	StyledText text2 = new StyledText(shell, SWT.WRAP);
	test_getLineIndex(text2);
	text2.dispose();
}

void test_getLineIndex (StyledText text) {
	int lineHeight = text.getLineHeight();

	text.setText("Line0\nLine1\nLine2");
	text.setSize(400, lineHeight * 3);
	assertEquals(0, text.getLineIndex(-100));
	assertEquals(0, text.getLineIndex(-1));
	assertEquals(0, text.getLineIndex(0));
	assertEquals(0, text.getLineIndex(lineHeight / 2));
	assertEquals(0, text.getLineIndex(lineHeight - 1));
	assertEquals(1, text.getLineIndex(lineHeight));
	assertEquals(1, text.getLineIndex(lineHeight + lineHeight / 2));
	assertEquals(1, text.getLineIndex(2 * lineHeight - 1));
	assertEquals(2, text.getLineIndex(2 * lineHeight));
	assertEquals(2, text.getLineIndex(2 * lineHeight + lineHeight / 2));
	assertEquals(2, text.getLineIndex(3 * lineHeight - 1));
	assertEquals(2, text.getLineIndex(3 * lineHeight));
	assertEquals(2, text.getLineIndex(10 * lineHeight));

	text.setSize(400, lineHeight);
	text.setTopIndex(1);
	assertEquals(0, text.getLineIndex(-10 * lineHeight));
	assertEquals(0, text.getLineIndex(-lineHeight));
	assertEquals(0, text.getLineIndex(-lineHeight / 2));
	assertEquals(1, text.getLineIndex(0));
	assertEquals(1, text.getLineIndex(lineHeight - 1));
	assertEquals(2, text.getLineIndex(lineHeight));
	assertEquals(2, text.getLineIndex(2 * lineHeight));
	assertEquals(2, text.getLineIndex(10 * lineHeight));


	text.setTopIndex(2);
	assertEquals(0, text.getLineIndex(-10 * lineHeight));
	assertEquals(0, text.getLineIndex(-2 * lineHeight));
	assertEquals(0, text.getLineIndex(-lineHeight - 1));
	assertEquals(1, text.getLineIndex(-lineHeight));
	assertEquals(1, text.getLineIndex(-1));
	assertEquals(2, text.getLineIndex(0));
	assertEquals(2, text.getLineIndex(lineHeight - 1));
	assertEquals(2, text.getLineIndex(lineHeight));
	assertEquals(2, text.getLineIndex(10 * lineHeight));


	text.setTopIndex(0);
	text.setSize(400, 0);
	assertEquals(0, text.getLineIndex(-100));
	assertEquals(0, text.getLineIndex(-1));
	assertEquals(0, text.getLineIndex(0));
	assertEquals(0, text.getLineIndex(lineHeight / 2));
	assertEquals(0, text.getLineIndex(lineHeight - 1));
	assertEquals(1, text.getLineIndex(lineHeight));
	assertEquals(1, text.getLineIndex(lineHeight + lineHeight / 2));
	assertEquals(1, text.getLineIndex(2 * lineHeight - 1));
	assertEquals(2, text.getLineIndex(2 * lineHeight));
	assertEquals(2, text.getLineIndex(2 * lineHeight + lineHeight / 2));
	assertEquals(2, text.getLineIndex(3 * lineHeight - 1));
	assertEquals(2, text.getLineIndex(3 * lineHeight));
	assertEquals(2, text.getLineIndex(10 * lineHeight));

	text.setTopPixel(3 * lineHeight);
	assertEquals(0, text.getLineIndex(-3 * lineHeight -100));
	assertEquals(0, text.getLineIndex(-3 * lineHeight));
	assertEquals(0, text.getLineIndex(-2 * lineHeight - 1));
	assertEquals(1, text.getLineIndex(-2 * lineHeight));
	assertEquals(1, text.getLineIndex(-lineHeight - 1));
	assertEquals(2, text.getLineIndex(-lineHeight));
	assertEquals(2, text.getLineIndex(0));
	assertEquals(2, text.getLineIndex(100));

	text.setTopPixel(0);
	text.setText("");
	assertEquals(0, text.getLineIndex(-1));
	assertEquals(0, text.getLineIndex(-100));
	assertEquals(0, text.getLineIndex(0));
	assertEquals(0, text.getLineIndex(1));
	assertEquals(0, text.getLineIndex(100));
}

@Tag("gtk4-todo")
@Test
public void test_getLinePixel () {
	test_getLinePixel(text);
	StyledText text2 = new StyledText(shell, SWT.WRAP);
	test_getLinePixel(text2);
	text2.dispose();
}

void test_getLinePixel(StyledText text) {
	int lineHeight = text.getLineHeight();

	text.setText("Line0\nLine1\nLine2");
	text.setSize(400, lineHeight * 3);
	assertEquals(0, text.getLinePixel(-100));
	assertEquals(0, text.getLinePixel(0));
	assertEquals(lineHeight, text.getLinePixel(1));
	assertEquals(2 * lineHeight, text.getLinePixel(2));
	assertEquals(3 * lineHeight, text.getLinePixel(3));
	assertEquals(3 * lineHeight, text.getLinePixel(100));

	text.setSize(400, 0);
	assertEquals(0, text.getLinePixel(-100));
	assertEquals(0, text.getLinePixel(0));
	assertEquals(lineHeight, text.getLinePixel(1));
	assertEquals(2 * lineHeight, text.getLinePixel(2));
	assertEquals(3 * lineHeight, text.getLinePixel(3));
	assertEquals(3 * lineHeight, text.getLinePixel(100));

	text.setSize(400, lineHeight);
	text.setTopIndex(1);
	assertEquals(-lineHeight, text.getLinePixel(-100));
	assertEquals(-lineHeight, text.getLinePixel(0));
	assertEquals(0, text.getLinePixel(1));
	assertEquals(lineHeight, text.getLinePixel(2));
	assertEquals(2 * lineHeight, text.getLinePixel(3));
	assertEquals(2 * lineHeight, text.getLinePixel(100));

	text.setSize(400, 0);
	text.setTopPixel(3 * lineHeight);
	assertEquals(-3 * lineHeight, text.getLinePixel(-100));
	assertEquals(-3 * lineHeight, text.getLinePixel(0));
	assertEquals(-2 * lineHeight, text.getLinePixel(1));
	assertEquals(-lineHeight, text.getLinePixel(2));
	assertEquals(0, text.getLinePixel(3));
	assertEquals(0, text.getLinePixel(100));

	text.setTopPixel(0);
	text.setText("");
	assertEquals(0, text.getLinePixel(-10));
	assertEquals(0, text.getLinePixel(0));
	assertEquals(lineHeight, text.getLinePixel(1));
	assertEquals(lineHeight, text.getLinePixel(10));
}

@Test
public void test_getLocationAtOffsetI(){
	// copy from StyledText, has to match value used by StyledText
	final int XINSET = isBidiCaret() ? 2 : 0;

	assertEquals(new Point(XINSET, 0), text.getLocationAtOffset(0));
	assertThrows(IllegalArgumentException.class, () ->
	text.getLocationAtOffset(-1));

	assertThrows(IllegalArgumentException.class, () ->
	text.getLocationAtOffset(100));

	text.setText("Line0\r\nLine1");
	assertTrue(text.getLocationAtOffset(4).x > 0 && text.getLocationAtOffset(4).y == 0);
	assertTrue(text.getLocationAtOffset(6).x > 0 && text.getLocationAtOffset(6).y == 0);
	// x location will == StyledText x inset on bidi platforms
	assertTrue(text.getLocationAtOffset(7).x == XINSET && text.getLocationAtOffset(7).y > 0);
	assertThrows(IllegalArgumentException.class, () ->
	text.getLocationAtOffset(13));

	text.setTopIndex(1);
	assertTrue(text.getLocationAtOffset(4).x > 0 && text.getLocationAtOffset(4).y < 0);
	// x location will == StyledText x inset on bidi platforms
	assertTrue(text.getLocationAtOffset(7).x == XINSET && text.getLocationAtOffset(7).y == 0);

	text.setHorizontalIndex(1);
	assertTrue(text.getLocationAtOffset(0).x < 0 && text.getLocationAtOffset(0).y < 0);
	assertTrue(text.getLocationAtOffset(7).x < 0 && text.getLocationAtOffset(7).y == 0);
}
@Test
public void test_getOffsetAtLineI() {
	assertEquals(0, text.getOffsetAtLine(0));
	assertThrows(IllegalArgumentException.class, () -> text.getOffsetAtLine(-1));

	assertThrows(IllegalArgumentException.class, () -> text.getOffsetAtLine(100));

	text.setText("Line0\r\n");
	assertEquals(0, text.getOffsetAtLine(0));
	assertEquals(7, text.getOffsetAtLine(1));

	assertThrows(IllegalArgumentException.class, () -> text.getOffsetAtLine(2));

	text.setText("");
	assertEquals(0, text.getOffsetAtLine(0));
}
@SuppressWarnings("deprecation")
@Test
public void test_getOffsetAtLocationLorg_eclipse_swt_graphics_Point() {
	Point location;
	final int XINSET = isBidiCaret() ? 2 : 0;

	assertEquals(0, text.getOffsetAtLocation(new Point(XINSET, 0)));
	assertThrows(IllegalArgumentException.class, () -> text.getOffsetAtLocation(new Point(-1, 0)));

	assertThrows(IllegalArgumentException.class, () -> text.getOffsetAtLocation(new Point(0, -1)));

	text.setText("Line0\r\nLine1");
	location = text.getLocationAtOffset(5);
	assertTrue(text.getOffsetAtLocation(new Point(10, 0)) > 0);
	assertEquals(5, text.getOffsetAtLocation(new Point(location.x - 1, 0)));
	location = text.getLocationAtOffset(7);
	assertEquals(7, text.getOffsetAtLocation(location));
	assertThrows(IllegalArgumentException.class, () -> text.getOffsetAtLocation(new Point(100, 0)));

	assertThrows(IllegalArgumentException.class, () -> text.getOffsetAtLocation(new Point(100, 50)));

	text.setTopIndex(1);
	assertEquals(0, text.getOffsetAtLocation(new Point(XINSET, -5)));
	assertEquals(7, text.getOffsetAtLocation(new Point(XINSET, 0)));

	text.setHorizontalIndex(1);
	assertEquals(0, text.getOffsetAtLocation(new Point(XINSET + -5, -5)));
	assertEquals(7, text.getOffsetAtLocation(new Point(XINSET + -5, 0)));

	// 1GL4ZVE
	assertEquals(2, text.getOffsetAtLocation(text.getLocationAtOffset(2)));
	text.setHorizontalIndex(0);
	assertEquals(2, text.getOffsetAtLocation(text.getLocationAtOffset(2)));
}

@Test
public void test_getOffsetAtPointLorg_eclipse_swt_graphics_Point() {
	Point location;
	final int XINSET = isBidiCaret() ? 2 : 0;

	assertEquals(0, text.getOffsetAtPoint(new Point(XINSET, 0)));
	assertEquals(-1, text.getOffsetAtPoint(new Point(-1, 0)));
	assertEquals(-1, text.getOffsetAtPoint(new Point(0, -1)));

	text.setText("Line0\r\nLine1");
	location = text.getLocationAtOffset(5);
	assertTrue  (text.getOffsetAtPoint(new Point(10, 0)) > 0);
	assertEquals(5, text.getOffsetAtPoint(new Point(location.x - 1, 0)));
	location = text.getLocationAtOffset(7);
	assertEquals(7, text.getOffsetAtPoint(location));
	assertEquals(-1, text.getOffsetAtPoint(new Point(100, 0)));
	assertEquals(-1, text.getOffsetAtPoint(new Point(100, 50)));

	text.setTopIndex(1);
	assertEquals(0, text.getOffsetAtPoint(new Point(XINSET, -5)));
	assertEquals(7, text.getOffsetAtPoint(new Point(XINSET, 0)));

	text.setHorizontalIndex(1);
	assertEquals(0, text.getOffsetAtPoint(new Point(XINSET + -5, -5)));
	assertEquals(7, text.getOffsetAtPoint(new Point(XINSET + -5, 0)));

	// 1GL4ZVE
	assertEquals(2, text.getOffsetAtPoint(text.getLocationAtOffset(2)));
	text.setHorizontalIndex(0);
	assertEquals(2, text.getOffsetAtPoint(text.getLocationAtOffset(2)));
}

void testStyles (String msg, int[] resultRanges, int[] expectedRanges, StyleRange[] resultStyles, StyleRange[] expectedStyles) {
	assertNotNull(resultRanges);
	assertNotNull(expectedRanges);
	assertNotNull(resultStyles);
	assertNotNull(expectedStyles);
	assertEquals(resultRanges.length, resultStyles.length * 2);
	assertEquals(expectedRanges.length, expectedStyles.length * 2);
	assertArrayEquals(expectedRanges, resultRanges);
	assertArrayEquals(expectedStyles, resultStyles);
}

@Test
public void test_getRanges(){
	StyleRange style0 = new StyleRange();
	style0.rise = 10;
	StyleRange style1 = new StyleRange();
	style1.rise = 5;
	StyleRange style2 = new StyleRange();
	style2.rise = 30;
	StyleRange[] expectedStyles;
	int[] expectedRanges;

	// tests using the new API
	text.setText ("");
	text.setText ("0123456789");
	text.setStyleRanges(0, 0, new int[] {0, 10}, new StyleRange[] {style0});
	expectedStyles = new StyleRange[] {style0};
	expectedRanges = new int[] {0, 10};
	testStyles("Test 1", text.getRanges(0,10), expectedRanges, text.getStyleRanges(false), expectedStyles);

	text.setText ("");
	text.setText ("0123456789");
	text.setStyleRanges(0, 0, new int[] {3, 4}, new StyleRange[] {style1});
	expectedStyles = new StyleRange[] {style1};
	expectedRanges = new int[] {3, 4};
	testStyles("Test 2", text.getRanges(0,10), expectedRanges, text.getStyleRanges(false), expectedStyles);

	text.setText ("");
	text.setText ("0123456789");
	text.setStyleRanges(0, 0, new int[] {0, 10}, new StyleRange[] {style0});
	text.setStyleRanges(0, 0, new int[] {3, 4}, new StyleRange[] {style1});
	expectedStyles = new StyleRange[] {style0, style1, style0};
	expectedRanges = new int[] {0, 3, 3, 4, 7, 3};
	testStyles("Test 3", text.getRanges(0,10), expectedRanges, text.getStyleRanges(false), expectedStyles);

	text.setText ("");
	text.setText ("0123456789");
	text.setStyleRanges(0, 0, new int[] {0, 10}, new StyleRange[] {style0});
	text.setStyleRanges(0, 0, new int[] {3, 4}, new StyleRange[] {style1});
	text.setStyleRanges(0, 0, new int[] {1, 4}, new StyleRange[] {style2});
	expectedStyles = new StyleRange[] {style0, style2, style1, style0};
	expectedRanges = new int[] {0, 1, 1, 4, 5, 2, 7, 3};
	testStyles("Test 4", text.getRanges(0,10), expectedRanges, text.getStyleRanges(false), expectedStyles);

	text.setText ("");
	text.setText ("0123456789");
	text.setStyleRanges(0, 0, new int[] {0, 10}, new StyleRange[] {style0});
	text.setStyleRanges(0, 0, new int[] {3, 4}, new StyleRange[] {style1});
	text.setStyleRanges(0, 0, new int[] {1, 8}, new StyleRange[] {style2});
	expectedStyles = new StyleRange[] {style0, style2, style0};
	expectedRanges = new int[] {0, 1, 1, 8, 9, 1};
	testStyles("Test 5", text.getRanges(0,10), expectedRanges, text.getStyleRanges(false), expectedStyles);

	text.setText ("");
	text.setText ("0123456789");
	text.setStyleRanges(0, 0, new int[] {0, 10}, new StyleRange[] {style0});
	text.setStyleRanges(0, 0, new int[] {3, 4}, new StyleRange[] {style1});
	text.setStyleRanges(0, 0, new int[] {0, 5}, new StyleRange[] {style2});
	expectedStyles = new StyleRange[] {style2, style1, style0};
	expectedRanges = new int[] {0, 5, 5, 2, 7, 3};
	testStyles("Test 6", text.getRanges(0,10), expectedRanges, text.getStyleRanges(false), expectedStyles);

	text.setText ("");
	text.setText ("0123456789");
	text.setStyleRanges(0, 0, new int[] {0, 10}, new StyleRange[] {style0});
	text.setStyleRanges(0, 0, new int[] {3, 4}, new StyleRange[] {style1});
	text.setStyleRanges(0, 0, new int[] {1, 6}, new StyleRange[] {style2});
	expectedStyles = new StyleRange[] {style0, style2, style0};
	expectedRanges = new int[] {0, 1, 1, 6, 7, 3};
	testStyles("Test 7", text.getRanges(0,10), expectedRanges, text.getStyleRanges(false), expectedStyles);

	text.setText ("");
	text.setText ("0123456789");
	text.setStyleRanges(0, 0, new int[] {0, 10}, new StyleRange[] {style0});
	text.setStyleRanges(0, 0, new int[] {3, 4}, new StyleRange[] {style1});
	text.setStyleRanges(0, 0, new int[] {3, 4}, new StyleRange[] {style2});
	expectedStyles = new StyleRange[] {style0, style2, style0};
	expectedRanges = new int[] {0, 3, 3, 4, 7, 3};
	testStyles("Test 8", text.getRanges(0,10), expectedRanges, text.getStyleRanges(false), expectedStyles);

	text.setText ("");
	text.setText ("0123456789");
	text.setStyleRanges(0, 0, new int[] {0, 10}, new StyleRange[] {style0});
	text.setStyleRanges(0, 0, new int[] {3, 4}, new StyleRange[] {style1});
	text.setStyleRanges(0, 0, new int[] {0, 3}, new StyleRange[] {style2});
	expectedStyles = new StyleRange[] {style2, style1, style0};
	expectedRanges = new int[] {0, 3, 3, 4, 7, 3};
	testStyles("Test 9", text.getRanges(0,10), expectedRanges, text.getStyleRanges(false), expectedStyles);

	text.setText ("");
	text.setText ("0123456789");
	text.setStyleRanges(0, 0, new int[] {0, 10}, new StyleRange[] {style0});
	text.setStyleRanges(0, 0, new int[] {3, 4}, new StyleRange[] {style1});
	text.setStyleRanges(0, 0, new int[] {7, 3}, new StyleRange[] {style2});
	expectedStyles = new StyleRange[] {style0, style1, style2};
	expectedRanges = new int[] {0, 3, 3, 4, 7, 3};
	testStyles("Test 10", text.getRanges(0,10), expectedRanges, text.getStyleRanges(false), expectedStyles);

	text.setText ("");
	text.setText ("0123456789");
	text.setStyleRanges(0, 0, new int[] {0, 10}, new StyleRange[] {style0});
	text.setStyleRanges(0, 0, new int[] {3, 4}, new StyleRange[] {style1});
	text.setStyleRanges(0, 0, new int[] {4, 2}, new StyleRange[] {style2});
	expectedStyles = new StyleRange[] {style0, style1, style2, style1, style0};
	expectedRanges = new int[] {0, 3, 3, 1, 4, 2, 6, 1, 7, 3};
	testStyles("Test 11", text.getRanges(0,10), expectedRanges, text.getStyleRanges(false), expectedStyles);

	text.setText ("");
	text.setText ("0123456789");
	text.setStyleRanges(0, 0, new int[] {0, 10}, new StyleRange[] {style0});
	text.setStyleRanges(0, 0, new int[] {3, 4}, new StyleRange[] {style1});
	text.setStyleRanges(0, 0, new int[] {2, 6}, new StyleRange[] {style2});
	expectedStyles = new StyleRange[] {style0, style2, style0};
	expectedRanges = new int[] {0, 2, 2, 6, 8, 2};
	testStyles("Test 12", text.getRanges(0,10), expectedRanges, text.getStyleRanges(false), expectedStyles);

	text.setText ("");
	text.setText ("0123456789");
	text.setStyleRanges(0, 0, new int[] {0, 10}, new StyleRange[] {style0});
	text.setStyleRanges(0, 0, new int[] {0, 10}, new StyleRange[] {style1});
	expectedStyles = new StyleRange[] {style1};
	expectedRanges = new int[] {0, 10};
	testStyles("Test 13", text.getRanges(0,10), expectedRanges, text.getStyleRanges(false), expectedStyles);

	text.setText ("");
	text.setText ("0123456789AB");
	text.setStyleRanges(0, 0, new int[] {1, 3}, new StyleRange[] {style0});
	text.setStyleRanges(0, 0, new int[] {5, 1}, new StyleRange[] {style1});
	text.setStyleRanges(0, 0, new int[] {7, 1}, new StyleRange[] {style0});
	text.setStyleRanges(0, 0, new int[] {9, 2}, new StyleRange[] {style1});
	expectedStyles = new StyleRange[] {style0, style1, style0, style1};
	expectedRanges = new int[] {1,3, 5,1, 7,1, 9,2};
	testStyles("Test 14", text.getRanges(0,12), expectedRanges, text.getStyleRanges(false), expectedStyles);

	text.setText ("");
	text.setText ("0123456789AB");
	text.setStyleRanges(0, 0, new int[] {1, 3}, new StyleRange[] {style0});
	text.setStyleRanges(0, 0, new int[] {5, 1}, new StyleRange[] {style1});
	text.setStyleRanges(0, 0, new int[] {7, 1}, new StyleRange[] {style0});
	text.setStyleRanges(0, 0, new int[] {9, 2}, new StyleRange[] {style1});
	text.setStyleRanges(0, 0, new int[] {2, 8}, new StyleRange[] {style2});
	expectedStyles = new StyleRange[] {style0, style2, style1};
	expectedRanges = new int[] {1,1, 2,8, 10,1};
	testStyles("Test 15", text.getRanges(0,12), expectedRanges, text.getStyleRanges(false), expectedStyles);

	//tests mixing the old API and the new API
	text.setText ("");
	text.setText ("0123456789");
	text.setStyleRanges(new StyleRange[]{new StyleRange(3,4,null,null,SWT.BOLD)});
	expectedStyles = new StyleRange[]{new StyleRange(3,4,null,null,SWT.BOLD)};
	expectedRanges = new int[] {3, 4};
	testStyles("Test 16", text.getRanges(0,10), expectedRanges, text.getStyleRanges(false), expectedStyles);


	//test the merging code
	text.setText ("");
	text.setText ("0123456789");
	text.setStyleRanges(new int[] {1, 3, 6, 3}, new StyleRange[] {style0, style0});
	text.setStyleRanges(0, 0, new int[] {4, 2}, new StyleRange[] {style0});
	expectedStyles = new StyleRange[] {style0};
	expectedRanges = new int[] {1, 8};
	testStyles("Test 17", text.getRanges(0,10), expectedRanges, text.getStyleRanges(false), expectedStyles);

	text.setText ("");
	text.setText ("0123456789");
	text.setStyleRanges(new int[] {1, 3, 6, 3}, new StyleRange[] {style0, style0});
	text.setStyleRanges(0, 0, new int[] {2, 6}, new StyleRange[] {style0});
	expectedStyles = new StyleRange[] {style0};
	expectedRanges = new int[] {1, 8};
	testStyles("Test 18", text.getRanges(0,10), expectedRanges, text.getStyleRanges(false), expectedStyles);

	text.setText ("");
	text.setText ("0123456789");
	text.setStyleRanges(new int[] {1, 3, 6, 3}, new StyleRange[] {style0, style0});
	text.setStyleRanges(3, 4, new int[] {0, 1, 9, 1}, new StyleRange[] {style0, style0});
	expectedStyles = new StyleRange[] {style0, style0};
	expectedRanges = new int[] {0, 3, 7, 3};
	testStyles("Test 19", text.getRanges(0,10), expectedRanges, text.getStyleRanges(false), expectedStyles);

	//tests mixing the old API and the new API
	text.setText ("");
	text.setText ("0123456789");
	text.setStyleRanges(new StyleRange[]{new StyleRange(3,4,null,null,SWT.BOLD)});
	expectedStyles = new StyleRange[]{};
	expectedRanges = new int[] {};
	testStyles("Test 20", text.getRanges(3,0), expectedRanges, text.getStyleRanges(3, 0, false), expectedStyles);

	//bug 250859 (getRanges)
	text.setText ("");
	text.setText ("The Eclipse Foundation is currently going through the exercise");
	text.setStyleRanges(new int[] {12, 10, 36, 5}, new StyleRange[] {style0, style1});
	expectedStyles = new StyleRange[] {style0};
	expectedRanges = new int[] {12, 10};
	testStyles("Test 21 (bug 250859)", text.getRanges(12, 10), expectedRanges, text.getStyleRanges(12, 10, false), expectedStyles);

	//bug 250193
	text.setText ("");
	text.setText("The Eclipse Foundation is currently going through the exercise");
	StyleRange sr1 = new StyleRange();
	sr1.underline = true;
	StyleRange sr2 = new StyleRange();
	sr2.strikeout = true;
	sr1.start = 12;
	sr1.length = 10;
	sr2.start = 36;
	sr2.length = 5;
	text.setStyleRange(sr1);
	text.setStyleRange(sr2);
	text.replaceTextRange(12, 10, "");
	expectedStyles = new StyleRange[] {sr2};
	expectedRanges = new int[] {26, 5};
	testStyles("Test 22 (bug 250193)", text.getRanges(26, 5), expectedRanges, text.getStyleRanges(26, 5, false), expectedStyles);

	//bug 212851 (getStyleRanges)
	text.setText("");
	text.setText("line0\nline1\nline2");
	text.setStyleRanges(new int[] {0,2,2,2,4,4,13,3}, new StyleRange[] {style0, style1, style2, style0});
	expectedRanges = new int[] {6, 2};
	expectedStyles = new StyleRange[] {style2};
	testStyles("Test 23 (bug 212851 - getRanges)", text.getRanges(6, 6), expectedRanges, text.getStyleRanges(6, 6, false), expectedStyles);
	StyleRange[] styles = text.getStyleRanges(6, 6, true);
	int[] ranges = new int[styles.length * 2];
	for (int i = 0; i < ranges.length; i+=2) {
		ranges[i] = styles[i/2].start;
		ranges[i+1] = styles[i/2].length;
	}
	testStyles("Test 24 (bug 212851 - getStyleRanges)", ranges, expectedRanges, text.getStyleRanges(6, 6, false), expectedStyles);
	expectedRanges = new int[] {6, 2, 13, 1};
	expectedStyles = new StyleRange[] {style2, style0};
	testStyles("Test 25 ", text.getRanges(6, 8), expectedRanges, text.getStyleRanges(6, 8, false), expectedStyles);
	styles = text.getStyleRanges(6, 8, true);
	ranges = new int[styles.length * 2];
	for (int i = 0; i < ranges.length; i+=2) {
		ranges[i] = styles[i/2].start;
		ranges[i+1] = styles[i/2].length;
	}
	testStyles("Test 26 ", ranges, expectedRanges, text.getStyleRanges(6, 8, false), expectedStyles);
}

@Test
public void test_getSelection(){
	text.setText("01234567890");
	text.setSelection(new Point(2, 2));
	assertEquals(new Point(2, 2), text.getSelection());
	text.setSelection(new Point(2, 3));
	assertEquals(new Point(2, 3), text.getSelection());
	text.setSelection(new Point(3, 11));
	assertEquals(new Point(3, 11), text.getSelection());
	text.setText("01234567890");
	text.setSelection(4);
	assertEquals(new Point(4, 4), text.getSelection());
	text.setSelection(11);
	assertEquals(new Point(11, 11), text.getSelection());
	text.setSelection(new Point(3, 2));
	assertEquals(new Point(2, 3), text.getSelection());
}
@Test
public void test_getSelectionBackground() {
	assertNotNull(text.getSelectionBackground());
	text.setSelectionBackground(YELLOW);
	assertEquals(YELLOW, text.getSelectionBackground());
}
@Test
public void test_getSelectionForeground() {
	assertNotNull(text.getSelectionForeground());
	text.setSelectionForeground(RED);
	assertEquals(RED, text.getSelectionForeground());
}
@Test
public void test_getSelectionRange() {
	String testText = "Line1\r\nLine2";
	int invalidRanges [][] = {{-1, 0}, {-1, -1}, {100, 1}, {100, -1}, {12, 1}, {11, 2}, {2, -3}, {50, -1}};
	int selectionRanges [][] = {{0, 1}, {0, 0}, {2, 3}, {12, 0}, {2, -2}, {5, -1}};

	for (int[] invalidRange : invalidRanges) {
		int start = invalidRange[0];
		int length = invalidRange[1];

		try {
			text.setSelectionRange(start, length);
		}
		catch (IllegalArgumentException e) {
			fail("should not throw exception for out of range");
		}
	}

	text.setSelectionRange(0, 0);
	assertTrue(text.getSelectionRange().x == 0 && text.getSelectionRange().y == 0);
	text.setText(testText);
	for (int i = 0; i < selectionRanges.length; i++) {
		int start = selectionRanges[i][0];
		int length = selectionRanges[i][1];
		text.setSelectionRange(start, length);
		if (length < 0) {
			start += length;
			length *= -1;
			assertEquals(start, text.getCaretOffset());
		}
		else {
			assertEquals(start + length, text.getCaretOffset());
		}
		assertTrue(text.getSelectionRange().x == start && text.getSelectionRange().y == length);
	}

	for (int[] invalidRange : invalidRanges) {
		int start = invalidRange[0];
		int length = invalidRange[1];

		try {
			text.setSelectionRange(start, length);
		}
		catch (IllegalArgumentException e) {
			fail("should not throw exception for out of range");
		}
	}
}

@Test
public void test_textChangeAfterSelection() {
	// tests https://bugs.eclipse.org/bugs/show_bug.cgi?id=562676#c5
	shell.setLayout(new GridLayout(1, false));
	GridData layoutData = new GridData(SWT.FILL, SWT.FILL,true, true);
	text.setLayoutData(layoutData);
	// requires visible shell to get locations computed
	shell.setVisible(true);
	// requires variable line height
	text.setWordWrap(true);
	text.setText(IntStream.range(1, 50).mapToObj(Integer::toString).collect(Collectors.joining("\n")));
	int startOffset = text.getOffsetAtLine(text.getLineCount() - 1);
	text.setSelection(startOffset, startOffset + 1);
	text.showSelection();
	StyledText other = new StyledText(shell, SWT.NONE);
	other.setText(IntStream.range(1, 100).mapToObj(Integer::toString).collect(Collectors.joining("\n")));
	StyledTextContent otherContent = other.getContent();
	other.dispose();
	// need setContent to reproduce bug to cascade to text.reset()
	text.setContent(otherContent);
}

@Test
public void test_getSelectionCount(){
	text.setText("01234567890");
	assertEquals(0, text.getSelectionCount());
	text.setSelection(2, 4);
	assertEquals(2, text.getSelectionCount());
	text.setSelection(2, 11);
	assertEquals(9, text.getSelectionCount());
	text.setText("0123\n4567890");
	assertEquals(0, text.getSelectionCount());
	text.setSelection(2, 4);
	assertEquals(2, text.getSelectionCount());
	text.setSelection(2, 12);
	assertEquals(10, text.getSelectionCount());
}
@Test
public void test_getSelectionText() {
	String testText = "Line1\r\nLine2";
	int selectionRanges [][] = {{0, 1}, {0, 0}, {2, 3}, {12, 0}};

	text.setSelectionRange(0, 0);
	assertEquals("", text.getSelectionText());
	text.setText(testText);
	for (int i = 0; i < selectionRanges.length; i++) {
		int start = selectionRanges[i][0];
		int length = selectionRanges[i][1];
		text.setSelectionRange(start, length);
		assertEquals(testText.substring(start, start + length), text.getSelectionText());
	}
}
@Test
public void test_getStyleRangeAtOffsetI() {
	String line = "Line1\r\nLine2";
	int styleStart = 0;
	int styleLength = 5;
	int i;
	StyleRange style = new StyleRange(styleStart, styleLength, BLUE, RED, SWT.BOLD);

	assertThrows(IllegalArgumentException.class, () -> text.getStyleRangeAtOffset(0));

	text.setText(line);
	assertThrows(IllegalArgumentException.class, () -> text.getStyleRangeAtOffset(-1));
	assertThrows(IllegalArgumentException.class, () -> text.getStyleRangeAtOffset(line.length()));

	text.setStyleRange(style);
	style.length = 1;
	for (i = styleStart; i < styleStart + styleLength; i++) {
		style.start = i;
		assertEquals(style, text.getStyleRangeAtOffset(i));
	}
	assertNull(text.getStyleRangeAtOffset(i));

	// test offset at line delimiter
	style = new StyleRange(5, 2, null, BLUE, SWT.NORMAL);
	text.setStyleRange(style);
	style.length = 1;
	assertEquals(style, text.getStyleRangeAtOffset(5));
	style.start = 6;
	assertEquals(style, text.getStyleRangeAtOffset(6));
	assertNull(text.getStyleRangeAtOffset(10));
}
@Test
public void test_getStyleRanges() {
	text.setText("package test;\n/* Line 1\n * Line 2\n */\npublic class SimpleClass {\n}");
	text.setStyleRange(getStyle(0,7,BLUE,null));
	text.setStyleRange(getStyle(14,23,RED,null));
	text.setStyleRange(getStyle(38,6,BLUE,null));
	text.setStyleRange(getStyle(45,5,BLUE,null));
	text.replaceTextRange(14, 23, "\t/*Line 1\n\t * Line 2\n\t */");
	String newText = text.getTextRange(0, text.getCharCount());
	assertEquals("package test;\n\t/*Line 1\n\t * Line 2\n\t */\npublic class SimpleClass {\n}", newText);
	StyleRange[] styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(0,7,BLUE,null), styles[0]);
	assertEquals(getStyle(40,6,BLUE,null), styles[1]);
	assertEquals(getStyle(47,5,BLUE,null), styles[2]);
}
@Test
public void test_getStyleRangesII() {
	text.setText("0123456789");
//	0
//	 1234
//	 56
//	 78
//	9
	text.setStyleRange(getStyle(1,4,BLUE,null));
	text.setStyleRange(getStyle(5,2,RED,null));
	text.setStyleRange(getStyle(7,2,YELLOW,null));

	StyleRange[] styles = text.getStyleRanges(0,1);
	assertEquals(0, styles.length);
	styles = text.getStyleRanges(0,5);
	assertEquals(1, styles.length);
	assertEquals(getStyle(1,4,BLUE,null), styles[0]);
	styles = text.getStyleRanges(7,3);
	assertEquals(1, styles.length);
	assertEquals(getStyle(7,2,YELLOW,null), styles[0]);
	styles = text.getStyleRanges(0,10);
	assertEquals(3, styles.length);
	assertEquals(getStyle(1,4,BLUE,null), styles[0]);
	assertEquals(getStyle(5,2,RED,null), styles[1]);
	assertEquals(getStyle(7,2,YELLOW,null), styles[2]);
	styles = text.getStyleRanges(0,4);
	assertEquals(1, styles.length);
	assertEquals(getStyle(1,3,BLUE,null), styles[0]);
	styles = text.getStyleRanges(2,6);
	assertEquals(3, styles.length);
	assertEquals(getStyle(2,3,BLUE,null), styles[0]);
	assertEquals(getStyle(5,2,RED,null), styles[1]);
	assertEquals(getStyle(7,1,YELLOW,null), styles[2]);

	text.setText("0123456789\r\nABCDEFGHIJKL");
	text.setStyleRange(getStyle(4,3,BLUE,null));
	text.setStyleRange(getStyle(7,5,RED,null));
	text.setStyleRange(getStyle(15,1,YELLOW,null));
	styles = text.getStyleRanges(15,1);
	assertEquals(1, styles.length);
	assertEquals(getStyle(15,1,YELLOW,null), styles[0]);
	styles = text.getStyleRanges(15,0);
	assertEquals(0, styles.length);
	styles = text.getStyleRanges(0,20);
	assertEquals(3, styles.length);
	assertEquals(getStyle(4,3,BLUE,null), styles[0]);
	assertEquals(getStyle(7,5,RED,null), styles[1]);
	assertEquals(getStyle(15,1,YELLOW,null), styles[2]);
	styles = text.getStyleRanges(8,2);
	assertEquals(1, styles.length);
	assertEquals(getStyle(8,2,RED,null), styles[0]);

}
@Test
public void test_getStyleRanges_Bug549110() {
	text.setText("abc\tdef\n123\t");
	StyleRange tabStyle = new StyleRange();
	tabStyle.start = 3;
	tabStyle.length = 1;
	tabStyle.metrics = new GlyphMetrics(0, 0, 50);
	text.setStyleRange(tabStyle);
	tabStyle = new StyleRange();
	tabStyle.start = 11;
	tabStyle.length = 1;
	tabStyle.metrics = new GlyphMetrics(0, 0, 100);
	text.setStyleRange(tabStyle);
	text.selectAll();
}
@Test
public void test_getTabs() {
	text.setTabs(1);
	assertEquals(1, text.getTabs());
	text.setTabs(8);
	assertEquals(8, text.getTabs());
	text.setText("Line\t1\r\n");
	assertEquals(8, text.getTabs());
	text.setTabs(7);
	assertEquals(7, text.getTabs());
}
@Test
public void test_getText() {
	String testText = "Line1\r\nLine2";

	assertEquals(0, text.getText().length());
	text.setText(testText);
	assertEquals(testText, text.getText());
	text.setText("");
	assertEquals(0, text.getText().length());

	text.setText(testText);
	assertEquals(testText, text.getText());
	text.setText(testText + "\r\n");
	assertEquals(testText + "\r\n", text.getText());
	text.setText("");
	assertEquals(0, text.getText().length());
}
@Test
public void test_getTextII() {
	String testText = "Line1\r\nLine2";
	int invalidRanges[][] = {{-1, 0}, {0, -1}, {-1, -1}, {100, 1}, {100, -1}, {2, testText.length()}, {5, 2}};
	int ranges[][] = {{0, 1}, {0, 0}, {2, 5}, {7, 11}};

	for (int[] invalidRange : invalidRanges) {
		int start = invalidRange[0];
		int end = invalidRange[1];
		assertThrows(IllegalArgumentException.class, () -> text.getText(start, end));
	}
	text.setText(testText);
	for (int i = 0; i < ranges.length; i++) {
		int start = ranges[i][0];
		int end = ranges[i][1];
		assertEquals(testText.substring(start, end + 1), text.getText(start, end));
	}
	for (int[] invalidRange : invalidRanges) {
		int start = invalidRange[0];
		int end = invalidRange[1];

		assertThrows(IllegalArgumentException.class, () -> text.getText(start, end));
	}
	text.setText("testing");
	assertEquals("t", text.getText(0,0));
	assertEquals("te", text.getText(0,1));
	assertEquals("estin", text.getText(1,5));
}
@Test
public void test_getTextRangeII() {
	String testText = "Line1\r\nLine2";
	int invalidRanges[][] = {{-1, 0}, {0, -1}, {-1, -1}, {100, 1}, {100, -1}, {1, testText.length()}, {5, -1}};
	int ranges[][] = {{0, 1}, {0, 0}, {5, 1}, {7, 5}, {12, 0}};

	for (int[] invalidRange : invalidRanges) {
		int start = invalidRange[0];
		int length = invalidRange[1];

		assertThrows(IllegalArgumentException.class, () -> text.getTextRange(start, length));
	}
	text.setText(testText);
	for (int i = 0; i < ranges.length; i++) {
		int start = ranges[i][0];
		int length = ranges[i][1];
		assertEquals(testText.substring(start, start + length), text.getTextRange(start, length));
	}
	for (int[] invalidRange : invalidRanges) {
		int start = invalidRange[0];
		int length = invalidRange[1];

		assertThrows(IllegalArgumentException.class, () -> text.getTextRange(start, length));
	}
	text.setText("testing");
	assertTrue(text.getTextRange(0,0).isEmpty());
	assertEquals("t", text.getTextRange(0, 1));
	assertEquals("te", text.getTextRange(0, 2));
	assertEquals("estin", text.getTextRange(1, 5));
}
@Test
public void test_getTextLimit() {
	assertTrue(text.getTextLimit() < 0);
	text.setTextLimit(10);
	assertEquals(10, text.getTextLimit());
}

@Test
public void test_getTopIndex() {
	text.setText("Line0\r\nLine0a\r\n");

	assertEquals(0, text.getTopIndex());
	text.setTopIndex(-2);
	assertEquals(0, text.getTopIndex());
	text.setTopIndex(-1);
	assertEquals(0, text.getTopIndex());
	text.setTopIndex(1);
	assertEquals(1, text.getTopIndex());
	text.setTopIndex(2);
	assertEquals(2, text.getTopIndex());
	text.setTopIndex(0);
	assertEquals(0, text.getTopIndex());
	text.setTopIndex(3);
	assertEquals(2, text.getTopIndex());
	text.replaceTextRange(text.getCharCount(), 0, "Line1");
	assertEquals(2, text.getTopIndex());
	text.setText("");
	assertEquals(0, text.getTopIndex());
}

@Test
public void test_getTopPixel() {
	text.setText("Line0\r\nLine0a\r\n");

	assertEquals(0, text.getTopPixel());
	text.setTopIndex(-2);
	assertEquals(0, text.getTopPixel());
	text.setTopIndex(-1);
	assertEquals(0, text.getTopPixel());
	text.setTopIndex(1);
	assertEquals(text.getLineHeight(), text.getTopPixel());
	text.setTopIndex(2);
	assertEquals(text.getLineHeight() * 2, text.getTopPixel());
	text.setTopIndex(0);
	assertEquals(0, text.getTopPixel());
	text.setTopIndex(3);
	assertEquals(text.getLineHeight() * 2, text.getTopPixel());
	text.replaceTextRange(text.getCharCount(), 0, "Line1");
	assertEquals(text.getLineHeight() * 2, text.getTopPixel());
	text.setText("");
	assertEquals(0, text.getTopPixel());
}

@Test
public void test_getWordWrap() {
	assertFalse(text.getWordWrap());
	text.setWordWrap(true);
	assertTrue(text.getWordWrap());
	text.setWordWrap(false);
	assertFalse(text.getWordWrap());
	text.setWordWrap(false);
	assertFalse(text.getWordWrap());
	text.setWordWrap(true);
	assertTrue(text.getWordWrap());
}

@Test
public void test_insertLjava_lang_String(){
	String delimiterString = "\n";
	assertThrows(IllegalArgumentException.class, () -> text.insert(null));
	assertTrue(text.getText().isEmpty());
	text.insert("");
	assertTrue(text.getText().isEmpty());
	text.insert("fred");
	assertEquals("fred", text.getText());
	text.setSelection(2);
	text.insert("helmut");
	assertEquals("frhelmuted", text.getText());
	text.setText("01234567890");
	text.setSelection(4);
	assertEquals(1, text.getLineCount());
	text.insert(delimiterString);
	assertEquals(2, text.getLineCount());
}

@Test
public void test_invokeActionI() {
	// invoking actions on an empty text should not crash
	text.invokeAction(ST.LINE_DOWN);
	text.invokeAction(ST.LINE_UP);
	text.invokeAction(ST.LINE_END);
	text.invokeAction(ST.LINE_START);
	text.invokeAction(ST.COLUMN_NEXT);
	text.invokeAction(ST.PAGE_DOWN);
	text.invokeAction(ST.PAGE_UP);
	text.invokeAction(ST.WORD_NEXT);
	text.invokeAction(ST.WORD_PREVIOUS);
	text.invokeAction(ST.TEXT_END);
	text.invokeAction(ST.TEXT_START);
	text.invokeAction(ST.WINDOW_END);
	text.invokeAction(ST.WINDOW_START);
	text.invokeAction(ST.SELECT_LINE_DOWN);
	text.invokeAction(ST.SELECT_LINE_UP);
	text.invokeAction(ST.SELECT_LINE_START);
	text.invokeAction(ST.SELECT_LINE_END);
	text.invokeAction(ST.SELECT_COLUMN_PREVIOUS);
	text.invokeAction(ST.SELECT_COLUMN_NEXT);
	text.invokeAction(ST.SELECT_PAGE_UP);
	text.invokeAction(ST.SELECT_PAGE_DOWN);
	text.invokeAction(ST.SELECT_WORD_PREVIOUS);
	text.invokeAction(ST.SELECT_WORD_NEXT);
	text.invokeAction(ST.SELECT_TEXT_END);
	text.invokeAction(ST.SELECT_TEXT_START);
	text.invokeAction(ST.SELECT_WINDOW_START);
	text.invokeAction(ST.SELECT_WINDOW_END);
	text.invokeAction(ST.CUT);
	text.invokeAction(ST.COPY);
	text.invokeAction(ST.PASTE);
	text.invokeAction(ST.DELETE_PREVIOUS);
	text.invokeAction(ST.DELETE_NEXT);
	text.invokeAction(ST.TOGGLE_OVERWRITE);

	//Some platforms consider number a word start, other don't
//	text.setText("Line1\r\nLine2");
	text.setText("LineL\r\nLineW");
	text.invokeAction(ST.LINE_DOWN);
	assertEquals(7, text.getCaretOffset());

	text.invokeAction(ST.LINE_UP);
	assertEquals(0, text.getCaretOffset());

	text.invokeAction(ST.LINE_END);
	assertEquals(5, text.getCaretOffset());

	text.invokeAction(ST.LINE_START);
	assertEquals(0, text.getCaretOffset());

	text.invokeAction(ST.COLUMN_NEXT);
	assertEquals(1, text.getCaretOffset());

	text.invokeAction(ST.PAGE_DOWN);
	assertEquals(8, text.getCaretOffset());

	text.invokeAction(ST.PAGE_UP);
	assertEquals(1, text.getCaretOffset());

	text.invokeAction(ST.TEXT_START);
	text.invokeAction(ST.WORD_NEXT);
	text.invokeAction(ST.WORD_NEXT);
	assertEquals(7, text.getCaretOffset());

	text.invokeAction(ST.WORD_PREVIOUS);
	assertEquals(5, text.getCaretOffset());

	text.invokeAction(ST.TEXT_END);
	assertEquals(text.getCharCount(), text.getCaretOffset());

	text.invokeAction(ST.TEXT_START);
	assertEquals(0, text.getCaretOffset());

	text.invokeAction(ST.WINDOW_END);
	assertEquals(5, text.getCaretOffset());

	text.invokeAction(ST.WINDOW_START);
	assertEquals(0, text.getCaretOffset());

	text.invokeAction(ST.SELECT_LINE_DOWN);
	assertEquals("LineL\r\n", text.getSelectionText());

	text.invokeAction(ST.LINE_END);
	assertEquals(12, text.getCaretOffset());
	text.invokeAction(ST.SELECT_LINE_UP);
	assertEquals("\r\nLineW", text.getSelectionText());
	assertEquals(5, text.getCaretOffset());

	text.invokeAction(ST.SELECT_LINE_START);
	assertEquals("LineL\r\nLineW", text.getSelectionText());

	text.invokeAction(ST.LINE_START);
	text.invokeAction(ST.SELECT_LINE_END);
	assertEquals("LineL", text.getSelectionText());

	text.invokeAction(ST.LINE_END);
	text.invokeAction(ST.SELECT_COLUMN_PREVIOUS);
	assertEquals("L", text.getSelectionText());

	text.invokeAction(ST.SELECT_COLUMN_NEXT);
	assertEquals("", text.getSelectionText());

	text.invokeAction(ST.SELECT_PAGE_UP);
	assertEquals("", text.getSelectionText());

	text.invokeAction(ST.SELECT_PAGE_DOWN);
	assertEquals("\r\nLineW", text.getSelectionText());

	text.invokeAction(ST.LINE_END);
	text.invokeAction(ST.SELECT_WORD_PREVIOUS);
	assertEquals("LineW", text.getSelectionText());

	text.invokeAction(ST.LINE_START);
	text.invokeAction(ST.SELECT_WORD_NEXT);
	assertEquals("LineW", text.getSelectionText());

	text.invokeAction(ST.LINE_START);
	text.invokeAction(ST.SELECT_TEXT_END);
	assertEquals("LineW", text.getSelectionText());

	text.invokeAction(ST.SELECT_TEXT_START);
	assertEquals("LineL\r\n", text.getSelectionText());

	text.invokeAction(ST.LINE_START);
	text.invokeAction(ST.SELECT_WINDOW_START);
	assertEquals("", text.getSelectionText());

	text.invokeAction(ST.SELECT_WINDOW_END);
	assertEquals("LineL", text.getSelectionText());

	text.invokeAction(ST.SELECT_LINE_END);
	assertEquals("LineL", text.getSelectionText());
	text.invokeAction(ST.CUT);
	assertEquals("\r\nLineW", text.getText());

	text.invokeAction(ST.SELECT_LINE_DOWN);
	text.invokeAction(ST.COPY);
	assertEquals("\r\nLineW", text.getText());

	text.invokeAction(ST.LINE_END);
	text.invokeAction(ST.PASTE);
	assertEquals("\r\nLineW" + PLATFORM_LINE_DELIMITER, text.getText());

	text.invokeAction(ST.DELETE_PREVIOUS);
	assertEquals("\r\nLineW", text.getText());

	text.invokeAction(ST.TEXT_START);
	text.invokeAction(ST.DELETE_NEXT);
	assertEquals("LineW", text.getText());

	text.invokeAction(ST.TOGGLE_OVERWRITE);
}

@Tag("clipboard")
@Test
public void test_paste(){
	Clipboard clipboard = new Clipboard(text.getDisplay());
	TextTransfer transfer = TextTransfer.getInstance();
	String convertedText;

	clipboard.setContents(new String[]{"x"}, new Transfer[]{transfer});

	text.copy();
	text.paste();
	assertEquals(1, text.getCharCount());

	text.setSelectionRange(0, 0);
	text.copy();
	text.paste();
	assertEquals(2, text.getCharCount());

	text.setText("0123456789");
	text.setSelectionRange(0, 1);
	text.copy();
	text.setCaretOffset(0);
	text.paste();
	assertEquals("00123456789", text.getText());
	text.setSelectionRange(1, 2);
	text.copy();
	text.setText("");
	text.paste();
	assertEquals("01", text.getText());
	text.setText("");

	// test line delimiter conversion
	clipboard.setContents(new String[]{"\rLine1\nLine2\r\nLine3\n\rLine4\n"}, new Transfer[]{transfer});
	text.paste();
	if (SwtTestUtil.isWindowsOS) {
		convertedText = "\r\nLine1\r\nLine2\r\nLine3\r\n\r\nLine4\r\n";
	}
	else {
		convertedText = "\nLine1\nLine2\nLine3\n\nLine4\n";
	}
	assertTrue(text.getText() != null && text.getText().equals(convertedText));
	text.setText("");

	// test line delimiter conversion
	clipboard.setContents(new String[]{"Line1\r\nLine2"}, new Transfer[]{transfer});
	text.paste();
	if (SwtTestUtil.isWindowsOS) {
		convertedText = "Line1\r\nLine2";
	}
	else {
		convertedText = "Line1\nLine2";
	}
	assertTrue(text.getText() != null && text.getText().equals(convertedText));
	text.setText("");

	// test line delimiter conversion
	clipboard.setContents(new String[]{"Line1\rLine2"}, new Transfer[]{transfer});
	text.paste();
	if (SwtTestUtil.isWindowsOS) {
		convertedText = "Line1\r\nLine2";
	}
	else {
		convertedText = "Line1\nLine2";
	}
	assertTrue(text.getText() != null && text.getText().equals(convertedText));
	text.setText("");


	// test line delimiter conversion
	clipboard.setContents(new String[]{"Line1\nLine2"}, new Transfer[]{transfer});
	text.paste();
	if (SwtTestUtil.isWindowsOS) {
		convertedText = "Line1\r\nLine2";
	}
	else {
		convertedText = "Line1\nLine2";
	}
	assertTrue(text.getText() != null && text.getText().equals(convertedText));
	text.setText("");

	// test paste with text limit with no selection
	clipboard.setContents(new String[]{"abcde"}, new Transfer[]{transfer});
	text.setTextLimit(3);
	text.copy();
	text.paste();
	assertTrue(text.getText() != null && text.getText().equals("abc"));
	text.setText("");

	// test paste with text limit with full selection
	clipboard.setContents(new String[]{"abcde"}, new Transfer[]{transfer});
	text.setTextLimit(3);
	text.setText("123");
	text.setSelection(0, 3);
	text.paste();
	assertTrue(text.getText() != null && text.getText().equals("abc"));
	text.setText("");

	// test paste with text limit with partial selection
	clipboard.setContents(new String[]{"abcde"}, new Transfer[]{transfer});
	text.setTextLimit(3);
	text.setText("123");
	text.setSelection(0, 1);
	text.paste();
	assertTrue(text.getText() != null && text.getText().equals("a23"));
	text.setText("");

	clipboard.dispose();
}

@Test
public void test_print() {
	// if there aren't any printers, don't do this test
	if (Printer.getDefaultPrinterData() == null) return;

	/* We don't really want to run this test, because it wastes paper.
	 * Almost all of the print() method is tested in print(Printer), below.
	 */
//	text.print();
//	text.setText("Line1");
//	text.print();
}

@Test
public void test_printLorg_eclipse_swt_printing_Printer() {
	// if there aren't any printers, don't do this test
	if (Printer.getDefaultPrinterData() == null) return;

	assertThrows(IllegalArgumentException.class, () ->
	text.print((Printer) null));

	Printer printer = new Printer();
	text.print(printer); // don't run the runnable, to save paper
	text.setText("Line1");
	text.print(printer); // don't run the runnable, to save paper
	printer.dispose();
}

@Override
@Test
public void test_redraw() {
	// inherited test is sufficient
}

@Override
@Test
public void test_redrawIIIIZ() {
	// inherited test is sufficient
}

@Test
public void test_redrawRangeIIZ() {
	text.redrawRange(0, 0, true);
	text.redrawRange(0, 0, false);

	IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> text.redrawRange(0, 1, true));
	assertEquals("Index out of bounds", e.getMessage());
	e = assertThrows(IllegalArgumentException.class, () -> text.redrawRange(0, 1, false));
	assertEquals("Index out of bounds", e.getMessage());

	e = assertThrows(IllegalArgumentException.class, () -> text.redrawRange(-1, 2, true));
	assertEquals("Index out of bounds", e.getMessage());

	e = assertThrows(IllegalArgumentException.class, () -> text.redrawRange(-1, 2, false));
	assertEquals("Index out of bounds", e.getMessage());

	text.setText("0123456789");
	text.redrawRange(0, 0, true);
	text.redrawRange(0, 0, false);
	text.redrawRange(0, 1, true);
	text.redrawRange(0, 1, false);
	text.redrawRange(8, 2, true);
	text.redrawRange(8, 2, false);
	text.redrawRange(10, 0, true);
	text.redrawRange(10, 0, false);

	e = assertThrows(IllegalArgumentException.class, () -> text.redrawRange(10, 1, true));
	assertEquals("Index out of bounds", e.getMessage());

	e = assertThrows(IllegalArgumentException.class, () -> text.redrawRange(10, 1, false));
	assertEquals("Index out of bounds", e.getMessage());
}

@Test
public void test_removeBidiSegmentListenerLorg_eclipse_swt_custom_BidiSegmentListener() {
	// tested in test_addBidiSegmentListenerLorg_eclipse_swt_custom_BidiSegmentListener
}

@Test
public void test_removeExtendedModifyListenerLorg_eclipse_swt_custom_ExtendedModifyListener() {
	// tested in test_addExtendedModifyListenerLorg_eclipse_swt_custom_ExtendedModifyListener
}

@Test
public void test_removeLineBackgroundListenerLorg_eclipse_swt_custom_LineBackgroundListener() {
	// tested in test_addLineBackgroundListenerLorg_eclipse_swt_custom_LineBackgroundListener
}

@Test
public void test_removeLineStyleListenerLorg_eclipse_swt_custom_LineStyleListener() {
	// tested in test_addLineStyleListenerLorg_eclipse_swt_custom_LineStyleListener
}

@Test
public void test_removeModifyListenerLorg_eclipse_swt_events_ModifyListener() {
	// tested in test_addModifyListenerLorg_eclipse_swt_events_ModifyListener
}

@Test
public void test_removeSelectionListenerLorg_eclipse_swt_events_SelectionListener() {
	// tested in test_addSelectionListenerLorg_eclipse_swt_events_SelectionListener
}

@Test
public void test_removeVerifyListenerLorg_eclipse_swt_events_VerifyListener() {
	// tested in test_addVerifyListenerLorg_eclipse_swt_events_VerifyListener
}

@Test
public void test_removeVerifyKeyListenerLorg_eclipse_swt_custom_VerifyKeyListener() {
	// tested in test_addVerifyKeyListenerLorg_eclipse_swt_custom_VerifyKeyListener
}

@Test
public void test_replaceStyleRangesII$Lorg_eclipse_swt_custom_StyleRange() {
	StyleRange[] styles;
	String textString = textString();

	/*
		defaultStyles

			(0,48,RED,YELLOW),
			(58,10,BLUE,CYAN),
			(68,10,GREEN,PURPLE)
	*/


	text.setText(textString);

	text.replaceStyleRanges(0, text.getCharCount(), defaultStyles());
	text.replaceStyleRanges(0, 78, new StyleRange[] {});
	styles = text.getStyleRanges();
	assertEquals(0, styles.length);
	text.setText(textString);
	styles = text.getStyleRanges();
	assertEquals(0, styles.length);
	text.replaceStyleRanges(0, 78, new StyleRange[] {});
	styles = text.getStyleRanges();
	assertEquals(0, styles.length);
	text.replaceStyleRanges(0, text.getCharCount(), defaultStyles());
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(0,48,RED,YELLOW), styles[0]);
	assertEquals(getStyle(58,10,BLUE,CYAN), styles[1]);
	assertEquals(getStyle(68,10,GREEN,PURPLE), styles[2]);

	// No overlap with existing styles
	text.replaceStyleRanges(0, text.getCharCount(), defaultStyles());
	text.replaceStyleRanges(48, 5, new StyleRange[] {getStyle(48,5,YELLOW,RED)});
	styles = text.getStyleRanges();
	assertEquals(4, styles.length);
	assertEquals(getStyle(0,48,RED,YELLOW), styles[0]);
	assertEquals(getStyle(48,5,YELLOW,RED), styles[1]);
	assertEquals(getStyle(58,10,BLUE,CYAN), styles[2]);
	assertEquals(getStyle(68,10,GREEN,PURPLE), styles[3]);

	// Overlap middle of one style - partial
	text.replaceStyleRanges(0, text.getCharCount(), defaultStyles());
	text.replaceStyleRanges(10, 10, new StyleRange[] {getStyle(10,10,YELLOW,RED)});
	styles = text.getStyleRanges();
	assertEquals(5, styles.length);
	assertEquals(getStyle(0,10,RED,YELLOW), styles[0]);
	assertEquals(getStyle(10,10,YELLOW,RED), styles[1]);
	assertEquals(getStyle(20,28,RED,YELLOW), styles[2]);
	assertEquals(getStyle(58,10,BLUE,CYAN), styles[3]);
	assertEquals(getStyle(68,10,GREEN,PURPLE), styles[4]);
	text.replaceStyleRanges(0, text.getCharCount(), new StyleRange[] {});
	styles = text.getStyleRanges();
	assertEquals(0, styles.length);

	// Overlap middle of one style - full
	text.replaceStyleRanges(0, text.getCharCount(), defaultStyles());
	text.replaceStyleRanges(58, 10, new StyleRange[] {getStyle(58,10,YELLOW,RED)});
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(0,48,RED,YELLOW), styles[0]);
	assertEquals(getStyle(58,10,YELLOW,RED), styles[1]);
	assertEquals(getStyle(68,10,GREEN,PURPLE), styles[2]);

	// Overlap end of one style
	text.replaceStyleRanges(0, text.getCharCount(), defaultStyles());
	text.replaceStyleRanges(38, 15, new StyleRange[] {getStyle(38,15,YELLOW,RED)});
	styles = text.getStyleRanges();
	assertEquals(4, styles.length);
	assertEquals(getStyle(0,38,RED,YELLOW), styles[0]);
	assertEquals(getStyle(38,15,YELLOW,RED), styles[1]);
	assertEquals(getStyle(58,10,BLUE,CYAN), styles[2]);
	assertEquals(getStyle(68,10,GREEN,PURPLE), styles[3]);

	// Overlap beginning of one style
	text.replaceStyleRanges(0, text.getCharCount(), defaultStyles());
	text.replaceStyleRanges(50, 10, new StyleRange[] {getStyle(50,10,YELLOW,RED)});
	styles = text.getStyleRanges();
	assertEquals(4, styles.length);
	assertEquals(getStyle(0,48,RED,YELLOW), styles[0]);
	assertEquals(getStyle(50,10,YELLOW,RED), styles[1]);
	assertEquals(getStyle(60,8,BLUE,CYAN), styles[2]);
	assertEquals(getStyle(68,10,GREEN,PURPLE), styles[3]);

	// Overlap complete style
	text.replaceStyleRanges(0, text.getCharCount(), defaultStyles());
	text.replaceStyleRanges(48, 20, new StyleRange[] {getStyle(48,20,YELLOW,RED)});
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(0,48,RED,YELLOW), styles[0]);
	assertEquals(getStyle(48,20,YELLOW,RED), styles[1]);
	assertEquals(getStyle(68,10,GREEN,PURPLE), styles[2]);

	// reset the environment
	text.dispose();
	text = new StyledText(shell, SWT.NULL);
	setWidget(text);

	text.setText(textString);
	StyleRange ranges[] = new StyleRange[3];
	ranges[0] = getStyle(0,48,RED,YELLOW);
	ranges[1] = getStyle(48,20,BLUE,CYAN);
	ranges[2] = getStyle(68,10,GREEN,PURPLE);
	text.replaceStyleRanges(0, 78, ranges);
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(0,48,RED,YELLOW), styles[0]);
	assertEquals(getStyle(48,20,BLUE,CYAN), styles[1]);
	assertEquals(getStyle(68,10,GREEN,PURPLE), styles[2]);

	text.setText("012345678901234");
	ranges = new StyleRange[2];
	ranges[0] = getStyle(0,5,RED,YELLOW);
	ranges[1] = getStyle(10,5,BLUE,CYAN);
	text.replaceStyleRanges(0, 15, ranges);
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(0,5,RED,YELLOW), styles[0]);
	assertEquals(getStyle(10,5,BLUE,CYAN), styles[1]);

	text.setText("redgreenblueyellowcyanpurple");
	ranges = new StyleRange[4];
	ranges[0] = getStyle(0,3,RED,null);
	ranges[1] = getStyle(3,5,GREEN,null);
	ranges[2] = getStyle(8,4,BLUE,null);
	ranges[3] = getStyle(12,6,YELLOW,null);
	text.replaceStyleRanges(0, 18, ranges);
	styles = text.getStyleRanges();
	assertEquals(4, styles.length);
	assertEquals(getStyle(0,3,RED,null), styles[0]);
	assertEquals(getStyle(3,5,GREEN,null), styles[1]);
	assertEquals(getStyle(8,4,BLUE, null), styles[2]);
	assertEquals(getStyle(12,6,YELLOW,null), styles[3]);
	ranges = new StyleRange[2];
	ranges[0] = getStyle(18,4,CYAN,null);
	ranges[1] = getStyle(22,6,PURPLE,null);
	text.replaceStyleRanges(18, 10, ranges);
	styles = text.getStyleRanges();
	assertEquals(6, styles.length);
	assertEquals(getStyle(18,4,CYAN,null), styles[4]);
	assertEquals(getStyle(22,6,PURPLE,null), styles[5]);

	// reset the environment
	text.dispose();
	text = new StyledText(shell, SWT.NULL);
	setWidget(text);

	textString = textString();

	text.setText(textString);
	ranges = new StyleRange[2];
	ranges[0] = getStyle(0,10,RED,YELLOW);
	ranges[1] = getStyle(25,10,GREEN,PURPLE);
	text.replaceStyleRanges(0, 35, ranges);
	ranges = new StyleRange[2];
	ranges[0] = getStyle(5,15,BLUE,CYAN);
	ranges[1] = getStyle(20,10,GREEN,PURPLE);
	text.replaceStyleRanges(5, 25, ranges);
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(0,5,RED,YELLOW), styles[0]);
	assertEquals(getStyle(5,15,BLUE,CYAN), styles[1]);
	assertEquals(getStyle(20,15,GREEN,PURPLE), styles[2]);

	text.setText("01234567890123456789");
	ranges = new StyleRange[2];
	ranges[0] = getStyle(0,10,RED,YELLOW);
	ranges[1] = getStyle(10,10,BLUE,CYAN);
	text.replaceStyleRanges(0, 20, ranges);
	ranges = new StyleRange[2];
	ranges[0] = getStyle(5,3,RED,YELLOW);
	ranges[1] = getStyle(12,5,BLUE,CYAN);
	text.replaceStyleRanges(5, 12, ranges);
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(0,8,RED,YELLOW), styles[0]);
	assertEquals(getStyle(12,8,BLUE,CYAN), styles[1]);

	text.setText("0123456789012345");
	ranges = new StyleRange[3];
	ranges[0] = getStyle(0,5,RED,YELLOW);
	ranges[1] = getStyle(5,5,BLUE,CYAN);
	ranges[2] = getStyle(10,5,GREEN,PURPLE);
	text.replaceStyleRanges(0, 15, ranges);
	ranges = new StyleRange[2];
	ranges[0] = getStyle(5,5,RED,YELLOW);
	ranges[1] = getStyle(10,5,RED,YELLOW);
	text.replaceStyleRanges(5, 10, ranges);
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(0,15,RED,YELLOW), styles[0]);

	text.setText("0123456789012345");
	ranges = new StyleRange[1];
	ranges[0] = getStyle(10,5,GREEN,PURPLE);
	text.replaceStyleRanges(0, 15, ranges);
	ranges = new StyleRange[2];
	ranges[0] = getStyle(0,5,RED,YELLOW);
	ranges[1] = getStyle(5,5,BLUE,CYAN);
	text.replaceStyleRanges(0, 10, ranges);
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(0,5,RED,YELLOW), styles[0]);
	assertEquals(getStyle(5,5,BLUE,CYAN), styles[1]);
	assertEquals(getStyle(10,5,GREEN,PURPLE), styles[2]);

	text.setText("012345678901234");
	ranges = new StyleRange[2];
	ranges[0] = getStyle(0,5,RED,YELLOW);
	ranges[1] = getStyle(10,5,BLUE,CYAN);
	text.replaceStyleRanges(0, 15, ranges);
	ranges = new StyleRange[1];
	ranges[0] = getStyle(5,7,BLUE,CYAN);
	text.replaceStyleRanges(5, 7, ranges);
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(0,5,RED,YELLOW), styles[0]);
	assertEquals(getStyle(5,10,BLUE,CYAN), styles[1]);


	// reset the environment
	text.dispose();
	text = new StyledText(shell, SWT.NULL);
	setWidget(text);

	textString = textString();


	/*
		defaultStyles

			(0,48,RED,YELLOW),
			(58,10,BLUE,CYAN),
			(68,10,GREEN,PURPLE)
	*/


	// End/Beginning overlap
	text.setText(textString);
	text.setStyleRanges(defaultStyles());
	ranges = new StyleRange[1];
	ranges[0] = getStyle(38,25,YELLOW,RED);
	text.replaceStyleRanges(38, 25, ranges);
	styles = text.getStyleRanges();
	assertEquals(4, styles.length);
	assertEquals(getStyle(0,38,RED,YELLOW), styles[0]);
	assertEquals(getStyle(38,25,YELLOW,RED), styles[1]);
	assertEquals(getStyle(63,5,BLUE,CYAN), styles[2]);
	assertEquals(getStyle(68,10,GREEN,PURPLE), styles[3]);
	text.setStyleRanges(defaultStyles());
	ranges = new StyleRange[1];
	ranges[0] = getStyle(63,10,YELLOW,RED);
	text.replaceStyleRanges(63, 10, ranges);
	styles = text.getStyleRanges();
	assertEquals(4, styles.length);
	assertEquals(getStyle(0,48,RED,YELLOW), styles[0]);
	assertEquals(getStyle(58,5,BLUE,CYAN), styles[1]);
	assertEquals(getStyle(63,10,YELLOW,RED), styles[2]);
	assertEquals(getStyle(73,5,GREEN,PURPLE), styles[3]);

	// Complete overlap
	text.setStyleRanges(defaultStyles());
	ranges = new StyleRange[1];
	ranges[0] = getStyle(0,78,YELLOW,RED);
	text.replaceStyleRanges(0, 78, ranges);
	styles = text.getStyleRanges();
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(0,78,YELLOW,RED), styles[0]);

	text.setStyleRanges(defaultStyles());
	ranges = new StyleRange[1];
	ranges[0] = getStyle(0,68,YELLOW,RED);
	text.replaceStyleRanges(0, 68, ranges);
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(0,68,YELLOW,RED), styles[0]);
	assertEquals(getStyle(68,10,GREEN,PURPLE), styles[1]);
	text.setStyleRanges(defaultStyles());
	ranges = new StyleRange[1];
	ranges[0] = getStyle(58,20,YELLOW,RED);
	text.replaceStyleRanges(58, 20, ranges);
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(0,48,RED,YELLOW), styles[0]);
	assertEquals(getStyle(58,20,YELLOW,RED), styles[1]);

	// 1-N complete, beginning
	text.setText("012345678901234567890123456789");
	text.setStyleRanges(
		new StyleRange[] {getStyle(0,5,RED,RED), getStyle(5,5,YELLOW,YELLOW),
			getStyle(10,5,CYAN,CYAN), getStyle(15,5,BLUE,BLUE),
			getStyle(20,5,GREEN,GREEN), getStyle(25,5,PURPLE,PURPLE)}
	);
	ranges = new StyleRange[1];
	ranges[0] = getStyle(5,23,YELLOW,RED);
	text.replaceStyleRanges(5, 23, ranges);
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(0,5,RED,RED), styles[0]);
	assertEquals(getStyle(5,23,YELLOW,RED), styles[1]);
	assertEquals(getStyle(28,2,PURPLE,PURPLE), styles[2]);

	// end, 1-N complete, beginning
	text.setStyleRanges(
		new StyleRange[] {getStyle(0,5,RED,RED), getStyle(5,5,YELLOW,YELLOW),
			getStyle(10,5,CYAN,CYAN), getStyle(15,5,BLUE,BLUE),
			getStyle(20,5,GREEN,GREEN), getStyle(25,5,PURPLE,PURPLE)}
	);
	ranges = new StyleRange[1];
	ranges[0] = getStyle(13,12,YELLOW,RED);
	text.replaceStyleRanges(13, 12, ranges);
	styles = text.getStyleRanges();
	assertEquals(5, styles.length);
	assertEquals(getStyle(0,5,RED,RED), styles[0]);
	assertEquals(getStyle(5,5,YELLOW,YELLOW), styles[1]);
	assertEquals(getStyle(10,3,CYAN,CYAN), styles[2]);
	assertEquals(getStyle(13,12,YELLOW,RED), styles[3]);
	assertEquals(getStyle(25,5,PURPLE,PURPLE), styles[4]);

	// reset the environment
	text.dispose();
	text = new StyledText(shell, SWT.NULL);
	setWidget(text);

	// insert with no styles
	text.setText("01234567890123456789");
	ranges = new StyleRange[1];
	ranges[0] = getStyle(0,5,RED,YELLOW);
	text.replaceStyleRanges(0, 10, ranges);
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(0,5,RED,YELLOW), styles[0]);

	// insert before 1 style
	text.setText("01234567890123456789");
	ranges = new StyleRange[1];
	ranges[0] = getStyle(5,3,RED,YELLOW);
	text.replaceStyleRanges(0, 10, ranges);
	ranges = new StyleRange[1];
	ranges[0] = getStyle(0,3,PURPLE,PURPLE);
	text.replaceStyleRanges(0, 3, ranges);
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(0,3,PURPLE,PURPLE), styles[0]);
	assertEquals(getStyle(5,3,RED,YELLOW), styles[1]);

	// insert after 1 style
	text.setText("01234567890123456789");
	ranges = new StyleRange[1];
	ranges[0] = getStyle(5,3,RED,YELLOW);
	text.replaceStyleRanges(0, 10, ranges);
	ranges = new StyleRange[1];
	ranges[0] = getStyle(8,1,PURPLE,PURPLE);
	text.replaceStyleRanges(8, 1, ranges);
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(5,3,RED,YELLOW), styles[0]);
	assertEquals(getStyle(8,1,PURPLE,PURPLE), styles[1]);

	// insert before 2 styles
	text.setText("01234567890123456789");
	ranges = new StyleRange[2];
	ranges[0] = getStyle(5,2,RED,YELLOW);
	ranges[1] = getStyle(10,2,RED,YELLOW);
	text.replaceStyleRanges(0, 20, ranges);
	ranges = new StyleRange[1];
	ranges[0] = getStyle(2,1,PURPLE,PURPLE);
	text.replaceStyleRanges(2, 1, ranges);
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(2,1,PURPLE,PURPLE), styles[0]);
	assertEquals(getStyle(5,2,RED,YELLOW), styles[1]);
	assertEquals(getStyle(10,2,RED,YELLOW), styles[2]);

	// insert after 2 styles
	text.setText("01234567890123456789");
	ranges = new StyleRange[2];
	ranges[0] = getStyle(5,2,RED,YELLOW);
	ranges[1] = getStyle(10,2,RED,YELLOW);
	text.replaceStyleRanges(0, 20, ranges);
	ranges = new StyleRange[1];
	ranges[0] = getStyle(12,1,PURPLE,PURPLE);
	text.replaceStyleRanges(12, 1, ranges);
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(5,2,RED,YELLOW), styles[0]);
	assertEquals(getStyle(10,2,RED,YELLOW), styles[1]);
	assertEquals(getStyle(12,1,PURPLE,PURPLE), styles[2]);

	// insert middle 2 styles
	text.setText("01234567890123456789");
	ranges = new StyleRange[2];
	ranges[0] = getStyle(1,2,RED,YELLOW);
	ranges[1] = getStyle(12,2,RED,YELLOW);
	text.replaceStyleRanges(0, 20, ranges);
	ranges = new StyleRange[1];
	ranges[0] = getStyle(5,3,PURPLE,PURPLE);
	text.replaceStyleRanges(5, 3, ranges);
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(1,2,RED,YELLOW), styles[0]);
	assertEquals(getStyle(5,3,PURPLE,PURPLE), styles[1]);
	assertEquals(getStyle(12,2,RED,YELLOW), styles[2]);

	// insert middle 3 styles
	text.setText("01234567890123456789");
	ranges = new StyleRange[3];
	ranges[0] = getStyle(1,3,RED,PURPLE);
	ranges[1] = getStyle(6,3,PURPLE,YELLOW);
	ranges[2] = getStyle(12,3,RED,YELLOW);
	text.replaceStyleRanges(0, 20, ranges);
	ranges = new StyleRange[1];
	ranges[0] = getStyle(4,2,PURPLE,PURPLE);
	text.replaceStyleRanges(4, 2, ranges);
	styles = text.getStyleRanges();
	assertEquals(4, styles.length);
	assertEquals(getStyle(1,3,RED,PURPLE), styles[0]);
	assertEquals(getStyle(4,2,PURPLE,PURPLE), styles[1]);
	assertEquals(getStyle(6,3,PURPLE,YELLOW), styles[2]);
	assertEquals(getStyle(12,3,RED,YELLOW), styles[3]);

	// reset the environment
	text.dispose();
	text = new StyledText(shell, SWT.NULL);
	setWidget(text);

	text.setText("0");
	ranges = new StyleRange[1];
	ranges[0] = getStyle(0,1,PURPLE,PURPLE);
	text.replaceStyleRanges(0, 1, ranges);
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);

	text.setText("01");
	ranges = new StyleRange[2];
	ranges[0] = getStyle(0,1,PURPLE,PURPLE);
	ranges[1] = getStyle(1,1,RED,RED);
	text.replaceStyleRanges(0, 2, ranges);
	ranges = new StyleRange[1];
	ranges[0] = getStyle(0,1,YELLOW,YELLOW);
	text.replaceStyleRanges(0, 1, ranges);
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(0,1,YELLOW,YELLOW), styles[0]);
	assertEquals(getStyle(1,1,RED,RED), styles[1]);

	text.setText("01");
	ranges = new StyleRange[2];
	ranges[0] = getStyle(0,1,PURPLE,PURPLE);
	ranges[1] = getStyle(1,1,RED,RED);
	text.replaceStyleRanges(0, 2, ranges);
	ranges = new StyleRange[1];
	ranges[0] = getStyle(1,1,YELLOW,YELLOW);
	text.replaceStyleRanges(1, 1, ranges);
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(0,1,PURPLE,PURPLE), styles[0]);
	assertEquals(getStyle(1,1,YELLOW,YELLOW), styles[1]);

	text.setText("012");
	ranges = new StyleRange[2];
	ranges[0] = getStyle(0,1,PURPLE,PURPLE);
	ranges[1] = getStyle(1,1,RED,RED);
	text.replaceStyleRanges(0, 2, ranges);
	ranges = new StyleRange[1];
	ranges[0] = getStyle(2,1,YELLOW,YELLOW);
	text.replaceStyleRanges(2, 1, ranges);
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(0,1,PURPLE,PURPLE), styles[0]);
	assertEquals(getStyle(1,1,RED,RED), styles[1]);
	assertEquals(getStyle(2,1,YELLOW,YELLOW), styles[2]);

	text.setText("01234");
	ranges = new StyleRange[3];
	ranges[0] = getStyle(1,1,PURPLE,PURPLE);
	ranges[1] = getStyle(2,1,RED,RED);
	ranges[2] = getStyle(3,1,PURPLE,PURPLE);
	text.setStyleRanges(ranges);
	ranges = new StyleRange[1];
	ranges[0] = getStyle(4,1,YELLOW,YELLOW);
	text.replaceStyleRanges(4, 1, ranges);
	styles = text.getStyleRanges();
	assertEquals(4, styles.length);
	assertEquals(getStyle(4,1,YELLOW,YELLOW), styles[3]);

	text.setText("01234");
	ranges = new StyleRange[1];
	ranges[0] = getStyle(4,1,YELLOW,YELLOW);
	text.replaceStyleRanges(4, 1, ranges);
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(4,1,YELLOW,YELLOW), styles[0]);

	text.setText("01234");
	ranges = new StyleRange[1];
	ranges[0] = getStyle(4,1,YELLOW,YELLOW);
	text.replaceStyleRanges(4, 1, ranges);
	ranges = new StyleRange[0];
	text.replaceStyleRanges(4, 1, ranges);
	styles = text.getStyleRanges();
	assertEquals(0 , styles.length);

}

@Test
public void test_replaceTextRangeIILjava_lang_String(){
	final String defaultText = "line0\n\rline1\n\rline2\n\r";
	final int defaultTextLength = defaultText.length();
	final int selectionStart = 7;
	final int selectionLength = 7;
	final int replaceStart = selectionStart + selectionLength + 1;
	final int replaceLength = 5;
	final String newText = "newline0\n\rnewline1";
	final int newTextLength = newText.length();
	class TestSelectionListener extends SelectionAdapter {
		public Point eventSelection = new Point(0, 0);
		@Override
		public void widgetSelected(SelectionEvent e) {
			eventSelection.x = e.x;
			eventSelection.y = e.y;
		}
	}
	final TestSelectionListener selectionListener = new TestSelectionListener();
	text.addSelectionListener(selectionListener);

	// insert text
	// within range
	// after selection
	text.setText(defaultText);
	// select 2nd line including line break
	text.setSelectionRange(selectionStart, selectionLength);
	text.replaceTextRange(replaceStart, 0, newText);
	assertEquals(defaultTextLength + newTextLength, text.getCharCount());
	assertTrue(text.getSelectionRange().x == selectionStart && text.getSelectionRange().y == selectionLength);

	// before selection
	text.setText(defaultText);
	// select 2nd line including line break
	text.setSelectionRange(selectionStart, selectionLength);
	text.replaceTextRange(0, 0, newText);
	assertEquals(defaultTextLength + newTextLength, text.getCharCount());
	assertTrue(text.getSelectionRange().x == selectionStart + newTextLength && text.getSelectionRange().y == selectionLength);
	assertEquals(text.getSelection(), selectionListener.eventSelection);


	// intersecting selection
	text.setText(defaultText);
	// select 2nd line including line break
	text.setSelectionRange(selectionStart, selectionLength);
	text.replaceTextRange(selectionStart + 1, 0, newText);
	assertEquals(defaultTextLength + newTextLength, text.getCharCount());
	assertTrue(text.getSelectionRange().x == selectionStart + 1 + newTextLength && text.getSelectionRange().y == 0);
	assertEquals(text.getSelection(), selectionListener.eventSelection);

	// out of range
	text.setText(defaultText);
	// select 2nd line including line break
	text.setSelectionRange(selectionStart, selectionLength);
	assertThrows(IllegalArgumentException.class, () -> text.replaceTextRange(-1, 0, newText));

	assertThrows(IllegalArgumentException.class, () -> text.replaceTextRange(text.getCharCount() + 1, 0, newText));

	assertThrows(IllegalArgumentException.class, () -> text.replaceTextRange(0, 0, null));

	assertTrue(text.getSelectionRange().x == selectionStart && text.getSelectionRange().y == selectionLength);

	// append text
	// append in empty widget
	text.setText("");
	text.replaceTextRange(text.getCharCount(), 0, newText);
	assertEquals(newTextLength, text.getCharCount());
	assertTrue(text.getSelectionRange().x == 0 && text.getSelectionRange().y == 0);

	// append in non-empty widget (selection should always be preserved)
	text.setText(defaultText);
	// select 2nd line including line break
	text.setSelectionRange(selectionStart, selectionLength);
	text.replaceTextRange(text.getCharCount(), 0, newText);
	assertEquals(defaultTextLength + newTextLength, text.getCharCount());
	assertTrue(text.getSelectionRange().x == selectionStart && text.getSelectionRange().y == selectionLength);

	// place caret at end of text
	text.setText(defaultText);
	text.setSelectionRange(text.getCharCount(), 0);
	text.replaceTextRange(text.getCharCount(), 0, newText);
	assertEquals(defaultTextLength + newTextLength, text.getCharCount());
	assertTrue(text.getSelectionRange().x == text.getCharCount() - newTextLength && text.getSelectionRange().y == 0);

	// replace text
	// within range
	// after selection
	text.setText(defaultText);
	// select 2nd line including line break
	text.setSelectionRange(selectionStart, selectionLength);
	text.replaceTextRange(replaceStart, replaceLength, newText);
	assertEquals(defaultTextLength + newTextLength - replaceLength, text.getCharCount());
	assertTrue(text.getSelectionRange().x == selectionStart && text.getSelectionRange().y == selectionLength);

	// before selection
	text.setText(defaultText);
	// select 2nd line including line break
	text.setSelectionRange(selectionStart, selectionLength);
	text.replaceTextRange(0, replaceLength, newText);
	assertEquals(defaultTextLength + newTextLength - replaceLength, text.getCharCount());
	assertTrue(text.getSelectionRange().x == selectionStart + newTextLength - replaceLength && text.getSelectionRange().y == selectionLength);
	assertEquals(text.getSelection(), selectionListener.eventSelection);

	// intersecting selection
	text.setText(defaultText);
	// select 2nd line including line break
	text.setSelectionRange(selectionStart, selectionLength);
	text.replaceTextRange(selectionStart + 1, replaceLength, newText);
	assertEquals(defaultTextLength + newTextLength - replaceLength, text.getCharCount());
	assertTrue(text.getSelectionRange().x == selectionStart + 1 + newTextLength && text.getSelectionRange().y == 0);
	assertEquals(text.getSelection(), selectionListener.eventSelection);

	// out of range
	text.setText(defaultText);
	// select 2nd line including line break
	text.setSelectionRange(selectionStart, selectionLength);
	assertThrows(IllegalArgumentException.class, () -> text.replaceTextRange(-1, replaceLength, newText));
	assertThrows(IllegalArgumentException.class,
			() -> text.replaceTextRange(text.getCharCount() + 1, replaceLength, newText));
	assertTrue(text.getSelectionRange().x == selectionStart && text.getSelectionRange().y == selectionLength);
	text.removeSelectionListener(selectionListener);
}

@Test
public void test_selectAll() {
	String line = "Line1\rLine2";

	text.selectAll();
	assertEquals("", text.getSelectionText());

	text.setText(line);
	text.selectAll();
	assertEquals(line, text.getSelectionText());

	text.setText("");
	text.selectAll();
	assertEquals("", text.getSelectionText());
}

@Override
@Test
public void test_setCaretLorg_eclipse_swt_widgets_Caret() {
	Caret caret = new Caret(text, SWT.NONE);
	final int XINSET = isBidiCaret() ? 2 : 0;

	text.setCaret(caret);
	assertEquals(XINSET, text.getCaret().getLocation().x);
	assertEquals(0, text.getCaret().getLocation().y);

	text.setCaret(null);
	text.setText("\rLine2");
	text.setSelection(2);

	text.setTopIndex(0);
	text.setCaret(caret);
	assertTrue(text.getCaret().getLocation().x > 0);
	assertEquals(text.getLineHeight(), text.getCaret().getLocation().y);
}

@Test
public void test_setCaretOffsetI(){
	text.setCaretOffset(-2);
	assertEquals(0, text.getCaretOffset());
	text.setCaretOffset(1);
	assertEquals(0, text.getCaretOffset());
	text.setCaretOffset(0);
	assertEquals(0, text.getCaretOffset());

	text.setText("Line0\r\n");
	text.setCaretOffset(-2);
	assertEquals(0, text.getCaretOffset());
	text.setCaretOffset(1);
	assertEquals(1, text.getCaretOffset());
	text.setCaretOffset(0);
	assertEquals(0, text.getCaretOffset());

	text.setCaretOffset(text.getCharCount());
	assertEquals(text.getCharCount(), text.getCaretOffset());
	text.setCaretOffset(text.getCharCount() + 1);
	assertEquals(text.getCharCount(), text.getCaretOffset());
	text.setCaretOffset(5);
	assertEquals(5, text.getCaretOffset());

	text.setText("");
	text.setCaretOffset(-2);
	assertEquals(0, text.getCaretOffset());
	text.setCaretOffset(1);
	assertEquals(0, text.getCaretOffset());
	text.setCaretOffset(0);
	assertEquals(0, text.getCaretOffset());
}

@Test
public void test_setContentLorg_eclipse_swt_custom_StyledTextContent() {
	StyledTextContent content = new StyledTextContent() {
		@Override
		public void addTextChangeListener(TextChangeListener listener) {
		}
		@Override
		public int getCharCount() {
			return 0;
		}
		@Override
		public String getLine(int lineIndex) {
			return "";
		}
		@Override
		public int getLineAtOffset(int offset) {
			return 0;
		}
		@Override
		public int getLineCount() {
			return 0;
		}
		@Override
		public String getLineDelimiter() {
			return "";
		}
		@Override
		public int getOffsetAtLine(int lineIndex) {
			return 0;
		}
		@Override
		public String getTextRange(int start, int length) {
			return "";
		}
		@Override
		public void removeTextChangeListener(TextChangeListener listener) {
		}
		@Override
		public void replaceTextRange(int start, int replaceLength, String text) {
		}
		@Override
		public void setText(String text) {
		}
	};
	text.setContent(content);
	assertEquals(content, text.getContent());

	assertThrows(IllegalArgumentException.class, () -> text.setContent(null));
}

@Test
public void test_setDoubleClickEnabledZ(){
	text.setDoubleClickEnabled(true);
	assertTrue(text.getDoubleClickEnabled());
	text.setDoubleClickEnabled(false);
	assertFalse(text.getDoubleClickEnabled());
	text.setDoubleClickEnabled(false);
	assertFalse(text.getDoubleClickEnabled());
	text.setDoubleClickEnabled(true);
	assertTrue(text.getDoubleClickEnabled());
}

@Test
public void test_setEnabled(){
	// Get colors
	Color disabledBg = text.getDisplay().getSystemColor(SWT.COLOR_TEXT_DISABLED_BACKGROUND);
	Color disabledFg = text.getDisplay().getSystemColor(SWT.COLOR_WIDGET_DISABLED_FOREGROUND);
	Color enabledBg = text.getDisplay().getSystemColor(SWT.COLOR_LIST_BACKGROUND);
	Color enabledFg = text.getDisplay().getSystemColor(SWT.COLOR_LIST_FOREGROUND);

	// Test basic enabled/disabled functionality twice
	text.setEnabled(false);
	assertEquals(disabledBg, text.getBackground());
	assertEquals(disabledFg, text.getForeground());
	text.setEnabled(true);
	assertEquals(enabledBg, text.getBackground());
	assertEquals(enabledFg, text.getForeground());
	text.setEnabled(false);
	assertEquals(disabledBg, text.getBackground());
	assertEquals(disabledFg, text.getForeground());
	text.setEnabled(true);
	assertEquals(enabledBg, text.getBackground());
	assertEquals(enabledFg, text.getForeground());

	// Test color preservation
	text.setBackground(BLUE);
	text.setForeground(RED);
	text.setEnabled(false);
	assertEquals(BLUE, text.getBackground());
	assertEquals(RED, text.getForeground());
	text.setEnabled(true);
	assertEquals(BLUE, text.getBackground());
	assertEquals(RED, text.getForeground());

	// Test color reset
	text.setBackground(null);
	text.setForeground(null);
	assertEquals(enabledBg, text.getBackground());
	assertEquals(enabledFg, text.getForeground());
	text.setEnabled(false);
	text.setBackground(null);
	text.setForeground(null);
	assertEquals(disabledBg, text.getBackground());
	assertEquals(disabledFg, text.getForeground());
	text.setBackground(GREEN);
	text.setForeground(CYAN);
	assertEquals(GREEN, text.getBackground());
	assertEquals(CYAN, text.getForeground());
	text.setBackground(null);
	text.setForeground(null);
	assertEquals(disabledBg, text.getBackground());
	assertEquals(disabledFg, text.getForeground());
}

@Test
public void test_setEditableZ(){
	text.setEditable(true);
	assertTrue(text.getEditable());
	text.setEditable(false);
	assertFalse(text.getEditable());
	text.setEditable(false);
	assertFalse(text.getEditable());
	text.setEditable(true);
	assertTrue(text.getEditable());
}

@Override
@Test
public void test_setFontLorg_eclipse_swt_graphics_Font(){
	FontData fontData = text.getFont().getFontData()[0];
	int lineHeight;
	Font font;

	font = new Font(text.getDisplay(), fontData.getName(), 20, fontData.getStyle());
	text.setFont(font);
	lineHeight = text.getLineHeight();
	text.setFont(null);
	font.dispose();
	font = new Font(text.getDisplay(), fontData.getName(), 25, fontData.getStyle());
	text.setFont(font);
	assertTrue(text.getLineHeight() > lineHeight && font.equals(text.getFont()));
	text.setFont(null);
	font.dispose();
}

@Test
public void test_setHorizontalIndexI(){
	text.setHorizontalIndex(-1);
	assertEquals(0 , text.getHorizontalIndex());
	text.setHorizontalIndex(1);
	assertEquals(0 , text.getHorizontalIndex());

	text.setText("Line0");
	text.setHorizontalIndex(-1);
	assertEquals(0 , text.getHorizontalIndex());
	text.setHorizontalIndex(1);
	assertEquals(1 , text.getHorizontalIndex());
	text.setHorizontalIndex(500);
	assertTrue(text.getHorizontalIndex() > 0);
	text.setHorizontalIndex(-1);
	assertEquals(0 , text.getHorizontalIndex());
	text.setHorizontalIndex(1);
	assertEquals(1 , text.getHorizontalIndex());

	text.setText("");
	text.setHorizontalIndex(2);
	assertEquals(0 , text.getHorizontalIndex());

	// make sure the widget can be scrolled
	shell.open();
	text.setSize(10, 50);
	text.setText("Line0");
	text.setHorizontalIndex(1);
	assertEquals(1 , text.getHorizontalIndex());
}

@Test
public void test_setHorizontalPixelI(){
	text.setHorizontalPixel(-1);
	assertEquals(0 , text.getHorizontalPixel());
	text.setHorizontalPixel(1);
	assertEquals(0 , text.getHorizontalPixel());

	text.setText("Line0");
	text.setHorizontalPixel(-1);
	assertEquals(0 , text.getHorizontalPixel());
	text.setHorizontalPixel(1);
	assertEquals(1 , text.getHorizontalPixel());
	text.setHorizontalPixel(500);
	assertTrue(text.getHorizontalPixel() > 0);
	text.setHorizontalPixel(-1);
	assertEquals(0 , text.getHorizontalPixel());
	text.setHorizontalPixel(25);
	assertEquals(25 , text.getHorizontalPixel());

	text.setText("");
	text.setHorizontalPixel(2);
	assertEquals(0 , text.getHorizontalPixel());

	// make sure the widget can be scrolled
	shell.open();
	text.setSize(10, 50);
	text.setText("Line0");
	text.setHorizontalPixel(5);
	assertEquals(5 , text.getHorizontalPixel());
}

@Test
public void test_setLineBackgroundIILorg_eclipse_swt_graphics_Color(){
	String textString;

	textString = "L1\nL2\nL3\nL4";
	text.setText(textString);
	text.setLineBackground(0,1,RED);
	text.setLineBackground(1,1,YELLOW);
	text.setLineBackground(2,1,BLUE);
	text.setLineBackground(3,1,GREEN);
	text.replaceTextRange(1,5,"");
	assertEquals(RED, text.getLineBackground(0));
	assertEquals(GREEN, text.getLineBackground(1));
	text.setText(textString);
	text.setLineBackground(0,1,RED);
	text.setLineBackground(1,1,YELLOW);
	text.setLineBackground(2,1,BLUE);
	text.setLineBackground(3,1,GREEN);
	text.replaceTextRange(0,4,"");
	assertEquals(YELLOW, text.getLineBackground(0));
	assertEquals(BLUE, text.getLineBackground(1));
	assertEquals(GREEN, text.getLineBackground(2));
	text.setText(textString);
	text.setLineBackground(0,1,RED);
	text.setLineBackground(1,1,YELLOW);
	text.setLineBackground(2,1,BLUE);
	text.setLineBackground(3,1,GREEN);
	text.replaceTextRange(1,1,"");
	assertEquals(RED, text.getLineBackground(0));
	assertEquals(YELLOW, text.getLineBackground(1));
	assertEquals(BLUE, text.getLineBackground(2));
	assertEquals(GREEN, text.getLineBackground(3));
	text.setText(textString);
	text.setLineBackground(0,1,RED);
	text.setLineBackground(1,1,YELLOW);
	text.setLineBackground(2,1,BLUE);
	text.setLineBackground(3,1,GREEN);
	text.replaceTextRange(0,6,"");
	assertEquals(BLUE, text.getLineBackground(0));
	assertEquals(GREEN, text.getLineBackground(1));
	text.setText(textString);
	text.setLineBackground(0,1,RED);
	text.setLineBackground(1,1,YELLOW);
	text.setLineBackground(2,1,BLUE);
	text.setLineBackground(3,1,GREEN);
	text.replaceTextRange(1,3,"");
	assertEquals(RED, text.getLineBackground(0));
	assertEquals(BLUE, text.getLineBackground(1));
	assertEquals(GREEN, text.getLineBackground(2));

	textString = "L1\nL2";
	text.setText(textString);
	text.setLineBackground(0,1,RED);
	text.setLineBackground(1,1,YELLOW);
	text.replaceTextRange(1,4,"");
	assertEquals(RED, text.getLineBackground(0));
	text.setText(textString);
	text.setLineBackground(0,1,RED);
	text.setLineBackground(1,1,YELLOW);
	text.replaceTextRange(0,4,"");
	assertEquals(YELLOW, text.getLineBackground(0));
	text.setText(textString);
	text.setLineBackground(0,1,RED);
	text.setLineBackground(1,1,YELLOW);
	text.replaceTextRange(1,1,"");
	assertEquals(RED, text.getLineBackground(0));
	assertEquals(YELLOW, text.getLineBackground(1));
	text.setText(textString);
	text.setLineBackground(0,1,RED);
	text.setLineBackground(1,1,YELLOW);
	text.replaceTextRange(0,5,"");
	assertNull(text.getLineBackground(0));
	text.setText(textString);
	text.setLineBackground(0,1,RED);
	text.setLineBackground(1,1,YELLOW);
	text.replaceTextRange(1,3,"");
	assertEquals(RED, text.getLineBackground(0));
	assertNull(text.getLineBackground(1));
	textString = "L1\nL2";
	text.setText(textString);
	text.setLineBackground(1,1,YELLOW);
	text.replaceTextRange(1,4,"");
	assertNull(text.getLineBackground(0));
	text.setText(textString+"\n");
	text.setLineBackground(0,1,RED);
	text.setLineBackground(1,1,YELLOW);
	text.replaceTextRange(0,6,"");
	assertNull(text.getLineBackground(0));

	text.setText(textString);
	text.setLineBackground(0,0,RED);
	assertNull(text.getLineBackground(0));
	text.setLineBackground(0,1,RED);
	assertEquals(RED, text.getLineBackground(0));

	textString = "New Line1\nNew Line2\nNew Line3\nNew Line4";
	text.setText(textString);
	text.setLineBackground(0,2,RED);
	text.setLineBackground(2,2,YELLOW);
	text.replaceTextRange(0,0,"\n");
	assertNull(text.getLineBackground(0));
	assertEquals(RED, text.getLineBackground(1));
	assertEquals(RED, text.getLineBackground(2));
	assertEquals(YELLOW, text.getLineBackground(3));
	assertEquals(YELLOW, text.getLineBackground(4));

	textString = "New Line1\nNew Line2\nNew Line3\nNew Line4";
	text.setText(textString);
	text.setLineBackground(0,2,RED);
	text.setLineBackground(2,2,YELLOW);
	text.replaceTextRange(0,20,"");
	assertEquals(YELLOW, text.getLineBackground(0));
	assertEquals(YELLOW, text.getLineBackground(1));

	textString = "Line1\nLine2\nLine3\nLine4";
	text.setText(textString);
	text.setLineBackground(0,1,RED);
	text.setLineBackground(2,1,YELLOW);
	text.replaceTextRange(0,18,"");
	assertNull(text.getLineBackground(0));

	textString = "Line1\nLine2\nLine3\nLine4";
	text.setText(textString);
	text.setLineBackground(0,1,RED);
	text.setLineBackground(2,1,YELLOW);
	text.replaceTextRange(0,18,"L1\nL2\nL3\n");
	assertNull(text.getLineBackground(0));
	assertNull(text.getLineBackground(1));
	assertNull(text.getLineBackground(2));
	assertNull(text.getLineBackground(3));

	textString = "Line1\nLine2\nLine3\nLine4";
	text.setText(textString);
	text.setLineBackground(0,1,RED);
	text.setLineBackground(1,1,YELLOW);
	text.setLineBackground(2,1,BLUE);
	text.setLineBackground(3,1,GREEN);
	text.replaceTextRange(3,9,"L1\nL2\n");
	assertEquals(RED, text.getLineBackground(0));
	assertNull(text.getLineBackground(1));
	textString = "Line1\nLine2\nLine3\nLine4";
	text.setText(textString);
	text.setLineBackground(0,1,RED);
	text.setLineBackground(1,1,YELLOW);
	text.setLineBackground(2,1,BLUE);
	text.setLineBackground(3,1,GREEN);
	text.replaceTextRange(11,11,"L3\nL4");
	assertNull(text.getLineBackground(2));
	assertNull(text.getLineBackground(3));

	textString = "Line1\nLine2\nLine3\nLine4";
	text.setText(textString);
	text.setLineBackground(0,1,RED);
	text.setLineBackground(1,1,YELLOW);
	text.setLineBackground(2,1,BLUE);
	text.setLineBackground(3,1,GREEN);
	text.replaceTextRange(0,18,"L1\n");
	assertNull(text.getLineBackground(0));
	assertEquals(GREEN, text.getLineBackground(1));
}

@Test
public void test_setSelectionI() {
	int[] invalid = {-1, 100, 12};

	for (int start : invalid) {
		try {
			text.setSelection(start);
		} catch (IllegalArgumentException e) {
			fail("should not throw exception for out of range");
		}
	}
	text.setText("01234567890");
	assertEquals(0, text.getCaretOffset());
	text.setSelection(1);
	assertEquals(1, text.getCaretOffset());
	text.setSelection(11);
	assertEquals(11, text.getCaretOffset());

	for (int start : invalid) {
		try {
			text.setSelection(start);
		}
		catch (IllegalArgumentException e) {
			fail("should not throw exception for out of range");
		}
	}
}

@Test
public void test_setSelectionLorg_eclipse_swt_graphics_Point() {
	Point[] invalidRanges = {new Point(-1, 0), new Point(-1, -1), new Point(100, 1),
		new Point(100, -1), new Point(11, 12), new Point(10, 12)};

	for (Point invalidRange : invalidRanges) {
		try {
			text.setSelection(invalidRange);
		}
		catch (IllegalArgumentException e) {
			fail("should not throw exception for out of range");
		}
	}
	text.setText("01234567890");
	assertEquals("", text.getSelectionText());
	text.setSelection(3, 7);
	assertEquals("3456", text.getSelectionText());

	for (Point invalidRange : invalidRanges) {
		try {
			text.setSelection(invalidRange);
		}
		catch (IllegalArgumentException e) {
			fail("should not throw exception for out of range");
		}
	}
}

@Test
public void test_setSelectionII(){
	int[][] invalidRanges = {{-1, 0}, {-1, -1}, {100, 1}, {100, -1}, {11, 12}, {10, 12}, {2, -3}, {50, -1}};

	for (int[] invalidRange : invalidRanges) {
		int start = invalidRange[0];
		int end = invalidRange[1];

		try {
			text.setSelection(start, end);
		}
		catch (IllegalArgumentException e) {
			fail("should not throw exception for out of range");
		}
	}
	text.setText("01234567890");
	assertEquals("", text.getSelectionText());
	text.setSelection(3, 7);
	assertEquals("3456", text.getSelectionText());
	text.setSelection(3, 0);
	assertEquals("012", text.getSelectionText());
	assertEquals(0, text.getCaretOffset());

	for (int[] invalidRange : invalidRanges) {
		int start = invalidRange[0];
		int end = invalidRange[1];

		try {
			text.setSelection(start, end);
		}
		catch (IllegalArgumentException e) {
			fail("should not throw exception for out of range");
		}
	}
}

@Test
public void test_addSelectionListener() {
	text.setText("0123456789");
	class TestSelectionListener extends SelectionAdapter {
		public int counter;
		public Point eventSelection = new Point(0, 0);
		@Override
		public void widgetSelected(SelectionEvent e) {
			eventSelection.x = e.x;
			eventSelection.y = e.y;
			counter++;
		}
	}
	final TestSelectionListener selectionListener = new TestSelectionListener();
	text.addSelectionListener(selectionListener);

	assertEquals(0, selectionListener.counter);
	assertEquals(new Point(0, 0), selectionListener.eventSelection);

	text.invokeAction(ST.COLUMN_NEXT);
	assertEquals(new Point(1, 1), text.getSelection());

	text.invokeAction(ST.SELECT_COLUMN_NEXT);
	assertEquals(1, selectionListener.counter);
	assertEquals(new Point(1, 2), selectionListener.eventSelection);

	text.invokeAction(ST.SELECT_COLUMN_NEXT);
	assertEquals(2, selectionListener.counter);
	assertEquals(new Point(1, 3), selectionListener.eventSelection);

	// replace text while selection is non-empty:
	text.replaceTextRange(0, 1, "a");
	assertEquals(2, selectionListener.counter);
	assertEquals(new Point(1, 3), selectionListener.eventSelection);

	text.replaceTextRange(9, 1, "z");
	assertEquals(2, selectionListener.counter);
	assertEquals(new Point(1, 3), selectionListener.eventSelection);

	text.replaceTextRange(0, 1, "ab");
	assertEquals(3, selectionListener.counter);
	assertEquals(new Point(2, 4), selectionListener.eventSelection);
	assertEquals(new Point(2, 4), text.getSelection());

	text.invokeAction(ST.COLUMN_NEXT);
	assertEquals(4, selectionListener.counter);
	assertEquals(new Point(4, 4), selectionListener.eventSelection);
	assertEquals(new Point(4, 4), text.getSelection());

	// replace text while selection is empty:
	text.replaceTextRange(0, 2, "a");
	assertEquals(4, selectionListener.counter);
	assertEquals(new Point(3, 3), text.getSelection());

	text.replaceTextRange(9, 1, "9");
	assertEquals(4, selectionListener.counter);
	assertEquals(new Point(3, 3), text.getSelection());

	text.replaceTextRange(0, 1, "0");
	assertEquals(4, selectionListener.counter);
	assertEquals(new Point(3, 3), text.getSelection());

	// replace text that overlaps empty selection:
	text.replaceTextRange(0, 9, "");
	assertEquals(4, selectionListener.counter);
	assertEquals(new Point(0, 0), text.getSelection());
}

@Test
public void test_setSelectionBackgroundLorg_eclipse_swt_graphics_Color(){
	text.setSelectionBackground(YELLOW);
	assertEquals(YELLOW, text.getSelectionBackground());
	text.setSelectionBackground(null);
	assertEquals(text.getDisplay().getSystemColor(SWT.COLOR_LIST_SELECTION), text.getSelectionBackground());
}

@Test
public void test_setSelectionForegroundLorg_eclipse_swt_graphics_Color(){
	text.setSelectionForeground(RED);
	assertEquals(RED, text.getSelectionForeground());
	text.setSelectionForeground(null);
	assertEquals(text.getDisplay().getSystemColor(SWT.COLOR_LIST_SELECTION_TEXT), text.getSelectionForeground());
}

@Test
public void test_setSelectionRangeII(){
	// setSelectionRange already tested in test_getSelectionRange
}

@Test
public void test_setStyleRangeLorg_eclipse_swt_custom_StyleRange(){
	StyleRange[] styles;
	String textString = textString();

	/*
		defaultStyles

			(0,48,RED,YELLOW),
			(58,10,BLUE,CYAN),
			(68,10,GREEN,PURPLE)
	*/


	text.setText(textString);

	// No overlap with existing styles
	text.setStyleRanges(defaultStyles());
	text.setStyleRange(getStyle(48,5,YELLOW,RED));
	styles = text.getStyleRanges();
	assertEquals(4, styles.length);
	assertEquals(getStyle(0,48,RED,YELLOW), styles[0]);
	assertEquals(getStyle(48,5,YELLOW,RED), styles[1]);
	assertEquals(getStyle(58,10,BLUE,CYAN), styles[2]);
	assertEquals(getStyle(68,10,GREEN,PURPLE), styles[3]);

	// Overlap middle of one style - partial
	text.setStyleRanges(defaultStyles());
	text.setStyleRange(getStyle(10,10,YELLOW,RED));
	styles = text.getStyleRanges();
	assertEquals(5, styles.length);
	assertEquals(getStyle(0,10,RED,YELLOW), styles[0]);
	assertEquals(getStyle(10,10,YELLOW,RED), styles[1]);
	assertEquals(getStyle(20,28,RED,YELLOW), styles[2]);
	assertEquals(getStyle(58,10,BLUE,CYAN), styles[3]);
	assertEquals(getStyle(68,10,GREEN,PURPLE), styles[4]);
	text.setStyleRange(null);
	styles = text.getStyleRanges();
	assertEquals(0, styles.length);

	// Overlap middle of one style - full
	text.setStyleRanges(defaultStyles());
	text.setStyleRange(getStyle(58,10,YELLOW,RED));
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(0,48,RED,YELLOW), styles[0]);
	assertEquals(getStyle(58,10,YELLOW,RED), styles[1]);
	assertEquals(getStyle(68,10,GREEN,PURPLE), styles[2]);

	// Overlap end of one style
	text.setStyleRanges(defaultStyles());
	text.setStyleRange(getStyle(38,15,YELLOW,RED));
	styles = text.getStyleRanges();

	assertEquals(4, styles.length);
	assertEquals(getStyle(0,38,RED,YELLOW), styles[0]);
	assertEquals(getStyle(38,15,YELLOW,RED), styles[1]);
	assertEquals(getStyle(58,10,BLUE,CYAN), styles[2]);
	assertEquals(getStyle(68,10,GREEN,PURPLE), styles[3]);

	// Overlap beginning of one style
	text.setStyleRanges(defaultStyles());
	text.setStyleRange(getStyle(50,10,YELLOW,RED));
	styles = text.getStyleRanges();
	assertEquals(4, styles.length);
	assertEquals(getStyle(0,48,RED,YELLOW), styles[0]);
	assertEquals(getStyle(50,10,YELLOW,RED), styles[1]);
	assertEquals(getStyle(60,8,BLUE,CYAN), styles[2]);
	assertEquals(getStyle(68,10,GREEN,PURPLE), styles[3]);

	// Overlap complete style
	text.setStyleRanges(defaultStyles());
	text.setStyleRange(getStyle(48,20,YELLOW,RED));
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(0,48,RED,YELLOW), styles[0]);
	assertEquals(getStyle(48,20,YELLOW,RED), styles[1]);
	assertEquals(getStyle(68,10,GREEN,PURPLE), styles[2]);

	// reset the environment
	text.dispose();
	text = new StyledText(shell, SWT.NULL);
	setWidget(text);

	text.setText(textString);
	text.setStyleRange(getStyle(0,48,RED,YELLOW));
	text.setStyleRange(getStyle(48,20,BLUE,CYAN));
	text.setStyleRange(getStyle(68,10,GREEN,PURPLE));
	// should be merged with style before it
	text.setStyleRange(getStyle(48,10,RED,YELLOW));
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(0,58,RED,YELLOW), styles[0]);
	assertEquals(getStyle(58,10,BLUE,CYAN), styles[1]);
	assertEquals(getStyle(68,10,GREEN,PURPLE), styles[2]);

	text.setText(textString);
	text.setStyleRange(getStyle(0,10,RED,YELLOW));
	text.setStyleRange(getStyle(15,10,BLUE,CYAN));
	text.setStyleRange(getStyle(25,10,GREEN,PURPLE));
	// should be merged with style after it
	text.setStyleRange(getStyle(11,4,BLUE,CYAN));
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(0,10,RED,YELLOW), styles[0]);
	assertEquals(getStyle(11,14,BLUE,CYAN), styles[1]);
	assertEquals(getStyle(25,10,GREEN,PURPLE), styles[2]);

	text.setText(textString);
	text.setStyleRange(getStyle(0,10,RED,YELLOW));
	text.setStyleRange(getStyle(15,10,BLUE,CYAN));
	text.setStyleRange(getStyle(25,10,GREEN,PURPLE));
	// should be merged with style after it
	text.setStyleRange(getStyle(5,15,BLUE,CYAN));
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(0,5,RED,YELLOW), styles[0]);
	assertEquals(getStyle(5,20,BLUE,CYAN), styles[1]);
	assertEquals(getStyle(25,10,GREEN,PURPLE), styles[2]);

	text.setText("01234567890123456789");
	text.setStyleRange(getStyle(0,10,RED,YELLOW));
	text.setStyleRange(getStyle(10,10,BLUE,CYAN));
	text.setStyleRange(getStyle(5,3,RED,YELLOW));
	text.setStyleRange(getStyle(12,5,BLUE,CYAN));
	styles = text.getStyleRanges();
	assertEquals(2 , styles.length);
	assertEquals(getStyle(0,10,RED,YELLOW), styles[0]);
	assertEquals(getStyle(10,10,BLUE,CYAN), styles[1]);

	text.setText("0123456789012345");
	text.setStyleRange(getStyle(0,5,RED,YELLOW));
	text.setStyleRange(getStyle(5,5,BLUE,CYAN));
	text.setStyleRange(getStyle(10,5,GREEN,PURPLE));
	text.setStyleRange(getStyle(5,5,RED,YELLOW));
	text.setStyleRange(getStyle(10,5,RED,YELLOW));
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(0,15,RED,YELLOW), styles[0]);

	text.setText("012345678901234");
	text.setStyleRange(getStyle(0,5,RED,YELLOW));
	text.setStyleRange(getStyle(10,5,BLUE,CYAN));
	// should be merged
	text.setStyleRange(getStyle(5,7,BLUE,CYAN));
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(0,5,RED,YELLOW), styles[0]);
	assertEquals(getStyle(5,10,BLUE,CYAN), styles[1]);

	text.setText("123 456 789");
	text.setStyleRange(getStyle(4,3,BLUE,null));
	text.setStyleRange(getStyle(8,3,RED,null));
	text.setStyleRange(getStyle(5,2,BLUE,null));
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(4,3,BLUE,null), styles[0]);
	assertEquals(getStyle(8,3,RED,null), styles[1]);

	text.setText("123 456 789");
	text.setStyleRange(getStyle(4,3,BLUE,null));
	text.setStyleRange(getStyle(8,3,RED,null));
	text.setStyleRange(getStyle(7,4,BLUE,null));
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(4,7,BLUE,null), styles[0]);

	text.setText("123 456 789 ABC DEF");
	text.setStyleRange(getStyle(0,4,BLUE,null));
	text.setStyleRange(getStyle(4,4,RED,null));
	text.setStyleRange(getStyle(8,4,BLUE,null));
	text.setStyleRange(getStyle(12,4,RED,null));
	text.setStyleRange(getStyle(16,3,BLUE,null));
	text.setStyleRange(getStyle(5,14,RED,null));
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(0,4,BLUE,null), styles[0]);
	assertEquals(getStyle(4,15,RED,null), styles[1]);

	// reset the environment
	text.dispose();
	text = new StyledText(shell, SWT.NULL);
	setWidget(text);

	text.setText(textString);
	text.setStyleRange(getStyle(0,48,RED,YELLOW));
	text.setStyleRange(getStyle(48,20,BLUE,CYAN));
	text.setStyleRange(getStyle(68,10,GREEN,PURPLE));
	text.setStyleRange(getStyle(38,20,null,null));
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(0,38,RED,YELLOW), styles[0]);
	assertEquals(getStyle(58,10,BLUE,CYAN), styles[1]);
	assertEquals(getStyle(68,10,GREEN,PURPLE), styles[2]);

	text.setText(textString);
	int length = textString.length();
	text.setStyleRange(getStyle(0,48,RED,YELLOW));
	text.setStyleRange(getStyle(48,20,BLUE,CYAN));
	text.setStyleRange(getStyle(68,10,GREEN,PURPLE));
	text.setStyleRange(getStyle(0,length,null,null));
	styles = text.getStyleRanges();
	assertEquals(0, styles.length);

	text.setText("01234567890123456789");
	text.setStyleRange(getStyle(0,3,RED,YELLOW));
	text.setStyleRange(getStyle(5,3,BLUE,CYAN));
	text.setStyleRange(getStyle(9,8,GREEN,PURPLE));
	text.setStyleRange(getStyle(0,10,GREEN,PURPLE));
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(0,17,GREEN,PURPLE), styles[0]);

	text.setText("0123456789012345");
	text.setStyleRange(getStyle(0,5,RED,YELLOW));
	text.setStyleRange(getStyle(5,5,BLUE,CYAN));
	text.setStyleRange(getStyle(10,5,GREEN,PURPLE));
	text.setStyleRange(getStyle(7,9,RED,YELLOW));
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(0,5,RED,YELLOW), styles[0]);
	assertEquals(getStyle(5,2,BLUE,CYAN), styles[1]);
	assertEquals(getStyle(7,9,RED,YELLOW), styles[2]);

	text.setText("012345678901234");
	text.setStyleRange(getStyle(0,5,RED,YELLOW));
	text.setStyleRange(getStyle(10,5,BLUE,CYAN));
	text.setStyleRange(getStyle(3,10,GREEN,PURPLE));
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(0,3,RED,YELLOW), styles[0]);
	assertEquals(getStyle(3,10,GREEN,PURPLE), styles[1]);
	assertEquals(getStyle(13,2,BLUE,CYAN), styles[2]);

	text.setText("redgreenblueyellowcyanpurple");
	text.setStyleRange(getStyle(0,3,RED,null));
	text.setStyleRange(getStyle(3,5,GREEN,null));
	text.setStyleRange(getStyle(8,4,BLUE,null));
	text.setStyleRange(getStyle(12,6,YELLOW,null));
	text.setStyleRange(getStyle(18,4,CYAN,null));
	text.setStyleRange(getStyle(22,6,PURPLE,null));
	text.setStyleRange(getStyle(8,14,null,RED));
	styles = text.getStyleRanges();
	assertEquals(4, styles.length);
	assertEquals(getStyle(0,3,RED,null), styles[0]);
	assertEquals(getStyle(3,5,GREEN,null), styles[1]);
	assertEquals(getStyle(8,14,null,RED), styles[2]);
	assertEquals(getStyle(22,6,PURPLE,null), styles[3]);


	text.setText("redgreenblueyellowcyanpurple");
	text.setStyleRange(getStyle(0,3,RED,null));
	text.setStyleRange(getStyle(3,5,GREEN,null));
	text.setStyleRange(getStyle(8,4,BLUE,null));
	text.setStyleRange(getStyle(12,6,YELLOW,null));
	text.setStyleRange(getStyle(18,4,CYAN,null));
	text.setStyleRange(getStyle(22,6,PURPLE,null));
	text.setStyleRange(getStyle(0,28,null,null));
	styles = text.getStyleRanges();
	assertEquals(0, styles.length);


/*
	text.setText("This\r\na\tAnother line.");
	text.setStyleRange(getStyle(3,3,BLUE,null));
	text.setStyleRange(getStyle(7,8,BLUE,null));
	text.setStyleRange(getStyle(6,1,BLUE,null));
	StyledTextEvent event = new StyledTextEvent();
	event.detail = 6;
	event.text = "a\tAnother line.";
	text.notifyListener(ST.LineGetStyle, event);
	assertTrue(event.styles[0].equals(getStyle(3,4,BLUE,null)));
*/


	text.setText("123 456 789");
	text.setStyleRange(getStyle(4,3,BLUE,null));
	text.setStyleRange(getStyle(8,3,RED,null));
	text.setStyleRange(getStyle(5,5,BLUE,null));
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(4,6,BLUE,null), styles[0]);
	assertEquals(getStyle(10,1,RED,null), styles[1]);


	// reset the environment
	text.dispose();
	text = new StyledText(shell, SWT.NULL);
	setWidget(text);

	textString = textString();

	text.setText(textString);
	text.setStyleRange(getStyle(0,48,RED,YELLOW));
	text.setStyleRange(getStyle(48,20,BLUE,CYAN));
	text.setStyleRange(getStyle(68,10,GREEN,PURPLE));
	// should be merged with style before it
	text.setStyleRange(getStyle(48,10,RED,YELLOW));
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(0,58,RED,YELLOW), styles[0]);
	assertEquals(getStyle(58,10,BLUE,CYAN), styles[1]);
	assertEquals(getStyle(68,10,GREEN,PURPLE), styles[2]);


	text.setText(textString);
	text.setStyleRange(getStyle(0,10,RED,YELLOW));
	text.setStyleRange(getStyle(15,10,BLUE,CYAN));
	text.setStyleRange(getStyle(25,10,GREEN,PURPLE));
	// should be merged with style after it
	text.setStyleRange(getStyle(11,4,BLUE,CYAN));
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(0,10,RED,YELLOW), styles[0]);
	assertEquals(getStyle(11,14,BLUE,CYAN), styles[1]);
	assertEquals(getStyle(25,10,GREEN,PURPLE), styles[2]);

	text.setText(textString);
	text.setStyleRange(getStyle(0,10,RED,YELLOW));
	text.setStyleRange(getStyle(15,10,BLUE,CYAN));
	text.setStyleRange(getStyle(25,10,GREEN,PURPLE));
	// should be merged with style after it
	text.setStyleRange(getStyle(5,15,BLUE,CYAN));
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(0,5,RED,YELLOW), styles[0]);
	assertEquals(getStyle(5,20,BLUE,CYAN), styles[1]);
	assertEquals(getStyle(25,10,GREEN,PURPLE), styles[2]);

	text.setText("01234567890123456789");
	text.setStyleRange(getStyle(0,10,RED,YELLOW));
	text.setStyleRange(getStyle(10,10,BLUE,CYAN));
	text.setStyleRange(getStyle(5,3,RED,YELLOW));
	text.setStyleRange(getStyle(12,5,BLUE,CYAN));
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(0,10,RED,YELLOW), styles[0]);
	assertEquals(getStyle(10,10,BLUE,CYAN), styles[1]);

	text.setText("0123456789012345");
	text.setStyleRange(getStyle(0,5,RED,YELLOW));
	text.setStyleRange(getStyle(5,5,BLUE,CYAN));
	text.setStyleRange(getStyle(10,5,GREEN,PURPLE));
	text.setStyleRange(getStyle(5,5,RED,YELLOW));
	text.setStyleRange(getStyle(10,5,RED,YELLOW));
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(0,15,RED,YELLOW), styles[0]);

	text.setText("012345678901234");
	text.setStyleRange(getStyle(0,5,RED,YELLOW));
	text.setStyleRange(getStyle(10,5,BLUE,CYAN));
	// should be merged
	text.setStyleRange(getStyle(5,7,BLUE,CYAN));
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(0,5,RED,YELLOW), styles[0]);
	assertEquals(getStyle(5,10,BLUE,CYAN), styles[1]);


	// reset the environment
	text.dispose();
	text = new StyledText(shell, SWT.NULL);
	setWidget(text);

	textString = textString();


	/*
		defaultStyles

			(0,48,RED,YELLOW),
			(58,10,BLUE,CYAN),
			(68,10,GREEN,PURPLE)
	*/


	text.setText(textString);

	// End/Beginning overlap
	text.setStyleRanges(defaultStyles());
	text.setStyleRange(getStyle(38,25,YELLOW,RED));
	styles = text.getStyleRanges();
	assertEquals(4, styles.length);
	assertEquals(getStyle(0,38,RED,YELLOW), styles[0]);
	assertEquals(getStyle(38,25,YELLOW,RED), styles[1]);
	assertEquals(getStyle(63,5,BLUE,CYAN), styles[2]);
	assertEquals(getStyle(68,10,GREEN,PURPLE), styles[3]);
	text.setStyleRanges(defaultStyles());
	text.setStyleRange(getStyle(63,10,YELLOW,RED));
	styles = text.getStyleRanges();
	assertEquals(4, styles.length);
	assertEquals(getStyle(0,48,RED,YELLOW), styles[0]);
	assertEquals(getStyle(58,5,BLUE,CYAN), styles[1]);
	assertEquals(getStyle(63,10,YELLOW,RED), styles[2]);
	assertEquals(getStyle(73,5,GREEN,PURPLE), styles[3]);


	// Complete overlap
	text.setStyleRanges(defaultStyles());
	text.setStyleRange(getStyle(0,78,YELLOW,RED));
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(0,78,YELLOW,RED), styles[0]);
	text.setStyleRanges(defaultStyles());
	text.setStyleRange(getStyle(0,68,YELLOW,RED));
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(0,68,YELLOW,RED), styles[0]);
	assertEquals(getStyle(68,10,GREEN,PURPLE), styles[1]);
	text.setStyleRanges(defaultStyles());
	text.setStyleRange(getStyle(58,20,YELLOW,RED));
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(0,48,RED,YELLOW), styles[0]);
	assertEquals(getStyle(58,20,YELLOW,RED), styles[1]);


	// 1-N complete, beginning
	text.setText("012345678901234567890123456789");
	text.setStyleRanges(
		new StyleRange[] {getStyle(0,5,RED,RED), getStyle(5,5,YELLOW,YELLOW),
			getStyle(10,5,CYAN,CYAN), getStyle(15,5,BLUE,BLUE),
			getStyle(20,5,GREEN,GREEN), getStyle(25,5,PURPLE,PURPLE)}
	);
	text.setStyleRange(getStyle(5,23,YELLOW,RED));
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(0,5,RED,RED), styles[0]);
	assertEquals(getStyle(5,23,YELLOW,RED), styles[1]);
	assertEquals(getStyle(28,2,PURPLE,PURPLE), styles[2]);

	// end, 1-N complete, beginning
	text.setStyleRanges(
		new StyleRange[] {getStyle(0,5,RED,RED), getStyle(5,5,YELLOW,YELLOW),
			getStyle(10,5,CYAN,CYAN), getStyle(15,5,BLUE,BLUE),
			getStyle(20,5,GREEN,GREEN), getStyle(25,5,PURPLE,PURPLE)}
	);
	text.setStyleRange(getStyle(13,12,YELLOW,RED));
	styles = text.getStyleRanges();
	assertEquals(5, styles.length);
	assertEquals(getStyle(0,5,RED,RED), styles[0]);
	assertEquals(getStyle(5,5,YELLOW,YELLOW), styles[1]);
	assertEquals(getStyle(10,3,CYAN,CYAN), styles[2]);
	assertEquals(getStyle(13,12,YELLOW,RED), styles[3]);
	assertEquals(getStyle(25,5,PURPLE,PURPLE), styles[4]);


	text.setText("x/");
	text.setStyleRange(getStyle(0,2,YELLOW,null));
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(0,2,YELLOW,null), styles[0]);
	text.replaceTextRange(2,0,"/");
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(0,2,YELLOW,null), styles[0]);
	text.setStyleRange(getStyle(0,1,YELLOW,null));
	assertEquals(1, styles.length);
	assertEquals(getStyle(0,2,YELLOW,null), styles[0]);
	text.setStyleRange(getStyle(1,2,RED,null));
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(0,1,YELLOW,null), styles[0]);
	assertEquals(getStyle(1,2,RED,null), styles[1]);


	text.setText("xxx/");
	text.setStyleRange(getStyle(0,2,RED,null));
	text.setStyleRange(getStyle(2,2,YELLOW,null));
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(0,2,RED,null), styles[0]);
	assertEquals(getStyle(2,2,YELLOW,null), styles[1]);
	text.replaceTextRange(4,0,"/");
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(0,2,RED,null), styles[0]);
	assertEquals(getStyle(2,2,YELLOW,null), styles[1]);
	text.setStyleRange(getStyle(2,1,YELLOW,null));
	assertEquals(2, styles.length);
	assertEquals(getStyle(0,2,RED,null), styles[0]);
	assertEquals(getStyle(2,2,YELLOW,null), styles[1]);
	text.setStyleRange(getStyle(3,2,RED,null));
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(0,2,RED,null), styles[0]);
	assertEquals(getStyle(2,1,YELLOW,null), styles[1]);
	assertEquals(getStyle(3,2,RED,null), styles[2]);


	text.setText("xxx/");
	text.setStyleRange(getStyle(0,2,RED,null));
	text.setStyleRange(getStyle(2,2,YELLOW,null));
	text.replaceTextRange(4,0,"/");
	styles = text.getStyleRanges();
	text.setStyleRange(getStyle(2,1,YELLOW,null));
	text.setStyleRange(getStyle(2,3,RED,null));
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(0,5,RED,null), styles[0]);


	text.setText("xxx/");
	text.setStyleRange(getStyle(0,2,RED,null));
	text.setStyleRange(getStyle(2,2,YELLOW,null));
	text.replaceTextRange(4,0,"/");
	styles = text.getStyleRanges();
	text.setStyleRange(getStyle(2,1,YELLOW,null));
	text.setStyleRange(getStyle(1,4,YELLOW,null));
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(0,1,RED,null), styles[0]);
	assertEquals(getStyle(1,4,YELLOW,null), styles[1]);


	text.setText("New\r\n");
	StyleRange style = getStyle(0,5,null,null);
	style.fontStyle = SWT.BOLD;
	text.setStyleRange(style);
	// styles (0,5,BOLD)
	text.replaceTextRange(3,0,"a"); // "Newa\r\n"
	// styles (0,3,BOLD), (4,2,BOLD)
	style = text.getStyleRangeAtOffset(4);
	style.start = 3;
	style.length = 1;
	text.setStyleRange(style);
	// styles (0,6,BOLD)
	text.replaceTextRange(0,0,"a"); // "aNewa\r\n"
	// styles (1,6,BOLD)
	style = text.getStyleRangeAtOffset(1);
	style.start = 0;
	style.length = 1;
	text.setStyleRange(style);
	// styles (0,7,BOLD)
	text.replaceTextRange(0,1,""); // "Newa\r\n"
	// styles (0,6,BOLD)
	for (int i=0; i<6; i++) {
		style = text.getStyleRangeAtOffset(i);
		assertEquals(SWT.BOLD, style.fontStyle);
	}


	text.setText("New L 1\r\nNew L 2\r\n");
	style = getStyle(0,9,null,null);
	style.fontStyle = SWT.BOLD;
	text.setStyleRange(style);
	// styles (0,9,BOLD)
	text.replaceTextRange(7,0,"a");
	// styles (0,7,BOLD), (8,2,BOLD)
	style = text.getStyleRangeAtOffset(8);
	if (style != null) {
		style.start = 7;
		style.length = 1;
		text.setStyleRange(style);
	}
	// styles (0,10,BOLD)
	text.replaceTextRange(4,0,"a");
	// styles (0,4,BOLD), (5,6,BOLD)
	style = text.getStyleRangeAtOffset(5);
	if (style != null) {
		style.start = 4;
		style.length = 1;
		text.setStyleRange(style);
	}
	// styles (0,11,BOLD)
	text.replaceTextRange(2,3,"");
	// styles (0,8,BOLD)
	for (int i=0; i<8; i++) {
		style = text.getStyleRangeAtOffset(i);
		assertEquals(SWT.BOLD, style.fontStyle);
	}


	// reset the environment
	text.dispose();
	text = new StyledText(shell, SWT.NULL);
	setWidget(text);


	//					"01234567890123"
	textString = 		"1234 1234 1234";


	text.setText("1234 1234 1234");
	text.setStyleRange(getStyle(5,4,YELLOW,RED));
	text.setStyleRange(getStyle(5,2,YELLOW,RED));
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(5,4,YELLOW,RED), styles[0]);
	text.setText("1234 1234 1234");
	text.setStyleRange(getStyle(5,4,YELLOW,RED));
	text.setStyleRange(getStyle(7,2,YELLOW,RED));
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(5,4,YELLOW,RED), styles[0]);
	text.setText("1234 1234 1234");
	text.setStyleRange(getStyle(5,4,YELLOW,RED));
	text.setStyleRange(getStyle(6,2,YELLOW,RED));
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(5,4,YELLOW,RED), styles[0]);
	text.setText("1234 1234 1234");
	text.setStyleRange(getStyle(5,4,YELLOW,RED));
	text.setStyleRange(getStyle(3,4,YELLOW,RED));
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(3,6,YELLOW,RED), styles[0]);
	text.setText("1234 1234 1234");
	text.setStyleRange(getStyle(5,4,YELLOW,RED));
	text.setStyleRange(getStyle(7,4,YELLOW,RED));
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(5,6,YELLOW,RED), styles[0]);
	text.setText("1234 1234 1234");
	text.setStyleRange(getStyle(5,4,YELLOW,RED));
	text.setStyleRange(getStyle(5,4,YELLOW,RED));
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(5,4,YELLOW,RED), styles[0]);
	text.setText("1234 1234 1234");
	text.setStyleRange(getStyle(5,4,YELLOW,RED));
	text.setStyleRange(getStyle(3,10,YELLOW,RED));
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(3,10,YELLOW,RED), styles[0]);


	text.setText("1234 1234 1234");
	text.setStyleRange(getStyle(5,4,YELLOW,RED));
	text.setStyleRange(getStyle(5,2,BLUE,CYAN));
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(5,2,BLUE,CYAN), styles[0]);
	assertEquals(getStyle(7,2,YELLOW,RED), styles[1]);
	text.setText("1234 1234 1234");
	text.setStyleRange(getStyle(5,4,YELLOW,RED));
	text.setStyleRange(getStyle(7,2,BLUE,CYAN));
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(5,2,YELLOW,RED), styles[0]);
	assertEquals(getStyle(7,2,BLUE,CYAN), styles[1]);
	text.setText("1234 1234 1234");
	text.setStyleRange(getStyle(5,4,YELLOW,RED));
	text.setStyleRange(getStyle(6,2,BLUE,CYAN));
	styles = text.getStyleRanges();
	assertEquals(3, styles.length);
	assertEquals(getStyle(5,1,YELLOW,RED), styles[0]);
	assertEquals(getStyle(6,2,BLUE,CYAN), styles[1]);
	assertEquals(getStyle(8,1,YELLOW,RED), styles[2]);
	text.setText("1234 1234 1234");
	text.setStyleRange(getStyle(5,4,YELLOW,RED));
	text.setStyleRange(getStyle(3,4,BLUE,CYAN));
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(3,4,BLUE,CYAN), styles[0]);
	assertEquals(getStyle(7,2,YELLOW,RED), styles[1]);
	text.setText("1234 1234 1234");
	text.setStyleRange(getStyle(5,4,YELLOW,RED));
	text.setStyleRange(getStyle(7,4,BLUE,CYAN));
	styles = text.getStyleRanges();
	assertEquals(2, styles.length);
	assertEquals(getStyle(5,2,YELLOW,RED), styles[0]);
	assertEquals(getStyle(7,4,BLUE,CYAN), styles[1]);
	text.setText("1234 1234 1234");
	text.setStyleRange(getStyle(5,4,YELLOW,RED));
	text.setStyleRange(getStyle(5,4,BLUE,CYAN));
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(5,4,BLUE,CYAN), styles[0]);
	text.setText("1234 1234 1234");
	text.setStyleRange(getStyle(5,4,YELLOW,RED));
	text.setStyleRange(getStyle(3,10,BLUE,CYAN));
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(3,10,BLUE,CYAN), styles[0]);


	// reset the environment
	text.dispose();
	text = new StyledText(shell, SWT.NULL);
	setWidget(text);

	//			 		"012345678901234567890123"
	String testString=	"1234 1234 1234 1234 1234";

	text.setText(testString);
	text.setStyleRange(getStyle(10,4,YELLOW,RED));
	text.replaceTextRange(12,2,"");
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(10,2,YELLOW,RED), styles[0]);
	text.setText(testString);
	text.setStyleRange(getStyle(10,4,YELLOW,RED));
	text.replaceTextRange(10,2,"");
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(10,2,YELLOW,RED), styles[0]);


	text.setText(testString);
	text.setStyleRange(getStyle(10,4,YELLOW,RED));
	text.replaceTextRange(12,4,"");
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(10,2,YELLOW,RED), styles[0]);
	text.setText(testString);
	text.setStyleRange(getStyle(10,4,YELLOW,RED));
	text.replaceTextRange(8,4,"");
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(8,2,YELLOW,RED), styles[0]);


	text.setText(testString);
	text.setStyleRange(getStyle(10,4,YELLOW,RED));
	text.replaceTextRange(8,6,"");
	styles = text.getStyleRanges();
	assertEquals(0, styles.length);
	text.setText(testString);
	text.setStyleRange(getStyle(10,4,YELLOW,RED));
	text.replaceTextRange(10,6,"");
	styles = text.getStyleRanges();
	assertEquals(0, styles.length);
	text.setText(testString);
	text.setStyleRange(getStyle(10,4,YELLOW,RED));
	text.replaceTextRange(8,12,"");
	styles = text.getStyleRanges();
	assertEquals(0, styles.length);

	//			 			"012345678901234567890123"
	//	String testString=	"1234 1234 1234 1234 1234";

	text.setText(testString);
	text.setStyleRange(getStyle(5,4,BLUE,CYAN));
	text.setStyleRange(getStyle(10,4,YELLOW,RED));
	text.replaceTextRange(5,7,"");
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(5,2,YELLOW,RED), styles[0]);
	text.setText(testString);
	text.setStyleRange(getStyle(5,4,BLUE,CYAN));
	text.setStyleRange(getStyle(10,4,YELLOW,RED));
	text.replaceTextRange(7,7,"");
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(5,2,BLUE,CYAN), styles[0]);


	text.setText(testString);
	text.setStyleRange(getStyle(5,4,BLUE,CYAN));
	text.setStyleRange(getStyle(10,4,YELLOW,RED));
	text.replaceTextRange(2,10,"");
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(2,2,YELLOW,RED), styles[0]);
	text.setText(testString);
	text.setStyleRange(getStyle(5,4,BLUE,CYAN));
	text.setStyleRange(getStyle(10,4,YELLOW,RED));
	text.replaceTextRange(7,9,"");
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(5,2,BLUE,CYAN), styles[0]);


	text.setText(testString);
	text.setStyleRange(getStyle(5,4,BLUE,CYAN));
	text.setStyleRange(getStyle(10,4,YELLOW,RED));
	text.replaceTextRange(5,9,"");
	styles = text.getStyleRanges();
	assertEquals(0, styles.length);
	text.setText(testString);
	text.setStyleRange(getStyle(5,4,BLUE,CYAN));
	text.setStyleRange(getStyle(10,4,YELLOW,RED));
	text.replaceTextRange(3,13,"");
	styles = text.getStyleRanges();
	assertEquals(0, styles.length);


	//			 			"012345678901234567890123"
	//	String testString=	"1234 1234 1234 1234 1234";

	text.setText(testString);
	text.setStyleRange(getStyle(5,4,BLUE,CYAN));
	text.setStyleRange(getStyle(10,4,YELLOW,RED));
	text.setStyleRange(getStyle(15,4,GREEN,PURPLE));
	text.replaceTextRange(7,12,"");
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(5,2,BLUE,CYAN), styles[0]);
	text.setText(testString);
	text.setStyleRange(getStyle(5,4,BLUE,CYAN));
	text.setStyleRange(getStyle(10,4,YELLOW,RED));
	text.setStyleRange(getStyle(15,4,GREEN,PURPLE));
	text.replaceTextRange(5,12,"");
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(5,2,GREEN,PURPLE), styles[0]);


	text.setText(testString);
	text.setStyleRange(getStyle(5,4,BLUE,CYAN));
	text.setStyleRange(getStyle(10,4,YELLOW,RED));
	text.setStyleRange(getStyle(15,4,GREEN,PURPLE));
	text.replaceTextRange(9,10,"");
	styles = text.getStyleRanges();
	assertEquals(1, styles.length);
	assertEquals(getStyle(5,4,BLUE,CYAN), styles[0]);


	// reset the environment
	text.dispose();
	text = new StyledText(shell, SWT.NULL);
	setWidget(text);

	StyleRange style1 = getStyle(0,0,null,null);


	StyleRange style2 = getStyle(0,0,RED,YELLOW);


	assertNotEquals(style2, style1);
	assertFalse(style1.similarTo(style2));


	assertNotEquals(style1, style2);


	assertFalse(style2.similarTo(style1));



	style1 = getStyle(0,10,RED,YELLOW);
	style2 = getStyle(11,5,RED,YELLOW);


	assertNotEquals(style2, style1);


	assertNotEquals(style1, style2);
	assertTrue(style1.similarTo(style2));


	assertTrue(style2.similarTo(style1));


}

@Test
public void test_setStyleRanges$Lorg_eclipse_swt_custom_StyleRange() {
	StyleRange[] ranges = new StyleRange[] {
		new StyleRange(0, 1, RED, null),
		new StyleRange(2, 1, RED, null)};

	text.setText("Line0\r\n");
	assertThrows(IllegalArgumentException.class, () -> text.setStyleRanges(null));

	text.setStyleRanges(ranges);
	StyleRange[] currentRanges = text.getStyleRanges();
	assertEquals(ranges.length, currentRanges.length);
	for (int i = 0; i < currentRanges.length; i++) {
		assertEquals(ranges[i], currentRanges[i]);
	}
	text.setStyleRanges(new StyleRange[] {});
	assertEquals(0, text.getStyleRanges().length);
}

@Test
public void test_setTabsI(){
	text.setTabs(1);
	assertEquals(1, text.getTabs());

	text.setTabs(8);
	assertEquals(8, text.getTabs());
	text.setText("Line\t1\r\n");
	text.setTabs(7);
	assertEquals(7, text.getTabs());
}

@Test
public void test_setTextLjava_lang_String(){

	text.setText("");
	assertEquals("", text.getText());
	text.setText("01234567890");
	assertEquals("01234567890", text.getText());

	assertThrows(IllegalArgumentException.class, () -> text.setText(null));

	assertEquals("01234567890", text.getText());
	text.setText("");
	assertEquals("", text.getText());
}

@Test
public void test_setTextRestoresLineHeight() {
	text.setText("line 1\nline 2");
	int defaultLineHeight = text.getLineHeight();

	// fallback fonts for these scripts are usually taller than the default font
	String fallbackText = "नमस्ते こんにちは ༀགྲ་ မြန်မာ สวัสดี";
	text.setText(fallbackText);
	text.getTextBounds(0, fallbackText.length() - 1);
	assumeTrue(text.getLineHeight() > defaultLineHeight, "fallback fonts do not increase the line height on this platform");

	text.setText("line 1\nline 2");
	assertEquals(defaultLineHeight, text.getLineHeight());

	text.setText(fallbackText);
	text.getTextBounds(0, fallbackText.length() - 1);
	assertTrue(text.getLineHeight() > defaultLineHeight);
}

@Test
public void test_setTextLimitI(){
	text.setTextLimit(10);
	assertEquals(10, text.getTextLimit());

	text.setTextLimit(-1);
	assertEquals(-1, text.getTextLimit());

	assertThrows(IllegalArgumentException.class, () -> text.setTextLimit(0));
}

@Test
public void test_setTopIndexI(){
	text.setTopIndex(-1);
	assertEquals(0 , text.getTopIndex());
	text.setTopIndex(1);
	assertEquals(0 , text.getTopIndex());

	text.setText("Line0\r\nLine0a\r\n");

	text.setTopIndex(-2);
	assertEquals(0, text.getTopIndex());
	text.setTopIndex(-1);
	assertEquals(0, text.getTopIndex());
	text.setTopIndex(1);
	assertEquals(1, text.getTopIndex());
	text.setTopIndex(2);
	assertEquals(2, text.getTopIndex());
	text.setTopIndex(0);
	assertEquals(0, text.getTopIndex());
	text.setTopIndex(3);
	assertEquals(2, text.getTopIndex());

	text.setText("");
	text.setTopIndex(2);
	assertEquals(0 , text.getTopIndex());
}

@Test
public void test_setTopPixelI(){
	int lineHeight = text.getLineHeight();

	text.setTopPixel(-1);
	assertEquals(0, text.getTopPixel());
	text.setTopPixel(1);
	assertEquals(0, text.getTopPixel());

	text.setText("Line0\r\n");

	text.setTopPixel(-2);
	assertEquals(0, text.getTopPixel());
	text.setTopPixel(-1);
	assertEquals(0, text.getTopPixel());
	text.setTopPixel(1);
	assertEquals(1, text.getTopPixel());
	text.setTopPixel(2 * lineHeight);
	assertEquals(2 * lineHeight, text.getTopPixel());
	text.setTopPixel(0);
	assertEquals(0, text.getTopPixel());
	text.setTopPixel(3 * lineHeight);
	assertEquals(2 * lineHeight, text.getTopPixel());

	text.setText("");
	text.setTopPixel(2 * lineHeight);
	assertEquals(0, text.getTopPixel());
}

@Test
public void test_verticalIndent_changeRelativeBounds() {
	String _5000lines = IntStream.range(1, 5001).mapToObj(Integer::toString).collect(Collectors.joining("\n"));
	text.setText(_5000lines);
	text.setSize(500, 200);
	text.invokeAction(ST.TEXT_END);
	text.setLineVerticalIndent(text.getContent().getLineCount() - 1, 10);
	text.invokeAction(ST.TEXT_START);
	assertEquals(0, text.getTopPixel());
}

/**
 * test fix for eclipse-platform/eclipse.platform.swt#2512
 */
@Test
public void test_verticalIndent_resetsCacheForAllLinesAssumingLowestLineHeight() throws Exception {
	text.dispose();
	text = new StyledText(shell, SWT.V_SCROLL);
	setWidget(text);
	shell.setVisible(true);
	var str = new StringBuilder();
	for (int i = 0; i < 200; i++) {
		str.append("line ").append(i).append("\n");
	}
	text.setText(str.toString());
	text.setSize(500, 200);

	var m = StyledText.class.getDeclaredMethod("getPartialBottomIndex");
	m.setAccessible(true);
	int bottomIndex = (int) m.invoke(text);

	text.setLineVerticalIndent(1, 5 * text.getLineHeight());
	while (Display.getDefault().readAndDispatch()) {
	}
	for (int i = 1; i >= 0; i--) {
		int lineNr = bottomIndex - i;
		text.setLineVerticalIndent(lineNr, 2 * text.getLineHeight());
	}
	for (int i = 1; i >= 0; i--) {
		int lineNr = bottomIndex - i;
		var field = StyledText.class.getDeclaredField("renderer");
		field.setAccessible(true);
		Object renderer = field.get(text);
		m = renderer.getClass().getDeclaredMethod("getLineSize", int.class);
		m.setAccessible(true);
		Object lineSize = m.invoke(renderer, lineNr);
		field = lineSize.getClass().getDeclaredField("height");
		field.setAccessible(true);
		int height = (int) field.get(lineSize);
		assertEquals(-1, height);
	}
}

@Test
public void test_verticalIndent_keepsCurrentCaretAndLinePosition() {
	text.dispose();
	text = new StyledText(shell, SWT.V_SCROLL);
	setWidget(text);
	String _50lines = IntStream.range(1, 50).mapToObj(Integer::toString).collect(Collectors.joining("\n"));
	text.setText(_50lines);
	text.setSize(500, 200);
	final int INDENT = 34;
	int line = 30;
	int offset = text.getOffsetAtLine(line);
	text.setSelection(offset);
	text.showSelection(); // move to somewhere in the middle of the widget
	// then pick some line in the middle to test all cases
	line = text.getLineIndex(text.getClientArea().height / 2);
	offset = text.getOffsetAtLine(line);
	text.setSelection(offset);
	int initialTopPixel = text.getTopPixel();
	Point caretLocation = text.getCaret().getLocation();
	Point offsetLocation = text.getLocationAtOffset(offset);
	ScrollBar scrollbar = text.getVerticalBar();
	int scrollMini = scrollbar.getMinimum();
	int scrollMaxi = scrollbar.getMaximum();
	int scrollOffset = scrollbar.getSelection();

	// on active line
	text.setLineVerticalIndent(line, INDENT);
	assertEquals(caretLocation, text.getCaret().getLocation());
	assertEquals(offsetLocation, text.getLocationAtOffset(offset));
	assertEquals(initialTopPixel + INDENT, text.getTopPixel());
	assertEquals(scrollMini, scrollbar.getMinimum());
	assertEquals(scrollMaxi + INDENT, scrollbar.getMaximum());
	assertEquals(scrollOffset + INDENT, scrollbar.getSelection());
	text.setLineVerticalIndent(line, 0);
	assertEquals(caretLocation, text.getCaret().getLocation());
	assertEquals(offsetLocation, text.getLocationAtOffset(offset));
	assertEquals(initialTopPixel, text.getTopPixel());
	assertEquals(scrollMini, scrollbar.getMinimum());
	assertEquals(scrollMaxi, scrollbar.getMaximum());
	assertEquals(scrollOffset, scrollbar.getSelection());

	// above visible area
	text.setLineVerticalIndent(0, INDENT);
	assertEquals(caretLocation, text.getCaret().getLocation());
	assertEquals(offsetLocation, text.getLocationAtOffset(offset));
	assertEquals(initialTopPixel + INDENT, text.getTopPixel());
	assertEquals(scrollMini, scrollbar.getMinimum());
	assertEquals(scrollMaxi + INDENT, scrollbar.getMaximum());
	assertEquals(scrollOffset + INDENT, scrollbar.getSelection());
	text.setLineVerticalIndent(0, 0);
	assertEquals(caretLocation, text.getCaret().getLocation());
	assertEquals(offsetLocation, text.getLocationAtOffset(offset));
	assertEquals(initialTopPixel, text.getTopPixel());
	assertEquals(scrollMini, scrollbar.getMinimum());
	assertEquals(scrollMaxi, scrollbar.getMaximum());
	assertEquals(scrollOffset, scrollbar.getSelection());

	//below visible area
	int nextInvisibleLine = text.getLineIndex(text.getClientArea().height - 1) + 1;
	text.setLineVerticalIndent(nextInvisibleLine, INDENT);
	assertEquals(caretLocation, text.getCaret().getLocation());
	assertEquals(offsetLocation, text.getLocationAtOffset(offset));
	assertEquals(initialTopPixel, text.getTopPixel());
	text.setLineVerticalIndent(nextInvisibleLine, 0);
	assertEquals(caretLocation, text.getCaret().getLocation());
	assertEquals(offsetLocation, text.getLocationAtOffset(offset));
	assertEquals(initialTopPixel, text.getTopPixel());

	// above active line, in visible area
	text.setLineVerticalIndent(line - 2, INDENT);
	assertEquals(caretLocation, text.getCaret().getLocation());
	assertEquals(offsetLocation, text.getLocationAtOffset(offset));
	assertEquals(initialTopPixel + INDENT, text.getTopPixel());
	text.setLineVerticalIndent(line - 2, 0);
	assertEquals(caretLocation, text.getCaret().getLocation());
	assertEquals(offsetLocation, text.getLocationAtOffset(offset));
	assertEquals(initialTopPixel, text.getTopPixel());

	// below active line, in visible area
	text.setLineVerticalIndent(line + 2, INDENT);
	assertEquals(caretLocation, text.getCaret().getLocation());
	assertEquals(offsetLocation, text.getLocationAtOffset(offset));
	assertEquals(initialTopPixel, text.getTopPixel());
	text.setLineVerticalIndent(line + 2, 0);
	assertEquals(caretLocation, text.getCaret().getLocation());
	assertEquals(offsetLocation, text.getLocationAtOffset(offset));
	assertEquals(initialTopPixel, text.getTopPixel());
}

@Test
public void test_notFixedLineHeightDoesntChangeLinePixelIfUnnecessary() {
	text.dispose();
	text = new StyledText(shell, SWT.V_SCROLL);
	setWidget(text);
	String _50lines = IntStream.range(1, 50).mapToObj(Integer::toString).collect(Collectors.joining("\n"));
	text.setText(_50lines);
	text.setSize(500, 200);
	int line = 30;
	int offset = text.getOffsetAtLine(line);
	text.setSelection(offset);
	text.showSelection();
	int firstLinePixel = text.getLinePixel(line);
	text.setWordWrap(true); // make non fixed line height
	assertEquals(firstLinePixel, text.getLinePixel(line));
	shell.setVisible(true);
	shell.forceActive();
	text.setVisible(true);
	assertTrue(text.setFocus());
	assertTrue(text.isFocusControl());
	text.replaceTextRange(0, 1, "X");
	assertEquals(0, text.getTopIndex());
	assertEquals(0, text.getLinePixel(0));
	assertEquals(0, text.getTopPixel());
}

@Test
public void test_notFixedLineHeightDoesntChangeLinePixelAfterScroll() {
	text.dispose();
	text = new StyledText(shell, SWT.V_SCROLL);
	setWidget(text);
	String _50lines = ("a".repeat(500) + "\n").repeat(50);
	text.setText(_50lines);
	text.setSize(500, 200);
	text.setTopPixel(20);
	text.setTopPixel(0);
	text.setWordWrap(true); // make non fixed line height
	assertEquals(0, text.getLinePixel(0));
}

@Test
public void test_setWordWrapZ(){
	String testString = "Line1\nLine2";

	text.setWordWrap(true);
	assertTrue(text.getWordWrap());
	text.setWordWrap(false);
	assertFalse(text.getWordWrap());
	text.setWordWrap(false);
	assertFalse(text.getWordWrap());
	text.setWordWrap(true);
	assertTrue(text.getWordWrap());

	text.setText(testString);
	assertEquals(testString, text.getText());
	assertEquals(2, text.getLineCount());
}

@Test
public void test_showSelection() {
	text.showSelection();
	text.setSelectionRange(0, 0);
	text.showSelection();
	text.setText("Line0\r\n");
	text.showSelection();
	text.setSelectionRange(5, 2);
	text.showSelection();
}

@Test
public void test_isTextSelected() {
	// Empty selection
	text.setText("Sample Text Selection");
	assertFalse(text.isTextSelected());

	// Set selection
	text.setSelection(0, text.getCharCount());
	assertTrue(text.isTextSelected());

	// Set block selection
	StringBuilder buffer = new StringBuilder();
	for (int i = 0; i < 500; i++) {
		buffer.append("Sample Test Selection" + System.lineSeparator());
	}
	text.setText(buffer.toString());
	text.setSize(100, 10000);
	text.setBlockSelection(true);
	text.setBlockSelectionBounds(0, 0, 100, 10000);
	assertTrue(text.isTextSelected());

	// Set block selection on new line
	text.setText(System.lineSeparator());
	text.setSize(100, 100);
	text.setBlockSelection(true);
	text.setBlockSelectionBounds(0, 0, 100, 100);
	assertTrue(text.isTextSelected());
}

@Test
public void test_clickUpdatesCaretPosition() {
	text.setText("1\n2\n3\n");

	Event event = new Event();
	event.button = 1;
	event.count = 1;
	event.x = 0;
	event.y = text.getLinePixel(1);
	text.notifyListeners(SWT.MouseDown, event);

	assertEquals(2, text.getCaretOffset());
}

@Test
public void test_caretSizeAndPositionVariableGlyphMetrics() {
	text.setText("abcd");
	text.setMargins(2, 0, 0, 0); // keep leftMargin as it affects behavior
	text.setLineSpacing(0);
	StyleRange range = new StyleRange(2, 1, null, null);
	range.metrics = new GlyphMetrics(100, 0, 10);
	text.setStyleRange(range);
	text.setCaretOffset(0);
	assertEquals(text.getLineHeight(), text.getCaret().getSize().y);
	// See https://github.com/eclipse-platform/eclipse.platform.swt/issues/294
	assumeFalse(SwtTestUtil.isLinux, "Test fails on Linux: expected:<87> but was:<174>");
	// +5: caret takes 5 more pixels
	assertEquals(text.getLineHeight(0) - text.getCaret().getSize().y, text.getCaret().getBounds().y);
	text.setCaretOffset(1);
	assertEquals(text.getLineHeight(), text.getCaret().getSize().y);
	assertEquals(text.getLineHeight(0) - text.getCaret().getSize().y, text.getCaret().getBounds().y);
	text.setCaretOffset(2);
	assertEquals(text.getLineHeight(0), text.getCaret().getSize().y);
	assertEquals(0, text.getCaret().getBounds().y);
	text.setCaretOffset(3);
	assertEquals(text.getLineHeight(), text.getCaret().getSize().y);
	assertEquals(text.getLineHeight(0) - text.getCaret().getSize().y, text.getCaret().getBounds().y);
	text.setCaretOffset(4);
	assertEquals(text.getLineHeight(), text.getCaret().getSize().y);
	assertEquals(text.getLineHeight(0) - text.getCaret().getSize().y, text.getCaret().getBounds().y);
	text.setCaretOffset(3);
	assertEquals(text.getLineHeight(), text.getCaret().getSize().y);
	assertEquals(text.getLineHeight(0) - text.getCaret().getSize().y, text.getCaret().getBounds().y);
	text.setCaretOffset(2);
	assertEquals(text.getLineHeight(0), text.getCaret().getSize().y);
	assertEquals(0, text.getCaret().getBounds().y);
	text.setCaretOffset(1);
	assertEquals(text.getLineHeight(), text.getCaret().getSize().y);
	assertEquals(text.getLineHeight(0) - text.getCaret().getSize().y, text.getCaret().getBounds().y);
	text.setCaretOffset(0);
	assertEquals(text.getLineHeight(), text.getCaret().getSize().y);
	assertEquals(text.getLineHeight(0) - text.getCaret().getSize().y, text.getCaret().getBounds().y);
}

@Test
public void test_doubleClickSelectsWord() {
	text.setText("Test1 Test2");

	Event event = new Event();
	event.button = 1;
	event.count = 2;
	event.x = 0;
	event.y = 0;
	text.notifyListeners(SWT.MouseDown, event);

	assertEquals("Test1", text.getSelectionText());
}

@Test
public void test_doubleClickWithRightMouseButtonDoesNotSelectWord() {
	text.setText("Test1 Test2");

	Event event = new Event();
	event.button = 3;
	event.count = 2;
	event.x = 0;
	event.y = 0;
	text.notifyListeners(SWT.MouseDown, event);

	assertEquals("", text.getSelectionText());
}

@Test
public void test_doubleClickAtStartOfWordSelectsNextWord() {
	text.setText("Hello world" + System.lineSeparator() + "Bye bye");
	Point onW = text.getLocationAtOffset(6);

	Event event = new Event();
	event.button = 1;
	event.count = 2;
	event.x = onW.x + 1;
	event.y = onW.y;
	text.notifyListeners(SWT.MouseDown, event);

	assertEquals("world", text.getSelectionText());
}

@Test
public void test_doubleClickAtEndOfWordSelectsCurrentWord() {
	text.setText("Hello world" + System.lineSeparator() + "Bye bye");
	Point onWs = text.getLocationAtOffset(5);

	Event event = new Event();
	event.button = 1;
	event.count = 2;
	event.x = onWs.x - 1;
	event.y = onWs.y;
	text.notifyListeners(SWT.MouseDown, event);

	assertEquals("Hello", text.getSelectionText());
}

@Test
public void test_doubleClickAtEndOfWordSelectsCurrentWord2() {
	// Same as above, but at line end
	text.setText("Hello world" + System.lineSeparator() + "Bye bye");
	Point onD = text.getLocationAtOffset(10);

	Event event = new Event();
	event.button = 1;
	event.count = 2;
	event.x = onD.x + 1;
	event.y = onD.y;
	text.notifyListeners(SWT.MouseDown, event);

	assertEquals("world", text.getSelectionText());
}

@Test
public void test_doubleClickBetweenWordsSelectsPrevWord() {
	text.setText("Hello world" + System.lineSeparator() + "Bye bye");
	Point onW = text.getLocationAtOffset(6);
	Point onWs = text.getLocationAtOffset(5);

	Event event = new Event();
	event.button = 1;
	event.count = 2;
	event.x = (onWs.x + onW.x) / 2; // Middle of the blank before 'w'
	event.y = onWs.y;
	text.notifyListeners(SWT.MouseDown, event);

	assertEquals("Hello", text.getSelectionText());
}

@Test
public void test_doubleClickJustBeforeNextWordSelectsPrevWord() {
	text.setText("Hello world" + System.lineSeparator() + "Bye bye");
	Point onW = text.getLocationAtOffset(6);

	Event event = new Event();
	event.button = 1;
	event.count = 2;
	event.x = onW.x;
	event.y = onW.y;
	text.notifyListeners(SWT.MouseDown, event);

	assertEquals("Hello", text.getSelectionText());
}

@Test
public void test_doubleClickBeyondEolSelectsLastWord() {
	text.setText("Hello world" + System.lineSeparator() + "Bye bye");
	text.setSize(1000, 1000);
	Point onD = text.getLocationAtOffset(10);

	Event event = new Event();
	event.button = 1;
	event.count = 2;
	event.x = Math.min(onD.x + 100, 999);
	event.y = onD.y;
	text.notifyListeners(SWT.MouseDown, event);

	assertEquals("world", text.getSelectionText());
}

@Test
public void test_doubleClickBeyondEndOfTextSelectsLastWord() {
	text.setText("Hello world" + System.lineSeparator() + "Bye bye");
	text.setSize(1000, 1000);
	Point onE = text.getLocationAtOffset(text.getOffsetAtLine(1) + 6);

	Event event = new Event();
	event.button = 1;
	event.count = 2;
	event.x = Math.min(onE.x + 100, 999);
	event.y = Math.min(onE.y + 100, 999);
	text.notifyListeners(SWT.MouseDown, event);

	assertEquals("bye", text.getSelectionText());
}

@Test
public void test_doubleClickAtStartOfWordLastLineNoEol() {
	text.setText("Hello world" + System.lineSeparator() + "Bye bye");
	text.setSize(1000, 1000);
	Point onB = text.getLocationAtOffset(text.getOffsetAtLine(1) + 4);

	Event event = new Event();
	event.button = 1;
	event.count = 2;
	event.x = onB.x + 1;
	event.y = onB.y;
	text.notifyListeners(SWT.MouseDown, event);

	assertEquals("bye", text.getSelectionText());
}

@Test
public void test_doubleClickAtEndOfWordLastLineNoEol() {
	text.setText("Hello world" + System.lineSeparator() + "Bye bye");
	text.setSize(1000, 1000);
	Point onB = text.getLocationAtOffset(text.getOffsetAtLine(1) + 6);

	Event event = new Event();
	event.button = 1;
	event.count = 2;
	event.x = onB.x + 1;
	event.y = onB.y;
	text.notifyListeners(SWT.MouseDown, event);

	assertEquals("bye", text.getSelectionText());
}

@Test
public void test_doubleClickDoesNotSelectIfDoubleClickIsDisabled() {
	text.setText("Test1 Test2");
	text.setDoubleClickEnabled(false);

	Event event = new Event();
	event.button = 1;
	event.count = 2;
	event.x = 0;
	event.y = 0;
	text.notifyListeners(SWT.MouseDown, event);

	assertEquals("", text.getSelectionText());
}

@Test
public void test_tripleClickSelectsSentance() {
	text.setText("Test1 Test2\nTest3 Test4");

	Event event = new Event();
	event.button = 1;
	event.count = 3;
	event.x = 0;
	event.y = 0;
	text.notifyListeners(SWT.MouseDown, event);

	assertEquals("Test1 Test2\n", text.getSelectionText());
}

@Test
public void test_tripleClickOnLastLineSelectsSentance() {
	text.setText("Test1 Test2\nTest3 Test4");

	Event event = new Event();
	event.button = 1;
	event.count = 3;
	event.x = 0;
	event.y = text.getLinePixel(1);
	text.notifyListeners(SWT.MouseDown, event);

	assertEquals("Test3 Test4", text.getSelectionText());
}

@Test
public void test_tripleClickDoesNotSelectIfDoubleClickIsDisabled() {
	text.setText("Test1 Test2\nTest3 Test4");
	text.setDoubleClickEnabled(false);

	Event event = new Event();
	event.button = 1;
	event.count = 3;
	event.x = 0;
	event.y = 0;
	text.notifyListeners(SWT.MouseDown, event);

	assertEquals("", text.getSelectionText());
}

@Test
public void test_paintLineBackgroundEvent() throws InterruptedException {
	shell.setVisible(true);
	text.setText("first\nsecond");
	text.setMargins(0, 0, 0, 0);
	text.setSize(200, 100);
	List<Event> events = new ArrayList<>();
	text.addListener(ST.PaintLineBackground, event -> {
		assertNotNull(event.gc);
		events.add(event);
	});
	text.redraw();
	SwtTestUtil.processEvents(1000, () -> events.size() >= 2);
	Event second = events.stream().filter(event -> event.index == 1).findFirst().orElseThrow();
	assertEquals(6, second.start);
	assertEquals("second", second.text);
	assertEquals(text.getLinePixel(1), second.y);
	assertEquals(text.getLineHeight(), second.height);
	assertEquals(text.getClientArea().width, second.width);
}

@Tag("gtk4-todo")
@Test
public void test_paintLineBackgroundIsDrawnUnderText() throws InterruptedException {
	assumeFalse(SwtTestUtil.isCocoa, "Bug 553090 prevents test to work on Mac");
	Color red = text.getDisplay().getSystemColor(SWT.COLOR_RED);
	shell.setVisible(true);
	text.setForeground(text.getDisplay().getSystemColor(SWT.COLOR_BLACK));
	text.setText("abc");
	text.setMargins(0, 0, 0, 0);
	text.pack();
	text.addListener(ST.PaintLineBackground, event -> {
		event.gc.setBackground(red);
		event.gc.fillRectangle(event.x, event.y, event.width, event.height);
	});
	text.redraw();
	SwtTestUtil.processEvents(1000, () -> hasPixel(text, red) && hasPixelOtherThan(red));
	assertTrue(hasPixel(text, red));
	assertTrue(hasPixelOtherThan(red), "The text must be drawn over what the listener painted.");
}

private boolean hasPixelOtherThan(Color color) {
	Point size = text.getSize();
	Rectangle area = text.getClientArea();
	Image image = new Image(text.getDisplay(), size.x, size.y);
	GC gc = new GC(text);
	try {
		gc.copyArea(image, 0, 0);
		return SwtTestUtil.hasPixelNotMatching(image, color, area);
	} finally {
		gc.dispose();
		image.dispose();
	}
}

@Test
public void test_blockSelectionPageDownAndUp() {
	StringBuilder content = new StringBuilder();
	for (int i = 0; i < 100; i++) {
		content.append("line").append(i).append("\n");
	}
	text.setText(content.toString());
	text.setSize(200, text.getLineHeight() * 10);
	text.setBlockSelection(true);
	text.setCaretOffset(0);
	int pageLines = text.getClientArea().height / text.getLineHeight();

	text.invokeAction(ST.SELECT_COLUMN_NEXT);
	text.invokeAction(ST.SELECT_PAGE_DOWN);
	assertEquals(pageLines, text.getLineAtOffset(text.getCaretOffset()));
	assertEquals(pageLines, text.getTopIndex());
	int[] ranges = text.getSelectionRanges();
	assertEquals(pageLines + 1, ranges.length / 2);
	assertEquals(0, ranges[0]);
	for (int i = 1; i < ranges.length; i += 2) {
		assertEquals(1, ranges[i]);
	}

	text.invokeAction(ST.SELECT_PAGE_DOWN);
	assertEquals(2 * pageLines, text.getLineAtOffset(text.getCaretOffset()));

	text.invokeAction(ST.SELECT_PAGE_UP);
	text.invokeAction(ST.SELECT_PAGE_UP);
	assertEquals(0, text.getLineAtOffset(text.getCaretOffset()));
	assertEquals(0, text.getTopIndex());
}

@Test
public void test_blockSelectionPageUpReversesPageDownWithVariableLineHeights() {
	StringBuilder content = new StringBuilder();
	for (int i = 0; i < 20; i++) {
		content.append("line").append(i).append("\n");
	}
	text.setText(content.toString());
	int lineHeight = text.getLineHeight();
	text.setLineVerticalIndent(1, 9 * lineHeight);
	text.setSize(200, 5 * lineHeight);
	text.setBlockSelection(true);
	text.setCaretOffset(0);

	text.invokeAction(ST.SELECT_PAGE_DOWN);
	assertEquals(1, text.getLineAtOffset(text.getCaretOffset()));
	// the tall line is taller than a page, so it can only be left from its edge in the direction of paging
	text.invokeAction(ST.SELECT_PAGE_DOWN);
	assertEquals(6, text.getLineAtOffset(text.getCaretOffset()));
	text.invokeAction(ST.SELECT_PAGE_UP);
	assertEquals(1, text.getLineAtOffset(text.getCaretOffset()));
	text.invokeAction(ST.SELECT_PAGE_UP);
	assertEquals(0, text.getLineAtOffset(text.getCaretOffset()));
	assertEquals(0, text.getTopPixel());
}

@Test
public void test_blockSelectionPageDownKeepsTallTargetLineVisible() {
	StringBuilder content = new StringBuilder();
	for (int i = 0; i < 20; i++) {
		content.append("line").append(i).append("\n");
	}
	text.setText(content.toString());
	int lineHeight = text.getLineHeight();
	text.setLineVerticalIndent(9, 3 * lineHeight);
	text.setSize(200, 5 * lineHeight);
	text.setBlockSelection(true);
	text.setCaretOffset(text.getOffsetAtLine(4));

	text.invokeAction(ST.SELECT_PAGE_DOWN);
	assertEquals(9, text.getLineAtOffset(text.getCaretOffset()));
	int caretY = text.getLocationAtOffset(text.getCaretOffset()).y;
	assertTrue(caretY >= 0 && caretY + lineHeight <= text.getClientArea().height, "Caret not visible at y=" + caretY);
}

@Test
public void test_blockSelectionPageUpKeepsTallTargetLineVisible() {
	StringBuilder content = new StringBuilder();
	for (int i = 0; i < 20; i++) {
		content.append("line").append(i).append("\n");
	}
	text.setText(content.toString());
	int lineHeight = text.getLineHeight();
	text.setLineVerticalIndent(0, 9 * lineHeight);
	text.setSize(200, 5 * lineHeight);
	text.setBlockSelection(true);
	text.setCaretOffset(text.getOffsetAtLine(3));
	text.setTopPixel(text.getLinePixel(3) + text.getTopPixel());

	text.invokeAction(ST.SELECT_PAGE_UP);
	text.invokeAction(ST.SELECT_PAGE_UP);
	assertEquals(0, text.getLineAtOffset(text.getCaretOffset()));
	int caretY = text.getLocationAtOffset(text.getCaretOffset()).y;
	assertTrue(caretY >= 0 && caretY + lineHeight <= text.getClientArea().height, "Caret not visible at y=" + caretY);
}

@Test
public void test_blockSelectionPageDownKeepsTallStyledCaretVisible() {
	StringBuilder content = new StringBuilder();
	for (int i = 0; i < 20; i++) {
		content.append("line").append(i).append("\n");
	}
	text.setText(content.toString());
	int lineHeight = text.getLineHeight();
	StyleRange tall = new StyleRange();
	tall.start = text.getOffsetAtLine(7);
	tall.length = 1;
	tall.metrics = new GlyphMetrics(3 * lineHeight, 0, 10);
	text.setStyleRange(tall);
	text.setSize(200, 5 * lineHeight);
	text.setBlockSelection(true);
	text.setCaretOffset(text.getOffsetAtLine(4));

	text.invokeAction(ST.SELECT_PAGE_DOWN);

	assertEquals(7, text.getLineAtOffset(text.getCaretOffset()));
	Rectangle caret = text.getCaret().getBounds();
	assertTrue(caret.y >= 0 && caret.y + caret.height <= text.getClientArea().height, "Caret " + caret + " is clipped.");
}

@Test
public void test_blockSelectionPageMatchesPlainPageWithPartialLineInViewport() {
	StringBuilder content = new StringBuilder();
	for (int i = 0; i < 100; i++) {
		content.append("line").append(i).append("\n");
	}
	text.setText(content.toString());
	int lineHeight = text.getLineHeight();
	text.setSize(200, 10 * lineHeight + lineHeight / 2);
	int pageLines = text.getClientArea().height / lineHeight;
	text.setCaretOffset(text.getOffsetAtLine(20));
	text.invokeAction(ST.PAGE_DOWN);
	int plainLine = text.getLineAtOffset(text.getCaretOffset());
	assertEquals(20 + pageLines, plainLine);

	text.setBlockSelection(true);
	text.setCaretOffset(text.getOffsetAtLine(20));
	text.invokeAction(ST.SELECT_PAGE_DOWN);
	assertEquals(plainLine, text.getLineAtOffset(text.getCaretOffset()));
	text.invokeAction(ST.SELECT_PAGE_UP);
	assertEquals(20, text.getLineAtOffset(text.getCaretOffset()));
}

@Test
public void test_blockSelectionPageDownStopsAtDocumentEndWithMargins() {
	StringBuilder content = new StringBuilder();
	for (int i = 0; i < 100; i++) {
		content.append("line").append(i).append("\n");
	}
	text.setText(content.toString());
	text.setSize(200, text.getLineHeight() * 10);
	text.setMargins(0, 10, 0, 10);
	text.setBlockSelection(true);
	text.setCaretOffset(text.getOffsetAtLine(95));
	text.setTopPixel(Integer.MAX_VALUE);
	int maxTopPixel = text.getTopPixel();
	text.setTopPixel(maxTopPixel - 3 * text.getLineHeight());

	text.invokeAction(ST.SELECT_PAGE_DOWN);
	assertEquals(maxTopPixel, text.getTopPixel());
	assertEquals(text.getLineCount() - 1, text.getLineAtOffset(text.getCaretOffset()));
}

@Test
public void test_blockSelectionPageUpAndDownDoNotScrollPastDocument() {
	StringBuilder content = new StringBuilder();
	for (int i = 0; i < 100; i++) {
		content.append("line").append(i).append("\n");
	}
	text.setText(content.toString());
	text.setSize(200, text.getLineHeight() * 10);
	text.setBlockSelection(true);
	text.setCaretOffset(text.getOffsetAtLine(3));
	text.invokeAction(ST.SELECT_PAGE_UP);
	assertEquals(0, text.getTopPixel());
	assertEquals(0, text.getLineAtOffset(text.getCaretOffset()));

	text.setCaretOffset(text.getOffsetAtLine(95));
	text.invokeAction(ST.SELECT_PAGE_DOWN);
	int maxTopPixel = text.getLineCount() * text.getLineHeight() - text.getClientArea().height;
	assertEquals(maxTopPixel, text.getTopPixel());
	assertEquals(text.getLineCount() - 1, text.getLineAtOffset(text.getCaretOffset()));
}

@Test
public void test_wordSelectionDragDoesNotScrollBack() {
	shell.setVisible(true);
	String longLine = "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua.";
	text.setText(longLine + "\nUt enim.");
	text.setSize(200, 100);
	SwtTestUtil.processEvents();
	int y = text.getLinePixel(0) + text.getLineHeight() / 2;
	for (int count = 1; count <= 2; count++) {
		Event down = new Event();
		down.x = 2;
		down.y = y;
		down.button = 1;
		down.count = count;
		text.notifyListeners(SWT.MouseDown, down);
		if (count == 1) {
			text.notifyListeners(SWT.MouseUp, down);
		}
	}

	int scrolled = 0;
	Event move = new Event();
	move.x = text.getClientArea().width - 2;
	move.y = y;
	for (int i = 0; i < 40; i++) {
		text.notifyListeners(SWT.MouseMove, move);
		SwtTestUtil.processEvents();
		int horizontalPixel = text.getHorizontalPixel();
		assertTrue(horizontalPixel >= scrolled, "Scrolled back from " + scrolled + " to " + horizontalPixel);
		scrolled = horizontalPixel;
		assertEquals(0, text.getLineAtOffset(text.getCaretOffset()), "The caret left the line under the mouse.");
	}
	text.notifyListeners(SWT.MouseUp, move);
	assertEquals(longLine.length(), text.getCaretOffset());
}

@Test
public void test_lineSeparatorBreaksLineIntoRows() {
	assertSeparatorBreaksLineIntoRows('\u2028');
}

@Test
public void test_paragraphSeparatorBreaksLineIntoRows() {
	assertSeparatorBreaksLineIntoRows('\u2029');
}

@Test
public void test_textWithoutSeparatorsAfterSeparatorsHasSingleRows() {
	text.setText("a b");
	text.setText("abcd");
	text.setCaretOffset(0);
	text.invokeAction(ST.WINDOW_END);
	assertEquals(4, text.getCaretOffset(), "Text without separators must not keep the rows of earlier text.");
}

@Test
public void test_insertedSeparatorBreaksLineIntoRows() {
	text.setSize(400, 200);
	text.setText("foobar\nnext");
	text.replaceTextRange(3, 0, " ");
	assertTrue(text.getLinePixel(1) > text.getLineHeight(), "The next line must follow both rows.");
}

@Test
public void test_lineEndMovesEachCaretOnItsOwnRow() {
	text.setText("foo bar");
	text.setSelectionRanges(new int[] {0, 0, 4, 0});
	text.invokeAction(ST.LINE_END);
	assertArrayEquals(new int[] {3, 0, 7, 0}, text.getSelectionRanges());
}

@Test
public void test_lineSeparatorSegmentBreaksLineIntoRows() {
	text.setSize(400, 200);
	text.addBidiSegmentListener(event -> {
		if (event.lineText.length() > 3) {
			event.segments = new int[] { 3 };
			event.segmentsChars = new char[] { '\u2028' };
		}
	});
	text.setText("foobar\nnext");

	assertTrue(text.getLinePixel(1) > text.getLineHeight(), "The next line must follow both rows.");
}

@Test
public void test_selectionEndingAfterSeparatorIsScrolledIntoView() {
	text.addBidiSegmentListener(_ -> {});
	text.setSize(400, text.getLineHeight());
	text.setText("foo\u2028bar");
	text.setSelection(0, 4);

	Rectangle caret = text.getCaret().getBounds();
	assertTrue(caret.y >= 0 && caret.y + caret.height <= text.getClientArea().height, "The caret at the start of the second row must be scrolled into view.");
}

private void assertSeparatorBreaksLineIntoRows(char separator) {
	text.setSize(400, 200);
	String line = "foo" + separator + "bar";
	text.setText("x\n".repeat(100) + line + "\nnext");
	assertTrue(text.getLinePixel(101) - text.getLinePixel(100) > text.getLineHeight(), "A line below the visible area must have both rows.");

	text.setText(line + "\nnext");

	assertEquals(2, text.getLineCount());
	assertEquals(line, text.getLine(0));
	Point rowStart = text.getLocationAtOffset(4);
	assertEquals(0, rowStart.x, "The text after a separator must start a row.");
	assertTrue(rowStart.y > text.getLocationAtOffset(0).y, "The text after a separator must be drawn below it.");
	assertTrue(text.getLinePixel(1) > rowStart.y, "The next line must follow both rows.");
	text.setSelection(0, 4);
	assertEquals(rowStart, text.getCaret().getLocation(), "A selection ending after a separator must end at the start of the next row.");

	text.setCaretOffset(0);
	text.invokeAction(ST.LINE_DOWN);
	assertEquals(4, text.getCaretOffset());
	text.invokeAction(ST.LINE_DOWN);
	assertEquals(8, text.getCaretOffset());
	text.invokeAction(ST.LINE_UP);
	assertEquals(4, text.getCaretOffset());

	text.setCaretOffset(1);
	text.invokeAction(ST.LINE_END);
	assertEquals(3, text.getCaretOffset(), "End must stay on the row of the caret.");
	text.setCaretOffset(5);
	text.invokeAction(ST.LINE_END);
	assertEquals(7, text.getCaretOffset());

	text.setText("x".repeat(200) + "\n" + line);
	text.setCaretOffset(0);
	text.invokeAction(ST.LINE_END);
	Rectangle endCaret = text.getCaret().getBounds();
	assertTrue(endCaret.x + endCaret.width <= text.getClientArea().width, "The caret at the end of a long line must be scrolled into view.");
	text.setText("x".repeat(200) + separator + "bar");
	text.setCaretOffset(0);
	text.invokeAction(ST.LINE_END);
	endCaret = text.getCaret().getBounds();
	assertTrue(endCaret.x + endCaret.width <= text.getClientArea().width, "The caret at the end of a long row must be scrolled into view.");

	TextLayout layout = new TextLayout(text.getDisplay());
	layout.setText("foo" + separator);
	boolean endsWithEmptyRow = layout.getLineCount() == 2;
	layout.dispose();
	// not every platform's layout adds an empty row after a trailing separator
	if (endsWithEmptyRow) {
		text.setText("foo" + separator + "\nnext");
		text.setLineVerticalIndent(0, 2 * text.getLineHeight());
		Point lineEnd = text.getLocationAtOffset(4);
		assertEquals(0, lineEnd.x, "The end of the line must be on its empty last row.");
		assertTrue(lineEnd.y > text.getLocationAtOffset(0).y, "The end of the line must be on its empty last row.");

		text.setText("a\nb\nc\nfoo" + separator);
		text.setSize(400, 3 * text.getLineHeight());
		text.invokeAction(ST.TEXT_END);
		Rectangle caret = text.getCaret().getBounds();
		assertTrue(caret.y >= 0 && caret.y + caret.height <= text.getClientArea().height, "The caret on the empty last row must be scrolled into view.");
	}
}

@Test
public void test_isTextSelectedInBlockSelection() {
	text.setText(blockSelectionTestText());
	text.setSize(1000, 1000);
	text.setBlockSelection(true);
	Point lowerRight = text.getLocationAtOffset(blockSelectionTestTextOneLine().length() * 2 + 6);
	text.setBlockSelectionBounds(0, 0, lowerRight.x, lowerRight.y + 1);
	assertTrue(text.isTextSelected());
	assertEquals("Sample" + System.lineSeparator() + "Sample" + System.lineSeparator()
			+ "Sample", text.getSelectionText());
}

@Test
public void test_isTextSelectedInBlockSelectionForLingleEmptyLine() {
	text.setText(System.lineSeparator());
	text.setSize(100, 100);
	text.setBlockSelection(true);
	text.setBlockSelectionBounds(0, 0, 100, 100);
	assertTrue(text.isTextSelected());
}

@Test
public void test_selectionIsClearedOnCaretMoveWhenInBlockSelection() {
	text.setText("Test" + System.lineSeparator());
	text.setSize(100, 100);
	text.setBlockSelection(true);
	text.setBlockSelectionBounds(0, 0, 100, 100);
	assertTrue(text.isTextSelected());

	text.setCaretOffset(1);
	assertFalse(text.isTextSelected());
}

@Test
public void test_setBlockSelectionBounds_updatesNormalSelectionIfNotInBlockMode() {
	text.setText(blockSelectionTestText());
	text.setSize(1000, 1000);
	text.setBlockSelection(false);
	Point lowerRight = text.getLocationAtOffset(blockSelectionTestTextOneLine().length() * 2 + 6);
	text.setBlockSelectionBounds(0, 0, lowerRight.x, lowerRight.y + 1);
	assertTrue(text.isTextSelected());
	assertEquals(blockSelectionTestTextOneLine() + blockSelectionTestTextOneLine() + "Sample", text.getSelectionText());
}

@Test
public void test_selectionIsMaintainedOnDisableOfBlockSelection() {
	text.setText("Test" + System.lineSeparator());
	text.setSize(100, 100);
	text.setBlockSelection(true);
	text.setBlockSelectionBounds(0, 0, 100, 100);
	assertTrue(text.isTextSelected());

	text.setBlockSelection(false);
	assertTrue(text.isTextSelected());
}

@Test
public void test_selectAllInBlockSelectionMode() {
	text.setText("Test" + System.lineSeparator());
	text.setSize(100, 100);
	text.setBlockSelection(true);
	text.selectAll();
	assertTrue(text.isTextSelected());
	assertEquals("Test" + System.lineSeparator(), text.getSelectionText());
}

@Tag("clipboard")
@Test
public void test_cutTextInBlockSelection() {
	text.setText(blockSelectionTestText());
	text.setSize(1000, 1000);
	text.setBlockSelection(true);
	Point lowerRight = text.getLocationAtOffset(blockSelectionTestTextOneLine().length() * 2 + 6);
	text.setBlockSelectionBounds(0, 0, lowerRight.x, lowerRight.y + 1);
	text.cut();

	assertTrue(text.getText()
	.startsWith(" Test Selection" + System.lineSeparator()
			+ " Test Selection" + System.lineSeparator()
			+ " Test Selection" + System.lineSeparator()
			+ "Sample Test Selection" + System.lineSeparator()));
}

@Tag("clipboard")
@Test
public void test_pasteInsertsTextInBlockSelectionAsBlock() {
	text.setText(blockSelectionTestText());
	text.setSize(1000, 1000);
	text.setBlockSelection(true);
	Point lowerRight = text.getLocationAtOffset(blockSelectionTestTextOneLine().length() * 2 + 6);
	text.setBlockSelectionBounds(0, 0, lowerRight.x, lowerRight.y + 1);
	text.copy();

	text.setCaretOffset(0);
	text.paste();

	assertTrue(text.getText()
	.startsWith("Sample" + blockSelectionTestTextOneLine()
			+ "Sample" + blockSelectionTestTextOneLine()
			+ "Sample" + blockSelectionTestTextOneLine()
			+ blockSelectionTestTextOneLine()));
}

@Tag("clipboard")
@Test
public void test_cutAndPasteInBlockSelection() {
	text.setText(blockSelectionTestText());
	text.setSize(1000, 1000);
	text.setBlockSelection(true);
	Point lowerRight = text.getLocationAtOffset(blockSelectionTestTextOneLine().length() * 2 + 6);
	text.setBlockSelectionBounds(0, 0, lowerRight.x, lowerRight.y + 1);
	text.cut();
	text.paste();

	assertTrue(text.getText()
	.startsWith(blockSelectionTestTextOneLine()
			+ blockSelectionTestTextOneLine()
			+ blockSelectionTestTextOneLine()
			+ blockSelectionTestTextOneLine()));
}

@Test
public void test_tripleClickInBlockSelectionSelectsLine() {
	text.setText("  Sample Test Selection  " + System.lineSeparator() + "  Sample Test Selection  "
			+ System.lineSeparator());
	text.setSize(1000, 1000);
	text.setBlockSelection(true);
	Point lowerRight = text.getLocationAtOffset(3);

	Event event = new Event();
	event.button = 1;
	event.count = 3;
	event.x = lowerRight.x;
	event.y = lowerRight.y;
	text.notifyListeners(SWT.MouseDown, event);

	assertEquals("  Sample Test Selection  ", text.getSelectionText());
}

@Test
public void test_getSelectionRangesInBlockSelection() {
	text.setText(blockSelectionTestText());
	text.setSize(1000, 1000);
	text.setBlockSelection(true);
	Point lowerRight = text.getLocationAtOffset(blockSelectionTestTextOneLine().length() * 2 + 6);
	text.setBlockSelectionBounds(0, 0, lowerRight.x, lowerRight.y + 1);
	assertArrayEquals(new int[] { 0, 6, 21 + System.lineSeparator().length(), 6,
			42 + System.lineSeparator().length() * 2, 6 }, text.getSelectionRanges());
}

@Test
public void test_getSelectionCountInBlockSelection() {
	text.setText(blockSelectionTestText());
	text.setSize(1000, 1000);
	text.setBlockSelection(true);
	Point lowerRight = text
			.getLocationAtOffset(blockSelectionTestTextOneLine().length() * 2 + 6);
	text.setBlockSelectionBounds(0, 0, lowerRight.x, lowerRight.y + 1);
	assertEquals(18 + System.lineSeparator().length() * 2, text.getSelectionCount());
}

@Test
public void test_getBlockSelectionlundsInBlockSelection() {
	text.setText(blockSelectionTestText());
	text.setSize(1000, 1000);
	text.setBlockSelection(true);
	Point lowerRight = text
			.getLocationAtOffset(blockSelectionTestTextOneLine().length() * 2 + 6);
	text.setBlockSelectionBounds(0, 0, lowerRight.x, lowerRight.y);
	assertEquals(new Rectangle(0, 0, lowerRight.x, lowerRight.y), text.getBlockSelectionBounds());
}

@Test
public void test_insertInBlockSelection() {
	text.setText(blockSelectionTestText());
	text.setSize(1000, 1000);
	text.setBlockSelection(true);

	text.setSelection(6, 6 + blockSelectionTestTextOneLine().length());
	text.insert("Foo" + System.lineSeparator() + "Foo" + System.lineSeparator());

	assertTrue(text.getText()
	.startsWith("SampleFoo Test Selection" + System.lineSeparator()
			+ "SampleFoo Test Selection" + System.lineSeparator() + "Sample Test Selection"
			+ System.lineSeparator()));
}

@Tag("gtk4-todo")
@Test
public void test_setStyleRanges_render() throws InterruptedException {
	assumeFalse(SwtTestUtil.isCocoa, "Bug 553090 prevents test to work on Mac");
	shell.setVisible(true);
	text.setText("abc");
	text.setMargins(0, 0, 0, 0);
	text.pack();
	SwtTestUtil.processEvents(1000, () -> hasPixel(text, text.getBackground()) && !hasPixel(text, text.getDisplay().getSystemColor(SWT.COLOR_RED)));
	assertTrue(hasPixel(text, text.getBackground()));
	assertFalse(hasPixel(text, text.getDisplay().getSystemColor(SWT.COLOR_RED)));
	text.setStyleRanges(new StyleRange[] {
			new StyleRange(0, 1, null, text.getDisplay().getSystemColor(SWT.COLOR_RED)),
			new StyleRange(2, 1, null, text.getDisplay().getSystemColor(SWT.COLOR_RED)),
	});
	SwtTestUtil.processEvents(100, () ->
		hasPixel(text, text.getBackground()) &&
		hasPixel(text, text.getDisplay().getSystemColor(SWT.COLOR_RED)));
	assertTrue(hasPixel(text, text.getBackground()));
	assertTrue(hasPixel(text, text.getDisplay().getSystemColor(SWT.COLOR_RED)));
	text.replaceStyleRanges(0, 3, new StyleRange[] {
			new StyleRange(0, 3, null, text.getDisplay().getSystemColor(SWT.COLOR_RED)),
	});
	SwtTestUtil.processEvents(1000, () -> !hasPixel(text, text.getBackground()) && hasPixel(text, text.getDisplay().getSystemColor(SWT.COLOR_RED)));
	assertFalse(hasPixel(text, text.getBackground()));
	assertTrue(hasPixel(text, text.getDisplay().getSystemColor(SWT.COLOR_RED)));
}

/**
 * Test LineStyleListener which provides styles but no ranges.
 */
@Tag("gtk4-todo")
@Test
public void test_lineStyleListener_styles_render() throws InterruptedException {
	assumeFalse(SwtTestUtil.isCocoa, "Bug 536588 prevents test to work on Mac");
	final ArrayList<StyleRange> styles = new ArrayList<>();
	styles.add(getStyle(0, 2, null, GREEN));
	styles.add(getStyle(4, 1, null, GREEN));
	styles.add(getStyle(7, 7, null, GREEN));
	styles.add(getStyle(17, 13, null, GREEN));
	final LineStyleListener listener = (LineStyleEvent event) -> {
		event.styles = styles.toArray(new StyleRange[0]);
	};
	testLineStyleListener("0123456789\n123456789\n123456789", listener, () -> hasPixel(text, GREEN));

	// Bug 549110: test styling from LineStyleListener which include tab character with metrics
	final StyleRange tabStyle = new StyleRange();
	tabStyle.start = 15;
	tabStyle.length = 1;
	tabStyle.metrics = new GlyphMetrics(0, 0, 100);
	styles.add(tabStyle);
	testLineStyleListener("0123456789\n1234\t6789\n123456789", listener, () -> hasPixel(text, GREEN));
}

/**
 * Test LineStyleListener which provides styles and ranges.
 */
@Tag("gtk4-todo")
@Test
public void test_lineStyleListener_stylesAndRanges_render() throws InterruptedException {
	assumeFalse(SwtTestUtil.isCocoa, "Bug 536588 prevents test to work on Mac");
	LineStyleListener listener = (LineStyleEvent event) -> {
		final StyleRange style = getStyle(0, 0, null, GREEN);
		event.styles =  new StyleRange[] { style, style, style, style };
		event.ranges = new int[] {0,2, 4,1, 7,7, 17,13};
	};
	testLineStyleListener("0123456789\n123456789\n123456789", listener, () -> hasPixel(text, GREEN));

	// Bug 549110: test styling from LineStyleListener which include tab character with metrics
	listener = (LineStyleEvent event) -> {
		final StyleRange style = getStyle(0, 0, null, GREEN);
		final StyleRange tabStyle = new StyleRange();
		tabStyle.start = 15;
		tabStyle.length = 1;
		tabStyle.metrics = new GlyphMetrics(0, 0, 100);
		event.styles =  new StyleRange[] { style, style, style, tabStyle, style };
		event.ranges = new int[] {0,2, 4,1, 7,7, 15,1, 17,13};
	};
	testLineStyleListener("0123456789\n1234\t6789\n123456789", listener, () -> hasPixel(text, GREEN));
}

/**
 * Test LineStyleListener which provides invalid styles with invalid start or length.
 */
@Tag("gtk4-todo")
@Test
public void test_lineStyleListener_invalidStyles_render() throws InterruptedException {
	assumeFalse(SwtTestUtil.isCocoa, "Bug 536588 prevents test to work on Mac");
	LineStyleListener listener = (LineStyleEvent event) -> {
		event.styles = new StyleRange[] {
			getStyle(-10, 4, null, GREEN),
			getStyle(-5, 10, null, GREEN),
			getStyle(12, 10, null, GREEN),
			getStyle(40, 8, null, GREEN),
		};
	};
	testLineStyleListener("0123456789\n123456789", listener, () -> hasPixel(text, GREEN));

	// Bug 549110: test styling from LineStyleListener which include tab character with metrics
	final StyleRange tabStyle = new StyleRange();
	listener = (LineStyleEvent event) -> {
		event.styles = new StyleRange[] { tabStyle };
	};
	// The following tests do not need a condition to wait and test since they should trigger/test
	// for exceptions and the getTextBounds fail due to bug 547532.
	tabStyle.start = 0; tabStyle.length = 1; tabStyle.metrics = new GlyphMetrics(0, 0, 25);
	testLineStyleListener("\t", listener, () -> true /*text.getTextBounds(0, 0).width == 25*/);
	tabStyle.start = -2; tabStyle.length = 3; tabStyle.metrics = new GlyphMetrics(0, 0, 40);
	testLineStyleListener("\t", listener, () -> true /*text.getTextBounds(0, 0).width == 40*/);
	tabStyle.start = 0; tabStyle.length = 3; tabStyle.metrics = new GlyphMetrics(0, 0, 70);
	testLineStyleListener("\t", listener, () -> true /*text.getTextBounds(0, 0).width == 70*/);
	tabStyle.start = -2; tabStyle.length = 10; tabStyle.metrics = new GlyphMetrics(0, 0, 100);
	testLineStyleListener("\t", listener, () -> true /*text.getTextBounds(0, 0).width == 100*/);
}

private void testLineStyleListener(String content, LineStyleListener listener, BooleanSupplier evaluation) throws InterruptedException {
	try {
		text.setText("");
		text.addLineStyleListener(listener);
		shell.setVisible(true);
		text.setText(content);
		text.setMargins(0, 0, 0, 0);
		text.pack();
		SwtTestUtil.processEvents(1000, evaluation);
		assertTrue(evaluation.getAsBoolean());
	} finally {
		text.removeLineStyleListener(listener);
	}
}

@Test
public void test_variableToFixedLineHeight() throws InterruptedException {
	GridData layoutData = new GridData(SWT.FILL, SWT.FILL,true, true);
	text.setLayoutData(layoutData);
	shell.setVisible(true);
	text.setText("\nabc\n\nd");
	text.setMargins(0, 0, 0, 0);
	text.setSize(100, 100);
	SwtTestUtil.processEvents(1000, null);
	StyleRange range = new StyleRange();
	range.start = 1;
	range.length = 1;
	Color colorForVariableHeight = text.getDisplay().getSystemColor(SWT.COLOR_RED);
	range.background = colorForVariableHeight;
	range.metrics = new GlyphMetrics(40, 0, 10);
	text.setStyleRange(range);
	// move to variable height and paint with red to check later whether
	// redraw was done properly
	SwtTestUtil.processEvents(100, null);
	range = new StyleRange();
	range.start = 1;
	range.length = 1;
	range.fontStyle = SWT.BOLD;
	range.metrics = null;
	text.replaceStyleRanges(0, text.getCharCount(), new StyleRange[] {range});
	// changing to fixed line height here should redraw widget until
	// the bottom and clear the area (no more red)
	SwtTestUtil.processEvents(3000, () -> !hasPixel(text, colorForVariableHeight));
	assertFalse(hasPixel(text, colorForVariableHeight));
}

private String blockSelectionTestText() {
	StringBuilder buffer = new StringBuilder();
	for (int i = 0; i < 20; i++) {
		buffer.append(blockSelectionTestTextOneLine());
	}
	return (buffer.toString());
}

private String blockSelectionTestTextOneLine() {
	return "Sample Test Selection" + System.lineSeparator();
}

/**
 * Regression test for bug 19985
 */
protected void rtfCopy() {
	String lines = "Line0\nLine1\nLine2\nLine3\nLine4\nLine5";
	final int[] linesCalled = new int[] {0};
	LineStyleListener listener = event -> {
		Display display = Display.getDefault();
		Color red = display.getSystemColor(SWT.COLOR_RED);
		StyledText styledText = (StyledText) event.widget;
		int lineIndex = styledText.getLineAtOffset(event.lineOffset);
		int lineStart = event.lineOffset;
		int lineEnd = lineStart + event.lineText.length();
		StyleRange goodRange = new StyleRange(0, 1, red, red);

		event.styles = new StyleRange[2];
		switch (lineIndex % 6) {
			case 0:
				event.styles[0] = goodRange;
				event.styles[1] = new StyleRange(lineEnd, 1, red, red);
				linesCalled[0]++;
				break;
			case 1:
				event.styles[0] = goodRange;
				event.styles[1] = new StyleRange(lineEnd, -1, red, red);
				linesCalled[0]++;
				break;
			case 2:
				event.styles[0] = goodRange;
				event.styles[1] = new StyleRange(lineEnd - 1, -1, red, red);
				linesCalled[0]++;
				break;
			case 3:
				event.styles[0] = goodRange;
				event.styles[1] = new StyleRange(lineStart, -1, red, red);
				linesCalled[0]++;
				break;
			case 4:
				event.styles[0] = new StyleRange(lineStart, 1, red, red);
				event.styles[1] = new StyleRange(lineStart, -1, red, red);
				linesCalled[0]++;
				break;
			case 5:
				event.styles[0] = new StyleRange(lineEnd / 2, 1, red, red);
				event.styles[1] = new StyleRange(lineEnd / 2, -1, red, red);
				linesCalled[0]++;
				break;
		}
	};
	text.setText(lines);
	// cause StyledText to call the listener.
	text.setSelection(0, text.getCharCount());
	text.addLineStyleListener(listener);
	linesCalled[0] = 0;
	text.copy();

	// The listener is invoked twice for each line, once for RTF and once for HTML.
	assertEquals(2 * text.getLineCount(), linesCalled[0]);

	Clipboard clipboard = new Clipboard(text.getDisplay());
	RTFTransfer rtfTranfer = RTFTransfer.getInstance();
	String clipboardText = (String) clipboard.getContents(rtfTranfer);
	assertTrue(clipboardText.length() > 0);

	HTMLTransfer htmlTranfer = HTMLTransfer.getInstance();
	clipboardText = (String) clipboard.getContents(htmlTranfer);
	assertTrue(clipboardText.length() > 0);

	clipboard.dispose();
	text.removeLineStyleListener(listener);
}

@Test
public void test_consistency_Modify() {
	consistencyEvent('a', 0, 0, 0, ConsistencyUtility.KEY_PRESS);
}

@Override
@Test
public void test_consistency_MenuDetect () {
	consistencyEvent(10, 10, 3, ConsistencyUtility.ESCAPE_MENU, ConsistencyUtility.MOUSE_CLICK);
}

@Override
@Test
public void test_consistency_DragDetect () {
	consistencyEvent(30, 10, 50, 0, ConsistencyUtility.MOUSE_DRAG);
}

/**
 * This tests if a tab character styled with custom metrics affects other styled parts.
 * <p>
 * Such a problem was once caused with bug 547532 and discovered along bug 549110.
 * </p>
 */
@Tag("gtk4-todo")
@Test
public void test_GlyphMetricsOnTab_Bug549110() throws InterruptedException {
	assumeFalse(SwtTestUtil.isCocoa, "Bug 536588 prevents test to work on Mac");
	shell.setVisible(true);
	text.setText("ab\tcde");
	text.setMargins(0, 0, 0, 0);
	text.pack();
	SwtTestUtil.processEvents(1000,
			() -> hasPixel(text, text.getBackground())
					&& !hasPixel(text, RED)
					&& !hasPixel(text, BLUE));
	assertTrue(hasPixel(text, text.getBackground()));
	assertFalse(hasPixel(text, RED));
	assertFalse(hasPixel(text, BLUE));

	final StyleRange styleR = getStyle(0, 1, null, RED);
	final StyleRange styleB = getStyle(4, 1, null, BLUE);
	final StyleRange tabStyle = new StyleRange();
	tabStyle.start = 2;
	tabStyle.length = 1;
	tabStyle.metrics = new GlyphMetrics(0, 0, 100);
	text.replaceStyleRanges(0, text.getText().length(), new StyleRange[] { styleR, tabStyle, styleB });
	text.pack();
	SwtTestUtil.processEvents(1000, () -> hasPixel(text, RED) && hasPixel(text, BLUE));
	assertTrue(hasPixel(text, RED));
	assertTrue(hasPixel(text, BLUE));
}

@Test
public void test_GlyphMetricsOnTab() {
	text.setTabs(4);
	text.setText("\tabcdefghijkl");
	Rectangle boundsWithoutGlyphMetrics = text.getTextBounds(0, text.getText().length() - 1);
	int tabWidthWithoutGlyphMetrics = text.getTextBounds(0, 0).width;
	StyleRange range = new StyleRange(0, 1, null, null);
	range.metrics = new GlyphMetrics(0, 0, 100);
	text.setStyleRange(range);
	int tabWidthWithGlyphMetrics = text.getTextBounds(0, 0).width;
	assertEquals(range.metrics.width, tabWidthWithGlyphMetrics);
	Rectangle boundsWithGlyphMetrics = text.getTextBounds(0, text.getText().length() - 1);
	assertEquals(boundsWithoutGlyphMetrics.width - tabWidthWithoutGlyphMetrics + tabWidthWithGlyphMetrics, boundsWithGlyphMetrics.width);
}

/**
 * Test for:
 * Bug 550017 - [StyledText] Disabling StyledText moves insertion position to 0
 */
@Test
public void test_InsertWhenDisabled() {
	String str = "some test text";
	text.setText(str);
	String selected = "test";
	int selectionStart = str.indexOf(selected);
	int selectionEnd = selectionStart + selected.length();
	text.setSelection(selectionStart, selectionEnd);
	assertEquals(selectionEnd, text.getCaretOffset());
	assertEquals(selected, text.getSelectionText());

	text.setEnabled(false);

	assertEquals(selected, text.getSelectionText());
	assertEquals(selectionEnd, text.getCaretOffset());

	text.insert("[inserted]");
	String actualText = text.getText();
	String expectedText = "some [inserted] text";
	assertEquals(expectedText, actualText);
}

/**
 * Test for:
 * Bug 551335 - [StyledText] setStyleRanges reset less cache than necessary
 * Bug 551336 - [StyledText] resetting styles does not reset rendering
 */
@Tag("gtk4-todo")
@Test
public void test_bug551335_lostStyles() throws InterruptedException {
	assumeFalse(SwtTestUtil.isCocoa, "Bug 536588 prevents test to work on Mac");
	shell.setVisible(true);
	text.setText("012345678\n012345678\n0123456789");
	text.setMargins(0, 0, 0, 0);
	text.pack();
	shell.pack();

	StyleRange style = new StyleRange();
	style.background = BLUE;
	style.length = 3;

	StyleRange[] styles = new StyleRange[3];
	style.start = 3;
	styles[0] = (StyleRange) style.clone();
	style.start = 13;
	styles[1] =  (StyleRange) style.clone();
	style.start = 23;
	styles[2] =  (StyleRange) style.clone();

	int lineHeight = text.getBounds().height / text.getLineCount();
	Rectangle[] testAreas = new Rectangle[text.getLineCount()];
	for (int i = 0; i < testAreas.length; i++) {
		// the test area is a small horizontal line approximate in the middle of the line
		// the concrete width doesn't matter because it is clipped to the actual line width
		testAreas[i] = new Rectangle(0, (int)((i + 0.48) * lineHeight), 1000, 3);
	}
	BooleanSupplier testAllLinesStyled = () -> {
		for (Rectangle testArea : testAreas) {
			if (!hasPixel(text, BLUE, testArea)) {
				return false;
			}
		}
		return true;
	};
	BooleanSupplier testUnstyledText = () -> {
		for (Rectangle testArea : testAreas) {
			if (hasPixel(text, BLUE, testArea)) {
				return false;
			}
		}
		return true;
	};

	// 1. apply style one by one
	for (StyleRange s : styles) {
		text.setStyleRange(s);
	}
	SwtTestUtil.processEvents(1000, testAllLinesStyled);
	assertTrue(testAllLinesStyled.getAsBoolean());

	text.setStyleRange(null); // reset style
	SwtTestUtil.processEvents(1000, testUnstyledText);
	assertTrue(testUnstyledText.getAsBoolean());

	// 2. apply styles as array
	text.setStyleRanges(styles);
	SwtTestUtil.processEvents(1000, testAllLinesStyled);
	assertTrue(testAllLinesStyled.getAsBoolean());

	text.setStyleRange(null); // reset style
	SwtTestUtil.processEvents(1000, testUnstyledText);
	assertTrue(testUnstyledText.getAsBoolean());

	// 3. apply styles using ranges
	int[] ranges = new int[styles.length * 2];
	style.start = style.length = 0;
	for (int i = 0; i < styles.length; i++) {
		ranges[i*2] =   styles[i].start;
		ranges[i*2 + 1] = styles[i].length;
		styles[i] = style;
	}
	text.setStyleRanges(ranges, styles);
	SwtTestUtil.processEvents(1000, testAllLinesStyled);
	assertTrue(testAllLinesStyled.getAsBoolean());

	text.setStyleRange(null); // reset style
	SwtTestUtil.processEvents(1000, testUnstyledText);
	assertTrue(testUnstyledText.getAsBoolean());
}

/**
 * Test for: Bug 418714 - [Win32] Content copied to clipboard lost after dispose
 *
 * More a {@link Clipboard} than a StlyedText test. Depending on platform data
 * transfered to clipboard is not actually copied until the data is requested
 * from clipboard. It should be still possible to paste text which was copied
 * from a now disposed/unavailable StyledText.
 */
@Tag("clipboard")
@Test
public void test_clipboardCarryover() {
	assumeFalse(SwtTestUtil.isCocoa, "Disabled on Mac because similar clipboard tests are also disabled.");

	String content = "StyledText-" + Math.abs(new Random().nextInt());
	text.setText(content);
	text.selectAll();
	text.copy();
	text.dispose();

	text = new StyledText(shell, SWT.NONE);
	setWidget(text);
	text.paste();
	assertEquals(content, text.getText());
	assertEquals(0, text.getStyleRanges().length);

	Clipboard clipboard = new Clipboard(text.getDisplay());
	RTFTransfer rtfTranfer = RTFTransfer.getInstance();
	String clipboardText = (String) clipboard.getContents(rtfTranfer);
	assertTrue(clipboardText.length() > 0);
}

/**
 * Bug 563531 - [regression][StyledText] Scrolling with arrow down key does not update caret painting
 */
@Test
public void test_caretLocationOnArrowMove() {
	text.setText(
		  "............................................................\n"
		+ "............................................................\n"
		+ "............................................................\n"
		+ "............................................................\n"
		+ "............................................................\n"
		+ "............................................................\n"
		+ "............................................................\n"
		+ "............................................................\n"
		+ "............................................................\n"
		+ "............................................................\n"
		+ "............................................................\n"
		+ "............................................................");

	shell.open();
	text.setSize(10, 50);

	for (int i = 0; i < 5; i++) {
		text.invokeAction(ST.LINE_DOWN);
	}

	Point caretLocation = text.getCaret().getLocation();
	int caretOffset = text.getCaretOffset();
	text.setCaretOffset(0);
	text.setCaretOffset(caretOffset);
	assertEquals(text.getCaret().getLocation(), caretLocation);
}


/**
 * Bug 576052 - ArrowDown does keep position after new line
 */
@Test
public void test_arrowDownKeepsPositionAfterNewLine() {
	text.setText(
	  "...\n"
	+ "\n"
	+ "............................................................\n");

	shell.open();
	text.setSize(10, 50);
	text.setSelection(2);

	text.invokeAction(ST.LINE_DOWN);
	assertEquals(4, text.getSelection().x);
	text.invokeAction(ST.LINE_DOWN);
	assertEquals(7, text.getSelection().x);
}


/**
 * Bug 565164 - SWT.BS event no longer working
 */
@Test
@Tag("gtk4-todo")
@DisabledIfEnvironmentVariable(named = JENKINS_DETECT_ENV_VAR, matches = JENKINS_DETECT_REGEX, disabledReason = "Display.post tests don't run reliably on Jenkins - see https://github.com/eclipse-platform/eclipse.platform.swt/issues/2571")
public void test_backspaceAndDelete() throws InterruptedException {
	shell.open();
	text.setSize(10, 50);
	// The display.post needs to successfully obtain the focused window (at least on GTK3)
	// so we can send events to it. This processEvents gives SWT/GTK time to draw/focus/etc
	// the window so that org.eclipse.swt.widgets.Display.findFocusedWindow()
	// returns non-zero
	SwtTestUtil.processEvents();
	SwtTestUtil.forceActiveForPost(shell);

	Display display = Display.getDefault();

	Event a = keyEvent('a', SWT.KeyDown, display.getFocusControl());
	Event aUp = keyEvent('a', SWT.KeyUp, display.getFocusControl());
	Event backspace = keyEvent(SWT.BS, SWT.KeyDown, display.getFocusControl());
	Event backspaceUp = keyEvent(SWT.BS, SWT.KeyUp, display.getFocusControl());

	assertTrue(display.post(a));
	assertTrue(display.post(aUp));

	SwtTestUtil.processEvents(10000, () -> text.getText().length() == 1);
	assertEquals(1, text.getText().length());

	assertTrue(display.post(backspace));
	assertTrue(display.post(backspaceUp));

	SwtTestUtil.processEvents(10000, () -> text.getText().length() == 0);
	assertEquals(0, text.getText().length());
}

@Test
@Tag("gtk4-todo")
@DisabledIfEnvironmentVariable(named = JENKINS_DETECT_ENV_VAR, matches = JENKINS_DETECT_REGEX, disabledReason = "Display.post tests don't run reliably on Jenkins - see https://github.com/eclipse-platform/eclipse.platform.swt/issues/2571")
public void test_postedKeyDownIsSentOnce() throws InterruptedException {
	shell.open();
	text.setSize(100, 50);
	// findFocusedWindow() needs a drawn and focused shell
	SwtTestUtil.processEvents();

	Display display = Display.getDefault();
	// the key code, as a modifier left set on the machine changes the character
	List<Integer> keyDowns = new ArrayList<>();
	text.addListener(SWT.KeyDown, e -> keyDowns.add(e.keyCode));

	Event a = new Event();
	a.type = SWT.KeyDown;
	a.keyCode = 'a';
	a.character = 'a';
	Event aUp = new Event();
	aUp.type = SWT.KeyUp;
	aUp.keyCode = 'a';
	aUp.character = 'a';
	assumeTrue(display.post(a), "Display.post is not supported on GTK4");
	assumeTrue(display.post(aUp), "Display.post is not supported on GTK4");

	SwtTestUtil.processEvents(10000, () -> text.getText().length() == 1);
	// give a duplicate KeyDown the chance to arrive
	SwtTestUtil.processEvents(500, () -> false);
	assertEquals("a", text.getText().toLowerCase());
	assertEquals(List.of((int) 'a'), keyDowns);
}

/**
 * Bug 568033 - Splitting CRLF shall not be forbidden if already on different lines
 */
@Test
public void test_replaceTextRange_isInsideCRLF() {
	text.setText("0123\r\n6789");
	assertThrows(IllegalArgumentException.class, () -> text.replaceTextRange(5, 0, "x"));

	assertThrows(IllegalArgumentException.class, () -> text.replaceTextRange(0, 5, "x"));

	assertThrows(IllegalArgumentException.class, () -> text.replaceTextRange(5, 5, "x"));

	// Shouldn't throw when CR/LF were already on different lines
	text.setText("0\r2\n4");
	text.replaceTextRange(2, 1, "");
	text.replaceTextRange(2, 0, "2");
}

@Test
public void test_replaceTextRange_adjacentLoneCRAndLF() {
	String fullText = "abc\n\n\r\rdef\n";
	text.replaceTextRange(0, text.getCharCount(), fullText);
	assertEquals(fullText, text.getText());
	assertEquals(6, text.getLineCount());

	// deleting "def" makes a lone \r and a lone \n adjacent
	int defOffset = fullText.indexOf("def");
	text.replaceTextRange(defOffset, 3, "");
	assertEquals("abc\n\n\r\r\n", text.getText());
	assertEquals(6, text.getLineCount());

	text.replaceTextRange(0, text.getCharCount(), fullText);
	assertEquals(fullText, text.getText());
	assertEquals(6, text.getLineCount());
}

@Test
public void test_replaceTextRange_deleteLoneCRBeforeLoneLF() {
	text.setText("x\rY\n");
	// deleting "Y" makes the lone \r and the lone \n adjacent
	text.replaceTextRange(2, 1, "");
	assertEquals(3, text.getLineCount());

	text.replaceTextRange(1, 1, "");
	assertEquals("x\n", text.getText());
	assertEquals(2, text.getLineCount());
	assertEquals("x", text.getLine(0));
	assertEquals("", text.getLine(1));
}

@Test
public void test_replaceTextRange_deleteBeforeLoneCRAndLF() {
	text.setText("q\rY\n");
	// deleting "Y" makes the lone \r and the lone \n adjacent
	text.replaceTextRange(2, 1, "");

	text.replaceTextRange(0, 1, "");
	assertEquals("\r\n", text.getText());
	assertEquals(3, text.getLineCount());
	assertEquals(0, text.getOffsetAtLine(0));
	assertEquals(1, text.getOffsetAtLine(1));
	assertEquals(2, text.getOffsetAtLine(2));
	assertEquals(1, text.getLineAtOffset(1));
}

@Test
public void test_replaceTextRange_deleteAdjacentLoneCRAndLF() {
	text.setText("q\rY\n");
	// deleting "Y" makes the lone \r and the lone \n adjacent
	text.replaceTextRange(2, 1, "");
	// move the edit gap away from the \r and \n
	text.replaceTextRange(3, 0, "z");
	int[] replaceLineCount = new int[1];
	text.getContent().addTextChangeListener(new TextChangeListener() {
		@Override
		public void textChanging(TextChangingEvent event) {
			replaceLineCount[0] = event.replaceLineCount;
		}
		@Override
		public void textChanged(TextChangedEvent event) {
		}
		@Override
		public void textSet(TextChangedEvent event) {
		}
	});

	text.replaceTextRange(1, 2, "");
	assertEquals(2, replaceLineCount[0]);
	assertEquals("qz", text.getText());
	assertEquals(1, text.getLineCount());
}

private void assertLoneCRAndLFLines(String expectedText, int... lineOffsets) {
	assertEquals(expectedText, text.getText());
	assertEquals(lineOffsets.length, text.getLineCount());
	for (int i = 0; i < lineOffsets.length; i++) {
		assertEquals(lineOffsets[i], text.getOffsetAtLine(i));
		assertEquals(i, text.getLineAtOffset(lineOffsets[i]));
	}
}

@Test
public void test_replaceTextRange_insertBeforeLoneCRAndLF() {
	text.setText("q\rY\n");
	// deleting "Y" makes the lone \r and the lone \n adjacent
	text.replaceTextRange(2, 1, "");
	text.replaceTextRange(0, 0, "z");
	assertLoneCRAndLFLines("zq\r\n", 0, 3, 4);
}

@Test
public void test_replaceTextRange_insertBeforeLoneCRAndLFWithGapElsewhere() {
	text.setText("q\rY\n");
	text.replaceTextRange(2, 1, "");
	// move the edit gap to the end, away from the \r and \n
	text.replaceTextRange(3, 0, "w");
	text.replaceTextRange(0, 0, "z");
	assertLoneCRAndLFLines("zq\r\nw", 0, 3, 4);
}

@Test
public void test_replaceTextRange_insertMultipleLinesBeforeLoneCRAndLF() {
	text.setText("q\rY\n");
	text.replaceTextRange(2, 1, "");
	text.replaceTextRange(3, 0, "w");
	text.replaceTextRange(1, 0, "a\nb");
	assertLoneCRAndLFLines("qa\nb\r\nw", 0, 3, 5, 6);
}

@Test
public void test_replaceTextRange_insertBetweenLoneCRAndLF() {
	text.setText("q\rY\n");
	text.replaceTextRange(2, 1, "");
	text.replaceTextRange(3, 0, "w");
	// the \r and \n stay on separate lines, so the inserted text does not join them
	text.replaceTextRange(2, 0, "z");
	assertLoneCRAndLFLines("q\rz\nw", 0, 2, 4);
}

@Test
public void test_replaceTextRange_insertLFAfterLoneCR() {
	text.setText("q\rY\n");
	text.replaceTextRange(2, 1, "");
	text.replaceTextRange(3, 0, "w");
	// an inserted \n is not merged with the preceding lone \r on another line
	text.replaceTextRange(2, 0, "\n");
	assertLoneCRAndLFLines("q\r\n\nw", 0, 2, 3, 4);
}

private Event keyEvent(int key, int type, Widget w) {
	Event e = new Event();
	e.keyCode= key;
	e.character = (char) key;
	e.type = type;
	e.widget = w;
	return e;
}

@Test
public void test_lineUpMovesCaret() {
	shell.setVisible(true);
	shell.setLayout(new GridLayout(1, false));
	text.setText("a\nb\nc");
	text.setCaretOffset(2);
	Point caretLocation = text.getCaret().getLocation();
	text.invokeAction(ST.LINE_UP);
	assertNotEquals(caretLocation, text.getCaret().getLocation());
}


@Test
public void test_lineUpAndDownVisitEveryWrappedLine() {
	shell.setVisible(true);
	text.setWordWrap(true);
	GC gc = new GC(text);
	int width = gc.textExtent("mmmmmmmmmmm ").x + gc.textExtent("m").x / 2;
	gc.dispose();
	Rectangle trim = text.computeTrim(0, 0, width, 100);
	text.setSize(trim.width, trim.height);
	text.setText("mmmmmmmmmmm mm mmmmmmmmmm");
	int[] lineY = { text.getLocationAtOffset(0).y, text.getLocationAtOffset(12).y, text.getLocationAtOffset(15).y };
	assertTrue(lineY[0] < lineY[1] && lineY[1] < lineY[2], "text does not wrap into three lines");
	assertEquals(lineY[0], text.getLocationAtOffset(11).y);
	assertEquals(lineY[2], text.getLocationAtOffset(24).y);
	text.setSelection(21);
	text.invokeAction(ST.LINE_UP);
	assertEquals(lineY[1], text.getCaret().getLocation().y, "caret not in second line after line up");
	text.invokeAction(ST.LINE_UP);
	assertEquals(lineY[0], text.getCaret().getLocation().y, "caret not in first line after line up");
	text.setSelection(11);
	text.invokeAction(ST.LINE_DOWN);
	assertEquals(lineY[1], text.getCaret().getLocation().y, "caret not in second line after line down");
	text.invokeAction(ST.LINE_DOWN);
	assertEquals(lineY[2], text.getCaret().getLocation().y, "caret not in third line after line down");
}

@Test
public void test_rangeSelectionKeepsCaret() {
	shell.setVisible(true);
	shell.setLayout(new GridLayout(1, false));
	text.setText("abcdefghij\nABCDEFGHIJ\n0123456789");
	int initialOffset = 16;
	text.setSelection(initialOffset, initialOffset - 3);
	assertEquals(13, text.getCaretOffset());
	text.invokeAction(ST.SELECT_LINE_DOWN);
	assertEquals(initialOffset, text.getSelection().x);
	assertNotEquals(text.getSelection().x, text.getCaretOffset());
}

@Test
public void test_bug1610_fixedLineHeightWithChangingToSmallerFont_noException() {
	shell.setVisible(true);
	shell.setLayout(new GridLayout(1, false));

	GC gc = new GC(shell.getDisplay());
	FontMetrics metrics = gc.getFontMetrics();
	text.setFixedLineMetrics(metrics);

	FontData fontData = text.getFont().getFontData()[0];
	text.setText("");
	int smallFontHeight = metrics.getAscent() + metrics.getDescent() - 4;
	Font font = new Font(text.getDisplay(), fontData.getName(), smallFontHeight, fontData.getStyle());
	text.setFont(font);
	font.dispose();
	gc.dispose();
}

@Test
public void test_setText_caretMovedListenerSeesNewContent_lineSpacing() {
	shell.setSize(400, 600);
	shell.setLayout(new FillLayout());
	shell.layout(true, true);
	shell.setVisible(true);
	text.setLineSpacing(10);
	text.setText("a\nb");
	text.setCaretOffset(2);
	int[] count = new int[1];
	text.addListener(ST.CaretMoved, _ -> {
		count[0]++;
		text.getOffsetAtPoint(new Point(0, 0));
	});
	text.setText("line\n".repeat(200));
	assertEquals(1, count[0]);
}

@Test
public void test_setText_caretMovedListenerSeesResetSelection() {
	text.setText("hello world, this is a long line");
	text.selectAll();
	String[] selectionText = new String[1];
	text.addListener(ST.CaretMoved, _ -> selectionText[0] = text.getSelectionText());
	text.setText("hi");
	assertEquals("", selectionText[0]);
	assertEquals(new Point(0, 0), text.getSelection());
}

@Test
public void test_setText_caretMovedListenerSeesNewAlignment() {
	shell.setSize(400, 100);
	shell.setLayout(new FillLayout());
	StyledText single = new StyledText(shell, SWT.SINGLE | SWT.CENTER);
	shell.layout(true, true);
	single.setText("a");
	single.setCaretOffset(1);
	Point[] location = new Point[2];
	single.addListener(ST.CaretMoved, _ -> {
		location[0] = single.getLocationAtOffset(0);
		location[1] = single.getCaret().getLocation();
	});
	single.setText("a much longer line of text");
	assertEquals(single.getLocationAtOffset(0), location[0]);
	assertEquals(single.getCaret().getLocation(), location[1]);
}

@Test
public void test_setText_shorterTextInCenteredSingleLine() {
	shell.setSize(400, 100);
	shell.setLayout(new FillLayout());
	StyledText single = new StyledText(shell, SWT.SINGLE | SWT.CENTER);
	shell.layout(true, true);
	single.setText("a much longer line of text");
	single.setCaretOffset(single.getCharCount());
	single.setText("a");
	assertEquals(0, single.getCaretOffset());
}

private void keyDown(int keyCode, char character, int stateMask) {
	Event event = new Event();
	event.type = SWT.KeyDown;
	event.keyCode = keyCode;
	event.character = character;
	event.stateMask = stateMask;
	text.notifyListeners(SWT.KeyDown, event);
}

@Test
public void test_keyBindingOnNonLatinLayout() {
	text.setText("abc");
	text.setKeyBinding('A' | SWT.MOD1, ST.SELECT_ALL);
	keyDown(0x3061, 'a', SWT.MOD1); // Kana key reporting its Unicode value
	assertEquals(new Point(0, 3), text.getSelection());
}

@Test
public void test_keyCodeBindingWinsOverCharacterOnNonLatinLayout() {
	text.setText("abc");
	text.setKeyBinding(0x3061 | SWT.MOD1, ST.LINE_END);
	text.setKeyBinding('A' | SWT.MOD1, ST.SELECT_ALL);
	keyDown(0x3061, 'a', SWT.MOD1);
	assertEquals(new Point(3, 3), text.getSelection());
}

@Test
public void test_keyBindingOnKeyReportingU8000() {
	text.setText("abc");
	text.setKeyBinding('A' | SWT.MOD1, ST.SELECT_ALL);
	keyDown(0x8000, 'a', SWT.MOD1); // same value as SWT.ALT_GR
	assertEquals(new Point(0, 3), text.getSelection());
}

@Test
public void test_controlCharacterBindingOnNonLatinLayout() {
	text.setText("abc");
	text.setKeyBinding('A' | SWT.CTRL, ST.SELECT_ALL);
	keyDown(0x3141, (char) 1, SWT.CTRL); // Hangul key reporting its Unicode value
	assertEquals(new Point(0, 3), text.getSelection());
}

@Test
public void test_nonLatinKeyWithoutBindingInsertsCharacter() {
	text.setText("abc");
	keyDown(0x3061, '\u3061', 0);
	assertEquals("\u3061abc", text.getText());
}

@Test
public void test_asciiOrSpecialKeyMissDoesNotFallBackToCharacter() {
	text.setText("abc");
	text.setKeyBinding('A' | SWT.MOD1, ST.SELECT_ALL);
	for (int keyCode : new int[] {'x', SWT.F12}) {
		keyDown(keyCode, 'a', SWT.MOD1);
		assertEquals(new Point(0, 0), text.getSelection(), "keyCode " + keyCode);
	}
}

@Test
public void test_keyWithoutCharacterDoesNotFallBackToCharacter() {
	text.setText("abc");
	text.setKeyBinding(SWT.SHIFT, ST.SELECT_ALL);
	// modifier keys and a dead acute key
	for (int keyCode : new int[] {SWT.CTRL, SWT.ALT, SWT.COMMAND, SWT.ALT_GR, 0xB4}) {
		keyDown(keyCode, (char) 0, SWT.SHIFT);
		assertEquals(new Point(0, 0), text.getSelection(), "keyCode " + keyCode);
	}
}
}
