/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.lgeo;

import lombok.Getter;

@Getter
public class LgeoColorEntry {

	private final int colorCode;
	private final String lgeoName;
	private final boolean transparent;

	public LgeoColorEntry(int colorCode, String lgeoName, boolean transparent) {
		this.colorCode = colorCode;
		this.lgeoName = lgeoName;
		this.transparent = transparent;
	}

}
