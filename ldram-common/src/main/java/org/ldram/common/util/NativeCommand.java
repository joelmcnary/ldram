/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2003-2005 Joel McNary
 */
package org.ldram.common.util;

import java.io.File;
import java.io.IOException;
import java.util.List;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class NativeCommand {

	private List<NativeCommandProcessListener> outputListeners = new java.util.ArrayList<NativeCommandProcessListener>();

	private List<NativeCommandProcessListener> errorListeners = new java.util.ArrayList<NativeCommandProcessListener>();

	public static NativeCommandResults runExternalCommand(File nativeExecutable, List<String> commands)
			throws IOException {
		return NativeCommand.runExternalCommand(nativeExecutable, commands, null);
	}

	public static NativeCommandResults runExternalCommand(File nativeExecutable, List<String> commands, String[] envp)
			throws IOException {
		return NativeCommand.runExternalCommand(nativeExecutable, commands, envp, null);
	}

	public static NativeCommandResults runExternalCommand(File nativeExecutable, List<String> commands, String[] envp,
			File workingDir) throws IOException {
		if (!nativeExecutable.exists()) {
			log.error("Could not find file {}", nativeExecutable);
			return null;
		}
		commands.add(0, nativeExecutable.getCanonicalPath());
		return NativeCommand.runExternalCommand(commands, envp, workingDir);
	}

	public static NativeCommandResults runExternalCommand(List<String> commands) throws IOException {
		return NativeCommand.runExternalCommand(commands, null);
	}

	public static NativeCommandResults runExternalCommand(List<String> commands, String[] envp) throws IOException {
		return NativeCommand.runExternalCommand(commands, null, null);
	}

	public static NativeCommandResults runExternalCommand(List<String> commands, String[] envp,
			File workingDir) throws IOException {
		NativeCommand aCommand = new NativeCommand();

		log.debug("Command: {}", String.join(" ", commands));

		NativeCommandResults retVal = aCommand.captureProcess(commands.toArray(new String[commands.size()]), envp,
				workingDir);
		log.debug("external processing done");

		return retVal;
	}

	/**
	 * captureProcess wraps a call to Runtime.getRuntime().exec() within a
	 * process that captures the Output and Error streams from the process.
	 *
	 * @param aCommand The command to pass to Runtime.getRuntime().exec()
	 *
	 * @return a String array where the first element is the process's output
	 *         stream and the second element is the process's error stream.
	 */
	public NativeCommandResults captureProcess(String aCommand) {
		try {
			final Process aProcess = Runtime.getRuntime().exec(aCommand);
			return this.postProcess(aProcess);
		} catch (Exception e) {
			log.error("Unhandled error", e);
			return null;
		}
	}

	public NativeCommandResults captureProcess(List<String> commands) {
		try {
			ProcessBuilder builder = new ProcessBuilder(commands);
			final Process aProcess = builder.start();
			return this.postProcess(aProcess);
		} catch (Exception e) {
			log.error("Unhandled error", e);
			return null;
		}
	}

	public NativeCommandResults captureProcess(String[] cmdarray) {
		try {
			final Process aProcess = Runtime.getRuntime().exec(cmdarray);
			return this.postProcess(aProcess);
		} catch (Exception e) {
			log.error("Unhandled error", e);

			return null;
		}
	}

	public NativeCommandResults captureProcess(String[] cmdarray, String[] envp) {
		try {
			final Process aProcess = Runtime.getRuntime().exec(cmdarray, envp);
			return this.postProcess(aProcess);
		} catch (Exception e) {
			log.error("Unhandled error", e);

			return null;
		}
	}

	public NativeCommandResults captureProcess(String[] cmdarray, String[] envp, java.io.File dir) {
		try {
			final Process aProcess = Runtime.getRuntime().exec(cmdarray, envp, dir);
			return this.postProcess(aProcess);
		} catch (Exception e) {
			log.error("Unhandled error", e);

			return null;
		}
	}

	public NativeCommandResults captureProcess(String cmd, String[] envp) {
		try {
			final Process aProcess = Runtime.getRuntime().exec(cmd, envp);
			return this.postProcess(aProcess);
		} catch (Exception e) {
			log.error("Unhandled error", e);

			return null;
		}
	}

	public NativeCommandResults captureProcess(String command, String[] envp, java.io.File dir) {
		try {
			final Process aProcess = Runtime.getRuntime().exec(command, envp, dir);
			return this.postProcess(aProcess);
		} catch (Exception e) {
			log.error("Unhandled error", e);

			return null;
		}
	}

	public boolean addOutputListener(NativeCommandProcessListener listener) {
		return this.outputListeners.add(listener);
	}

	public boolean removeOutputListener(NativeCommandProcessListener listener) {
		return this.outputListeners.remove(listener);
	}

	public boolean addErrorListener(NativeCommandProcessListener listener) {
		return this.errorListeners.add(listener);
	}

	public boolean removeErrorListener(NativeCommandProcessListener listener) {
		return this.errorListeners.remove(listener);
	}

	private NativeCommandResults postProcess(Process aProcess) throws InterruptedException {
		StringBuffer outputBuffer = new StringBuffer("");
		StringBuffer errorBuffer = new StringBuffer("");
		InputStreamEater outputEater = new InputStreamEater(aProcess.getInputStream(), outputBuffer,
				this.outputListeners);
		Thread outputPipeThread = new Thread(outputEater);
		outputPipeThread.setName("ProcessOutputPipe");

		InputStreamEater errorEater = new InputStreamEater(aProcess.getErrorStream(), errorBuffer, this.errorListeners);
		Thread errorPipeThread = new Thread(errorEater);
		errorPipeThread.setName("ProcessErrorPipe");
		outputPipeThread.start();
		errorPipeThread.start();
		aProcess.waitFor();

		return new NativeCommandResults(aProcess.exitValue(), outputEater.getOutput(), outputEater.getError(),
				errorEater.getOutput(),
				errorEater.getError());
	}
}
