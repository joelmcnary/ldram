/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.lgeo;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.ldram.l4p.config.LDrawIniLoader;
import org.ldram.l4p.config.SearchPathResolver;
import org.ldram.l4p.geometry.PrimitiveCatalog;

import lombok.Getter;

/**
 * Parses and serves LGEO ({@code lg_elements.lst}, {@code lg_colors.lst}) and
 * Anton Raves ({@code ar_elements.lst} / {@code ar_*} entries) part and color
 * substitution catalogs.
 */
@Getter
public class LgeoCatalog {

	private final File lgeoDir;
	private final Map<String, LgeoElementEntry> lgeoElements;
	private final Map<String, LgeoElementEntry> antonRavesElements;
	private final Map<Integer, LgeoColorEntry> colors;
	private final boolean loaded;

	private LgeoCatalog(File lgeoDir, Map<String, LgeoElementEntry> lgeoElements,
			Map<String, LgeoElementEntry> antonRavesElements, Map<Integer, LgeoColorEntry> colors, boolean loaded) {
		this.lgeoDir = lgeoDir;
		this.lgeoElements = Collections.unmodifiableMap(lgeoElements);
		this.antonRavesElements = Collections.unmodifiableMap(antonRavesElements);
		this.colors = Collections.unmodifiableMap(colors);
		this.loaded = loaded;
	}

	public static LgeoCatalog empty() {
		return new LgeoCatalog(null, Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap(), false);
	}

	public static File discoverLgeoDir(File explicitDir, File ldrawDir) {
		if (explicitDir != null && explicitDir.isDirectory()) {
			return explicitDir;
		}
		String env = System.getenv("LGEODIR");
		if (env != null && !env.isBlank()) {
			File envDir = new File(env.trim());
			if (envDir.isDirectory()) {
				return envDir;
			}
		}
		LDrawIniLoader ini = LDrawIniLoader.load(ldrawDir);
		if (ini.getLgeoDirectory() != null && !ini.getLgeoDirectory().isBlank()) {
			File iniDir = new File(ini.getLgeoDirectory().trim());
			if (iniDir.isDirectory()) {
				return iniDir;
			}
		}
		if (ldrawDir != null) {
			File sub = SearchPathResolver.findChildCaseInsensitive(ldrawDir, "lgeo");
			if (sub != null && sub.isDirectory()) {
				return sub;
			}
			File parent = ldrawDir.getParentFile();
			if (parent != null) {
				File sibling = SearchPathResolver.findChildCaseInsensitive(parent, "lgeo");
				if (sibling != null && sibling.isDirectory()) {
					return sibling;
				}
			}
		}
		return null;
	}

	public static LgeoCatalog load(File lgeoDir) throws IOException {
		if (lgeoDir == null || !lgeoDir.isDirectory()) {
			return empty();
		}
		Map<String, LgeoElementEntry> lgeoMap = new LinkedHashMap<>();
		Map<String, LgeoElementEntry> arMap = new LinkedHashMap<>();
		Map<Integer, LgeoColorEntry> colorMap = new LinkedHashMap<>();
		boolean anyLoaded = false;

		File lgElements = findCatalogFile(lgeoDir, "lg_elements.lst");
		if (lgElements != null && lgElements.isFile()) {
			parseElementsFile(lgElements, LgeoLibraryKind.LGEO, lgeoMap, arMap);
			anyLoaded = true;
		}

		File arElements = findCatalogFile(lgeoDir, "ar_elements.lst");
		if (arElements != null && arElements.isFile()) {
			parseElementsFile(arElements, LgeoLibraryKind.ANTON_RAVES, lgeoMap, arMap);
			anyLoaded = true;
		}

		File lgColors = findCatalogFile(lgeoDir, "lg_colors.lst");
		if (lgColors != null && lgColors.isFile()) {
			parseColorsFile(lgColors, colorMap);
			anyLoaded = true;
		}

		return new LgeoCatalog(lgeoDir, lgeoMap, arMap, colorMap, anyLoaded);
	}

	private static File findCatalogFile(File lgeoDir, String fileName) {
		File direct = SearchPathResolver.findChildCaseInsensitive(lgeoDir, fileName);
		if (direct != null && direct.isFile()) {
			return direct;
		}
		File lgSub = SearchPathResolver.findChildCaseInsensitive(lgeoDir, "lg");
		if (lgSub != null && lgSub.isDirectory()) {
			File inLg = SearchPathResolver.findChildCaseInsensitive(lgSub, fileName);
			if (inLg != null && inLg.isFile()) {
				return inLg;
			}
		}
		File arSub = SearchPathResolver.findChildCaseInsensitive(lgeoDir, "ar");
		if (arSub != null && arSub.isDirectory()) {
			File inAr = SearchPathResolver.findChildCaseInsensitive(arSub, fileName);
			if (inAr != null && inAr.isFile()) {
				return inAr;
			}
		}
		return null;
	}

