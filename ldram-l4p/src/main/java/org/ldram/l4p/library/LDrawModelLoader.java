/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.library;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.ldram.common.ldram.file.ActorLine;
import org.ldram.common.ldram.file.ObjectEndLine;
import org.ldram.common.ldram.file.SceneExtensionHandler;
import org.ldram.common.ldraw.file.BlankFileLine;
import org.ldram.common.ldraw.file.Comment;
import org.ldram.common.ldraw.file.LDrawColorFileLine;
import org.ldram.common.ldraw.file.LDrawFile;
import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.file.Line;
import org.ldram.common.ldraw.file.OptionalLine;
import org.ldram.common.ldraw.file.ProjectFile;
import org.ldram.common.ldraw.file.Quadrilateral;
import org.ldram.common.ldraw.file.SubFileReference;
import org.ldram.common.ldraw.file.Triangle;
import org.ldram.common.ldraw.file.extensions.LDrawOrgLine;
import org.ldram.common.ldraw.file.extensions.ProjectFileLine;
import org.ldram.common.ldraw.file.extensions.ProjectNoFileLine;
import org.ldram.common.ldraw.file.extensions.StepLine;
import org.ldram.common.ldraw.util.LDrawFileReader;
import org.ldram.common.ldraw.util.LDrawParseIssue;
import org.ldram.common.ldraw.util.LDrawParseResult;
import org.ldram.l4p.api.L4PConfig;
import org.ldram.l4p.color.ColorExpressionParser;
import org.ldram.l4p.color.ColorRegistry;
import org.ldram.l4p.config.SearchDir;
import org.ldram.l4p.config.SearchPathResolver;
import org.ldram.l4p.geometry.BoundingBoxCalculator;
import org.ldram.l4p.geometry.CoplanarityChecker;
import org.ldram.l4p.geometry.PrimitiveCatalog;
import org.ldram.l4p.lgeo.LgeoCatalog;
import org.ldram.l4p.lgeo.LgeoElementEntry;
import org.ldram.l4p.model.BoundingBox;
import org.ldram.l4p.model.LDrawDocument;
import org.ldram.l4p.model.LDrawFileType;
import org.ldram.l4p.model.LoadedScene;
import org.ldram.l4p.pov.PovIdentifierSanitizer;

public class LDrawModelLoader {

	static {
		// Ensure 0 LDRAM NAME ... ALPHA and 0 LDRAM END lines are parsed into
		// ActorLine / ObjectEndLine
		SceneExtensionHandler.register();
	}

	private final LDrawLibraryCache libraryCache;

	public LDrawModelLoader(LDrawLibraryCache libraryCache) {
		this.libraryCache = libraryCache == null ? new LDrawLibraryCache() : libraryCache;
	}

	public LoadedScene load(L4PConfig config) throws IOException {
		File rawInput = new File(config.getInputPath());
		File initialModelDir = rawInput.getParentFile() == null ? new File(".") : rawInput.getParentFile();
		SearchPathResolver resolver = new SearchPathResolver(config.getLdrawDir(), initialModelDir);
		File inputFile = resolver.resolveInputModelFile(config.getInputPath());
		if (!inputFile.isFile()) {
			throw new IOException("Input LDraw model file not found: " + config.getInputPath());
		}
		File resolvedModelDir = inputFile.getParentFile() == null ? new File(".") : inputFile.getParentFile();
		if (!resolvedModelDir.equals(initialModelDir)) {
			resolver = new SearchPathResolver(config.getLdrawDir(), resolvedModelDir);
		}

		LDrawParseResult<ProjectFile> parsed = LDrawFileReader.readProjectFileTolerant(inputFile);
		return buildScene(inputFile, inputFile.getName(), parsed, config, resolver);
	}

	public LoadedScene load(Reader reader, String virtualFileName, L4PConfig config) throws IOException {
		SearchPathResolver resolver = new SearchPathResolver(config.getLdrawDir(), new File("."));
		LDrawParseResult<ProjectFile> parsed = LDrawFileReader.readProjectFileTolerant(reader, virtualFileName);
		return buildScene(null, virtualFileName, parsed, config, resolver);
	}

