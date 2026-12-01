/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.rendering;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.ldram.rendering.instructions.RenderingJobInstructions;
import org.ldram.rendering.util.RenderingEnvironment;

public class ImageRenderingTest {
	@Test
	public void testImageRenderInSameDirectory() throws IOException {
		// Given a directory
		File dir = TestUtil.createTestDir("./testImageRender");
		// and the directory contains an LDRAM scene file
		String sceneBaseFileName = "ImageRenderTest-SameDirectory";
		TestUtil.copyTestDataResourceToDir(sceneBaseFileName + ".mpd", dir);

		// and the directory contains LDRAM scene resources
		TestUtil.copyTestDataFolderContentsToDir("imageRenderTest", dir);

		// and the directory contains an instruction file
		RenderingJobInstructions instructions = TestUtil.getRenderingJobInstructions(null,
				TestUtil.relativeFileName(dir, sceneBaseFileName + ".mpd"),
				TestUtil.relativeFileName(dir, sceneBaseFileName + ".png"), RenderingService.IMAGE_2D_RENDER, null);
		TestUtil.writeInstructionsToFile(instructions, dir,
				sceneBaseFileName + RenderingService.LDRAM_RENDERING_INSTRUCTIONS_EXTENSION);

		// When the rendering process renders the file
		System.setProperty(RenderingEnvironment.MONITOR_DIRECTORY_LOCATION,
				dir.getCanonicalPath());
		new RendererListener().listen();

		// Then the output file is created

		File outputFile = new File(instructions.getOutputImageFile());
		assertTrue(outputFile.exists());

		// And it matches the expected output file.
		assertTrue(TestUtil.fileMatchesExpectedOutput(outputFile, "ImageRenderTest.png"));

		// Cleanup
		TestUtil.deleteDir(dir);
	}

	@Test
	public void testImageRenderWithScale() throws IOException {
		// Given a directory
		File dir = TestUtil.createTestDir("./testImageRenderWithScale");
		// and the directory contains an LDRAM scene file
		String sceneBaseFileName = "ImageRenderTest-WithScale";
		TestUtil.copyTestDataResourceToDir(sceneBaseFileName + ".mpd", dir);

		// and the directory contains LDRAM scene resources
		TestUtil.copyTestDataFolderContentsToDir("imageRenderTest", dir);

		// and the directory contains an instruction file
		RenderingJobInstructions instructions = TestUtil.getRenderingJobInstructions(null,
				TestUtil.relativeFileName(dir, sceneBaseFileName + ".mpd"),
				TestUtil.relativeFileName(dir, sceneBaseFileName + ".png"), RenderingService.IMAGE_2D_RENDER, null);
		TestUtil.writeInstructionsToFile(instructions, dir,
				sceneBaseFileName + RenderingService.LDRAM_RENDERING_INSTRUCTIONS_EXTENSION);

		// When the rendering process renders the file
		System.setProperty(RenderingEnvironment.MONITOR_DIRECTORY_LOCATION,
				dir.getCanonicalPath());
		new RendererListener().listen();

		// Then the output file is created

		File outputFile = new File(instructions.getOutputImageFile());
		assertTrue(outputFile.exists());

		// And it matches the expected output file.
		Assertions.assertTrue(TestUtil.fileMatchesExpectedOutput(outputFile, "ImageRenderTest-WithScale.png"));

		// Cleanup
		TestUtil.deleteDir(dir);
	}

	@Test
	public void testImageRenderOutputToDifferentDirectory() throws IOException {
		// Given a directory
		File dir = TestUtil.createTestDir("./testImageRenderOutputToDifferentDirectory");
		// and the directory contains an LDRAM scene file
		String sceneBaseFileName = "ImageRenderTest-SameDirectory";
		TestUtil.copyTestDataResourceToDir(sceneBaseFileName + ".mpd", dir);

		// and the directory contains LDRAM scene resources
		TestUtil.copyTestDataFolderContentsToDir("imageRenderTest", dir);

		// and the directory contains an instruction file to output the result to
		// a different directory
		File outputDir = TestUtil.createTestDir("./testImageRenderOutputToDifferentDirectory-output");
		RenderingJobInstructions instructions = TestUtil.getRenderingJobInstructions(null,
				TestUtil.relativeFileName(dir, sceneBaseFileName + ".mpd"),
				TestUtil.relativeFileName(outputDir, sceneBaseFileName + ".png"), RenderingService.IMAGE_2D_RENDER, null);
		TestUtil.writeInstructionsToFile(instructions, dir,
				sceneBaseFileName + RenderingService.LDRAM_RENDERING_INSTRUCTIONS_EXTENSION);

		// When the rendering process renders the file
		System.setProperty(RenderingEnvironment.MONITOR_DIRECTORY_LOCATION,
				dir.getCanonicalPath());
		new RendererListener().listen();

		// Then the output file is created

		File outputFile = new File(instructions.getOutputImageFile());
		assertTrue(outputFile.exists());

		// And it matches the expected output file.
		assertTrue(TestUtil.fileMatchesExpectedOutput(outputFile, "ImageRenderTest.png"));

		// Cleanup
		TestUtil.deleteDir(dir);
		TestUtil.deleteDir(outputDir);
	}

