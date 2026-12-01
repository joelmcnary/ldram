/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.library;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.ldram.common.ldraw.file.LDrawFile;
import org.ldram.common.ldraw.util.LDrawFileReader;
import org.ldram.common.ldraw.util.LDrawParseIssue;
import org.ldram.common.ldraw.util.LDrawParseResult;
import org.ldram.l4p.color.ColorRegistry;
import org.ldram.l4p.lgeo.LgeoCatalog;

import lombok.Getter;

/**
 * Thread-safe cross-frame cache for parsed LDraw library parts, primitives, and
 * ldconfig.ldr color tables.
 */
public class LDrawLibraryCache {

	@Getter
	public static class CachedLDrawFile {
		private final long lastModified;
		private final LDrawFile file;
		private final List<LDrawParseIssue> issues;

		public CachedLDrawFile(long lastModified, LDrawFile file, List<LDrawParseIssue> issues) {
			this.lastModified = lastModified;
			this.file = file;
			this.issues = issues;
		}
	}

	private static class CachedColorRegistry {
		final long lastModified;
		final ColorRegistry registry;

		CachedColorRegistry(long lastModified, ColorRegistry registry) {
			this.lastModified = lastModified;
			this.registry = registry;
		}
	}

	private final Map<String, CachedLDrawFile> fileCache = new ConcurrentHashMap<>();
	private final Map<String, CachedColorRegistry> colorCache = new ConcurrentHashMap<>();
	private final Map<String, LgeoCatalog> lgeoCache = new ConcurrentHashMap<>();

	public CachedLDrawFile getOrLoadFile(File file) throws IOException {
		String key = file.getCanonicalPath();
		long modified = file.lastModified();
		CachedLDrawFile existing = fileCache.get(key);
		if (existing != null && existing.getLastModified() == modified) {
			return existing;
		}
		LDrawParseResult<LDrawFile> parsed = LDrawFileReader.readFileTolerant(file);
		LDrawFile expanded = LegacyTransformExpander.expand(parsed.getValue());
		CachedLDrawFile created = new CachedLDrawFile(modified, expanded, parsed.getIssues());
		fileCache.put(key, created);
		return created;
	}

	public ColorRegistry getOrLoadColorRegistry(File ldConfigFile) throws IOException {
		if (ldConfigFile == null || !ldConfigFile.isFile()) {
			return new ColorRegistry();
		}
		String key = ldConfigFile.getCanonicalPath();
		long modified = ldConfigFile.lastModified();
		CachedColorRegistry existing = colorCache.get(key);
		if (existing != null && existing.lastModified == modified) {
			return existing.registry;
		}
		ColorRegistry registry = new ColorRegistry();
		registry.loadLdConfig(ldConfigFile);
		colorCache.put(key, new CachedColorRegistry(modified, registry));
		return registry;
	}

	public LgeoCatalog getOrLoadLgeoCatalog(File lgeoDir) throws IOException {
		if (lgeoDir == null || !lgeoDir.isDirectory()) {
			return LgeoCatalog.empty();
		}
		String key = lgeoDir.getCanonicalPath();
		LgeoCatalog existing = lgeoCache.get(key);
		if (existing != null) {
			return existing;
		}
		LgeoCatalog loaded = LgeoCatalog.load(lgeoDir);
		lgeoCache.put(key, loaded);
		return loaded;
	}

	public int getCachedFileCount() {
		return fileCache.size();
	}

	public void clear() {
		fileCache.clear();
		colorCache.clear();
		lgeoCache.clear();
	}

}
