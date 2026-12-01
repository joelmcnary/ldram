/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2008 Joel McNary
 */
package org.ldram.common.ldraw.util;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.ldram.common.ldraw.file.BlankFileLine;
import org.ldram.common.ldraw.file.Comment;
import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.file.extensions.ProjectFileExtensionHandler;
import org.ldram.common.ldraw.file.extensions.StandardLDrawExtensionHandler;

public class ExtensionsServer {

	private static Map<String, ExtensionHandler> handlerMap = new HashMap<String, ExtensionHandler>();

	static {
		// force standard extensions to load
		ProjectFileExtensionHandler.register();
		StandardLDrawExtensionHandler.register();
	}

	public static LDrawFileLine parseComment(Comment comment) {
		if (comment instanceof BlankFileLine) {
			return comment;
		}
		if (comment.getComment() == null || comment.getComment().trim().length() == 0) {
			return comment;
		}
		String[] parsedComment = LDrawFileReader.tokenizeLine(comment.getComment());
		if (parsedComment.length == 0) {
			return comment;
		}
		ExtensionHandler handler = handlerMap.get(parsedComment[0].toUpperCase(Locale.ROOT));
		if (handler != null) {
			Comment parsed = handler.parseComment(comment.getComment(), parsedComment);
			if (parsed != null) {
				parsed.setSourceLineNumber(comment.getSourceLineNumber());
				parsed.setRawLine(comment.getRawLine());
				return parsed;
			}
		}
		return comment;
	}

	public static void registerHandler(String type, ExtensionHandler handler) throws TypeReregisteredWarning {
		String key = type.toUpperCase(Locale.ROOT);
		boolean reregistration = handlerMap.containsKey(key);
		handlerMap.put(key, handler);
		if (reregistration) {
			throw new TypeReregisteredWarning();
		}
	}
}
