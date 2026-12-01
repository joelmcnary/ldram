/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.pce;

import java.io.File;
import java.io.IOException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.ldram.grammar.ParseException;
import org.ldram.pce.exception.InterpreterRuntimeException;
import org.ldram.pce.semantics.ProcessingData;

public class LanguageCapabilitiesTest {

	@Test
	public void testSceneWriter()
			throws IOException, ParseException, InterpreterRuntimeException {
		// Given the ShortShift.ldram scene
		File dir = TestUtil.createTestDir("testSceneWriter");
		File shortShiftLdram = TestUtil.copyTestDataResourceToDir("ShortShift.ldram", dir);
		// And the twobricks.mpd file
		TestUtil.copyTestDataResourceToDir("twobricks.mpd", dir);

		// When the Position Calculation Ening is invoked on the scene
		ProcessingData data = new ProcessingData();
		data.setScript(shortShiftLdram);
		File buildDir = new File(dir, "build");
		data.setBuildDirectory(buildDir);
		new PositionCalculationEngine().run(data);

		// Then 300 frames were created
		Assertions.assertEquals(300, data.getOutputFileList().size());

		// And a file was created for each frame in the specified directory
		for (int index = 0; index < data.getOutputFileList().size(); index++) {
			File file = data.getOutputFileList().get(index);
			Assertions.assertTrue(file.exists());
			Assertions.assertEquals(buildDir, file.getParentFile());
		}

		// Clean up
		TestUtil.deleteDir(dir);
	}

	@Test
	public void testAddRemove() throws IOException, ParseException,
			InterpreterRuntimeException, CloneNotSupportedException {
		// Given the AddRemove.ldram scene
		File dir = TestUtil.createTestDir("testAddRemove");
		File addRemoveLdram = TestUtil.copyTestDataResourceToDir("AddRemove.ldram", dir);
		// And the Jedi.mpd file
		TestUtil.copyTestDataResourceToDir("Jedi.mpd", dir);

		// When the Position Calculation Ening is invoked on the scene
		ProcessingData data = new ProcessingData();
		data.setScript(addRemoveLdram);
		File buildDir = new File(dir, "build");
		data.setBuildDirectory(buildDir);
		new PositionCalculationEngine().run(data);

		// Then 240 frames were created
		Assertions.assertEquals(240, data.getOutputFileList().size());

		// And a file was created for each frame in the specified directory
		for (int index = 0; index < data.getOutputFileList().size(); index++) {
			File file = data.getOutputFileList().get(index);
			Assertions.assertTrue(file.exists());
			Assertions.assertEquals(buildDir, file.getParentFile());
		}
		// Clean up
		TestUtil.deleteDir(dir);
	}

}
