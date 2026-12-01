/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.finalizer.ffmpeg;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.io.FileUtils;
import org.ldram.common.util.CommonDirectoryManager;
import org.ldram.common.util.NativeCommand;
import org.ldram.common.util.NativeCommandResults;
import org.ldram.finalizer.FinalizerJobHandler;
import org.ldram.finalizer.model.FinalizerData;
import org.ldram.finalizer.util.FinalizerEnvironment;

import lombok.extern.slf4j.Slf4j;

/**
 * This program takes a list of JPEG image files and convert them into a MP4
 * movie.
 */
@Slf4j
public class FfmpegFinalizer implements FinalizerJobHandler {

	@Override
	public void runJob(FinalizerData jobInstructions) {
		try {
			this.finalizeMovie(jobInstructions);
		} catch (IOException e) {
			log.error("Error finalizing movie: ", e);
		}
	}

	public boolean finalizeMovie(FinalizerData data) throws IOException {
		log.debug("Finalizing movie.  Instructions: {}", data);

		String workingDirectory = FinalizerEnvironment.getWorkingDirectory();
		FinalizerData workingData = data;
		boolean useWorkingData = false;
		if (workingDirectory != null) {
			workingData = this.buildWorkingData(data);
			log.debug("Using working data: {}", workingData);
			useWorkingData = true;
		}

		File output = CommonDirectoryManager.getDereferencedFile(workingData.getOutputFile());
		if (output.exists()) {
			FileUtils.delete(output);
		}

		List<String> inputOptions = FinalizerEnvironment.getFfmpgInputOptions();
		List<String> outputOptions = FinalizerEnvironment.getFfmpgOutputOptions();

		if (workingData.getFrameRate() > 0) {
			inputOptions.add("-r");
			inputOptions.add(String.valueOf(workingData.getFrameRate()));
		}
		if (workingData.getWidth() > 0 && workingData.getHeight() > 0) {
			inputOptions.add("-s");
			inputOptions.add(String.valueOf(workingData.getWidth()) + "x" + String.valueOf(workingData.getHeight()));
		}
		if (workingData.getImageFilePattern() != null) {
			inputOptions.add("-i");
			inputOptions.add(CommonDirectoryManager.getDereferencedFile(workingData.getImageDirectory()).getCanonicalPath()
					+ File.separator + workingData.getImageFilePattern());
		}
		if (workingData.getAudioTrack() != null) {
			inputOptions.add("-i");
			inputOptions.add(CommonDirectoryManager.getDereferencedFile(workingData.getAudioTrack()).getCanonicalPath());
		}

		outputOptions.add(output.getCanonicalPath());
		List<String> commands = new ArrayList<>();
		commands.addAll(inputOptions);
		commands.addAll(outputOptions);

		String ffmpegCommand = FinalizerEnvironment.getFfmpgCommand();
		NativeCommandResults results;
		if (ffmpegCommand.contains("/") || ffmpegCommand.contains("\\")) {
			// If a specific location for the ffmpeg command is specified, use it
			File ffmpeg = new File(ffmpegCommand);
			results = NativeCommand.runExternalCommand(ffmpeg, commands);
		} else {
			// Otherwise, assume that the command is on the path
			commands.add(0, ffmpegCommand);
			results = this.processCommand(commands);
		}

		boolean retVal = false;

		if (results.getExitValue() != 0) {
			log.error("Error: {}", results.getErrorString());
			log.error("Output: {}", results.getOutputString());
			retVal = false;
		} else {
			log.trace("Output: {}", results.getOutputString());
			log.trace("Error: {}", results.getErrorString());
			retVal = true;
		}

		if (useWorkingData) {
			this.cleanUpWorkingDirectory(data, workingData, output);

		}
		return retVal;
	}

	protected void cleanUpWorkingDirectory(FinalizerData data, FinalizerData workingData, File output)
			throws IOException {
		File finalOutput = CommonDirectoryManager.getDereferencedFile(data.getOutputFile());
		if (finalOutput != null && finalOutput.exists()) {
			log.debug("Pre-cleaning file {}", finalOutput.getCanonicalPath());
			FileUtils.delete(finalOutput);
		}
		if (finalOutput != null) {
			log.debug("Copying file {} to {}", output.getCanonicalPath(), finalOutput.getCanonicalPath());
			FileUtils.copyFile(output, finalOutput);
		} else {
			log.debug("Final output was null!  Not copying Working file, but deleting");
		}
		log.debug("Cleaning up file {} ", output.getCanonicalPath());
		FileUtils.delete(output);

		File workingDir = CommonDirectoryManager.getDereferencedFile(workingData.getImageDirectory());
		log.debug("Cleaning Directory {}", workingDir.getCanonicalPath());
		FileUtils.deleteDirectory(workingDir);

		File audioTrack = CommonDirectoryManager.getDereferencedFile(workingData.getAudioTrack());
		if (audioTrack != null && audioTrack.exists()) {
			log.debug("Cleaning File {}", audioTrack.getCanonicalPath());
			FileUtils.delete(audioTrack);
		}
	}

	private FinalizerData buildWorkingData(FinalizerData data) throws IOException {

		FinalizerData retVal = new FinalizerData();
		retVal.setAudioTrack(data.getAudioTrack());
		retVal.setFrameRate(data.getFrameRate());
		retVal.setHeight(data.getHeight());
		retVal.setImageDirectory(data.getImageDirectory());
		retVal.setImageFilePattern(data.getImageFilePattern());
		retVal.setOutputFile(data.getOutputFile());
		retVal.setSize(data.getSize());
		retVal.setWidth(data.getWidth());

		File workingDir = new File(FinalizerEnvironment.getWorkingDirectory());
		File imageDir = CommonDirectoryManager.getDereferencedFile(data.getImageDirectory());
		File newImageDir = new File(workingDir, imageDir.getName());
		log.debug("Copying image directory {} to working directory {}", imageDir.getCanonicalPath(),
				newImageDir.getCanonicalPath());
		FileUtils.copyDirectory(imageDir, newImageDir);
		retVal.setImageDirectory(newImageDir.getCanonicalPath());

		File output = CommonDirectoryManager.getDereferencedFile(data.getOutputFile());
		File newOutput = new File(workingDir, output.getName());
		retVal.setOutputFile(newOutput.getCanonicalPath());

		if (data.getAudioTrack() != null) {
			File audioTrack = CommonDirectoryManager.getDereferencedFile(data.getAudioTrack());
			File newAudioTrack = new File(workingDir, audioTrack.getName());
			log.debug("Copying audio track {} to working file {}", audioTrack.getCanonicalPath(),
					newAudioTrack.getCanonicalPath());
			FileUtils.copyFile(audioTrack, newAudioTrack);
			retVal.setAudioTrack(newAudioTrack.getCanonicalPath());
		}

		return retVal;
	}

	protected NativeCommandResults processCommand(List<String> commands) throws IOException {
		return NativeCommand.runExternalCommand(commands);
	}

}
