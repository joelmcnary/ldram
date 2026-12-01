/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.common;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.ldram.common.jobmonitor.DirectoryJobMonitor;

/**
 * Unit test for simple App.
 */
public class DirectoryMonitorTest {

	@RegisterExtension
	final LoggerExtension loggerExtension = new LoggerExtension();

	@Test
	public void testSingleFileProcessed() throws IOException {
		// Given a directory with two instruction files
		File dir = TestUtil.createTestDir("./testSingleFileProcessed");
		TestInstructions instructionsSet = CommonsTestUtil.getDirectoryInstructions();
		File instructions1 = CommonsTestUtil.writeInstructionsToFile(instructionsSet, dir, "Instructions1"
				+ CommonsTestUtil.TEST_INSTRUCTIONS_EXTENSION);
		File instructions2 = CommonsTestUtil.writeInstructionsToFile(instructionsSet, dir, "Instructions2"
				+ CommonsTestUtil.TEST_INSTRUCTIONS_EXTENSION);

		// When the process monitors the directory
		DirectoryJobMonitor<TestInstructions, TestDirectoryJobHandler> monitor = CommonsTestUtil.getDirectoryMonitor(dir);
		monitor.monitorForJob();

		// Then only one file is processed
		int fileCount = 0;
		if (instructions1.exists()) {
			++fileCount;
		}
		if (instructions2.exists()) {
			++fileCount;
		}
		assertTrue(fileCount == 1);

		// Cleanup
		TestUtil.deleteDir(dir);
	}

	@Test
	public void testMultipleFilesProcessed() throws IOException {
		// Given a directory with three instruction files
		File dir = TestUtil.createTestDir("./testMultipleFilesProcessed");
		TestInstructions instructionsSet = CommonsTestUtil.getDirectoryInstructions();
		File instructions1 = CommonsTestUtil.writeInstructionsToFile(instructionsSet, dir, "Instructions1"
				+ CommonsTestUtil.TEST_INSTRUCTIONS_EXTENSION);
		File instructions2 = CommonsTestUtil.writeInstructionsToFile(instructionsSet, dir, "Instructions2"
				+ CommonsTestUtil.TEST_INSTRUCTIONS_EXTENSION);
		File instructions3 = CommonsTestUtil.writeInstructionsToFile(instructionsSet, dir, "Instructions3"
				+ CommonsTestUtil.TEST_INSTRUCTIONS_EXTENSION);

		// When the monitor is set to pick up 2 jobs
		DirectoryJobMonitor<TestInstructions, TestDirectoryJobHandler> monitor = CommonsTestUtil.getDirectoryMonitor(dir);
		monitor.setMaxJobsToProcess(2);

		// And the process monitors the directory
		monitor.monitorForJob();

		// Then only two files are processed
		int fileCount = 0;
		if (instructions1.exists()) {
			++fileCount;
		}
		if (instructions2.exists()) {
			++fileCount;
		}
		if (instructions3.exists()) {
			++fileCount;
		}
		assertTrue(fileCount == 1);

		// Cleanup
		TestUtil.deleteDir(dir);
	}

