/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.geometry;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.file.Quadrilateral;
import org.ldram.common.ldraw.file.SubFileReference;
import org.ldram.common.ldraw.file.Triangle;
import org.ldram.common.ldraw.file.extensions.L3pMetaLine;
import org.ldram.l4p.model.BoundingBox;
import org.ldram.l4p.model.LDrawDocument;

public final class BoundingBoxCalculator {

	private BoundingBoxCalculator() {
	}

	public static BoundingBox computeDocumentBoundingBox(LDrawDocument doc, Map<String, LDrawDocument> docsByKey,
			Map<String, String> refMap, boolean excludeNonPov) {
		if (doc.isSubstitutedPrimitive()) {
			PrimitiveCatalog.PrimitiveEquivalent eq = PrimitiveCatalog.lookup(doc.getDisplayName());
			if (eq != null && eq.getBoundingBox() != null) {
				return new BoundingBox(eq.getBoundingBox());
			}
		}
		BoundingBox box = new BoundingBox();
		boolean inIfPov = false;
		boolean inIfNotPov = false;

		for (LDrawFileLine line : doc.getLdrawFile().getFileLineList()) {
			if (line instanceof L3pMetaLine) {
				L3pMetaLine.Directive d = ((L3pMetaLine) line).getDirective();
				if (d == L3pMetaLine.Directive.IFPOV) {
					inIfPov = true;
					inIfNotPov = false;
				} else if (d == L3pMetaLine.Directive.IFNOTPOV) {
					inIfPov = false;
					inIfNotPov = true;
				} else if (d == L3pMetaLine.Directive.ELSEPOV) {
					boolean prev = inIfPov;
					inIfPov = inIfNotPov;
					inIfNotPov = prev;
				} else if (d == L3pMetaLine.Directive.ENDPOV) {
					inIfPov = false;
					inIfNotPov = false;
				}
				continue;
			}
			if (inIfPov || (excludeNonPov && inIfNotPov)) {
				continue;
			}
			if (line instanceof Triangle) {
				Triangle t = (Triangle) line;
				box.expand(t.getPoint1());
				box.expand(t.getPoint2());
				box.expand(t.getPoint3());
			} else if (line instanceof Quadrilateral) {
				Quadrilateral q = (Quadrilateral) line;
				box.expand(q.getPoint1());
				box.expand(q.getPoint2());
				box.expand(q.getPoint3());
				box.expand(q.getPoint4());
			} else if (line instanceof SubFileReference) {
				SubFileReference ref = (SubFileReference) line;
				String childKey = refMap.get(doc.getCanonicalKey() + "->" + ref.getSubFileName());
				LDrawDocument child = childKey == null ? null : docsByKey.get(childKey);
				if (child != null && !child.getLocalBoundingBox().isEmpty()) {
					box.expandTransformed(child.getLocalBoundingBox(), ref.getTransformationMatrix());
				}
			}
		}
		return box;
	}

	/**
	 * Collects the transformed top-level bounding boxes of parts/submodels in
	 * the root model for automatic camera framing, honoring 0 L3P CAMERA_CALC
	 * OFF/ON.
	 */
	public static List<BoundingBox> collectCameraCalcBoxes(LDrawDocument rootDoc, Map<String, LDrawDocument> docsByKey,
			Map<String, String> refMap, boolean excludeNonPov) {
		List<BoundingBox> boxes = new ArrayList<>();
		boolean cameraCalcEnabled = true;
		boolean inIfPov = false;
		boolean inIfNotPov = false;

		for (LDrawFileLine line : rootDoc.getLdrawFile().getFileLineList()) {
			if (line instanceof L3pMetaLine) {
				L3pMetaLine.Directive d = ((L3pMetaLine) line).getDirective();
				if (d == L3pMetaLine.Directive.CAMERA_CALC_OFF) {
					cameraCalcEnabled = false;
				} else if (d == L3pMetaLine.Directive.CAMERA_CALC_ON) {
					cameraCalcEnabled = true;
				} else if (d == L3pMetaLine.Directive.IFPOV) {
					inIfPov = true;
					inIfNotPov = false;
				} else if (d == L3pMetaLine.Directive.IFNOTPOV) {
					inIfPov = false;
					inIfNotPov = true;
				} else if (d == L3pMetaLine.Directive.ELSEPOV) {
					boolean prev = inIfPov;
					inIfPov = inIfNotPov;
					inIfNotPov = prev;
				} else if (d == L3pMetaLine.Directive.ENDPOV) {
					inIfPov = false;
					inIfNotPov = false;
				}
				continue;
			}
			if (!cameraCalcEnabled || inIfPov || (excludeNonPov && inIfNotPov)) {
				continue;
			}
			if (line instanceof Triangle) {
				Triangle t = (Triangle) line;
				BoundingBox tb = new BoundingBox();
				tb.expand(t.getPoint1());
				tb.expand(t.getPoint2());
				tb.expand(t.getPoint3());
				boxes.add(tb);
			} else if (line instanceof Quadrilateral) {
				Quadrilateral q = (Quadrilateral) line;
				BoundingBox qb = new BoundingBox();
				qb.expand(q.getPoint1());
				qb.expand(q.getPoint2());
				qb.expand(q.getPoint3());
				qb.expand(q.getPoint4());
				boxes.add(qb);
			} else if (line instanceof SubFileReference) {
				SubFileReference ref = (SubFileReference) line;
				String childKey = refMap.get(rootDoc.getCanonicalKey() + "->" + ref.getSubFileName());
				LDrawDocument child = childKey == null ? null : docsByKey.get(childKey);
				if (child != null && !child.getLocalBoundingBox().isEmpty()) {
					boxes.add(child.getLocalBoundingBox().transformed(ref.getTransformationMatrix()));
				}
			}
		}
		return boxes;
	}

}
