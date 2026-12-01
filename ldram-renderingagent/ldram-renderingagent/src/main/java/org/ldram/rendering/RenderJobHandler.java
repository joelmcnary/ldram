/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.rendering;

import org.ldram.rendering.instructions.RenderingJobInstructions;

public interface RenderJobHandler {

	public void performJob(RenderingJobInstructions instructions);

}
