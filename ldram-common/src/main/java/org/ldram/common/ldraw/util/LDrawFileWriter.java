/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2008 Joel McNary
 */
package org.ldram.common.ldraw.util;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.util.List;

import org.ldram.common.ldraw.file.LDrawFile;
import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.file.ProjectFile;
import org.ldram.common.ldraw.file.extensions.ProjectFileExtensionHandler;
import org.ldram.common.ldraw.file.extensions.ProjectFileLine;
import org.ldram.common.ldraw.file.extensions.ProjectNoFileLine;

public class LDrawFileWriter {

	public static void writeFile(ProjectFile projectFile, File dest) throws IOException {
		try (Writer w = new FileWriter(dest, StandardCharsets.UTF_8); PrintWriter out = new PrintWriter(w)) {
			for (LDrawFile ldrawFile : projectFile.getSubFiles()) {
				List<LDrawFileLine> fileLineList = ldrawFile.getFileLineList();
				for (int index = 0; index < fileLineList.size(); index++) {
					LDrawFileLine line = fileLineList.get(index);
					if (index == 0 && !(line instanceof ProjectFileLine)) {
						ProjectFileLine startFile = new ProjectFileLine(
								ProjectFileExtensionHandler.FILE + " " + ldrawFile.getFileName());
						out.println(startFile.getLine());
					}
					out.println(line.getLine());
					if (index == fileLineList.size() - 1 && !(line instanceof ProjectNoFileLine)) {
						ProjectNoFileLine stopFile = new ProjectNoFileLine();
						out.println(stopFile.getLine());
					}
				}
			}
		}
	}

	public static void writeFile(LDrawFile ldrawFile, File dest) throws IOException {
		try (Writer w = new FileWriter(dest, StandardCharsets.UTF_8); PrintWriter out = new PrintWriter(w)) {
			for (LDrawFileLine line : ldrawFile.getFileLineList()) {
				out.println(line.getLine());
			}
		}
	}

	public static String doubleToPlaces(double aDouble, int places) {
		StringBuffer formatString;
		if (places > 0) {
			formatString = new StringBuffer("#0.0");
			for (int index = 1; index < places; index++) {
				formatString.append("#");
			}
		} else {
			formatString = new StringBuffer("#0");
		}
		aDouble = MathFunctions.roundToPosition(aDouble, -places);
		DecimalFormat aFormat = new DecimalFormat(formatString.toString());
		return aFormat.format(aDouble);
	}

}
