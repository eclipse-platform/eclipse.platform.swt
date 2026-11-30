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
package org.eclipse.swt.tests.junit.performance;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.eclipse.swt.SWT;

public class SwtPerformanceTestCase {

	public final static boolean isGTK = SWT.getPlatform().equals("gtk");
	public final static boolean isWindows = SWT.getPlatform().startsWith("win32");

/** Measures the elapsed time between start and stop calls with System.nanoTime(). */
protected static class Meter {
	final String id;
	final List<Long> samples = new ArrayList<>();
	long start;

	Meter(String id) {
		this.id = id;
	}

	public void start() {
		start = System.nanoTime();
	}

	public void stop() {
		samples.add(System.nanoTime() - start);
	}
}

protected Meter createMeter(String id) {
	return new Meter("org.eclipse.swt.test." + id);
}

/** Prints the number of samples and the minimum, median and maximum time in milliseconds. */
protected void disposeMeter(Meter meter) {
	List<Long> sorted = new ArrayList<>(meter.samples);
	if (sorted.isEmpty()) return;
	Collections.sort(sorted);
	int size = sorted.size();
	double median = size % 2 == 1 ? sorted.get(size / 2) : (sorted.get(size / 2 - 1) + sorted.get(size / 2)) / 2.0;
	System.out.printf("%s: %d samples, min %.2f ms, median %.2f ms, max %.2f ms%n", meter.id, size,
			sorted.get(0) / 1e6, median / 1e6, sorted.get(size - 1) / 1e6);
}

}
