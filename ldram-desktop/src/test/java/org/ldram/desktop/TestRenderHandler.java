/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.desktop;

import java.util.ArrayList;
import java.util.List;

import org.ldram.rendering.RenderJobHandler;
import org.ldram.rendering.instructions.RenderingJobInstructions;

import lombok.Getter;

public class TestRenderHandler implements RenderJobHandler {

	@Getter
	private List<RenderingJobInstructions> jobInstructionsList = new ArrayList<>();

	@Override
	public void performJob(RenderingJobInstructions instructions) {
		jobInstructionsList.add(instructions);
	}

}
