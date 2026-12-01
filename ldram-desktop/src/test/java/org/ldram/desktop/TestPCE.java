/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.desktop;

import java.io.File;
import java.io.IOException;

import org.ldram.grammar.ParseException;
import org.ldram.pce.PositionCalculationEngine;
import org.ldram.pce.exception.InterpreterRuntimeException;
import org.ldram.pce.semantics.ProcessingData;

public class TestPCE extends PositionCalculationEngine {

	@Override
	public void run(ProcessingData data) throws IOException, ParseException,
			InterpreterRuntimeException {

		// For testing purposes, create 10 frames
		for (int fileNumber = 0; fileNumber < 10; fileNumber++) {
			data.addToOutputFileList(new File("File" + fileNumber + ".ldraw"));
		}
		data.setEndFrame(10);
	}

}