	/**
	 * Loads an in-memory {@link ProjectFile} directly without touching disk for
	 * the model/MPD input (Phase 2 extension).
	 */
	public LoadedScene load(ProjectFile projectFile, String displayName, L4PConfig config) throws IOException {
		if (projectFile == null) {
			throw new IllegalArgumentException("ProjectFile cannot be null");
		}
		String effectiveName = (displayName != null && !displayName.isBlank()) ? displayName
				: (projectFile.getMainFile() != null && projectFile.getMainFile().getFileName() != null
						? projectFile.getMainFile().getFileName()
						: "model.mpd");
		SearchPathResolver resolver = new SearchPathResolver(config.getLdrawDir(), new File("."));
		LDrawParseResult<ProjectFile> wrapped = new LDrawParseResult<>(projectFile, List.of());
		return buildScene(null, effectiveName, wrapped, config, resolver);
	}

	private LoadedScene buildScene(File inputFile, String displayFileName, LDrawParseResult<ProjectFile> parsedProject,
			L4PConfig config, SearchPathResolver resolver) throws IOException {
		List<LDrawParseIssue> diagnostics = new ArrayList<>(parsedProject.getIssues());

		LgeoCatalog lgeoCatalog = LgeoCatalog.empty();
		if (config.isLgeoOrArEnabled()) {
			File lgeoDir = LgeoCatalog.discoverLgeoDir(config.getLgeoDir(), resolver.getLdrawDir());
			if (lgeoDir != null) {
				lgeoCatalog = libraryCache.getOrLoadLgeoCatalog(lgeoDir);
			}
			if (!lgeoCatalog.isLoaded()) {
				diagnostics.add(new LDrawParseIssue(displayFileName, 0, LDrawParseIssue.Severity.WARNING,
						"LGEO / Anton Raves catalog (lg_elements.lst) not found; falling back to standard LDraw geometry.",
						""));
			}
		}

		File ldConfigFile = resolver.resolveLdConfigFile(config.getLdConfigPath(), config.isDisableLdConfig());
		ColorRegistry colorRegistry = libraryCache.getOrLoadColorRegistry(ldConfigFile);
		int defaultPartColor = ColorExpressionParser.parseToLDrawColorCode(config.getDefaultPartColorSpec(),
				colorRegistry);

		ProjectFile project = parsedProject.getValue();
		LDrawFile mainLDraw = project.getMainFile();
		if (mainLDraw == null) {
			throw new IOException("No LDraw model content found in " + displayFileName);
		}

		LDrawFile expandedMain = LegacyTransformExpander.expand(mainLDraw);
		boolean isMpd = project.getSubFiles().size() > 1;
		String rootKey = "root:" + ProjectFile.normalizeFileName(displayFileName);
		LDrawFileType rootType = classifyFileType(expandedMain, null, true, false);
		LDrawDocument rootDoc = createDocument(rootKey, displayFileName, inputFile, expandedMain, isMpd, rootType,
				false, null, null);

		Map<String, LDrawDocument> docsByKey = new LinkedHashMap<>();
		Map<String, String> refResolutionMap = new LinkedHashMap<>();
		List<LDrawDocument> orderedDocs = new ArrayList<>();
		Set<String> activeStack = new HashSet<>();
		Set<String> visited = new HashSet<>();
		Set<Integer> usedColors = new LinkedHashSet<>();
		Map<Integer, Set<Integer>> usedColorAlphas = new LinkedHashMap<>();
		Map<String, Set<Integer>> submodelAlphaVariants = new LinkedHashMap<>();
		Set<String> usedPovIdentifiers = new HashSet<>();

		docsByKey.put(rootKey, rootDoc);

		boolean[] hasEmbeddedLights = new boolean[1];
		int[] stepCount = new int[1];

		traverseAndLoad(rootDoc, project, config, resolver, lgeoCatalog, docsByKey, refResolutionMap, orderedDocs,
				activeStack, visited, usedColors, usedColorAlphas, submodelAlphaVariants, defaultPartColor, 255,
				diagnostics, hasEmbeddedLights, stepCount, true);

		// Assign unique sanitized POV identifiers in topological order
		for (LDrawDocument doc : orderedDocs) {
			String baseId = PovIdentifierSanitizer.sanitize(doc.getDisplayName());
			String id = baseId;
			int suffix = 2;
			while (!usedPovIdentifiers.add(id.toLowerCase(Locale.ROOT))) {
				id = baseId + "_" + suffix++;
			}
			doc.setPovIdentifier(id);
		}

		// Compute bounding boxes bottom-up in topological order
		for (LDrawDocument doc : orderedDocs) {
			BoundingBox bbox = BoundingBoxCalculator.computeDocumentBoundingBox(doc, docsByKey, refResolutionMap,
					config.isExcludeNonPov());
			doc.setLocalBoundingBox(bbox);
		}

		List<BoundingBox> cameraBoxes = BoundingBoxCalculator.collectCameraCalcBoxes(rootDoc, docsByKey,
				refResolutionMap, config.isExcludeNonPov());

		// Gather statistics
		int partsDat = 0;
		int primsDat = 0;
		int povEquivs = 0;
		int lgeoParts = 0;
		for (LDrawDocument doc : orderedDocs) {
			if (doc.getFileType() == LDrawFileType.PART || doc.getFileType() == LDrawFileType.SUBPART) {
				partsDat++;
				if (doc.getLgeoElement() != null) {
					lgeoParts++;
				}
			} else if (doc.getFileType() == LDrawFileType.PRIMITIVE) {
				primsDat++;
				if (doc.isSubstitutedPrimitive()) {
					povEquivs++;
				}
			}
		}

		int[] placedCounts = new int[2]; // [parts, studs]
		countPlacedPartsAndStuds(rootDoc, docsByKey, refResolutionMap, placedCounts);

		if (usedColors.isEmpty()) {
			usedColors.add(Integer.valueOf(defaultPartColor));
		}

		return new LoadedScene(inputFile, rootDoc, orderedDocs, docsByKey, refResolutionMap, usedColors,
				usedColorAlphas, submodelAlphaVariants, diagnostics, colorRegistry, lgeoCatalog, resolver, cameraBoxes,
				rootDoc.getLocalBoundingBox(), partsDat, primsDat, orderedDocs.size(), povEquivs, lgeoParts,
				placedCounts[0], placedCounts[1], stepCount[0], hasEmbeddedLights[0]);
	}

