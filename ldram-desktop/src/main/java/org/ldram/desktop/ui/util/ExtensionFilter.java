/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2003-2005 Joel McNary
 */
package org.ldram.desktop.ui.util;

import org.apache.commons.lang3.StringUtils;

/**
 * ExtensionFilter is a class that provides simple file-filtering access. It is
 * based on a pattern that indicates how to filter files. This Pattern should be
 * of the format &ltFile Description&gt|.extension[;.extension]. An example
 * would be "Text and log files (.txt, .log)|.txt;.log"
 *
 * @author $author$
 * @version $Revision$
 */
public class ExtensionFilter extends javax.swing.filechooser.FileFilter
		implements java.io.FilenameFilter {
	/**
	 * This is a HashMap that contains all valid extensions. all entries in this
	 * map are currently mapped to true; it is provided as a map so that it can
	 * later be expanded to handle false values (extensions that do not match).
	 */
	java.util.Map<String, Boolean> validExtensions;

	/**
	 * The description is a textual representation of the valid extensions.
	 * Typically it includes a list of those extensions, but it does not have to
	 * (especially if the list is lengthy)
	 */
	String description;

	boolean acceptDirectories = false;

	/**
	 * Creates a new ExtensionFilter object.
	 *
	 * @param aValidExtensions A map containing valid file extensions as keys
	 *           mapped to true values.
	 * @param aDescription The textual description of the pattern.
	 */
	public ExtensionFilter(java.util.Map<String, Boolean> aValidExtensions, String aDescription) {
		this(aValidExtensions, aDescription, true);
	}

	/**
	 * Creates a new ExtensionFilter object.
	 *
	 * @param aValidExtensions A map containing valid file extensions as keys
	 *           mapped to true values.
	 * @param aDescription The textual description of the pattern.
	 */
	public ExtensionFilter(java.util.Map<String, Boolean> aValidExtensions, String aDescription,
			boolean anAcceptDirectories) {
		super();
		this.setValidExtensions(aValidExtensions);
		this.setDescription(aDescription);
		this.acceptDirectories = anAcceptDirectories;

		return;
	}

	/**
	 * Creates a new ExtensionFilter object.
	 *
	 * @param filePatternString This Pattern should be of the format &ltFile
	 *           Description&gt|.extension[;.extension]. An example would be
	 *           "Text and log files (.txt, .log)|.txt;.log" The part of the
	 *           string before the pipe is the description of the pattern; the
	 *           part after the pipe provides a listing of valid extensions.
	 */
	public ExtensionFilter(String filePatternString) {
		this(filePatternString, true);
	}

	/**
	 * Creates a new ExtensionFilter object.
	 *
	 * @param filePatternString This Pattern should be of the format &ltFile
	 *           Description&gt|.extension[;.extension]. An example would be
	 *           "Text and log files (.txt, .log)|.txt;.log" The part of the
	 *           string before the pipe is the description of the pattern; the
	 *           part after the pipe provides a listing of valid extensions.
	 */
	public ExtensionFilter(String filePatternString, boolean anAcceptDirectories) {
		super();
		if (filePatternString == null || "".equals(filePatternString.trim())) {
			return;
		}

		String[] patternList = StringUtils.split(filePatternString,
				'|');
		this.setDescription(patternList[0]);
		patternList = StringUtils.split((String) patternList[1]);
		int count = patternList.length;

		for (int index = 0; index < count; index++) {
			String aFilePattern = patternList[index];
			String temp = aFilePattern.startsWith(".") ? aFilePattern.substring(1) : aFilePattern;
			this.getValidExtensions().put("." + temp,
					java.lang.Boolean.TRUE);
		}

		this.acceptDirectories = anAcceptDirectories;

		return;
	}

	/**
	 * setDescription modifies the value of the description member variable.
	 *
	 * @param aDescription the new value of the member variable.
	 */
	public void setDescription(String aDescription) {
		this.description = aDescription;

		return;
	}

	/**
	 * getDescription returns the value of the description member variable.
	 *
	 * @return the value of the description member variable.
	 */
	public java.lang.String getDescription() {
		return description;
	}

	/**
	 * setValidExtensions modifies the value of the validExtensions member
	 * variable.
	 *
	 * @param aValidExtensions the new value of the member variable.
	 */
	public void setValidExtensions(java.util.Map<String, Boolean> aValidExtensions) {
		this.validExtensions = aValidExtensions;

		return;
	}

	/**
	 * getValidExtensions returns the value of the validExtensions member
	 * variable.
	 *
	 * @return the value of the validExtensionsmember variable.
	 */
	public java.util.Map<String, Boolean> getValidExtensions() {
		if (this.validExtensions == null) {
			this.setValidExtensions(new java.util.HashMap<String, Boolean>());
		}

		return validExtensions;
	}

	/**
	 * This method determines whether or not a file matches the specified
	 * pattern.
	 *
	 * @param aFile The file to evaluate
	 *
	 * @return whether or not the file is acceptable.
	 */
	public boolean accept(java.io.File aFile) {
		if (aFile.isDirectory()) {
			return acceptDirectories;
		}

		int lastIndex = aFile.getName().lastIndexOf(".");
		if (lastIndex < 0) {
			lastIndex = 0;
		}

		String extension = aFile.getName().substring(lastIndex);

		if (this.getValidExtensions().get(".*") != null) {
			return true;
		} else if (this.getValidExtensions().get(extension) != null) {
			return true;
		}

		return false;
	}

	/**
	 * Tests if a specified file should be included in a file list.
	 *
	 * @param dir the directory in which the file was found.
	 * @param name the name of the file.
	 *
	 * @return <code>true</code> if and only if the name should be included in
	 *         the file list; <code>false</code> otherwise.
	 */
	public boolean accept(java.io.File dir, String name) {
		java.io.File aFile = new java.io.File(dir, name);

		return this.accept(aFile);
	}
}
