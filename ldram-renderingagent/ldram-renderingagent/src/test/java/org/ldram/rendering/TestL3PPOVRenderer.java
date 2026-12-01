/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.rendering;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.ldram.common.util.NativeCommandResults;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TestL3PPOVRenderer extends L3PPOVJobRenderer {

	@Getter
	@Setter
	public static class CommandParameters {
		private File executable;
		private List<String> commands;
		private String[] env;
	}

	private List<CommandParameters> paramList = new ArrayList<>();
	private boolean erroring;
	private String copySource;
	private String copyTarget;

	public TestL3PPOVRenderer(boolean erroring) {
		this.setErroring(erroring);
	}

	@Override
	protected NativeCommandResults runExternalCommand(List<String> commands,
			String[] envp) throws IOException {
		return this.runExternalCommand(null, commands, envp);
	}

	@Override
	protected NativeCommandResults runExternalCommand(File executable, List<String> commands,
			String[] envp) throws IOException {
		CommandParameters registryEntry = new CommandParameters();
		registryEntry.setExecutable(executable);
		registryEntry.setCommands(commands);
		registryEntry.setEnv(envp);

		paramList.add(registryEntry);

		NativeCommandResults retVal;
		if (this.isErroring()) {
			retVal = new NativeCommandResults(1, null, null, "Error", null);
		} else {
			retVal = new NativeCommandResults(0, "OK", null, null, null);
		}
		return retVal;
	}

	@Override
	protected void copyOutputFile(String povOutput, String outputImage) throws IOException {
		this.copySource = povOutput;
		this.copyTarget = outputImage;
	}

}
