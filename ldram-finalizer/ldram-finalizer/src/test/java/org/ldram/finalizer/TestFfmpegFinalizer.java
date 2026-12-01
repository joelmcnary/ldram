/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.finalizer;

import java.io.File;
import java.io.IOException;
import java.util.List;

import org.ldram.common.util.CommonDirectoryManager;
import org.ldram.common.util.NativeCommandResults;
import org.ldram.finalizer.ffmpeg.FfmpegFinalizer;
import org.ldram.finalizer.model.FinalizerData;

import lombok.Getter;

public class TestFfmpegFinalizer extends FfmpegFinalizer {

	@Getter
	private String command;
	private int inputFilesCopied;
	private boolean didAudioFileExist;
	private boolean didOutputFileExist;
	private String outputResource;
	private File outputDirectory;

	public TestFfmpegFinalizer() {
		this(null, null);
	}

	public TestFfmpegFinalizer(String outputResource, File outputDirectory) {
		this.outputResource = outputResource;
		this.outputDirectory = outputDirectory;
	}

	@Override
	protected NativeCommandResults processCommand(List<String> commands)
			throws IOException {
		this.command = String.join(" ", commands);

		this.maybeCopyTestResouceAsOutput();

		NativeCommandResults retVal = new NativeCommandResults(0, "OK", null, null, null);
		return retVal;
	}

	private void maybeCopyTestResouceAsOutput() throws IOException {
		if (outputResource != null && outputDirectory != null) {
			TestUtil.copyTestDataResourceToDir(outputResource, outputDirectory);
		}
	}

	public int inputfilesCopied() {
		return inputFilesCopied;
	}

	public boolean didAudioFileExist() {
		return didAudioFileExist;
	}

	public boolean didOutputFileExist() {
		return didOutputFileExist;
	}

	@Override
	protected void cleanUpWorkingDirectory(FinalizerData data,
			FinalizerData workingData, File output) throws IOException {

		didOutputFileExist = output.exists();
		File audioTrack = CommonDirectoryManager.getDereferencedFile(workingData.getAudioTrack());
		didAudioFileExist = audioTrack.exists();

		File workingDir = CommonDirectoryManager.getDereferencedFile(workingData.getImageDirectory());
		if (workingDir.exists()) {
			inputFilesCopied = workingDir.list().length;
		}

		super.cleanUpWorkingDirectory(data, workingData, output);
	}

}
