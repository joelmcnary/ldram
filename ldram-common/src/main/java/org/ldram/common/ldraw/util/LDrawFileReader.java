/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2008 Joel McNary
 */
package org.ldram.common.ldraw.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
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

	private static final Pattern TOKEN_PATTERN = Pattern.compile("([^\"^\\s]+)\\s*|\"([^\"]+)\"\\s*");

	private static class NumberedLine {
		final int lineNumber;
		final String text;

		NumberedLine(int lineNumber, String text) {
			this.lineNumber = lineNumber;
			this.text = text;
		}
	}

	public static ProjectFile readProjectFile(File aFile) throws IOException {
		ProjectFile resultFile = new ProjectFile();
		LDrawFileReader.fillProjectFile(aFile, resultFile);
		return resultFile;
	}

	public static LDrawParseResult<ProjectFile> readProjectFileTolerant(File aFile) throws IOException {
		List<String> rawLines = LDrawFileReader.getLineList(aFile);
		return LDrawFileReader.parseProjectLinesTolerant(rawLines, aFile.getName());
	}

	public static LDrawParseResult<ProjectFile> readProjectFileTolerant(Reader reader, String fileName)
			throws IOException {
		List<String> rawLines = LDrawFileReader.getLineList(reader);
		return LDrawFileReader.parseProjectLinesTolerant(rawLines, fileName);
	}

	public static LDrawParseResult<LDrawFile> readFileTolerant(File aFile) throws IOException {
		List<String> rawLines = LDrawFileReader.getLineList(aFile);
		return LDrawFileReader.parseFileLinesTolerant(rawLines, aFile.getName());
	}

	public static LDrawParseResult<LDrawFile> readFileTolerant(Reader reader, String fileName) throws IOException {
		List<String> rawLines = LDrawFileReader.getLineList(reader);
		return LDrawFileReader.parseFileLinesTolerant(rawLines, fileName);
	}

	public static void fillProjectFile(File aFile, ProjectFile destination) throws IOException {
		List<String> allLineList = LDrawFileReader.getLineList(aFile);
		List<List<NumberedLine>> fileLines = LDrawFileReader.breakProjectFile(toNumberedLines(allLineList));
		// Treat a single LDRAW file as a Project file with 1 entry
		if (fileLines.isEmpty()) {
			LDrawFile subFile = new LDrawFile();
			LDrawFileReader.populateFile(subFile, toNumberedLines(allLineList));
			subFile.setFileName(aFile.getName());
			destination.addFile(subFile);
		} else {
			for (List<NumberedLine> lineList : fileLines) {
				LDrawFile subFile = new LDrawFile();
				LDrawFileReader.populateFile(subFile, lineList);
				subFile.setFileName(LDrawFileReader.determineSubFileName(subFile));
				destination.addFile(subFile);
			}
		}
	}

	private static LDrawParseResult<ProjectFile> parseProjectLinesTolerant(List<String> allLineList, String fileName) {
		ProjectFile destination = new ProjectFile();
		List<LDrawParseIssue> issues = new ArrayList<>();
		List<NumberedLine> numbered = toNumberedLines(allLineList);
		List<List<NumberedLine>> fileLines = LDrawFileReader.breakProjectFile(numbered);
		if (fileLines.isEmpty()) {
			LDrawFile subFile = new LDrawFile();
			LDrawFileReader.populateFileTolerant(subFile, numbered, fileName, issues);
			subFile.setFileName(fileName);
			destination.addFile(subFile);
		} else {
			for (List<NumberedLine> lineList : fileLines) {
				LDrawFile subFile = new LDrawFile();
				LDrawFileReader.populateFileTolerant(subFile, lineList, fileName, issues);
				subFile.setFileName(LDrawFileReader.determineSubFileName(subFile));
				destination.addFile(subFile);
			}
		}
		return new LDrawParseResult<>(destination, issues);
	}

	private static LDrawParseResult<LDrawFile> parseFileLinesTolerant(List<String> allLineList, String fileName) {
		LDrawFile resultFile = new LDrawFile();
		resultFile.setFileName(fileName);
		List<LDrawParseIssue> issues = new ArrayList<>();
		LDrawFileReader.populateFileTolerant(resultFile, toNumberedLines(allLineList), fileName, issues);
		return new LDrawParseResult<>(resultFile, issues);
	}

	private static List<NumberedLine> toNumberedLines(List<String> lines) {
		List<NumberedLine> result = new ArrayList<>(lines.size());
		for (int i = 0; i < lines.size(); i++) {
			result.add(new NumberedLine(i + 1, lines.get(i)));
		}
		return result;
	}

	private static String determineSubFileName(LDrawFile subFile) {
		for (LDrawFileLine line : subFile.getFileLineList()) {
			if (line instanceof ProjectFileLine) {
				return ((ProjectFileLine) line).getFileName();
			}
		}
		return "default";
	}

	private static boolean isZeroCommentLine(String trimmed) {
		return trimmed.equals("0") || (trimmed.length() > 1 && trimmed.charAt(0) == '0'
				&& Character.isWhitespace(trimmed.charAt(1)));
	}

	private static List<List<NumberedLine>> breakProjectFile(List<NumberedLine> allLineList) {
		List<List<NumberedLine>> result = new ArrayList<>();
		List<NumberedLine> currentFileList = null;
		for (NumberedLine line : allLineList) {
			String trimmed = line.text.trim();
			if (isZeroCommentLine(trimmed)) {
				LDrawFileLine fileLine = LDrawFileReader.parseLine(line.text);
				if (fileLine instanceof ProjectFileLine) {
					currentFileList = new ArrayList<>();
					result.add(currentFileList);
				} else if (fileLine instanceof ProjectNoFileLine) {
					if (currentFileList != null) {
						currentFileList.add(line);
					}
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
		List<String> lineList = LDrawFileReader.getLineList(aFile);
		LDrawFileReader.populateFile(resultFile, toNumberedLines(lineList));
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
			StringBuilder b = new StringBuilder();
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
		List<String> lines;
		try {
			lines = Files.readAllLines(aFile.toPath(), StandardCharsets.UTF_8);
		} catch (MalformedInputException mie) {
			lines = Files.readAllLines(aFile.toPath(), StandardCharsets.ISO_8859_1);
		}
		stripBom(lines);
		return lines;
	}

	private static List<String> getLineList(Reader reader) throws IOException {
		List<String> lines = new ArrayList<>();
		BufferedReader buffered = reader instanceof BufferedReader ? (BufferedReader) reader
				: new BufferedReader(reader);
		String line = buffered.readLine();
		while (line != null) {
			lines.add(line);
			line = buffered.readLine();
		}
		stripBom(lines);
		return lines;
	}

	private static void stripBom(List<String> lines) {
		if (!lines.isEmpty()) {
			String first = lines.get(0);
			if (first != null && !first.isEmpty() && first.charAt(0) == '\uFEFF') {
				lines.set(0, first.substring(1));
			}
		}
	}

	private static void populateFile(LDrawFile resultFile, List<NumberedLine> lineList) {
		for (NumberedLine line : lineList) {
			LDrawFileLine parsed = LDrawFileReader.parseLine(line.text);
			parsed.setSourceLineNumber(line.lineNumber);
			parsed.setRawLine(line.text);
			resultFile.addToFileLineList(parsed);
		}
	}

	private static void populateFileTolerant(LDrawFile resultFile, List<NumberedLine> lineList, String fileName,
			List<LDrawParseIssue> issues) {
		boolean seenValidCommand = false;
		for (NumberedLine line : lineList) {
			String trimmed = line.text.trim();
			if (trimmed.isEmpty()) {
				BlankFileLine blank = new BlankFileLine();
				blank.setSourceLineNumber(line.lineNumber);
				blank.setRawLine(line.text);
				resultFile.addToFileLineList(blank);
				continue;
			}
			if (trimmed.length() >= 2 && trimmed.charAt(0) == '0' && Character.isDigit(trimmed.charAt(1))) {
				if (seenValidCommand) {
					issues.add(new LDrawParseIssue(fileName, line.lineNumber, LDrawParseIssue.Severity.WARNING,
							"Ill-formatted line type prefix: " + trimmed, line.text));
				}
				continue;
			}
			try {
				LDrawFileLine parsed = LDrawFileReader.parseLine(line.text);
				parsed.setSourceLineNumber(line.lineNumber);
				parsed.setRawLine(line.text);
				resultFile.addToFileLineList(parsed);
				seenValidCommand = true;
			} catch (IllegalArgumentException e) {
				if (seenValidCommand) {
					issues.add(new LDrawParseIssue(fileName, line.lineNumber, LDrawParseIssue.Severity.WARNING,
							"Malformed LDraw line: " + e.getMessage(), line.text));
				}
			}
		}
	}

	public static LDrawFileLine parseLine(String line) {
		String trimmed = line.trim();
		if (trimmed.length() == 0) {
			return new BlankFileLine();
		} else {
			String[] lineParts;
			if (isZeroCommentLine(trimmed)) {
				lineParts = new String[2];
				lineParts[0] = "0";
				lineParts[1] = trimmed.length() > 1 ? trimmed.substring(1).trim() : "";
			} else {
				lineParts = LDrawFileReader.tokenizeLine(trimmed);
			}
			if (lineParts.length == 0) {
				return new BlankFileLine();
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
		List<String> results = new ArrayList<>();
		Matcher matcher = TOKEN_PATTERN.matcher(line);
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
