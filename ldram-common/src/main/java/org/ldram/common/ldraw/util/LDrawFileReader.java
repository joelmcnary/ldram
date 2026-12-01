/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2008 Joel McNary
 */
package org.ldram.common.ldraw.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.ldram.common.ldraw.file.BlankFileLine;
import org.ldram.common.ldraw.file.Comment;
import org.ldram.common.ldraw.file.LDrawFile;
import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.file.ProjectFile;
import org.ldram.common.ldraw.file.extensions.ProjectFileLine;
import org.ldram.common.ldraw.file.extensions.ProjectNoFileLine;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationMatrix;

public class LDrawFileReader {

	public static ProjectFile readProjectFile(File aFile) throws IOException {
		ProjectFile resultFile = new ProjectFile();
		LDrawFileReader.fillProjectFile(aFile, resultFile);
		return resultFile;
	}

	public static void fillProjectFile(File aFile, ProjectFile destination) throws IOException {
		List<String> allLineList = LDrawFileReader.getLineList(aFile);
		List<List<String>> fileLines = LDrawFileReader.breakProjectFile(allLineList);
		// Treat a single LDRAW file as a Project file with 1 entry
		if (fileLines.isEmpty()) {
			LDrawFile subFile = new LDrawFile();
			LDrawFileReader.populateFile(subFile, allLineList);
			subFile.setFileName(aFile.getName());
			destination.addFile(subFile);
		} else {
			for (List<String> lineList : fileLines) {
				LDrawFile subFile = new LDrawFile();
				LDrawFileReader.populateFile(subFile, lineList);
				subFile.setFileName(LDrawFileReader.determineSubFileName(subFile));
				destination.addFile(subFile);
			}
		}
	}

	private static String determineSubFileName(LDrawFile subFile) {
		for (LDrawFileLine line : subFile.getFileLineList()) {
			if (line instanceof ProjectFileLine) {
				return ((ProjectFileLine) line).getFileName();
			}
		}
		return "default";
	}

	private static List<List<String>> breakProjectFile(List<String> allLineList) {
		List<List<String>> result = new java.util.ArrayList<List<String>>();
		List<String> currentFileList = null;
		for (String line : allLineList) {
			if (line.startsWith("0 ")) {
				LDrawFileLine fileLine = LDrawFileReader.parseLine(line);
				if (fileLine instanceof ProjectFileLine) {
					currentFileList = new ArrayList<String>();
					result.add(currentFileList);
				} else if (fileLine instanceof ProjectNoFileLine) {
					currentFileList.add(line);
					currentFileList = null;
				}
				if (currentFileList != null) {
					currentFileList.add(line);
				}
			} else if (currentFileList != null) {
				currentFileList.add(line);
			}
		}
		return result;
	}

	public static LDrawFile readFile(File aFile) throws IOException {
		LDrawFile resultFile = new LDrawFile();
		resultFile.setFileName(aFile.getName());
		java.util.List<String> lineList = LDrawFileReader.getLineList(aFile);
		LDrawFileReader.populateFile(resultFile, lineList);
		return resultFile;
	}

	public static ThreeDPoint readPoint(String[] line, int startIndex) {
		double x = Double.parseDouble(line[startIndex]);
		double y = Double.parseDouble(line[startIndex + 1]);
		double z = Double.parseDouble(line[startIndex + 2]);

		return new ThreeDPoint(x, y, z);
	}

	public static TransformationMatrix readTranformationMatrix(String[] line, int startIndex) {
		ThreeDPoint origin = LDrawFileReader.readPoint(line, startIndex);
		startIndex += 3;

		double a = Double.parseDouble(line[startIndex]);
		double b = Double.parseDouble(line[startIndex + 1]);
		double c = Double.parseDouble(line[startIndex + 2]);
		double d = Double.parseDouble(line[startIndex + 3]);
		double e = Double.parseDouble(line[startIndex + 4]);
		double f = Double.parseDouble(line[startIndex + 5]);
		double g = Double.parseDouble(line[startIndex + 6]);
		double h = Double.parseDouble(line[startIndex + 7]);
		double i = Double.parseDouble(line[startIndex + 8]);

		return new TransformationMatrix(origin, a, b, c, d, e, f, g, h, i);
	}

	public static String restOfLine(String[] line, int fromIndex) {
		String string = null;
		if (line.length > fromIndex) {
			StringBuffer b = new StringBuffer("");
			for (int index = fromIndex; index < line.length; index++) {
				b.append(line[index]);
				if (index < line.length - 1) {
					b.append(" ");
				}
			}
			string = b.toString();
		}
		return string;
	}

	private static List<String> getLineList(File aFile) throws IOException {
		FileReader fr = new FileReader(aFile, StandardCharsets.UTF_8);
		BufferedReader reader = new BufferedReader(fr);
		// CFile reader = new CFile(aFile.getCanonicalPath(), "r");
		java.util.List<String> lineList = new java.util.ArrayList<String>();
		String line = reader.readLine();
		while (line != null) {
			lineList.add(line);
			line = reader.readLine();
		}
		reader.close();
		fr.close();
		return lineList;
	}

	private static void populateFile(LDrawFile resultFile, List<String> lineList) {
		for (String line : lineList) {
			resultFile.addToFileLineList(LDrawFileReader.parseLine(line));
		}
	}

	public static LDrawFileLine parseLine(String line) {
		if (line.trim().length() == 0) {
			return new BlankFileLine();
		} else {
			String[] lineParts;
			if (line.trim().startsWith("0 ")) {
				lineParts = new String[2];
				lineParts[0] = "0";
				lineParts[1] = line.trim().substring("0 ".length()).trim();
			} else {
				lineParts = LDrawFileReader.tokenizeLine(line);
			}
			String lineType = lineParts[0];
			try {
				LDrawFileLine fileLine = LDrawFileReader.createLineForType(lineType);
				fileLine.readFromLine(lineParts);
				if (fileLine instanceof Comment) {
					return ExtensionsServer.parseComment((Comment) fileLine);
				} else {
					return fileLine;
				}
			} catch (Exception e) {
				throw new IllegalArgumentException("Unable to parse line " + line, e);
			}
		}
	}

	public static String[] tokenizeLine(String line) {
		List<String> results = new java.util.ArrayList<String>();
		Pattern p = Pattern.compile("([^\"^\\s]+)\\s*|\"([^\"]+)\"\\s*");
		Matcher matcher = p.matcher(line);
		int start = 0;
		while (matcher.find(start)) {
			String group1 = matcher.group(1);
			String group2 = matcher.group(2);
			if (group1 == null && group2 == null) {
				throw new RuntimeException("Unable to parse line " + line);
			}
			if (group1 != null && !"".equals(group1)) {
				results.add(group1);
				start = matcher.end(1);
			} else {
				results.add(group2);
				start = matcher.end(2);
			}
		}
		return results.toArray(new String[results.size()]);
	}

	private static LDrawFileLine createLineForType(String lineType) {
		Class<? extends LDrawFileLine> fileLineClass = LDrawLineTypeServer.getClassForType(lineType);
		try {
			return fileLineClass.getDeclaredConstructor().newInstance();
		} catch (Exception e) {
			throw new IllegalArgumentException("Line type not available: " + lineType, e);
		}
	}

}
