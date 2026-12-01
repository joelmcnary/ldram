/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.rendering;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.ldram.common.util.NativeCommandResults;
import org.ldram.rendering.instructions.RenderingJobInstructions;
import org.ldram.rendering.util.RenderingEnvironment;

public class L4PPOVRendererTest {

	private static class CapturingL4PPOVRenderer extends L4PPOVJobRenderer {
		private final List<List<String>> executedCommands = new ArrayList<>();
		private String capturedPovContent;
		private String copySource;
		private String copyTarget;

		@Override
		protected NativeCommandResults runExternalCommand(List<String> commands, String[] envp) throws IOException {
			return runExternalCommand(null, commands, envp);
		}

		@Override
		protected NativeCommandResults runExternalCommand(File executable, List<String> commands, String[] envp)
				throws IOException {
			executedCommands.add(new ArrayList<>(commands));
			// Capture generated .pov file before performJob deletes it
			for (String arg : commands) {
				if (arg.endsWith(".pov")) {
					File povFile = new File(arg);
					if (povFile.isFile()) {
						capturedPovContent = Files.readString(povFile.toPath(), StandardCharsets.UTF_8);
					}
				}
			}
			return new NativeCommandResults(0, "OK", null, null, null);
		}

		@Override
		protected void copyOutputFile(String povOutput, String outputImage) throws IOException {
			this.copySource = povOutput;
			this.copyTarget = outputImage;
		}
	}

	private Path createSyntheticLDrawDir(Path root) throws IOException {
		Path pDir = Files.createDirectories(root.resolve("P"));
		Path partsDir = Files.createDirectories(root.resolve("PARTS"));
		Files.writeString(root.resolve("ldconfig.ldr"),
				"0 !COLOUR Red CODE 4 VALUE #C91A09 EDGE #333333\n", StandardCharsets.UTF_8);
		Files.writeString(pDir.resolve("stud.dat"),
				"0 Stud\n0 !LDRAW_ORG Primitive\n3 16 0 0 0 6 0 0 0 -4 0\n", StandardCharsets.UTF_8);
		Files.writeString(partsDir.resolve("3005.dat"), String.join("\n",
				"0 Brick 1 x 1",
				"0 !LDRAW_ORG Part",
				"4 16 -10 0 -10 10 0 -10 10 0 10 -10 0 10",
				"1 16 0 0 0 1 0 0 0 1 0 0 0 1 stud.dat"), StandardCharsets.UTF_8);
		return root;
	}

	@Test
	public void testL4PRenderGeneratesPovInProcessAndInvokesOnlyPovRay(@TempDir Path tempDir) throws IOException {
		Path ldrawDir = createSyntheticLDrawDir(tempDir.resolve("ldraw"));
		Path modelFile = tempDir.resolve("demo.mpd");
		Path outputPng = tempDir.resolve("demo.png");
		Files.writeString(modelFile, String.join("\n",
				"0 FILE main.ldr",
				"0 Demo Model",
				"1 4 0 0 0 1 0 0 0 1 0 0 0 1 3005.dat",
				"0 NOFILE"), StandardCharsets.UTF_8);

		String prevLDrawDir = System.getProperty(RenderingEnvironment.LDRAWDIR_LOCATION);
		String prevCmdType = System.getProperty(RenderingEnvironment.POV_RENDERER_COMMAND_TYPE);
		try {
			System.setProperty(RenderingEnvironment.LDRAWDIR_LOCATION, ldrawDir.toAbsolutePath().toString());
			System.setProperty(RenderingEnvironment.POV_RENDERER_COMMAND_TYPE, "linux");

			RenderingJobInstructions instructions = TestUtil.getRenderingJobInstructions(
					"-cg30.0,-30.0,0.0 -cra5.0",
					modelFile.toAbsolutePath().toString(),
					outputPng.toAbsolutePath().toString(),
					RenderingService.L4P_POV_RENDER,
					null);

			CapturingL4PPOVRenderer renderer = new CapturingL4PPOVRenderer();
			RenderingService.registerHandler(RenderingService.L4P_POV_RENDER, renderer);
			RenderingService.render(instructions);

			// Only ONE external process invoked: povray (NO native l3p!)
			Assertions.assertEquals(1, renderer.executedCommands.size());
			List<String> povCmd = renderer.executedCommands.get(0);
			Assertions.assertEquals("povray", povCmd.get(0));
			Assertions.assertEquals(tempDir.resolve("demo.pov").toFile().getCanonicalPath(), povCmd.get(1));
			Assertions.assertEquals("+o" + outputPng.toFile().getCanonicalPath(), povCmd.get(2));
			Assertions.assertEquals("+H1080", povCmd.get(3));
			Assertions.assertEquals("+W1920", povCmd.get(4));
			Assertions.assertEquals("-D", povCmd.get(5));
			Assertions.assertEquals("-P", povCmd.get(6));

			// Verify in-process L4P generated valid POV-Ray SDL matching the
			// instructions
			Assertions.assertNotNull(renderer.capturedPovContent);
			Assertions.assertTrue(renderer.capturedPovContent.contains("//// Defines"));
			Assertions.assertTrue(renderer.capturedPovContent.contains("#declare L3Quality = 3;"));
			Assertions.assertTrue(renderer.capturedPovContent.contains("#declare L3RollAngle = 5;"));
			Assertions.assertTrue(renderer.capturedPovContent.contains("#declare L3AspectRatio = 1.777;"));
			Assertions.assertTrue(renderer.capturedPovContent.contains("//// Floor"));
			Assertions.assertTrue(renderer.capturedPovContent.contains("//// Background"));
			Assertions.assertTrue(renderer.capturedPovContent.contains("//// Part 3005.dat"));
			Assertions.assertTrue(renderer.capturedPovContent.contains("//// End"));
		} finally {
			// Restore default L4P handler and system properties
			RenderingService.registerHandler(RenderingService.L4P_POV_RENDER, new L4PPOVJobRenderer());
			if (prevLDrawDir == null) {
				System.clearProperty(RenderingEnvironment.LDRAWDIR_LOCATION);
			} else {
				System.setProperty(RenderingEnvironment.LDRAWDIR_LOCATION, prevLDrawDir);
			}
			if (prevCmdType == null) {
				System.clearProperty(RenderingEnvironment.POV_RENDERER_COMMAND_TYPE);
			} else {
				System.setProperty(RenderingEnvironment.POV_RENDERER_COMMAND_TYPE, prevCmdType);
			}
		}
	}

