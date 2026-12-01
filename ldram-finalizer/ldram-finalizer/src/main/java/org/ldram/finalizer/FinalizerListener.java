/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.finalizer;

import org.ldram.common.jobmonitor.DirectoryJobMonitor;
import org.ldram.common.jobmonitor.JobMonitor;
import org.ldram.finalizer.ffmpeg.FfmpegFinalizer;
import org.ldram.finalizer.model.FinalizerData;
import org.ldram.finalizer.util.FinalizerEnvironment;

import lombok.extern.slf4j.Slf4j;

/**
 * Entry Point for
 *
 */
@Slf4j
public class FinalizerListener {

	public static void main(String[] args) {
		new FinalizerListener().listen();
	}

	public void listen() {
		String jobMonitorType = FinalizerEnvironment.getJobMonitorType();
		JobMonitor<FinalizerData, FfmpegFinalizer> monitor = null;
		if ("directory".equals(jobMonitorType)) {
			monitor = new DirectoryJobMonitor<>(
					FinalizerEnvironment.getMonitorDirectory(),
					FinalizerEnvironment.getMonitorThreadSleepTime(),
					FinalizerEnvironment.getMonitorMaxJobsToProcess(),
					FinalizerEnvironment.LDRAM_FINALIZER_INSTRUCTIONS_EXTENSION,
					new FfmpegFinalizer(),
					FinalizerData.class);
		}
		if (monitor != null) {
			monitor.monitorForJob();
		} else {
			log.error("Unknown monitor type: {}", jobMonitorType);
		}
	}
}