	@Test
	public void testIndefiniteProcessing() throws IOException {
		// Given a directory with four instruction files
		File dir = TestUtil.createTestDir("./testIndefiniteProcessing");
		TestInstructions instructionsSet = CommonsTestUtil.getDirectoryInstructions();
		final File instructions1 = CommonsTestUtil.writeInstructionsToFile(instructionsSet, dir, "Instructions1"
				+ CommonsTestUtil.TEST_INSTRUCTIONS_EXTENSION);
		final File instructions2 = CommonsTestUtil.writeInstructionsToFile(instructionsSet, dir, "Instructions2"
				+ CommonsTestUtil.TEST_INSTRUCTIONS_EXTENSION);
		final File instructions3 = CommonsTestUtil.writeInstructionsToFile(instructionsSet, dir, "Instructions3"
				+ CommonsTestUtil.TEST_INSTRUCTIONS_EXTENSION);
		final File instructions4 = CommonsTestUtil.writeInstructionsToFile(instructionsSet, dir, "Instructions4"
				+ CommonsTestUtil.TEST_INSTRUCTIONS_EXTENSION);

		// When the monitor is set to run indefinately
		final DirectoryJobMonitor<TestInstructions, TestDirectoryJobHandler> monitor = CommonsTestUtil
				.getDirectoryMonitor(dir);
		monitor.setMaxJobsToProcess(0);
		final int[] fileCount = new int[] { 4 };

		Runnable monitorMonitor = new Runnable() {

			@Override
			public void run() {
				long timeout = 30000;
				long start = System.currentTimeMillis();
				while (fileCount[0] != 0 && System.currentTimeMillis() < start + timeout) {
					int localFileCount = 0;
					if (instructions1.exists()) {
						++localFileCount;
					}
					if (instructions2.exists()) {
						++localFileCount;
					}
					if (instructions3.exists()) {
						++localFileCount;
					}
					if (instructions4.exists()) {
						++localFileCount;
					}
					fileCount[0] = localFileCount;
					if (fileCount[0] > 0) {
						try {
							Thread.sleep(500);
						} catch (InterruptedException e) {
							e.printStackTrace();
						}
					}
				}

				monitor.halt();
			}
		};
		new Thread(monitorMonitor).start();

		// And the process monitors the directory
		monitor.monitorForJob();

		// Then all the files are processed
		assertTrue(fileCount[0] == 0);

		// Cleanup
		TestUtil.deleteDir(dir);
	}

	@Test
	public void testMonitorWaitsForFile() throws IOException, InterruptedException {
		// Given a directory with no instruction files
		File dir = TestUtil.createTestDir("./testMonitorWaitsForFile");

		// When the process monitors the directory
		DirectoryJobMonitor<TestInstructions, TestDirectoryJobHandler> monitor = CommonsTestUtil.getDirectoryMonitor(dir);
		Thread processThread = CommonsTestUtil.getProcessThread(monitor);
		processThread.start();

		// And five seconds have passed
		Thread.sleep(5000);

		// And a file gets written to the directory
		TestInstructions instructionsSet = CommonsTestUtil.getDirectoryInstructions();
		File instructions1 = CommonsTestUtil.writeInstructionsToFile(instructionsSet, dir, "Instructions1"
				+ CommonsTestUtil.TEST_INSTRUCTIONS_EXTENSION);

		// Then the file is processed
		processThread.join(10000);
		assertFalse(processThread.isAlive());
		assertFalse(instructions1.exists());

		// Cleanup
		TestUtil.deleteDir(dir);
	}

	@Test
	public void testThreeMonitorsWaitAndDontFight() throws IOException, InterruptedException {
		// Given a directory with no instruction files
		File dir = TestUtil.createTestDir("./testThreeMonitorsWaitAndDontFight");

		// When three processes monitors the directory
		DirectoryJobMonitor<TestInstructions, TestDirectoryJobHandler> monitor1 = CommonsTestUtil
				.getDirectoryMonitor(dir);
		Thread processThread1 = CommonsTestUtil.getProcessThread(monitor1);

		DirectoryJobMonitor<TestInstructions, TestDirectoryJobHandler> monitor2 = CommonsTestUtil
				.getDirectoryMonitor(dir);
		Thread processThread2 = CommonsTestUtil.getProcessThread(monitor2);

		DirectoryJobMonitor<TestInstructions, TestDirectoryJobHandler> monitor3 = CommonsTestUtil
				.getDirectoryMonitor(dir);
		Thread processThread3 = CommonsTestUtil.getProcessThread(monitor3);

		processThread1.start();
		processThread2.start();
		processThread3.start();

		// And five seconds have passed
		Thread.sleep(5000);

		// And three file get written to the directory
		TestInstructions instructionsSet = CommonsTestUtil.getDirectoryInstructions();
		File instructions1 = CommonsTestUtil.writeInstructionsToFile(instructionsSet, dir, "Instructions1"
				+ CommonsTestUtil.TEST_INSTRUCTIONS_EXTENSION);

		File instructions2 = CommonsTestUtil.writeInstructionsToFile(instructionsSet, dir, "Instructions2"
				+ CommonsTestUtil.TEST_INSTRUCTIONS_EXTENSION);

		File instructions3 = CommonsTestUtil.writeInstructionsToFile(instructionsSet, dir, "Instructions3"
				+ CommonsTestUtil.TEST_INSTRUCTIONS_EXTENSION);

		// Then each process has finished
		processThread1.join(10000);
		processThread2.join(10000);
		processThread3.join(10000);

		assertFalse(processThread1.isAlive());
		assertFalse(processThread2.isAlive());
		assertFalse(processThread3.isAlive());

		// And each instruction file has been removed

		assertFalse(instructions1.exists());
		assertFalse(instructions2.exists());
		assertFalse(instructions3.exists());

		// Cleanup
		TestUtil.deleteDir(dir);
	}

