/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.pce.semantics;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.io.FilenameUtils;
import org.ldram.pce.functions.Transformation;
import org.ldram.pce.scene.Scene;
import org.ldram.pce.util.RangedMap;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessingData {

	private Scene scene = new Scene();
	private File scriptDirectory;
	private File script;
	private double framesPerSecond = 30;
	private long endFrame = 0L;
	private File buildDirectory;

	private List<File> outputFileList = new ArrayList<File>();
	private RangedMap<Long, Transformation> transformationMap = new RangedMap<Long, Transformation>();

	/**
	 * @param inputFile the inputFile to set
	 */
	public void setScript(File script) {
		this.script = script;
		if (script == null) {
			scriptDirectory = null;
		} else {
			scriptDirectory = script.getParentFile();
		}
	}

	public void addToOutputFileList(File outputFile) {
		this.outputFileList.add(outputFile);

	}

	public String getBaseFileName() {
		return FilenameUtils.getBaseName(this.getScript().getName());
	}

}
