/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.common.ldraw.util;

import org.ldram.common.ldraw.file.Comment;
import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.file.Line;
import org.ldram.common.ldraw.file.OptionalLine;
import org.ldram.common.ldraw.file.Quadrilateral;
import org.ldram.common.ldraw.file.SubFileReference;
import org.ldram.common.ldraw.file.Triangle;

public enum LDrawLineType {
	COMMENT(0, Comment.class),
	SUB_FILE_REFERENCE(1, SubFileReference.class),
	LINE(2, Line.class),
	TRIANGLE(3, Triangle.class),
	QUADRILATERAL(4, Quadrilateral.class),
	OPTIONAL_LINE(5, OptionalLine.class);

	int intValue;
	Class<? extends LDrawFileLine> typeClass;

	LDrawLineType(int anIntValue, Class<? extends LDrawFileLine> aTypeClass) {
		intValue = anIntValue;
		typeClass = aTypeClass;
	}

	public int getIntValue() {
		return intValue;
	}

	public Class<? extends LDrawFileLine> getTypeClass() {
		return typeClass;
	}
}
