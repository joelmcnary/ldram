/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.pov;

import java.io.IOException;
import java.io.Writer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.math3.linear.RealMatrix;
import org.ldram.common.ldram.file.ActorLine;
import org.ldram.common.ldram.file.ObjectEndLine;
import org.ldram.common.ldraw.file.BlankFileLine;
import org.ldram.common.ldraw.file.Comment;
import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.file.Line;
import org.ldram.common.ldraw.file.OptionalLine;
import org.ldram.common.ldraw.file.Quadrilateral;
import org.ldram.common.ldraw.file.SubFileReference;
import org.ldram.common.ldraw.file.Triangle;
import org.ldram.common.ldraw.file.extensions.L3pMetaLine;
import org.ldram.common.ldraw.file.extensions.ProjectFileLine;
import org.ldram.common.ldraw.file.extensions.ProjectNoFileLine;
import org.ldram.common.ldraw.file.extensions.StepLine;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationMatrix;
import org.ldram.l4p.api.L4PConfig;
import org.ldram.l4p.api.L4PExtensionHook;
import org.ldram.l4p.color.ColorRegistry;
import org.ldram.l4p.color.LDrawColor;
import org.ldram.l4p.geometry.CoplanarityChecker;
import org.ldram.l4p.geometry.PrimitiveCatalog;
import org.ldram.l4p.geometry.SeamCalculator;
import org.ldram.l4p.lgeo.LgeoElementEntry;
import org.ldram.l4p.library.LDrawModelLoader;
import org.ldram.l4p.model.BoundingBox;
import org.ldram.l4p.model.LDrawDocument;
import org.ldram.l4p.model.LDrawFileType;
import org.ldram.l4p.model.LoadedScene;

public final class PovGeometryWriter {

	private static final String NL = "\n";

	private PovGeometryWriter() {
	}

	public static void writeAllDocuments(LoadedScene scene, L4PConfig config, L4PExtensionHook hook, Writer out)
			throws IOException {
		for (LDrawDocument doc : scene.getOrderedDocuments()) {
			writeDocument(doc, scene, config, hook, out, 255);
			Set<Integer> alphaVariants = scene.getSubmodelAlphaVariants().get(doc.getCanonicalKey());
			if (alphaVariants != null && doc.getFileType() == LDrawFileType.SUBMODEL) {
				for (Integer alphaObj : alphaVariants) {
					int a = alphaObj.intValue();
					if (a > 0 && a < 255) {
						writeDocument(doc, scene, config, hook, out, a);
					}
				}
			}
		}
	}

