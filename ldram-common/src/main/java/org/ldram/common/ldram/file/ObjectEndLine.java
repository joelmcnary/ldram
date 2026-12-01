/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.common.ldram.file;

import org.ldram.common.ldraw.file.Comment;
import org.ldram.common.ldraw.util.LDrawLineType;

public class ObjectEndLine extends Comment {

	public ObjectEndLine() {
		this.setLineType(LDrawLineType.COMMENT);
	}

	/*
	 * (non-Javadoc)
	 * @see jam.hobbies.ldraw.file.Comment#getLine()
	 */
	@Override
	public String getLine() {
		return this.getLineHeader() + " " + SceneExtensionHandler.LDRAM + " " + SceneExtensionHandler.OBJECT_END;
	}

	@Override
	public ObjectEndLine createCopy() {
		ObjectEndLine that = new ObjectEndLine();
		this.fillCopy(that);
		return that;
	}

	@Override
	public int hashCode() {
		return super.hashCode();
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (!super.equals(obj)) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		return true;
	}

}
