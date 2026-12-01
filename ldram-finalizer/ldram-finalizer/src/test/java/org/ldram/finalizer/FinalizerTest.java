/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.finalizer;

import java.io.File;
import java.io.IOException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.ldram.finalizer.model.FinalizerData;
import org.ldram.finalizer.util.FinalizerEnvironment;

import ch.qos.logback.classic.Level;

public class FinalizerTest {

	@RegisterExtension
	final LoggerExtension loggerExtension = new LoggerExtension();

	@Test
	public void testBasicFfmepgFinalizerCommandGeneration() throws IOException {
		ch.qos.logback.classic.Logger root = (ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory
				.getLogger(ch.qos.logback.classic.Logger.ROOT_LOGGER_NAME);
		root.setLevel(Level.TRACE);

		// Given a minimul set of Finalizer instructions
		FinalizerData data = new FinalizerData();
		data.setOutputFile("/test/output.mp4");

		// When the finalizer is invoked
		TestFfmpegFinalizer finalizer = new TestFfmpegFinalizer();
		finalizer.finalizeMovie(data);

		// Then the command generated is "ffmpeg -f image2 -vcodec libx264 -crf 25
		// -pix_fmt yuv420p -start_number 0 /test/output.mp4"
		File file = new File("/test/output.mp4");
		Assertions.assertEquals(
				"ffmpeg -f image2 -vcodec libx264 -crf 25 -pix_fmt yuv420p -start_number 0 " + file.getCanonicalPath(),
				finalizer.getCommand());

		// And the command outputs are logged
		Assertions.assertTrue(loggerExtension.containsMessageContaining("Output: OK"));
		Assertions.assertTrue(loggerExtension.containsMessageContaining("Error: null"));
	}

	@Test
	public void testCompleteFfmepgFinalizerCommandGeneration() throws IOException {
		ch.qos.logback.classic.Logger root = (ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory
				.getLogger(ch.qos.logback.classic.Logger.ROOT_LOGGER_NAME);
		root.setLevel(Level.TRACE);

		// Given a complete set of Finalizer instructions
		FinalizerData data = new FinalizerData();
		data.setOutputFile("/test/output.mp4");
		data.setFrameRate(30);
		data.setHeight(768);
		data.setImageDirectory("/test/images");
		data.setImageFilePattern("img00000");
		data.setAudioTrack("/test/audio.mp3");
		data.setWidth(1024);

		// When the finalizer is invoked
		TestFfmpegFinalizer finalizer = new TestFfmpegFinalizer();
		finalizer.finalizeMovie(data);

		// Then the command generated is "ffmpeg -f image2 -vcodec libx264 -crf 25
		// -pix_fmt yuv420p -start_number 0 -r 30 -s 1024x768 -i
		// /test/images/img00000 -i /test/audio.mp3 /test/output.mp4"
		File audioFile = new File("/test/audio.mp3");
		File outputFile = new File("/test/output.mp4");
		File imageFile = new File("/test/images/img00000");
		Assertions.assertEquals(
				"ffmpeg -f image2 -r 30 -s 1024x768 -i " + imageFile.getCanonicalPath() +
						" -i " + audioFile.getCanonicalPath() + " -vcodec libx264 -crf 25 -pix_fmt yuv420p -start_number 0 "
						+ outputFile.getCanonicalPath(),
				finalizer.getCommand());

		// And the command outputs are logged
		Assertions.assertTrue(loggerExtension.containsMessageContaining("Output: OK"));
		Assertions.assertTrue(loggerExtension.containsMessageContaining("Error: null"));
	}

	@Test
	public void testErroredFfmepgFinalizerCommandGeneration() throws IOException {
		// Given instructions
		FinalizerData data = new FinalizerData();
		data.setOutputFile("/test/output.mp4");

		// When the finalizer is invoked and encounters an error
		TestFfmpegFinalizer finalizer = new TestErrorFfmpegFinalizer();
		finalizer.finalizeMovie(data);

		// Then the command generated is
		Assertions.assertTrue(loggerExtension.containsMessageContaining("Output: Bad data"));
		Assertions.assertTrue(loggerExtension.containsMessageContaining("Error: Error encountered"));
	}

	@Test
	public void testWorkingDirectory() throws IOException {
		File testDir = TestUtil.createTestDir("testWorkingDirectory");

		// Given a complete set of Finalizer instructions
		FinalizerData data = new FinalizerData();
		data.setOutputFile(new File(testDir, "TestMovie.mp4").getCanonicalPath());
		data.setFrameRate(30);
		data.setHeight(1080);
		data.setImageDirectory(new File(testDir, "output").getCanonicalPath());
		data.setImageFilePattern("img%03d.png");
		data.setAudioTrack(new File(testDir, "test.wav").getCanonicalPath());
		data.setWidth(1920);

		// And a set of image files to finalize
		TestUtil.copyTestDataFolderContentsToDir("output", new File(testDir, "output"));
		TestUtil.copyTestDataResourceToDir("test.wav", testDir);

		// And a Finalizer working directory is specified
		File wd = TestUtil.createTestDir("testWorkingDirectoryWD");
		System.setProperty(FinalizerEnvironment.FINALIZER_WORKING_DIRECTORY, wd.getCanonicalPath());

		// When the finalizer is invoked
		TestFfmpegFinalizer finalizer = new TestFfmpegFinalizer("TestMovie.mp4", wd);
		finalizer.finalizeMovie(data);

		// Then the command generated is "ffmpeg -f image2 -vcodec libx264 -crf 25
		// -pix_fmt yuv420p -start_number 0 -r 30 -s 1980x1020 -i
		// /wd/output/img%03d.png -i /wd/test.wav /wd/TestMovie.mp4"
		File audioFile = new File(wd, "test.wav");
		File outputFile = new File(wd, "TestMovie.mp4");
		File imageFile = new File(wd, "output/img%03d.png");
		Assertions.assertEquals(
				"ffmpeg -f image2 -r 30 -s 1920x1080 -i " + imageFile.getCanonicalPath() +
						" -i " + audioFile.getCanonicalPath() + " -vcodec libx264 -crf 25 -pix_fmt yuv420p -start_number 0 "
						+ outputFile.getCanonicalPath(),
				finalizer.getCommand());

		// And the input files were copied to the working directory
		Assertions.assertEquals(4, finalizer.inputfilesCopied());

		// And the audio file was copied to the working directory
		Assertions.assertTrue(finalizer.didAudioFileExist());

		// And the output file was created in the output directory
		Assertions.assertTrue(finalizer.didOutputFileExist());

		// And the output file was copied to the final output
		Assertions.assertTrue(new File(testDir, "TestMovie.mp4").exists());

		// And the input files were deleted from the working directory
		Assertions.assertFalse(new File(wd, "output").exists());

		// And the audio file was deleted from the working directory
		Assertions.assertFalse(audioFile.exists());

		// And the output file was deleted from the working directory
		Assertions.assertFalse(outputFile.exists());

		// Cleanup
		TestUtil.deleteDir(testDir);
		TestUtil.deleteDir(wd);
		System.getProperties().remove(FinalizerEnvironment.FINALIZER_WORKING_DIRECTORY);
	}

}