	private static void writeDocument(LDrawDocument doc, LoadedScene scene, L4PConfig config, L4PExtensionHook hook,
			Writer out, int documentAlpha) throws IOException {
		String baseId = doc.getPovIdentifier();
		String id = documentAlpha < 255 ? (baseId + "_a" + documentAlpha) : baseId;
		String sectionLabel = sectionLabel(doc.getFileType());

		out.write("//// " + sectionLabel + " " + doc.getDisplayName()
				+ (documentAlpha < 255 ? " (ALPHA " + documentAlpha + ")" : "") + NL);
		out.write("#ifndef (" + id + ")" + NL);

		// Custom part override via extension hook (e.g. CustomOverrideRegistry)
		String hookOverride = (hook == null || documentAlpha < 255) ? null
				: hook.resolvePartOverride(doc, scene, config);
		if (hookOverride != null) {
			out.write("#declare " + id + " = " + hookOverride + NL);
			out.write("#end // ifndef (" + id + ")" + NL + NL + NL);
			return;
		}

		// LGEO / Anton Raves part substitution (FR-6.2)
		LgeoElementEntry lgeo = doc.getLgeoElement();
		if (lgeo != null && documentAlpha >= 255) {
			writeLgeoPartDeclaration(doc, lgeo, id, out);
			return;
		}

		// Substituted POV primitive
		if (doc.isSubstitutedPrimitive() && doc.getPrimitivePovCode() != null) {
			out.write("#declare " + id + " = " + doc.getPrimitivePovCode() + NL);
			out.write("#end // ifndef (" + id + ")" + NL + NL + NL);
			return;
		}

		// Lines-only / empty documents produce an empty stub only if root model
		if (doc.isLinesOnly() && doc.getFileType() != LDrawFileType.MODEL) {
			out.write("// Lines-only document (no solid geometry)" + NL);
			out.write("#end // ifndef (" + id + ")" + NL + NL + NL);
			return;
		}

		boolean isPart = doc.getFileType() == LDrawFileType.PART;
		boolean isModelOrSubmodel = doc.getFileType() == LDrawFileType.MODEL
				|| doc.getFileType() == LDrawFileType.SUBMODEL;
		boolean useStepClock = shouldApplyStepClock(doc, config);

		StringBuilder body = new StringBuilder();
		int elementCount = renderDocumentBody(doc, scene, config, isModelOrSubmodel, useStepClock, documentAlpha, body);

		if (elementCount == 0) {
			if (isPart && !doc.getLocalBoundingBox().isEmpty()) {
				BoundingBox bb = doc.getLocalBoundingBox();
				out.write("#declare " + id + " = box { " + formatVec(bb.getMin()) + ", " + formatVec(bb.getMax())
						+ " }" + NL);
			} else {
				out.write("#declare " + id + " = union { sphere { <0,0,0>, 0.0001 pigment { rgbt 1 } no_shadow } }"
						+ NL);
			}
			out.write("#end // ifndef (" + id + ")" + NL + NL + NL);
			return;
		}

		String container = (elementCount == 1 && !useStepClock) ? "object {" : "union {";

		if (isPart && !doc.getLocalBoundingBox().isEmpty()) {
			BoundingBox bb = doc.getLocalBoundingBox();
			out.write("#declare " + id + " = #if (L3Quality = 0) box { " + formatVec(bb.getMin()) + ", "
					+ formatVec(bb.getMax()) + " } #else " + container + NL);
			out.write(body.toString());
			out.write("}" + NL);
			out.write("#end" + NL);
		} else {
			out.write("#declare " + id + " = " + container + NL);
			out.write(body.toString());
			out.write("}" + NL);
		}
		out.write("#end // ifndef (" + id + ")" + NL + NL + NL);
	}

	private static void writeLgeoPartDeclaration(LDrawDocument doc, LgeoElementEntry lgeo, String id, Writer out)
			throws IOException {
		out.write("#include \"" + lgeo.getIncludeFile() + "\"" + NL);
		if (!doc.getLocalBoundingBox().isEmpty()) {
			BoundingBox bb = doc.getLocalBoundingBox();
			out.write("#declare " + id + " = #if (L3Quality = 0) box { " + formatVec(bb.getMin()) + ", "
					+ formatVec(bb.getMax()) + " } #else object { " + lgeo.getSymbolName() + " } #end" + NL);
		} else {
			out.write("#declare " + id + " = object { " + lgeo.getSymbolName() + " }" + NL);
		}
		if (lgeo.isClearVariant()) {
			out.write("#ifndef (" + id + "_clear)" + NL);
			out.write("#declare " + id + "_clear = object { " + lgeo.getSymbolForTransparency(true) + " }" + NL);
			out.write("#end" + NL);
		}
		out.write("#end // ifndef (" + id + ")" + NL + NL + NL);
	}

	private static boolean shouldApplyStepClock(LDrawDocument doc, L4PConfig config) {
		if (config.getStepClockMode() == L4PConfig.StepClockMode.NONE) {
			return false;
		}
		if (config.getStepClockMode() == L4PConfig.StepClockMode.MODEL_ONLY) {
			return doc.getFileType() == LDrawFileType.MODEL;
		}
		return doc.getFileType() == LDrawFileType.MODEL || doc.getFileType() == LDrawFileType.SUBMODEL;
	}

