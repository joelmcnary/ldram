/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.util.ldraw;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

import org.ldram.common.ldraw.util.MathFunctions;

/**
 * A utility to clean up the coordinates of a LDRAW File
 * 
 * @author Joel
 */
public class LDrawFileCleaner {

	public static class LineCommand {

		public int command;
		public int colour;
		public double x1;
		public double y1;
		public double z1;
		public double x2;
		public double y2;
		public double z2;
		public double x3;
		public double y3;
		public double z3;
		public double x4;
		public double y4;
		public double z4;

		public LineCommand(String[] segments) {
			command = Integer.parseInt(segments[0]);
			colour = Integer.parseInt(segments[1]);
			x1 = Double.parseDouble(segments[2]);
			y1 = Double.parseDouble(segments[3]);
			z1 = Double.parseDouble(segments[4]);
			x2 = Double.parseDouble(segments[5]);
			y2 = Double.parseDouble(segments[6]);
			z2 = Double.parseDouble(segments[7]);
			x3 = Double.parseDouble(segments[8]);
			y3 = Double.parseDouble(segments[9]);
			z3 = Double.parseDouble(segments[10]);
			x4 = Double.parseDouble(segments[11]);
			y4 = Double.parseDouble(segments[12]);
			z4 = Double.parseDouble(segments[13]);
		}

		public String toString() {
			StringBuffer aBuffer = new StringBuffer("");
			this.appendToBuffer(aBuffer, command);
			this.appendToBuffer(aBuffer, colour);
			this.appendToBuffer(aBuffer, x1);
			this.appendToBuffer(aBuffer, y1);
			this.appendToBuffer(aBuffer, z1);
			this.appendToBuffer(aBuffer, x2);
			this.appendToBuffer(aBuffer, y2);
			this.appendToBuffer(aBuffer, z2);
			this.appendToBuffer(aBuffer, x3);
			this.appendToBuffer(aBuffer, y3);
			this.appendToBuffer(aBuffer, z3);
			this.appendToBuffer(aBuffer, x4);
			this.appendToBuffer(aBuffer, y4);
			aBuffer.append(z4);
			return aBuffer.toString();
		}

		private void appendToBuffer(StringBuffer buffer, int value) {
			buffer.append(value);
			buffer.append(" ");
		}

		private void appendToBuffer(StringBuffer buffer, double value) {
			buffer.append(value);
			buffer.append(" ");
		}

	}

	// /**
	// * @param args
	// * @throws IOException
	// */
	// public static void main(String[] args) throws IOException {
	// CFile aFile = CFilePrompter.promptForOpenFile(null, "LDraw Files
	// (*.dat)|*.dat");
	// if (aFile != null) {
	// LDrawFileCleaner.cleanFile(aFile);
	// }
	//
	// }

	public static void cleanFile(File file) throws IOException {
		Path filePath = file.toPath();
		StringWriter buffer = new StringWriter();
		PrintWriter out = new PrintWriter(buffer);
		List<String> lineList = Files.readAllLines(filePath);
		for (String line : lineList) {
			LDrawFileCleaner.processLine(out, line);
		}
		out.close();
		Files.writeString(filePath, buffer.toString(), StandardOpenOption.WRITE);
	}

	private static void processLine(PrintWriter out, String line) {
		if (!line.trim().startsWith("4")) {
			out.println(line);
		} else {
			String[] segments = line.split(" ");
			LineCommand cmd = new LineCommand(segments);
			LDrawFileCleaner.cleanLine(cmd);
			out.println(cmd.toString());
		}
	}

	private static void cleanLine(LineCommand cmd) {
		cmd.y1 = 0.0;
		cmd.y2 = 0.0;
		cmd.y3 = 0.0;
		cmd.y4 = 0.0;

		cmd.x1 = LDrawFileCleaner.cleanCoordinate(cmd.x1);
		cmd.x2 = LDrawFileCleaner.cleanCoordinate(cmd.x2);
		cmd.x3 = LDrawFileCleaner.cleanCoordinate(cmd.x3);
		cmd.x4 = LDrawFileCleaner.cleanCoordinate(cmd.x4);

		cmd.z1 = LDrawFileCleaner.cleanCoordinate(cmd.z1);
		cmd.z2 = LDrawFileCleaner.cleanCoordinate(cmd.z2);
		cmd.z3 = LDrawFileCleaner.cleanCoordinate(cmd.z3);
		cmd.z4 = LDrawFileCleaner.cleanCoordinate(cmd.z4);

	}

	private static double cleanCoordinate(double aDouble) {
		return MathFunctions.roundToPosition(aDouble, 0);
	}

}
