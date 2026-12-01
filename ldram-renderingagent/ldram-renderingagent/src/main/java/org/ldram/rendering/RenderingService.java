/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.rendering;

import java.util.HashMap;
import java.util.Map;

import org.ldram.common.jobmonitor.JobHandler;
import org.ldram.common.util.Benchmarker;
import org.ldram.rendering.instructions.RenderingJobInstructions;

public class RenderingService implements JobHandler<RenderingJobInstructions> {

	public static final String LDRAM_RENDERING_INSTRUCTIONS_EXTENSION = ".lri.json";

	public static final String IMAGE_2D_RENDER = "Image2D";
	public static final String L3P_POV_RENDER = "L3P-POV";
	public static final String L4P_POV_RENDER = "L4P-POV";

	private static Map<String, RenderJobHandler> handlerMap;

	static {
		handlerMap = new HashMap<>();
		RenderingService.registerHandler(IMAGE_2D_RENDER, new ImageJobRenderer());
		RenderingService.registerHandler(L3P_POV_RENDER, new L3PPOVJobRenderer());
		RenderingService.registerHandler(L4P_POV_RENDER, new L4PPOVJobRenderer());
	}

	public static void registerHandler(String type, RenderJobHandler handler) {
		handlerMap.put(type, handler);
	}

	public static void render(RenderingJobInstructions instructions) {
		Benchmarker.start("Rendering Image");
		RenderJobHandler handler = RenderingService.getHandlerFor(instructions);
		if (handler != null) {
			handler.performJob(instructions);
		}
		Benchmarker.stop("Rendering Image");
	}

	private static RenderJobHandler getHandlerFor(
			RenderingJobInstructions instructions) {
		String renderingType = instructions.getRenderingType();
		return handlerMap.get(renderingType);
	}

	@Override
	public void runJob(RenderingJobInstructions jobInstructions) {
		RenderingService.render(jobInstructions);
		Benchmarker.recapBenchmarks();
		Benchmarker.reset();
	}

}