	private static int renderDocumentBody(LDrawDocument doc, LoadedScene scene, L4PConfig config,
			boolean isModelOrSubmodel, boolean useStepClock, int parentAlpha, StringBuilder body) {
		int elementCount = 0;
		boolean inMesh = false;
		Integer currentMeshColor = null;
		int currentMeshAlpha = 255;
		boolean inStudBlock = false;
		boolean inNonPovBlock = false;
		boolean inPovOnlyBlock = false;
		int stepIndex = 0;
		boolean stepBlockOpen = false;
		List<ThreeDPoint[]> pendingTriangles = new ArrayList<>();

		Deque<Integer> multiLineAlphaStack = new ArrayDeque<>();
		Integer pendingSingleLineAlpha = null;

		if (useStepClock) {
			body.append("\t#if (clock >= " + stepIndex + ")" + NL);
			stepBlockOpen = true;
		}

		for (LDrawFileLine line : doc.getLdrawFile().getFileLineList()) {
			if (line instanceof BlankFileLine || line instanceof ProjectFileLine) {
				continue;
			}
			if (line instanceof ProjectNoFileLine) {
				body.append("// NOFILE" + NL);
				continue;
			}

			// Handle LDRAM per-actor ALPHA lines
			if (config.isActorAlphaEnabled() && line instanceof ActorLine) {
				ActorLine actor = (ActorLine) line;
				int clamped = Math.max(0, Math.min(255, actor.getAlpha()));
				if (actor.isMultiLined()) {
					multiLineAlphaStack.push(Integer.valueOf(clamped));
					pendingSingleLineAlpha = null;
				} else {
					pendingSingleLineAlpha = Integer.valueOf(clamped);
				}
				body.append("// " + (line.getRawLine() != null ? line.getRawLine().trim() : line.getLine().trim())
						+ NL);
				continue;
			}
			if (config.isActorAlphaEnabled() && line instanceof ObjectEndLine) {
				if (!multiLineAlphaStack.isEmpty()) {
					multiLineAlphaStack.pop();
				}
				pendingSingleLineAlpha = null;
				body.append("// LDRAM END" + NL);
				continue;
			}

			// Handle 0 L3P IFPOV / IFNOTPOV / ELSEPOV / ENDPOV
			if (line instanceof L3pMetaLine) {
				L3pMetaLine l3p = (L3pMetaLine) line;
				if (l3p.getDirective() == L3pMetaLine.Directive.IFPOV) {
					inPovOnlyBlock = true;
					inNonPovBlock = false;
					continue;
				} else if (l3p.getDirective() == L3pMetaLine.Directive.IFNOTPOV) {
					inNonPovBlock = true;
					inPovOnlyBlock = false;
					continue;
				} else if (l3p.getDirective() == L3pMetaLine.Directive.ELSEPOV) {
					boolean wasPov = inPovOnlyBlock;
					inPovOnlyBlock = !wasPov;
					inNonPovBlock = wasPov;
					continue;
				} else if (l3p.getDirective() == L3pMetaLine.Directive.ENDPOV) {
					inPovOnlyBlock = false;
					inNonPovBlock = false;
					continue;
				}
			}

			if (inNonPovBlock && config.isExcludeNonPov()) {
				continue;
			}

			// Emit raw POV code inside 0 L3P IFPOV comments
			if (inPovOnlyBlock && line instanceof Comment) {
				if (inMesh) {
					elementCount += flushMesh(body, pendingTriangles, currentMeshColor, currentMeshAlpha, config);
					inMesh = false;
					currentMeshColor = null;
				}
				if (inStudBlock) {
					body.append("\t#end" + NL);
					inStudBlock = false;
				}
				String rawText = ((Comment) line).getComment();
				if (rawText != null && !rawText.isBlank()) {
					body.append("\t" + rawText.trim() + NL);
					elementCount++;
				}
				continue;
			}

			if (line instanceof StepLine) {
				if (useStepClock) {
					if (inMesh) {
						elementCount += flushMesh(body, pendingTriangles, currentMeshColor, currentMeshAlpha, config);
						inMesh = false;
						currentMeshColor = null;
					}
					if (inStudBlock) {
						body.append("\t#end" + NL);
						inStudBlock = false;
					}
					if (stepBlockOpen) {
						body.append("\t#end" + NL);
					}
					stepIndex++;
					body.append("\t// STEP " + stepIndex + NL);
					body.append("\t#if (clock >= " + stepIndex + ")" + NL);
					stepBlockOpen = true;
				} else {
					body.append("// STEP" + NL);
				}
				continue;
			}

			if (line instanceof Comment) {
				String comment = ((Comment) line).getComment();
				if (comment != null) {
					if (inMesh) {
						elementCount += flushMesh(body, pendingTriangles, currentMeshColor, currentMeshAlpha, config);
						inMesh = false;
						currentMeshColor = null;
					}
					body.append("// " + comment + NL);
				}
				continue;
			}

			if (line instanceof Line || line instanceof OptionalLine) {
				continue;
			}

			int currentAlpha = computeEffectiveAlpha(parentAlpha, multiLineAlphaStack, pendingSingleLineAlpha);
			pendingSingleLineAlpha = null;

			if (currentAlpha <= 0) {
				body.append("\t// Skipped invisible actor geometry (ALPHA 0)" + NL);
				continue;
			}

			if (line instanceof Triangle || line instanceof Quadrilateral) {
				if (inStudBlock) {
					body.append("\t#end" + NL);
					inStudBlock = false;
				}
				int colorCode = (line instanceof Triangle) ? ((Triangle) line).getColor()
						: ((Quadrilateral) line).getColor();
				Integer meshColor = (colorCode == 16 || colorCode == 24) ? null : Integer.valueOf(colorCode);

				if (inMesh && (!equalsNullable(currentMeshColor, meshColor) || currentMeshAlpha != currentAlpha)) {
					elementCount += flushMesh(body, pendingTriangles, currentMeshColor, currentMeshAlpha, config);
					inMesh = false;
				}
				currentMeshColor = meshColor;
				currentMeshAlpha = currentAlpha;
				inMesh = true;

				if (line instanceof Triangle) {
					Triangle t = (Triangle) line;
					if (!CoplanarityChecker.isDegenerateTriangle(t.getPoint1(), t.getPoint2(), t.getPoint3())) {
						pendingTriangles.add(new ThreeDPoint[] { t.getPoint1(), t.getPoint2(), t.getPoint3() });
					}
				} else {
					Quadrilateral q = (Quadrilateral) line;
					ThreeDPoint[][] tris = CoplanarityChecker.triangulateQuad(q.getPoint1(), q.getPoint2(),
							q.getPoint3(), q.getPoint4());
					for (ThreeDPoint[] tri : tris) {
						if (!CoplanarityChecker.isDegenerateTriangle(tri[0], tri[1], tri[2])) {
							pendingTriangles.add(tri);
						}
					}
				}
				continue;
			}

			if (line instanceof SubFileReference) {
				if (inMesh) {
					elementCount += flushMesh(body, pendingTriangles, currentMeshColor, currentMeshAlpha, config);
					inMesh = false;
					currentMeshColor = null;
				}

				SubFileReference ref = (SubFileReference) line;
				String subName = ref.getSubFileName();
				if (subName == null || subName.isBlank()) {
					continue;
				}

				// Embedded light.dat
				if ("light.dat".equalsIgnoreCase(subName.trim())) {
					if (inStudBlock) {
						body.append("\t#end" + NL);
						inStudBlock = false;
					}
					emitEmbeddedLight(ref, scene.getColorRegistry(), config, body);
					elementCount++;
					continue;
				}

				LDrawDocument child = scene.resolveChildDocument(doc.getCanonicalKey(), subName);
				if (child == null || (child.isLinesOnly() && !child.isSubstitutedPrimitive()
						&& child.getLgeoElement() == null)) {
					continue;
				}

				boolean isStud = PrimitiveCatalog.isStudPrimitive(subName);
				if (isStud && !inStudBlock) {
					body.append("\t#if (L3Studs)" + NL);
					inStudBlock = true;
				} else if (!isStud && inStudBlock) {
					body.append("\t#end" + NL);
					inStudBlock = false;
				}

				emitSubFileObject(ref, child, scene, isModelOrSubmodel, inStudBlock, currentAlpha, body);
				elementCount++;
			}
		}

		if (inMesh) {
			elementCount += flushMesh(body, pendingTriangles, currentMeshColor, currentMeshAlpha, config);
		}
		if (inStudBlock) {
			body.append("\t#end" + NL);
		}
		if (stepBlockOpen) {
			body.append("\t#end" + NL);
		}
		return elementCount;
	}

