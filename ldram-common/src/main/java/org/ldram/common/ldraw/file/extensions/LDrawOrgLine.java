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
public class LDrawOrgLine extends Comment {

	private String orgType;
	private List<String> qualifiers = new ArrayList<>();

	public LDrawOrgLine(String rawComment, String[] tokens) {
		this.setLineType(LDrawLineType.COMMENT);
		this.setComment(rawComment);
		if (tokens.length > 1) {
			this.orgType = tokens[1];
			for (int i = 2; i < tokens.length; i++) {
				this.qualifiers.add(tokens[i]);
			}
		}
	}

	private LDrawOrgLine() {
		this.setLineType(LDrawLineType.COMMENT);
	}

	public boolean isPartType() {
		if (orgType == null) {
			return false;
		}
		String upper = orgType.toUpperCase(Locale.ROOT);
		return upper.equals("PART") || upper.equals("UNOFFICIAL_PART") || upper.equals("SHORTCUT")
				|| upper.equals("UNOFFICIAL_SHORTCUT");
	}

	public boolean isSubpartType() {
		if (orgType == null) {
			return false;
		}
		String upper = orgType.toUpperCase(Locale.ROOT);
		return upper.equals("SUBPART") || upper.equals("UNOFFICIAL_SUBPART");
	}

	public boolean isPrimitiveType() {
		if (orgType == null) {
			return false;
		}
		String upper = orgType.toUpperCase(Locale.ROOT);
		return upper.contains("PRIMITIVE");
	}

	public boolean isModelType() {
		if (orgType == null) {
			return false;
		}
		String upper = orgType.toUpperCase(Locale.ROOT);
		return upper.equals("MODEL") || upper.equals("SUBMODEL") || upper.equals("UNOFFICIAL_MODEL")
				|| upper.equals("UNOFFICIAL_SUBMODEL");
	}

	public List<String> getQualifiers() {
		return Collections.unmodifiableList(qualifiers);
	}

	@Override
	public LDrawOrgLine createCopy() {
		LDrawOrgLine copy = new LDrawOrgLine();
		super.fillCopy(copy);
		copy.orgType = this.orgType;
		copy.qualifiers = new ArrayList<>(this.qualifiers);
		return copy;
	}

}
