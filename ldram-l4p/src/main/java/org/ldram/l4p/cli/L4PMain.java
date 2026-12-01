/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.cli;

import java.io.IOException;
import java.io.PrintStream;

import org.ldram.common.ldraw.util.LDrawParseIssue;
import org.ldram.l4p.api.L4PConfig;
import org.ldram.l4p.api.L4PConverter;
import org.ldram.l4p.api.L4PResult;

/**
 * Standalone CLI entry point for L4P, supporting L3P v1.4 command-line options.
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
		if (args == null || args.length == 0 || isHelpRequested(args)) {
			printUsage(stdout);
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
			infoOut.println("L4P v1.0 (Java white-room L3P v1.4 implementation). Online update check is not applicable.");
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

	private static boolean isHelpRequested(String[] args) {
		for (String arg : args) {
			if ("-h".equalsIgnoreCase(arg) || "--help".equalsIgnoreCase(arg) || "-?".equals(arg)
					|| "/?".equals(arg)) {
				return true;
			}
		}
		return false;
	}

	private static void printUsage(PrintStream out) {
		out.println("L4P v1.0 - LDraw to POV-Ray Converter (L3P v1.4 compatible)");
		out.println("Usage: l4p <input.ldr|mpd|dat> [output.pov] [options]");
		out.println("Options:");
		out.println("  -o                     Overwrite existing output file");
		out.println("  -ldd<dir>              LDraw library directory (overrides LDRAWDIR)");
		out.println("  -ldc<file> | -noldc    Custom ldconfig.ldr or disable ldconfig.ldr");
		out.println("  -cg<lat>,<lon>[,<r>]   Camera globe coordinates (default 30,45,0)");
		out.println("  -cc<x>,<y>,<z>         Camera Cartesian location");
		out.println("  -cla<x>,<y>,<z>        Camera look_at point");
		out.println("  -ca<angle>             Horizontal viewing angle (default 67.3801)");
		out.println("  -car<ratio>            Camera aspect ratio (default 1.3333)");
		out.println("  -cra<angle>            Camera roll angle in degrees");
		out.println("  -csky<x>,<y>,<z>       Camera sky vector (default 0,-1,0)");
		out.println("  -cpct<pct>             Camera percentage back");
		out.println("  -co[scale]             Orthographic camera");
		out.println("  -csa<deg> -csl -csr    Stereo camera angle and left/right mode");
		out.println("  -nc | -ic<file>        Suppress camera or include camera file");
		out.println("  -lg<lat>,<lon>[,<r>][,<col>]  Light globe position");
		out.println("  -lc<x>,<y>,<z>[,<col>]        Light Cartesian position");
		out.println("  -ld -lsl -nl -il<file>        Default lights, shadowless, none, or include");
		out.println("  -b[color]              Background color");
		out.println("  -f | -fg | -fw | -fc | -f<col>  Floor plane options");
		out.println("  -sw<width>             Seam width in LDU (default 0.5)");
		out.println("  -q<0..4>               Quality level (default 2)");
		out.println("  -bu                    Enable subtle surface bumps");
		out.println("  -ns                    Disable studs");
		out.println("  -c<color>              Default color for color 16");
		out.println("  -nop                   Disable POV primitive substitution");
		out.println("  -enp                   Exclude non-POV blocks (0 L3P IFNOTPOV)");
		out.println("  -sc | -scm             Enable StepClock animation");
		out.println("  -ib<file> -ie<file>    Include files at beginning / end");
		out.println("  -mp<ver>               Emit MegaPOV version header");
		out.println("  -check -w<n> -cpa<deg> Check model without generating .pov");
		out.println("  -pp [-check]           Print supported primitives or check P/");
		out.println("  -pc                    Print color table");
		out.println("  -stdout                Redirect informational/error messages to stdout");
	}

}
