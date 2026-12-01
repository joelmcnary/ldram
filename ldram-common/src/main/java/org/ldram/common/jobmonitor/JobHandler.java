/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.common.jobmonitor;

public interface JobHandler<T> {

	public void runJob(T jobInstructions);
}
