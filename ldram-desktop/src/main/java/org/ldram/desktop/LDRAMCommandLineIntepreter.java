/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.desktop;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;

import lombok.Getter;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

public class LDRAMCommandLineIntepreter {

	@Command(name = "ldram", description = "LDRAM - LDraw Animation Maker")
	static class CliOptions {

		@Option(names = { "-i",
					"--image" }, description = "Triggers Image animation mode (moving flat images instead of 3d objects).")
		boolean imageMode;

		@Option(names = { "-b",
					"--buildDir" }, description = "The name of the build directory in which to generate LDRAW frame files.")
		File buildDir;

		@Option(names = { "-r", "--fps" }, description = "Frame Rate (Frames per second).")
		Double fps;

		@Option(names = { "-o",
					"--outputDir" }, description = "The name of the directory in which to put the final frame image files.")
		File outputDir;

		@Option(names = { "-sf", "--startFrame" }, description = "The frame number to start rendering at. Defaults to 0.")
		Long startFrame;

		@Option(names = { "-ef",
					"--endFrame" }, description = "The frame number at which to end rendering. Defaults to the last frame.")
		Long endFrame;

		@Option(names = { "-m", "--movieFile" }, description = "The name of the file to write as a movie file.")
		File movieFile;

		@Option(names = { "-a", "--audioFile" }, description = "The name of the file to use as an audio file.")
		File audioFile;

		@Option(names = { "-k", "--keep" }, description = "Do not delete intermediate files.")
		boolean keep;

		@Option(names = { "-g", "--gui" }, description = "Use the graphical user interface.")
		boolean gui;

		@Option(names = { "-sk", "--skipFrame" }, description = "Only process every <x> frames.")
		Long skipFrame;

		@Option(names = { "-rr", "--remoteRender" }, description = "Remote rendering instruction location.")
		File remoteRender;

		@Option(names = { "-h", "--height" }, description = "The height in pixels of each frame.")
		Integer height;

		@Option(names = { "-w", "--width" }, description = "The width in pixels of each frame.")
		Integer width;

		@Option(names = { "--help" }, usageHelp = true, description = "Display this help message.")
		boolean helpRequested;

		@Parameters(index = "0", arity = "0..1", paramLabel = "SCRIPT", description = "Input LDRAM animation script file.")
		File script;
	}

	@Getter
	private boolean userInterfaceGraphical;

	@Getter
	private boolean helpRequested;

	public LDRAMParameters buildDataFromCommandLine(String[] args) throws IOException {
		CliOptions options = new CliOptions();
		CommandLine cmd = new CommandLine(options);
		cmd.setPosixClusteredShortOptionsAllowed(false);
		cmd.parseArgs(args == null ? new String[0] : args);

		this.helpRequested = options.helpRequested;
		this.userInterfaceGraphical = options.gui;

		if (options.helpRequested) {
			return new LDRAMParameters();
		}

		return buildParameters(options);
	}

	public static void printUsage(PrintWriter out) {
		CommandLine cmd = new CommandLine(new CliOptions());
		cmd.usage(out);
	}

	private LDRAMParameters buildParameters(CliOptions options) throws IOException {
		LDRAMParameters params = new LDRAMParameters();

		if (options.buildDir != null) {
			params.setLDRAMFrameDirectory(options.buildDir);
		} else {
			params.setLDRAMFrameDirectory(new File("."));
		}
		if (options.imageMode) {
			params.setImageMode(true);
		}
		if (options.fps != null) {
			params.setFramesPerSecond(options.fps.doubleValue());
		}
		if (options.outputDir != null) {
			params.setRenderedFrameDirectory(options.outputDir);
		}
		if (options.startFrame != null) {
			params.setStartRenderFrame(options.startFrame);
		}
		if (options.endFrame != null) {
			params.setEndRenderFrame(options.endFrame);
		}
		if (options.movieFile != null) {
			params.setMovieFile(options.movieFile);
		}
		if (options.audioFile != null) {
			params.setAudioTrack(options.audioFile);
		}
		if (options.width != null) {
			params.setImageWidth(options.width.intValue());
		}
		if (options.height != null) {
			params.setImageHeight(options.height.intValue());
		}
		if (options.keep) {
			params.setKeepIntermediate(true);
		}
		if (options.remoteRender != null) {
			params.setRemoteRender(true);
			params.setRemoteRendererMonitorLocation(options.remoteRender);
		}
		if (options.skipFrame != null) {
			params.setSkipFrames(options.skipFrame);
		}
		if (!this.userInterfaceGraphical && options.script == null) {
			throw new IOException("No input file given");
		}
		if (options.script != null) {
			params.setScript(options.script);
		}
		return params;
	}

}
