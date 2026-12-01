/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.desktop;

import java.io.File;
import java.io.IOException;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;

import lombok.Getter;

public class LDRAMCommandLineIntepreter {

	@Getter
	private boolean userInterfaceGraphical;

	public LDRAMParameters buildDataFromCommandLine(String[] args) throws IOException, ParseException {
		Options options = this.buildOptions();
		CommandLineParser parser = new DefaultParser();
		CommandLine aLine = parser.parse(options, args);
		LDRAMParameters data = this.setOptions(aLine);
		return data;
	}

	private Options buildOptions() {
		// create the Options
		Options options = new Options();
		options.addOption("i", "image", false,
				"Triggers Image animation mode (moving flat images instead of 3d objects)");
		options.addOption("b", "buildDir", true,
				"the name of the build directory in which to generate LDRAW frame files.");
		options.addOption("r", "fps", true, "Frame Rate (Frames per second).");
		options.addOption("o", "outputDir", true,
				"The name of the directory in which to put the final frame image fles.");
		options.addOption("sf", "startFrame", true, "The frame number to start rendering at.  Deafults to 0");
		options.addOption("ef", "endFrame", true,
				"The frame number at which to end rendering.  Defaults to the last frame.");
		options.addOption("m", "movieFile", true, "The Name of the file to write as a movie file.");
		options.addOption("a", "audioFile", true, "The Name of the file to use as an audio file.");
		options.addOption("k", "keep", false, "Do not delete intermediate files.");
		options.addOption("g", "gui", false, "Use the graphical user interface.");
		options.addOption("sk", "skipFrame", true, "Only process every <x> frames.");
		options.addOption("rr", "remoteRender", true, "Remote Rendering instruction location.");
		options.addOption("h", "height", true, "The height in pixels of each frame.");
		options.addOption("w", "width", true, "The width in pixels of each frame.");

		return options;
	}

	private LDRAMParameters setOptions(CommandLine aLine) throws IOException {
		LDRAMParameters params = new LDRAMParameters();

		if (aLine.hasOption("b")) {
			String buildDirName = aLine.getOptionValue("b");
			params.setLDRAMFrameDirectory(new File(buildDirName));
		} else {
			params.setLDRAMFrameDirectory(new File("."));
		}
		if (aLine.hasOption("i")) {
			params.setImageMode(true);
		}
		if (aLine.hasOption("r")) {
			String frameRate = aLine.getOptionValue("r");
			params.setFramesPerSecond(Double.parseDouble(frameRate));
		}
		if (aLine.hasOption("o")) {
			String outputDirName = aLine.getOptionValue("o");
			params.setRenderedFrameDirectory(new File(outputDirName));
		}
		if (aLine.hasOption("sf")) {
			String value = aLine.getOptionValue("sf");
			Long startFrame = Long.valueOf(value);
			params.setStartRenderFrame(startFrame);
		}
		if (aLine.hasOption("ef")) {
			String value = aLine.getOptionValue("ef");
			Long endFrame = Long.valueOf(value);
			params.setEndRenderFrame(endFrame);
		}
		if (aLine.hasOption("m")) {
			params.setMovieFile(new File(aLine.getOptionValue("m")));
		}
		if (aLine.hasOption("a")) {
			params.setAudioTrack(new File(aLine.getOptionValue("a")));
		}
		if (aLine.hasOption("w")) {
			params.setImageWidth(Integer.parseInt(aLine.getOptionValue("w")));
		}
		if (aLine.hasOption("h")) {
			params.setImageHeight(Integer.parseInt(aLine.getOptionValue("h")));
		}
		if (aLine.hasOption("k")) {
			params.setKeepIntermediate(true);
		}
		if (aLine.hasOption("g")) {
			this.userInterfaceGraphical = true;
		}
		if (aLine.hasOption("rr")) {
			params.setRemoteRender(true);
			params.setRemoteRendererMonitorLocation(new File(aLine.getOptionValue("rr")));
		}
		if (aLine.hasOption("sk")) {
			String value = aLine.getOptionValue("sk");
			Long skipFrames = Long.valueOf(value);
			params.setSkipFrames(skipFrames);
		}
		String[] args = aLine.getArgs();
		if (!this.userInterfaceGraphical && (args == null || args.length == 0)) {
			throw new IOException("No input file given");
		}
		if (args != null && args.length > 0) {
			String inputFileName = args[0];
			params.setScript(new File(inputFileName));
		}
		return params;
	}

}
