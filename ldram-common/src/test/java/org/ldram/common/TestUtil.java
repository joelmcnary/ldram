/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.common;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.ldram.common.ldraw.file.LDrawFile;
import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.file.ProjectFile;
import org.ldram.common.ldraw.util.LDrawFileReader;
import org.ldram.common.util.DefaultProcessListener;
import org.ldram.common.util.NativeCommand;
import org.ldram.common.util.NativeCommandResults;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TestUtil {

	// ************************************************
	// ************* TEST UTILITY METHODS *************
	// ************************************************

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

	public static void deleteDir(File dir) throws IOException {
		FileUtils.deleteDirectory(dir);
	}

	public static File relativeFile(File dir, String fileName) throws IOException {
		return new File(dir, fileName);
	}

	public static String relativeFileName(File dir, String fileName) throws IOException {
		File childFile = TestUtil.relativeFile(dir, fileName);
		return childFile.getCanonicalPath();
	}

	public static File copyTestDataResourceToDir(String resource, File outputDir) throws IOException {
		return TestUtil.copyTestDataResourceToDir(resource, outputDir, resource);
	}

	public static File copyTestDataResourceToDir(String resource, File outputDir, String outputFileName)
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

		return outputFile;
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
				return IOUtils.contentEquals(fileContent, fileContent);
			} else {
				log.error("Could not find expected resource /org/ldram/expected/{}", resource);
				return false;
			}
		}
	}

	public static boolean areFilesEqual(File file1,
			File file2) throws IOException {
		if (file1 == null && file2 == null) {
			return true;
		}

		else if (file1 == null || file2 == null) {
			return false;
		}
		try (InputStream in1 = new FileInputStream(file1);
				InputStream in2 = new FileInputStream(file2)) {
			return IOUtils.contentEquals(in1, in2);
		}
	}

	public static boolean areProjectFilesEqual(File file1,
			File file2) throws IOException {
		if (file1 == null && file2 == null) {
			return true;
		}

		else if (file1 == null || file2 == null) {
			return false;
		}

		ProjectFile mpdFile1 = LDrawFileReader.readProjectFile(file1);
		ProjectFile mpdFile2 = LDrawFileReader.readProjectFile(file2);

		return mpdFile1.equals(mpdFile2);
	}

	public static boolean areLDrawFilesEqual(File file1,
			File file2) throws IOException {
		if (file1 == null && file2 == null) {
			return true;
		}

		else if (file1 == null || file2 == null) {
			return false;
		}

		LDrawFile ldrawFile1 = LDrawFileReader.readFile(file1);
		LDrawFile ldrawFile2 = LDrawFileReader.readFile(file2);

		if (ldrawFile1 == ldrawFile2) {
			return true;
		}
		if (ldrawFile1 == null || ldrawFile2 == null) {
			return false;
		}
		if (ldrawFile1.getFileLineList() == null) {
			if (ldrawFile2.getFileLineList() != null) {
				return false;
			}
		} else {
			if (ldrawFile2.getFileLineList() == null) {
				return false;
			}

			int count = ldrawFile1.getFileLineList().size();
			int otherCount = ldrawFile2.getFileLineList().size();
			if (count != otherCount) {
				return false;
			}
			for (int index = 0; index < count; index++) {
				LDrawFileLine thisLine = ldrawFile1.getFileLineList().get(index);
				LDrawFileLine thatLine = ldrawFile2.getFileLineList().get(index);

				if (!thisLine.equals(thatLine)) {
					return false;
				}
			}
		}
		return true;
	}

	public static NativeCommandResults buildAndExecuteMonitorProcess(Class<?> mainClass,
			List<String> jvmArgs,
			List<String> programArgs) {
		String javaHome = System.getProperty("java.home");
		String javaBin = javaHome + File.separator + "bin" + File.separator
				+ "java";
		// If Java home is not specified, hope it is on the path.
		if (javaHome == null) {
			javaBin = "java";
		}
		String classpath = System.getProperty("java.class.path");
		String className = mainClass.getName();

		List<String> commands = new ArrayList<>();
		commands.add(javaBin);
		if (jvmArgs != null) {
			commands.addAll(jvmArgs);
		}
		commands.add("-cp");
		commands.add(classpath);
		commands.add(className);
		if (programArgs != null) {
			commands.addAll(programArgs);
		}

		NativeCommand aCommand = new NativeCommand();
		aCommand.addOutputListener(new DefaultProcessListener(false));
		aCommand.addErrorListener(new DefaultProcessListener(true));

		StringBuffer b = new StringBuffer("");
		for (String argument : commands) {
			b.append(" ");
			b.append(argument);
		}
		log.debug("Executing Command:{}", b.toString());

		return aCommand.captureProcess(commands);
	}

}
