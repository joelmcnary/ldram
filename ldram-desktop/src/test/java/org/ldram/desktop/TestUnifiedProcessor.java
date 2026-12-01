/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.desktop;

import java.io.File;
import java.io.IOException;
import java.util.List;

import org.ldram.finalizer.FinalizerJobHandler;
import org.ldram.pce.PositionCalculationEngine;
import org.ldram.pce.semantics.ProcessingData;
import org.ldram.rendering.RenderJobHandler;
import org.ldram.rendering.RenderingService;

public class TestUnifiedProcessor extends LDRAMUnifiedProcessor {

	private PositionCalculationEngine pce = new TestPCE();
	private RenderJobHandler renderJobHandler = new TestRenderHandler();
	private FinalizerJobHandler finalizerJobHandler = new TestFinalizerHandler();

	@Override
	public PositionCalculationEngine getPositionCalculationEngine() {
		return pce;
	}

	public RenderJobHandler getRenderJobHandler() {
		return renderJobHandler;
	}

	@Override
	public FinalizerJobHandler getFinalizer() {
		return finalizerJobHandler;
	}

	@Override
	public List<File> renderScene(LDRAMParameters params,
			ProcessingData processingData) throws IOException {
		RenderingService.registerHandler(RenderingService.L4P_POV_RENDER, renderJobHandler);
		RenderingService.registerHandler(RenderingService.L3P_POV_RENDER, renderJobHandler);
		RenderingService.registerHandler(RenderingService.IMAGE_2D_RENDER, renderJobHandler);
		return super.renderScene(params, processingData);
	}

}