	@Test
	public void testL4PRenderWithWorkingDirectoryCopiesOutput(@TempDir Path tempDir) throws IOException {
		Path ldrawDir = createSyntheticLDrawDir(tempDir.resolve("ldraw"));
		Path workDir = Files.createDirectories(tempDir.resolve("workdir"));
		Path modelFile = tempDir.resolve("workdemo.mpd");
		Path outputPng = tempDir.resolve("out").resolve("workdemo.png");
		Files.writeString(modelFile, "0 Work demo\n1 4 0 0 0 1 0 0 0 1 0 0 0 1 3005.dat\n", StandardCharsets.UTF_8);

		String prevLDrawDir = System.getProperty(RenderingEnvironment.LDRAWDIR_LOCATION);
		String prevWorkDir = System.getProperty(RenderingEnvironment.POV_WORKING_DIRECTORY);
		try {
			System.setProperty(RenderingEnvironment.LDRAWDIR_LOCATION, ldrawDir.toAbsolutePath().toString());
			System.setProperty(RenderingEnvironment.POV_WORKING_DIRECTORY, workDir.toAbsolutePath().toString());

			RenderingJobInstructions instructions = TestUtil.getRenderingJobInstructions(
					null,
					modelFile.toAbsolutePath().toString(),
					outputPng.toAbsolutePath().toString(),
					RenderingService.L4P_POV_RENDER,
					null);

			CapturingL4PPOVRenderer renderer = new CapturingL4PPOVRenderer();
			RenderingService.registerHandler(RenderingService.L4P_POV_RENDER, renderer);
			RenderingService.render(instructions);

			Assertions.assertEquals(1, renderer.executedCommands.size());
			Assertions.assertEquals(workDir.resolve("workdemo.png").toFile().getCanonicalPath(), renderer.copySource);
			Assertions.assertEquals(outputPng.toFile().getCanonicalPath(), renderer.copyTarget);
			Assertions.assertNotNull(renderer.capturedPovContent);
			Assertions.assertTrue(renderer.capturedPovContent.contains("L3Latitude=45"));
			Assertions.assertTrue(renderer.capturedPovContent.contains("L3Longitude=45"));
		} finally {
			RenderingService.registerHandler(RenderingService.L4P_POV_RENDER, new L4PPOVJobRenderer());
			if (prevLDrawDir == null) {
				System.clearProperty(RenderingEnvironment.LDRAWDIR_LOCATION);
			} else {
				System.setProperty(RenderingEnvironment.LDRAWDIR_LOCATION, prevLDrawDir);
			}
			if (prevWorkDir == null) {
				System.clearProperty(RenderingEnvironment.POV_WORKING_DIRECTORY);
			} else {
				System.setProperty(RenderingEnvironment.POV_WORKING_DIRECTORY, prevWorkDir);
			}
		}
	}

}