	private void traverseAndLoad(LDrawDocument doc, ProjectFile mpdProject, L4PConfig config,
			SearchPathResolver resolver, LgeoCatalog lgeoCatalog, Map<String, LDrawDocument> docsByKey,
			Map<String, String> refResolutionMap, List<LDrawDocument> orderedDocs, Set<String> activeStack,
			Set<String> visited, Set<Integer> usedColors, Map<Integer, Set<Integer>> usedColorAlphas,
			Map<String, Set<Integer>> submodelAlphaVariants, int inheritedColor, int parentAlpha,
			List<LDrawParseIssue> diagnostics, boolean[] hasEmbeddedLights, int[] stepCount, boolean isRoot)
			throws IOException {
		String key = doc.getCanonicalKey();
		activeStack.add(key);

		boolean firstVisit = !visited.contains(key);
		Map<String, Integer> seenLines = firstVisit ? new HashMap<>() : null;
		double cpaThreshold = config.getEffectiveCoplanarAngle();

		if (firstVisit && doc.isSubstitutedPrimitive()) {
			visited.add(key);
			activeStack.remove(key);
			orderedDocs.add(doc);
			return;
		}

		Deque<Integer> multiLineAlphaStack = new ArrayDeque<>();
		Integer pendingSingleLineAlpha = null;

		for (LDrawFileLine line : doc.getLdrawFile().getFileLineList()) {
			if (line instanceof BlankFileLine || line instanceof ProjectFileLine || line instanceof ProjectNoFileLine) {
				continue;
			}
			if (config.isActorAlphaEnabled() && line instanceof ActorLine) {
				ActorLine actor = (ActorLine) line;
				int clamped = Math.max(0, Math.min(255, actor.getAlpha()));
				if (actor.isMultiLined()) {
					multiLineAlphaStack.push(Integer.valueOf(clamped));
					pendingSingleLineAlpha = null;
				} else {
					pendingSingleLineAlpha = Integer.valueOf(clamped);
				}
				continue;
			}
			if (config.isActorAlphaEnabled() && line instanceof ObjectEndLine) {
				if (!multiLineAlphaStack.isEmpty()) {
					multiLineAlphaStack.pop();
				}
				pendingSingleLineAlpha = null;
				continue;
			}
			if (line instanceof StepLine) {
				if (firstVisit && (isRoot || config.getStepClockMode() == L4PConfig.StepClockMode.ALL)) {
					stepCount[0]++;
				}
				continue;
			}
			if (line instanceof Comment) {
				continue;
			}

			int currentAlpha = computeEffectiveAlpha(parentAlpha, multiLineAlphaStack, pendingSingleLineAlpha);
			pendingSingleLineAlpha = null;

			// Duplicate line check (first visit only)
			if (firstVisit && seenLines != null && config.getWarningLevel() >= 1 && line.getLineType() != null) {
				String normalizedLine = line.getLine().trim();
				Integer prevLine = seenLines.putIfAbsent(normalizedLine, Integer.valueOf(line.getSourceLineNumber()));
				if (prevLine != null) {
					diagnostics.add(new LDrawParseIssue(doc.getDisplayName(), line.getSourceLineNumber(),
							LDrawParseIssue.Severity.WARNING,
							"Identical line previously seen at line " + prevLine + ": " + normalizedLine,
							line.getRawLine()));
				}
			}

			if (line instanceof Line) {
				if (firstVisit && ((Line) line).getColor() == 16 && config.getWarningLevel() >= 1) {
					diagnostics.add(new LDrawParseIssue(doc.getDisplayName(), line.getSourceLineNumber(),
							LDrawParseIssue.Severity.WARNING, "Lines (type 2) should not use color 16 (use color 24)",
							line.getRawLine()));
				}
				continue;
			}
			if (line instanceof OptionalLine) {
				continue;
			}

			if (line instanceof LDrawColorFileLine) {
				int lineColor = ((LDrawColorFileLine) line).getColor();
				if (firstVisit && lineColor == 24) {
					diagnostics.add(new LDrawParseIssue(doc.getDisplayName(), line.getSourceLineNumber(),
							LDrawParseIssue.Severity.WARNING,
							"Color 24 is illegal for line types 1, 3, and 4", line.getRawLine()));
				}
				int effectiveColor = (lineColor == 16 || lineColor == 24) ? inheritedColor : lineColor;

				if (line instanceof Triangle || line instanceof Quadrilateral) {
					recordColorUsage(usedColors, usedColorAlphas, effectiveColor, currentAlpha);
					if (firstVisit && line instanceof Quadrilateral && config.getWarningLevel() >= 1) {
						Quadrilateral q = (Quadrilateral) line;
						double angle = CoplanarityChecker.maxQuadNonPlanarityDegrees(q.getPoint1(), q.getPoint2(),
								q.getPoint3(), q.getPoint4());
						if (angle > cpaThreshold) {
							diagnostics.add(new LDrawParseIssue(doc.getDisplayName(), line.getSourceLineNumber(),
									LDrawParseIssue.Severity.WARNING,
									String.format(Locale.ROOT,
											"Quad is non-coplanar (angle %.2f deg exceeds threshold %.2f deg)", angle,
											cpaThreshold),
									line.getRawLine()));
						}
					}
					continue;
				}

				if (line instanceof SubFileReference) {
					SubFileReference ref = (SubFileReference) line;
					String subName = ref.getSubFileName();
					if (subName == null || subName.isBlank()) {
						continue;
					}
					if ("light.dat".equalsIgnoreCase(subName.trim())) {
						hasEmbeddedLights[0] = true;
						continue;
					}

					LDrawDocument childDoc = resolveSubFile(subName, mpdProject, config, resolver, lgeoCatalog,
							docsByKey, diagnostics, doc.getDisplayName(), line.getSourceLineNumber());
					if (childDoc == null) {
						continue;
					}

					refResolutionMap.put(key + "->" + subName, childDoc.getCanonicalKey());
					if (firstVisit && !doc.getDependencyKeys().contains(childDoc.getCanonicalKey())) {
						doc.getDependencyKeys().add(childDoc.getCanonicalKey());
					}

					if (lineColor != 16 && lineColor != 24) {
						recordColorUsage(usedColors, usedColorAlphas, lineColor, currentAlpha);
					} else if (childDoc.isSubstitutedPrimitive() || isRoot || currentAlpha < 255) {
						recordColorUsage(usedColors, usedColorAlphas, effectiveColor, currentAlpha);
					}

					if (activeStack.contains(childDoc.getCanonicalKey())) {
						diagnostics.add(new LDrawParseIssue(doc.getDisplayName(), line.getSourceLineNumber(),
								LDrawParseIssue.Severity.ERROR,
								"Recursive subfile reference detected: " + subName, line.getRawLine()));
						continue;
					}

					if (currentAlpha > 0 && currentAlpha < 255 && childDoc.getFileType() == LDrawFileType.SUBMODEL) {
						submodelAlphaVariants
								.computeIfAbsent(childDoc.getCanonicalKey(), k -> new LinkedHashSet<>())
								.add(Integer.valueOf(currentAlpha));
					}

					boolean needAlphaRetraverse = currentAlpha > 0 && currentAlpha < 255
							&& childDoc.getFileType() == LDrawFileType.SUBMODEL;
					if (!visited.contains(childDoc.getCanonicalKey()) || needAlphaRetraverse) {
						traverseAndLoad(childDoc, mpdProject, config, resolver, lgeoCatalog, docsByKey,
								refResolutionMap, orderedDocs, activeStack, visited, usedColors, usedColorAlphas,
								submodelAlphaVariants, effectiveColor, currentAlpha, diagnostics, hasEmbeddedLights,
								stepCount, false);
					}
				}
			}
		}

		activeStack.remove(key);
		if (firstVisit) {
			visited.add(key);
			orderedDocs.add(doc);
		}
	}

