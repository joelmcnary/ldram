/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.common.jobmonitor;

public interface JobMonitor<T, Q extends JobHandler<T>> {

	public void monitorForJob();
}
