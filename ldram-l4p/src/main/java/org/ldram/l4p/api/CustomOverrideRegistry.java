/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.api;

import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.ldram.l4p.color.LDrawColor;
import org.ldram.l4p.model.LDrawDocument;
import org.ldram.l4p.model.LoadedScene;

/**
 * Pluggable registry for custom POV-Ray part geometry overrides, custom
 * shader/material definitions, and header/footer SDL snippets beyond LGEO.
 */
public class CustomOverrideRegistry implements L4PExtensionHook {

	private final Map<String, String> partOverrides = new ConcurrentHashMap<>();
	private final Map<Integer, String> materialOverridesByCode = new ConcurrentHashMap<>();
	private final Map<String, String> materialOverridesByName = new ConcurrentHashMap<>();
	private final List<String> beforeDefinesSnippets = new ArrayList<>();
	private final List<String> afterDefinesSnippets = new ArrayList<>();
	private final List<String> afterModelSnippets = new ArrayList<>();

	public CustomOverrideRegistry registerPartOverride(String ldrawPartName, String povObjectExpression) {
		if (ldrawPartName != null && povObjectExpression != null) {
			partOverrides.put(normalizePartKey(ldrawPartName), povObjectExpression);
		}
		return this;
	}

	public CustomOverrideRegistry registerMaterialOverride(int ldrawColorCode, String povMaterialExpression) {
		if (povMaterialExpression != null) {
			materialOverridesByCode.put(Integer.valueOf(ldrawColorCode), povMaterialExpression);
		}
		return this;
	}

	public CustomOverrideRegistry registerMaterialOverride(String colorName, String povMaterialExpression) {
		if (colorName != null && povMaterialExpression != null) {
			materialOverridesByName.put(colorName.trim().toLowerCase(Locale.ROOT), povMaterialExpression);
		}
		return this;
	}

	public CustomOverrideRegistry addBeforeDefinesSnippet(String povSnippet) {
		if (povSnippet != null && !povSnippet.isBlank()) {
			beforeDefinesSnippets.add(povSnippet);
		}
		return this;
	}

	public CustomOverrideRegistry addAfterDefinesSnippet(String povSnippet) {
		if (povSnippet != null && !povSnippet.isBlank()) {
			afterDefinesSnippets.add(povSnippet);
		}
		return this;
	}

	public CustomOverrideRegistry addAfterModelSnippet(String povSnippet) {
		if (povSnippet != null && !povSnippet.isBlank()) {
			afterModelSnippets.add(povSnippet);
		}
		return this;
	}

	@Override
	public void beforeDefines(LoadedScene scene, L4PConfig config, Writer out) throws IOException {
		for (String snippet : beforeDefinesSnippets) {
			out.write(snippet);
			if (!snippet.endsWith("\n")) {
				out.write("\n");
			}
		}
	}

	@Override
	public void afterDefines(LoadedScene scene, L4PConfig config, Writer out) throws IOException {
		for (String snippet : afterDefinesSnippets) {
			out.write(snippet);
			if (!snippet.endsWith("\n")) {
				out.write("\n");
			}
		}
	}

	@Override
	public String resolvePartOverride(LDrawDocument document, LoadedScene scene, L4PConfig config) {
		if (document == null || document.getDisplayName() == null) {
			return null;
		}
		String key = normalizePartKey(document.getDisplayName());
		String override = partOverrides.get(key);
		if (override == null && key.endsWith(".dat")) {
			override = partOverrides.get(key.substring(0, key.length() - 4));
		}
		return override;
	}

	@Override
	public String resolveMaterialOverride(LDrawColor color, L4PConfig config) {
		if (color == null) {
			return null;
		}
		String byCode = materialOverridesByCode.get(Integer.valueOf(color.getCode()));
		if (byCode != null) {
			return byCode;
		}
		if (color.getName() != null) {
			return materialOverridesByName.get(color.getName().trim().toLowerCase(Locale.ROOT));
		}
		return null;
	}

	@Override
	public void afterModelObject(LoadedScene scene, L4PConfig config, Writer out) throws IOException {
		for (String snippet : afterModelSnippets) {
			out.write(snippet);
			if (!snippet.endsWith("\n")) {
				out.write("\n");
			}
		}
	}

	private static String normalizePartKey(String name) {
		return name.trim().replace('\\', '/').toLowerCase(Locale.ROOT);
	}

}
