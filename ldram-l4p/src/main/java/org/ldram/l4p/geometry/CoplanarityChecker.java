/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.geometry;

import org.ldram.common.ldraw.graphics.ThreeDPoint;

public final class CoplanarityChecker {

	private static final double EPSILON = 1e-9;

	private CoplanarityChecker() {
	}

	public static boolean isDegenerateTriangle(ThreeDPoint a, ThreeDPoint b, ThreeDPoint c) {
		double[] n = cross(sub(b, a), sub(c, a));
		double lenSq = n[0] * n[0] + n[1] * n[1] + n[2] * n[2];
		return lenSq < EPSILON;
	}

	/**
	 * Computes the maximum dihedral angle in degrees between the two triangle
	 * pairs formed by both diagonal splits of a quad (LDraw LSC coplanarity
	 * check).
	 */
	public static double maxQuadNonPlanarityDegrees(ThreeDPoint p1, ThreeDPoint p2, ThreeDPoint p3, ThreeDPoint p4) {
		double angle1 = dihedralAngleDegrees(p1, p2, p3, p1, p3, p4);
		double angle2 = dihedralAngleDegrees(p1, p2, p4, p2, p3, p4);
		return Math.max(angle1, angle2);
	}

	/**
	 * Splits a quadrilateral into two triangles, reordering vertices if the quad
	 * is a bowtie (crossed edges) so the split produces clean non-overlapping
	 * faces.
	 */
	public static ThreeDPoint[][] triangulateQuad(ThreeDPoint p1, ThreeDPoint p2, ThreeDPoint p3, ThreeDPoint p4) {
		double[] nA = cross(sub(p2, p1), sub(p4, p1));
		double[] nB = cross(sub(p4, p3), sub(p2, p3));
		double[] nC = cross(sub(p3, p2), sub(p1, p2));
		double[] nD = cross(sub(p1, p4), sub(p3, p4));

		double dotAB = dot(nA, nB);
		double dotCD = dot(nC, nD);
		if (dotAB < 0.0 && dotCD > 0.0) {
			// Bowtie across (p1,p2) and (p3,p4): swap p3 and p4
			ThreeDPoint tmp = p3;
			p3 = p4;
			p4 = tmp;
		} else if (dotAB > 0.0 && dotCD < 0.0) {
			// Bowtie across (p2,p3) and (p4,p1): swap p2 and p3
			ThreeDPoint tmp = p2;
			p2 = p3;
			p3 = tmp;
		}
		return new ThreeDPoint[][] { { p1, p2, p3 }, { p3, p4, p1 } };
	}

	private static double dihedralAngleDegrees(ThreeDPoint a1, ThreeDPoint b1, ThreeDPoint c1, ThreeDPoint a2,
			ThreeDPoint b2, ThreeDPoint c2) {
		double[] n1 = cross(sub(b1, a1), sub(c1, a1));
		double[] n2 = cross(sub(b2, a2), sub(c2, a2));
		double len1 = Math.sqrt(dot(n1, n1));
		double len2 = Math.sqrt(dot(n2, n2));
		if (len1 < 1e-12 || len2 < 1e-12) {
			return 0.0;
		}
		double cosAngle = Math.abs(dot(n1, n2) / (len1 * len2));
		cosAngle = Math.max(-1.0, Math.min(1.0, cosAngle));
		return Math.toDegrees(Math.acos(cosAngle));
	}

	private static double[] sub(ThreeDPoint a, ThreeDPoint b) {
		return new double[] { a.getX() - b.getX(), a.getY() - b.getY(), a.getZ() - b.getZ() };
	}

	private static double[] cross(double[] u, double[] v) {
		return new double[] { u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0] };
	}

	private static double dot(double[] u, double[] v) {
		return u[0] * v[0] + u[1] * v[1] + u[2] * v[2];
	}

}
