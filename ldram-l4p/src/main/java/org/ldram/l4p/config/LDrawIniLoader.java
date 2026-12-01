/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.config;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import lombok.Getter;

@Getter
public class LDrawIniLoader {

	private final File iniFile;
	private final String baseDirectory;
	private final String lgeoDirectory;
	private final List<String> searchDirEntries;

	private LDrawIniLoader(File iniFile, String baseDirectory, String lgeoDirectory, List<String> searchDirEntries) {
		this.iniFile = iniFile;
		this.baseDirectory = baseDirectory;
		this.lgeoDirectory = lgeoDirectory;
		this.searchDirEntries = Collections.unmodifiableList(searchDirEntries);
	}

	public static LDrawIniLoader load(File knownLDrawDir) {
		File ini = findIniFile(knownLDrawDir);
		if (ini == null || !ini.isFile()) {
			return new LDrawIniLoader(null, null, null, Collections.emptyList());
		}
		return parseIniFile(ini);
	}

	public static LDrawIniLoader parseIniFile(File iniFile) {
		String baseDir = null;
		String lgeoDir = null;
		Map<Integer, String> orderedSearch = new TreeMap<>();
		List<String> nonNumericSearch = new ArrayList<>();
		try {
			List<String> lines = Files.readAllLines(iniFile.toPath(), StandardCharsets.UTF_8);
			String currentSection = "";
			for (String raw : lines) {
				String line = raw.trim();
				if (line.isEmpty() || line.startsWith(";") || line.startsWith("#")) {
					continue;
				}
				if (line.startsWith("[") && line.endsWith("]")) {
					currentSection = line.substring(1, line.length() - 1).trim().toLowerCase(Locale.ROOT);
					continue;
				}
				int eq = line.indexOf('=');
				if (eq <= 0) {
					continue;
				}
				String key = line.substring(0, eq).trim();
				String value = line.substring(eq + 1).trim();
				if ("ldraw".equals(currentSection)) {
					if ("BaseDirectory".equalsIgnoreCase(key)) {
						baseDir = value;
					} else if ("LgeoDirectory".equalsIgnoreCase(key)) {
						lgeoDir = value;
					}
				} else if ("ldrawsearch".equals(currentSection)) {
					try {
						orderedSearch.put(Integer.valueOf(Integer.parseInt(key)), value);
					} catch (NumberFormatException nfe) {
						nonNumericSearch.add(value);
					}
				}
			}
		} catch (IOException ignored) {
			return new LDrawIniLoader(iniFile, null, null, Collections.emptyList());
		}
		List<String> entries = new ArrayList<>(orderedSearch.values());
		entries.addAll(nonNumericSearch);
		return new LDrawIniLoader(iniFile, baseDir, lgeoDir, entries);
	}

	private static File findIniFile(File knownLDrawDir) {
		String envIni = System.getenv("LDRAWINI");
		if (envIni != null && !envIni.isBlank()) {
			File f = new File(envIni.trim());
			if (f.isFile()) {
				return f;
			}
		}
		List<File> candidates = new ArrayList<>();
		boolean isWindows = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
		if (isWindows) {
			String userProfile = System.getenv("USERPROFILE");
			if (userProfile != null) {
				candidates.add(new File(userProfile, "LDraw.ini"));
			}
			String allUsers = System.getenv("ALLUSERSPROFILE");
			if (allUsers != null) {
				candidates.add(new File(allUsers, "LDraw.ini"));
			}
			if (knownLDrawDir != null) {
				candidates.add(new File(knownLDrawDir, "LDraw.ini"));
			}
			String windir = System.getenv("WINDIR");
			if (windir != null && !windir.isBlank()) {
				candidates.add(new File(windir, "LDraw.ini"));
			}
		} else {
			String home = System.getProperty("user.home");
			if (home != null) {
				candidates.add(new File(home, ".ldrawrc"));
				candidates.add(new File(home, "ldraw.ini"));
			}
			if (knownLDrawDir != null) {
				candidates.add(new File(knownLDrawDir, "LDraw.ini"));
			}
			candidates.add(java.nio.file.Paths.get(File.separator, "etc", "ldraw.ini").toFile());
		}
		for (File candidate : candidates) {
			if (candidate.isFile()) {
				return candidate;
			}
		}
		return null;
	}

}
