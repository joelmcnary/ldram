/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.common.jobmonitor;

import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DirectoryJobMonitor<T, Q extends JobHandler<T>> implements JobMonitor<T, Q> {

	private Q handler;
	private String instructionsExtension;
	private long monitorThreadSleepTime;
	private String directoryToMonitor;
	private Class<T> typeClass;
	private File currentLockFile;

	@Getter
	@Setter
	private int maxJobsToProcess;
	private int jobsProcessed = 0;

	private boolean monitorActive;

	public static final String LOCK_FILE_EXTENSION = ".lck";

	public DirectoryJobMonitor(String directoryToMonitor, long monitorThreadSleepTime, int maxJobsToProcess,
			String instructionsExtension,
			Q handler, Class<T> typeClass) {
		this.instructionsExtension = instructionsExtension;
		this.handler = handler;
		this.directoryToMonitor = directoryToMonitor;
		this.monitorThreadSleepTime = monitorThreadSleepTime;
		this.typeClass = typeClass;
		this.maxJobsToProcess = maxJobsToProcess;
	}

	public void halt() {
		monitorActive = false;
	}

	@Override
	public void monitorForJob() {
		log.debug("Monitoring Directory {}", directoryToMonitor);
		monitorActive = true;
		while (monitorActive) {
			try {
				T instructions = null;
				if (directoryToMonitor != null) {
					instructions = readInstructionsFromDirectory(directoryToMonitor);
				}
				if (instructions != null) {
					handler.runJob(instructions);
				}
				monitorActive = this.attemptLockFileDeletion();
				if (maxJobsToProcess > 0) {
					++jobsProcessed;
					monitorActive = monitorActive && jobsProcessed < maxJobsToProcess;
				}
			} catch (Throwable t) {
				log.error("Unhandled exception: ", t);
				monitorActive = this.attemptLockFileDeletion();
			}
		}
	}

	private boolean attemptLockFileDeletion() {
		boolean fileGone = true;
		if (currentLockFile != null) {
			fileGone = currentLockFile.delete();
			if (!fileGone) {
				log.error("Unable to delete lock file {}.  Terminating; Terminating VM may delete the file.",
						currentLockFile.getAbsolutePath());
				currentLockFile.deleteOnExit();
			}
		}
		return fileGone;
	}

	private T readInstructionsFromDirectory(
			String directoryToMonitor) {
		File directory = new File(directoryToMonitor);

		if (!directory.exists()) {
			log.error(
					"Directory specified for monitoring ({}) does not exist",
					directoryToMonitor);
			return null;
		}

		if (!directory.isDirectory()) {
			log.error(
					"File specified for monitoring ({}) is not a directory.  Please specify a directory",
					directoryToMonitor);
			return null;
		}
		File instructionsFile = this.monitorForJobFromDirectory(directory);
		T retVal = null;
		if (instructionsFile != null) {
			retVal = this
					.readInstructionsFromFile(instructionsFile);
			if (!instructionsFile.delete()) {
				log.error(
						"Unable to delete file {} after reading instructions from it.  Will not process; releasing lock",
						instructionsFile.getAbsolutePath());
				retVal = null;
			}
		}
		return retVal;
	}

	private File monitorForJobFromDirectory(File directory) {
		File retVal = null;
		while (retVal == null && monitorActive) {

			retVal = this.maybeGrabAvailableInstructionsFile(directory);

			if (retVal == null) {
				try {
					Thread.sleep(this.monitorThreadSleepTime);
				} catch (InterruptedException e) {
					log.warn(
							"Monitor was woken from sleep.  Checking for job ahead of schedule.");
					log.warn("Cause: ", e);
				}
			}
		}
		return retVal;
	}

	private File maybeGrabAvailableInstructionsFile(File directory) {
		// Read instruction files from the directory
		File[] list = directory.listFiles(new FilenameFilter() {

			@Override
			public boolean accept(File dir, String name) {
				return name != null && name.endsWith(instructionsExtension);
			}
		});

		if (list != null) {
			// Iterate through the list. Return the first one we could acquire a
			// lock on.
			for (int index = 0; index < list.length; index++) {
				if (this.acquireLock(directory.toPath(), list[index])) {
					return list[index];
				}
			}
		}

		return null;
	}

	private boolean acquireLock(Path parentDir, File file) {
		try {
			// Lock the file. If the lock already exists, this will fail.
			Path retVal = Files.createFile(parentDir.resolve(file.getName() + LOCK_FILE_EXTENSION));
			currentLockFile = retVal.toFile();
			return true;
		} catch (IOException e) {
			Path attemptedFilePath = parentDir.resolve(file.getName() + ".lck");
			log.debug("Failed to acquire semaphore file {}.  Assuming another process grabbed it first.",
					attemptedFilePath.toString());
			log.debug("Actual cause: ", e);
			return false;
		}
	}

	private T readInstructionsFromFile(
			File instructionsFile) {
		ObjectMapper mapper = new ObjectMapper();
		T retVal;
		try {
			retVal = mapper.readValue(instructionsFile,
					typeClass);
		} catch (IOException e) {
			log.error("Unable to read instructions from file {}",
					instructionsFile.getAbsolutePath());
			log.error("Cause: ", e);
			retVal = null;
		}
		return retVal;
	}

}
