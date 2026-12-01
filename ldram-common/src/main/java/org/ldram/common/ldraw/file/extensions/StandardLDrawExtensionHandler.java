/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.common.ldraw.file.extensions;

import java.util.Locale;

import org.ldram.common.ldraw.file.Comment;
import org.ldram.common.ldraw.util.ExtensionHandler;
import org.ldram.common.ldraw.util.ExtensionsServer;
import org.ldram.common.ldraw.util.TypeReregisteredWarning;

public class StandardLDrawExtensionHandler implements ExtensionHandler {

	public static final String LDRAW_ORG = "!LDRAW_ORG";
	public static final String COLOUR = "!COLOUR";
	public static final String STEP = "STEP";
	public static final String BFC = "BFC";
	public static final String TRANSLATE = "TRANSLATE";
	public static final String ROTATE = "ROTATE";
	public static final String SCALE = "SCALE";
	public static final String TRANSFORM = "TRANSFORM";
	public static final String L3P = "L3P";

	private StandardLDrawExtensionHandler() {
		super();
	}

	public static StandardLDrawExtensionHandler register() {
		StandardLDrawExtensionHandler handler = new StandardLDrawExtensionHandler();
		String[] keywords = new String[] { LDRAW_ORG, COLOUR, STEP, BFC, TRANSLATE, ROTATE, SCALE, TRANSFORM, L3P };
		for (String keyword : keywords) {
			try {
				ExtensionsServer.registerHandler(keyword, handler);
			} catch (TypeReregisteredWarning trw) {
				// no-op
			}
		}
		return handler;
	}

	@Override
	public Comment parseComment(String comment, String[] parsedComment) {
		if (parsedComment == null || parsedComment.length == 0) {
			return null;
		}
		String keyword = parsedComment[0].toUpperCase(Locale.ROOT);
		switch (keyword) {
		case LDRAW_ORG:
			return new LDrawOrgLine(comment, parsedComment);
		case COLOUR:
			return new ColourMetaLine(comment, parsedComment);
		case STEP:
			if (parsedComment.length == 1) {
				return new StepLine(comment);
			}
			return null;
		case BFC:
			return new BfcLine(comment, parsedComment);
		case TRANSLATE:
		case ROTATE:
		case SCALE:
		case TRANSFORM:
			if (parsedComment.length >= 2) {
				return new LegacyTransformLine(comment, parsedComment);
			}
			return null;
		case L3P:
			return L3pMetaLine.parse(comment, parsedComment);
		default:
			return null;
		}
	}

}