	@Test
	public void testTwoMonitorsButOnlyOneFile() throws IOException, InterruptedException {
		// Given a directory with no instruction files
		File dir = TestUtil.createTestDir("./testTwoMonitorsButOnlyOneFile");

		// When two processes monitor the directory
		DirectoryJobMonitor<TestInstructions, TestDirectoryJobHandler> monitor1 = CommonsTestUtil
				.getDirectoryMonitor(dir);
		Thread processThread1 = CommonsTestUtil.getProcessThread(monitor1);

		DirectoryJobMonitor<TestInstructions, TestDirectoryJobHandler> monitor2 = CommonsTestUtil
				.getDirectoryMonitor(dir);
		Thread processThread2 = CommonsTestUtil.getProcessThread(monitor2);

		processThread1.start();
		processThread2.start();

		// And five seconds have passed
		Thread.sleep(5000);

		// And one file get written to the directory
		TestInstructions instructionsSet = CommonsTestUtil.getDirectoryInstructions();
		File instructions1 = CommonsTestUtil.writeInstructionsToFile(instructionsSet, dir, "Instructions1"
				+ CommonsTestUtil.TEST_INSTRUCTIONS_EXTENSION);

		// Then only one process has finished
		processThread1.join(5000);
		processThread2.join(5000);

		List<Thread> liveProcesses = new ArrayList<>();
		if (processThread1.isAlive()) {
			liveProcesses.add(processThread1);
		}
		if (processThread2.isAlive()) {
			liveProcesses.add(processThread2);
		}

		assertTrue(liveProcesses.size() == 1);

		// And each instruction file has been removed

		assertFalse(instructions1.exists());

		// Cleanup
		TestUtil.deleteDir(dir);
	}

	@Test
	public void testLockRespect() throws IOException {
		// Given a directory with two instruction files
		File dir = TestUtil.createTestDir("./testLockRespect");
		TestInstructions instructionsSet = CommonsTestUtil.getDirectoryInstructions();
		File instructions1 = CommonsTestUtil.writeInstructionsToFile(instructionsSet, dir, "Instructions1"
				+ CommonsTestUtil.TEST_INSTRUCTIONS_EXTENSION);

		File instructions2 = CommonsTestUtil.writeInstructionsToFile(instructionsSet, dir, "Instructions2"
				+ CommonsTestUtil.TEST_INSTRUCTIONS_EXTENSION);

		// and one of them is locked

		File instructionsLock = new File(dir, "Instructions1"
				+ CommonsTestUtil.TEST_INSTRUCTIONS_EXTENSION
				+ DirectoryJobMonitor.LOCK_FILE_EXTENSION);
		Files.createFile(instructionsLock.toPath());

		// When the process monitors the directory
		DirectoryJobMonitor<TestInstructions, TestDirectoryJobHandler> monitor = CommonsTestUtil.getDirectoryMonitor(dir);
		monitor.monitorForJob();

		// Then the unlocked file is processed
		assertTrue(instructions1.exists());
		assertFalse(instructions2.exists());

		// Cleanup
		TestUtil.deleteDir(dir);
	}

