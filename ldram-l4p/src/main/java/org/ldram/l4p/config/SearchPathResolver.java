/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.config;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

import org.ldram.common.util.Environment;

import lombok.Getter;

@Getter
public class SearchPathResolver {

	public static class ResolvedFile {
		private final File file;
		private final SearchDir searchDir;

		public ResolvedFile(File file, SearchDir searchDir) {
			this.file = file;
			this.searchDir = searchDir;
		}

		public File getFile() {
			return file;
		}

		public SearchDir getSearchDir() {
			return searchDir;
		}
	}

	private final File ldrawDir;
	private final File modelDir;
	private final String ldrawDirOrigin;
	private final List<SearchDir> searchDirs;
	private final boolean usingDefaultSearchDirs;
	private final Map<String, Map<String, File>> directoryIndexCache = new ConcurrentHashMap<>();

	public SearchPathResolver(File explicitLDrawDir, File modelDir) {
		LDrawDirResult dirResult = discoverLDrawDir(explicitLDrawDir);
		this.ldrawDir = dirResult.dir;
		this.modelDir = modelDir == null ? new File(".") : modelDir;
		this.ldrawDirOrigin = dirResult.origin;

		LDrawIniLoader ini = LDrawIniLoader.load(this.ldrawDir);
		SearchDirsResult sdResult = buildSearchDirs(this.ldrawDir, modelDir, ini);
		this.searchDirs = Collections.unmodifiableList(sdResult.dirs);
		this.usingDefaultSearchDirs = sdResult.isDefault;
	}

	private static class LDrawDirResult {
		final File dir;
		final String origin;

		LDrawDirResult(File dir, String origin) {
			this.dir = dir;
			this.origin = origin;
		}
	}

	private static class SearchDirsResult {
		final List<SearchDir> dirs;
		final boolean isDefault;

		SearchDirsResult(List<SearchDir> dirs, boolean isDefault) {
			this.dirs = dirs;
			this.isDefault = isDefault;
		}
	}

	private static LDrawDirResult discoverLDrawDir(File explicitLDrawDir) {
		if (explicitLDrawDir != null) {
			return new LDrawDirResult(explicitLDrawDir, "-ldd option");
		}
		String envLDrawDir = System.getenv("LDRAWDIR");
		if (envLDrawDir != null && !envLDrawDir.isBlank()) {
			return new LDrawDirResult(new File(envLDrawDir.trim()), "LDRAWDIR environment variable");
		}
		String ldramProp = Environment.getProperty("ldrawdir.location");
		if (ldramProp != null && !ldramProp.isBlank()) {
			return new LDrawDirResult(new File(ldramProp.trim()), "ldrawdir.location property");
		}
		LDrawIniLoader ini = LDrawIniLoader.load(null);
		if (ini.getBaseDirectory() != null && !ini.getBaseDirectory().isBlank()) {
			return new LDrawDirResult(new File(ini.getBaseDirectory()), "ldraw.ini");
		}
		boolean isWindows = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
		List<File> typical = new ArrayList<>();
		if (isWindows) {
			String systemDrive = System.getenv("SystemDrive");
			String driveRoot = (systemDrive != null && !systemDrive.isBlank()) ? systemDrive + File.separator
					: "C:" + File.separator;
			typical.add(new File(driveRoot, "LDraw"));
		} else {
			String home = System.getProperty("user.home");
			if (home != null) {
				typical.add(new File(home, "LDRAW"));
				typical.add(new File(home, "Library" + File.separator + "LDRAW"));
			}
			typical.add(java.nio.file.Paths.get(File.separator, "Library", "LDRAW").toFile());
			typical.add(java.nio.file.Paths.get(File.separator, "usr", "local", "share", "LDRAW").toFile());
		}
		typical.add(new File("."));
		for (File candidate : typical) {
			if (hasLDrawSubdirs(candidate)) {
				return new LDrawDirResult(candidate, "auto-detected");
			}
		}
		return new LDrawDirResult(null, "not found");
	}

	public static boolean hasLDrawSubdirs(File dir) {
		if (dir == null || !dir.isDirectory()) {
			return false;
		}
		File pDir = findChildCaseInsensitive(dir, "P");
		File partsDir = findChildCaseInsensitive(dir, "PARTS");
		return pDir != null && pDir.isDirectory() && partsDir != null && partsDir.isDirectory();
	}

