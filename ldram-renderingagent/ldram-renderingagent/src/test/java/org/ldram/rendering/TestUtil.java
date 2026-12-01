/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.rendering;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.ldram.rendering.instructions.RenderingJobInstructions;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TestUtil {

	// ************************************************
	// ************* TEST UTILITY METHODS *************
	// ************************************************

	public static class ListenerRunnable implements Runnable {
		@Override
		public void run() {
			new RendererListener().listen();
		}
	}

	public static Thread getProcessThread() {
		return new Thread(new ListenerRunnable());
	}

	public static File createTestDir(String dirName) throws IOException {
		File dir = new File(dirName);
		if (dir.exists()) {
			TestUtil.deleteDir(dir);
		}
		if (!dir.mkdir()) {
			throw new IOException("Unable to run test.  Could not make Dir "
					+ dir.getAbsolutePath());
		}
		return dir;
	}

	public static File writeInstructionsToFile(
			RenderingJobInstructions instructionsSet, File parentDir, String fileName) throws IOException {

		File instructionsFile = new File(parentDir, fileName);

		ObjectMapper mapper = new ObjectMapper();
		mapper.writeValue(instructionsFile, instructionsSet);

		return instructionsFile;
	}

	public static void deleteDir(File dir) throws IOException {
		FileUtils.deleteDirectory(dir);
	}

	public static RenderingJobInstructions getRenderingJobInstructions(
			String cameraCommands, String inputFileName, String outputFileName,
			String renderingType, String tempPovFileName) {
		RenderingJobInstructions retVal = new RenderingJobInstructions();
		retVal.setCameraCommands(cameraCommands);
		retVal.setInputFileName(inputFileName);
		retVal.setOutputImageFile(outputFileName);
		retVal.setRenderingType(renderingType);
		retVal.setTempPovFile(tempPovFileName);

		return retVal;
	}

	public static String relativeFileName(File dir, String fileName) throws IOException {
		File childFile = new File(dir, fileName);
		return childFile.getCanonicalPath();
	}

	public static void copyTestDataResourceToDir(String resource, File outputDir) throws IOException {
		TestUtil.copyTestDataResourceToDir(resource, outputDir, resource);
	}

	public static void copyTestDataResourceToDir(String resource, File outputDir, String outputFileName)
			throws IOException {

		File outputFile = new File(outputDir, outputFileName);
		try (
				InputStream inStream = TestUtil.class.getResourceAsStream("/org/ldram/testdata/" + resource);
				OutputStream outStream = new FileOutputStream(outputFile)) {
			if (inStream != null) {
				IOUtils.copy(inStream, outStream);
			} else {
				log.error("Could not find resource /org/ldram/testdata/{}", resource);
			}
		}
	}

	public static void copyTestDataFolderContentsToDir(String resourceFolder,
			File dir) throws IOException {

		try (InputStream testToc = TestUtil.class
				.getResourceAsStream("/org/ldram/testdata/" + resourceFolder + "/toc.txt")) {
			if (testToc != null) {
				List<String> files = IOUtils.readLines(testToc, StandardCharsets.UTF_8);
				for (String file : files) {
					if (!StringUtils.isBlank(file)) {
						TestUtil.copyTestDataResourceToDir(resourceFolder + "/" + file, dir, file);
					}
				}
			} else {
				log.error("Could not find toc.txt at location /org/ldram/testdata/{}/toc.txt", resourceFolder);
			}
		}
	}

	public static boolean fileMatchesExpectedOutput(File testFile,
			String resource) throws IOException {
		try (InputStream resourceStream = TestUtil.class.getResourceAsStream("/org/ldram/expected/" + resource);
				InputStream fileContent = new FileInputStream(testFile)) {
			if (resourceStream != null) {
				return IOUtils.contentEquals(resourceStream, fileContent);
			} else {
				log.error("Could not find expected resource /org/ldram/expected/{}", resource);
				return false;
			}
		}
	}

}
