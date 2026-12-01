/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.model;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.ldram.common.ldraw.util.LDrawParseIssue;
import org.ldram.l4p.color.ColorRegistry;
import org.ldram.l4p.config.SearchPathResolver;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoadedScene {

	private final File inputFile;
	private final LDrawDocument rootDocument;
	private final List<LDrawDocument> orderedDocuments;
	private final Map<String, LDrawDocument> documentsByKey;
	private final Map<String, String> referenceResolutionMap;
	private final Set<Integer> usedColorCodes;
	private final List<LDrawParseIssue> diagnostics;
	private final ColorRegistry colorRegistry;
	private final SearchPathResolver searchPathResolver;
	private final List<BoundingBox> cameraCalcBoxes;
	private final BoundingBox modelBoundingBox;
	private final int partsDatCount;
	private final int primitivesDatCount;
	private final int totalDatCount;
	private final int povEquivCount;
	private final int placedPartCount;
	private final int placedStudCount;
	private final int stepCount;
	private final boolean hasEmbeddedLights;

	public LoadedScene(File inputFile, LDrawDocument rootDocument, List<LDrawDocument> orderedDocuments,
			Map<String, LDrawDocument> documentsByKey, Map<String, String> referenceResolutionMap,
			Set<Integer> usedColorCodes, List<LDrawParseIssue> diagnostics, ColorRegistry colorRegistry,
			SearchPathResolver searchPathResolver, List<BoundingBox> cameraCalcBoxes, BoundingBox modelBoundingBox,
			int partsDatCount, int primitivesDatCount, int totalDatCount, int povEquivCount, int placedPartCount,
			int placedStudCount, int stepCount, boolean hasEmbeddedLights) {
		this.inputFile = inputFile;
		this.rootDocument = rootDocument;
		this.orderedDocuments = Collections.unmodifiableList(new ArrayList<>(orderedDocuments));
		this.documentsByKey = Collections.unmodifiableMap(new LinkedHashMap<>(documentsByKey));
		this.referenceResolutionMap = Collections.unmodifiableMap(new LinkedHashMap<>(referenceResolutionMap));
		this.usedColorCodes = Collections.unmodifiableSet(new LinkedHashSet<>(usedColorCodes));
		this.diagnostics = Collections.unmodifiableList(new ArrayList<>(diagnostics));
		this.colorRegistry = colorRegistry;
		this.searchPathResolver = searchPathResolver;
		this.cameraCalcBoxes = Collections.unmodifiableList(new ArrayList<>(cameraCalcBoxes));
		this.modelBoundingBox = modelBoundingBox;
		this.partsDatCount = partsDatCount;
		this.primitivesDatCount = primitivesDatCount;
		this.totalDatCount = totalDatCount;
		this.povEquivCount = povEquivCount;
		this.placedPartCount = placedPartCount;
		this.placedStudCount = placedStudCount;
		this.stepCount = stepCount;
		this.hasEmbeddedLights = hasEmbeddedLights;
	}

	public LDrawDocument resolveChildDocument(String parentKey, String rawSubFileName) {
		String key = referenceResolutionMap.get(parentKey + "->" + rawSubFileName);
		return key == null ? null : documentsByKey.get(key);
	}

	public boolean hasErrors() {
		for (LDrawParseIssue issue : diagnostics) {
			if (issue.getSeverity() == LDrawParseIssue.Severity.ERROR) {
				return true;
			}
		}
		return false;
	}

}