	private static int computeEffectiveAlpha(int parentAlpha, Deque<Integer> stack, Integer pendingSingle) {
		int alpha = parentAlpha;
		for (Integer a : stack) {
			alpha = LDrawModelLoader.combineAlpha(alpha, a.intValue());
		}
		if (pendingSingle != null) {
			alpha = LDrawModelLoader.combineAlpha(alpha, pendingSingle.intValue());
		}
		return Math.max(0, Math.min(255, alpha));
	}

	private static int flushMesh(StringBuilder body, List<ThreeDPoint[]> triangles, Integer colorCode, int alpha,
			L4PConfig config) {
		if (triangles.isEmpty()) {
			return 0;
		}
		if (config.isUseMesh2()) {
			emitMesh2(body, triangles, colorCode, alpha);
		} else {
			body.append("\tmesh {" + NL);
			for (ThreeDPoint[] tri : triangles) {
				body.append("\t\t" + formatTriangle(tri[0], tri[1], tri[2]) + NL);
			}
			if (colorCode != null) {
				body.append("\t\tmaterial { " + PovMaterialWriter.materialNameWithAlpha(colorCode.intValue(), alpha)
						+ " }" + NL);
			}
			body.append("\t}" + NL);
		}
		triangles.clear();
		return 1;
	}

