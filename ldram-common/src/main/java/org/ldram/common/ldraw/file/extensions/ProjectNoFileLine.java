/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2008 Joel McNary
 */
package org.ldram.common.ldraw.file.extensions;

import org.ldram.common.ldraw.file.Comment;
import org.ldram.common.ldraw.util.LDrawLineType;

public class ProjectNoFileLine extends Comment {

	public ProjectNoFileLine() {
		this.setLineType(LDrawLineType.COMMENT);
	}

	/*
	 * (non-Javadoc)
	 * @see jam.hobbies.ldraw.file.Comment#getLine()
	 */
	@Override
	public String getLine() {
		return this.getLineHeader() + " " + ProjectFileExtensionHandler.NOFILE;
	}

	@Override
	public ProjectNoFileLine createCopy() {
		ProjectNoFileLine that = new ProjectNoFileLine();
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
