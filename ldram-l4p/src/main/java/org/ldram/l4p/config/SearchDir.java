/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.config;

import java.io.File;

import lombok.Getter;

@Getter
public class SearchDir {

	private final File directory;
	private final boolean skip;
	private final boolean hide;
	private final boolean defaultPart;
	private final boolean defaultPrimitive;

	public SearchDir(File directory, boolean skip, boolean hide, boolean defaultPart, boolean defaultPrimitive) {
		this.directory = directory;
		this.skip = skip;
		this.hide = hide;
		this.defaultPart = defaultPart;
		this.defaultPrimitive = defaultPrimitive;
	}

	public int getFlagsMask() {
		int mask = 0;
		if (hide) {
			mask |= 0x01;
		}
		if (skip) {
			mask |= 0x02;
		}
		if (defaultPart) {
			mask |= 0x04;
		}
		if (defaultPrimitive) {
			mask |= 0x08;
		}
		return mask;
	}

}
