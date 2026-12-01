/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.lgeo;

import lombok.Getter;

@Getter
public class LgeoElementEntry {

	private final String ldrawBaseName;
	private final String symbolName;
	private final String includeFile;
	private final LgeoLibraryKind libraryKind;
	private final boolean clearVariant;
	private final boolean slopeTextured;
	private final String description;

	public LgeoElementEntry(String ldrawBaseName, String symbolName, String includeFile, LgeoLibraryKind libraryKind,
			boolean clearVariant, boolean slopeTextured, String description) {
		this.ldrawBaseName = ldrawBaseName;
		this.symbolName = symbolName;
		this.includeFile = includeFile;
		this.libraryKind = libraryKind;
		this.clearVariant = clearVariant;
		this.slopeTextured = slopeTextured;
		this.description = description;
	}

	public String getSymbolForTransparency(boolean transparent) {
		if (transparent && clearVariant) {
			return symbolName + "_clear";
		}
		return symbolName;
	}

}