	private static void emitMesh2(StringBuilder body, List<ThreeDPoint[]> triangles, Integer colorCode, int alpha) {
		Map<String, Integer> vertexIndexMap = new LinkedHashMap<>();
		List<String> vertices = new ArrayList<>();
		List<int[]> faces = new ArrayList<>(triangles.size());

		for (ThreeDPoint[] tri : triangles) {
			int[] idx = new int[3];
			for (int i = 0; i < 3; i++) {
				String key = formatVec(tri[i]);
				Integer existing = vertexIndexMap.get(key);
				if (existing == null) {
					existing = Integer.valueOf(vertices.size());
					vertexIndexMap.put(key, existing);
					vertices.add(key);
				}
				idx[i] = existing.intValue();
			}
			faces.add(idx);
		}

		body.append("\tmesh2 {" + NL);
		body.append("\t\tvertex_vectors {" + NL);
		body.append("\t\t\t" + vertices.size());
		for (String v : vertices) {
			body.append("," + NL + "\t\t\t" + v);
		}
		body.append(NL + "\t\t}" + NL);
		body.append("\t\tface_indices {" + NL);
		body.append("\t\t\t" + faces.size());
		for (int[] f : faces) {
			body.append("," + NL + "\t\t\t<" + f[0] + "," + f[1] + "," + f[2] + ">");
		}
		body.append(NL + "\t\t}" + NL);
		if (colorCode != null) {
			body.append("\t\tmaterial { " + PovMaterialWriter.materialNameWithAlpha(colorCode.intValue(), alpha) + " }"
					+ NL);
		}
		body.append("\t}" + NL);
	}

	private static void emitEmbeddedLight(SubFileReference ref, ColorRegistry colorRegistry, L4PConfig config,
			StringBuilder body) {
		ThreeDPoint loc = ref.getTransformationMatrix().getOrigin();
		int colorCode = ref.getColor();
		String rgbExpr;
		if (colorCode == 16 || colorCode == 24) {
			rgbExpr = "<1,1,1>";
		} else {
			LDrawColor c = colorRegistry.resolve(colorCode);
			rgbExpr = c.toRgbColor().toPovVector();
		}
		String rgbKw = config.isModernPovMode() ? "srgb" : "rgb";
		body.append("\tlight_source { " + formatVec(loc) + " color " + rgbKw + " " + rgbExpr + " }" + NL);
	}

