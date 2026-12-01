/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.rendering;

import org.ldram.common.jobmonitor.DirectoryJobMonitor;
import org.ldram.common.jobmonitor.JobMonitor;
import org.ldram.rendering.instructions.RenderingJobInstructions;
import org.ldram.rendering.util.RenderingEnvironment;

import lombok.extern.slf4j.Slf4j;

/**
 * Entry Point for
 *
 */
@Slf4j
public class RendererListener {

	public static void main(String[] args) {
		new RendererListener().listen();
	}

	public void listen() {
		String jobMonitorType = RenderingEnvironment.getJobMonitorType();
		JobMonitor<RenderingJobInstructions, RenderingService> monitor = null;
		if ("directory".equals(jobMonitorType)) {
			monitor = new DirectoryJobMonitor<>(
					RenderingEnvironment.getMonitorDirectory(),
					RenderingEnvironment.getMonitorThreadSleepTime(),
					RenderingEnvironment.getMonitorMaxJobsToProcess(),
					RenderingService.LDRAM_RENDERING_INSTRUCTIONS_EXTENSION,
					new RenderingService(),
					RenderingJobInstructions.class);
		}
		if (monitor != null) {
			monitor.monitorForJob();
		} else {
			log.error("Unknown monitor type: {}", jobMonitorType);
		}
	}
}
