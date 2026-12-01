/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.rendering;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.ldram.rendering.TestL3PPOVRenderer.CommandParameters;
import org.ldram.rendering.instructions.RenderingJobInstructions;
import org.ldram.rendering.util.RenderingEnvironment;

public class L3PPOVRendererTest {

	@Test
	public void testDefaultWindowsPOVRender() throws IOException {
		// Given a set of rendering instructions
		RenderingJobInstructions instructions = TestUtil
				.getRenderingJobInstructions(null, "/test/floop.mpd",
						"/test/floop.png", RenderingService.L3P_POV_RENDER,
						null);

		// When the rendering process renders the file
		TestL3PPOVRenderer renderer = new TestL3PPOVRenderer(false);
		RenderingService.registerHandler(RenderingService.L3P_POV_RENDER,
				renderer);
		RenderingService.render(instructions);

		// Then two commands were issued for execution
		List<CommandParameters> issuedCommands = renderer.getParamList();
		Assertions.assertEquals(2, issuedCommands.size());

		// And the first command is a l3p command
		CommandParameters l3pCommand = issuedCommands.get(0);
		Assertions.assertNull(l3pCommand.getExecutable());
		Assertions.assertEquals("l3p", l3pCommand.getCommands().get(0));

		// And the parameters to the command are
		Assertions.assertEquals(14, l3pCommand.getCommands().size());
		String expectedInputFile = new File("/test/floop.mpd").getCanonicalPath();
		Assertions.assertEquals(expectedInputFile, l3pCommand.getCommands().get(1));
		Assertions.assertEquals(new File("/test/floop.pov").getCanonicalPath(), l3pCommand.getCommands().get(2));
		Assertions.assertEquals("-cg45,45,0", l3pCommand.getCommands().get(3));
		Assertions.assertEquals("-lg45,0,0", l3pCommand.getCommands().get(4));
		Assertions.assertEquals("-lg30,120,0", l3pCommand.getCommands().get(5));
		Assertions.assertEquals("-lg60,-120,0", l3pCommand.getCommands().get(6));
		Assertions.assertEquals("-fg", l3pCommand.getCommands().get(7));
		Assertions.assertEquals("-b0.3,0.8,1", l3pCommand.getCommands().get(8));
		Assertions.assertEquals("-sw0.5", l3pCommand.getCommands().get(9));
		Assertions.assertEquals("-q3", l3pCommand.getCommands().get(10));
		Assertions.assertEquals("-bu", l3pCommand.getCommands().get(11));
		Assertions.assertEquals("-car1.777", l3pCommand.getCommands().get(12));
		Assertions.assertEquals("-o", l3pCommand.getCommands().get(13));

		// And the environment is
		Assertions.assertNotNull(l3pCommand.getEnv());
		List<String> env = Arrays.asList(l3pCommand.getEnv());
		Assertions.assertEquals(1, env.size());
		Assertions.assertEquals("LDRAWDIR=null", env.get(0));

		// And the second command is a povray command
		CommandParameters povRayCommand = issuedCommands.get(1);
		Assertions.assertNull(povRayCommand.getExecutable());
		Assertions.assertEquals("povray", povRayCommand.getCommands().get(0));

		// And the parameters to the command are
		Assertions.assertEquals(9, povRayCommand.getCommands().size());
		Assertions.assertEquals("/RENDER", povRayCommand.getCommands().get(1));
		Assertions.assertEquals(new File("/test/floop.pov").getCanonicalPath(), povRayCommand.getCommands().get(2));
		String expectedOutputFile = new File("/test/floop.png").getCanonicalPath();
		Assertions.assertEquals("+o" + expectedOutputFile, povRayCommand.getCommands().get(3));
		Assertions.assertEquals("+H1080", povRayCommand.getCommands().get(4));
		Assertions.assertEquals("+W1920", povRayCommand.getCommands().get(5));
		Assertions.assertEquals("-D", povRayCommand.getCommands().get(6));
		Assertions.assertEquals("/EXIT", povRayCommand.getCommands().get(7));
		Assertions.assertEquals("/NR", povRayCommand.getCommands().get(8));

		// And the environment is
		Assertions.assertNull(povRayCommand.getEnv());
	}

