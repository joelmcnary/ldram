/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2008 Joel McNary
 */
package org.ldram.common.ldraw.file.extensions;

import org.ldram.common.ldraw.file.Comment;
import org.ldram.common.ldraw.util.LDrawLineType;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProjectFileLine extends Comment {

	private String fileName;

	public ProjectFileLine(String comment) {
		this.setLineType(LDrawLineType.COMMENT);
		String rawName = comment.substring(ProjectFileExtensionHandler.FILE.length()).trim();
		if (rawName.length() >= 2 && rawName.startsWith("\"") && rawName.endsWith("\"")) {
			rawName = rawName.substring(1, rawName.length() - 1).trim();
		}
		fileName = rawName;
	}

	/*
	 * (non-Javadoc)
	 * @see jam.hobbies.ldraw.file.Comment#getLine()
	 */
	@Override
	public String getLine() {
		return this.getLineHeader() + " " + ProjectFileExtensionHandler.FILE + " " + this.getFileName();
	}

	@Override
	public ProjectFileLine createCopy() {
		ProjectFileLine that = new ProjectFileLine(ProjectFileExtensionHandler.FILE + " " + this.fileName);
		this.fillCopy(that);
		return that;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result
				+ ((this.fileName == null) ? 0 : this.fileName.hashCode());
		return result;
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
		ProjectFileLine other = (ProjectFileLine) obj;
		if (this.fileName == null) {
			if (other.fileName != null) {
				return false;
			}
		} else if (!this.fileName.equals(other.fileName)) {
			return false;
		}
		return true;
	}
}