	private static SearchDirsResult buildSearchDirs(File ldrawDir, File modelDir, LDrawIniLoader ini) {
		List<String> rawEntries = new ArrayList<>();
		boolean isDefault = false;

		String envSearch = System.getenv("LDRAWSEARCH");
		if (envSearch != null && !envSearch.isBlank()) {
			for (String entry : envSearch.split("\\|")) {
				if (!entry.isBlank()) {
					rawEntries.add(entry.trim());
				}
			}
		} else {
			Map<Integer, String> numberedEnv = new TreeMap<>();
			for (Map.Entry<String, String> entry : System.getenv().entrySet()) {
				String key = entry.getKey();
				if (key.startsWith("LDRAWSEARCH") && key.length() > "LDRAWSEARCH".length()) {
					try {
						int idx = Integer.parseInt(key.substring("LDRAWSEARCH".length()));
						numberedEnv.put(Integer.valueOf(idx), entry.getValue());
					} catch (NumberFormatException ignored) {
						// ignore non-numeric LDRAWSEARCH* env vars
					}
				}
			}
			if (!numberedEnv.isEmpty()) {
				rawEntries.addAll(numberedEnv.values());
			} else if (!ini.getSearchDirEntries().isEmpty()) {
				rawEntries.addAll(ini.getSearchDirEntries());
			} else {
				isDefault = true;
				rawEntries.add("<MODELDIR>");
				rawEntries.add("<HIDE><DEFPRIM><LDRAWDIR>/P");
				rawEntries.add("<DEFPART><LDRAWDIR>/PARTS");
				rawEntries.add("<LDRAWDIR>/MODELS");
			}
		}

		List<SearchDir> dirs = new ArrayList<>();
		for (String raw : rawEntries) {
			SearchDir parsed = parseSearchDirEntry(raw, ldrawDir, modelDir);
			if (parsed != null) {
				dirs.add(parsed);
			}
		}
		return new SearchDirsResult(dirs, isDefault);
	}

	public static SearchDir parseSearchDirEntry(String raw, File ldrawDir, File modelDir) {
		String remaining = raw.trim();
		boolean skip = false;
		boolean hide = false;
		boolean defPart = false;
		boolean defPrim = false;

		boolean foundFlag = true;
		while (foundFlag) {
			foundFlag = false;
			String upper = remaining.toUpperCase(Locale.ROOT);
			if (upper.startsWith("<SKIP>")) {
				skip = true;
				remaining = remaining.substring(6).trim();
				foundFlag = true;
			} else if (upper.startsWith("<HIDE>")) {
				hide = true;
				remaining = remaining.substring(6).trim();
				foundFlag = true;
			} else if (upper.startsWith("<SHOW>")) {
				hide = false;
				remaining = remaining.substring(6).trim();
				foundFlag = true;
			} else if (upper.startsWith("<DEFPART>")) {
				defPart = true;
				remaining = remaining.substring(9).trim();
				foundFlag = true;
			} else if (upper.startsWith("<DEFPRIM>")) {
				defPrim = true;
				remaining = remaining.substring(9).trim();
				foundFlag = true;
			}
		}

		String ldrawPath = ldrawDir == null ? "" : ldrawDir.getPath();
		String modelPath = modelDir == null ? "." : modelDir.getPath();
		String homePath = System.getenv("USERPROFILE");
		if (homePath == null || homePath.isBlank()) {
			homePath = System.getProperty("user.home", ".");
		}

		String expanded = replaceIgnoreCase(remaining, "<LDRAWDIR>", ldrawPath);
		expanded = replaceIgnoreCase(expanded, "<MODELDIR>", modelPath);
		expanded = replaceIgnoreCase(expanded, "<HOMEDIR>", homePath);
		if (expanded.isBlank()) {
			return null;
		}
		if (ldrawDir == null && remaining.toUpperCase(Locale.ROOT).contains("<LDRAWDIR>")) {
			return null;
		}
		File dir = new File(expanded);
		String norm = expanded.replace('\\', '/').toLowerCase(Locale.ROOT);
		if (ldrawDir != null) {
			String ldrawNorm = ldrawPath.replace('\\', '/').toLowerCase(Locale.ROOT);
			if (norm.equals(ldrawNorm + "/parts")) {
				defPart = true;
			} else if (norm.equals(ldrawNorm + "/p")) {
				defPrim = true;
			}
		}
		return new SearchDir(dir, skip, hide, defPart, defPrim);
	}