	private static void parseElementsFile(File file, LgeoLibraryKind defaultKind,
			Map<String, LgeoElementEntry> lgeoMap, Map<String, LgeoElementEntry> arMap) throws IOException {
		List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
		for (String raw : lines) {
			String line = raw.trim();
			if (line.isEmpty() || line.startsWith(";") || line.startsWith("#") || line.startsWith("//")) {
				continue;
			}
			String[] tokens = line.split("\\s+", 4);
			if (tokens.length < 2) {
				continue;
			}
			String ldrawBase = stripDatExtension(tokens[0]);
			String rawSymbol = tokens[1].trim();
			if (ldrawBase.isEmpty() || rawSymbol.isEmpty()) {
				continue;
			}

			LgeoLibraryKind kind = defaultKind;
			String lowerSym = rawSymbol.toLowerCase(Locale.ROOT);
			String symbol;
			if (lowerSym.startsWith("ar_")) {
				kind = LgeoLibraryKind.ANTON_RAVES;
				symbol = lowerSym;
			} else if (lowerSym.startsWith("lg_")) {
				kind = LgeoLibraryKind.LGEO;
				symbol = lowerSym;
			} else {
				symbol = (kind == LgeoLibraryKind.ANTON_RAVES ? "ar_" : "lg_") + lowerSym;
			}

			String includeFile = symbol + ".inc";
			boolean clearVariant = false;
			boolean slopeTextured = false;
			String description = "";

			if (tokens.length >= 3) {
				String tok2 = tokens[2].trim();
				if (isFlagToken(tok2)) {
					String upperFlags = tok2.toUpperCase(Locale.ROOT);
					clearVariant = upperFlags.contains("C");
					slopeTextured = upperFlags.contains("S");
					description = tokens.length == 4 ? tokens[3].trim() : "";
				} else {
					description = tokens.length == 4 ? (tok2 + " " + tokens[3].trim()) : tok2;
				}
			}

			LgeoElementEntry entry = new LgeoElementEntry(ldrawBase, symbol, includeFile, kind, clearVariant,
					slopeTextured, description);
			if (kind == LgeoLibraryKind.ANTON_RAVES) {
				arMap.put(ldrawBase, entry);
			} else {
				lgeoMap.put(ldrawBase, entry);
			}
		}
	}

	private static boolean isFlagToken(String token) {
		if (token.isEmpty() || token.length() > 4) {
			return false;
		}
		for (int i = 0; i < token.length(); i++) {
			char c = Character.toUpperCase(token.charAt(i));
			if (c != 'C' && c != 'S' && c != 'P' && c != 'R' && c != 'U' && c != 'M') {
				return false;
			}
		}
		return true;
	}

	private static void parseColorsFile(File file, Map<Integer, LgeoColorEntry> colorMap) throws IOException {
		List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
		for (String raw : lines) {
			String line = raw.trim();
			if (line.isEmpty() || line.startsWith(";") || line.startsWith("#") || line.startsWith("//")) {
				continue;
			}
			String[] tokens = line.split("\\s+");
			if (tokens.length < 2) {
				continue;
			}
			try {
				int code = Integer.parseInt(tokens[0].trim());
				String name = tokens[1].trim();
				boolean transparent = name.toLowerCase(Locale.ROOT).contains("clear")
						|| name.toLowerCase(Locale.ROOT).contains("trans")
						|| (tokens.length >= 3 && "T".equalsIgnoreCase(tokens[2].trim()));
				colorMap.put(Integer.valueOf(code), new LgeoColorEntry(code, name, transparent));
			} catch (NumberFormatException ignored) {
				// skip header or non-numeric lines
			}
		}
	}

	public LgeoElementEntry lookupElement(String ldrawReference, List<LgeoLibraryKind> precedenceOrder) {
		if (!loaded || ldrawReference == null || precedenceOrder == null || precedenceOrder.isEmpty()) {
			return null;
		}
		String key = stripDatExtension(ldrawReference);
		for (LgeoLibraryKind kind : precedenceOrder) {
			LgeoElementEntry entry = (kind == LgeoLibraryKind.ANTON_RAVES) ? antonRavesElements.get(key)
					: lgeoElements.get(key);
			if (entry != null) {
				return entry;
			}
		}
		return null;
	}

	public LgeoColorEntry lookupColor(int colorCode) {
		if (!loaded) {
			return null;
		}
		return colors.get(Integer.valueOf(colorCode));
	}

	/**
	 * Substitutes standard LDraw stud primitives with LGEO equivalents inside
	 * non-LGEO parts when LGEO mode is enabled (FR-6.4).
	 */
	public static String lookupLgeoPrimitivePovCode(String ldrawReference) {
		String base = PrimitiveCatalog.stripNumericPrimitiveDir(ldrawReference);
		switch (base) {
		case "stud.dat":
			return "\n#if (L3Quality >= 3)\nunion {\n#end\n"
					+ "\tobject { lg_knob }\n"
					+ "#if (L3Quality >= 3)\n\tobject { L3Logo translate <0,-4,0> }\n}\n#end";
		case "stud2.dat":
			return "\n#if (L3Quality >= 4)\nunion {\n#end\n"
					+ "\tobject { lg_tech_knob }\n"
					+ "#if (L3Quality >= 4)\n\tobject { L3Logo translate <0,-4,0> }\n}\n#end";
		case "stud4.dat":
			return "object { lg_plate_cylinder }";
		default:
			return null;
		}
	}

	public static String stripDatExtension(String ref) {
		if (ref == null) {
			return "";
		}
		String norm = ref.trim().replace('\\', '/').toLowerCase(Locale.ROOT);
		int slash = norm.lastIndexOf('/');
		if (slash >= 0) {
			norm = norm.substring(slash + 1);
		}
		if (norm.endsWith(".dat")) {
			return norm.substring(0, norm.length() - 4);
		}
		return norm;
	}

	public int getTotalElementCount() {
		return lgeoElements.size() + antonRavesElements.size();
	}

}