	public static int combineAlpha(int parentAlpha, int localAlpha) {
		return (int) Math.round((parentAlpha * localAlpha) / 255.0);
	}

	private static int computeEffectiveAlpha(int parentAlpha, Deque<Integer> stack, Integer pendingSingle) {
		int alpha = parentAlpha;
		for (Integer a : stack) {
			alpha = combineAlpha(alpha, a.intValue());
		}
		if (pendingSingle != null) {
			alpha = combineAlpha(alpha, pendingSingle.intValue());
		}
		return Math.max(0, Math.min(255, alpha));
	}

	private static void recordColorUsage(Set<Integer> usedColors, Map<Integer, Set<Integer>> usedColorAlphas,
			int colorCode, int alpha) {
		usedColors.add(Integer.valueOf(colorCode));
		if (alpha > 0 && alpha < 255) {
			usedColorAlphas.computeIfAbsent(Integer.valueOf(colorCode), k -> new LinkedHashSet<>())
					.add(Integer.valueOf(alpha));
		}
	}

	private LDrawDocument resolveSubFile(String rawRef, ProjectFile mpdProject, L4PConfig config,
			SearchPathResolver resolver, LgeoCatalog lgeoCatalog, Map<String, LDrawDocument> docsByKey,
			List<LDrawParseIssue> diagnostics, String parentName, int lineNumber) throws IOException {
		String normRef = ProjectFile.normalizeFileName(rawRef);

		// 1. Check embedded MPD subfiles first (never substituted as primitives
		// or LGEO!)
		LDrawFile embedded = mpdProject.getFile(rawRef);
		if (embedded != null && embedded != mpdProject.getMainFile()) {
			String mpdKey = "mpd:" + normRef;
			LDrawDocument existing = docsByKey.get(mpdKey);
			if (existing != null) {
				return existing;
			}
			LDrawFile expanded = LegacyTransformExpander.expand(embedded);
			LDrawFileType type = classifyFileType(expanded, null, false, true);
			LDrawDocument created = createDocument(mpdKey, embedded.getFileName(), null, expanded, true, type, false,
					null, null);
			docsByKey.put(mpdKey, created);
			return created;
		}

		// 2. Look up on disk and check primitive / LGEO substitution
		SearchPathResolver.ResolvedFile resolved = resolver.resolveExternalFile(rawRef);
		PrimitiveCatalog.PrimitiveEquivalent primEq = config.isPrimitiveSubstitution()
				? PrimitiveCatalog.lookup(rawRef)
				: null;
		String lgeoPrimCode = (config.isLgeoRequested() && lgeoCatalog.isLoaded())
				? LgeoCatalog.lookupLgeoPrimitivePovCode(rawRef)
				: null;

		if (resolved == null) {
			if (primEq != null || lgeoPrimCode != null) {
				String primKey = "prim:" + (primEq != null ? primEq.getNormalizedName()
						: PrimitiveCatalog.stripNumericPrimitiveDir(rawRef));
				LDrawDocument existing = docsByKey.get(primKey);
				if (existing != null) {
					return existing;
				}
				LDrawFile synthetic = new LDrawFile();
				synthetic.setFileName(rawRef);
				String povCode = lgeoPrimCode != null ? lgeoPrimCode : primEq.getPovCode();
				LDrawDocument created = createDocument(primKey, rawRef, null, synthetic, false, LDrawFileType.PRIMITIVE,
						true, povCode, null);
				docsByKey.put(primKey, created);
				return created;
			}
			diagnostics.add(new LDrawParseIssue(parentName, lineNumber, LDrawParseIssue.Severity.ERROR,
					"Referenced subfile not found: " + rawRef, rawRef));
			return null;
		}

		File file = resolved.getFile();
		String fileKey = "file:" + file.getCanonicalPath().toLowerCase(Locale.ROOT);
		LDrawDocument existing = docsByKey.get(fileKey);
		if (existing != null) {
			return existing;
		}

		LDrawLibraryCache.CachedLDrawFile cached = libraryCache.getOrLoadFile(file);
		LDrawFile ldrawFile = cached.getFile();
		LDrawFileType type = classifyFileType(ldrawFile, resolved.getSearchDir(), false, false);

		boolean substitute = (primEq != null || lgeoPrimCode != null) && type == LDrawFileType.PRIMITIVE;
		String povCode = null;
		if (substitute) {
			povCode = lgeoPrimCode != null ? lgeoPrimCode : primEq.getPovCode();
		}

		LgeoElementEntry lgeoEntry = null;
		if (type == LDrawFileType.PART && config.isLgeoOrArEnabled() && lgeoCatalog.isLoaded()) {
			lgeoEntry = lgeoCatalog.lookupElement(rawRef, config.getEffectiveLgeoLibraryOrder());
		}

		LDrawDocument created = createDocument(fileKey, rawRef.trim(), file, ldrawFile, false, type, substitute,
				povCode, lgeoEntry);
		docsByKey.put(fileKey, created);
		return created;
	}

