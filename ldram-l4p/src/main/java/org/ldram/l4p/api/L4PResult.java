/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.api;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.ldram.common.ldraw.util.LDrawParseIssue;
import org.ldram.l4p.model.LoadedScene;

import lombok.Getter;

@Getter
public class L4PResult {

	private final int exitCode;
	private final File outputFile;
	private final LoadedScene scene;
	private final List<LDrawParseIssue> diagnostics;
	private final String textOutput;

	public L4PResult(int exitCode, File outputFile, LoadedScene scene, List<LDrawParseIssue> diagnostics,
			String textOutput) {
		this.exitCode = exitCode;
		this.outputFile = outputFile;
		this.scene = scene;
		this.diagnostics = diagnostics == null ? Collections.emptyList()
				: Collections.unmodifiableList(new ArrayList<>(diagnostics));
		this.textOutput = textOutput;
	}

	public boolean isSuccess() {
		return exitCode == 0;
	}

	public boolean hasErrors() {
		for (LDrawParseIssue issue : diagnostics) {
			if (issue.getSeverity() == LDrawParseIssue.Severity.ERROR) {
				return true;
			}
		}
		return false;
	}

	public int getErrorCount() {
		int count = 0;
		for (LDrawParseIssue issue : diagnostics) {
			if (issue.getSeverity() == LDrawParseIssue.Severity.ERROR) {
				count++;
			}
		}
		return count;
	}

	public int getWarningCount() {
		int count = 0;
		for (LDrawParseIssue issue : diagnostics) {
			if (issue.getSeverity() == LDrawParseIssue.Severity.WARNING) {
				count++;
			}
		}
		return count;
	}

}
