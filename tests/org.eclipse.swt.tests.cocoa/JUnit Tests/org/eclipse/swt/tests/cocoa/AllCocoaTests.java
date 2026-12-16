/*******************************************************************************
 * Copyright (c) 2018 Red Hat and others. All rights reserved.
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
 *     Red Hat - initial API and implementation
 */
package org.eclipse.swt.tests.cocoa;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
	Test_cocoa_AccessibleTextRanges.class,
	Test_cocoa_GLCanvas.class,
	Test_cocoa_SystemMenu.class,
	Test_cocoa_ImageGCAlpha.class,
	Test_cocoa_DefaultFont.class,
	Test_cocoa_ReleasedChildren.class,
	Test_cocoa_GCCopyArea.class,
	Test_cocoa_AccessibleHitTest.class,
	Test_cocoa_AccessibleChildActionNames.class,
})

public class AllCocoaTests {

}
