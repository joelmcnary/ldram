/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.common.ldraw.file.extensions;

import java.util.Locale;

import org.ldram.common.ldraw.file.Comment;
import org.ldram.common.ldraw.util.LDrawLineType;

import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode(callSuper = true)
public class L3pMetaLine extends Comment {

	public enum Directive {
		IFPOV, IFNOTPOV, ELSEPOV, ENDPOV, CAMERA_CALC_ON, CAMERA_CALC_OFF
	}

	private Directive directive;

	public L3pMetaLine(String rawComment, Directive directive) {
		this.setLineType(LDrawLineType.COMMENT);
		this.setComment(rawComment);
		this.directive = directive;
	}

	public static L3pMetaLine parse(String rawComment, String[] tokens) {
		if (tokens.length < 2) {
			return null;
		}
		String sub = tokens[1].toUpperCase(Locale.ROOT);
		switch (sub) {
		case "IFPOV":
			return new L3pMetaLine(rawComment, Directive.IFPOV);
		case "IFNOTPOV":
			return new L3pMetaLine(rawComment, Directive.IFNOTPOV);
		case "ELSEPOV":
			return new L3pMetaLine(rawComment, Directive.ELSEPOV);
		case "ENDPOV":
			return new L3pMetaLine(rawComment, Directive.ENDPOV);
		case "CAMERA_CALC":
			if (tokens.length >= 3) {
				if ("OFF".equalsIgnoreCase(tokens[2])) {
					return new L3pMetaLine(rawComment, Directive.CAMERA_CALC_OFF);
				}
				if ("ON".equalsIgnoreCase(tokens[2])) {
					return new L3pMetaLine(rawComment, Directive.CAMERA_CALC_ON);
				}
			}
			return null;
		default:
			return null;
		}
	}

	@Override
	public L3pMetaLine createCopy() {
		L3pMetaLine copy = new L3pMetaLine(this.getComment(), this.directive);
		super.fillCopy(copy);
		return copy;
	}

}
