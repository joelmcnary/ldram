/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2008 Joel McNary
 */
package org.ldram.common.ldraw.util;

import java.util.HashMap;

import org.ldram.common.ldraw.file.LDrawFileLine;

public class LDrawLineTypeServer {
	private static java.util.Map<Integer, LDrawLineType> ldrawLineTypeMap = new HashMap<Integer, LDrawLineType>();

	static {
		ldrawLineTypeMap.put(0, LDrawLineType.COMMENT);
		ldrawLineTypeMap.put(1, LDrawLineType.SUB_FILE_REFERENCE);
		ldrawLineTypeMap.put(2, LDrawLineType.LINE);
		ldrawLineTypeMap.put(3, LDrawLineType.TRIANGLE);
		ldrawLineTypeMap.put(4, LDrawLineType.QUADRILATERAL);
		ldrawLineTypeMap.put(5, LDrawLineType.OPTIONAL_LINE);
	}

	public static Class<? extends LDrawFileLine> getClassForType(int lineType) {
		LDrawLineType aLineType = LDrawLineTypeServer.getLineType(lineType);
		return aLineType.getTypeClass();
	}

	public static Class<? extends LDrawFileLine> getClassForType(String lineType) {
		return LDrawLineTypeServer.getClassForType(Integer.parseInt(lineType));
	}

	public static LDrawLineType getLineType(int aLineType) {
		LDrawLineType lineType = ldrawLineTypeMap.get(aLineType);
		if (lineType == null) {
			throw new IllegalArgumentException("Unknown line type; " + aLineType);
		}
		return lineType;
	}
}
