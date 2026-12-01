/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.common;

import java.io.File;
import java.io.IOException;

import org.ldram.common.jobmonitor.DirectoryJobMonitor;
import org.ldram.common.util.Environment;

public class TestDirectoryListener {

	public static final String TEST_MONITOR_DIRECTORY = "test.monitor.directory";

	public static void main(String[] args) throws IOException {
		String directory = Environment.getProperty(TEST_MONITOR_DIRECTORY);
		File dir = new File(directory);
		DirectoryJobMonitor<TestInstructions, TestDirectoryJobHandler> monitor = CommonsTestUtil.getDirectoryMonitor(dir);
		monitor.monitorForJob();
	}
}