	@Test
	public void testMonitorFailsOnNonExistantDirectory() throws IOException, InterruptedException {
		// Given a directory name for which a corresponding directory does not
		// exist
		File dir = new File("./testMonitorFailsOnNonExistantDirectory");
		TestUtil.deleteDir(dir);

		// When the process monitors the directory
		DirectoryJobMonitor<TestInstructions, TestDirectoryJobHandler> monitor = CommonsTestUtil.getDirectoryMonitor(dir);
		monitor.monitorForJob();

		// Then an error is logged indicating that the directory does not exist.
		assertTrue(loggerExtension.containsMessageContaining("Directory specified for monitoring", "does not exist"));

		// No Cleanup needed
	}

	@Test
	public void testMonitorFailsOnFileSpecifiedAsDirectory() throws IOException, InterruptedException {
		// Given a directory which contains a file
		File dir = TestUtil.createTestDir("./testMonitorFailsOnFileSpecifiedAsDirectory");
		File tempFile = new File(dir, "NotARealFile.txt");
		Files.writeString(tempFile.toPath(), "Some Data", StandardOpenOption.CREATE);

		// When the process monitors the file inside the directory
		DirectoryJobMonitor<TestInstructions, TestDirectoryJobHandler> monitor = CommonsTestUtil
				.getDirectoryMonitor(tempFile);
		monitor.monitorForJob();

		// Then an error is logged indicating that the specified directory is a
		// file
		assertTrue(loggerExtension.containsMessageContaining("File specified for monitoring", "is not a directory."));

		// Cleanup
		TestUtil.deleteDir(dir);
	}

	@Test
	public void testMonitorFailsOnBadInstructionsFile() throws IOException, InterruptedException {
		// Given a directory which a file that is not a valid instructions file
		File dir = TestUtil.createTestDir("./testMonitorFailsOnBadInstructionsFile");
		File tempFile = new File(dir, "NotARealFile" + CommonsTestUtil.TEST_INSTRUCTIONS_EXTENSION);
		Files.writeString(tempFile.toPath(), "Some Data", StandardOpenOption.CREATE);

		// When the process monitors the file inside the directory
		DirectoryJobMonitor<TestInstructions, TestDirectoryJobHandler> monitor = CommonsTestUtil.getDirectoryMonitor(dir);
		monitor.monitorForJob();

		// Then an error is logged indicating that the specified directory is a
		// file
		assertTrue(loggerExtension.containsMessageContaining("Unable to read instructions from file"));

		// Cleanup
		TestUtil.deleteDir(dir);
	}

	@Test
	public void testForLockFileDeletion() throws IOException {
		// Given a directory with an instruction file
		File dir = TestUtil.createTestDir("./testForLockFileDeletion");
		TestInstructions instructionsSet = CommonsTestUtil.getDirectoryInstructions();
		File instructions1 = CommonsTestUtil.writeInstructionsToFile(instructionsSet, dir, "Instructions1"
				+ CommonsTestUtil.TEST_INSTRUCTIONS_EXTENSION);

		// When the process monitors the directory, processes, and terminates
		TestUtil.buildAndExecuteMonitorProcess(TestDirectoryListener.class,
				List.of("-D" + TestDirectoryListener.TEST_MONITOR_DIRECTORY + "=" + dir.getCanonicalPath()),
				null);

		// Then the file is processed
		assertFalse(instructions1.exists());

		// and the lock file that was used to lock it does not exist
		File instructionsLock = new File(dir, "Instructions1" + CommonsTestUtil.TEST_INSTRUCTIONS_EXTENSION
				+ DirectoryJobMonitor.LOCK_FILE_EXTENSION);
		assertFalse(instructionsLock.exists());

		// Cleanup
		TestUtil.deleteDir(dir);
	}

}
