/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2008 Joel McNary
 */
package org.ldram.common.ldraw.file;

import org.ldram.common.ldraw.util.LDrawLineType;
import org.ldram.common.ldraw.util.LDrawLineTypeServer;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class LDrawFileLine {

	private LDrawLineType lineType;

	private transient int sourceLineNumber;

	private transient String rawLine;

	public abstract String getLine();

	public abstract void readFromLine(String[] line);

	protected void readLineHeader(String[] line) {
		this.setLineType(LDrawLineTypeServer.getLineType(Integer.parseInt(line[0])));
	}

	protected String getLineHeader() {
		return "" + lineType.getIntValue();
	}

	public boolean isComment() {
		return this.getLineType() == LDrawLineType.COMMENT;
	}

	public abstract LDrawFileLine createCopy();

	protected void fillCopy(LDrawFileLine that) {
		that.setLineType(this.getLineType());
		that.setSourceLineNumber(this.getSourceLineNumber());
		that.setRawLine(this.getRawLine());
		return;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result
				+ ((this.lineType == null) ? 0 : this.lineType.hashCode());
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
		LDrawFileLine other = (LDrawFileLine) obj;
		if (this.lineType != other.lineType) {
			return false;
		}
		return true;
	}

}
