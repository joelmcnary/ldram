/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.model;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.ldram.common.ldraw.file.LDrawFile;
import org.ldram.l4p.lgeo.LgeoElementEntry;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LDrawDocument {

	private final String canonicalKey;
	private final String displayName;
	private final File sourceFile;
	private final LDrawFile ldrawFile;
	private final boolean embeddedInMpd;

	private LDrawFileType fileType;
	private String title;
	private String author;
	private String povIdentifier;
	private boolean substitutedPrimitive;
	private String primitivePovCode;
	private LgeoElementEntry lgeoElement;
	private boolean linesOnly;
	private BoundingBox localBoundingBox = new BoundingBox();
	private final List<String> dependencyKeys = new ArrayList<>();

	public LDrawDocument(String canonicalKey, String displayName, File sourceFile, LDrawFile ldrawFile,
			boolean embeddedInMpd, LDrawFileType fileType) {
		this.canonicalKey = canonicalKey;
		this.displayName = displayName;
		this.sourceFile = sourceFile;
		this.ldrawFile = ldrawFile;
		this.embeddedInMpd = embeddedInMpd;
		this.fileType = fileType;
	}

}
