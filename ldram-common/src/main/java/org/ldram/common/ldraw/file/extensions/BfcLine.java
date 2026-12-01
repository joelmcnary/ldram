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

@EqualsAndHashCode(callSuper = true, doNotUseGetters = true)
public class BfcLine extends Comment {

	private List<String> directives = new ArrayList<>();

	public BfcLine(String rawComment, String[] tokens) {
		this.setLineType(LDrawLineType.COMMENT);
		this.setComment(rawComment);
		for (int i = 1; i < tokens.length; i++) {
			directives.add(tokens[i].toUpperCase(Locale.ROOT));
		}
	}

	private BfcLine() {
		this.setLineType(LDrawLineType.COMMENT);
	}

	public List<String> getDirectives() {
		return Collections.unmodifiableList(directives);
	}

	public boolean isInvertNext() {
		return directives.contains("INVERTNEXT");
	}

	@Override
	public BfcLine createCopy() {
		BfcLine copy = new BfcLine();
		super.fillCopy(copy);
		copy.directives = new ArrayList<>(this.directives);
		return copy;
	}

}