	private static LDrawDocument createDocument(String key, String displayName, File sourceFile, LDrawFile ldrawFile,
			boolean embeddedInMpd, LDrawFileType fileType, boolean substitutedPrimitive, String primitivePovCode,
			LgeoElementEntry lgeoElement) {
		LDrawDocument doc = new LDrawDocument(key, displayName, sourceFile, ldrawFile, embeddedInMpd, fileType);
		doc.setSubstitutedPrimitive(substitutedPrimitive);
		doc.setPrimitivePovCode(primitivePovCode);
		doc.setLgeoElement(lgeoElement);
		extractMetadata(doc);
		return doc;
	}

	private static void extractMetadata(LDrawDocument doc) {
		boolean hasSolid = false;
		for (LDrawFileLine line : doc.getLdrawFile().getFileLineList()) {
			if (line instanceof Comment && !(line instanceof BlankFileLine) && !(line instanceof ProjectFileLine)
					&& !(line instanceof ProjectNoFileLine)) {
				String text = ((Comment) line).getComment();
				if (text != null && !text.isBlank()) {
					if (doc.getTitle() == null) {
						doc.setTitle(text.trim());
					}
					if (text.trim().toLowerCase(Locale.ROOT).startsWith("author:")) {
						doc.setAuthor(text.trim().substring("author:".length()).trim());
					}
				}
			} else if (line instanceof Triangle || line instanceof Quadrilateral || line instanceof SubFileReference) {
				hasSolid = true;
			}
		}
		doc.setLinesOnly(!hasSolid);
	}