	@Test
	public void testDefaultLinuxPOVRender() throws IOException {
		// Given a set of rendering instructions
		RenderingJobInstructions instructions = TestUtil
				.getRenderingJobInstructions(null, "/test/floop.mpd",
						"/test/floop.png", RenderingService.L3P_POV_RENDER,
						null);

		// And the system is configured to render povray command linux-style
		System.setProperty(RenderingEnvironment.POV_RENDERER_COMMAND_TYPE, "linux");

		// When the rendering process renders the file
		TestL3PPOVRenderer renderer = new TestL3PPOVRenderer(false);
		RenderingService.registerHandler(RenderingService.L3P_POV_RENDER,
				renderer);
		RenderingService.render(instructions);

		// Then two commands were issued for execution
		List<CommandParameters> issuedCommands = renderer.getParamList();
		Assertions.assertEquals(2, issuedCommands.size());

		// And the first command is a l3p command
		CommandParameters l3pCommand = issuedCommands.get(0);
		Assertions.assertNull(l3pCommand.getExecutable());
		Assertions.assertEquals("l3p", l3pCommand.getCommands().get(0));

		// And the parameters to the command are
		Assertions.assertEquals(14, l3pCommand.getCommands().size());
		String expectedInputFile = new File("/test/floop.mpd").getCanonicalPath();
		Assertions.assertEquals(expectedInputFile, l3pCommand.getCommands().get(1));
		Assertions.assertEquals(new File("/test/floop.pov").getCanonicalPath(), l3pCommand.getCommands().get(2));
		Assertions.assertEquals("-cg45,45,0", l3pCommand.getCommands().get(3));
		Assertions.assertEquals("-lg45,0,0", l3pCommand.getCommands().get(4));
		Assertions.assertEquals("-lg30,120,0", l3pCommand.getCommands().get(5));
		Assertions.assertEquals("-lg60,-120,0", l3pCommand.getCommands().get(6));
		Assertions.assertEquals("-fg", l3pCommand.getCommands().get(7));
		Assertions.assertEquals("-b0.3,0.8,1", l3pCommand.getCommands().get(8));
		Assertions.assertEquals("-sw0.5", l3pCommand.getCommands().get(9));
		Assertions.assertEquals("-q3", l3pCommand.getCommands().get(10));
		Assertions.assertEquals("-bu", l3pCommand.getCommands().get(11));
		Assertions.assertEquals("-car1.777", l3pCommand.getCommands().get(12));
		Assertions.assertEquals("-o", l3pCommand.getCommands().get(13));

		// And the environment is
		Assertions.assertNotNull(l3pCommand.getEnv());
		List<String> env = Arrays.asList(l3pCommand.getEnv());
		Assertions.assertEquals(1, env.size());
		Assertions.assertEquals("LDRAWDIR=null", env.get(0));

		// And the second command is a povray command
		CommandParameters povRayCommand = issuedCommands.get(1);
		Assertions.assertNull(povRayCommand.getExecutable());
		Assertions.assertEquals("povray", povRayCommand.getCommands().get(0));

		// And the parameters to the command are
		Assertions.assertEquals(7, povRayCommand.getCommands().size());
		Assertions.assertEquals(new File("/test/floop.pov").getCanonicalPath(), povRayCommand.getCommands().get(1));
		String expectedOutputFile = new File("/test/floop.png").getCanonicalPath();
		Assertions.assertEquals("+o" + expectedOutputFile, povRayCommand.getCommands().get(2));
		Assertions.assertEquals("+H1080", povRayCommand.getCommands().get(3));
		Assertions.assertEquals("+W1920", povRayCommand.getCommands().get(4));
		Assertions.assertEquals("-D", povRayCommand.getCommands().get(5));
		Assertions.assertEquals("-P", povRayCommand.getCommands().get(6));

		// And the environment is
		Assertions.assertNull(povRayCommand.getEnv());

		// Cleanup
		System.getProperties().remove(RenderingEnvironment.POV_RENDERER_COMMAND_TYPE);

	}

