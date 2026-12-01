/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.api;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

import org.ldram.common.ldraw.file.ProjectFile;
import org.ldram.common.ldraw.util.LDrawParseIssue;
import org.ldram.l4p.color.ColorRegistry;
import org.ldram.l4p.config.SearchPathResolver;
import org.ldram.l4p.geometry.PrimitiveCatalog;
import org.ldram.l4p.library.LDrawLibraryCache;
import org.ldram.l4p.library.LDrawModelLoader;
import org.ldram.l4p.model.LoadedScene;
import org.ldram.l4p.pov.PovGenerator;

/**
 * Primary thread-safe Java API for converting LDraw models (.dat, .ldr, .mpd)
 * into POV-Ray scene description files (.pov). Instances may be safely reused
 * across frames to share the parsed LDraw library cache.
 */
public class L4PConverter {

	private final LDrawLibraryCache libraryCache;
	private final L4PExtensionHook extensionHook;

	public L4PConverter() {
		this(new LDrawLibraryCache(), L4PExtensionHook.NO_OP);
	}

	public L4PConverter(LDrawLibraryCache libraryCache) {
		this(libraryCache, L4PExtensionHook.NO_OP);
	}

	public L4PConverter(LDrawLibraryCache libraryCache, L4PExtensionHook extensionHook) {
		this.libraryCache = libraryCache == null ? new LDrawLibraryCache() : libraryCache;
		this.extensionHook = extensionHook == null ? L4PExtensionHook.NO_OP : extensionHook;
	}

	public LDrawLibraryCache getLibraryCache() {
		return libraryCache;
	}

	/**
	 * Executes the configured L4P action (conversion to file, -check, -pp, or
	 * -pc).
	 */
	public L4PResult convert(L4PConfig config) throws IOException {
		if (config.isPrintPrimitives()) {
			return runPrintPrimitives(config);
		}
		if (config.isPrintColors()) {
			return runPrintColors(config);
		}
		if (config.getInputPath() == null || config.getInputPath().isBlank()) {
			throw new IllegalArgumentException("Input LDraw file path is required");
		}
		if (config.isCheckOnly()) {
			return check(config);
		}

		LDrawModelLoader loader = new LDrawModelLoader(libraryCache);
		LoadedScene scene = loader.load(config);

		File outputFile = resolveOutputFile(config, scene);
		if (outputFile.exists() && !config.isOverwrite()) {
			throw new IOException("Output file already exists (use -o to overwrite): " + outputFile.getAbsolutePath());
		}
		File parent = outputFile.getParentFile();
		if (parent != null && !parent.exists() && !parent.mkdirs()) {
			throw new IOException("Unable to create output directory: " + parent.getAbsolutePath());
		}

		try (Writer writer = new BufferedWriter(
				new OutputStreamWriter(new FileOutputStream(outputFile), StandardCharsets.UTF_8))) {
			PovGenerator.generate(scene, config, extensionHook, writer);
		}

		int exitCode = scene.hasErrors() ? 1 : 0;
		return new L4PResult(exitCode, outputFile, scene, scene.getDiagnostics(), null);
	}

	/**
	 * Converts the input file specified by {@code config} and writes POV-Ray SDL
	 * directly to {@code out}.
	 */
	public L4PResult convert(L4PConfig config, Writer out) throws IOException {
		if (config.isPrintPrimitives()) {
			L4PResult res = runPrintPrimitives(config);
			if (res.getTextOutput() != null) {
				out.write(res.getTextOutput());
				out.flush();
			}
			return res;
		}
		if (config.isPrintColors()) {
			L4PResult res = runPrintColors(config);
			if (res.getTextOutput() != null) {
				out.write(res.getTextOutput());
				out.flush();
			}
			return res;
		}

		LDrawModelLoader loader = new LDrawModelLoader(libraryCache);
		LoadedScene scene = loader.load(config);
		if (!config.isCheckOnly()) {
			PovGenerator.generate(scene, config, extensionHook, out);
		}
		int exitCode = scene.hasErrors() ? 1 : 0;
		return new L4PResult(exitCode, null, scene, scene.getDiagnostics(), null);
	}

	/**
	 * Converts an in-memory LDraw/MPD stream into POV-Ray SDL written to
	 * {@code out}.
	 */
	public L4PResult convert(Reader inputReader, String virtualFileName, L4PConfig config, Writer out)
			throws IOException {
		LDrawModelLoader loader = new LDrawModelLoader(libraryCache);
		LoadedScene scene = loader.load(inputReader, virtualFileName, config);
		if (!config.isCheckOnly()) {
			PovGenerator.generate(scene, config, extensionHook, out);
		}
		int exitCode = scene.hasErrors() ? 1 : 0;
		return new L4PResult(exitCode, null, scene, scene.getDiagnostics(), null);
	}

