/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.desktop;

import java.io.File;
import java.io.IOException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.ldram.grammar.ParseException;
import org.ldram.pce.exception.InterpreterRuntimeException;

public class UnifiedProcessorTest {

	@Test
	public void testUnifiedProcessor()
			throws IOException, ParseException, InterpreterRuntimeException, CloneNotSupportedException,
			InterruptedException {
		// Given th default minimum ProcessingData for creating a movie
		LDRAMParameters data = new LDRAMParameters();
		data.setScript(new File("Test.ldram"));
		data.setMovieFile(new File("LdramTest.mp4"));
		data.setRenderedFrameDirectory(new File("."));

		// When the Unified Processor is invoked
		TestUnifiedProcessor processor = new TestUnifiedProcessor();
		processor.run(data);

		// Then 10 frames were rendered using L4P-POV by default
		TestRenderHandler handler = (TestRenderHandler) processor.getRenderJobHandler();
		Assertions.assertEquals(10, handler.getJobInstructionsList().size());
		Assertions.assertEquals(org.ldram.rendering.RenderingService.L4P_POV_RENDER,
				handler.getJobInstructionsList().get(0).getRenderingType());

		// And 1 movie was finalized
		TestFinalizerHandler finalizer = (TestFinalizerHandler) processor.getFinalizer();
		Assertions.assertEquals(1, finalizer.getJobInstructionsList().size());
	}

	@Test
	public void testUnifiedProcessorSkipFrames()
			throws IOException, ParseException, InterpreterRuntimeException, CloneNotSupportedException,
			InterruptedException {
		// Given the default minimum ProcessingData for creating a movie
		LDRAMParameters data = new LDRAMParameters();
		data.setScript(new File("Test.ldram"));
		data.setMovieFile(new File("LdramTest.mp4"));
		data.setRenderedFrameDirectory(new File("."));

		// But it should only render every other frame
		data.setSkipFrames(Long.valueOf(2L));

		// When the Unified Processor is invoked
		TestUnifiedProcessor processor = new TestUnifiedProcessor();
		processor.run(data);

		// Then 5 frames were rendered
		TestRenderHandler handler = (TestRenderHandler) processor.getRenderJobHandler();
		Assertions.assertEquals(5, handler.getJobInstructionsList().size());

		// And 1 movie was finalized
		TestFinalizerHandler finalizer = (TestFinalizerHandler) processor.getFinalizer();
		Assertions.assertEquals(1, finalizer.getJobInstructionsList().size());
	}

	@Test
	public void testUnifiedProcessorStartAndEndFrames()
			throws IOException, ParseException, InterpreterRuntimeException, CloneNotSupportedException,
			InterruptedException {
		// Given the default minimum ProcessingData for creating a movie
		LDRAMParameters data = new LDRAMParameters();
		data.setScript(new File("Test.ldram"));
		data.setMovieFile(new File("LdramTest.mp4"));
		data.setRenderedFrameDirectory(new File("."));

		// But rendering should start at frame3
		data.setStartRenderFrame(Long.valueOf(3L));

		// And rendering should end at frame7
		data.setEndRenderFrame(Long.valueOf(7L));

		// When the Unified Processor is invoked
		TestUnifiedProcessor processor = new TestUnifiedProcessor();
		processor.run(data);

		// Then 4 frames were rendered
		TestRenderHandler handler = (TestRenderHandler) processor.getRenderJobHandler();
		Assertions.assertEquals(4, handler.getJobInstructionsList().size());

		// And 1 movie was finalized
		TestFinalizerHandler finalizer = (TestFinalizerHandler) processor.getFinalizer();
		Assertions.assertEquals(1, finalizer.getJobInstructionsList().size());
	}

}
