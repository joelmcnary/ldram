/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.common.util;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;

public class CommonDirectoryManager {

	public static final String DIRECTORY_PATH_PRE = "directory.";
	public static final String DIRECTORY_PATH_POST = ".location";

	private static final Pattern referencedFilePattern = Pattern.compile("\\$\\{([^\\}]+)\\}(.*)");

	private static final Map<String, String> DIR_MAPPINGS = new HashMap<String, String>();
	private static final Map<String, String> REVERSE_MAPPINGS = new HashMap<String, String>();
	private static final List<String> MAPPED_DIRECTORIES = new ArrayList<String>();

	private static void initMappings() throws IOException {
		if (DIR_MAPPINGS.isEmpty()) {
			CommonDirectoryManager.initFromProps(Environment.getEnvironment());
			CommonDirectoryManager.initFromEnv(System.getenv());
			CommonDirectoryManager.initFromProps(System.getProperties());

			MAPPED_DIRECTORIES.sort(new Comparator<String>() {

				// Order by length, reverse
				@Override
				public int compare(String o1, String o2) {
					int retVal;
					if (o1 == null && o2 == null) {
						retVal = 0;
					} else if (o1 == null) {
						retVal = -1;
					} else if (o2 == null) {
						retVal = 1;
					} else {
						retVal = o1.length() - o2.length();
					}
					return retVal * -1;
				}
			});
		}
	}

	private static void initFromEnv(Map<String, String> env) throws IOException {
		for (Map.Entry<String, String> entry : env.entrySet()) {
			String key = entry.getKey();
			key = key.toLowerCase();
			key = key.replaceAll("_", ".");
			CommonDirectoryManager.maybeAddDirectoryMapping(key, entry.getValue());
		}
	}

	private static void maybeAddDirectoryMapping(String key, String value) throws IOException {
		int fixesLength = DIRECTORY_PATH_PRE.length() + DIRECTORY_PATH_POST.length();
		int referenceLength = key.length() - fixesLength;
		if (key.startsWith(DIRECTORY_PATH_PRE) && key.endsWith(DIRECTORY_PATH_POST) && referenceLength > 0) {
			int prefixLength = DIRECTORY_PATH_PRE.length();
			String mappingName = key.substring(prefixLength, prefixLength + referenceLength);

			String directoryName = new File(value).getCanonicalPath();
			if (!directoryName.endsWith(File.separator)) {
				directoryName = directoryName + File.separator;
			}
			value = directoryName.substring(0, directoryName.length() - File.separator.length());
			DIR_MAPPINGS.put(mappingName, value);
			REVERSE_MAPPINGS.put(value, mappingName);
			MAPPED_DIRECTORIES.add(directoryName);
		}
	}

	private static void initFromProps(Properties props) throws IOException {
		for (Map.Entry<Object, Object> entry : props.entrySet()) {
			if ((entry.getKey() instanceof String) && (entry.getValue() instanceof String)) {
				String key = (String) entry.getKey();
				key = key.toLowerCase();
				CommonDirectoryManager.maybeAddDirectoryMapping(key, (String) entry.getValue());
			}
		}
	}

	private static String getFilePath(String key) throws IOException {
		CommonDirectoryManager.initMappings();
		if (StringUtils.isBlank(key)) {
			return null;
		} else {
			return DIR_MAPPINGS.get(key.toLowerCase());
		}
	}

	private static String getAbstractFilePath(String filePath, boolean isDirectory) throws IOException {
		CommonDirectoryManager.initMappings();
		if (StringUtils.isBlank(filePath)) {
			return null;
		}
		String retVal = null;
		String toMatch = filePath;
		if (isDirectory) {
			toMatch = filePath + File.separator;
		}
		// Mapped_directories is ordered by string length descending, so this
		// should be greedy
		// Mapped Directories end with the file separator
		for (String dirName : MAPPED_DIRECTORIES) {
			if (toMatch.startsWith(dirName)) {
				String keyedDirectory = dirName.substring(0, dirName.length() - File.separator.length());
				String key = REVERSE_MAPPINGS.get(keyedDirectory);
				String remainder = filePath.substring(keyedDirectory.length());

				retVal = "${" + key + "}" + remainder;
			}
			// If we found something, stop looking.
			if (retVal != null) {
				break;
			}
		}
		if (retVal == null) {
			retVal = filePath;
		}

		// Convert All \ to / - / is more generic, Windows and Linux JVMs both
		// understand
		// \ is not understood by Linux JVMs. (Or more apt; cannot be, since \ is
		// a valid char in file names in Linux
		retVal = retVal.replaceAll("\\\\", "/");

		return retVal;
	}

	public static String getReferenceForFile(File aFile) throws IOException {
		if (aFile == null) {
			return null;
		}
		return getAbstractFilePath(aFile.getCanonicalPath(), aFile.isDirectory());
	}

	public static File getDereferencedFile(String filePath) throws IOException {
		if (StringUtils.isBlank(filePath)) {
			return null;
		}
		Matcher m = referencedFilePattern.matcher(filePath);
		if (m.matches()) {
			String key = m.group(1);
			String rest = m.group(2);
			String resolvedPath = CommonDirectoryManager.getFilePath(key);
			if (resolvedPath != null) {
				return new File(resolvedPath + rest);
			}
		}
		// If we get here, just return the file path
		return new File(filePath);
	}

	public static void reset() {
		DIR_MAPPINGS.clear();
		REVERSE_MAPPINGS.clear();
		MAPPED_DIRECTORIES.clear();

	}

	/**
	 * Similar to getDereferenceFile, but all references are under the supplied
	 * relative directory No key lookup is used.
	 * 
	 * @param filePath
	 * @param relativeDirectory
	 * @return
	 */
	public static File getSubfile(String filePath, String relativeDirectory) {
		if (StringUtils.isBlank(filePath)) {
			return null;
		}
		Matcher m = referencedFilePattern.matcher(filePath);
		if (m.matches()) {
			String rest = m.group(2);
			return new File(relativeDirectory + rest);
		}
		// If we get here, just return the file path
		return new File(filePath);
	}

}
