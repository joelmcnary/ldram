/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.common.ldraw.util;

import lombok.Getter;

@Getter
public class LDrawParseIssue {

	public enum Severity {
		INFO, WARNING, ERROR
	}

	private final String fileName;
	private final int lineNumber;
	private final Severity severity;
	private final String message;
	private final String rawLine;

	public LDrawParseIssue(String fileName, int lineNumber, Severity severity, String message, String rawLine) {
		this.fileName = fileName;
		this.lineNumber = lineNumber;
		this.severity = severity;
		this.message = message;
		this.rawLine = rawLine;
	}

	@Override
	public String toString() {
		return severity + " [" + fileName + ":" + lineNumber + "] " + message;
	}

}
