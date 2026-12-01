/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.cli;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

import org.ldram.common.ldraw.util.LDrawParseIssue;
import org.ldram.l4p.api.L4PConfig;
import org.ldram.l4p.api.L4PConverter;
import org.ldram.l4p.api.L4PResult;

/**
 * Standalone CLI entry point for L4P, supporting L3P v1.4 command-line options
 * via Picocli.
 */
public final class L4PMain {

	private L4PMain() {
	}

	public static void main(String[] args) {
		int code = execute(args, System.out, System.err);
		if (code != 0) {
			System.exit(code);
		}
	}

	public static int execute(String[] args, PrintStream stdout, PrintStream stderr) {
		if (L4PCliParser.isHelpRequested(args)) {
			PrintWriter pw = new PrintWriter(new OutputStreamWriter(stdout, StandardCharsets.UTF_8), true);
			L4PCliParser.printUsage(pw);
			pw.flush();
			return 0;
		}

		L4PConfig config;
		try {
			config = L4PCliParser.parse(args);
		} catch (IllegalArgumentException e) {
			stderr.println("L4P Error: " + e.getMessage());
			return 2;
		}

		PrintStream infoOut = config.isStdoutRedirect() ? stdout : stderr;

		if (config.isUpdateCheckRequested()) {
			infoOut.println(
					"L4P v1.0 (Java white-room L3P v1.4 implementation). Online update check is not applicable.");
			if (config.getInputPath() == null && !config.isPrintPrimitives() && !config.isPrintColors()) {
				return 0;
			}
		}

		L4PConverter converter = new L4PConverter();
		try {
			L4PResult result = converter.convert(config);
			if (result.getTextOutput() != null) {
				stdout.print(result.getTextOutput());
			}
			for (LDrawParseIssue issue : result.getDiagnostics()) {
				if (issue.getSeverity() == LDrawParseIssue.Severity.ERROR
						|| (issue.getSeverity() == LDrawParseIssue.Severity.WARNING && config.getWarningLevel() >= 1)
						|| (issue.getSeverity() == LDrawParseIssue.Severity.INFO && config.getWarningLevel() >= 2)) {
					infoOut.println(issue.toString());
				}
			}
			if (config.isLaunchPovRequested()) {
				infoOut.println("Note: -pov direct GUI launch is not performed by L4P CLI; invoke POV-Ray directly"
						+ (result.getOutputFile() != null ? " on " + result.getOutputFile().getAbsolutePath() : "."));
			}
			if (result.getOutputFile() != null && result.isSuccess()) {
				infoOut.println("Wrote " + result.getOutputFile().getAbsolutePath());
			}
			return result.getExitCode();
		} catch (IOException | IllegalArgumentException e) {
			infoOut.println("L4P Error: " + e.getMessage());
			return 1;
		}
	}

}
