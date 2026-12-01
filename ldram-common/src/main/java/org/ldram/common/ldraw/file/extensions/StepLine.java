/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.common.ldraw.file.extensions;

import org.ldram.common.ldraw.file.Comment;
import org.ldram.common.ldraw.util.LDrawLineType;

public class StepLine extends Comment {

	public StepLine(String rawComment) {
		this.setLineType(LDrawLineType.COMMENT);
		this.setComment(rawComment);
	}

	@Override
	public StepLine createCopy() {
		StepLine copy = new StepLine(this.getComment());
		super.fillCopy(copy);
		return copy;
	}

}
