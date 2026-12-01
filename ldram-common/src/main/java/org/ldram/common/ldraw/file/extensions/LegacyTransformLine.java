/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.common.ldraw.file.extensions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.ldram.common.ldraw.file.Comment;
import org.ldram.common.ldraw.util.LDrawLineType;

import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode(callSuper = true, doNotUseGetters = true)
public class LegacyTransformLine extends Comment {

	public enum TransformKind {
		TRANSLATE, ROTATE, SCALE, TRANSFORM
	}

	private TransformKind kind;
	private List<String> arguments = new ArrayList<>();

	public LegacyTransformLine(String rawComment, String[] tokens) {
		this.setLineType(LDrawLineType.COMMENT);
		this.setComment(rawComment);
		this.kind = TransformKind.valueOf(tokens[0].toUpperCase(Locale.ROOT));
		for (int i = 1; i < tokens.length; i++) {
			this.arguments.add(tokens[i]);
		}
	}

	private LegacyTransformLine() {
		this.setLineType(LDrawLineType.COMMENT);
	}

	public List<String> getArguments() {
		return Collections.unmodifiableList(arguments);
	}

	public boolean isEnd() {
		return arguments.size() == 1 && "END".equalsIgnoreCase(arguments.get(0));
	}

	@Override
	public LegacyTransformLine createCopy() {
		LegacyTransformLine copy = new LegacyTransformLine();
		super.fillCopy(copy);
		copy.kind = this.kind;
		copy.arguments = new ArrayList<>(this.arguments);
		return copy;
	}

}
