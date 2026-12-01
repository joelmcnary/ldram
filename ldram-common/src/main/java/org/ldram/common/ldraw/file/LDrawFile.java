/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2008 Joel McNary
 */
package org.ldram.common.ldraw.file;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LDrawFile implements Comparable<LDrawFile> {

	private String fileName;

	private java.util.List<LDrawFileLine> fileLineList = new java.util.ArrayList<LDrawFileLine>();

	public void addToFileLineList(LDrawFileLine fileLine) {
		fileLineList.add(fileLine);
	}

	public void removeFromFileLineList(LDrawFileLine fileLine) {
		fileLineList.remove(fileLine);
	}

	public java.util.List<LDrawFileLine> getFileLineList() {
		return fileLineList;
	}

	public void addAllToFileLineList(List<LDrawFileLine> newLines) {
		fileLineList.addAll(newLines);
	}

	@Override
	public int compareTo(LDrawFile that) {
		return this.getFileName().compareTo(that.getFileName());
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((this.fileLineList == null) ? 0
				: this.fileLineList.hashCode());
		result = prime * result
				+ ((this.fileName == null) ? 0 : this.fileName.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		LDrawFile other = (LDrawFile) obj;
		if (this.fileName == null) {
			if (other.fileName != null) {
				return false;
			}
		} else if (!this.fileName.equals(other.fileName)) {
			return false;
		}
		if (this.fileLineList == null) {
			if (other.fileLineList != null) {
				return false;
			}
		} else {
			int count = this.fileLineList.size();
			int otherCount = other.fileLineList.size();
			if (count != otherCount) {
				return false;
			}
			for (int index = 0; index < count; index++) {
				LDrawFileLine thisLine = this.fileLineList.get(index);
				LDrawFileLine thatLine = other.fileLineList.get(index);

				if (!thisLine.equals(thatLine)) {
					return false;
				}
			}
		}
		return true;
	}

}
