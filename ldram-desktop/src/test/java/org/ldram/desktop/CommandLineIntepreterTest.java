/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.desktop;

import java.io.File;
import java.io.IOException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import picocli.CommandLine;

public class CommandLineIntepreterTest {

	@Test
	public void testCommandLineWithNoOptions() {
		// Given a command line ""
		String[] argv = new String[] {};
		// When the Command line is parsed
		// Then an IOException is thrown
		Assertions.assertThrows(IOException.class,
				() -> new LDRAMCommandLineIntepreter().buildDataFromCommandLine(argv));
	}

	@Test
	public void testCommandLineWithOnlyInputFileSpecified() throws IOException {
		// Given a command line "MyScene.ldram"
		String[] argv = new String[] { "MyScene.ldram" };

		// When the Command line is parsed
		LDRAMParameters data = new LDRAMCommandLineIntepreter().buildDataFromCommandLine(argv);

		// Then the processing data build directory is the local directory
		Assertions.assertEquals(new File("."), data.getLDRAMFrameDirectory());

		// And the processing data is not in image mode
		Assertions.assertFalse(data.isImageMode());

		// And the frame rate is 30
		Assertions.assertEquals(30.0, data.getFramesPerSecond(), 0.00001);

		// And the output directory is null
		Assertions.assertNull(data.getRenderedFrameDirectory());

		// And the start render frame is null
		Assertions.assertNull(data.getStartRenderFrame());

		// And the end render frame is null
		Assertions.assertNull(data.getEndRenderFrame());

		// And the movie file is null
		Assertions.assertNull(data.getMovieFile());

		// And the audio track is null
		Assertions.assertNull(data.getAudioTrack());

		// And the keep intermediate files is false
		Assertions.assertFalse(data.isKeepIntermediate());

		// And the skipFrames is 1
		Assertions.assertEquals(Long.valueOf(1L), data.getSkipFrames());

		// And the input file name is "MyScene.ldram"
		Assertions.assertEquals(new File("MyScene.ldram"), data.getScript());
	}

	@Test
	public void testCommandLineWithAllOptions() throws IOException {
		// Given a command line with all short options
		String[] argv = new String[] {
					"-i",
					"-b",
					"/builds/ldram/test/",
					"-r",
					"60",
					"-o",
					"/builds/ldram/output",
					"-sf",
					"40",
					"-ef",
					"70",
					"-m",
					"/builds/ldram/movie.mp4",
					"-a",
					"/builds/ldram/audio.mp3",
					"-k",
					"-sk",
					"2",
					"-w",
					"1920",
					"-h",
					"1080",
					"-rr",
					"/builds/ldram/remote",
					"MyScene.ldram" };

		// When the Command line is parsed
		LDRAMParameters data = new LDRAMCommandLineIntepreter().buildDataFromCommandLine(argv);

		// Then all options are populated accurately
		Assertions.assertEquals(new File("/builds/ldram/test/"), data.getLDRAMFrameDirectory());
		Assertions.assertTrue(data.isImageMode());
		Assertions.assertEquals(60.0, data.getFramesPerSecond(), 0.00001);
		Assertions.assertEquals(new File("/builds/ldram/output"), data.getRenderedFrameDirectory());
		Assertions.assertEquals(Long.valueOf(40), data.getStartRenderFrame());
		Assertions.assertEquals(Long.valueOf(70), data.getEndRenderFrame());
		Assertions.assertEquals(new File("/builds/ldram/movie.mp4"), data.getMovieFile());
		Assertions.assertEquals(new File("/builds/ldram/audio.mp3"), data.getAudioTrack());
		Assertions.assertTrue(data.isKeepIntermediate());
		Assertions.assertEquals(Long.valueOf(2L), data.getSkipFrames());
		Assertions.assertEquals(1920, data.getImageWidth());
		Assertions.assertEquals(1080, data.getImageHeight());
		Assertions.assertTrue(data.isRemoteRender());
		Assertions.assertEquals(new File("/builds/ldram/remote"), data.getRemoteRendererMonitorLocation());
		Assertions.assertEquals(new File("MyScene.ldram"), data.getScript());
	}

	@Test
	public void testLongOptionsAndGuiMode() throws IOException {
		LDRAMCommandLineIntepreter interpreter = new LDRAMCommandLineIntepreter();
		LDRAMParameters data = interpreter.buildDataFromCommandLine(
				new String[] { "--gui", "--buildDir=/tmp/build", "--fps=24", "--startFrame=10" });

		Assertions.assertTrue(interpreter.isUserInterfaceGraphical());
		Assertions.assertEquals(new File("/tmp/build"), data.getLDRAMFrameDirectory());
		Assertions.assertEquals(24.0, data.getFramesPerSecond(), 0.00001);
		Assertions.assertEquals(Long.valueOf(10L), data.getStartRenderFrame());
		Assertions.assertNull(data.getScript());
	}

	@Test
	public void testUnknownOptionThrowsParameterException() {
		Assertions.assertThrows(CommandLine.ParameterException.class,
				() -> new LDRAMCommandLineIntepreter()
						.buildDataFromCommandLine(new String[] { "--unknown", "MyScene.ldram" }));
	}

}