	private static String replaceIgnoreCase(String text, String token, String replacement) {
		int idx = text.toUpperCase(Locale.ROOT).indexOf(token.toUpperCase(Locale.ROOT));
		if (idx < 0) {
			return text;
		}
		return text.substring(0, idx) + replacement + text.substring(idx + token.length());
	}

	public ResolvedFile resolveExternalFile(String reference) {
		if (reference == null || reference.isBlank()) {
			return null;
		}
		String cleanRef = reference.trim();
		if (cleanRef.length() >= 2 && cleanRef.startsWith("\"") && cleanRef.endsWith("\"")) {
			cleanRef = cleanRef.substring(1, cleanRef.length() - 1).trim();
		}
		String[] segments = cleanRef.replace('\\', '/').split("/");

		for (SearchDir searchDir : searchDirs) {
			if (searchDir.isSkip() || !searchDir.getDirectory().isDirectory()) {
				continue;
			}
			File found = resolveRelativeCaseInsensitive(searchDir.getDirectory(), segments);
			if (found != null && found.isFile()) {
				return new ResolvedFile(found, searchDir);
			}
		}
		return null;
	}

	public File resolveLdConfigFile(String explicitPath, boolean disabled) {
		if (disabled) {
			return null;
		}
		if (explicitPath != null && !explicitPath.isBlank()) {
			File direct = new File(explicitPath);
			if (direct.isFile()) {
				return direct;
			}
			if (ldrawDir != null) {
				File inLDraw = findChildCaseInsensitive(ldrawDir, explicitPath);
				if (inLDraw != null && inLDraw.isFile()) {
					return inLDraw;
				}
			}
			return null;
		}
		if (ldrawDir != null) {
			return findChildCaseInsensitive(ldrawDir, "ldconfig.ldr");
		}
		return null;
	}

	public File resolveInputModelFile(String inputPath) {
		File direct = new File(inputPath);
		if (direct.isFile()) {
			return direct;
		}
		String[] exts = new String[] { ".dat", ".ldr", ".mpd" };
		for (String ext : exts) {
			File candidate = new File(inputPath + ext);
			if (candidate.isFile()) {
				return candidate;
			}
		}
		ResolvedFile inSearch = resolveExternalFile(inputPath);
		if (inSearch != null) {
			return inSearch.getFile();
		}
		for (String ext : exts) {
			ResolvedFile inSearchExt = resolveExternalFile(inputPath + ext);
			if (inSearchExt != null) {
				return inSearchExt.getFile();
			}
		}
		return direct;
	}

	public File getPrimitivesDirectory() {
		if (ldrawDir == null) {
			return null;
		}
		return findChildCaseInsensitive(ldrawDir, "P");
	}

	private File resolveRelativeCaseInsensitive(File root, String[] segments) {
		File current = root;
		for (String seg : segments) {
			if (seg.isEmpty() || ".".equals(seg)) {
				continue;
			}
			File direct = new File(current, seg);
			if (direct.exists()) {
				current = direct;
				continue;
			}
			File matched = findChildCached(current, seg);
			if (matched == null) {
				return null;
			}
			current = matched;
		}
		return current;
	}

	private File findChildCached(File dir, String childName) {
		String key = dir.getAbsolutePath();
		Map<String, File> listing = directoryIndexCache.computeIfAbsent(key, k -> {
			Map<String, File> map = new ConcurrentHashMap<>();
			File[] children = dir.listFiles();
			if (children != null) {
				for (File child : children) {
					map.put(child.getName().toLowerCase(Locale.ROOT), child);
				}
			}
			return map;
		});
		return listing.get(childName.toLowerCase(Locale.ROOT));
	}

	public static File findChildCaseInsensitive(File dir, String childName) {
		if (dir == null || !dir.isDirectory()) {
			return null;
		}
		File direct = new File(dir, childName);
		if (direct.exists()) {
			return direct;
		}
		File[] children = dir.listFiles();
		if (children != null) {
			for (File child : children) {
				if (child.getName().equalsIgnoreCase(childName)) {
					return child;
				}
			}
		}
		return null;
	}

}
