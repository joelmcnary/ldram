/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.common.ldram.file;

import org.ldram.common.ldraw.file.Comment;
import org.ldram.common.ldraw.util.ExtensionHandler;
import org.ldram.common.ldraw.util.ExtensionsServer;
import org.ldram.common.ldraw.util.TypeReregisteredWarning;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SceneExtensionHandler implements ExtensionHandler {

	public static final String LDRAM = "LDRAM";
	public static final String NAME = "NAME";
	public static final String OBJECT_END = "END";

	public Comment parseComment(String comment, String[] parsedComment) {
		String ldramType = parsedComment[1];
		if (NAME.equals(ldramType)) {
			return new ActorLine(comment);
		} else if (OBJECT_END.equals(ldramType)) {
			return new ObjectEndLine();
		}
		return null;
	}

	public static SceneExtensionHandler register() {
		SceneExtensionHandler handler = new SceneExtensionHandler();
		try {
			ExtensionsServer.registerHandler(LDRAM, handler);
		} catch (TypeReregisteredWarning trw) {
			log.trace("Type was reregistered", trw); // no-op
		}
		return handler;
	}
}