	@Test
	public void testTempPOVDirectoryPOVRender() throws IOException {
		// Given a set of rendering instructions
		RenderingJobInstructions instructions = TestUtil
				.getRenderingJobInstructions(null, "/test/floop.mpd",
						"/test/floop.png", RenderingService.L3P_POV_RENDER,
						null);

		// And the system is configured to render povray command linux-style
		System.setProperty(RenderingEnvironment.POV_RENDERER_COMMAND_TYPE, "linux");

		// And they system configured to use a temporary POV directory
		System.setProperty(RenderingEnvironment.POV_WORKING_DIRECTORY, "/test/workdir");

		// When the rendering process renders the file
		TestL3PPOVRenderer renderer = new TestL3PPOVRenderer(false);
		RenderingService.registerHandler(RenderingService.L3P_POV_RENDER,
				renderer);
		RenderingService.render(instructions);

		// Then two commands were issued for execution
		List<CommandParameters> issuedCommands = renderer.getParamList();
		Assertions.assertEquals(2, issuedCommands.size());

		// And the first command is a l3p command
		CommandParameters l3pCommand = issuedCommands.get(0);
		Assertions.assertNull(l3pCommand.getExecutable());
		Assertions.assertEquals("l3p", l3pCommand.getCommands().get(0));

		// And the parameters to the command are
		Assertions.assertEquals(14, l3pCommand.getCommands().size());
		String expectedInputFile = new File("/test/floop.mpd").getCanonicalPath();
		Assertions.assertEquals(expectedInputFile, l3pCommand.getCommands().get(1));
		Assertions.assertEquals(new File("/test/workdir/floop.pov").getCanonicalPath(), l3pCommand.getCommands().get(2));
		Assertions.assertEquals("-cg45,45,0", l3pCommand.getCommands().get(3));
		Assertions.assertEquals("-lg45,0,0", l3pCommand.getCommands().get(4));
		Assertions.assertEquals("-lg30,120,0", l3pCommand.getCommands().get(5));
		Assertions.assertEquals("-lg60,-120,0", l3pCommand.getCommands().get(6));
		Assertions.assertEquals("-fg", l3pCommand.getCommands().get(7));
		Assertions.assertEquals("-b0.3,0.8,1", l3pCommand.getCommands().get(8));
		Assertions.assertEquals("-sw0.5", l3pCommand.getCommands().get(9));
		Assertions.assertEquals("-q3", l3pCommand.getCommands().get(10));
		Assertions.assertEquals("-bu", l3pCommand.getCommands().get(11));
		Assertions.assertEquals("-car1.777", l3pCommand.getCommands().get(12));
		Assertions.assertEquals("-o", l3pCommand.getCommands().get(13));

		// And the environment is
		Assertions.assertNotNull(l3pCommand.getEnv());
		List<String> env = Arrays.asList(l3pCommand.getEnv());
		Assertions.assertEquals(1, env.size());
		Assertions.assertEquals("LDRAWDIR=null", env.get(0));

		// And the second command is a povray command
		CommandParameters povRayCommand = issuedCommands.get(1);
		Assertions.assertNull(povRayCommand.getExecutable());
		Assertions.assertEquals("povray", povRayCommand.getCommands().get(0));

		// And the parameters to the command are
		Assertions.assertEquals(7, povRayCommand.getCommands().size());
		Assertions.assertEquals(new File("/test/workdir/floop.pov").getCanonicalPath(),
				povRayCommand.getCommands().get(1));
		String expectedOutputFile = new File("/test/workdir/floop.png").getCanonicalPath();
		Assertions.assertEquals("+o" + expectedOutputFile, povRayCommand.getCommands().get(2));
		Assertions.assertEquals("+H1080", povRayCommand.getCommands().get(3));
		Assertions.assertEquals("+W1920", povRayCommand.getCommands().get(4));
		Assertions.assertEquals("-D", povRayCommand.getCommands().get(5));
		Assertions.assertEquals("-P", povRayCommand.getCommands().get(6));

		// And the environment is
		Assertions.assertNull(povRayCommand.getEnv());

		// And the output file was copied from the pov working directory
		Assertions.assertEquals(expectedOutputFile, renderer.getCopySource());
		Assertions.assertEquals(new File("/test/floop.png").getCanonicalPath(), renderer.getCopyTarget());

		// Cleanup
		System.getProperties().remove(RenderingEnvironment.POV_RENDERER_COMMAND_TYPE);
		System.getProperties().remove(RenderingEnvironment.POV_WORKING_DIRECTORY);

	}

}
