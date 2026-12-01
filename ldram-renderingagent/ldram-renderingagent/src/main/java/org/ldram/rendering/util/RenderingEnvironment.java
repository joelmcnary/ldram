/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.rendering.util;

import org.apache.commons.lang3.StringUtils;
import org.ldram.common.util.Environment;

public class RenderingEnvironment {

	public static final String LDRAWDIR_LOCATION = "ldrawdir.location";
	public static final String POV_APPLICATION_LOCATION = "pov.application.location";
	public static final String L3P_APPLICATION_LOCATION = "l3p.application.location";
	public static final String POV_WORKING_DIRECTORY = "pov.working.directory";

	public static final String MONITOR_THREAD_SLEEP_TIME = "renderer.monitor.thread_sleep_time";

	public static final String MONITOR_DIRECTORY_LOCATION = "renderer.monitor.directory.location";
	public static final String MONITOR_MAX_JOBS = "renderer.monitor.max_jobs";
	public static final String MONITOR_TYPE = "renderer.monitor.type";
	public static final String POV_RENDERER_COMMAND_TYPE = "pov.renderer.command.type";

	private static final String DEFAULT_POV_APPLICATION_LOCATIONE = "povray";
	private static final String DEFAULT_L3P_APPLICATION_LOCATION = "l3p";

	private static final String DEFAULT_MONITOR_THREAD_SLEEP_TIME = "1500";
	private static final String DEFAULT_MONITOR_MAX_JOBS = "1";
	private static final String DEFAULT_MONITOR_TYPE = "directory";

	private static final String DEFAULT_POV_RENDERER_COMMAND_TYPE = "windows";

	public static String getL3PApplicationFileName() {
		return Environment.getProperty(L3P_APPLICATION_LOCATION, DEFAULT_L3P_APPLICATION_LOCATION);
	}

	public static String getPOVApplicationFileName() {
		return Environment.getProperty(POV_APPLICATION_LOCATION, DEFAULT_POV_APPLICATION_LOCATIONE);
	}

	public static String getLDrawDir() {
		return Environment.getProperty(LDRAWDIR_LOCATION);
	}

	public static long getMonitorThreadSleepTime() {
		return Environment.getLongObjectProperty(MONITOR_THREAD_SLEEP_TIME, DEFAULT_MONITOR_THREAD_SLEEP_TIME);
	}

	public static String getMonitorDirectory() {
		return Environment.getProperty(MONITOR_DIRECTORY_LOCATION);
	}

	public static String getJobMonitorType() {
		return Environment.getProperty(MONITOR_TYPE, DEFAULT_MONITOR_TYPE);
	}

	public static String getPOVRendererCommandType() {
		return Environment.getProperty(POV_RENDERER_COMMAND_TYPE, DEFAULT_POV_RENDERER_COMMAND_TYPE);
	}

	public static boolean isPOVRayCommandLinuxStyle() {
		String commandType = RenderingEnvironment.getPOVRendererCommandType();
		return StringUtils.equalsIgnoreCase(commandType, "linux");
	}

	public static boolean isPOVRayCommandWindowsStyle() {
		String commandType = RenderingEnvironment.getPOVRendererCommandType();
		return StringUtils.equalsIgnoreCase(commandType, "windows");
	}

	public static String getPOVWorkingDirectory() {
		return Environment.getProperty(POV_WORKING_DIRECTORY);
	}

	public static int getMonitorMaxJobsToProcess() {
		return Environment.getIntegerObjectProperty(MONITOR_MAX_JOBS, DEFAULT_MONITOR_MAX_JOBS);
	}

}