	/**
	 * Converts an in-memory {@link ProjectFile} directly into POV-Ray SDL
	 * without writing intermediate .mpd files to disk.
	 */
	public L4PResult convert(ProjectFile projectFile, L4PConfig config, Writer out) throws IOException {
		return convert(projectFile, null, config, out);
	}

	/**
	 * Converts an in-memory {@link ProjectFile} with an explicit display name
	 * directly into POV-Ray SDL written to {@code out}.
	 */
	public L4PResult convert(ProjectFile projectFile, String displayName, L4PConfig config, Writer out)
			throws IOException {
		LDrawModelLoader loader = new LDrawModelLoader(libraryCache);
		LoadedScene scene = loader.load(projectFile, displayName, config);
		if (!config.isCheckOnly()) {
			PovGenerator.generate(scene, config, extensionHook, out);
		}
		int exitCode = scene.hasErrors() ? 1 : 0;
		return new L4PResult(exitCode, null, scene, scene.getDiagnostics(), null);
	}

	/**
	 * Runs model validation (-check) without writing any .pov output file.
	 */
	public L4PResult check(L4PConfig config) throws IOException {
		LDrawModelLoader loader = new LDrawModelLoader(libraryCache);
		LoadedScene scene = loader.load(config);
		String report = formatDiagnosticsReport(scene.getDiagnostics());
		int exitCode = scene.hasErrors() ? 1 : 0;
		return new L4PResult(exitCode, null, scene, scene.getDiagnostics(), report);
	}

	private L4PResult runPrintPrimitives(L4PConfig config) {
		if (config.isCheckOnly()) {
			SearchPathResolver resolver = new SearchPathResolver(config.getLdrawDir(), new File("."));
			File pDir = new File(resolver.getLdrawDir(), "P");
			if (!pDir.isDirectory()) {
				pDir = new File(resolver.getLdrawDir(), "p");
			}
			String report = PrimitiveCatalog.checkPrimitivesDirectory(pDir);
			return new L4PResult(0, null, null, Collections.emptyList(), report);
		}
		StringBuilder sb = new StringBuilder();
		sb.append("L4P built-in POV-Ray primitive equivalents:").append(System.lineSeparator());
		for (String name : PrimitiveCatalog.listSupportedPrimitiveNames()) {
			sb.append("  ").append(name).append(System.lineSeparator());
		}
		return new L4PResult(0, null, null, Collections.emptyList(), sb.toString());
	}

	private L4PResult runPrintColors(L4PConfig config) throws IOException {
		SearchPathResolver resolver = new SearchPathResolver(config.getLdrawDir(), new File("."));
		File ldConfig = resolver.resolveLdConfigFile(config.getLdConfigPath(), config.isDisableLdConfig());
		ColorRegistry registry = libraryCache.getOrLoadColorRegistry(ldConfig);
		String table = registry.formatColorTable();
		return new L4PResult(0, null, null, Collections.emptyList(), table);
	}

	public static File resolveOutputFile(L4PConfig config, LoadedScene scene) {
		if (config.getOutputPath() != null && !config.getOutputPath().isBlank()) {
			File out = new File(config.getOutputPath());
			if (out.isDirectory() && scene.getInputFile() != null) {
				return new File(out, replaceExtensionWithPov(scene.getInputFile().getName()));
			}
			return out;
		}
		File in = scene.getInputFile() != null ? scene.getInputFile() : new File(config.getInputPath());
		String povName = replaceExtensionWithPov(in.getName());
		File parent = in.getParentFile();
		return parent == null ? new File(povName) : new File(parent, povName);
	}

	private static String replaceExtensionWithPov(String fileName) {
		int dot = fileName.lastIndexOf('.');
		if (dot > 0) {
			return fileName.substring(0, dot) + ".pov";
		}
		return fileName + ".pov";
	}

	public static String formatDiagnosticsReport(List<LDrawParseIssue> diagnostics) {
		StringBuilder sb = new StringBuilder();
		int errors = 0;
		int warnings = 0;
		for (LDrawParseIssue issue : diagnostics) {
			if (issue.getSeverity() == LDrawParseIssue.Severity.ERROR) {
				errors++;
			} else if (issue.getSeverity() == LDrawParseIssue.Severity.WARNING) {
				warnings++;
			}
			sb.append(issue.toString()).append(System.lineSeparator());
		}
		sb.append("Check complete: ").append(errors).append(" error(s), ").append(warnings).append(" warning(s).")
				.append(System.lineSeparator());
		return sb.toString();
	}

}
