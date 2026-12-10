/*******************************************************************************
 * Copyright (c) 2018, 2026 Red Hat and others. All rights reserved.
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
package org.eclipse.swt.tests.gtk;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
	Test_GtkButton.class,
	Test_GtkCombo.class,
	Test_GtkDisplayPost.class,
	Test_GtkConverter.class,
	Test_GtkDevice.class,
	Test_GtkImage.class,
	Test_GtkMenu.class,
	Test_GtkScaleFactor.class,
	Test_GtkSpinner.class,
	Test_GtkText.class
})

public class AllGTKTests {

}
