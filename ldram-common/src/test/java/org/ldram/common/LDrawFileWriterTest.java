/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.common;

import java.io.File;
import java.io.IOException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.ldram.common.ldraw.file.LDrawFile;
import org.ldram.common.ldraw.file.ProjectFile;
import org.ldram.common.ldraw.util.LDrawFileReader;
import org.ldram.common.ldraw.util.LDrawFileWriter;

public class LDrawFileWriterTest {

	@Test
	public void testLdrFileWrite() throws IOException {
		// Given a LDrawFile in memory
		File dir = TestUtil.createTestDir("./testLdrFileWrite");
		File ldrFile = TestUtil.copyTestDataResourceToDir("SilentJet.ldr", dir);
		LDrawFile file = LDrawFileReader.readFile(ldrFile);

		// When the LDrawFile is written to disk
		File outputFile = TestUtil.relativeFile(dir, "SilentJet-output.ldr");
		LDrawFileWriter.writeFile(file, outputFile);

		// Then the output file matches the in-memory representation
		Assertions.assertTrue(TestUtil.areLDrawFilesEqual(ldrFile, outputFile));

		// Cleanup
		TestUtil.deleteDir(dir);
	}

	@Test
	public void testDatFileWrite() throws IOException {
		// Given a Dat in memory
		File dir = TestUtil.createTestDir("./testDatFileWrite");
		File datFile = TestUtil.copyTestDataResourceToDir("6023.dat", dir);
		LDrawFile file = LDrawFileReader.readFile(datFile);

		// When the LDrawFile is written to disk
		File outputFile = TestUtil.relativeFile(dir, "6023-output.dat");
		LDrawFileWriter.writeFile(file, outputFile);

		// Then the output file matches the in-memory representation
		Assertions.assertTrue(TestUtil.areFilesEqual(datFile, outputFile));

		// Cleanup
		TestUtil.deleteDir(dir);
	}

	@Test
	public void testMpdFileWrite() throws IOException {
		// Given a Project File in memory
		File dir = TestUtil.createTestDir("./testMpdFileWrite");
		File mpdFile = TestUtil.copyTestDataResourceToDir("SolarPowerTransporter.mpd", dir);
		ProjectFile projectFile = LDrawFileReader.readProjectFile(mpdFile);

		// When the ProjectFile is written to disk
		File outputFile = TestUtil.relativeFile(dir, "SolarPowerTransporter-output.mpd");
		LDrawFileWriter.writeFile(projectFile, outputFile);

		// Then the output file matches the in-memory representation
		Assertions.assertTrue(TestUtil.areProjectFilesEqual(mpdFile, outputFile));

		// Cleanup
		TestUtil.deleteDir(dir);
	}

	@Test
	public void testMpdFileWriteWithPrimitives() throws IOException {
		// Given a Project File in memory
		File dir = TestUtil.createTestDir("./testMpdFileWriteWithPrimitives");
		File mpdFile = TestUtil.copyTestDataResourceToDir("twobricks.mpd", dir);
		ProjectFile projectFile = LDrawFileReader.readProjectFile(mpdFile);

		// When the ProjectFile is written to disk
		File outputFile = TestUtil.relativeFile(dir, "twobricks-output.mpd");
		LDrawFileWriter.writeFile(projectFile, outputFile);

		// Then the output file matches the in-memory representation
		Assertions.assertTrue(TestUtil.areProjectFilesEqual(mpdFile, outputFile));

		// Cleanup
		TestUtil.deleteDir(dir);
	}

}
