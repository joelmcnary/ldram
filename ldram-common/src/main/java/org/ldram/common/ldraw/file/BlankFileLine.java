/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2008 Joel McNary
 */
package org.ldram.common.ldraw.file;

public class BlankFileLine extends Comment {

	@Override
	public String getLine() {
		return "";
	}

	@Override
	public void readFromLine(String[] line) {
		; // nop-op
	}

	@Override
	public BlankFileLine createCopy() {
		BlankFileLine that = new BlankFileLine();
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