	@Test
	public void testImageRenderOutputToNonexistantDirectory() throws IOException {
		// Given a directory
		File dir = TestUtil.createTestDir("./testImageRenderOutputToNonexistantDirectory");
		// and the directory contains an LDRAM scene file
		String sceneBaseFileName = "ImageRenderTest-SameDirectory";
		TestUtil.copyTestDataResourceToDir(sceneBaseFileName + ".mpd", dir);

		// and the directory contains LDRAM scene resources
		TestUtil.copyTestDataFolderContentsToDir("imageRenderTest", dir);

		// and the directory contains an instruction file to output the result to
		// a different directory
		File outputDir = TestUtil.createTestDir("./testImageRenderOutputToNonexistantDirectory-output");
		TestUtil.deleteDir(outputDir);
		RenderingJobInstructions instructions = TestUtil.getRenderingJobInstructions(null,
				TestUtil.relativeFileName(dir, sceneBaseFileName + ".mpd"),
				TestUtil.relativeFileName(outputDir, sceneBaseFileName + ".png"), RenderingService.IMAGE_2D_RENDER, null);
		TestUtil.writeInstructionsToFile(instructions, dir,
				sceneBaseFileName + RenderingService.LDRAM_RENDERING_INSTRUCTIONS_EXTENSION);

		// When the rendering process renders the file
		System.setProperty(RenderingEnvironment.MONITOR_DIRECTORY_LOCATION,
				dir.getCanonicalPath());
		new RendererListener().listen();

		// Then the output file is created

		File outputFile = new File(instructions.getOutputImageFile());
		assertTrue(outputFile.exists());

		// And it matches the expected output file.
		assertTrue(TestUtil.fileMatchesExpectedOutput(outputFile, "ImageRenderTest.png"));

		// Cleanup
		TestUtil.deleteDir(dir);
		TestUtil.deleteDir(outputDir);
	}

	@Test
	public void testImageRenderResourcesInDifferentDirectory() throws IOException {
		// Given a directory
		File dir = TestUtil.createTestDir("./testImageRenderResourcesInDifferentDirectory");
		// and the directory contains an LDRAM scene file
		String sceneBaseFileName = "ImageRenderTest-ResourcesInDifferentDirectory";
		TestUtil.copyTestDataResourceToDir(sceneBaseFileName + ".mpd", dir);

		// and a different directory contains LDRAM scene resources
		File resourceDir = TestUtil.createTestDir("./testImageRenderOutputToDifferentDirectory-resources");
		TestUtil.copyTestDataFolderContentsToDir("imageRenderTest", resourceDir);

		// and the directory contains an instruction file to output the result to
		// a different directory
		RenderingJobInstructions instructions = TestUtil.getRenderingJobInstructions(null,
				TestUtil.relativeFileName(dir, sceneBaseFileName + ".mpd"),
				TestUtil.relativeFileName(dir, sceneBaseFileName + ".png"), RenderingService.IMAGE_2D_RENDER, null);
		TestUtil.writeInstructionsToFile(instructions, dir,
				sceneBaseFileName + RenderingService.LDRAM_RENDERING_INSTRUCTIONS_EXTENSION);

		// When the rendering process renders the file
		System.setProperty(RenderingEnvironment.MONITOR_DIRECTORY_LOCATION,
				dir.getCanonicalPath());
		new RendererListener().listen();

		// Then the output file is created

		File outputFile = new File(instructions.getOutputImageFile());
		assertTrue(outputFile.exists());

		// And it matches the expected output file.
		assertTrue(TestUtil.fileMatchesExpectedOutput(outputFile, "ImageRenderTest.png"));

		// Cleanup
		TestUtil.deleteDir(dir);
		TestUtil.deleteDir(resourceDir);
	}
}
