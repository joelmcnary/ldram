/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2008 Joel McNary
 */
package org.ldram.common.ldraw.util;

import java.util.HashMap;
import java.util.Map;

import org.ldram.common.ldraw.file.BlankFileLine;
import org.ldram.common.ldraw.file.Comment;
import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.file.extensions.ProjectFileExtensionHandler;

public class ExtensionsServer {

	private static Map<String, ExtensionHandler> handlerMap = new HashMap<String, ExtensionHandler>();

	static {
		// force standard extensions to load
		ProjectFileExtensionHandler.register();
	}

	public static LDrawFileLine parseComment(Comment comment) {
		if (comment instanceof BlankFileLine) {
			return comment;
		}
		if (comment.getComment() == null || comment.getComment().trim().length() == 0) {
			return comment;
		}
		String[] parsedComment = LDrawFileReader.tokenizeLine(comment.getComment());
		ExtensionHandler handler = (ExtensionHandler) handlerMap.get(parsedComment[0]);
		if (handler != null) {
			return handler.parseComment(comment.getComment(), parsedComment);
		} else {
			return comment;
		}
	}

	public static void registerHandler(String type, ExtensionHandler handler) throws TypeReregisteredWarning {
		boolean reregistration = handlerMap.containsKey(type);
		handlerMap.put(type, handler);
		if (reregistration) {
			throw new TypeReregisteredWarning();
		}
	}
}
