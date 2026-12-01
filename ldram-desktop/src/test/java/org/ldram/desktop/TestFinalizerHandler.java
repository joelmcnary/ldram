/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.desktop;

import java.util.ArrayList;
import java.util.List;

import org.ldram.finalizer.FinalizerJobHandler;
import org.ldram.finalizer.model.FinalizerData;

import lombok.Getter;

public class TestFinalizerHandler implements FinalizerJobHandler {

	@Getter
	private List<FinalizerData> jobInstructionsList = new ArrayList<>();

	@Override
	public void runJob(FinalizerData jobInstructions) {
		jobInstructionsList.add(jobInstructions);
	}

}
