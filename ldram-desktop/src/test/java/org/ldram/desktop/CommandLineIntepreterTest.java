/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.desktop;

import java.io.File;
import java.io.IOException;

import org.apache.commons.cli.ParseException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class CommandLineIntepreterTest {

	@Test
	public void testCommandLineWithNoOptions() {
		// Given a command line ""
		String[] argv = new String[] {};
		// When the Command line is parsed
		Throwable t = null;
		try {
			new LDRAMCommandLineIntepreter().buildDataFromCommandLine(argv);
		} catch (IOException | ParseException e) {
			t = e;
		}

		// Then an error is Thrown
		Assertions.assertNotNull(t);
	}

	@Test
	public void testCommandLineWithOnlyInputFileSpecified() throws IOException, ParseException {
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
	public void testCommandLineWithAllOptions() throws IOException, ParseException {

		// Given a command line "-i -b /builds/ldram/test/ -r 60 -o
		// /builds/ldram/output -sf 40 -ef 70 -m /builds/ldram/movie.mp4 -a
		// /builds/ldram/audio.mp3 -k -sk 2 MyScene.ldram"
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
					"MyScene.ldram" };

		// When the Command line is parsed
		LDRAMParameters data = new LDRAMCommandLineIntepreter().buildDataFromCommandLine(argv);

		// Then the processing data build directory is "/builds/ldram/test/"
		Assertions.assertEquals(new File("/builds/ldram/test/"), data.getLDRAMFrameDirectory());

		// And the processing data is in image mode
		Assertions.assertTrue(data.isImageMode());

		// And the frame rate is 60
		Assertions.assertEquals(60.0, data.getFramesPerSecond(), 0.00001);

		// And the output directory is "/builds/ldram/output"
		Assertions.assertEquals(new File("/builds/ldram/output"), data.getRenderedFrameDirectory());

		// And the start render frame is 40
		Assertions.assertEquals(Long.valueOf(40), data.getStartRenderFrame());

		// And the end render frame is null
		Assertions.assertEquals(Long.valueOf(70), data.getEndRenderFrame());

		// And the movie file is "/builds/ldram/movie.mp4"
		Assertions.assertEquals(new File("/builds/ldram/movie.mp4"), data.getMovieFile());

		// And the audio track is "/builds/ldram/audio.mp3"
		Assertions.assertEquals(new File("/builds/ldram/audio.mp3"), data.getAudioTrack());

		// And the keep intermediate files is true
		Assertions.assertTrue(data.isKeepIntermediate());

		// And the skipFrames is 2
		Assertions.assertEquals(Long.valueOf(2L), data.getSkipFrames());

		// And the input file name is "MyScene.ldram"
		Assertions.assertEquals(new File("MyScene.ldram"), data.getScript());
	}

}
