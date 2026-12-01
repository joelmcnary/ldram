/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.geometry;

import java.util.Locale;

import org.apache.commons.math3.linear.RealMatrix;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationMatrix;
import org.ldram.l4p.model.BoundingBox;

public final class SeamCalculator {

	private static final double MIN_AXIS_SIZE = 1e-4;
	private static final double SCALE_TOLERANCE = 0.01;

	private SeamCalculator() {
	}

	/**
	 * Checks whether the referencing matrix applies an exceptional scale (not
	 * near unit length on all three axes), in which case seams are suppressed
	 * (matching L3P v1.3 behavior).
	 */
	public static boolean isExceptionallyScaled(TransformationMatrix matrix) {
		if (matrix == null || matrix.getRotationScaleMatrix() == null) {
			return false;
		}
		RealMatrix m = matrix.getRotationScaleMatrix();
		for (int col = 0; col < 3; col++) {
			double x = m.getEntry(0, col);
			double y = m.getEntry(1, col);
			double z = m.getEntry(2, col);
			double len = Math.sqrt(x * x + y * y + z * z);
			if (Math.abs(len - 1.0) > SCALE_TOLERANCE) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Builds the symbolic POV-Ray seam-shrinking matrix expression about the
	 * part's bounding-box center so L3SW/L3SWT remains adjustable directly
	 * inside the .pov file.
	 */
	public static String buildSeamMatrixExpression(BoundingBox partBox, boolean transparent) {
		if (partBox == null || partBox.isEmpty()) {
			return null;
		}
		ThreeDPoint size = partBox.getSize();
		ThreeDPoint center = partBox.getCenter();
		String var = transparent ? "L3SWT" : "L3SW";

		String sx = axisScaleExpr(var, size.getX());
		String sy = axisScaleExpr(var, size.getY());
		String sz = axisScaleExpr(var, size.getZ());

		String tx = axisTranslateExpr(var, size.getX(), center.getX());
		String ty = axisTranslateExpr(var, size.getY(), center.getY());
		String tz = axisTranslateExpr(var, size.getZ(), center.getZ());

		if ("1".equals(sx) && "1".equals(sy) && "1".equals(sz)) {
			return null;
		}
		return "matrix <" + sx + ",0,0,0," + sy + ",0,0,0," + sz + "," + tx + "," + ty + "," + tz + ">";
	}

	private static String axisScaleExpr(String var, double extent) {
		if (extent < MIN_AXIS_SIZE) {
			return "1";
		}
		return "1-" + var + "/" + formatNum(extent);
	}

	private static String axisTranslateExpr(String var, double extent, double centerCoord) {
		if (extent < MIN_AXIS_SIZE || Math.abs(centerCoord) < 1e-6) {
			return "0";
		}
		double denom = extent / centerCoord;
		return var + "/" + formatNum(denom);
	}

	public static String formatNum(double value) {
		if (Math.abs(value) < 1e-9) {
			return "0";
		}
		if (Math.abs(value - Math.rint(value)) < 1e-6) {
			return Long.toString(Math.round(value));
		}
		String formatted = String.format(Locale.ROOT, "%.6g", value);
		if (!formatted.contains("e") && !formatted.contains("E") && formatted.contains(".")) {
			int end = formatted.length();
			while (end > 0 && formatted.charAt(end - 1) == '0') {
				end--;
			}
			if (end > 0 && formatted.charAt(end - 1) == '.') {
				end--;
			}
			formatted = formatted.substring(0, end);
		}
		return formatted;
	}

}
