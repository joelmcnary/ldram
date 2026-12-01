/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2008 Joel McNary
 */
package org.ldram.common.ldraw.file;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class LDrawColorFileLine extends LDrawFileLine {
	private int color;

	protected void readLineHeader(String[] line) {
		super.readLineHeader(line);
		this.setColor(Integer.parseInt(line[1]));
	}

	protected String getLineHeader() {
		return super.getLineHeader() + " " + color;
	}

	protected void fillCopy(LDrawColorFileLine that) {
		super.fillCopy(that);
		that.setColor(this.getColor());
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result + this.color;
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
		LDrawColorFileLine other = (LDrawColorFileLine) obj;
		if (this.color != other.color) {
			return false;
		}
		return true;
	}
}
