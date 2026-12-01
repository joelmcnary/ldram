/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2008 Joel McNary
 */
package org.ldram.common.ldraw.file.extensions;

import org.ldram.common.ldraw.file.Comment;
import org.ldram.common.ldraw.util.ExtensionHandler;
import org.ldram.common.ldraw.util.ExtensionsServer;
import org.ldram.common.ldraw.util.TypeReregisteredWarning;

public class ProjectFileExtensionHandler implements ExtensionHandler {

	public static final String FILE = "FILE";
	public static final String NOFILE = "NOFILE";

	private ProjectFileExtensionHandler() {
		super();
	}

	public static ProjectFileExtensionHandler register() {
		ProjectFileExtensionHandler handler = new ProjectFileExtensionHandler();
		try {
			ExtensionsServer.registerHandler(FILE, handler);
			ExtensionsServer.registerHandler(NOFILE, handler);
		} catch (TypeReregisteredWarning trw) {
			; // no-op
		}
		return handler;
	}

	public Comment parseComment(String comment, String[] parsedComment) {
		if (FILE.equalsIgnoreCase(parsedComment[0])) {
			return new ProjectFileLine(comment);
		} else if (NOFILE.equalsIgnoreCase(parsedComment[0])) {
			return new ProjectNoFileLine();
		}
		return null;
	}

}
