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
import org.ldram.pce.handlers.LDRAMTopLevelHandler;
import org.ldram.pce.semantics.Context;
import org.ldram.pce.semantics.ProcessingData;

public class SceneIntegrityTest {

	@Test
	public void testSceneIntegrity() throws IOException, InterpreterRuntimeException, ParseException {
		// Given a ldram file that does not change objects position in the first
		// frame (ShortShift.ldram)
		File dir = TestUtil.createTestDir("testSceneIntegrity");
		File shiftLdram = TestUtil.copyTestDataResourceToDir("ShortShift.ldram", dir);
		// And the twobricks.mpd file
		File twoBricks = TestUtil.copyTestDataResourceToDir("twobricks.mpd", dir);

		// When a scene is constructed from the files
		ProcessingData data = new ProcessingData();
		data.setScript(shiftLdram);
		Context context = new Context(data);
		LDRAMTopLevelHandler parser = new LDRAMTopLevelHandler(context);
		parser.interpretFile(data.getScript());
		new PositionCalculationEngine().createFrames(data);

		// And the first frame is written to a file
		File outputFile = TestUtil.relativeFile(dir, "ShortShift-000.mpd");
		data.getScene().writeSceneFrame(outputFile, 0);

		// The the output scene matches the input MPD file
		Assertions.assertTrue(TestUtil.areProjectFilesEqual(twoBricks, outputFile));

		// CleanUp
		TestUtil.deleteDir(dir);
	}

}