	private static void emitSubFileObject(SubFileReference ref, LDrawDocument child, LoadedScene scene,
			boolean isModelOrSubmodel, boolean inStudBlock, int effectiveAlpha, StringBuilder body) {
		String indent = inStudBlock ? "\t\t" : "\t";
		int refColor = ref.getColor();
		boolean explicitColor = (refColor != 16 && refColor != 24);
		boolean colorTransparent = explicitColor && scene.getColorRegistry().resolve(refColor).isTransparent();
		boolean transparent = colorTransparent || effectiveAlpha < 255;

		String childId = child.getPovIdentifier();
		if (child.getFileType() == LDrawFileType.SUBMODEL && effectiveAlpha < 255) {
			childId = childId + "_a" + effectiveAlpha;
		} else if (child.getLgeoElement() != null && child.getLgeoElement().isClearVariant() && transparent) {
			childId = childId + "_clear";
		}

		// Seam scaling applies to PART references whose placement matrix is not
		// exceptionally scaled
		// (and anti-coincidence L3SWT scaling applies to transparent LGEO parts
		// per FR-6.4)
		String seamExpr = null;
		if (child.getFileType() == LDrawFileType.PART
				&& !SeamCalculator.isExceptionallyScaled(ref.getTransformationMatrix())) {
			if (child.getLgeoElement() == null || transparent) {
				seamExpr = SeamCalculator.buildSeamMatrixExpression(child.getLocalBoundingBox(), transparent);
			}
		}

		String matrixExpr = formatPovMatrix(ref.getTransformationMatrix());

		if (isModelOrSubmodel) {
			String raw = ref.getRawLine() != null ? ref.getRawLine().trim()
					: (ref.getLineType() != null ? ref.getLine().trim() : ref.getSubFileName());
			body.append(indent + "// " + raw + NL);
			body.append(indent + "object {" + NL);
			body.append(indent + "\t" + childId + NL);
			if (seamExpr != null) {
				body.append(indent + "\t" + seamExpr + NL);
			}
			body.append(indent + "\t" + matrixExpr + NL);
			if (explicitColor) {
				body.append(indent + "\tmaterial { "
						+ PovMaterialWriter.materialNameWithAlpha(refColor, effectiveAlpha) + " }" + NL);
			}
			body.append(indent + "}" + NL);
		} else {
			body.append(indent + "object { " + childId);
			if (seamExpr != null) {
				body.append(" " + seamExpr);
			}
			body.append(" " + matrixExpr);
			if (explicitColor) {
				body.append(" material { " + PovMaterialWriter.materialNameWithAlpha(refColor, effectiveAlpha) + " }");
			}
			body.append(" }" + NL);
		}
	}

	public static String formatPovMatrix(TransformationMatrix tm) {
		RealMatrix r = tm.getRotationScaleMatrix();
		ThreeDPoint t = tm.getOrigin();
		return "matrix <"
				+ SeamCalculator.formatNum(r.getEntry(0, 0)) + ","
				+ SeamCalculator.formatNum(r.getEntry(1, 0)) + ","
				+ SeamCalculator.formatNum(r.getEntry(2, 0)) + ","
				+ SeamCalculator.formatNum(r.getEntry(0, 1)) + ","
				+ SeamCalculator.formatNum(r.getEntry(1, 1)) + ","
				+ SeamCalculator.formatNum(r.getEntry(2, 1)) + ","
				+ SeamCalculator.formatNum(r.getEntry(0, 2)) + ","
				+ SeamCalculator.formatNum(r.getEntry(1, 2)) + ","
				+ SeamCalculator.formatNum(r.getEntry(2, 2)) + ","
				+ SeamCalculator.formatNum(t.getX()) + ","
				+ SeamCalculator.formatNum(t.getY()) + ","
				+ SeamCalculator.formatNum(t.getZ()) + ">";
	}

	private static String formatTriangle(ThreeDPoint p1, ThreeDPoint p2, ThreeDPoint p3) {
		return "triangle { " + formatVec(p1) + ", " + formatVec(p2) + ", " + formatVec(p3) + " }";
	}

	public static String formatVec(ThreeDPoint p) {
		return "<" + SeamCalculator.formatNum(p.getX()) + "," + SeamCalculator.formatNum(p.getY()) + ","
				+ SeamCalculator.formatNum(p.getZ()) + ">";
	}

	private static String sectionLabel(LDrawFileType type) {
		switch (type) {
		case PRIMITIVE:
			return "Primitive";
		case SUBPART:
			return "Subpart";
		case PART:
			return "Part";
		case SUBMODEL:
			return "Submodel";
		case MODEL:
		default:
			return "Model";
		}
	}

	private static boolean equalsNullable(Object a, Object b) {
		return a == null ? b == null : a.equals(b);
	}

}
