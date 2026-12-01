/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.rendering;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.ldram.common.ldraw.util.LDrawFileWriter;
import org.ldram.common.util.Benchmarker;
import org.ldram.common.util.CommonDirectoryManager;
import org.ldram.common.util.NativeCommand;
import org.ldram.common.util.NativeCommandResults;
import org.ldram.rendering.instructions.RenderingJobInstructions;
import org.ldram.rendering.util.RenderingEnvironment;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class L3PPOVJobRenderer implements RenderJobHandler {

	// l3p Command Options
	private static final String CAMERA_GLOBE_POSITION_OPTION = "-cg";
	private static final String CAMERA_ASPECT_RATION_OPTION = "-car";
	private static final String LGEO_OPTION = "-lgeo";
	private static final String OVERWRITE_OPTION = "-o";
	private static final String FLOOR_OPTION = "-f";
	private static final String BACKGROUND_OPTION = "-b";
	private static final String BUMPS_OPTION = "-bu";
	private static final String SEAM_WIDTH_OPTION = "-sw";
	private static final String QUALITY_OPTION = "-q";
	private static final String LIGHT_GLOBE_POSITION_OPTION = "-lg";

	// POV Command options

	private static final String POV_OUTPUT_FILE_OPTION = "+o";
	private static final String POV_HEIGHT_OPTION = "+H";
	private static final String POV_WIDTH_OPTION = "+W";
	private static final String NO_DISPLAY_OPTION = "-D";
	private static final String NO_PAUSE_OPTION = "-P";
	private static final String EXIT_OPTION = "/EXIT";
	private static final String NO_RESTORE_OPTION = "/NR";
	private static final String RENDER_OPTION = "/RENDER";

	@Override
	public void performJob(RenderingJobInstructions instructions) {
		try {
			Benchmarker.start("Ensuring Dirs are valid");
			String tempPOVFile = this.getTempPovFileName(instructions, ".pov");
			File outputFile = CommonDirectoryManager.getDereferencedFile(instructions.getOutputImageFile());
			File parentDir = outputFile.getParentFile();
			if (!parentDir.exists()) {
				if (!parentDir.mkdirs()) {
					throw new IOException("Unable to create output file location " + parentDir.getAbsolutePath());
				}
			}
			Benchmarker.stop("Ensuring Dirs are valid");
			Benchmarker.start("Converting LDRAW to POV");
			this.createPOVFile(instructions, tempPOVFile);
			Benchmarker.stop("Converting LDRAW to POV");
			Benchmarker.start("Converting POV to PNG");
			String povOutput = this.getTempOutputImageFileName(instructions, ".png");
			this.renderPOVFile(tempPOVFile, povOutput, instructions);
			if (!new File(tempPOVFile).delete()) {
				log.warn("Unable to delete file {}; manual deletion might be necessary", tempPOVFile);
			}
			String outputImage = CommonDirectoryManager.getDereferencedFile(instructions.getOutputImageFile())
					.getCanonicalPath();
			Benchmarker.stop("Converting POV to PNG");
			this.maybeCopyOutputFile(povOutput, outputImage);

		} catch (Throwable e) {
			log.error("Error Rendering Job", e);
		}
	}

	protected void maybeCopyOutputFile(String povOutput, String outputImage) throws IOException {
		if (!povOutput.equals(outputImage)) {
			Benchmarker.start("Copying PNG to Output");
			this.copyOutputFile(povOutput, outputImage);
			Benchmarker.stop("Copying PNG to Output");
		}
	}

	protected void copyOutputFile(String povOutput, String outputImage) throws IOException {
		File tempOutput = new File(povOutput);
		File expectedOutput = new File(outputImage);
		if (tempOutput.exists()) {
			int remainingAttempts = 3;
			while (remainingAttempts > 0) {
				try {
					FileUtils.copyFile(tempOutput, expectedOutput);
					remainingAttempts = 0;
				} catch (IOException ioe) {
					--remainingAttempts;
					log.trace("Unable to copy image.  Network problems?  Attempts remaining: {}", remainingAttempts);
				}
			}
			FileUtils.delete(tempOutput);
		}
	}

	private void renderPOVFile(String inputPOVFile, String outputFile, RenderingJobInstructions instructions)
			throws IOException {
		List<String> commands = new java.util.ArrayList<String>();
		boolean isWindowsCommandStyle = RenderingEnvironment.isPOVRayCommandWindowsStyle();
		boolean isLinuxCommandStyle = RenderingEnvironment.isPOVRayCommandLinuxStyle();

		if (isWindowsCommandStyle) {
			commands.add(RENDER_OPTION);
		}
		commands.add(inputPOVFile);
		commands.add(POV_OUTPUT_FILE_OPTION + outputFile);

		commands.add(POV_HEIGHT_OPTION + instructions.getImageHeight());
		commands.add(POV_WIDTH_OPTION + instructions.getImageWidth());
		commands.add(NO_DISPLAY_OPTION);
		if (isWindowsCommandStyle) {
			commands.add(EXIT_OPTION);
			commands.add(NO_RESTORE_OPTION);
		} else if (isLinuxCommandStyle) {
			commands.add(NO_PAUSE_OPTION);
		}

		String povCommand = RenderingEnvironment.getPOVApplicationFileName();
		this.runExternalCommand(povCommand, commands, null);
	}

	private void createPOVFile(RenderingJobInstructions instructions, String outputPOVFileName) throws IOException {
		String defaultCameraGlobePosition = "45,45,0";
		String[] defaultLightGlobePositions = new String[] { "45,0,0", "30,120,0", "60,-120,0" };
		String LDRAWDIR = RenderingEnvironment.getLDrawDir();
		boolean shouldAddLGEOOption = false;

		List<String> commands = new java.util.ArrayList<String>();
		File ldrawFile = this.prepareLdrawFileForRendering(instructions);
		String ldrawFileName = ldrawFile.getCanonicalPath();
		commands.add(ldrawFileName);
		commands.add(outputPOVFileName);
		if (StringUtils.isBlank(instructions.getCameraCommands())) {
			commands.add(CAMERA_GLOBE_POSITION_OPTION + defaultCameraGlobePosition);
		} else {
			commands.addAll(this.decomposeCommands(instructions.getCameraCommands()));
		}
		for (String lightGlobePosition : defaultLightGlobePositions) {
			commands.add(LIGHT_GLOBE_POSITION_OPTION + lightGlobePosition);
		}
		if (!StringUtils.isEmpty(instructions.getFloorType())) {
			commands.add(FLOOR_OPTION + instructions.getFloorType());
		}
		if (!StringUtils.isEmpty(instructions.getBackgroundColor())) {
			commands.add(BACKGROUND_OPTION + instructions.getBackgroundColor());
		}
		commands.add(SEAM_WIDTH_OPTION + instructions.getSeamWidth());
		commands.add(QUALITY_OPTION + instructions.getQuality());
		commands.add(BUMPS_OPTION);

		// Round to 4 decimal places, then truncate to take the first three
		double aspectRatio = (double) instructions.getImageWidth() / (double) instructions.getImageHeight();
		String aspectRatioParam = LDrawFileWriter.doubleToPlaces(aspectRatio, 4);
		int dotIndex = aspectRatioParam.lastIndexOf('.');
		// If there's at least 4 decimal places after, take the first three
		if (dotIndex <= aspectRatioParam.length() - 5) {
			aspectRatioParam = aspectRatioParam.substring(0, aspectRatioParam.length() - 1);
		}

		commands.add(CAMERA_ASPECT_RATION_OPTION + aspectRatioParam);
		if (shouldAddLGEOOption) {
			commands.add(LGEO_OPTION);
		}
		commands.add(OVERWRITE_OPTION);

		String[] envp = new String[] { "LDRAWDIR=" + LDRAWDIR };

		String l3pFileName = RenderingEnvironment.getL3PApplicationFileName();
		this.runExternalCommand(l3pFileName, commands, envp);

		// If using a working directory, delete the ldraw file from it.
		if (!StringUtils.isBlank(RenderingEnvironment.getPOVWorkingDirectory()) && ldrawFile.exists()) {
			FileUtils.delete(ldrawFile);
		}
	}

	private boolean runExternalCommand(String commandFile, List<String> commands,
			String[] envp) throws IOException {

		NativeCommandResults results;
		if (commandFile.contains("/") || commandFile.contains("\\")) {
			// If a specific location for the command is specified, use it
			File command = new File(commandFile);
			results = this.runExternalCommand(command, commands, envp);
		} else {
			// Otherwise, assume that the command is on the path
			commands.add(0, commandFile);
			results = this.runExternalCommand(commands, envp);
		}

		if (results.getExitValue() != 0) {
			log.error("Error: {}", results.getErrorString());
			log.error("Output: {}", results.getOutputString());
			return false;
		} else {
			log.trace("Output: {}", results.getOutputString());
			log.trace("Error: {}", results.getErrorString());
			return true;
		}
	}

	protected NativeCommandResults runExternalCommand(List<String> commands, String[] envp) throws IOException {
		return NativeCommand.runExternalCommand(commands, envp);
	}

	protected NativeCommandResults runExternalCommand(File povFile, List<String> commands, String[] envp)
			throws IOException {
		return NativeCommand.runExternalCommand(povFile, commands, envp);
	}

	private Collection<String> decomposeCommands(String commands) {
		String[] options = commands.split(" ");
		return Arrays.asList(options);
	}

	private File prepareLdrawFileForRendering(RenderingJobInstructions instructions) throws IOException {
		String ldrawFileName = this.getLdrawFileName(instructions);
		File ldrawFile = new File(ldrawFileName);

		if (!StringUtils.isBlank(RenderingEnvironment.getPOVWorkingDirectory())) {
			File inputFile = CommonDirectoryManager.getDereferencedFile(instructions.getInputFileName());

			File parent = ldrawFile.getParentFile();
			if (!parent.exists()) {
				FileUtils.createParentDirectories(parent);
			}
			if (inputFile.exists()) {
				Benchmarker.start("Copying input to temp dir");
				FileUtils.copyFile(inputFile, ldrawFile);
				Benchmarker.stop("Copying input to temp dir");
			}
		}
		return ldrawFile;

	}

	private String getLdrawFileName(RenderingJobInstructions instructions) throws IOException {
		File inputFile = CommonDirectoryManager.getDereferencedFile(instructions.getInputFileName());
		if (StringUtils.isBlank(RenderingEnvironment.getPOVWorkingDirectory())) {
			return inputFile.getCanonicalPath();
		} else {
			File ldrawFile = CommonDirectoryManager.getSubfile(instructions.getInputFileName(),
					RenderingEnvironment.getPOVWorkingDirectory());
			return ldrawFile.getCanonicalPath();
		}
	}

	private String getTempPovFileName(RenderingJobInstructions instructions, String extension) throws IOException {
		if (StringUtils.isBlank(instructions.getTempPovFile())) {
			File inputFile = CommonDirectoryManager.getDereferencedFile(instructions.getInputFileName());
			String baseFileName = FilenameUtils.getBaseName(inputFile.getName());
			if (StringUtils.isBlank(RenderingEnvironment.getPOVWorkingDirectory())) {
				return new File(inputFile.getParentFile(), baseFileName + extension).getCanonicalPath();
			} else {
				return this.getWorkingDirectoryFile(baseFileName + extension);
			}
		} else {
			return CommonDirectoryManager.getDereferencedFile(instructions.getTempPovFile()).getCanonicalPath();
		}
	}

	private String getTempOutputImageFileName(RenderingJobInstructions instructions, String extension)
			throws IOException {
		if (StringUtils.isBlank(instructions.getPovOutputFile())) {
			File inputFile = CommonDirectoryManager.getDereferencedFile(instructions.getInputFileName());
			String baseFileName = FilenameUtils.getBaseName(inputFile.getName());
			if (StringUtils.isBlank(RenderingEnvironment.getPOVWorkingDirectory())) {
				if (StringUtils.isBlank(instructions.getOutputImageFile())) {
					return new File(inputFile.getParentFile(), baseFileName + extension).getCanonicalPath();
				} else {
					return CommonDirectoryManager.getDereferencedFile(instructions.getOutputImageFile()).getCanonicalPath();
				}
			} else {
				return this.getWorkingDirectoryFile(baseFileName + extension);
			}
		} else {
			return CommonDirectoryManager.getDereferencedFile(instructions.getPovOutputFile()).getCanonicalPath();
		}
	}

	private String getWorkingDirectoryFile(String fileName) throws IOException {
		return new File(RenderingEnvironment.getPOVWorkingDirectory(), fileName).getCanonicalPath();
	}

}
