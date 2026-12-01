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
import org.ldram.l4p.lgeo.LgeoCatalog;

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
	private final Map<Integer, Set<Integer>> usedColorAlphas;
	private final Map<String, Set<Integer>> submodelAlphaVariants;
	private final List<LDrawParseIssue> diagnostics;
	private final ColorRegistry colorRegistry;
	private final LgeoCatalog lgeoCatalog;
	private final SearchPathResolver searchPathResolver;
	private final List<BoundingBox> cameraCalcBoxes;
	private final BoundingBox modelBoundingBox;
	private final int partsDatCount;
	private final int primitivesDatCount;
	private final int totalDatCount;
	private final int povEquivCount;
	private final int lgeoPartCount;
	private final int placedPartCount;
	private final int placedStudCount;
	private final int stepCount;
	private final boolean hasEmbeddedLights;

	public LoadedScene(File inputFile, LDrawDocument rootDocument, List<LDrawDocument> orderedDocuments,
			Map<String, LDrawDocument> documentsByKey, Map<String, String> referenceResolutionMap,
			Set<Integer> usedColorCodes, Map<Integer, Set<Integer>> usedColorAlphas,
			Map<String, Set<Integer>> submodelAlphaVariants, List<LDrawParseIssue> diagnostics,
			ColorRegistry colorRegistry, LgeoCatalog lgeoCatalog, SearchPathResolver searchPathResolver,
			List<BoundingBox> cameraCalcBoxes, BoundingBox modelBoundingBox, int partsDatCount, int primitivesDatCount,
			int totalDatCount, int povEquivCount, int lgeoPartCount, int placedPartCount, int placedStudCount,
			int stepCount, boolean hasEmbeddedLights) {
		this.inputFile = inputFile;
		this.rootDocument = rootDocument;
		this.orderedDocuments = Collections.unmodifiableList(new ArrayList<>(orderedDocuments));
		this.documentsByKey = Collections.unmodifiableMap(new LinkedHashMap<>(documentsByKey));
		this.referenceResolutionMap = Collections.unmodifiableMap(new LinkedHashMap<>(referenceResolutionMap));
		this.usedColorCodes = Collections.unmodifiableSet(new LinkedHashSet<>(usedColorCodes));
		this.usedColorAlphas = deepCopyMapOfSets(usedColorAlphas);
		this.submodelAlphaVariants = deepCopyStringMapOfSets(submodelAlphaVariants);
		this.diagnostics = Collections.unmodifiableList(new ArrayList<>(diagnostics));
		this.colorRegistry = colorRegistry;
		this.lgeoCatalog = lgeoCatalog == null ? LgeoCatalog.empty() : lgeoCatalog;
		this.searchPathResolver = searchPathResolver;
		this.cameraCalcBoxes = Collections.unmodifiableList(new ArrayList<>(cameraCalcBoxes));
		this.modelBoundingBox = modelBoundingBox;
		this.partsDatCount = partsDatCount;
		this.primitivesDatCount = primitivesDatCount;
		this.totalDatCount = totalDatCount;
		this.povEquivCount = povEquivCount;
		this.lgeoPartCount = lgeoPartCount;
		this.placedPartCount = placedPartCount;
		this.placedStudCount = placedStudCount;
		this.stepCount = stepCount;
		this.hasEmbeddedLights = hasEmbeddedLights;
	}

	private static Map<Integer, Set<Integer>> deepCopyMapOfSets(Map<Integer, Set<Integer>> src) {
		if (src == null || src.isEmpty()) {
			return Collections.emptyMap();
		}
		Map<Integer, Set<Integer>> copy = new LinkedHashMap<>();
		for (Map.Entry<Integer, Set<Integer>> e : src.entrySet()) {
			copy.put(e.getKey(), Collections.unmodifiableSet(new LinkedHashSet<>(e.getValue())));
		}
		return Collections.unmodifiableMap(copy);
	}

	private static Map<String, Set<Integer>> deepCopyStringMapOfSets(Map<String, Set<Integer>> src) {
		if (src == null || src.isEmpty()) {
			return Collections.emptyMap();
		}
		Map<String, Set<Integer>> copy = new LinkedHashMap<>();
		for (Map.Entry<String, Set<Integer>> e : src.entrySet()) {
			copy.put(e.getKey(), Collections.unmodifiableSet(new LinkedHashSet<>(e.getValue())));
		}
		return Collections.unmodifiableMap(copy);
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
