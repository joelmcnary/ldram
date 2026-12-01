/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.common;

import org.ldram.common.jobmonitor.JobHandler;

public class TestDirectoryJobHandler implements JobHandler<TestInstructions> {

	@Override
	public void runJob(TestInstructions jobInstructions) {
		; // no-op
	}

}
