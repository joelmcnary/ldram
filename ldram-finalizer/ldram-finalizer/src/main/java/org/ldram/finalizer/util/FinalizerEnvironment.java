/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.finalizer.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.ldram.common.util.Environment;

public class FinalizerEnvironment {

	public static final String LDRAM_FINALIZER_INSTRUCTIONS_EXTENSION = ".lfi.json";

	public static final String FFMPEG_COMMAND = "ffmpeg.command";
	public static final String FFMPEG_INPUT_OPTIONS = "ffmpeg.input.options";
	public static final String FFMPEG_OUTPUT_OPTIONS = "ffmpeg.output.options";
	public static final String FINALIZER_WORKING_DIRECTORY = "finalizer.working.directory";

	private static final String DEFAULT_FFMPEG_INPUT_OPTIONS = "-f image2";
	private static final String DEFAULT_FFMPEG_OUTPUT_OPTIONS = "-vcodec libx264 -crf 25 -pix_fmt yuv420p -start_number 0";
	private static final String DEFAULT_FFMPEG_COMMAND = "ffmpeg";

	public static final String MONITOR_THREAD_SLEEP_TIME = "finalizer.monitor.thread_sleep_time";
	public static final String MONITOR_MAX_JOBS = "finalizer.monitor.max_jobs";
	public static final String MONITOR_DIRECTORY_LOCATION = "finalizer.monitor.directory.location";
	public static final String MONITOR_TYPE = "finalizer.monitor.type";

	private static final String DEFAULT_MONITOR_THREAD_SLEEP_TIME = "1500";
	private static final String DEFAULT_MONITOR_MAX_JOBS = "1";
	private static final String DEFAULT_MONITOR_TYPE = "directory";

	public static String getFfmpgCommand() {
		return Environment.getProperty(FFMPEG_COMMAND, DEFAULT_FFMPEG_COMMAND);
	}

	public static List<String> getFfmpgInputOptions() {
		String commandStr = Environment.getProperty(FFMPEG_INPUT_OPTIONS, DEFAULT_FFMPEG_INPUT_OPTIONS);
		String[] array = commandStr.split(" ");
		return new ArrayList<>(Arrays.asList(array));
	}

	public static List<String> getFfmpgOutputOptions() {
		String commandStr = Environment.getProperty(FFMPEG_OUTPUT_OPTIONS, DEFAULT_FFMPEG_OUTPUT_OPTIONS);
		String[] array = commandStr.split(" ");
		return new ArrayList<>(Arrays.asList(array));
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

	public static int getMonitorMaxJobsToProcess() {
		return Environment.getIntegerObjectProperty(MONITOR_MAX_JOBS, DEFAULT_MONITOR_MAX_JOBS);
	}

	public static String getWorkingDirectory() {
		return Environment.getProperty(FINALIZER_WORKING_DIRECTORY);
	}
}
