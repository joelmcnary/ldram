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
	private transient boolean hexColorFormat;

	public static int parseColorCode(String token) {
		if (token == null) {
			throw new NumberFormatException("Color token cannot be null");
		}
		String trimmed = token.trim();
		if (trimmed.startsWith("0x") || trimmed.startsWith("0X")) {
			return (int) Long.parseLong(trimmed.substring(2), 16);
		}
		return Integer.parseInt(trimmed);
	}

	public static boolean isHexColorToken(String token) {
		if (token == null) {
			return false;
		}
		String trimmed = token.trim();
		return trimmed.startsWith("0x") || trimmed.startsWith("0X");
	}

	protected void readLineHeader(String[] line) {
		super.readLineHeader(line);
		this.setHexColorFormat(isHexColorToken(line[1]));
		this.setColor(parseColorCode(line[1]));
	}

	protected String getLineHeader() {
		if (hexColorFormat) {
			return super.getLineHeader() + " 0x" + String.format("%08X", color);
		}
		return super.getLineHeader() + " " + color;
	}

	protected void fillCopy(LDrawColorFileLine that) {
		super.fillCopy(that);
		that.setColor(this.getColor());
		that.setHexColorFormat(this.isHexColorFormat());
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