	public static LDrawFileType classifyFileType(LDrawFile file, SearchDir searchDir, boolean isRootModel,
			boolean isMpdSubmodel) {
		if (isRootModel) {
			return LDrawFileType.MODEL;
		}
		for (LDrawFileLine line : file.getFileLineList()) {
			if (line instanceof LDrawOrgLine) {
				LDrawOrgLine org = (LDrawOrgLine) line;
				if (org.isPrimitiveType()) {
					return LDrawFileType.PRIMITIVE;
				}
				if (org.isPartType()) {
					return LDrawFileType.PART;
				}
				if (org.isSubpartType()) {
					return LDrawFileType.SUBPART;
				}
				if (org.isModelType()) {
					return LDrawFileType.SUBMODEL;
				}
			} else if (line instanceof Comment) {
				String text = ((Comment) line).getComment();
				if (text != null) {
					String upper = text.trim().toUpperCase(Locale.ROOT);
					if (upper.contains("UNOFFICIAL PART") || upper.contains("ORIGINAL LDRAW PART")
							|| upper.equals("PART")) {
						return LDrawFileType.PART;
					}
					if (upper.contains("UNOFFICIAL SUBPART") || upper.contains("SUBPART")) {
						return LDrawFileType.SUBPART;
					}
					if (upper.contains("UNOFFICIAL PRIMITIVE") || upper.contains("ORIGINAL LDRAW PRIMITIVE")
							|| upper.equals("PRIMITIVE")) {
						return LDrawFileType.PRIMITIVE;
					}
				}
			}
		}
		if (searchDir != null) {
			if (searchDir.isDefaultPrimitive()) {
				return LDrawFileType.PRIMITIVE;
			}
			if (searchDir.isDefaultPart()) {
				return LDrawFileType.PART;
			}
		}
		return isMpdSubmodel ? LDrawFileType.SUBMODEL : LDrawFileType.PART;
	}

