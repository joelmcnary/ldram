/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce;

import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.List;

import org.ldram.common.util.Benchmarker;
import org.ldram.grammar.ParseException;
import org.ldram.pce.exception.InterpreterRuntimeException;
import org.ldram.pce.functions.Transformation;
import org.ldram.pce.handlers.LDRAMTopLevelHandler;
import org.ldram.pce.semantics.Context;
import org.ldram.pce.semantics.ProcessingData;

public class PositionCalculationEngine {

	public void run(ProcessingData data)
			throws IOException, ParseException, InterpreterRuntimeException {
		Benchmarker.start("PCE - Total Processing Time");
		Context context = new Context(data);
		LDRAMTopLevelHandler parser = new LDRAMTopLevelHandler(context);
		Benchmarker.start("PCE - File Interpretation");
		parser.interpretFile(data.getScript());
		Benchmarker.stop("PCE - File Interpretation");
		Benchmarker.start("Create Frames");
		this.createFrames(data);
		Benchmarker.stop("Create Frames");
		Benchmarker.start("Write Frames");
		this.writeFrames(data);
		Benchmarker.stop("Write Frames");
		Benchmarker.stop("PCE - Total Processing Time");

	}

	public void writeFrames(ProcessingData data) throws IOException {
		if (data.getScene() == null) {
			return;
		}
		String baseFileName = data.getBaseFileName();
		int endFrameLength = String.valueOf(data.getEndFrame()).length();
		StringBuffer formatStringBuffer = new StringBuffer("");
		for (int index = 0; index < endFrameLength; index++) {
			formatStringBuffer.append("0");
		}
		String formatString = formatStringBuffer.toString();
		NumberFormat format = new DecimalFormat(formatString);
		for (long currentFrame = 0; currentFrame < data.getEndFrame(); currentFrame++) {
			File buildFile = this.getBuildFile(baseFileName, currentFrame, format, data);
			data.getScene().writeSceneFrame(buildFile, currentFrame);
			data.addToOutputFileList(buildFile);
		}
	}

	public void createFrames(ProcessingData data)
			throws IOException, InterpreterRuntimeException {
		if (data.getScene() == null) {
			return;
		}
		for (long currentFrame = 0; currentFrame < data.getEndFrame(); currentFrame++) {
			List<Transformation> transformationList = data.getTransformationMap().get(currentFrame);
			for (Transformation transformation : transformationList) {
				transformation.runTransformation(currentFrame);
			}
		}
	}

	private File getBuildFile(String baseFileName, long frameNumber, NumberFormat format, ProcessingData data)
			throws IOException {
		if (!data.getBuildDirectory().exists()) {
			if (!data.getBuildDirectory().mkdirs()) {
				throw new IOException("Cannot create file in directory " + data.getBuildDirectory().getAbsolutePath());
			}
		}
		String buildFileName = baseFileName + "-" + format.format(frameNumber) + ".mpd";
		return new File(data.getBuildDirectory(), buildFileName);
	}
}