	private static void countPlacedPartsAndStuds(LDrawDocument doc, Map<String, LDrawDocument> docsByKey,
			Map<String, String> refMap, int[] counts) {
		for (LDrawFileLine line : doc.getLdrawFile().getFileLineList()) {
			if (line instanceof SubFileReference) {
				SubFileReference ref = (SubFileReference) line;
				String childKey = refMap.get(doc.getCanonicalKey() + "->" + ref.getSubFileName());
				LDrawDocument child = childKey == null ? null : docsByKey.get(childKey);
				if (child == null) {
					continue;
				}
				if (PrimitiveCatalog.isStudPrimitive(ref.getSubFileName())) {
					counts[1]++;
				} else if (child.getFileType() == LDrawFileType.PART) {
					counts[0]++;
					countStudsInDoc(child, docsByKey, refMap, counts);
				} else if (child.getFileType() == LDrawFileType.SUBMODEL) {
					countPlacedPartsAndStuds(child, docsByKey, refMap, counts);
				}
			}
		}
	}

	private static void countStudsInDoc(LDrawDocument doc, Map<String, LDrawDocument> docsByKey,
			Map<String, String> refMap, int[] counts) {
		for (LDrawFileLine line : doc.getLdrawFile().getFileLineList()) {
			if (line instanceof SubFileReference) {
				SubFileReference ref = (SubFileReference) line;
				if (PrimitiveCatalog.isStudPrimitive(ref.getSubFileName())) {
					counts[1]++;
				} else {
					String childKey = refMap.get(doc.getCanonicalKey() + "->" + ref.getSubFileName());
					LDrawDocument child = childKey == null ? null : docsByKey.get(childKey);
					if (child != null && child.getFileType() != LDrawFileType.PRIMITIVE) {
						countStudsInDoc(child, docsByKey, refMap, counts);
					}
				}
			}
		}
	}

}
